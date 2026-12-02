package com.inventory.dao;

import com.inventory.entity.Supplier;
import jakarta.persistence.EntityManager;
import java.util.List;

public interface SupplierDAO {

    void save(Supplier supplier, EntityManager em);

    List<Supplier> findAll(EntityManager em);

    Supplier findById(Long id, EntityManager em);

    void delete(Supplier supplier, EntityManager em);
}
