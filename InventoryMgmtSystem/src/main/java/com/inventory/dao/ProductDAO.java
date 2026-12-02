package com.inventory.dao;

import java.util.List;
import com.inventory.entity.Product;
import jakarta.persistence.EntityManager;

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
}
