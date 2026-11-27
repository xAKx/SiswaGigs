/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.siswagigs.controller;

import com.siswagigs.model.GigApplication;
import com.siswagigs.model.SessionUser;
import com.siswagigs.security.UserSession;
import com.siswagigs.util.DBConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "ManageApplicationServlet", urlPatterns = {"/my-applications"})
public class ManageApplicationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        SessionUser currentUser = UserSession.get(request.getSession(false));
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        int userId = currentUser.getUserId();

        String statusFilter = request.getParameter("status");
        if (statusFilter != null) {
            statusFilter = statusFilter.trim();
        }
        boolean hasFilter = statusFilter != null && !statusFilter.isEmpty();

        List<GigApplication> applications = new ArrayList<>();

        String sql = "SELECT a.application_id, a.job_id, a.application_date, a.application_status, a.cover_letter, " +
                     "j.job_title, j.hourly_rate " +
                     "FROM APPLICATION a " +
                     "JOIN JOB j ON a.job_id = j.job_id " +
                     "WHERE a.user_id = ? " +
                     (hasFilter ? "AND a.application_status = ? " : "") +
                     "ORDER BY a.application_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            if (hasFilter) {
                ps.setString(2, statusFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    GigApplication app = new GigApplication();
                    app.setApplicationId(rs.getInt("application_id"));
                    app.setJobId(rs.getInt("job_id"));
                    app.setApplicationDate(rs.getDate("application_date"));
                    app.setApplicationStatus(rs.getString("application_status"));
                    app.setCoverLetter(rs.getString("cover_letter"));
                    app.setJobTitle(rs.getString("job_title"));
                    app.setHourlyRate(rs.getDouble("hourly_rate"));
                    applications.add(app);
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Error loading applications", e);
        }

        request.setAttribute("applications", applications);
        request.setAttribute("selectedStatus", hasFilter ? statusFilter : "");
        request.setAttribute("csrfToken", UserSession.csrfToken(request.getSession(false)));
        request.getRequestDispatcher("/WEB-INF/views/applications/my-applications.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        SessionUser currentUser = UserSession.get(request.getSession(false));
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (!UserSession.hasValidCsrfToken(request.getSession(false), request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }
        int userId = currentUser.getUserId();

        String action = request.getParameter("action");
        String appIdParam = request.getParameter("application_id");

        if ("withdraw".equals(action) && appIdParam != null) {
            int applicationId = Integer.parseInt(appIdParam);
            String sql = "DELETE FROM APPLICATION WHERE application_id = ? AND user_id = ? AND application_status = 'Pending'";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, applicationId);
                ps.setInt(2, userId);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new ServletException("Error withdrawing application", e);
            }
        }

        response.sendRedirect(request.getContextPath() + "/my-applications");
    }
}