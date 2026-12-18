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

    @Override
    public void init() throws ServletException {
        super.init();
        loadProperties();
        loadKey();
    }

    /**
     * Gets the auth code from Cognito, exchanges it for tokens, verifies the JWT,
     * finds or creates the local User, and stores it in the HTTP session.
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
     * Sends the request for a token to Cognito and maps the response.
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
     * Verifies the Cognito ID token using JWKS and returns the decoded JWT.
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
     * Builds the OAuth2 authorization code token request.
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
     * Downloads and parses the JWKS public keys for the Cognito User Pool.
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
     * Reads Cognito properties from cognito.properties and allows AWS env var override for redirectURL.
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
     * Looks up an existing User by username using GenericDao property query.
     */
    private User findUserByUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        List<User> matches = userDao.getByPropertyEqual("username", username);
        return matches.isEmpty() ? null : matches.get(0);
    }
}