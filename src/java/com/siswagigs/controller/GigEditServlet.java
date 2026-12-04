package com.siswagigs.controller;

import com.siswagigs.model.Gig;
import com.siswagigs.model.SessionUser;
import com.siswagigs.security.UserSession;
import com.siswagigs.util.DBConnection;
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

@WebServlet(name = "GigEditServlet", urlPatterns = {"/gigs/edit"})
public class GigEditServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        SessionUser currentUser = UserSession.get(request.getSession(false));
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String idParam = request.getParameter("id");
        if (idParam == null || !idParam.matches("\\d+")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid gig id.");
            return;
        }
        int jobId = Integer.parseInt(idParam);
        Gig gig = null;

        try (Connection conn = DBConnection.getConnection()) {
            // Ensure the logged-in user owns this gig
            String sql = "SELECT j.job_id, j.job_title, j.job_description, j.job_type, " +
                         "j.job_location, j.job_status, j.hourly_rate, j.required_hours, " +
                         "j.application_deadline " +
                         "FROM JOB j JOIN EMPLOYER e ON j.employer_id = e.employer_id " +
                         "WHERE j.job_id = ? AND e.user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, jobId);
                ps.setInt(2, currentUser.getUserId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        gig = new Gig();
                        gig.setJobId(rs.getInt("job_id"));
                        gig.setJobTitle(rs.getString("job_title"));
                        gig.setJobDescription(rs.getString("job_description"));
                        gig.setJobType(rs.getString("job_type"));
                        gig.setJobLocation(rs.getString("job_location"));
                        gig.setJobStatus(rs.getString("job_status"));
                        gig.setHourlyRate(rs.getDouble("hourly_rate"));
                        gig.setRequiredHours(rs.getDouble("required_hours"));
                        gig.setApplicationDeadline(rs.getDate("application_deadline"));
                    }
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Error loading gig for edit", e);
        }

        if (gig == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Gig not found or you do not have permission to edit it.");
            return;
        }

        request.setAttribute("gig", gig);
        request.setAttribute("csrfToken", UserSession.csrfToken(request.getSession()));
        request.getRequestDispatcher("/WEB-INF/views/gigs/edit.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        SessionUser currentUser = UserSession.get(request.getSession(false));
        
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (!UserSession.hasValidCsrfToken(request.getSession(false), request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }

        int jobId = Integer.parseInt(request.getParameter("job_id"));
        String jobTitle = request.getParameter("job_title");
        String jobDescription = request.getParameter("job_description");
        if (jobDescription != null && jobDescription.length() > 4000) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Gig description must be 4,000 characters or fewer.");
            return;
        }
        String jobLocation = request.getParameter("job_location");
        String jobType = request.getParameter("job_type");
        String jobStatus = request.getParameter("job_status");
        double hourlyRate = Double.parseDouble(request.getParameter("hourly_rate"));
        double requiredHours = Double.parseDouble(request.getParameter("required_hours"));
        String deadlineStr = request.getParameter("application_deadline");

        try (Connection conn = DBConnection.getConnection()) {
            // Update only if the user owns the gig
            String sql = "UPDATE JOB SET job_title = ?, job_description = ?, job_location = ?, " +
                         "job_type = ?, job_status = ?, hourly_rate = ?, required_hours = ?, " +
                         "application_deadline = ? " +
                         "WHERE job_id = ? AND employer_id IN " +
                         "(SELECT employer_id FROM EMPLOYER WHERE user_id = ?)";
                         
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, jobTitle);
                ps.setString(2, jobDescription);
                ps.setString(3, jobLocation);
                ps.setString(4, jobType);
                ps.setString(5, jobStatus);
                ps.setDouble(6, hourlyRate);
                ps.setDouble(7, requiredHours);
                ps.setDate(8, java.sql.Date.valueOf(deadlineStr));
                ps.setInt(9, jobId);
                ps.setInt(10, currentUser.getUserId());
                
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new ServletException("Error updating gig", e);
        }

        response.sendRedirect(request.getContextPath() + "/my-jobs");
    }
}