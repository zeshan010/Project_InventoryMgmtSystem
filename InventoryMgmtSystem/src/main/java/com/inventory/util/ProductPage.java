package com.inventory.util;

import com.inventory.entity.Product;
import java.util.List;

public class ProductPage {

    private final List<Product> products;
    private final long totalItems;
    private final int currentPage;
    private final int pageSize;
    private final int totalPages;

    public ProductPage(
            List<Product> products,
            long totalItems,
            int currentPage,
            int pageSize) {

        this.products = products;
        this.totalItems = totalItems;
        this.currentPage = currentPage;
        this.pageSize = pageSize;

        this.totalPages = Math.max(
                1,
                (int) Math.ceil((double) totalItems / pageSize)
        );
    }

    public List<Product> getProducts() {
        return products;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isHasPrevious() {
        return currentPage > 1;
    }

    public boolean isHasNext() {
        return currentPage < totalPages;
    }
}