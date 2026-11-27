<%-- 
    Document   : log
    Created on : Nov 26, 2026, 7:45:12 PM
    Author     : akmal
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@page import="java.util.List"%>
<%@page import="com.siswagigs.model.GigApplication"%>
<%@page import="com.siswagigs.model.WageLog"%>
<%
    List<GigApplication> acceptedJobs = (List<GigApplication>) request.getAttribute("acceptedJobs");
    List<WageLog> logs = (List<WageLog>) request.getAttribute("logs");
    String selectedAppId = (String) request.getAttribute("selectedAppId");
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Work log | SiswaGigs</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<a class="skip" href="#main">Skip to main content</a>
<header class="top"><div class="bar"><a class="brand" href="${pageContext.request.contextPath}/dashboard">SiswaGigs</a><div class="menu-panel" id="menu-panel"><div class="menu-inner"><nav id="main-nav" class="main" aria-label="Main"><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a><a href="${pageContext.request.contextPath}/gigs">Browse gigs</a><a href="${pageContext.request.contextPath}/gigs/create">Post a gig</a><a href="${pageContext.request.contextPath}/my-applications">My applications</a><a href="${pageContext.request.contextPath}/my-jobs">My jobs</a><a href="${pageContext.request.contextPath}/worklog" aria-current="page">Work log</a><a href="${pageContext.request.contextPath}/wages">Wages</a></nav></div></div></div></header>

<main id="main">
<h1>Work log</h1>
<p class="lead">Record the hours you worked on an accepted job. The poster uses this to pay you.</p>

<div class="grid g2" style="--desktop-columns:340px 1fr">
  <div class="card">
    <h2 style="margin-top:0">Add hours</h2>
    <form method="post" action="${pageContext.request.contextPath}/worklog">
      <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
      <div class="f">
        <label for="application_id" class="req">Job</label>
        <select id="application_id" name="application_id" required>
          <% if (acceptedJobs != null) {
               for (GigApplication job : acceptedJobs) {
                 String idStr = String.valueOf(job.getApplicationId());
                 String sel = idStr.equals(selectedAppId) ? "selected" : ""; %>
          <option value="<%= idStr %>" <%= sel %>><%= job.getJobTitle() %></option>
          <%   }
             } %>
        </select>
      </div>
      <div class="f">
        <label for="hours_worked" class="req">Hours worked</label>
        <input id="hours_worked" name="hours_worked" type="number" required min="0.5" max="12" step="0.5">
        <span class="help" id="hours_worked-h">Between 0.5 and 12 hours per entry.</span>
      </div>
      <button class="btn" type="submit">Save hours</button>
    </form>
  </div>

  <div>
    <div class="tw">
      <table class="mobile-records" role="table">
        <caption>Your logged hours</caption>
        <thead><tr><th scope="col">Job</th><th scope="col" class="n">Hours</th><th scope="col">Payment</th></tr></thead>
        <tbody>
        <% if (logs != null && !logs.isEmpty()) {
             for (WageLog w : logs) {
               String badgeCls = "Paid".equalsIgnoreCase(w.getPaymentStatus()) ? "b-ok" : "b-wn"; %>
        <tr>
          <td><span class="cell-label" aria-hidden="true">Job</span><a href="${pageContext.request.contextPath}/gigs/details?id=<%= w.getJobId() %>"><%= w.getJobTitle() %></a></td>
          <td class="n"><span class="cell-label" aria-hidden="true">Hours</span><%= w.getHoursWorked() %></td>
          <td><span class="cell-label" aria-hidden="true">Payment</span><span class="badge <%= badgeCls %>"><%= w.getPaymentStatus() %></span></td>
        </tr>
        <%   }
           } else { %>
        <tr><td colspan="3">No hours logged yet.</td></tr>
        <% } %>
        </tbody>
      </table>
    </div>
  </div>
</div>
</main>
<footer class="foot">SiswaGigs &middot; Student gig marketplace for UiTM</footer>
</body>
</html>