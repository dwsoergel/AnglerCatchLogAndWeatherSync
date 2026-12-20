package com.dwsoergel.angler.controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Servlet controller mapped to /login that builds the Amazon Cognito Hosted UI
 * authorization code URL from cognito.properties once at startup and redirects
 * the browser to sign in.
 */
@WebServlet(urlPatterns = {"/login"})
public class LogIn extends HttpServlet {
    private String url;

    /**
     * Loads Cognito login properties once when the servlet initializes and
     * builds the authorization redirect URL.
     *
     * @throws ServletException if cognito.properties cannot be loaded
     */
    @Override
    public void init() throws ServletException {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("cognito.properties")) {
            props.load(is);
        } catch (IOException e) {
            throw new ServletException("Unable to load cognito.properties", e);
        }

        url = props.getProperty("loginURL")
                + "?response_type=code"
                + "&client_id=" + props.getProperty("client.id")
                + "&redirect_uri=" + props.getProperty("redirectURL");
    }

    /**
     * Redirects the user to the Cognito authorization endpoint to start the
     * OAuth2 login flow.
     *
     * @param req incoming HTTP GET request to /login
     * @param resp HTTP response used to send the redirect to Cognito
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendRedirect(url);
    }
}