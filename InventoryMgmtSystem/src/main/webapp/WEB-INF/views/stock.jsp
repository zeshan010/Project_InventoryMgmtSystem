<%@ page language="java"
         contentType="text/html;charset=UTF-8"
         pageEncoding="UTF-8"
         isELIgnored="false" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Stock Management</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">

<!-- Navigation Bar -->
<!-- Navigation Bar -->
<nav class="navbar navbar-expand-lg navbar-dark bg-dark">

    <div class="container-fluid">

        <a class="navbar-brand"
           href="${pageContext.request.contextPath}/products">
            Inventory Management
        </a>

        <button class="navbar-toggler"
                type="button"
                data-bs-toggle="collapse"
                data-bs-target="#mainNavbar"
                aria-controls="mainNavbar"
                aria-expanded="false"
                aria-label="Toggle navigation">

            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="mainNavbar">

            <ul class="navbar-nav me-auto">

                <!-- Dashboard Link -->
                <li class="nav-item">
                    <a href="${pageContext.request.contextPath}/dashboard"
                       class="btn btn-outline-primary">
                        Dashboard
                    </a>
                </li>

                <li class="nav-item">
                    <a class="nav-link"
                       href="${pageContext.request.contextPath}/products">
                        Products
                    </a>
                </li>

                <li class="nav-item">
                    <a class="nav-link"
                       href="${pageContext.request.contextPath}/categories">
                        Categories
                    </a>
                </li>

                <li class="nav-item">
                    <a class="nav-link"
                       href="${pageContext.request.contextPath}/stock">
                        Stock
                    </a>
                </li>

                <li class="nav-item">
                    <a class="nav-link active"
                       aria-current="page"
                       href="${pageContext.request.contextPath}/suppliers">
                        Suppliers
                    </a>
                </li>

            </ul>

            <!-- Display Logged-in User -->
            <c:if test="${not empty sessionScope.loggedInUser}">

                <span class="navbar-text me-3">
                    Signed in as
                    <strong>
                        <c:out value="${sessionScope.loggedInUser.username}"/>
                    </strong>
                    (<c:out value="${sessionScope.loggedInUser.role}"/>)
                </span>

            </c:if>

            <!-- Logout -->
            <form method="post"
                  action="${pageContext.request.contextPath}/logout"
                  class="d-inline">

                <button type="submit"
                        class="btn btn-outline-secondary">
                    Logout
                </button>

            </form>

        </div>
    </div>
</nav>

<div class="container mt-4">

    <h2 class="mb-3">Stock Management</h2>

    <a href="${pageContext.request.contextPath}/products"
       class="btn btn-secondary mb-3">
        Back to Products
    </a>

    <!-- Success Message -->
    <c:if test="${param.success == '1'}">
        <div class="alert alert-success" role="alert">
            Stock updated successfully.
        </div>
    </c:if>

    <!-- Error Message -->
    <c:if test="${not empty error}">
        <div class="alert alert-danger" role="alert">
            <c:out value="${error}"/>
        </div>
    </c:if>

    <!-- Adjust Stock Form -->
    <div class="card mb-4 shadow-sm">

        <div class="card-header">
            <strong>Adjust Stock</strong>
        </div>

        <div class="card-body">

            <form method="post"
                  action="${pageContext.request.contextPath}/stock">

                <div class="mb-3">
                    <label for="productId" class="form-label">
                        Product
                    </label>

                    <select id="productId"
                            name="productId"
                            class="form-select"
                            required>

                        <option value="">Select product</option>

                        <c:forEach var="product" items="${products}">
                            <option value="${product.id}">
                                <c:out value="${product.name}"/>
                                — Current stock: ${product.quantityInStock}
                            </option>
                        </c:forEach>

                    </select>
                </div>

                <div class="mb-3">
                    <label for="type" class="form-label">
                        Transaction Type
                    </label>

                    <select id="type"
                            name="type"
                            class="form-select"
                            required>

                        <option value="IN">Stock In</option>
                        <option value="OUT">Stock Out</option>

                    </select>
                </div>

                <div class="mb-3">
                    <label for="quantity" class="form-label">
                        Quantity
                    </label>

                    <input type="number"
                           id="quantity"
                           name="quantity"
                           class="form-control"
                           min="1"
                           required>
                </div>

                <div class="mb-3">
                    <label for="note" class="form-label">
                        Note
                    </label>

                    <input type="text"
                           id="note"
                           name="note"
                           class="form-control"
                           maxlength="255"
                           placeholder="e.g. Purchase invoice or sales reference">
                </div>

                <button type="submit" class="btn btn-primary">
                    Update Stock
                </button>

            </form>

        </div>
    </div>

    <!-- Recent Stock History -->
    <h3 class="mb-3">Recent Stock History</h3>

    <div class="table-responsive">

        <table class="table table-bordered table-striped table-hover bg-white">

            <thead class="table-dark">
                <tr>
                    <th>Date</th>
                    <th>Product</th>
                    <th>Type</th>
                    <th>Quantity</th>
                    <th>Previous</th>
                    <th>New Balance</th>
                    <th>Note</th>
                    <th>Performed By</th>
                </tr>
            </thead>

            <tbody>

                <c:forEach var="transaction" items="${transactions}">

                    <tr>

                        <td>
                            <c:out value="${transaction.transactionDate}"/>
                        </td>

                        <td>
                            <c:out value="${transaction.product.name}"/>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${transaction.type == 'IN'}">
                                    <span class="badge bg-success">IN</span>
                                </c:when>

                                <c:otherwise>
                                    <span class="badge bg-danger">OUT</span>
                                </c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <c:out value="${transaction.quantity}"/>
                        </td>

                        <td>
                            <c:out value="${transaction.previousQuantity}"/>
                        </td>

                        <td>
                            <c:out value="${transaction.newQuantity}"/>
                        </td>

                        <td>
                            <c:out value="${transaction.note}"/>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${not empty transaction.performedBy}">
                                    <c:out value="${transaction.performedBy.username}"/>
                                </c:when>

                                <c:otherwise>
                                    System / Previous Record
                                </c:otherwise>
                            </c:choose>
                        </td>

                    </tr>

                </c:forEach>

                <c:if test="${empty transactions}">
                    <tr>
                        <td colspan="8" class="text-center text-muted">
                            No stock transactions recorded yet.
                        </td>
                    </tr>
                </c:if>

            </tbody>

        </table>

    </div>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>