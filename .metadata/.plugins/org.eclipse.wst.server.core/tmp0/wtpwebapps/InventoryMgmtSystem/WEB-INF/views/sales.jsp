<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <title>Sales Management</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="container-fluid p-4">

<h2>Sales Management</h2>

<a href="${pageContext.request.contextPath}/dashboard"
   class="btn btn-secondary mb-3">
    Dashboard
</a>

<c:if test="${param.success == '1'}">
    <div class="alert alert-success">
        Sales operation completed successfully.
    </div>
</c:if>

<c:if test="${not empty error}">
    <div class="alert alert-danger">
        <c:out value="${error}"/>
    </div>
</c:if>

<div class="card mb-4">

    <div class="card-header">
        Create Sales Draft
    </div>

    <div class="card-body">

        <form method="post"
              action="${pageContext.request.contextPath}/sales">

            <div class="mb-3">

                <label class="form-label">Customer</label>

                <select name="customerId"
                        class="form-select"
                        required>

                    <option value="">Select customer</option>

                    <c:forEach var="customer" items="${customers}">

                        <option value="${customer.id}">
                            <c:out value="${customer.name}"/>
                        </option>

                    </c:forEach>

                </select>

            </div>

            <h5>Sales Items</h5>

            <c:forEach begin="1" end="3" var="i">

                <div class="row g-2 mb-2">

                    <div class="col-md-5">

                        <select name="productId"
                                class="form-select">

                            <option value="">Select product</option>

                            <c:forEach var="product" items="${products}">

                                <option value="${product.id}">
                                    <c:out value="${product.name}"/>
                                    — Price: <c:out value="${product.price}"/>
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
                               placeholder="Catalog price"
                               readonly>

                    </div>

                </div>

            </c:forEach>

            <button type="submit"
                    class="btn btn-primary mt-3">
                Create Sales Draft
            </button>

        </form>

    </div>

</div>

<h4>Recent Sales Orders</h4>

<table class="table table-bordered table-striped">

    <thead>
        <tr>
            <th>Order ID</th>
            <th>Customer</th>
            <th>Date</th>
            <th>Total</th>
            <th>Status</th>
            <th>Action</th>
        </tr>
    </thead>

    <tbody>

        <c:forEach var="order" items="${sales}">

            <tr>

                <td>
                    <c:out value="${order.id}"/>
                </td>

                <td>
                    <c:out value="${order.customer.name}"/>
                </td>

                <td>
                    <c:out value="${order.createdAt}"/>
                </td>

                <td>
                    <c:out value="${order.totalAmount}"/>
                </td>

                <td>
                    <c:out value="${order.status}"/>
                </td>

                <td>

                    <c:if test="${order.status == 'DRAFT'}">

                        <form method="post"
                              action="${pageContext.request.contextPath}/sales">

                            <input type="hidden"
                                   name="action"
                                   value="complete">

                            <input type="hidden"
                                   name="orderId"
                                   value="${order.id}">

                            <button type="submit"
                                    class="btn btn-sm btn-success">
                                Complete Sale
                            </button>

                        </form>

                    </c:if>

                </td>

            </tr>

        </c:forEach>

        <c:if test="${empty sales}">

            <tr>
                <td colspan="6" class="text-center">
                    No sales orders found.
                </td>
            </tr>

        </c:if>

    </tbody>

</table>

</body>
</html>
