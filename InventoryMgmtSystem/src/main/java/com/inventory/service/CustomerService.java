
package com.inventory.service;

import com.inventory.entity.Customer;
import com.inventory.util.HibernateUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;

public class CustomerService {

    public List<Customer> findAllCustomers() {

        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();

        try {

            return em.createQuery(
                    "SELECT c FROM Customer c ORDER BY c.name",
                    Customer.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    public void addCustomer(
            String name,
            String phone,
            String email,
            String address) {

        // Java 8 compatible blank-string validation
        if (name == null || name.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Customer name is required."
            );
        }

        name = name.trim();

        if (name.length() > 100) {

            throw new IllegalArgumentException(
                    "Customer name is too long."
            );
        }

        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {

            tx.begin();

            em.persist(new Customer(
                    name,
                    phone,
                    email,
                    address
            ));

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
