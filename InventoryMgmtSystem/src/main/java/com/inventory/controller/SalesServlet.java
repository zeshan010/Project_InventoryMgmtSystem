package com.inventory.controller;

import com.inventory.service.CustomerService;
import com.inventory.service.ProductService;
import com.inventory.service.SalesService;
import com.inventory.util.LoggedInUser;
import com.inventory.util.OrderLineRequest;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/sales")
public class SalesServlet extends HttpServlet {

    private SalesService salesService;
    private ProductService productService;
    private CustomerService customerService;

    @Override
    public void init() {
        salesService = new SalesService();
        productService = new ProductService();
        customerService = new CustomerService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute(
                "sales",
                salesService.findRecentSales()
        );

        request.setAttribute(
                "products",
                productService.getAllProducts()
        );

        request.setAttribute(
                "customers",
                customerService.findAllCustomers()
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/sales.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            HttpSession session = request.getSession(false);

            if (session == null) {
                throw new IllegalStateException(
                        "Please login before creating a sale."
                );
            }

            LoggedInUser user = (LoggedInUser)
                    session.getAttribute("loggedInUser");

            if (user == null) {
                throw new IllegalStateException(
                        "User session expired. Please login again."
                );
            }

            String action = request.getParameter("action");

            if ("complete".equals(action)) {

                Long orderId = Long.parseLong(
                        request.getParameter("orderId")
                );

                salesService.completeSale(
                        orderId,
                        user.getId()
                );

            } else {

                Long customerId = Long.parseLong(
                        request.getParameter("customerId")
                );

                List<OrderLineRequest> lines = parseLines(request);

                salesService.createDraft(
                        customerId,
                        user.getId(),
                        lines
                );
            }

            response.sendRedirect(
                    request.getContextPath() + "/sales?success=1"
            );

        } catch (RuntimeException e) {

            request.setAttribute("error", e.getMessage());
            doGet(request, response);
        }
    }

    private List<OrderLineRequest> parseLines(
            HttpServletRequest request) {

        String[] productIds =
                request.getParameterValues("productId");

        String[] quantities =
                request.getParameterValues("quantity");

        if (productIds == null
                || quantities == null
                || productIds.length != quantities.length) {

            throw new IllegalArgumentException(
                    "Invalid sales order items."
            );
        }

        List<OrderLineRequest> lines = new ArrayList<>();

        for (int i = 0; i < productIds.length; i++) {

            // Java 8 compatible blank-string check
            if (productIds[i] == null
                    || productIds[i].trim().isEmpty()) {
                continue;
            }

            if (quantities[i] == null
                    || quantities[i].trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Quantity is required for every product."
                );
            }

            lines.add(new OrderLineRequest(
                    Long.parseLong(productIds[i].trim()),
                    Integer.parseInt(quantities[i].trim()),
                    BigDecimal.ZERO
            ));
        }

        if (lines.isEmpty()) {
            throw new IllegalArgumentException(
                    "Add at least one product."
            );
        }

        return lines;
    }
}
