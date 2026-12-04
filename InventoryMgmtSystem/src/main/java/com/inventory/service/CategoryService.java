
package com.inventory.service;

import com.inventory.dao.CategoryDAO;
import com.inventory.dao.CategoryDAOImpl;
import com.inventory.entity.Category;
import com.inventory.util.HibernateUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;

public class CategoryService {

    private final CategoryDAO dao = new CategoryDAOImpl();

    public void addCategory(Category category) {

        if (category.getName() == null ||
                category.getName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Category name is required"
            );
        }

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            dao.save(category, em);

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

    public List<Category> getAllCategories() {

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        try {
            return dao.findAll(em);

        } finally {
            em.close();
        }
    }

    public Category getCategory(Long id) {

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        try {
            return dao.findById(id, em);

        } finally {
            em.close();
        }
    }

    // Update category
    public void updateCategory(
            Long id,
            String name,
            String description) {

        if (name == null || name.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Category name is required"
            );
        }

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Category category = dao.findById(id, em);

            if (category == null) {
                throw new IllegalArgumentException(
                        "Category not found"
                );
            }

            category.setName(name.trim());
            category.setDescription(description);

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

    // Delete category
    public void deleteCategory(Long id) {

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Category category = dao.findById(id, em);

            if (category == null) {
                throw new IllegalArgumentException(
                        "Category not found"
                );
            }

            if (!category.getProducts().isEmpty()) {
                throw new IllegalArgumentException(
                        "Cannot delete category containing products"
                );
            }

            dao.delete(category, em);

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
}
