<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Log in | SiswaGigs</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth.css">
    </head>
    <body>
        <%@ include file="/WEB-INF/views/shared/site-header.jspf" %>
        <main class="account-card">
            <h1>Log in to SiswaGigs</h1>
            <c:if test="${not empty error}">
                <p class="form-error" role="alert"><c:out value="${error}" /></p>
            </c:if>
            <form action="${pageContext.request.contextPath}/login" method="post">
                <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                <c:if test="${not empty gigId}">
                    <input type="hidden" name="gigId" value="<c:out value='${gigId}' />">
                </c:if>
                <div class="field">
                    <label for="email">UiTM email</label>
                    <input id="email" name="email" type="email" maxlength="100"
                           autocomplete="username" required value="<c:out value='${email}' />">
                </div>
                <div class="field">
                    <label for="password">Password</label>
                    <input id="password" name="password" type="password" maxlength="128"
                           autocomplete="current-password" required>
                </div>
                <button class="button" type="submit">Log in</button>
            </form>
            <p class="auth-footer">
                New to SiswaGigs?
                <a href="${pageContext.request.contextPath}/register">Create an account</a>
            </p>
        </main>
    </body>
</html>
