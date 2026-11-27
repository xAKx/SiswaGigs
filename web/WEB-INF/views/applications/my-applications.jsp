<%-- 
    Document   : my-applications
    Created on : Nov 1, 2026, 5:47:54 PM
    Author     : akmal
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@page import="java.util.List"%>
<%@page import="com.siswagigs.model.GigApplication"%>
<%
    List<GigApplication> applications = (List<GigApplication>) request.getAttribute("applications");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    if (selectedStatus == null) {
        selectedStatus = "";
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>My applications | SiswaGigs</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<a class="skip" href="#main">Skip to main content</a>
<header class="top"><div class="bar"><a class="brand" href="${pageContext.request.contextPath}/dashboard">SiswaGigs</a><div class="menu-panel" id="menu-panel"><div class="menu-inner"><nav id="main-nav" class="main" aria-label="Main"><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a><a href="${pageContext.request.contextPath}/gigs">Browse gigs</a><a href="${pageContext.request.contextPath}/gigs/create">Post a gig</a><a href="${pageContext.request.contextPath}/my-applications" aria-current="page">My applications</a><a href="${pageContext.request.contextPath}/my-jobs">My jobs</a><a href="${pageContext.request.contextPath}/worklog">Work log</a><a href="${pageContext.request.contextPath}/wages">Wages</a></nav></div></div></div></header>

<main id="main">
<h1>My applications</h1>
<p class="lead">Track the gigs you applied for.</p>

<form method="get" action="${pageContext.request.contextPath}/my-applications" class="row" style="margin-bottom:1rem">
  <div>
    <label for="st" class="help">Show status</label>
    <select id="st" name="status" onchange="this.form.submit()">
      <option value="" <%= "".equals(selectedStatus) ? "selected" : "" %>>All</option>
      <option value="Pending" <%= "Pending".equals(selectedStatus) ? "selected" : "" %>>Pending</option>
      <option value="Hired" <%= "Hired".equals(selectedStatus) ? "selected" : "" %>>Accepted</option>
      <option value="Rejected" <%= "Rejected".equals(selectedStatus) ? "selected" : "" %>>Rejected</option>
    </select>
  </div>
</form>

<div class="tw">
<table class="mobile-records" role="table">
<caption>Your applications</caption>
<thead>
  <tr>
    <th scope="col">Gig</th>
    <th scope="col" class="n">Rate</th>
    <th scope="col">Applied on</th>
    <th scope="col">Status</th>
    <th scope="col">Action</th>
  </tr>
</thead>
<tbody>
<% if (applications != null && !applications.isEmpty()) {
     for (GigApplication app : applications) {
       String status = app.getApplicationStatus();
       String displayStatus = "Hired".equalsIgnoreCase(status) ? "Accepted" : status;
       String badgeCls = "Hired".equalsIgnoreCase(status) ? "b-ok"
                       : ("Rejected".equalsIgnoreCase(status) ? "b-bd" : "b-wn"); %>
<tr>
  <td><span class="cell-label" aria-hidden="true">Gig</span><a href="${pageContext.request.contextPath}/gigs/details?id=<%= app.getJobId() %>"><%= app.getJobTitle() %></a></td>
  <td class="n"><span class="cell-label" aria-hidden="true">Rate</span>RM<%= String.format("%.2f", app.getHourlyRate()) %></td>
  <td><span class="cell-label" aria-hidden="true">Applied on</span><%= app.getApplicationDate() %></td>
  <td><span class="cell-label" aria-hidden="true">Status</span><span class="badge <%= badgeCls %>"><%= displayStatus %></span></td>
  <td><span class="cell-label" aria-hidden="true">Action</span>
    <% if ("Pending".equalsIgnoreCase(status)) { %>
      <form method="post" action="${pageContext.request.contextPath}/my-applications" style="display:inline">
        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
        <input type="hidden" name="action" value="withdraw">
        <input type="hidden" name="application_id" value="<%= app.getApplicationId() %>">
        <button class="btn sm alt" type="submit">Withdraw</button>
      </form>
    <% } else if ("Hired".equalsIgnoreCase(status)) { %>
      <a href="${pageContext.request.contextPath}/worklog?id=<%= app.getApplicationId() %>">Log hours</a>
    <% } else { %>
      &mdash;
    <% } %>
  </td>
</tr>
<%   }
   } else { %>
<tr><td colspan="5">No applications found.</td></tr>
<% } %>
</tbody>
</table>
</div>
</main>
<footer class="foot">SiswaGigs &middot; Student gig marketplace for UiTM</footer>
</body>
</html>
