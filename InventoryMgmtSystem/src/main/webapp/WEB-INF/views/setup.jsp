
<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Initial Admin Setup</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">

<div class="container mt-5">

    <div class="row justify-content-center">
        <div class="col-md-6 col-lg-5">

            <div class="card shadow-sm">
                <div class="card-body p-4">

                    <h2 class="text-center mb-4">
                        Create Initial Administrator
                    </h2>

                    <p class="text-muted text-center mb-4">
                        Set up the administrator account for your inventory system.
                    </p>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger" role="alert">
                            <c:out value="${error}"/>
                        </div>
                    </c:if>

                    <form method="post"
                          action="${pageContext.request.contextPath}/setup">

                        <div class="mb-3">
                            <label for="username" class="form-label">
                                Username
                            </label>

                            <input type="text"
                                   id="username"
                                   name="username"
                                   class="form-control"
                                   minlength="3"
                                   maxlength="50"
                                   autocomplete="username"
                                   required>
                        </div>

                        <div class="mb-3">
                            <label for="password" class="form-label">
                                Password (minimum 12 characters)
                            </label>

                            <input type="password"
                                   id="password"
                                   name="password"
                                   class="form-control"
                                   minlength="12"
                                   autocomplete="new-password"
                                   required>
                        </div>

                        <button class="btn btn-primary w-100"
                                type="submit">
                            Create Administrator
                        </button>

                    </form>

                </div>
            </div>

        </div>
    </div>

</div>

</body>
</html>