<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Edit profile | SiswaGigs</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth.css">
    </head>
    <body>
        <header class="site-header">
            <a href="${pageContext.request.contextPath}/">SiswaGigs</a>
        </header>
        <main class="account-card">
            <h1>Edit profile</h1>
            <c:if test="${saved}">
                <p class="form-success" role="status">Profile saved.</p>
            </c:if>
            <c:if test="${not empty error}">
                <p class="form-error" role="alert"><c:out value="${error}" /></p>
            </c:if>
            <form action="${pageContext.request.contextPath}/profile" method="post">
                <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
                <div class="form-row">
                    <div class="field">
                        <label for="full_name">Full name</label>
                        <input id="full_name" name="full_name" type="text" maxlength="100"
                               autocomplete="name" required value="<c:out value='${fullName}' />">
                    </div>
                    <div class="field">
                        <label for="phone_number">Phone number <span>(optional)</span></label>
                        <input id="phone_number" name="phone_number" type="tel" maxlength="20"
                               autocomplete="tel" value="<c:out value='${phone}' />">
                    </div>
                </div>
                <c:if test="${student}">
                    <div class="field">
                        <label for="skills">Skills <span>(optional)</span></label>
                        <textarea id="skills" name="skills" rows="4"
                                  aria-describedby="skills-hint"><c:out value="${skills}" /></textarea>
                        <small id="skills-hint">Enter one skill per line.</small>
                    </div>
                </c:if>
                <div class="field">
                    <label for="email">UiTM email</label>
                    <input id="email" name="email" type="email" maxlength="100"
                           autocomplete="username" required value="<c:out value='${email}' />">
                </div>
                <div class="field">
                    <label for="current_password">Current password</label>
                    <input id="current_password" name="current_password" type="password"
                           maxlength="128" autocomplete="current-password" aria-describedby="password-hint">
                    <small id="password-hint">Required when you change your email address.</small>
                </div>
                <button class="button" type="submit">Save changes</button>
                <a class="secondary-link" href="${pageContext.request.contextPath}/account">Back to account</a>
            </form>
        </main>
    </body>
</html>
