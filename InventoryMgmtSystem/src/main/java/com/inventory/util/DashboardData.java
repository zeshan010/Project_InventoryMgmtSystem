package com.inventory.util;

import com.inventory.entity.Product;
import com.inventory.entity.StockTransaction;

import java.math.BigDecimal;
import java.util.List;

public class DashboardData {

    private long productCount;
    private long categoryCount;
    private long supplierCount;
    private long totalUnits;
    private BigDecimal inventoryValue;
    private long lowStockCount;

    private List<Product> lowStockProducts;
    private List<StockTransaction> recentTransactions;

    public long getProductCount() {
        return productCount;
    }

    public void setProductCount(long productCount) {
        this.productCount = productCount;
    }

    public long getCategoryCount() {
        return categoryCount;
    }

    public void setCategoryCount(long categoryCount) {
        this.categoryCount = categoryCount;
    }

    public long getSupplierCount() {
        return supplierCount;
    }

    public void setSupplierCount(long supplierCount) {
        this.supplierCount = supplierCount;
    }

    public long getTotalUnits() {
        return totalUnits;
    }

    public void setTotalUnits(long totalUnits) {
        this.totalUnits = totalUnits;
    }

    public BigDecimal getInventoryValue() {
        return inventoryValue;
    }

    public void setInventoryValue(BigDecimal inventoryValue) {
        this.inventoryValue = inventoryValue;
    }

    public long getLowStockCount() {
        return lowStockCount;
    }

    public void setLowStockCount(long lowStockCount) {
        this.lowStockCount = lowStockCount;
    }

    public List<Product> getLowStockProducts() {
        return lowStockProducts;
    }

    public void setLowStockProducts(List<Product> lowStockProducts) {
        this.lowStockProducts = lowStockProducts;
    }

    public List<StockTransaction> getRecentTransactions() {
        return recentTransactions;
    }

    public void setRecentTransactions(
            List<StockTransaction> recentTransactions) {
        this.recentTransactions = recentTransactions;
    }
}