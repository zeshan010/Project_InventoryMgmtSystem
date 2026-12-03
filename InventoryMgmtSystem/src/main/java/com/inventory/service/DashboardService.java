package com.inventory.service;

import com.inventory.entity.Product;
import com.inventory.entity.StockTransaction;
import com.inventory.util.DashboardData;
import com.inventory.util.HibernateUtil;

import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.util.List;

public class DashboardService {

    private static final int LOW_STOCK_THRESHOLD = 10;

    public DashboardData loadDashboard() {
        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();

        try {
            DashboardData data = new DashboardData();

            data.setProductCount(
                    em.createQuery(
                            "SELECT COUNT(p) FROM Product p",
                            Long.class
                    ).getSingleResult()
            );

            data.setCategoryCount(
                    em.createQuery(
                            "SELECT COUNT(c) FROM Category c",
                            Long.class
                    ).getSingleResult()
            );

            data.setSupplierCount(
                    em.createQuery(
                            "SELECT COUNT(s) FROM Supplier s",
                            Long.class
                    ).getSingleResult()
            );

            Long totalUnits = em.createQuery(
                    "SELECT COALESCE(SUM(p.quantityInStock), 0) " +
                    "FROM Product p",
                    Long.class
            ).getSingleResult();

            data.setTotalUnits(totalUnits);

            BigDecimal inventoryValue = em.createQuery(
                    "SELECT COALESCE(SUM(p.price * p.quantityInStock), 0) " +
                    "FROM Product p",
                    BigDecimal.class
            ).getSingleResult();

            data.setInventoryValue(inventoryValue);

            Long lowStockCount = em.createQuery(
                    "SELECT COUNT(p) FROM Product p " +
                    "WHERE p.quantityInStock <= :threshold",
                    Long.class
            )
            .setParameter("threshold", LOW_STOCK_THRESHOLD)
            .getSingleResult();

            data.setLowStockCount(lowStockCount);

            List<Product> lowStockProducts = em.createQuery(
                    "SELECT p FROM Product p " +
                    "WHERE p.quantityInStock <= :threshold " +
                    "ORDER BY p.quantityInStock ASC",
                    Product.class
            )
            .setParameter("threshold", LOW_STOCK_THRESHOLD)
            .setMaxResults(20)
            .getResultList();

            data.setLowStockProducts(lowStockProducts);

            List<StockTransaction> recentTransactions =
                    em.createQuery(
                            "SELECT st FROM StockTransaction st " +
                            "JOIN FETCH st.product " +
                            "LEFT JOIN FETCH st.performedBy " +
                            "ORDER BY st.transactionDate DESC, st.id DESC",
                            StockTransaction.class
                    )
                    .setMaxResults(10)
                    .getResultList();

            data.setRecentTransactions(recentTransactions);

            return data;

        } finally {
            em.close();
        }
    }
}