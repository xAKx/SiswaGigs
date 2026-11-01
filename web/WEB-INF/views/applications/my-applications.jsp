<%-- 
    Document   : my-applications
    Created on : Nov 1, 2026, 5:47:54 PM
    Author     : akmal
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="com.siswagigs.model.GigApplication"%>

<%
    GigApplication gigApplication =
        (GigApplication) request.getAttribute("application");
%>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>My Applications | SiswaGigs</title>
    </head>
    <body>
        <h1>My Application</h1>
        <p>Veiw and Manage your gig applications.</p>

        <hr>
        
        <% if (gigApplication != null) { %>
        
            <h2>Application Details</h2>

            <p>
                <strong>Application ID:</strong>
                <%= gigApplication.getApplicationId() %>
            </p>
            
            <p>
                <strong>Gig Id:</strong>
                <%= gigApplication.getGigID() %>
            </p>
            
            <p>
                <strong>Application Status:</strong>
                <%= gigApplication.getApplicationStatus() %>
            </p>
            
            <p>
                <strong>Application Message:</strong>
                <%= gigApplication.getApplicationMessage() %>
            </p>
        
            <button type="submit" disabled>Withdraw Application</button>
            
            <% } else { %>
            <p>No Application data available.</p>
            <% } %>
    </body>
</html>
