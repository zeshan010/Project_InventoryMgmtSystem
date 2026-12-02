package com.inventory.controller;

import com.inventory.entity.Category;
import com.inventory.service.CategoryService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/categories")
public class CategoryServlet extends HttpServlet {

    private CategoryService service;

    @Override
    public void init() {
        service = new CategoryService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute(
                "categories",
                service.getAllCategories()
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/category-list.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {

            if ("update".equals(action)) {

                service.updateCategory(
                        Long.parseLong(request.getParameter("id")),
                        request.getParameter("name"),
                        request.getParameter("description")
                );

            } else if ("delete".equals(action)) {

                service.deleteCategory(
                        Long.parseLong(request.getParameter("id"))
                );

            } else {

                Category category = new Category(
                        request.getParameter("name"),
                        request.getParameter("description")
                );

                service.addCategory(category);
            }

            response.sendRedirect(
                    request.getContextPath() + "/categories"
            );

        } catch (Exception e) {
            log("Category operation failed", e);

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Unable to process category operation"
            );
        }
    }
}

