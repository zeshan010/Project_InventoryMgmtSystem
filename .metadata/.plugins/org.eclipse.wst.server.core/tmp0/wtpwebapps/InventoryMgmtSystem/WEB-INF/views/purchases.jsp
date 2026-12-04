<%@ page language="java"
         contentType="text/html;charset=UTF-8"
         pageEncoding="UTF-8"
         isELIgnored="false" %>
         
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <title>Purchase Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>
<body class="container-fluid p-4">

<h2>Purchase Management</h2>

<a href="${pageContext.request.contextPath}/dashboard"
   class="btn btn-secondary mb-3">
    Dashboard
</a>

<c:if test="${param.success == '1'}">
    <div class="alert alert-success">
        Purchase operation completed successfully.
    </div>
</c:if>

<c:if test="${not empty error}">
    <div class="alert alert-danger">
        <c:out value="${error}"/>
    </div>
</c:if>

<div class="card mb-4">
    <div class="card-header">Create Purchase Draft</div>

    <div class="card-body">
        <form method="post"
              action="${pageContext.request.contextPath}/purchases">

            <div class="mb-3">
                <label class="form-label">Supplier</label>

                <select name="supplierId" class="form-select" required>
                    <option value="">Select supplier</option>

                    <c:forEach var="supplier" items="${suppliers}">
                        <option value="${supplier.id}">
                            <c:out value="${supplier.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>

            <h5>Purchase Items</h5>

            <c:forEach begin="1" end="3" var="i">
                <div class="row g-2 mb-2">

                    <div class="col-md-5">
                        <select name="productId" class="form-select">
                            <option value="">Select product</option>

                            <c:forEach var="product" items="${products}">
                                <option value="${product.id}">
                                    <c:out value="${product.name}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="col-md-3">
                        <input type="number"
                               name="quantity"
                               class="form-control"
                               min="1"
                               placeholder="Quantity">
                    </div>

                    <div class="col-md-4">
                        <input type="number"
                               name="unitPrice"
                               class="form-control"
                               min="0"
                               step="0.01"
                               placeholder="Purchase unit price">
                    </div>

                </div>
            </c:forEach>

            <button type="submit" class="btn btn-primary mt-3">
                Create Purchase Draft
            </button>
        </form>
    </div>
</div>

<h4>Recent Purchase Orders</h4>

<table class="table table-bordered table-striped">
    <thead>
    <tr>
        <th>Order ID</th>
        <th>Supplier</th>
        <th>Date</th>
        <th>Total</th>
        <th>Status</th>
        <th>Action</th>
    </tr>
    </thead>

    <tbody>
    <c:forEach var="order" items="${purchases}">
        <tr>
            <td>${order.id}</td>
            <td><c:out value="${order.supplier.name}"/></td>
            <td>${order.createdAt}</td>
            <td>${order.totalAmount}</td>
            <td><c:out value="${order.status}"/></td>
            <td>
                <c:if test="${order.status == 'DRAFT'}">
                    <form method="post"
                          action="${pageContext.request.contextPath}/purchases">

                        <input type="hidden" name="action" value="receive">
                        <input type="hidden"
                               name="orderId"
                               value="${order.id}">

                        <button type="submit"
                                class="btn btn-sm btn-success">
                            Receive
                        </button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>

    <c:if test="${empty purchases}">
        <tr>
            <td colspan="6" class="text-center">
                No purchase orders found.
            </td>
        </tr>
    </c:if>
    </tbody>
</table>

</body>
</html>