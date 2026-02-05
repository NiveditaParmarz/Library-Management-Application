<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Library Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        .login-container {
            max-width: 400px;
            margin: 5rem auto;
            padding: 2rem;
            background: white;
            border-radius: 8px;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
        }
        .login-container h1 {
            text-align: center;
            margin-bottom: 2rem;
        }
        .login-container form {
            box-shadow: none;
            padding: 0;
        }
    </style>
</head>
<body>
<div class="login-container">
    <h1>Library Management System</h1>
    <form method="post" action="${pageContext.request.contextPath}/login">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
        
        <label for="username">Username</label>
        <input type="text" id="username" name="username" required autofocus/>
        
        <label for="password">Password</label>
        <input type="password" id="password" name="password" required/>
        
        <button type="submit">Login</button>
        
        <c:if test="${param.error != null}">
            <div class="error-message" style="margin-top: 1rem; margin-bottom: 0;">
                Invalid username or password
            </div>
        </c:if>
    </form>
</div>

</body>
</html>
