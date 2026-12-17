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
 * The type Log in.
 */
@WebServlet(urlPatterns = {"/login"})
public class LogIn extends HttpServlet {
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