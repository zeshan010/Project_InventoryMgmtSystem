package com.inventory.util;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class HibernateUtil {
    private static EntityManagerFactory factory;

    private HibernateUtil() {
    }

    public static void init() {
        if (factory == null) {
            factory = Persistence.createEntityManagerFactory("inventoryPU");
        }
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        if (factory == null) {
            throw new IllegalStateException("EntityManagerFactory is not initialized");
        }
        return factory;
    }

    public static void shutdown() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }
}
