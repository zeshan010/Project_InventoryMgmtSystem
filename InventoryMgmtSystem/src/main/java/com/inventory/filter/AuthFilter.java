package com.inventory.filter;

import com.inventory.entity.UserRole;
import com.inventory.util.LoggedInUser;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest servletRequest,
            ServletResponse servletResponse,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request =
                (HttpServletRequest) servletRequest;

        HttpServletResponse response =
                (HttpServletResponse) servletResponse;

        String contextPath = request.getContextPath();

        String path = request.getRequestURI()
                .substring(contextPath.length());

        // Public pages and static resources.
        if (path.equals("/login")
                || path.equals("/setup")
                || path.startsWith("/assets/")
                || path.startsWith("/css/")
                || path.startsWith("/js/")) {

            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);

        LoggedInUser user = session == null
                ? null
                : (LoggedInUser) session.getAttribute("loggedInUser");

        if (user == null) {
            response.sendRedirect(contextPath + "/login");
            return;
        }

        // ADMIN-only management pages.
        boolean adminOnlyPage =
                path.equals("/categories")
                || path.equals("/suppliers")
                || path.equals("/purchases");

        // Product creation/editing/deletion is ADMIN-only.
        boolean productWrite =
                path.equals("/products")
                && isProductWriteRequest(request);

        if ((adminOnlyPage || productWrite)
                && user.getRole() != UserRole.ADMIN) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "You do not have permission to perform this action."
            );

            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isProductWriteRequest(HttpServletRequest request) {

        String method = request.getMethod();

        if ("POST".equalsIgnoreCase(method)) {
            return true;
        }

        if ("GET".equalsIgnoreCase(method)) {
            String action = request.getParameter("action");

            return "new".equalsIgnoreCase(action)
                    || "edit".equalsIgnoreCase(action);
        }

        return false;
    }
}
