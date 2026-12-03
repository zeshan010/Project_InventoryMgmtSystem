
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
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

                <li class="nav-item">
                    <a href="${pageContext.request.contextPath}/dashboard"
                       class="nav-link">
                        Dashboard
                    </a>
                </li>

                <li class="nav-item">
                    <a href="${pageContext.request.contextPath}/products"
                       class="nav-link active"
                       aria-current="page">
                        Products
                    </a>
                </li>

                <li class="nav-item">
                    <a href="${pageContext.request.contextPath}/categories"
                       class="nav-link">
                        Categories
                    </a>
                </li>

                <li class="nav-item">
                    <a href="${pageContext.request.contextPath}/stock"
                       class="nav-link">
                        Stock
                    </a>
                </li>

            </ul>

            <!-- Logged-in User -->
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
                        class="btn btn-outline-light">
                    Logout
                </button>

            </form>

        </div>

    </div>

</nav>


<div class="container-fluid p-4">

    <!-- Page Header -->
    <div class="d-flex justify-content-between align-items-center mb-4">

        <h2>Product Management</h2>

        <div>

            <a href="${pageContext.request.contextPath}/dashboard"
               class="btn btn-outline-secondary">
                Dashboard
            </a>

            <a href="${pageContext.request.contextPath}/stock"
               class="btn btn-outline-primary">
                Stock Management
            </a>

            <c:if test="${sessionScope.loggedInUser.role == 'ADMIN'}">

                <a href="${pageContext.request.contextPath}/products?action=new"
                   class="btn btn-success">
                    Add Product
                </a>

            </c:if>

        </div>

    </div>


    <!-- Success Messages -->

    <c:if test="${param.success == 'true'}">

        <div class="alert alert-success">
            Product saved successfully!
        </div>

    </c:if>

    <c:if test="${param.deleted == 'true'}">

        <div class="alert alert-success">
            Product deleted successfully!
        </div>

    </c:if>


    <!-- Search and Filters -->

    <div class="card mb-4">

        <div class="card-header">
            Search and Filter Products
        </div>

        <div class="card-body">

            <form method="get"
                  action="${pageContext.request.contextPath}/products">

                <div class="row g-3">

                    <!-- Keyword -->
                    <div class="col-md-3">

                        <label class="form-label">
                            Search Name / SKU
                        </label>

                        <input type="text"
                               name="keyword"
                               class="form-control"
                               value="<c:out value='${keyword}'/>"
                               placeholder="Enter product name or SKU">

                    </div>


                    <!-- Category -->
                    <div class="col-md-2">

                        <label class="form-label">
                            Category
                        </label>

                        <select name="categoryId" class="form-select">

                            <option value="">
                                All Categories
                            </option>

                            <c:forEach var="category" items="${categories}">

                                <option value="${category.id}"
                                    <c:if test="${selectedCategoryId == category.id}">
                                        selected
                                    </c:if>>

                                    <c:out value="${category.name}"/>

                                </option>

                            </c:forEach>

                        </select>

                    </div>


                    <!-- Supplier -->
                    <div class="col-md-2">

                        <label class="form-label">
                            Supplier
                        </label>

                        <select name="supplierId" class="form-select">

                            <option value="">
                                All Suppliers
                            </option>

                            <c:forEach var="supplier" items="${suppliers}">

                                <option value="${supplier.id}"
                                    <c:if test="${selectedSupplierId == supplier.id}">
                                        selected
                                    </c:if>>

                                    <c:out value="${supplier.name}"/>

                                </option>

                            </c:forEach>

                        </select>

                    </div>


                    <!-- Stock Status -->
                    <div class="col-md-2">

                        <label class="form-label">
                            Stock Status
                        </label>

                        <select name="stockStatus" class="form-select">

                            <option value="ALL"
                                ${stockStatus == 'ALL' ? 'selected' : ''}>
                                All
                            </option>

                            <option value="IN_STOCK"
                                ${stockStatus == 'IN_STOCK' ? 'selected' : ''}>
                                In Stock
                            </option>

                            <option value="LOW"
                                ${stockStatus == 'LOW' ? 'selected' : ''}>
                                Low Stock
                            </option>

                            <option value="OUT"
                                ${stockStatus == 'OUT' ? 'selected' : ''}>
                                Out of Stock
                            </option>

                        </select>

                    </div>


                    <!-- Sort By -->
                    <div class="col-md-1">

                        <label class="form-label">
                            Sort By
                        </label>

                        <select name="sortBy" class="form-select">

                            <option value="id"
                                ${sortBy == 'id' ? 'selected' : ''}>
                                ID
                            </option>

                            <option value="name"
                                ${sortBy == 'name' ? 'selected' : ''}>
                                Name
                            </option>

                            <option value="sku"
                                ${sortBy == 'sku' ? 'selected' : ''}>
                                SKU
                            </option>

                            <option value="price"
                                ${sortBy == 'price' ? 'selected' : ''}>
                                Price
                            </option>

                            <option value="quantity"
                                ${sortBy == 'quantity' ? 'selected' : ''}>
                                Quantity
                            </option>

                        </select>

                    </div>


                    <!-- Sort Direction -->
                    <div class="col-md-2">

                        <label class="form-label">
                            Direction
                        </label>

                        <select name="sortDirection" class="form-select">

                            <option value="ASC"
                                ${sortDirection == 'ASC' ? 'selected' : ''}>
                                Ascending
                            </option>

                            <option value="DESC"
                                ${sortDirection == 'DESC' ? 'selected' : ''}>
                                Descending
                            </option>

                        </select>

                    </div>

                </div>


                <!-- Filter Buttons -->
                <div class="mt-3">

                    <button type="submit"
                            class="btn btn-primary">
                        Apply Filters
                    </button>

                    <a href="${pageContext.request.contextPath}/products"
                       class="btn btn-secondary">
                        Reset
                    </a>

                </div>

            </form>

        </div>

    </div>


    <!-- Product Table -->

    <div class="card">

        <div class="card-header d-flex justify-content-between">

            <strong>Products</strong>

            <span>
                Total matching products:
                <strong>${productPage.totalItems}</strong>
            </span>

        </div>


        <div class="card-body table-responsive">

            <table class="table table-bordered table-striped align-middle">

                <thead class="table-dark">

                    <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>SKU</th>
                        <th>Category</th>
                        <th>Supplier</th>
                        <th>Price</th>
                        <th>Stock</th>
                        <th>Actions</th>
                    </tr>

                </thead>


                <tbody>

                    <c:forEach var="product"
                               items="${productPage.products}">

                        <tr>

                            <td>
                                <c:out value="${product.id}"/>
                            </td>

                            <td>
                                <c:out value="${product.name}"/>
                            </td>

                            <td>
                                <c:out value="${product.sku}"/>
                            </td>

                            <td>
                                <c:out value="${product.category.name}"/>
                            </td>

                            <td>
                                <c:out value="${product.supplier.name}"/>
                            </td>

                            <td>
                                ₹<c:out value="${product.price}"/>
                            </td>


                            <!-- Stock Status -->
                            <td>

                                <c:choose>

                                    <c:when test="${product.quantityInStock == 0}">

                                        <span class="badge bg-danger">
                                            Out of Stock
                                        </span>

                                    </c:when>

                                    <c:when test="${product.quantityInStock <= 10}">

                                        <span class="badge bg-warning text-dark">
                                            ${product.quantityInStock}
                                        </span>

                                    </c:when>

                                    <c:otherwise>

                                        <span class="badge bg-success">
                                            ${product.quantityInStock}
                                        </span>

                                    </c:otherwise>

                                </c:choose>

                            </td>


                            <!-- Actions -->
                            <td>

                                <c:if test="${sessionScope.loggedInUser.role == 'ADMIN'}">

                                    <a href="${pageContext.request.contextPath}/products?action=edit&id=${product.id}"
                                       class="btn btn-sm btn-warning">
                                        Edit
                                    </a>

                                    <form method="post"
                                          action="${pageContext.request.contextPath}/products"
                                          class="d-inline">

                                        <input type="hidden"
                                               name="action"
                                               value="delete">

                                        <input type="hidden"
                                               name="id"
                                               value="${product.id}">

                                        <button type="submit"
                                                class="btn btn-sm btn-danger"
                                                onclick="return confirm('Delete this product?')">

                                            Delete

                                        </button>

                                    </form>

                                </c:if>

                            </td>

                        </tr>

                    </c:forEach>


                    <!-- Empty Product List -->
                    <c:if test="${empty productPage.products}">

                        <tr>

                            <td colspan="8" class="text-center">

                                No products found.

                            </td>

                        </tr>

                    </c:if>

                </tbody>

            </table>

        </div>


        <!-- Pagination -->
        <div class="card-footer">

            <div class="d-flex justify-content-between align-items-center">

                <span>

                    Page ${productPage.currentPage}
                    of ${productPage.totalPages}

                </span>


                <div>

                    <!-- Previous Page URL -->
                    <c:url var="previousUrl" value="/products">

                        <c:param name="keyword" value="${keyword}"/>
                        <c:param name="categoryId" value="${selectedCategoryId}"/>
                        <c:param name="supplierId" value="${selectedSupplierId}"/>
                        <c:param name="stockStatus" value="${stockStatus}"/>
                        <c:param name="sortBy" value="${sortBy}"/>
                        <c:param name="sortDirection" value="${sortDirection}"/>

                        <c:param name="page"
                                 value="${productPage.currentPage - 1}"/>

                    </c:url>


                    <!-- Next Page URL -->
                    <c:url var="nextUrl" value="/products">

                        <c:param name="keyword" value="${keyword}"/>
                        <c:param name="categoryId" value="${selectedCategoryId}"/>
                        <c:param name="supplierId" value="${selectedSupplierId}"/>
                        <c:param name="stockStatus" value="${stockStatus}"/>
                        <c:param name="sortBy" value="${sortBy}"/>
                        <c:param name="sortDirection" value="${sortDirection}"/>

                        <c:param name="page"
                                 value="${productPage.currentPage + 1}"/>

                    </c:url>


                    <!-- Previous Button -->
                    <c:choose>

                        <c:when test="${productPage.hasPrevious}">

                            <a href="${previousUrl}"
                               class="btn btn-outline-primary">

                                Previous

                            </a>

                        </c:when>

                        <c:otherwise>

                            <button class="btn btn-outline-secondary"
                                    disabled>

                                Previous

                            </button>

                        </c:otherwise>

                    </c:choose>


                    <!-- Next Button -->
                    <c:choose>

                        <c:when test="${productPage.hasNext}">

                            <a href="${nextUrl}"
                               class="btn btn-outline-primary">

                                Next

                            </a>

                        </c:when>

                        <c:otherwise>

                            <button class="btn btn-outline-secondary"
                                    disabled>

                                Next

                            </button>

                        </c:otherwise>

                    </c:choose>

                </div>

            </div>

        </div>

    </div>

</div>


<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js">
</script>

</body>
</html>
