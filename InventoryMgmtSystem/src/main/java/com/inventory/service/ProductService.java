
package com.inventory.service;

import java.math.BigDecimal;
import java.util.List;

import com.inventory.dao.ProductDAO;
import com.inventory.dao.ProductDAOImpl;
import com.inventory.entity.Product;
import com.inventory.entity.Category;
import com.inventory.entity.Supplier;
import com.inventory.util.HibernateUtil;
import com.inventory.util.ProductPage;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

public class ProductService {

    private final ProductDAO productDAO = new ProductDAOImpl();

    // Add product
    public void addProduct(Product product) {

        validateProduct(product);

        executeTransaction(em -> {

            Category category = em.find(
                    Category.class,
                    product.getCategory().getId()
            );

            Supplier supplier = em.find(
                    Supplier.class,
                    product.getSupplier().getId()
            );

            if (category == null) {
                throw new IllegalArgumentException(
                        "Invalid category"
                );
            }

            if (supplier == null) {
                throw new IllegalArgumentException(
                        "Invalid supplier"
                );
            }

            product.setCategory(category);
            product.setSupplier(supplier);

            productDAO.save(product, em);
        });
    }

    // Get all products
    public List<Product> getAllProducts() {

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        try {
            return productDAO.findAll(em);
        } finally {
            em.close();
        }
    }

    // Get product by ID
    public Product getProductById(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid product ID");
        }

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        try {
            return productDAO.findById(id, em);
        } finally {
            em.close();
        }
    }

    // Update product
    public void updateProduct(Product product) {

        validateProduct(product);

        if (product.getId() == null || product.getId() <= 0) {
            throw new IllegalArgumentException("Invalid product ID");
        }

        executeTransaction(em -> {

            Product existing = productDAO.findById(
                    product.getId(), em
            );

            if (existing == null) {
                throw new IllegalArgumentException(
                        "Product not found"
                );
            }

            Category category = em.find(
                    Category.class,
                    product.getCategory().getId()
            );

            Supplier supplier = em.find(
                    Supplier.class,
                    product.getSupplier().getId()
            );

            if (category == null || supplier == null) {
                throw new IllegalArgumentException(
                        "Invalid category or supplier"
                );
            }

            existing.setCategory(category);
            existing.setSupplier(supplier);
            existing.setName(product.getName());
            existing.setSku(product.getSku());
            existing.setPrice(product.getPrice());

            existing.setQuantityInStock(
                    product.getQuantityInStock()
            );
        });
    }

    // Delete product
    public void deleteProduct(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid product ID");
        }

        executeTransaction(em -> {

            Product existing = productDAO.findById(id, em);

            if (existing == null) {
                throw new IllegalArgumentException(
                        "Product not found"
                );
            }

            productDAO.delete(id, em);
        });
    }

    // Search, filter, sort and paginate products
    public ProductPage searchProducts(
            String keyword,
            Long categoryId,
            Long supplierId,
            String stockStatus,
            String sortBy,
            String sortDirection,
            int page) {

        int pageSize = 10;

        if (page < 1) {
            page = 1;
        }

        // Only accept supported stock filters
        if (!"ALL".equals(stockStatus)
                && !"LOW".equals(stockStatus)
                && !"OUT".equals(stockStatus)
                && !"IN_STOCK".equals(stockStatus)) {

            stockStatus = "ALL";
        }

        return productDAO.searchProducts(
                keyword,
                categoryId,
                supplierId,
                stockStatus,
                sortBy,
                sortDirection,
                page,
                pageSize
        );
    }

    // Validate product
    private void validateProduct(Product product) {

        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }

        if (product.getName() == null ||
                product.getName().trim().isEmpty()) {

            throw new IllegalArgumentException("Product name is required");
        }

        if (product.getSku() == null ||
                product.getSku().trim().isEmpty()) {

            throw new IllegalArgumentException("SKU is required");
        }

        if (product.getPrice() == null ||
                product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Price must be greater than zero"
            );
        }

        if (product.getQuantityInStock() < 0) {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative"
            );
        }
    }

    // Common transaction handler
    private void executeTransaction(TransactionWork work) {

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {

            tx.begin();

            work.execute(em);

            tx.commit();

        } catch (RuntimeException e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    @FunctionalInterface
    private interface TransactionWork {
        void execute(EntityManager em);
    }
}
