<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>

<html>

<head>

    <meta charset="UTF-8">

    <title>Product Form</title>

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

<div class="container mt-5">

    <div class="card shadow-sm mx-auto" style="max-width: 600px;">

        <div class="card-header bg-primary text-white">

            <h4 class="mb-0">

                <c:choose>

                    <c:when test="${not empty product}">

                        Edit Product

                    </c:when>

                    <c:otherwise>

                        Add New Product

                    </c:otherwise>

                </c:choose>

            </h4>

        </div>

        <div class="card-body">

            <c:if test="${not empty error}">

                <div class="alert alert-danger">

                    <c:out value="${error}"/>

                </div>

            </c:if>

            <form action="${pageContext.request.contextPath}/products"

                  method="post">

                <input type="hidden"

                       name="id"

                       value="${product.id}">

                <!-- Product Name -->

                <div class="mb-3">

                    <label class="form-label">

                        Product Name

                    </label>

                    <input type="text"

                           name="name"

                           class="form-control"

                           value="${product.name}"

                           maxlength="100"

                           required>

                </div>

                <!-- SKU -->

                <div class="mb-3">

                    <label class="form-label">

                        SKU

                    </label>

                    <input type="text"

                           name="sku"

                           class="form-control"

                           value="${product.sku}"

                           maxlength="50"

                           required>

                </div>

                <!-- Category Dropdown -->

                <div class="mb-3">

                    <label class="form-label">

                        Category

                    </label>

                    <select name="categoryId"

                            class="form-select"

                            required>

                        <option value="">

                            Select Category

                        </option>

                        <c:forEach var="category"

                                   items="${categories}">

                            <option value="${category.id}"

                                ${product.category.id == category.id

                                    ? 'selected' : ''}>

                                <c:out value="${category.name}"/>

                            </option>

                        </c:forEach>

                    </select>

                </div>

                <!-- Supplier Dropdown -->

                <div class="mb-3">

                    <label class="form-label">

                        Supplier

                    </label>

                    <select name="supplierId"

                            class="form-select"

                            required>

                        <option value="">

                            Select Supplier

                        </option>

                        <c:forEach var="supplier"

                                   items="${suppliers}">

                            <option value="${supplier.id}"

                                ${product.supplier.id == supplier.id

                                    ? 'selected' : ''}>

                                <c:out value="${supplier.name}"/>

                            </option>

                        </c:forEach>

                    </select>

                </div>

                <!-- Price -->

                <div class="mb-3">

                    <label class="form-label">

                        Price

                    </label>

                    <input type="number"

                           name="price"

                           class="form-control"

                           value="${product.price}"

                           min="0.01"

                           step="0.01"

                           required>

                </div>

                <!-- Stock Management -->

                <c:choose>


                    <c:when test="${not empty product}">

                        <div class="mb-3">

                            <label class="form-label">

                                Current Stock

                            </label>

                            <input type="number"

                                   class="form-control"

                                   value="${product.quantityInStock}"

                                   readonly>

                        </div>

                        <p class="text-muted">

                            Use Stock Management to adjust inventory quantity.

                        </p>

                    </c:when>


                    <c:otherwise>

                        <div class="mb-3">

                            <label class="form-label">

                                Initial Stock

                            </label>

                            <input type="number"

                                   name="quantityInStock"

                                   class="form-control"

                                   value="0"

                                   min="0"

                                   step="1"

                                   required>

                        </div>

                    </c:otherwise>

                </c:choose>

                <!-- Buttons -->

                <div class="d-flex gap-2">

                    <button type="submit"

                            class="btn btn-success">

                        Save Product

                    </button>

                    <a href="${pageContext.request.contextPath}/products"

                       class="btn btn-secondary">

                        Cancel

                    </a>

                </div>

            </form>

        </div>

    </div>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>

</html>
