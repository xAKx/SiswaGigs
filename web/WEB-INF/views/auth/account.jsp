<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Your account | SiswaGigs</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth.css">
    </head>
    <body>
        <header class="site-header">
            <a href="${pageContext.request.contextPath}/">SiswaGigs</a>
        </header>
        <main class="account-card">
            <h1>Your account</h1>
            <p>Welcome, <c:out value="${user.fullName}" />.</p>
            <dl class="account-details">
                <dt>Email</dt>
                <dd><c:out value="${user.email}" /></dd>
                <dt>Role</dt>
                <dd><c:out value="${user.role}" /></dd>
            </dl>
            <form action="${pageContext.request.contextPath}/logout" method="post">
                <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                <button class="button" type="submit">Log out</button>
                <a class="secondary-link" href="${pageContext.request.contextPath}/profile">Edit profile</a>
            </form>
        </main>
    </body>
</html>
