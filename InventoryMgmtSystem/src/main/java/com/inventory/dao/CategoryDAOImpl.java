
package com.inventory.dao;

import com.inventory.entity.Category;
import jakarta.persistence.EntityManager;

import java.util.List;

public class CategoryDAOImpl implements CategoryDAO {

    @Override
    public void save(Category category, EntityManager em) {
        em.persist(category);
    }

    @Override
    public List<Category> findAll(EntityManager em) {
        return em.createQuery(
                "SELECT c FROM Category c ORDER BY c.name",
                Category.class
        ).getResultList();
    }

    @Override
    public Category findById(Long id, EntityManager em) {
        return em.find(Category.class, id);
    }

    @Override
    public void delete(Category category, EntityManager em) {
        em.remove(category);
    }
}
