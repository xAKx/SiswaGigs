<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,java.util.Map" %>

<%!
    private String esc(Object value) {
        if (value == null) return "";
        return String.valueOf(value)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String statusClass(Object value) {
        String status = String.valueOf(value).toUpperCase();

        if ("COMPLETED".equals(status)) return "completed";

        if ("ACCEPTED".equals(status)
                || "IN_PROGRESS".equals(status)) return "active";

        if ("PENDING".equals(status)) return "pending";

        if ("OPEN".equals(status)) return "open";

        if ("REJECTED".equals(status)
                || "CANCELLED".equals(status)) return "rejected";

        return "neutral";
    }

    private String statusText(Object value) {
        if (value == null) return "Unknown";
        return String.valueOf(value).replace("_", " ");
    }
%>

<%
    Map<String, Object> profile =
        (Map<String, Object>) request.getAttribute("profile");

    if (profile == null) {
        response.sendRedirect(
            request.getContextPath() + "/dashboard");
        return;
    }

    List<Map<String, Object>> postedGigs =
        (List<Map<String, Object>>)
        request.getAttribute("postedGigs");

    List<Map<String, Object>> myApplications =
        (List<Map<String, Object>>)
        request.getAttribute("myApplications");

    List<Map<String, Object>> activeGigs =
        (List<Map<String, Object>>)
        request.getAttribute("activeGigs");

    List<Map<String, Object>> completedGigs =
        (List<Map<String, Object>>)
        request.getAttribute("completedGigs");

    int statPosted =
        ((Number) request.getAttribute("statPosted")).intValue();

    int statApplied =
        ((Number) request.getAttribute("statApplied")).intValue();

    int statPending =
        ((Number) request.getAttribute("statPending")).intValue();

    int statActive =
        ((Number) request.getAttribute("statActive")).intValue();

    int statCompleted =
        ((Number) request.getAttribute("statCompleted")).intValue();

    String ctx = request.getContextPath();
%>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1">

    <title>Dashboard | SiswaGigs</title>

    <link rel="stylesheet"
          href="<%= ctx %>/StudentDashboard.css">
</head>

<body>

    <!-- NAVIGATION BAR -->

    <header class="top">
        <div class="bar">

            <a class="brand" href="<%= ctx %>/dashboard">
                SiswaGigs
            </a>

           <nav class="main">

             <a href="<%= ctx %>/dashboard"
                aria-current="page">
                Dashboard
             </a>

             <a href="#posted-gigs">
                My Posted Gigs
             </a>

             <a href="#applications">
                My Applications
             </a>

             <a href="#active-gigs">
                My Jobs
             </a>

             <a href="#completed-gigs">
                Completed Gigs
             </a>

             <a href="<%= ctx %>/wages">
                Wage Summary
             </a>

            </nav>
            <div class="who">
                <a class="profile-link" href="#profile">

                    <span class="profile-avatar">S</span>

                    <span>
                        <%= esc(profile.get("name")) %>
                    </span>

                </a>
            </div>

        </div>
    </header>

    <main id="main">

        <!-- WELCOME SECTION -->

        <h1>Hello, <%= esc(profile.get("name")) %>!</h1>

        <p class="lead">
            Here is what is happening with your gigs.
        </p>

        <!-- STATISTICS CARDS -->

        <div class="grid g4">

            <div class="card stat">
                <b><%= statPosted %></b>
                <span>Posted Gigs</span>
            </div>

            <div class="card stat">
                <b><%= statApplied %></b>
                <span>Applications</span>
            </div>

            <div class="card stat">
                <b><%= statActive %></b>
                <span>Active Jobs</span>
            </div>

            <div class="card stat">
                <b><%= statCompleted %></b>
                <span>Completed Gigs</span>
            </div>

        </div>

        <p class="lead dashboard-pending">
            Pending applications:
            <strong><%= statPending %></strong>
        </p>

        <!-- MY POSTED GIGS -->

        <section class="dashboard-section" id="posted-gigs">

            <div class="panel-heading">

                <div>
                    <h2>My Posted Gigs</h2>
                    <p>Gigs created by your account</p>
                </div>

                <span class="count-chip">
                    <%= statPosted %> Total
                </span>

            </div>

            <div class="tw">

                <table>

                    <thead>
                        <tr>
                            <th>Gig ID</th>
                            <th>Gig Title</th>
                            <th>Price (RM)</th>
                            <th>Status</th>
                        </tr>
                    </thead>

                    <tbody>

                    <% if (postedGigs == null ||
                           postedGigs.isEmpty()) { %>

                        <tr>
                            <td colspan="4" class="empty-state">
                                You have not posted any gigs yet.
                            </td>
                        </tr>

                    <% } else {
                        for (Map<String, Object> gig :
                                postedGigs) { %>

                        <tr>

                            <td>
                                #<%= esc(gig.get("id")) %>
                            </td>

                            <td class="item-title">
                                <%= esc(gig.get("title")) %>
                            </td>

                            <td>
                                <%= esc(gig.get("price")) %>
                            </td>

                            <td>
                                <span class="status-badge
                                    <%= statusClass(gig.get("status")) %>">

                                    <%= esc(statusText(gig.get("status"))) %>

                                </span>
                            </td>

                        </tr>

                    <%  }
                       } %>

                    </tbody>

                </table>

            </div>

        </section>

        <!-- MY APPLICATIONS -->

        <section class="dashboard-section" id="applications">

            <div class="panel-heading">

                <div>
                    <h2>My Applications</h2>
                    <p>Track gigs you have applied for</p>
                </div>

                <span class="count-chip">
                    <%= statApplied %> Total
                </span>

            </div>

            <div class="tw">

                <table>

                    <thead>
                        <tr>
                            <th>Application ID</th>
                            <th>Gig ID</th>
                            <th>Gig Title</th>
                            <th>Status</th>
                        </tr>
                    </thead>

                    <tbody>

                    <% if (myApplications == null ||
                           myApplications.isEmpty()) { %>

                        <tr>
                            <td colspan="4" class="empty-state">
                                You have not applied for any gigs yet.
                            </td>
                        </tr>

                    <% } else {
                        for (Map<String, Object> app :
                                myApplications) { %>

                        <tr>

                            <td>
                                #<%= esc(app.get("id")) %>
                            </td>

                            <td>
                                #<%= esc(app.get("gigId")) %>
                            </td>

                            <td class="item-title">
                                <%= esc(app.get("title")) %>
                            </td>

                            <td>

                                <span class="status-badge
                                    <%= statusClass(app.get("status")) %>">

                                    <%= esc(statusText(app.get("status"))) %>

                                </span>

                            </td>

                        </tr>

                    <%  }
                       } %>

                    </tbody>

                </table>

            </div>

        </section>

        <!-- ACTIVE GIGS -->

        <section class="dashboard-section" id="active-gigs">

            <div class="panel-heading">

                <div>
                    <h2>Active Gigs</h2>
                    <p>Accepted and ongoing gig applications</p>
                </div>

                <span class="count-chip">
                    <%= statActive %> Active
                </span>

            </div>

            <div class="tw">

                <table>

                    <thead>
                        <tr>
                            <th>Gig ID</th>
                            <th>Gig Title</th>
                            <th>Status</th>
                        </tr>
                    </thead>

                    <tbody>

                    <% if (activeGigs == null ||
                           activeGigs.isEmpty()) { %>

                        <tr>
                            <td colspan="3" class="empty-state">
                                No active gigs at the moment.
                            </td>
                        </tr>

                    <% } else {
                        for (Map<String, Object> gig :
                                activeGigs) { %>

                        <tr>

                            <td>
                                #<%= esc(gig.get("gigId")) %>
                            </td>

                            <td class="item-title">
                                <%= esc(gig.get("title")) %>
                            </td>

                            <td>
                                <span class="status-badge active">

                                    <%= esc(statusText(gig.get("status"))) %>

                                </span>
                            </td>

                        </tr>

                    <%  }
                       } %>

                    </tbody>

                </table>

            </div>

        </section>

        <!-- COMPLETED GIGS -->

        <section class="dashboard-section" id="completed-gigs">

            <div class="panel-heading">

                <div>
                    <h2>Completed Gigs</h2>
                    <p>Your completed gig applications</p>
                </div>

                <span class="count-chip">
                    <%= statCompleted %> Completed
                </span>

            </div>

            <div class="tw">

                <table>

                    <thead>
                        <tr>
                            <th>Gig ID</th>
                            <th>Gig Title</th>
                            <th>Status</th>
                        </tr>
                    </thead>

                    <tbody>

                    <% if (completedGigs == null ||
                           completedGigs.isEmpty()) { %>

                        <tr>
                            <td colspan="3" class="empty-state">
                                No completed gigs yet.
                            </td>
                        </tr>

                    <% } else {
                        for (Map<String, Object> gig :
                                completedGigs) { %>

                        <tr>

                            <td>
                                #<%= esc(gig.get("gigId")) %>
                            </td>

                            <td class="item-title">
                                <%= esc(gig.get("title")) %>
                            </td>

                            <td>
                                <span class="status-badge completed">
                                    Completed
                                </span>
                            </td>

                        </tr>

                    <%  }
                       } %>

                    </tbody>

                </table>

            </div>

        </section>

        <!-- STUDENT PROFILE -->

        <section class="dashboard-section" id="profile">

            <div class="panel-heading">

                <div>
                    <h2>My Profile</h2>
                    <p>Your student account information</p>
                </div>

                <span class="section-chip">PROFILE</span>

            </div>

            <div class="profile-grid">

                <div class="profile-field">
                    <span>Full Name</span>
                    <strong>
                        <%= esc(profile.get("name")) %>
                    </strong>
                </div>

                <div class="profile-field">
                    <span>Email Address</span>
                    <strong>
                        <%= esc(profile.get("email")) %>
                    </strong>
                </div>

                <div class="profile-field">
                    <span>User ID</span>
                    <strong>
                        <%= esc(profile.get("userId")) %>
                    </strong>
                </div>

                <div class="profile-field">
                    <span>Account Role</span>
                    <strong>
                        <%= esc(profile.get("role")) %>
                    </strong>
                </div>

            </div>

        </section>

    </main>

    <!-- FOOTER -->

    <footer class="foot">
        SiswaGigs &middot; Student gig marketplace for UiTM
    </footer>

</body>
</html>