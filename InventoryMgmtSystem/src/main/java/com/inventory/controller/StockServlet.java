
package com.inventory.controller;

import com.inventory.entity.StockTransactionType;
import com.inventory.service.ProductService;
import com.inventory.service.StockService;
import com.inventory.util.LoggedInUser;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/stock")
public class StockServlet extends HttpServlet {

    private StockService stockService;
    private ProductService productService;

    @Override
    public void init() {
        stockService = new StockService();
        productService = new ProductService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        loadPageData(request);

        request.getRequestDispatcher(
                "/WEB-INF/views/stock.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // Retrieve the logged-in user from the session.
            HttpSession session = request.getSession(false);

            if (session == null) {
                response.sendRedirect(
                        request.getContextPath() + "/login"
                );
                return;
            }

            LoggedInUser loggedInUser = (LoggedInUser)
                    session.getAttribute("loggedInUser");

            if (loggedInUser == null) {
                response.sendRedirect(
                        request.getContextPath() + "/login"
                );
                return;
            }

            Long productId = Long.parseLong(
                    request.getParameter("productId")
            );

            StockTransactionType type =
                    StockTransactionType.valueOf(
                            request.getParameter("type")
                    );

            int quantity = Integer.parseInt(
                    request.getParameter("quantity")
            );

            String note = request.getParameter("note");

            // Adjust stock and record the user who performed it.
            stockService.adjustStock(
                    productId,
                    type,
                    quantity,
                    note,
                    loggedInUser.getId()
            );

            response.sendRedirect(
                    request.getContextPath() + "/stock?success=1"
            );

        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());

            loadPageData(request);

            request.getRequestDispatcher(
                    "/WEB-INF/views/stock.jsp"
            ).forward(request, response);
        }
    }

    private void loadPageData(HttpServletRequest request) {

        request.setAttribute(
                "products",
                productService.getAllProducts()
        );

        request.setAttribute(
                "transactions",
                stockService.findRecentTransactions()
        );
    }
}
