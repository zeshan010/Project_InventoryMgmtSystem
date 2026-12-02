package com.inventory.controller;

import com.inventory.service.AuthService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/setup")
public class SetupServlet extends HttpServlet {

    private AuthService authService;

    @Override
    public void init() {
        authService = new AuthService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        if (authService.hasUsers()) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND
            );
            return;
        }

        request.getRequestDispatcher("/WEB-INF/views/setup.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        if (authService.hasUsers()) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND
            );
            return;
        }

        try {
            authService.createFirstAdmin(
                    request.getParameter("username"),
                    request.getParameter("password")
            );

            response.sendRedirect(
                    request.getContextPath() + "/login?setup=success"
            );

        } catch (IllegalArgumentException | IllegalStateException e) {
            request.setAttribute("error", e.getMessage());

            request.getRequestDispatcher("/WEB-INF/views/setup.jsp")
                    .forward(request, response);
        }
    }
}

