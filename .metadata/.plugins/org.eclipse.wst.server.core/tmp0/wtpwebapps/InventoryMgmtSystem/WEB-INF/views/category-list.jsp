<%@ page language="java"
         contentType="text/html;charset=UTF-8"
         pageEncoding="UTF-8"
         isELIgnored="false" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <title>Category Management</title>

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

    <h2>Category Management</h2>

    <div class="card my-4">
        <div class="card-body">

            <h5>Add Category</h5>

            <form action="${pageContext.request.contextPath}/categories"
                  method="post">

                <div class="mb-3">
                    <label class="form-label">Name</label>

                    <input type="text"
                           name="name"
                           class="form-control"
                           maxlength="100"
                           required>
                </div>

                <div class="mb-3">
                    <label class="form-label">Description</label>

                    <input type="text"
                           name="description"
                           class="form-control"
                           maxlength="255">
                </div>

                <button class="btn btn-primary">
                    Add Category
                </button>

            </form>

        </div>
    </div>

    <table class="table table-bordered bg-white">

        <thead class="table-dark">
        <tr>
            <th>ID</th>
            <th colspan="2">Name / Description</th>
            <th>Action</th>
        </tr>
        </thead>

        <tbody>

        <c:forEach var="category" items="${categories}">
            <tr>

                <td>
                    <c:out value="${category.id}"/>
                </td>

                <!-- Edit Category Form -->
                <td colspan="2">

                    <form action="${pageContext.request.contextPath}/categories"
                          method="post"
                          class="d-flex gap-2">

                        <input type="hidden"
                               name="action"
                               value="update">

                        <input type="hidden"
                               name="id"
                               value="${category.id}">

                        <input type="text"
                               name="name"
                               value="${category.name}"
                               class="form-control"
                               maxlength="100"
                               required>

                        <input type="text"
                               name="description"
                               value="${category.description}"
                               class="form-control"
                               maxlength="255">

                        <button class="btn btn-warning btn-sm">
                            Update
                        </button>

                    </form>

                </td>

                <!-- Delete Category -->
                <td>
                    <form action="${pageContext.request.contextPath}/categories"
                          method="post"
                          onsubmit="return confirm('Delete category?');">

                        <input type="hidden"
                               name="action"
                               value="delete">

                        <input type="hidden"
                               name="id"
                               value="${category.id}">

                        <button class="btn btn-danger btn-sm">
                            Delete
                        </button>

                    </form>
                </td>

            </tr>
        </c:forEach>

        </tbody>

    </table>

    <a href="${pageContext.request.contextPath}/products"
       class="btn btn-secondary">
        Back to Products
    </a>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>
