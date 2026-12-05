<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@page import="com.siswagigs.model.Gig"%>
<%
    Gig gig = (Gig) request.getAttribute("gig");
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Gig details | SiswaGigs</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body data-page="gigs/details">
<a class="skip" href="#main">Skip to main content</a>
<%@ include file="/WEB-INF/views/shared/site-header.jspf" %>

<main id="main">
<nav class="crumbs" aria-label="Breadcrumb"><a href="${pageContext.request.contextPath}/gigs">Browse gigs</a> &rsaquo; <span aria-current="page">Gig details</span></nav>

<c:if test="${not empty param.error}">
  <p class="form-error" role="alert" style="color: red; font-weight: bold; margin-bottom: 1rem;">
    <c:choose>
      <c:when test="${param.error == 'empty'}">Cover letter cannot be empty.</c:when>
      <c:when test="${param.error == 'own_gig'}">You cannot apply for your own gig.</c:when>
      <c:when test="${param.error == 'closed'}">This gig is no longer accepting applications.</c:when>
      <c:otherwise>An error occurred.</c:otherwise>
    </c:choose>
  </p>
</c:if>

<% if (gig != null) { %>
<div class="grid g2" style="--desktop-columns:1fr 320px">
  <div class="card">
    <div class="row sp">
      <h1><c:out value="${gig.jobTitle}" /></h1>
      <span class="badge ${acceptingApplications ? 'b-ok' : 'b-mb'}"><c:out value="${gig.jobStatus}" /></span>
    </div>
    <p class="help">Posted by <span id="poster"><c:out value="${gig.employerName}" /></span> &middot; <c:out value="${gig.jobLocation}" /></p>

    <h2>Description</h2>
    <p><c:out value="${gig.jobDescription}" /></p>
  </div>

  <aside class="card" aria-label="Gig summary">
    <table style="min-width:0">
      <tr><th scope="row">Hourly rate</th><td class="rate">RM<%= String.format("%.2f", gig.getHourlyRate()) %><small>/hr</small></td></tr>
      <tr><th scope="row">Category</th><td><c:out value="${gig.jobType}" /></td></tr>
      <tr><th scope="row">Deadline</th><td><%= gig.getApplicationDeadline() %></td></tr>
      <tr><th scope="row">Required Hours</th><td><%= gig.getRequiredHours() %> hours</td></tr>
    </table>
    <c:choose>
      <c:when test="${not acceptingApplications}">
        <p class="help">This gig is no longer accepting applications.</p>
      </c:when>
      <c:when test="${empty viewer}">
        <c:url var="loginToApply" value="/login">
          <c:param name="gigId" value="${gig.jobId}" />
        </c:url>
        <p><a class="btn" href="${loginToApply}">Log in to apply</a></p>
      </c:when>
      <c:otherwise>
        <p class="help">Track your application under My applications.</p>
        <form method="post" action="${pageContext.request.contextPath}/apply-gig">
          <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
          <input type="hidden" name="job_id" value="<%= gig.getJobId() %>">
          <div class="f">
            <label for="cover_letter">Cover letter</label>
            <textarea id="cover_letter" name="cover_letter" rows="4"></textarea>
          </div>
          <button class="btn" type="submit" style="width:100%">Apply for this gig</button>
        </form>
      </c:otherwise>
    </c:choose>
  </aside>
</div>
<% } else { %>
<p>Gig not found.</p>
<% } %>
</main>
<footer class="foot">SiswaGigs &middot; Student gig marketplace for UiTM</footer>
</body>
</html>
