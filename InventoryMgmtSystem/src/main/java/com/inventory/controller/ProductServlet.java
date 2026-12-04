
package com.inventory.controller;

import com.inventory.entity.Product;
import com.inventory.entity.Category;
import com.inventory.entity.Supplier;

import com.inventory.service.ProductService;
import com.inventory.service.CategoryService;
import com.inventory.service.SupplierService;

import com.inventory.util.ProductPage;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {

    private ProductService productService;
    private CategoryService categoryService;
    private SupplierService supplierService;

    // Initialize services
    @Override
    public void init() {
        productService = new ProductService();
        categoryService = new CategoryService();
        supplierService = new SupplierService();
    }

    // Handle GET requests
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        try {

            // Show add product form
            if ("new".equals(action)) {
                showProductForm(request, response);
                return;
            }

            // Show edit product form
            if ("edit".equals(action)) {
                showEditForm(request, response);
                return;
            }

            // Search, filter, sort and paginate products
            String keyword = request.getParameter("keyword");
            String stockStatus = request.getParameter("stockStatus");
            String sortBy = request.getParameter("sortBy");
            String sortDirection = request.getParameter("sortDirection");

            Long categoryId = parseOptionalId(
                    request.getParameter("categoryId")
            );

            Long supplierId = parseOptionalId(
                    request.getParameter("supplierId")
            );

            // Read page number
            int page = 1;

            try {
                page = Integer.parseInt(
                        request.getParameter("page")
                );
            } catch (NumberFormatException ignored) {
                // Use page 1 for missing or invalid page numbers.
            }

            if (page < 1) {
                page = 1;
            }

            // Default stock status
            if (stockStatus == null || stockStatus.trim().isEmpty()) {
                stockStatus = "ALL";
            }

            // Default sorting
            if (sortBy == null || sortBy.trim().isEmpty()) {
                sortBy = "id";
            }

            if (sortDirection == null
                    || sortDirection.trim().isEmpty()) {
                sortDirection = "DESC";
            }

            // Get paginated search results
            ProductPage productPage = productService.searchProducts(
                    keyword,
                    categoryId,
                    supplierId,
                    stockStatus,
                    sortBy,
                    sortDirection,
                    page
            );

            // Set request attributes
            request.setAttribute("productPage", productPage);

            request.setAttribute(
                    "categories",
                    categoryService.getAllCategories()
            );

            request.setAttribute(
                    "suppliers",
                    supplierService.getAllSuppliers()
            );

            request.setAttribute("keyword", keyword);
            request.setAttribute("selectedCategoryId", categoryId);
            request.setAttribute("selectedSupplierId", supplierId);
            request.setAttribute("stockStatus", stockStatus);
            request.setAttribute("sortBy", sortBy);
            request.setAttribute("sortDirection", sortDirection);

            // Forward to product list JSP
            request.getRequestDispatcher(
                    "/WEB-INF/views/product-list.jsp"
            ).forward(request, response);

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );
        }
    }

    // Parse optional category/supplier ID
    private Long parseOptionalId(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        try {
            long id = Long.parseLong(value.trim());
            return id > 0 ? id : null;

        } catch (NumberFormatException e) {
            return null;
        }
    }

    // Handle POST requests
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {

            if ("delete".equals(action)) {
                deleteProduct(request, response);

            } else {
                saveProduct(request, response);
            }

        } catch (IllegalArgumentException e) {

            request.setAttribute("error", e.getMessage());

            // Reload dropdown data when redisplaying form
            loadDropdowns(request);

            request.getRequestDispatcher(
                    "/WEB-INF/views/product-form.jsp"
            ).forward(request, response);

        } catch (Exception e) {

            log("Product operation failed", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Something went wrong. Please try again."
            );
        }
    }

    // Load categories and suppliers for dropdowns
    private void loadDropdowns(HttpServletRequest request) {

        request.setAttribute(
                "categories",
                categoryService.getAllCategories()
        );

        request.setAttribute(
                "suppliers",
                supplierService.getAllSuppliers()
        );
    }

    // Show add form
    private void showProductForm(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        loadDropdowns(request);

        request.getRequestDispatcher(
                "/WEB-INF/views/product-form.jsp"
        ).forward(request, response);
    }

    // Show edit form
    private void showEditForm(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        Long id = Long.parseLong(
                request.getParameter("id")
        );

        Product product = productService.getProductById(id);

        if (product == null) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Product not found"
            );

            return;
        }

        request.setAttribute("product", product);

        loadDropdowns(request);

        request.getRequestDispatcher(
                "/WEB-INF/views/product-form.jsp"
        ).forward(request, response);
    }

    // Save or update product
    private void saveProduct(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        String id = request.getParameter("id");
        String name = request.getParameter("name");
        String sku = request.getParameter("sku");

        String priceValue = request.getParameter("price");

        String quantityValue =
                request.getParameter("quantityInStock");

        // Read category and supplier IDs
        String categoryValue =
                request.getParameter("categoryId");

        String supplierValue =
                request.getParameter("supplierId");

        if (priceValue == null || quantityValue == null
                || priceValue.trim().isEmpty()
                || quantityValue.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Price and quantity are required"
            );
        }

        if (categoryValue == null
                || categoryValue.trim().isEmpty()
                || supplierValue == null
                || supplierValue.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Category and supplier are required"
            );
        }

        BigDecimal price =
                new BigDecimal(priceValue.trim());

        int quantity =
                Integer.parseInt(quantityValue.trim());

        Long categoryId =
                Long.parseLong(categoryValue.trim());

        Long supplierId =
                Long.parseLong(supplierValue.trim());

        // Create temporary category reference
        Category category = new Category();
        category.setId(categoryId);

        // Create temporary supplier reference
        Supplier supplier = new Supplier();
        supplier.setId(supplierId);

        // Create product
        Product product = new Product(
                name,
                sku,
                price,
                quantity,
                category,
                supplier
        );

        // Add or update product
        if (id == null || id.trim().isEmpty()) {

            productService.addProduct(product);

        } else {

            product.setId(Long.parseLong(id.trim()));

            productService.updateProduct(product);
        }

        response.sendRedirect(
                request.getContextPath()
                        + "/products?success=true"
        );
    }

    // Delete product
    private void deleteProduct(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        Long id = Long.parseLong(
                request.getParameter("id")
        );

        productService.deleteProduct(id);

        response.sendRedirect(
                request.getContextPath()
                        + "/products?deleted=true"
        );
    }
}
