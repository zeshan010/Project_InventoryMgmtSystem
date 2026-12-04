<%@ page language="java"
         contentType="text/html;charset=UTF-8"
         pageEncoding="UTF-8"
         isELIgnored="false" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html>

<head>
    <title>Inventory Dashboard</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="container-fluid p-4">

<!-- Dashboard Header and Navigation -->
<div class="d-flex justify-content-between align-items-center mb-4">

    <h2>Inventory Dashboard</h2>

    <div class="d-flex gap-2 flex-wrap">

        <a href="${pageContext.request.contextPath}/products"
           class="btn btn-outline-primary">
            Products
        </a>

        <a href="${pageContext.request.contextPath}/stock"
           class="btn btn-primary">
            Stock Management
        </a>

        <!-- Sales Link -->
        <a href="${pageContext.request.contextPath}/sales"
           class="btn btn-outline-primary">
            Sales
        </a>

        <!-- Purchases Link: ADMIN Only -->
        <c:if test="${sessionScope.loggedInUser.role == 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/purchases"
               class="btn btn-outline-primary">
                Purchases
            </a>
        </c:if>

    </div>

</div>

<!-- Summary Cards -->
<div class="row g-3 mb-4">

    <div class="col-md-3">
        <div class="card">
            <div class="card-body">
                <h6 class="text-muted">Products</h6>
                <h3>${dashboard.productCount}</h3>
            </div>
        </div>
    </div>

    <div class="col-md-3">
        <div class="card">
            <div class="card-body">
                <h6 class="text-muted">Categories</h6>
                <h3>${dashboard.categoryCount}</h3>
            </div>
        </div>
    </div>

    <div class="col-md-3">
        <div class="card">
            <div class="card-body">
                <h6 class="text-muted">Suppliers</h6>
                <h3>${dashboard.supplierCount}</h3>
            </div>
        </div>
    </div>

    <div class="col-md-3">
        <div class="card">
            <div class="card-body">
                <h6 class="text-muted">Units in Stock</h6>
                <h3>${dashboard.totalUnits}</h3>
            </div>
        </div>
    </div>

</div>

<!-- Inventory Value and Low Stock Summary -->
<div class="row g-3 mb-4">

    <div class="col-md-6">
        <div class="card">
            <div class="card-body">
                <h6 class="text-muted">Estimated Inventory Value</h6>

                <h3>
                    <fmt:formatNumber
                        value="${dashboard.inventoryValue}"
                        type="number"
                        minFractionDigits="2"
                        maxFractionDigits="2"/>
                </h3>

            </div>
        </div>
    </div>

    <div class="col-md-6">
        <div class="card">
            <div class="card-body">
                <h6 class="text-muted">Low-Stock Products</h6>

                <h3 class="text-danger">
                    ${dashboard.lowStockCount}
                </h3>

                <small class="text-muted">
                    Low stock means 10 or fewer units.
                </small>

            </div>
        </div>
    </div>

</div>

<!-- Low-Stock Products -->
<div class="card mb-4">

    <div class="card-header">
        <h5 class="mb-0">Low-Stock Alerts</h5>
    </div>

    <div class="card-body table-responsive">

        <table class="table table-striped">

            <thead>
                <tr>
                    <th>Product</th>
                    <th>SKU</th>
                    <th>Quantity</th>
                </tr>
            </thead>

            <tbody>

                <c:forEach var="product"
                           items="${dashboard.lowStockProducts}">

                    <tr>
                        <td>
                            <c:out value="${product.name}"/>
                        </td>

                        <td>
                            <c:out value="${product.sku}"/>
                        </td>

                        <td>
                            <span class="badge bg-danger">
                                ${product.quantityInStock}
                            </span>
                        </td>
                    </tr>

                </c:forEach>

                <c:if test="${empty dashboard.lowStockProducts}">
                    <tr>
                        <td colspan="3" class="text-center">
                            No low-stock products.
                        </td>
                    </tr>
                </c:if>

            </tbody>

        </table>

    </div>

</div>

<!-- Recent Stock Transactions -->
<div class="card">

    <div class="card-header">
        <h5 class="mb-0">Recent Stock Movements</h5>
    </div>

    <div class="card-body table-responsive">

        <table class="table table-bordered">

            <thead>
                <tr>
                    <th>Date</th>
                    <th>Product</th>
                    <th>Type</th>
                    <th>Quantity</th>
                    <th>New Balance</th>
                    <th>Performed By</th>
                </tr>
            </thead>

            <tbody>

                <c:forEach var="transaction"
                           items="${dashboard.recentTransactions}">

                    <tr>

                        <td>${transaction.transactionDate}</td>

                        <td>
                            <c:out value="${transaction.product.name}"/>
                        </td>

                        <td>
                            <c:out value="${transaction.type}"/>
                        </td>

                        <td>${transaction.quantity}</td>

                        <td>${transaction.newQuantity}</td>

                        <td>

                            <c:choose>

                                <c:when test="${not empty transaction.performedBy}">
                                    <c:out value="${transaction.performedBy.username}"/>
                                </c:when>

                                <c:otherwise>
                                    Previous Record
                                </c:otherwise>

                            </c:choose>

                        </td>

                    </tr>

                </c:forEach>

                <c:if test="${empty dashboard.recentTransactions}">
                    <tr>
                        <td colspan="6" class="text-center">
                            No stock movements yet.
                        </td>
                    </tr>
                </c:if>

            </tbody>

        </table>

    </div>

</div>

</body>
</html>
```