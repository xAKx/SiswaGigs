<%-- 
    Document   : my-job.jsp
    Created on : Nov 26, 2026, 7:44:18 PM
    Author     : akmal
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.siswagigs.model.GigApplication"%>
<%
    List<GigApplication> selectedJobs = (List<GigApplication>) request.getAttribute("selectedJobs");
    List<String[]> postedJobs = (List<String[]>) request.getAttribute("postedJobs");
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>My jobs | SiswaGigs</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<a class="skip" href="#main">Skip to main content</a>
<header class="top"><div class="bar"><a class="brand" href="${pageContext.request.contextPath}/dashboard">SiswaGigs</a><div class="menu-panel" id="menu-panel"><div class="menu-inner"><nav id="main-nav" class="main" aria-label="Main"><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a><a href="${pageContext.request.contextPath}/gigs">Browse gigs</a><a href="${pageContext.request.contextPath}/gigs/create">Post a gig</a><a href="${pageContext.request.contextPath}/my-applications">My applications</a><a href="${pageContext.request.contextPath}/my-jobs" aria-current="page">My jobs</a><a href="${pageContext.request.contextPath}/worklog">Work log</a><a href="${pageContext.request.contextPath}/wages">Wages</a></nav></div></div></div></header>

<main id="main">
<h1>My jobs</h1>
<p class="lead">Gigs you were selected for and gigs you posted.</p>

<h2>Selected for me</h2>
<div class="tw">
<table class="mobile-records" role="table">
<caption>Jobs you are working on</caption>
<thead><tr><th scope="col">Gig</th><th scope="col" class="n">Rate</th><th scope="col">Deadline</th><th scope="col">Status</th><th scope="col">Action</th></tr></thead>
<tbody>
<% if (selectedJobs != null && !selectedJobs.isEmpty()) {
     for (GigApplication job : selectedJobs) { %>
<tr>
  <td><span class="cell-label" aria-hidden="true">Gig</span><a href="${pageContext.request.contextPath}/gigs/details?id=<%= job.getJobId() %>"><%= job.getJobTitle() %></a></td>
  <td class="n"><span class="cell-label" aria-hidden="true">Rate</span>RM<%= String.format("%.2f", job.getHourlyRate()) %></td>
  <td><span class="cell-label" aria-hidden="true">Deadline</span><%= job.getApplicationDeadline() %></td>
  <td><span class="cell-label" aria-hidden="true">Status</span><span class="badge b-ok"><%= job.getApplicationStatus() %></span></td>
  <td><span class="cell-label" aria-hidden="true">Action</span><a href="${pageContext.request.contextPath}/worklog?id=<%= job.getApplicationId() %>">Log hours</a></td>
</tr>
<%   }
   } else { %>
<tr><td colspan="5">You have not been selected for any gigs yet.</td></tr>
<% } %>
</tbody>
</table>
</div>

<h2>Gigs I posted</h2>
<div class="tw">
<table class="mobile-records" role="table">
<caption>Your posted gigs</caption>
<thead><tr><th scope="col">Gig</th><th scope="col" class="n">Rate</th><th scope="col">Status</th><th scope="col">Applicants</th><th scope="col">Action</th></tr></thead>
<tbody>
<% if (postedJobs != null && !postedJobs.isEmpty()) {
     for (String[] p : postedJobs) { %>
<tr>
  <td><span class="cell-label" aria-hidden="true">Gig</span><a href="${pageContext.request.contextPath}/gigs/details?id=<%= p[0] %>"><%= p[1] %></a></td>
  <td class="n"><span class="cell-label" aria-hidden="true">Rate</span>RM<%= p[2] %></td>
  <td><span class="cell-label" aria-hidden="true">Status</span><span class="badge b-ok"><%= p[3] %></span></td>
  <td><span class="cell-label" aria-hidden="true">Applicants</span><a href="${pageContext.request.contextPath}/received-applications?gigId=<%= p[0] %>"><%= p[4] %></a></td>
  <td><span class="cell-label" aria-hidden="true">Action</span><a href="${pageContext.request.contextPath}/gigs/edit?id=<%= p[0] %>">Edit</a></td>
</tr>
<%   }
   } else { %>
<tr><td colspan="5">You have not posted any gigs yet.</td></tr>
<% } %>
</tbody>
</table>
</div>
</main>
<footer class="foot">SiswaGigs &middot; Student gig marketplace for UiTM</footer>
</body>
</html>
