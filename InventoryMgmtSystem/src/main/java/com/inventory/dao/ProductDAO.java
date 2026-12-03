package com.inventory.dao;

import java.util.List;
import com.inventory.entity.Product;
import jakarta.persistence.EntityManager;
import com.inventory.util.ProductPage;

public interface ProductDAO {
    // Save product
    void save(Product product, EntityManager em);

    // Get all products
    List<Product> findAll(EntityManager em);

    // Find product by ID
    Product findById(Long id, EntityManager em);

    // Update product
    void update(Product product, EntityManager em);

    // Delete product
    void delete(Long id, EntityManager em);
    
    // Search product
    ProductPage searchProducts(
            String keyword,
            Long categoryId,
            Long supplierId,
            String stockStatus,
            String sortBy,
            String sortDirection,
            int page,
            int pageSize
    );
}
