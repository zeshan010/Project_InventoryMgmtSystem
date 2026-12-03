<%@ page language="java"
         contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8" %>

<%
    response.sendRedirect(
        request.getContextPath() + "/dashboard"
    );
%>
         

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Inventory Management System</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">

<div class="container mt-5">

    <div class="card shadow-sm">
        <div class="card-body">
            <h2>Welcome to Inventory Management System</h2>
            <a href="products"
               class="btn btn-primary">
                Product Management
            </a>

        </div>
    </div>
    
    <div class="card shadow-sm">
        <div class="card-body">
            <a href="categories"
               class="btn btn-primary">
                Category Management
            </a>

        </div>
    </div>
    
    <div class="card shadow-sm">
        <div class="card-body">
            <a href="suppliers"
               class="btn btn-primary">
                Supplier Management
            </a>

        </div>
    </div>
    
    <div class="card shadow-sm">
        <div class="card-body">
             <a href="stock"
                class="btn btn-primary">
                 Stock Management
             </a>
        </div>
    </div>   
</div>
<form method="post"
      action="${pageContext.request.contextPath}/logout"
      class="d-inline">

    <button type="submit" class="btn btn-outline-secondary">
        Logout
    </button>
</form>


</body>
</html>