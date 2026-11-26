<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Create an account | SiswaGigs</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth.css">
    </head>
    <body>
        <header class="site-header">
            <a href="${pageContext.request.contextPath}/">SiswaGigs</a>
        </header>
        <main class="account-card">
            <c:choose>
                <c:when test="${registrationComplete}">
                    <h1>Account created</h1>
                    <p>Your SiswaGigs student account has been saved.</p>
                    <a class="button" href="${pageContext.request.contextPath}/login">Log in</a>
                    <a class="secondary-link" href="${pageContext.request.contextPath}/">Back to SiswaGigs</a>
                </c:when>
                <c:otherwise>
                    <h1>Create an account</h1>
                    <p>Use your UiTM email to create one account for posting and applying for gigs.</p>
                    <c:if test="${not empty error}">
                        <p class="form-error" role="alert"><c:out value="${error}" /></p>
                    </c:if>
                    <form action="${pageContext.request.contextPath}/register" method="post">
                        <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.registrationToken}' />">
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
                        <div class="field">
                            <label for="email">UiTM email</label>
                            <input id="email" name="email" type="email" maxlength="100"
                                   autocomplete="email" required value="<c:out value='${email}' />">
                        </div>
                        <div class="form-row">
                            <div class="field">
                                <label for="password">Password</label>
                                <input id="password" name="password" type="password" minlength="8"
                                       maxlength="128" autocomplete="new-password" required
                                       aria-describedby="password-hint">
                                <small id="password-hint">Use 8 to 128 characters.</small>
                            </div>
                            <div class="field">
                                <label for="confirm">Confirm password</label>
                                <input id="confirm" name="confirm" type="password" minlength="8"
                                       maxlength="128" autocomplete="new-password" required>
                            </div>
                        </div>
                        <button class="button" type="submit">Create account</button>
                    </form>
                    <p class="auth-footer">
                        Already have an account?
                        <a href="${pageContext.request.contextPath}/login">Log in</a>
                    </p>
                </c:otherwise>
            </c:choose>
        </main>
    </body>
</html>
