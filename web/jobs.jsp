<%@page import="java.util.List"%>
<%@page import="com.siswagigs.model.Job"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Moderate Jobs - SiswaGigs</title>
    <link rel="stylesheet" href="assets/css/style.css"> 
</head>
<body>
    <header class="top">
        <div class="bar">
            <a class="brand" href="AdminServlet">SiswaGigs Admin</a>
            <nav class="main">
                <a href="AdminServlet">Dashboard</a>
                <a href="ManageUsersServlet">Users</a>
                <a href="ModerateJobServlet" aria-current="page">Moderate Jobs</a>
            </nav>
        </div>
    </header>

    <main>
        <h1>Moderate Jobs</h1>
        
        <div class="tw">
            <table class="mobile-records">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Job Title</th>
                        <th>Status</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                <% 
                    List<Job> jobList = (List<Job>) request.getAttribute("jobList");
                    if (jobList != null && !jobList.isEmpty()) {
                        for (Job j : jobList) {
                %>
                    <tr>
                        <td><span class="cell-label">ID</span><%= j.getJobId() %></td>
                        <td><span class="cell-label">Title</span><strong><%= j.getTitle() %></strong></td>
                        <td>
                            <span class="cell-label">Status</span>
                            <span class="badge <%= j.getStatus().equalsIgnoreCase("Hidden") ? "b-bd" : "b-ok" %>">
                                <%= j.getStatus() %>
                            </span>
                        </td>
                        <td>
                            <span class="cell-label">Action</span>
                            <% if (!j.getStatus().equalsIgnoreCase("Hidden")) { %>
                                <form action="ModerateJobServlet" method="POST" style="margin:0;">
                                    <input type="hidden" name="action" value="hide">
                                    <input type="hidden" name="jobId" value="<%= j.getJobId() %>">
                                    <button type="submit" class="btn danger sm" onclick="return confirm('Hide this job?');">
                                        Hide Job
                                    </button>
                                </form>
                            <% } else { %>
                                <span class="badge b-mb">No Action</span>
                            <% } %>
                        </td>
                    </tr>
                <%      }
                    } else { %>
                    <tr><td colspan="4" class="empty" style="display:block;">No jobs found.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </main>
</body>
</html>