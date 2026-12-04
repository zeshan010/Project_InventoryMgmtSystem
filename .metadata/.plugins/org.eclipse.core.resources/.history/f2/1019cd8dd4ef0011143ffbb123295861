package com.inventory.dao;

import com.inventory.entity.PurchaseOrder;
import com.inventory.entity.SalesOrder;
import com.inventory.util.HibernateUtil;

import jakarta.persistence.EntityManager;

import java.util.List;

public class OrderDAO {

    public List<PurchaseOrder> findRecentPurchases() {
        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();

        try {
            return em.createQuery(
                    "SELECT DISTINCT po FROM PurchaseOrder po " +
                    "JOIN FETCH po.supplier " +
                    "ORDER BY po.createdAt DESC",
                    PurchaseOrder.class
            )
            .setMaxResults(100)
            .getResultList();

        } finally {
            em.close();
        }
    }

    public List<SalesOrder> findRecentSales() {
        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();

        try {
            return em.createQuery(
                    "SELECT DISTINCT so FROM SalesOrder so " +
                    "JOIN FETCH so.customer " +
                    "ORDER BY so.createdAt DESC",
                    SalesOrder.class
            )
            .setMaxResults(100)
            .getResultList();

        } finally {
            em.close();
        }
    }
}