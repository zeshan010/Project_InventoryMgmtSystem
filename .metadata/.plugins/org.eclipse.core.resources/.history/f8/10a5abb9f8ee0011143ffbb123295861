package com.inventory.controller;

import com.inventory.entity.Product;
import com.inventory.entity.Category;
import com.inventory.entity.Supplier;
import com.inventory.service.ProductService;
import com.inventory.service.CategoryService;
import com.inventory.service.SupplierService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {

    private ProductService productService;
    private CategoryService categoryService;
    private SupplierService supplierService;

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
            if ("new".equals(action)) {
                showProductForm(request, response);
            } else if ("edit".equals(action)) {
                showEditForm(request, response);
            } else {
                listProducts(request, response);
            }
        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );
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

            // Reload dropdown data when redisplaying the form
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

    // List all products
    private void listProducts(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        List<Product> products =
                productService.getAllProducts();

        request.setAttribute("products", products);

        request.getRequestDispatcher(
                "/WEB-INF/views/product-list.jsp"
        ).forward(request, response);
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

        Product product =
                productService.getProductById(id);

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

        String priceValue =
                request.getParameter("price");

        String quantityValue =
                request.getParameter("quantityInStock");

        // Read category and supplier IDs
        String categoryValue =
                request.getParameter("categoryId");

        String supplierValue =
                request.getParameter("supplierId");

        if (priceValue == null || quantityValue == null) {
            throw new IllegalArgumentException(
                    "Price and quantity are required"
            );
        }

        if (categoryValue == null || categoryValue.isBlank()
                || supplierValue == null || supplierValue.isBlank()) {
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

        // Create product using updated constructor
        Product product = new Product(
                name,
                sku,
                price,
                quantity,
                category,
                supplier
        );

        // Keep existing add/update logic
        if (id == null || id.isBlank()) {
            productService.addProduct(product);
        } else {
            product.setId(Long.parseLong(id));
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
