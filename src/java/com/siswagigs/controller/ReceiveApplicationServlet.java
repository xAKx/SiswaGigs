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

@WebServlet(name = "ReceivedApplicationsServlet", urlPatterns = {"/received-applications"})
public class ReceiveApplicationServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        SessionUser currentUser = UserSession.get(request.getSession(false));
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        int userId = currentUser.getUserId();

        List<String[]> myGigs = new ArrayList<>(); // [job_id, job_title]
        List<GigApplication> applications = new ArrayList<>();
        String gigIdParam = request.getParameter("gigId");
        Integer selectedGigId = null;

        try (Connection conn = DBConnection.getConnection()) {
            // 1. Load gigs posted by this user for the dropdown
            String gigsSql = "SELECT j.job_id, j.job_title FROM JOB j " +
                             "JOIN EMPLOYER e ON j.employer_id = e.employer_id " +
                             "WHERE e.user_id = ? ORDER BY j.job_id DESC";
            try (PreparedStatement ps = conn.prepareStatement(gigsSql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String idStr = String.valueOf(rs.getInt("job_id"));
                        myGigs.add(new String[]{ idStr, rs.getString("job_title") });
                        if (gigIdParam != null && gigIdParam.equals(idStr)) {
                            selectedGigId = rs.getInt("job_id");
                        }
                    }
                }
            }

            if (selectedGigId == null && !myGigs.isEmpty()) {
                selectedGigId = Integer.parseInt(myGigs.get(0)[0]);
            }

            // 2. Load applications for the selected gig (owned by this user)
            if (selectedGigId != null) {
                String appsSql = "SELECT a.application_id, a.user_id, a.job_id, a.application_date, " +
                                 "a.application_status, a.cover_letter, u.full_name " +
                                 "FROM APPLICATION a " +
                                 "JOIN JOB j ON a.job_id = j.job_id " +
                                 "JOIN EMPLOYER e ON j.employer_id = e.employer_id " +
                                 "JOIN USERS u ON a.user_id = u.user_id " +
                                 "WHERE a.job_id = ? AND e.user_id = ? " +
                                 "ORDER BY a.application_date DESC";
                try (PreparedStatement ps = conn.prepareStatement(appsSql)) {
                    ps.setInt(1, selectedGigId);
                    ps.setInt(2, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            GigApplication app = new GigApplication();
                            app.setApplicationId(rs.getInt("application_id"));
                            app.setUserId(rs.getInt("user_id"));
                            app.setJobId(rs.getInt("job_id"));
                            app.setApplicationDate(rs.getDate("application_date"));
                            app.setApplicationStatus(rs.getString("application_status"));
                            app.setCoverLetter(rs.getString("cover_letter"));
                            app.setApplicantName(rs.getString("full_name"));
                            applications.add(app);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Error loading received applications", e);
        }

        request.setAttribute("myGigs", myGigs);
        request.setAttribute("selectedGigId", selectedGigId != null ? String.valueOf(selectedGigId) : "");
        request.setAttribute("applications", applications);
        request.setAttribute("csrfToken", UserSession.csrfToken(request.getSession(false)));
        request.getRequestDispatcher("/WEB-INF/views/applications/received.jsp").forward(request, response);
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
        String gigIdParam = request.getParameter("gig_id");

        String newStatus = null;
        if ("accept".equals(action)) {
            newStatus = "Hired";
        } else if ("reject".equals(action)) {
            newStatus = "Rejected";
        }

        if (newStatus != null && appIdParam != null) {
            int applicationId = Integer.parseInt(appIdParam);
            // Only update if the logged-in user owns the gig
            String sql = "UPDATE APPLICATION SET application_status = ? " +
                         "WHERE application_id = ? AND application_status = 'Pending' " +
                         "AND job_id IN (SELECT j.job_id FROM JOB j JOIN EMPLOYER e ON j.employer_id = e.employer_id WHERE e.user_id = ?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, newStatus);
                ps.setInt(2, applicationId);
                ps.setInt(3, userId);
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new ServletException("Error updating application status", e);
            }
        }

        String redirectUrl = request.getContextPath() + "/received-applications";
        if (gigIdParam != null && !gigIdParam.isEmpty()) {
            redirectUrl += "?gigId=" + gigIdParam;
        }
        response.sendRedirect(redirectUrl);
    }
}