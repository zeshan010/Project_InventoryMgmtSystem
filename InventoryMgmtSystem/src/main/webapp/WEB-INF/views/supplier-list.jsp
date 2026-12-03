<%@ page language="java"
         contentType="text/html;charset=UTF-8"
         pageEncoding="UTF-8"
         isELIgnored="false" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Supplier Management</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">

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

    <h2>Supplier Management</h2>

    <!-- Add Supplier -->
    <div class="card my-4 shadow-sm">

        <div class="card-body">

            <h5 class="card-title">Add Supplier</h5>

            <form action="${pageContext.request.contextPath}/suppliers"
                  method="post">

                <div class="mb-3">

                    <label for="name" class="form-label">
                        Supplier Name
                    </label>

                    <input type="text"
                           id="name"
                           name="name"
                           class="form-control"
                           maxlength="100"
                           required>

                </div>

                <div class="mb-3">

                    <label for="email" class="form-label">
                        Email
                    </label>

                    <input type="email"
                           id="email"
                           name="email"
                           class="form-control"
                           maxlength="100">

                </div>

                <div class="mb-3">

                    <label for="phone" class="form-label">
                        Phone
                    </label>

                    <input type="text"
                           id="phone"
                           name="phone"
                           class="form-control"
                           maxlength="20">

                </div>

                <button type="submit" class="btn btn-primary">
                    Add Supplier
                </button>

            </form>

        </div>
    </div>


    <!-- Supplier List -->
    <div class="table-responsive">

        <table class="table table-bordered table-striped table-hover bg-white">

            <thead class="table-dark">

                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Action</th>
                </tr>

            </thead>

            <tbody>

                <c:forEach var="supplier" items="${suppliers}">

                    <tr>

                        <td>
                            <c:out value="${supplier.id}"/>
                        </td>

                        <td>
                            <c:out value="${supplier.name}"/>
                        </td>

                        <td>
                            <c:out value="${supplier.email}"/>
                        </td>

                        <td>
                            <c:out value="${supplier.phone}"/>
                        </td>

                        <td>

                            <form action="${pageContext.request.contextPath}/suppliers"
                                  method="post"
                                  onsubmit="return confirm('Delete supplier?');">

                                <input type="hidden"
                                       name="action"
                                       value="delete">

                                <input type="hidden"
                                       name="id"
                                       value="${supplier.id}">

                                <button type="submit"
                                        class="btn btn-danger btn-sm">
                                    Delete
                                </button>

                            </form>

                        </td>

                    </tr>

                </c:forEach>

                <c:if test="${empty suppliers}">

                    <tr>

                        <td colspan="5"
                            class="text-center text-muted">
                            No suppliers found.
                        </td>

                    </tr>

                </c:if>

            </tbody>

        </table>

    </div>


    <!-- Back to Products -->
    <a href="${pageContext.request.contextPath}/products"
       class="btn btn-secondary mt-3">
        Back to Products
    </a>

</div>


<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js">
</script>

</body>
</html>
