package com.inventory.service;

import com.inventory.dao.SupplierDAO;
import com.inventory.dao.SupplierDAOImpl;
import com.inventory.entity.Supplier;
import com.inventory.util.HibernateUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;

public class SupplierService {

    private final SupplierDAO dao = new SupplierDAOImpl();

    public void addSupplier(Supplier supplier) {

        if (supplier.getName() == null ||
                supplier.getName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Supplier name is required"
            );
        }

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            dao.save(supplier, em);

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

    public List<Supplier> getAllSuppliers() {

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        try {
            return dao.findAll(em);

        } finally {
            em.close();
        }
    }

    public Supplier getSupplier(Long id) {

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        try {
            return dao.findById(id, em);

        } finally {
            em.close();
        }
    }

    // Update supplier
    public void updateSupplier(
            Long id,
            String name,
            String email,
            String phone) {

        if (name == null || name.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Supplier name is required"
            );
        }

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Supplier supplier = dao.findById(id, em);

            if (supplier == null) {
                throw new IllegalArgumentException(
                        "Supplier not found"
                );
            }

            supplier.setName(name.trim());
            supplier.setEmail(email);
            supplier.setPhone(phone);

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

    // Delete supplier
    public void deleteSupplier(Long id) {

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Supplier supplier = dao.findById(id, em);

            if (supplier == null) {
                throw new IllegalArgumentException(
                        "Supplier not found"
                );
            }

            if (!supplier.getProducts().isEmpty()) {
                throw new IllegalArgumentException(
                        "Cannot delete supplier with assigned products"
                );
            }

            dao.delete(supplier, em);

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
