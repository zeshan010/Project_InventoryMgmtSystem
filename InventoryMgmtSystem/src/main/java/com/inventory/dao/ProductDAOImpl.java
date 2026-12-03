
package com.inventory.dao;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

import com.inventory.entity.Product;
import com.inventory.util.HibernateUtil;
import com.inventory.util.ProductPage;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class ProductDAOImpl implements ProductDAO {

    // Save product
    @Override
    public void save(Product product, EntityManager em) {
        em.persist(product);
    }

    // Get all products
    @Override
    public List<Product> findAll(EntityManager em) {
        return em.createQuery(
                "SELECT p FROM Product p " +
                "JOIN FETCH p.category " +
                "JOIN FETCH p.supplier " +
                "ORDER BY p.id DESC",
                Product.class
        ).getResultList();
    }

    // Find product by ID
    @Override
    public Product findById(Long id, EntityManager em) {
        List<Product> result = em.createQuery(
                "SELECT p FROM Product p " +
                "JOIN FETCH p.category " +
                "JOIN FETCH p.supplier " +
                "WHERE p.id = :id",
                Product.class
        )
        .setParameter("id", id)
        .getResultList();

        return result.isEmpty() ? null : result.get(0);
    }

    // Update product
    @Override
    public void update(Product product, EntityManager em) {
        em.merge(product);
    }

    // Delete product
    @Override
    public void delete(Long id, EntityManager em) {
        Product product = em.find(Product.class, id);

        if (product != null) {
            em.remove(product);
        }
    }

    // Search, filter, sort and paginate products
    @Override
    public ProductPage searchProducts(
            String keyword,
            Long categoryId,
            Long supplierId,
            String stockStatus,
            String sortBy,
            String sortDirection,
            int page,
            int pageSize) {

        Map<String, Object> parameters = new HashMap<>();

        StringBuilder where = new StringBuilder(" WHERE 1=1 ");

        // Search by product name or SKU
        if (keyword != null && !keyword.trim().isEmpty()) {
            where.append(
                " AND (LOWER(p.name) LIKE :keyword " +
                "OR LOWER(p.sku) LIKE :keyword) "
            );

            parameters.put(
                "keyword",
                "%" + keyword.trim().toLowerCase() + "%"
            );
        }

        // Category filter
        if (categoryId != null) {
            where.append(" AND p.category.id = :categoryId ");
            parameters.put("categoryId", categoryId);
        }

        // Supplier filter
        if (supplierId != null) {
            where.append(" AND p.supplier.id = :supplierId ");
            parameters.put("supplierId", supplierId);
        }

        // Stock status filter
        if ("LOW".equals(stockStatus)) {
            where.append(
                " AND p.quantityInStock > 0 " +
                "AND p.quantityInStock <= 10 "
            );
        } else if ("OUT".equals(stockStatus)) {
            where.append(" AND p.quantityInStock = 0 ");
        } else if ("IN_STOCK".equals(stockStatus)) {
            where.append(" AND p.quantityInStock > 10 ");
        }

        // Whitelist sort columns
        Map<String, String> allowedSortColumns = Map.of(
            "id", "p.id",
            "name", "p.name",
            "price", "p.price",
            "quantity", "p.quantityInStock",
            "sku", "p.sku"
        );

        String sortColumn = allowedSortColumns.getOrDefault(
            sortBy,
            "p.id"
        );

        String direction = "DESC".equalsIgnoreCase(sortDirection)
                ? "DESC"
                : "ASC";

        EntityManager em = HibernateUtil
                .getEntityManagerFactory()
                .createEntityManager();

        try {
            // Count matching products
            String countJpql =
                "SELECT COUNT(p) FROM Product p " + where;

            TypedQuery<Long> countQuery =
                em.createQuery(countJpql, Long.class);

            parameters.forEach(countQuery::setParameter);

            long totalItems = countQuery.getSingleResult();

            // Handle page numbers beyond the last available page
            int totalPages = Math.max(
                1,
                (int) Math.ceil((double) totalItems / pageSize)
            );

            int safePage = Math.min(page, totalPages);

            // Fetch requested page
            String dataJpql =
                "SELECT p FROM Product p " +
                "JOIN FETCH p.category " +
                "JOIN FETCH p.supplier " +
                where +
                " ORDER BY " + sortColumn + " " + direction +
                ", p.id ASC";

            TypedQuery<Product> dataQuery =
                em.createQuery(dataJpql, Product.class);

            parameters.forEach(dataQuery::setParameter);

            int offset = (safePage - 1) * pageSize;

            List<Product> products = dataQuery
                    .setFirstResult(offset)
                    .setMaxResults(pageSize)
                    .getResultList();

            return new ProductPage(
                products,
                totalItems,
                safePage,
                pageSize
            );

        } finally {
            em.close();
        }
    }
}
