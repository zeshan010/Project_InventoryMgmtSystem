package com.inventory.dao;

import java.util.List;
import com.inventory.entity.Product;
import jakarta.persistence.EntityManager;

public class ProductDAOImpl implements ProductDAO {
	
	    // Save product
	    @Override
	    public void save(Product product, EntityManager em) {
	        em.persist(product);
	    }

	    
	    // Get all products
	    @Override		
		public List<Product> findAll(EntityManager em) {
		
		    return em.createQuery(
		            "SELECT p FROM Product p " +
		            "JOIN FETCH p.category " +
		            "JOIN FETCH p.supplier " +
		            "ORDER BY p.id DESC",
		            Product.class
		    ).getResultList();
		}

	    
	    // Find product by ID
	    @Override
		public Product findById(Long id, EntityManager em) {
		
		    List<Product> result = em.createQuery(
		            "SELECT p FROM Product p " +
		            "JOIN FETCH p.category " +
		            "JOIN FETCH p.supplier " +
		            "WHERE p.id = :id",
		            Product.class
		    )
		    .setParameter("id", id)
		    .getResultList();
		
		    return result.isEmpty() ? null : result.get(0);
		}

	    
	    // Update product
	    @Override
	    public void update(Product product, EntityManager em) {
	        em.merge(product);
	    }

	    
	    // Delete product
	    @Override
	    public void delete(Long id, EntityManager em) {
	        Product product = em.find(Product.class, id);
	        if (product != null) {
	            em.remove(product);
	        }
	    }
}
