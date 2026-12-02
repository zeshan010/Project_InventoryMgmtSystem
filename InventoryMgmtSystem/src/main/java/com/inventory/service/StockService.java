
package com.inventory.service;

import com.inventory.entity.AppUser;
import com.inventory.entity.Product;
import com.inventory.entity.StockTransaction;
import com.inventory.entity.StockTransactionType;
import com.inventory.util.HibernateUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;

import java.util.List;

public class StockService {

    public void adjustStock(
            Long productId,
            StockTransactionType type,
            int quantity,
            String note,
            Long performedByUserId) {

        if (productId == null) {
            throw new IllegalArgumentException(
                    "Please select a product."
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                    "Invalid stock transaction type."
            );
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero."
            );
        }

        if (performedByUserId == null) {
            throw new IllegalArgumentException(
                    "Invalid user."
            );
        }

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            // Lock product row during stock adjustment.
            Product product = em.find(
                    Product.class,
                    productId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (product == null) {
                throw new IllegalArgumentException(
                        "Product not found."
                );
            }

            // Load and validate the user performing the transaction.
            AppUser performedBy = em.find(
                    AppUser.class,
                    performedByUserId
            );

            if (performedBy == null || !performedBy.isActive()) {
                throw new IllegalArgumentException(
                        "Invalid user."
                );
            }

            int previousQuantity = product.getQuantityInStock();
            int newQuantity;

            if (type == StockTransactionType.IN) {
                newQuantity = Math.addExact(
                        previousQuantity,
                        quantity
                );
            } else {
                if (quantity > previousQuantity) {
                    throw new IllegalArgumentException(
                            "Not enough stock. Available quantity: "
                                    + previousQuantity
                    );
                }

                newQuantity = previousQuantity - quantity;
            }

            // Update product stock.
            product.setQuantityInStock(newQuantity);

            // Create stock transaction record.
            StockTransaction stockTransaction =
                    new StockTransaction(
                            product,
                            type,
                            quantity,
                            previousQuantity,
                            newQuantity,
                            note
                    );

            // Record the user who performed the adjustment.
            stockTransaction.setPerformedBy(performedBy);

            em.persist(stockTransaction);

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

    public List<StockTransaction> findRecentTransactions() {

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        try {
            return em.createQuery(
                    "SELECT st FROM StockTransaction st " +
                    "JOIN FETCH st.product " +
                    "LEFT JOIN FETCH st.performedBy " +
                    "ORDER BY st.transactionDate DESC, st.id DESC",
                    StockTransaction.class
            )
            .setMaxResults(100)
            .getResultList();

        } finally {
            em.close();
        }
    }
}