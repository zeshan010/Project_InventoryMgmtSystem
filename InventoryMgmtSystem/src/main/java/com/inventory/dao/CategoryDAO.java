package com.inventory.dao;

import com.inventory.entity.Category;
import jakarta.persistence.EntityManager;

import java.util.List;

public interface CategoryDAO {

    void save(Category category, EntityManager em);

    List<Category> findAll(EntityManager em);

    Category findById(Long id, EntityManager em);

    void delete(Category category, EntityManager em);
}
