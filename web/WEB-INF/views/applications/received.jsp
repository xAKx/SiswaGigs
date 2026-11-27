<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@page import="java.util.List"%>
<%@page import="com.siswagigs.model.GigApplication"%>
<%
    List<String[]> myGigs = (List<String[]>) request.getAttribute("myGigs");
    String selectedGigId = (String) request.getAttribute("selectedGigId");
    List<GigApplication> applications = (List<GigApplication>) request.getAttribute("applications");
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Applications received | SiswaGigs</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<a class="skip" href="#main">Skip to main content</a>
<header class="top"><div class="bar"><a class="brand" href="${pageContext.request.contextPath}/dashboard">SiswaGigs</a><div class="menu-panel" id="menu-panel"><div class="menu-inner"><nav id="main-nav" class="main" aria-label="Main"><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a><a href="${pageContext.request.contextPath}/gigs">Browse gigs</a><a href="${pageContext.request.contextPath}/gigs/create">Post a gig</a><a href="${pageContext.request.contextPath}/my-applications">My applications</a><a href="${pageContext.request.contextPath}/my-jobs" aria-current="page">My jobs</a><a href="${pageContext.request.contextPath}/worklog">Work log</a><a href="${pageContext.request.contextPath}/wages">Wages</a></nav></div></div></div></header>

<main id="main">
<h1>Applications received</h1>
<p class="lead">Review and decide on students who applied for your gigs.</p>

<form method="get" action="${pageContext.request.contextPath}/received-applications" style="max-width:380px;margin-bottom:1rem">
  <label for="g" class="help">Gig</label>
  <select id="g" name="gigId" onchange="this.form.submit()">
    <% if (myGigs != null && !myGigs.isEmpty()) {
         for (String[] g : myGigs) {
           String sel = g[0].equals(selectedGigId) ? "selected" : ""; %>
      <option value="<%= g[0] %>" <%= sel %>><%= g[1] %></option>
    <%   }
       } else { %>
      <option value="">No posted gigs</option>
    <% } %>
  </select>
</form>

<div class="tw">
<table class="mobile-records" role="table">
<caption>Applicants for the selected gig</caption>
<thead>
  <tr>
    <th scope="col">Applicant</th>
    <th scope="col">Cover letter</th>
    <th scope="col">Applied on</th>
    <th scope="col">Status</th>
    <th scope="col">Decision</th>
  </tr>
</thead>
<tbody>
<% if (applications != null && !applications.isEmpty()) {
     for (GigApplication app : applications) {
       pageContext.setAttribute("applicantName", app.getApplicantName());
       pageContext.setAttribute("coverLetter", app.getCoverLetter());
       String status = app.getApplicationStatus();
       String displayStatus = "Hired".equalsIgnoreCase(status) ? "Accepted" : status;
       String badgeCls = "Hired".equalsIgnoreCase(status) ? "b-ok"
                       : ("Rejected".equalsIgnoreCase(status) ? "b-bd" : "b-wn"); %>
<tr>
  <td><span class="cell-label" aria-hidden="true">Applicant</span><c:out value="${applicantName}" /></td>
  <td><span class="cell-label" aria-hidden="true">Cover letter</span><c:out value="${coverLetter}" /></td>
  <td><span class="cell-label" aria-hidden="true">Applied on</span><%= app.getApplicationDate() %></td>
  <td><span class="cell-label" aria-hidden="true">Status</span><span class="badge <%= badgeCls %>"><%= displayStatus %></span></td>
  <td><span class="cell-label" aria-hidden="true">Decision</span>
    <% if ("Pending".equalsIgnoreCase(status)) { %>
      <form method="post" action="${pageContext.request.contextPath}/received-applications" style="display:inline">
        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
        <input type="hidden" name="application_id" value="<%= app.getApplicationId() %>">
        <input type="hidden" name="gig_id" value="<%= app.getJobId() %>">
        <button class="btn sm" type="submit" name="action" value="accept">Accept</button>
        <button class="btn sm alt" type="submit" name="action" value="reject">Reject</button>
      </form>
    <% } else { %>
      &mdash;
    <% } %>
  </td>
</tr>
<%   }
   } else { %>
<tr><td colspan="5">No applicants for this gig yet.</td></tr>
<% } %>
</tbody>
</table>
</div>
</main>
<footer class="foot">SiswaGigs &middot; Student gig marketplace for UiTM</footer>
</body>
</html>