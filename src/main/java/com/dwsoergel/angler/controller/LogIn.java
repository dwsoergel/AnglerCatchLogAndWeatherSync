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
 * authorization code URL from cognito.properties and redirects the browser to sign in.
 */
@WebServlet(urlPatterns = {"/login"})
public class LogIn extends HttpServlet {

    /**
     * Loads Cognito login properties and redirects the user to the Cognito
     * authorization endpoint to start the OAuth2 login flow.
     *
     * @param req incoming HTTP GET request to /login
     * @param resp HTTP response used to send the redirect to Cognito
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("cognito.properties")) {
            props.load(is);
        }

        String url = props.getProperty("loginURL")
                + "?response_type=code"
                + "&client_id=" + props.getProperty("client.id")
                + "&redirect_uri=" + props.getProperty("redirectURL");

        resp.sendRedirect(url);
    }
}