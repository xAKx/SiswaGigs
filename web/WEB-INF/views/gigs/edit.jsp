<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@page import="com.siswagigs.model.Job"%>
<%
    Job gig = (Job) request.getAttribute("gig");
%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Edit gig | SiswaGigs</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body data-page="gigs/edit">
<a class="skip" href="#main">Skip to main content</a>
<header class="top"><div class="bar"><a class="brand" href="${pageContext.request.contextPath}/dashboard">SiswaGigs</a><div class="menu-panel" id="menu-panel"><div class="menu-inner"><nav id="main-nav" class="main" aria-label="Main"><a href="${pageContext.request.contextPath}/dashboard">Dashboard</a><a href="${pageContext.request.contextPath}/gigs">Browse gigs</a><a href="${pageContext.request.contextPath}/gigs/create">Post a gig</a><a href="${pageContext.request.contextPath}/my-applications">My applications</a><a href="${pageContext.request.contextPath}/my-jobs" aria-current="page">My jobs</a><a href="${pageContext.request.contextPath}/worklog">Work log</a><a href="${pageContext.request.contextPath}/wages">Wages</a></nav></div></div></div></header>

<main id="main">
<nav class="crumbs" aria-label="Breadcrumb"><a href="${pageContext.request.contextPath}/my-jobs">My jobs</a> &rsaquo; <span aria-current="page">Edit gig</span></nav>
<h1>Edit gig</h1>
<p class="lead">Update the details applicants see.</p>

<div class="card" style="max-width:680px">
  <form method="post" action="${pageContext.request.contextPath}/gigs/edit">
    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}' />">
    <input type="hidden" name="job_id" value="<%= gig.getJobId() %>">

    <div class="f">
      <label for="job_location" class="req">Job location</label>
      <input id="job_location" name="job_location" type="text" required value="<%= gig.getJobLocation() %>">
      <span class="err" role="alert">Please enter a location.</span>
    </div>
    
    <div class="f">
      <label for="required_hours" class="req">Required hours</label>
      <input id="required_hours" name="required_hours" type="number" min="0.5" step="0.5" required value="<%= gig.getRequiredHours() %>">
      <span class="err" role="alert">Enter the estimated hours.</span>
    </div>
    
    <div class="f">
      <label for="application_deadline" class="req">Application deadline</label>
      <input id="application_deadline" name="application_deadline" type="date" required value="<%= gig.getApplicationDeadline() %>">
      <span class="err" role="alert">Please select a deadline.</span>
    </div>

    <div class="f">
      <label for="title" class="req">Gig title</label>
      <input id="title" name="job_title" type="text" required maxlength="100" value="<%= gig.getJobTitle() %>">
      <span class="help" id="title-h">Short and specific, e.g. Design event poster for club</span>
      <span class="err" role="alert">Please fill in this field.</span>
    </div>

    <div class="two">
      <div class="f">
        <label for="category" class="req">Job type</label>
        <select id="category" name="job_type" required>
          <option value="Design" <%= "Design".equals(gig.getJobType()) ? "selected" : "" %>>Design</option>
          <option value="Presentation" <%= "Presentation".equals(gig.getJobType()) ? "selected" : "" %>>Presentation</option>
          <option value="Video Editing" <%= "Video Editing".equals(gig.getJobType()) ? "selected" : "" %>>Video Editing</option>
          <option value="Writing" <%= "Writing".equals(gig.getJobType()) ? "selected" : "" %>>Writing</option>
          <option value="Tutoring" <%= "Tutoring".equals(gig.getJobType()) ? "selected" : "" %>>Tutoring</option>
        </select>
        <span class="err" role="alert">Please choose an option.</span>
      </div>

      <div class="f">
        <label for="hourly_rate" class="req">Hourly rate (RM)</label>
        <input id="hourly_rate" name="hourly_rate" type="number" required min="5" max="100" step="0.50" value="<%= String.format("%.2f", gig.getHourlyRate()) %>">
        <span class="help" id="hourly_rate-h">Platform fee of 10% is deducted from the student's pay.</span>
        <span class="err" role="alert">Enter a rate between RM5 and RM100.</span>
      </div>
    </div>

    <div class="f">
      <label for="status" class="req">Status</label>
      <select id="status" name="job_status" required>
        <option value="Open" <%= "Open".equals(gig.getJobStatus()) ? "selected" : "" %>>Open</option>
        <option value="In progress" <%= "In progress".equals(gig.getJobStatus()) ? "selected" : "" %>>In progress</option>
        <option value="Closed" <%= "Closed".equals(gig.getJobStatus()) ? "selected" : "" %>>Closed</option>
      </select>
      <span class="err" role="alert">Please choose an option.</span>
    </div>

    <div class="f">
      <label for="description" class="req">Description</label>
      <textarea id="description" name="job_description" required minlength="20"><%= gig.getJobDescription() %></textarea>
      <span class="help" id="description-h">What needs doing, expected output and deadline.</span>
      <span class="err" role="alert">Describe the task in at least 20 characters.</span>
    </div>

    <div class="row">
      <a class="btn alt" href="${pageContext.request.contextPath}/my-jobs">Cancel</a>
      <button class="btn" type="submit">Update gig</button>
    </div>
  </form>
</div>
</main>
<footer class="foot">SiswaGigs &middot; Student gig marketplace for UiTM</footer>
</body>
</html>