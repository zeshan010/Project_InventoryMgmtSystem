package com.inventory.service;

import com.inventory.entity.*;
import com.inventory.util.HibernateUtil;
import com.inventory.util.OrderLineRequest;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class SalesService {

    public Long createDraft(
            Long customerId,
            Long userId,
            List<OrderLineRequest> lines) {

        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException(
                    "A sales order must contain at least one product."
            );
        }

        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            Customer customer = em.find(Customer.class, customerId);
            AppUser user = em.find(AppUser.class, userId);

            if (customer == null || user == null || !user.isActive()) {
                throw new IllegalArgumentException(
                        "Invalid customer or user."
                );
            }

            SalesOrder order = new SalesOrder();

            order.setCustomer(customer);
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

                // Use the product price stored on the server.
                order.addItem(new SalesOrderItem(
                        product,
                        line.getQuantity(),
                        product.getPrice()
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

    public void completeSale(Long orderId, Long userId) {

        EntityManager em = HibernateUtil.getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            SalesOrder order = em.find(
                    SalesOrder.class,
                    orderId,
                    LockModeType.PESSIMISTIC_WRITE
            );

            if (order == null) {
                throw new IllegalArgumentException(
                        "Sales order not found."
                );
            }

            if (order.getStatus() != SalesStatus.DRAFT) {
                throw new IllegalStateException(
                        "Only draft sales orders can be completed."
                );
            }

            AppUser user = em.find(AppUser.class, userId);

            if (user == null || !user.isActive()) {
                throw new IllegalArgumentException("Invalid user.");
            }

            List<SalesOrderItem> items = order.getItems();

            if (items.isEmpty()) {
                throw new IllegalStateException(
                        "Sales order has no items."
                );
            }

            // Java 8 compatible sorting and collection.
            List<SalesOrderItem> sortedItems = items.stream()
                    .sorted((a, b) ->
                            a.getProduct().getId().compareTo(
                                    b.getProduct().getId()
                            ))
                    .collect(Collectors.toList());

            for (SalesOrderItem item : sortedItems) {

                Product product = em.find(
                        Product.class,
                        item.getProduct().getId(),
                        LockModeType.PESSIMISTIC_WRITE
                );

                if (product == null) {
                    throw new IllegalStateException(
                            "Product not found for sales order item."
                    );
                }

                int previous = product.getQuantityInStock();

                if (item.getQuantity() > previous) {
                    throw new IllegalStateException(
                            "Insufficient stock for "
                                    + product.getName()
                                    + ". Available: " + previous
                    );
                }

                int updated = previous - item.getQuantity();

                product.setQuantityInStock(updated);

                StockTransaction history = new StockTransaction(
                        product,
                        StockTransactionType.OUT,
                        item.getQuantity(),
                        previous,
                        updated,
                        "Sales Order #" + order.getId()
                );

                history.setPerformedBy(user);

                em.persist(history);
            }

            order.setStatus(SalesStatus.COMPLETED);

            order.setCompletedAt(LocalDateTime.now());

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
                    "Invalid sales order line."
            );
        }

        if (!productIds.add(line.getProductId())) {
            throw new IllegalArgumentException(
                    "A product can only appear once in an order."
            );
        }
    }

    // Find recent sales orders
    public List<SalesOrder> findRecentSales() {

        return new com.inventory.dao.OrderDAO().findRecentSales();
    }
}
