package com.inventory.controller;

import com.inventory.service.ProductService;
import com.inventory.service.PurchaseService;
import com.inventory.service.SupplierService;
import com.inventory.util.LoggedInUser;
import com.inventory.util.OrderLineRequest;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/purchases")
public class PurchaseServlet extends HttpServlet {

    private PurchaseService purchaseService;
    private ProductService productService;
    private SupplierService supplierService;

    @Override
    public void init() {
        purchaseService = new PurchaseService();
        productService = new ProductService();
        supplierService = new SupplierService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute(
                "purchases",
                purchaseService.findRecentPurchases()
        );

        request.setAttribute(
                "products",
                productService.getAllProducts()
        );

        request.setAttribute(
                "suppliers",
                supplierService.getAllSuppliers()
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/purchases.jsp"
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
                        "Please login before creating a purchase."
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

            if ("receive".equals(action)) {

                Long orderId = Long.parseLong(
                        request.getParameter("orderId")
                );

                purchaseService.receivePurchase(
                        orderId,
                        user.getId()
                );

            } else {

                Long supplierId = Long.parseLong(
                        request.getParameter("supplierId")
                );

                List<OrderLineRequest> lines = parseLines(request);

                purchaseService.createDraft(
                        supplierId,
                        user.getId(),
                        lines
                );
            }

            response.sendRedirect(
                    request.getContextPath() + "/purchases?success=1"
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

        String[] prices =
                request.getParameterValues("unitPrice");

        if (productIds == null
                || quantities == null
                || prices == null
                || productIds.length != quantities.length
                || productIds.length != prices.length) {

            throw new IllegalArgumentException(
                    "Invalid purchase order items."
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

            if (prices[i] == null
                    || prices[i].trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Unit price is required for every product."
                );
            }

            lines.add(new OrderLineRequest(
                    Long.parseLong(productIds[i].trim()),
                    Integer.parseInt(quantities[i].trim()),
                    new BigDecimal(prices[i].trim())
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
