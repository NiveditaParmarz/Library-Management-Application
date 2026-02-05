<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Authors Management</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header>
    <h1>Authors Management</h1>
    <div class="navbar">
        <a href="${pageContext.request.contextPath}/authors/add">+ Add Author</a>
        <a href="${pageContext.request.contextPath}/books">Back to Books</a>
        <form action="${pageContext.request.contextPath}/logout" method="post" style="display:inline; margin: 0;">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
            <button type="submit">Logout</button>
        </form>
    </div>
</header>

<div class="container">
    <table>
        <thead>
            <tr>
                <th>Name</th>
                <th>Bio</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="a" items="${authors}">
                <tr>
                    <td><c:out value="${a.name}"/></td>
                    <td><c:out value="${a.bio}"/></td>
                </tr>
            </c:forEach>
        </tbody>
    </table>

</div>

</body>
</html>
