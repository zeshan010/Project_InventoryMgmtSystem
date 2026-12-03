<%@ page contentType="text/html;charset=UTF-8" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>

<head>
    <meta charset="UTF-8">
    <title>Product Management</title>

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

    <div class="d-flex justify-content-between align-items-center mb-4">

        <h2>Product Management</h2>

        <a href="${pageContext.request.contextPath}/products?action=new"
           class="btn btn-primary">
            Add Product
        </a>

    </div>

    <!-- Success message -->
    <c:if test="${param.success == 'true'}">
        <div class="alert alert-success">
            Product saved successfully!
        </div>
    </c:if>

    <!-- Delete message -->
    <c:if test="${param.deleted == 'true'}">
        <div class="alert alert-success">
            Product deleted successfully!
        </div>
    </c:if>

    <div class="card shadow-sm">

        <div class="card-body">

            <div class="table-responsive">

                <table class="table table-bordered table-hover">

                    <thead class="table-dark">
                    <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>SKU</th>
                        <th>Category</th>
                        <th>Supplier</th>
                        <th>Price</th>
                        <th>Quantity</th>
                        <th>Actions</th>
                    </tr>
                    </thead>

                    <tbody>

                    <c:forEach var="product" items="${products}">

                        <tr>

                            <!-- Product ID -->
                            <td>
                                <c:out value="${product.id}"/>
                            </td>

                            <!-- Product Name -->
                            <td>
                                <c:out value="${product.name}"/>
                            </td>

                            <!-- SKU -->
                            <td>
                                <c:out value="${product.sku}"/>
                            </td>

                            <!-- Category -->
                            <td>
                                <c:out value="${product.category.name}"/>
                            </td>

                            <!-- Supplier -->
                            <td>
                                <c:out value="${product.supplier.name}"/>
                            </td>

                            <!-- Price -->
                            <td>
                                ₹<c:out value="${product.price}"/>
                            </td>

                            <!-- Quantity -->
                            <td>
                                <c:out value="${product.quantityInStock}"/>
                            </td>

                            <!-- Actions -->
                            <td>

                                <a href="${pageContext.request.contextPath}/products?action=edit&id=${product.id}"
                                   class="btn btn-warning btn-sm">
                                    Edit
                                </a>

                                <form action="${pageContext.request.contextPath}/products"
                                      method="post"
                                      class="d-inline"
                                      onsubmit="return confirm('Are you sure you want to delete this product?');">

                                    <input type="hidden"
                                           name="action"
                                           value="delete">

                                    <input type="hidden"
                                           name="id"
                                           value="${product.id}">

                                    <button type="submit"
                                            class="btn btn-danger btn-sm">
                                        Delete
                                    </button>

                                </form>

                            </td>

                        </tr>

                    </c:forEach>

                    <!-- Empty product list -->
                    <c:if test="${empty products}">
                        <tr>
                            <td colspan="8" class="text-center">
                                No products found.
                            </td>
                        </tr>
                    </c:if>

                    </tbody>

                </table>

            </div>

        </div>
    </div>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>
