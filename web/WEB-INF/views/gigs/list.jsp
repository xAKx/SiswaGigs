<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@page import="java.util.List"%>
<%@page import="com.siswagigs.model.Job"%>
<%
    List<Job> gigs = (List<Job>) request.getAttribute("gigs");
    String selectedCategory = (String) request.getAttribute("selectedCategory");
    String keyword = (String) request.getAttribute("keyword");
    if (selectedCategory == null) selectedCategory = "";
    if (keyword == null) keyword = "";
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Browse gigs | SiswaGigs</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body data-page="gigs">
<a class="skip" href="#main">Skip to main content</a>
<header class="top"><div class="bar"><a class="brand" href="${pageContext.request.contextPath}/dashboard">SiswaGigs</a><div class="menu-panel" id="menu-panel"><div class="menu-inner"><nav id="main-nav" class="main" aria-label="Main"><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a><a href="${pageContext.request.contextPath}/gigs" aria-current="page">Browse gigs</a><a href="${pageContext.request.contextPath}/gigs/create">Post a gig</a><a href="${pageContext.request.contextPath}/my-applications">My applications</a><a href="${pageContext.request.contextPath}/my-jobs">My jobs</a><a href="${pageContext.request.contextPath}/worklog">Work log</a><a href="${pageContext.request.contextPath}/wages">Wages</a></nav></div></div></div></header>

<main id="main">
<h1>Browse gigs</h1>
<p class="lead">Find student gigs that match your skills.</p>

<form class="row" method="get" action="${pageContext.request.contextPath}/gigs" style="margin-bottom:1rem">
  <div style="flex:1;min-width:220px">
    <label for="q" class="help">Search gigs</label>
    <input id="q" name="q" type="search" placeholder="e.g. poster, report" value="<%= keyword %>">
  </div>
  <div style="min-width:180px">
    <label for="cat" class="help">Category</label>
    <select id="cat" name="category" onchange="this.form.submit()">
      <option value="">All categories</option>
      <option value="Design" <%= "Design".equals(selectedCategory) ? "selected" : "" %>>Design</option>
      <option value="Presentation" <%= "Presentation".equals(selectedCategory) ? "selected" : "" %>>Presentation</option>
      <option value="Video Editing" <%= "Video Editing".equals(selectedCategory) ? "selected" : "" %>>Video Editing</option>
      <option value="Writing" <%= "Writing".equals(selectedCategory) ? "selected" : "" %>>Writing</option>
      <option value="Tutoring" <%= "Tutoring".equals(selectedCategory) ? "selected" : "" %>>Tutoring</option>
    </select>
  </div>
  <div style="align-self:flex-end"><button class="btn" type="submit">Search</button></div>
</form>

<p class="help" aria-live="polite"><span id="count"><%= gigs != null ? gigs.size() : 0 %></span> gigs shown</p>

<div id="list">
<% if (gigs != null && !gigs.isEmpty()) {
     for (Job g : gigs) { %>
  <div class="card gig-item" data-title="<%= g.getJobTitle() %>" data-category="<%= g.getJobType() %>">
    <div class="row sp">
      <h2 style="margin:0"><a href="${pageContext.request.contextPath}/gigs/details?id=<%= g.getJobId() %>"><%= g.getJobTitle() %></a></h2>
      <span class="badge"><%= g.getJobType() %></span>
    </div>
    <p class="help"><%= g.getJobLocation() %> &middot; Posted by <%= g.getEmployerName() %></p>
    <p>RM<%= String.format("%.2f", g.getHourlyRate()) %>/hr</p>
  </div>
<%   }
   } else { %>
<div class="empty" id="none"><b>No gigs match your search.</b>
  <p>Try a different keyword or choose All categories.</p>
</div>
<% } %>
</div>
</main>
<footer class="foot">SiswaGigs &middot; Student gig marketplace for UiTM</footer>
</body>
</html>