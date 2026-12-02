
package com.inventory.dao;

import com.inventory.entity.Supplier;
import jakarta.persistence.EntityManager;

import java.util.List;

public class SupplierDAOImpl implements SupplierDAO {

    @Override
    public void save(Supplier supplier, EntityManager em) {
        em.persist(supplier);
    }

    @Override
    public List<Supplier> findAll(EntityManager em) {
        return em.createQuery(
                "SELECT s FROM Supplier s ORDER BY s.name",
                Supplier.class
        ).getResultList();
    }

    @Override
    public Supplier findById(Long id, EntityManager em) {
        return em.find(Supplier.class, id);
    }

    @Override
    public void delete(Supplier supplier, EntityManager em) {
        em.remove(supplier);
    }
}
