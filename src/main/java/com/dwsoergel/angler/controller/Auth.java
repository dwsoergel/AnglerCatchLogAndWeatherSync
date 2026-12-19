package com.dwsoergel.angler.controller;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.dwsoergel.angler.auth.*;
import com.dwsoergel.angler.entity.User;
import com.dwsoergel.angler.persistence.GenericDao;
import com.dwsoergel.angler.util.PropertiesLoader;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Handles the Amazon Cognito OAuth2 authorization code callback at /auth,
 * verifies the returned ID token signature and claims against the user pool JWKS,
 * provisions or looks up the local User record, and stores the signed-in angler
 * in the HTTP session.
 */
@WebServlet(urlPatterns = {"/auth"})
public class Auth extends HttpServlet implements PropertiesLoader {
    Properties properties;
    String CLIENT_ID;
    String CLIENT_SECRET;
    String OAUTH_URL;
    String LOGIN_URL;
    String REDIRECT_URL;
    String REGION;
    String POOL_ID;
    Keys jwks;

    private final Logger logger = LogManager.getLogger(this.getClass());
    private final GenericDao<User> userDao = new GenericDao<>(User.class);

    /**
     * Loads Cognito configuration properties and downloads the user pool JWKS
     * public keys once when the servlet initializes.
     */
    @Override
    public void init() throws ServletException {
        super.init();
        loadProperties();
        loadKey();
    }

    /**
     * Exchanges the authorization code received from Cognito for tokens, validates
     * the ID token, ensures a matching local User exists, saves the user in the
     * session, and redirects to /home whether authentication succeeds or logs an error.
     *
     * @param req HTTP request containing the Cognito authorization code query parameter
     * @param resp HTTP response used to redirect back to the application home view
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String authCode = req.getParameter("code");

        if (authCode == null || authCode.isBlank()) {
            logger.warn("Missing authorization code in /auth callback.");
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }

        HttpRequest authRequest = buildAuthRequest(authCode);
        try {
            TokenResponse tokenResponse = getToken(authRequest);
            DecodedJWT jwt = validate(tokenResponse);

            String email = jwt.getClaim("email").asString();
            String username = jwt.getClaim("cognito:username").asString();
            if (username == null || username.isBlank()) {
                username = email;
            }

            User user = findUserByUsername(username);
            if (user == null) {
                user = new User(username, email);
                int id = userDao.insert(user);
                user = userDao.getById(id);
                logger.info("Created local User for Cognito login: {}", username);
            }

            HttpSession session = req.getSession(true);
            session.setAttribute("user", user);
            session.setAttribute("userName", user.getUsername());
        } catch (IOException e) {
            logger.error("Error getting or validating the token: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            logger.error("Error getting token from Cognito oauth url: " + e.getMessage(), e);
        }

        resp.sendRedirect(req.getContextPath() + "/home");
    }

    /**
     * Posts the token exchange request to the Cognito token endpoint and
     * deserializes the JSON payload into a TokenResponse.
     *
     * @param authRequest prepared POST request carrying the authorization code and client credentials
     * @return deserialized TokenResponse containing tokens returned by Cognito
     */
    private TokenResponse getToken(HttpRequest authRequest) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(authRequest, HttpResponse.BodyHandlers.ofString());

        logger.debug("Response headers: " + response.headers().toString());
        logger.debug("Response body: " + response.body());

        ObjectMapper mapper = new ObjectMapper();
        TokenResponse tokenResponse = mapper.readValue(response.body(), TokenResponse.class);
        logger.debug("Id token: " + tokenResponse.getIdToken());

        return tokenResponse;
    }

    /**
     * Reconstructs the matching RSA public key from cached JWKS keys and verifies
     * the Cognito ID token signature, issuer URL, and token_use claim.
     *
     * @param tokenResponse token payload whose ID token needs cryptographic verification
     * @return verified DecodedJWT containing authenticated user claims
     */
    private DecodedJWT validate(TokenResponse tokenResponse) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        CognitoTokenHeader tokenHeader = mapper.readValue(
                CognitoJWTParser.getHeader(tokenResponse.getIdToken()).toString(),
                CognitoTokenHeader.class
        );

        String keyId = tokenHeader.getKid();
        KeysItem matchingKey = jwks.getKeys().get(0);
        for (KeysItem key : jwks.getKeys()) {
            if (keyId != null && keyId.equals(key.getKid())) {
                matchingKey = key;
                break;
            }
        }

        BigInteger modulus = new BigInteger(1, org.apache.commons.codec.binary.Base64.decodeBase64(matchingKey.getN()));
        BigInteger exponent = new BigInteger(1, org.apache.commons.codec.binary.Base64.decodeBase64(matchingKey.getE()));

        PublicKey publicKey = null;
        try {
            publicKey = KeyFactory.getInstance("RSA").generatePublic(new RSAPublicKeySpec(modulus, exponent));
        } catch (InvalidKeySpecException e) {
            logger.error("Invalid Key Error " + e.getMessage(), e);
        } catch (NoSuchAlgorithmException e) {
            logger.error("Algorithm Error " + e.getMessage(), e);
        }

        Algorithm algorithm = Algorithm.RSA256((RSAPublicKey) publicKey, null);
        String iss = String.format("https://cognito-idp.%s.amazonaws.com/%s", REGION, POOL_ID);

        JWTVerifier verifier = JWT.require(algorithm)
                .withIssuer(iss)
                .withClaim("token_use", "id")
                .build();

        DecodedJWT jwt = verifier.verify(tokenResponse.getIdToken());
        logger.debug("Verified claims: " + jwt.getClaims());

        return jwt;
    }

    /**
     * Builds the form-encoded OAuth2 authorization_code request for Cognito,
     * adding Basic authentication when a confidential client secret is configured.
     *
     * @param authCode short-lived authorization code returned from Cognito login
     * @return configured HTTP POST request for token exchange
     */
    private HttpRequest buildAuthRequest(String authCode) {
        HashMap<String, String> parameters = new HashMap<>();
        parameters.put("grant_type", "authorization_code");
        parameters.put("client_id", CLIENT_ID);
        parameters.put("code", authCode);
        parameters.put("redirect_uri", REDIRECT_URL);

        String form = parameters.keySet().stream()
                .map(key -> key + "=" + URLEncoder.encode(parameters.get(key), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(OAUTH_URL))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form));

        if (CLIENT_SECRET != null && !CLIENT_SECRET.isBlank()) {
            String keys = CLIENT_ID + ":" + CLIENT_SECRET;
            String encoding = Base64.getEncoder().encodeToString(keys.getBytes(StandardCharsets.UTF_8));
            builder.header("Authorization", "Basic " + encoding);
        }

        return builder.build();
    }

    /**
     * Fetches the Cognito user pool JSON Web Key Set from AWS and parses it so
     * token signatures can be verified without repeated network calls per login.
     */
    private void loadKey() {
        ObjectMapper mapper = new ObjectMapper();

        try {
            URL jwksURL = new URL(String.format(
                    "https://cognito-idp.%s.amazonaws.com/%s/.well-known/jwks.json", REGION, POOL_ID));
            File jwksFile = new File("jwks.json");
            FileUtils.copyURLToFile(jwksURL, jwksFile);
            jwks = mapper.readValue(jwksFile, Keys.class);
            logger.debug("Keys are loaded. Here's e: " + jwks.getKeys().get(0).getE());
        } catch (IOException ioException) {
            logger.error("Cannot load json..." + ioException.getMessage(), ioException);
        } catch (Exception e) {
            logger.error("Error loading json: " + e.getMessage(), e);
        }
    }

    /**
     * Reads Cognito client, pool, and endpoint settings from cognito.properties,
     * allowing the COGNITO_REDIRECT_URL environment variable to override the callback URL.
     */
    private void loadProperties() {
        try {
            properties = loadProperties("/cognito.properties");
            CLIENT_ID = properties.getProperty("client.id");
            CLIENT_SECRET = properties.getProperty("client.secret");
            OAUTH_URL = properties.getProperty("oauthURL");
            LOGIN_URL = properties.getProperty("loginURL");
            REDIRECT_URL = properties.getProperty("redirectURL");
            REGION = properties.getProperty("region");
            POOL_ID = properties.getProperty("poolId");

            String envRedirect = System.getenv("COGNITO_REDIRECT_URL");
            if (envRedirect != null && !envRedirect.isBlank()) {
                REDIRECT_URL = envRedirect;
            }
        } catch (IOException ioException) {
            logger.error("Cannot load properties..." + ioException.getMessage(), ioException);
        } catch (Exception e) {
            logger.error("Error loading properties: " + e.getMessage(), e);
        }
    }

    /**
     * Queries the database by exact username via GenericDao to locate an existing
     * local user account before inserting a new one.
     *
     * @param username Cognito username or fallback email identifier
     * @return matching User entity, or null if no account exists yet
     */
    private User findUserByUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        List<User> matches = userDao.getByPropertyEqual("username", username);
        return matches.isEmpty() ? null : matches.get(0);
    }
}