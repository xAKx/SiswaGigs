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
<header class="top"><div class="bar"><a class="brand" href="${pageContext.request.contextPath}/dashboard">SiswaGigs</a><div class="menu-panel" id="menu-panel"><div class="menu-inner"><nav id="main-nav" class="main" aria-label="Main"><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a><a href="${pageContext.request.contextPath}/gigs" aria-current="page">Browse gigs</a><a href="${pageContext.request.contextPath}/gigs/create">Post a gig</a><a href="${pageContext.request.contextPath}/my-applications">My applications</a><a href="${pageContext.request.contextPath}/my-jobs">My jobs</a><a href="${pageContext.request.contextPath}/worklog">Work log</a><a href="${pageContext.request.contextPath}/wages">Wages</a></nav></div></div></div></header>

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
      <h1><%= gig.getJobTitle() %></h1>
      <span class="badge b-ok"><%= gig.getJobStatus() %></span>
    </div>
    <p class="help">Posted by <span id="poster"><%= gig.getEmployerName() %></span> &middot; <%= gig.getJobLocation() %></p>

    <h2>Description</h2>
    <p><%= gig.getJobDescription() %></p>
  </div>

  <aside class="card" aria-label="Gig summary">
    <table style="min-width:0">
      <tr><th scope="row">Hourly rate</th><td class="rate">RM<%= String.format("%.2f", gig.getHourlyRate()) %><small>/hr</small></td></tr>
      <tr><th scope="row">Category</th><td><%= gig.getJobType() %></td></tr>
      <tr><th scope="row">Deadline</th><td><%= gig.getApplicationDeadline() %></td></tr>
      <tr><th scope="row">Required Hours</th><td><%= gig.getRequiredHours() %> hours</td></tr>
    </table>
    <p class="help">Applying is free. The poster can accept or reject you, and you will see the result under My applications.</p>

    <form method="post" action="${pageContext.request.contextPath}/apply-gig">
      <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
      <input type="hidden" name="job_id" value="<%= gig.getJobId() %>">
      
      <div class="f">
        <label for="cover_letter">Cover letter</label>
        <!-- I removed 'required' here to stop the browser from silently blocking it -->
        <textarea id="cover_letter" name="cover_letter" rows="4"></textarea>
      </div>
      
      <button class="btn" type="submit" style="width:100%">Apply for this gig</button>
    </form>
  </aside>
</div>
<% } else { %>
<p>Gig not found.</p>
<% } %>
</main>
<footer class="foot">SiswaGigs &middot; Student gig marketplace for UiTM</footer>
</body>
</html>