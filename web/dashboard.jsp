<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin Dashboard - SiswaGigs</title>
    <link rel="stylesheet" href="assets/css/style.css"> 
</head>
<body>
    <%@ include file="/WEB-INF/views/shared/site-header.jspf" %>

    <main>
        <h1>Platform Overview</h1>
        <p class="lead">Welcome to the admin control panel.</p>

        <div class="grid g2">
            <div class="card stat">
                <b><%= request.getAttribute("totalUsers") %></b>
                <span>Registered Users</span>
            </div>
            <div class="card stat">
                <b><%= request.getAttribute("totalJobs") %></b>
                <span>Job Listings</span>
            </div>
        </div>
    </main>
</body>
</html>
