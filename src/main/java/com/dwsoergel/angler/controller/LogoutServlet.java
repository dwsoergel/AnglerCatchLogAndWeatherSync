package com.dwsoergel.angler.controller;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Servlet controller mapped to /logout that ends the current user's HTTP
 * session and redirects to /login so session state is cleared on sign-out.
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    /**
     * Invalidates the active HTTP session if present and redirects the browser
     * to the application login route.
     *
     * @param req incoming HTTP GET request to /logout
     * @param resp HTTP response used to redirect to /login
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}