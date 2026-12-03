
<%@ page language="java"
         contentType="text/html;charset=UTF-8"
         pageEncoding="UTF-8"
         isELIgnored="false" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <title>Inventory Login</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="container mt-5">

<div class="row justify-content-center">

    <div class="col-md-5">

        <div class="card shadow">

            <div class="card-header bg-primary text-white">
                <h3 class="mb-0">Inventory System Login</h3>
            </div>

            <div class="card-body">

                <!-- Display login error -->
                <c:if test="${not empty error}">
                    <div class="alert alert-danger">
                        <c:out value="${error}"/>
                    </div>
                </c:if>

                <!-- Login Form -->
                <form method="post"
                      action="${pageContext.request.contextPath}/login">

                    <div class="mb-3">
                        <label class="form-label">Username</label>

                        <input type="text"
                               name="username"
                               class="form-control"
                               placeholder="Enter username"
                               autocomplete="username"
                               required>
                    </div>

                    <div class="mb-3">
                        <label class="form-label">Password</label>

                        <input type="password"
                               name="password"
                               class="form-control"
                               placeholder="Enter password"
                               autocomplete="current-password"
                               required>
                    </div>

                    <button type="submit"
                            class="btn btn-primary w-100">
                        Login
                    </button>

                </form>

            </div>

            <div class="card-footer text-center text-muted">
                Inventory Management System
            </div>

        </div>

    </div>

</div>

</body>
</html>