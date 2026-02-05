<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Book Form</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header>
    <h1><c:out value="${book.id == null ? 'Add New Book' : 'Edit Book'}"/></h1>
</header>

<div class="container">
    <c:if test="${bindingResult.hasErrors()}">
        <div class="error-message">
            <c:forEach var="error" items="${bindingResult.allErrors}">
                <p>${error.defaultMessage}</p>
            </c:forEach>
        </div>
    </c:if>
    <form action="${pageContext.request.contextPath}/books/save" method="post" enctype="multipart/form-data">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
        <input type="hidden" name="id" value="${book.id}"/>
        
        <label for="title">Title *</label>
        <input type="text" id="title" name="title" value="${book.title}" required/>
        
        <label for="authorId">Author</label>
        <!-- <select id="authorId" name="authorId">
            <option value="">-- Select Author --</option>
            <c:forEach var="a" items="${authors}">
                <option value="${a.id}" ${a.id == book.authorId ? 'selected' : ''}>${a.name}</option>
            </c:forEach>
        </select> -->
        <select name="authorName">
    <c:forEach items="${authors}" var="a">
        <option value="${a.name}">${a.name}</option>
    </c:forEach>
</select>

        <a href="${pageContext.request.contextPath}/authors/add" target="_blank">+ Add New Author</a>
        
        <label for="genre">Genre</label>
        <input type="text" id="genre" name="genre" value="${book.genre}"/>
        
        <label for="publicationDate">Publication Date</label>
        <input type="date" id="publicationDate" name="publicationDate" value="${book.publicationDate}"/>
        
        <label for="isbn">ISBN</label>
        <input type="text" id="isbn" name="isbn" value="${book.isbn}" placeholder="e.g., 0134685997"/>
        
        <c:if test="${book.coverImagePath != null && book.coverImagePath != ''}">
            <div class="cover-preview">
                <label>Current Cover:</label>
                <img src="${pageContext.request.contextPath}/books/image/${book.coverImagePath}" alt="Cover"/>
            </div>
        </c:if>
        
        <label for="coverFile">Cover Image</label>
        <input type="file" id="coverFile" name="coverFile" accept="image/*"/>
        
        <button type="submit">Save Book</button>
        <a href="${pageContext.request.contextPath}/books" class="btn" style="margin-left: 1rem;">Cancel</a>
    </form>
</div>

</body>
</html>

