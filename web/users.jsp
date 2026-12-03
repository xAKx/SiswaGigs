<%@page import="java.util.List"%>
<%@page import="com.siswagigs.model.User"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Manage Users - SiswaGigs</title>
    <link rel="stylesheet" href="assets/css/style.css"> 
</head>
<body>
    <header class="top">
        <div class="bar">
            <a class="brand" href="AdminServlet">SiswaGigs Admin</a>
            <nav class="main">
                <a href="AdminServlet">Dashboard</a>
                <a href="ManageUsersServlet" aria-current="page">Users</a>
                <a href="ModerateJobServlet">Moderate Jobs</a>
            </nav>
        </div>
    </header>

    <main>
        <h1>Manage Users</h1>
        
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert bad"><%= request.getAttribute("error") %></div>
        <% } %>

        <div class="tw">
            <table class="mobile-records">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                <% 
                    List<User> userList = (List<User>) request.getAttribute("userList");
                    if (userList != null && !userList.isEmpty()) {
                        for (User u : userList) {
                            pageContext.setAttribute("listedUser", u);
                %>
                    <tr>
                        <td><span class="cell-label">ID</span><%= u.getUserId() %></td>
                        <td><span class="cell-label">Name</span><c:out value="${listedUser.fullName}" /></td>
                        <td><span class="cell-label">Email</span><c:out value="${listedUser.email}" /></td>
                        <td>
                            <span class="cell-label">Role</span>
                            <span class="badge <%= u.getRole().equalsIgnoreCase("ADMIN") ? "b-bd" : "b-mb" %>">
                                <%= u.getRole() %>
                            </span>
                        </td>
                        <td>
                            <span class="cell-label">Action</span>
                            <form action="ManageUsersServlet" method="POST" style="margin:0;">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="userId" value="<%= u.getUserId() %>">
                                <button type="submit" class="btn danger sm" onclick="return confirm('Delete user?');">
                                    Delete
                                </button>
                            </form>
                        </td>
                    </tr>
                <%      }
                    } else { %>
                    <tr><td colspan="5" class="empty" style="display:block;">No users found.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </main>
</body>
</html>
