<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Каталог книг</title>
</head>
<body>
<h1>Каталог книг</h1>

<form method="get" action="${pageContext.request.contextPath}/books">
    Пошук: <input type="text" name="q" value="${query}">
    Сортування:
    <select name="sort">
        <option value="" ${empty sort ? 'selected' : ''}>id desc</option>
        <option value="id_asc" ${sort == 'id_asc' ? 'selected' : ''}>id asc</option>
        <option value="title" ${sort == 'title' ? 'selected' : ''}>title</option>
        <option value="author" ${sort == 'author' ? 'selected' : ''}>author</option>
        <option value="year_asc" ${sort == 'year_asc' ? 'selected' : ''}>year asc</option>
        <option value="year_desc" ${sort == 'year_desc' ? 'selected' : ''}>year desc</option>
    </select>
    <input type="hidden" name="size" value="${size}">
    <button type="submit">Знайти</button>
</form>

<ul>
    <c:forEach var="book" items="${books}">
        <li>
            <a href="${pageContext.request.contextPath}/books/${book.id}">
                ${book.title} — ${book.author} (${book.pubYear})
            </a>
        </li>
    </c:forEach>
</ul>

<div>
    <c:if test="${page > 0}">
        <a href="${pageContext.request.contextPath}/books?q=${query}&sort=${sort}&page=${page - 1}&size=${size}">
            ← Попередня
        </a>
    </c:if>
    <span>Сторінка ${page + 1} із ${totalPages}</span>
    <c:if test="${page + 1 < totalPages}">
        <a href="${pageContext.request.contextPath}/books?q=${query}&sort=${sort}&page=${page + 1}&size=${size}">
            Наступна →
        </a>
    </c:if>
</div>
</body>
</html>
