<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Books Library</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header>
    <h1>Books Library</h1>
    <div class="navbar">
        <a href="${pageContext.request.contextPath}/books/add">+ Add Book</a>
        <a href="${pageContext.request.contextPath}/authors">Manage Authors</a>
        <form action="${pageContext.request.contextPath}/logout" method="post" style="display:inline; margin: 0;">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
            <button type="submit">Logout</button>
        </form>
    </div>
</header>

<div class="search-bar">
    <form method="get" action="${pageContext.request.contextPath}/books" class="search-form">
        <div class="search-field">
            <input type="text" id="title" name="title" value="${searchTitle}" placeholder="Title...">
        </div>
        <div class="search-field search-field-dropdown">
            <select id="author" name="author" class="author-dropdown">
                <option value="">All Authors</option>
                <c:forEach var="a" items="${authors}">
                    <option value="${a.name}" <c:if test="${a.name == searchAuthor}">selected</c:if> data-bio="${a.bio}">${a.name}</option>
                </c:forEach>
            </select>
            <div class="bio-tooltip" id="bioTooltip"></div>
        </div>
        <div class="search-field">
            <input type="text" id="genre" name="genre" value="${searchGenre}" placeholder="Genre...">
        </div>
        <div class="search-field">
            <input type="date" id="startDate" name="startDate" value="${searchStartDate}">
        </div>
        <div class="search-field">
            <input type="date" id="endDate" name="endDate" value="${searchEndDate}">
        </div>
        <button type="submit" class="search-btn">Search</button>
        <a href="${pageContext.request.contextPath}/books" class="reset-btn">Reset</a>
    </form>
</div>

<div class="container">
    <table>
        <thead>
            <tr>
                <th>Cover</th>
                <th>Title</th>
                <th>Author</th>
                <th>Genre</th>
                <th>Publication Date</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="b" items="${books.content}">
                <tr>
                    <td>
                        <c:if test="${b.coverImagePath != null && b.coverImagePath != ''}">
                            <img src="${pageContext.request.contextPath}/books/image/${b.coverImagePath}" width="50" height="70" alt="Cover"/>
                        </c:if>
                        <c:if test="${b.coverImagePath == null || b.coverImagePath == ''}">
                            No Image
                        </c:if>
                    </td>
                    <td><c:out value="${b.title}"/></td>
                    <td><c:out value="${b.authorName}"/></td>
                    <td><c:out value="${b.genre}"/></td>
                    <td><c:out value="${b.publicationDate}"/></td>
                 

                    
    <td class="actions-cell">
    <!-- Edit button: Admin + Librarian -->
    <c:if test="${pageContext.request.isUserInRole('ROLE_ADMIN_LIBRARIAN') 
              || pageContext.request.isUserInRole('ROLE_LIBRARIAN')}">
        <a href="${pageContext.request.contextPath}/books/edit/${b.id}"
           class="action-btn edit-btn">
            Edit
        </a>
    </c:if>

    <!-- Delete button: Admin only -->
    <c:if test="${pageContext.request.isUserInRole('ROLE_ADMIN_LIBRARIAN')}">
        <form action="${pageContext.request.contextPath}/books/delete/${b.id}"
              method="post" class="delete-form">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
            <button type="submit"
                    class="action-btn delete-btn"
                    onclick="return confirm('Are you sure you want to delete this book?');">
                Delete
            </button>
        </form>
    </c:if>
</td>



                </tr>
            </c:forEach>
        </tbody>
    </table>

    <c:if test="${books.totalPages > 1}">
        <div class="pagination">
            <c:forEach begin="0" end="${books.totalPages - 1}" var="i">
                <a href="?page=${i}<c:if test="${not empty searchTitle}">&title=${searchTitle}</c:if><c:if test="${not empty searchAuthor}">&author=${searchAuthor}</c:if><c:if test="${not empty searchGenre}">&genre=${searchGenre}</c:if><c:if test="${not empty searchStartDate}">&startDate=${searchStartDate}</c:if><c:if test="${not empty searchEndDate}">&endDate=${searchEndDate}</c:if>">${i + 1}</a>
            </c:forEach>
        </div>
    </c:if>
</div>

<script>
document.getElementById('author').addEventListener('mouseenter', function() {
    const selectedOption = this.options[this.selectedIndex];
    const bio = selectedOption.getAttribute('data-bio');
    const tooltip = document.getElementById('bioTooltip');
    
    if (bio && bio.trim()) {
        tooltip.textContent = bio;
        tooltip.style.display = 'block';
    } else {
        tooltip.style.display = 'none';
    }
});

document.getElementById('author').addEventListener('mouseleave', function() {
    const tooltip = document.getElementById('bioTooltip');
    tooltip.style.display = 'none';
});
</script>

</body>
</html>
