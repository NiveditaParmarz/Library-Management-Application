<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html lang="en">
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Author Form</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header>
    <h1><c:out value="${author.id == null ? 'Add New Author' : 'Edit Author'}"/></h1>
</header>

<div class="container">
    <c:if test="${error != null}">
        <div class="error-message"><c:out value="${error}"/></div>
    </c:if>
    <c:if test="${bindingResult.hasErrors()}">
        <div class="error-message">
            <c:forEach var="error" items="${bindingResult.allErrors}">
                <p>${error.defaultMessage}</p>
            </c:forEach>
        </div>
    </c:if>
    
    <form action="${pageContext.request.contextPath}/authors/save" method="post">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
        <input type="hidden" name="id" value="${author.id}"/>
        
        <label for="name">Name *</label>
        <input type="text" id="name" name="name" value="${author.name}" required/>
        
        
        <label for="bio">Biography</label>
        <textarea id="bio" name="bio">${author.bio}</textarea>
        
        <button type="submit">Save Author</button>
        <a href="${pageContext.request.contextPath}/authors" class="btn" style="margin-left: 1rem;">Cancel</a>
    </form>
</div>

</body>
</html>
