
package com.siswagigs.controller;

import com.siswagigs.model.DBConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(
    name = "DevDashboardLoginServlet",
    urlPatterns = {"/dev-dashboard-login"}
)
public class DevDashboardLoginServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // Allow testing only from this computer
        String remote = request.getRemoteAddr();

        if (!"127.0.0.1".equals(remote)
                && !"::1".equals(remote)
                && !"0:0:0:0:0:0:0:1".equals(remote)) {

            response.sendError(403, "Local testing only.");
            return;
        }

        // Find the test student
        String sql = "SELECT USER_ID, ROLE FROM USERS "
                   + "WHERE EMAIL = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "faiz.test@example.com");

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    response.sendError(
                        404, "Test student not found.");
                    return;
                }

                int userId = rs.getInt("USER_ID");
                String role = rs.getString("ROLE");

                if (!"STUDENT".equalsIgnoreCase(role)) {
                    response.sendError(
                        403, "Student account required.");
                    return;
                }

                // Create temporary student session
                HttpSession session = request.getSession();
                request.changeSessionId();

                session.setAttribute("userId", userId);
                session.setAttribute("role", role);

                // Redirect to Student Dashboard
                response.sendRedirect(
                    request.getContextPath() + "/dashboard");
            }

        } catch (SQLException e) {
            throw new ServletException(
                "Database connection failed.", e);
        }
    }
}
