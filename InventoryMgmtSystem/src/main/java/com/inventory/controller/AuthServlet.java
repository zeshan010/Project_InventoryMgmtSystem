package com.inventory.controller;

import com.inventory.service.AuthService;
import com.inventory.util.LoggedInUser;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class AuthServlet extends HttpServlet {

    private AuthService authService;

    @Override
    public void init() {
        authService = new AuthService();

        // ---- DIAGNOSTIC: which BCrypt class is actually loaded? ----
        try {
            Class<?> bcryptClass = org.mindrot.jbcrypt.BCrypt.class;
            System.out.println(">>> BCrypt class = " + bcryptClass.getName());
            System.out.println(">>> BCrypt loaded from: " +
                bcryptClass.getProtectionDomain().getCodeSource().getLocation());
        } catch (Throwable t) {
            System.out.println(">>> BCrypt class NOT AVAILABLE: " + t);
            t.printStackTrace();
        }
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/WEB-INF/views/login.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        System.out.println(">>> ===== SERVLET doPost =====");
        System.out.println(">>> form username=[" + username + "]");
        System.out.println(">>> form passwordLen=" + (password == null ? "null" : password.length()));

        // ---- DIAGNOSTIC: independent BCrypt sanity check (bypasses DB) ----
        try {
            boolean sanity = org.mindrot.jbcrypt.BCrypt.checkpw(
                "password",
                "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"
            );
            System.out.println(">>> HARDCODED BCrypt sanity test = " + sanity
                + "  (expected: true)");
        } catch (Throwable t) {
            System.out.println(">>> HARDCODED BCrypt sanity test THREW: " + t);
            t.printStackTrace();
        }

        LoggedInUser user = authService.login(username, password);

        System.out.println(">>> authService.login returned: " + (user == null ? "NULL" : "USER(" + user.getUsername() + ")"));

        if (user == null) {
            request.setAttribute(
                    "error",
                    "Invalid username or password."
            );

            request.getRequestDispatcher("/WEB-INF/views/login.jsp")
                    .forward(request, response);
            return;
        }

        HttpSession session = request.getSession();

        // Prevent session fixation after successful login.
        request.changeSessionId();

        session.setAttribute("loggedInUser", user);

        response.sendRedirect(
                request.getContextPath() + "/dashboard"
        );
    }
}