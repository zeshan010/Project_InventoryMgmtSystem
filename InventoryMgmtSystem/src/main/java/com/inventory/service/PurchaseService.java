
package com.inventory.service;

import com.inventory.entity.*;
import com.inventory.util.HibernateUtil;
import com.inventory.util.OrderLineRequest;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class PurchaseService {

    public Long createDraft(
            Long supplierId,
            Long userId,
            List<OrderLineRequest> lines) {

        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException(
                    "A purchase order must contain at least one product."
            );
        }

        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Supplier supplier = em.find(Supplier.class, supplierId);
            AppUser user = em.find(AppUser.class, userId);

            if (supplier == null || user == null || !user.isActive()) {
                throw new IllegalArgumentException(
                        "Invalid supplier or user."
                );
            }

            PurchaseOrder order = new PurchaseOrder();
            order.setSupplier(supplier);
            order.setCreatedBy(user);

            Set<Long> productIds = new HashSet<>();

            for (OrderLineRequest line : lines) {

                validateLine(line, productIds);

                Product product = em.find(
                        Product.class,
                        line.getProductId()
                );

                if (product == null) {
                    throw new IllegalArgumentException(
                            "Product not found: " + line.getProductId()
                    );
                }

                order.addItem(new PurchaseOrderItem(
                        product,
                        line.getQuantity(),
                        line.getUnitPrice()
                ));
            }

            order.calculateTotal();
            em.persist(order);

            tx.commit();

            return order.getId();

        } catch (RuntimeException e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    public void receivePurchase(Long orderId, Long userId) {

        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            PurchaseOrder order = em.find(
                    PurchaseOrder.class,
                    orderId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (order == null) {
                throw new IllegalArgumentException(
                        "Purchase order not found."
                );
            }

            if (order.getStatus() != PurchaseStatus.DRAFT) {
                throw new IllegalStateException(
                        "Only draft purchases can be received."
                );
            }

            AppUser user = em.find(AppUser.class, userId);

            if (user == null || !user.isActive()) {
                throw new IllegalArgumentException("Invalid user.");
            }

            List<PurchaseOrderItem> items = order.getItems();

            if (items.isEmpty()) {
                throw new IllegalStateException(
                        "Purchase order has no items."
                );
            }

            List<PurchaseOrderItem> sortedItems = items.stream()
                    .sorted((a, b) ->
                            a.getProduct().getId().compareTo(
                                    b.getProduct().getId()
                            ))
                    .collect(Collectors.toList());

            for (PurchaseOrderItem item : sortedItems) {

                Product product = em.find(
                        Product.class,
                        item.getProduct().getId(),
                        LockModeType.PESSIMISTIC_WRITE
                );

                int previous = product.getQuantityInStock();

                int updated = Math.addExact(
                        previous,
                        item.getQuantity()
                );

                product.setQuantityInStock(updated);

                StockTransaction history = new StockTransaction(
                        product,
                        StockTransactionType.IN,
                        item.getQuantity(),
                        previous,
                        updated,
                        "Purchase Order #" + order.getId()
                );

                history.setPerformedBy(user);
                em.persist(history);
            }

            order.setStatus(PurchaseStatus.RECEIVED);
            order.setReceivedAt(LocalDateTime.now());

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

    private void validateLine(
            OrderLineRequest line,
            Set<Long> productIds) {

        if (line == null
                || line.getProductId() == null
                || line.getProductId() <= 0
                || line.getQuantity() <= 0
                || line.getUnitPrice() == null
                || line.getUnitPrice().signum() < 0) {

            throw new IllegalArgumentException(
                    "Invalid purchase order line."
            );
        }

        if (!productIds.add(line.getProductId())) {
            throw new IllegalArgumentException(
                    "A product can only appear once in an order."
            );
        }
    }

    // Find recent purchase orders
    public List<PurchaseOrder> findRecentPurchases() {
        return new com.inventory.dao.OrderDAO().findRecentPurchases();
    }
}
