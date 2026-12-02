package com.inventory.controller;

import com.inventory.entity.Supplier;
import com.inventory.service.SupplierService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/suppliers")
public class SupplierServlet extends HttpServlet {

    private SupplierService service;

    @Override
    public void init() {
        service = new SupplierService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute(
                "suppliers",
                service.getAllSuppliers()
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/supplier-list.jsp"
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

                service.updateSupplier(
                        Long.parseLong(request.getParameter("id")),
                        request.getParameter("name"),
                        request.getParameter("email"),
                        request.getParameter("phone")
                );

            } else if ("delete".equals(action)) {

                service.deleteSupplier(
                        Long.parseLong(request.getParameter("id"))
                );

            } else {

                Supplier supplier = new Supplier(
                        request.getParameter("name"),
                        request.getParameter("email"),
                        request.getParameter("phone")
                );

                service.addSupplier(supplier);
            }

            response.sendRedirect(
                    request.getContextPath() + "/suppliers"
            );

        } catch (Exception e) {
            log("Supplier operation failed", e);

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Unable to process supplier operation"
            );
        }
    }
}
