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

@WebServlet(name = "MyJobsServlet", urlPatterns = {"/my-jobs"})
public class MyJobsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        SessionUser currentUser = UserSession.get(request.getSession(false));
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        int userId = currentUser.getUserId();

        List<GigApplication> selectedJobs = new ArrayList<>();
        List<String[]> postedJobs = new ArrayList<>(); // [job_id, job_title, hourly_rate, job_status, applicant_count]

        try (Connection conn = DBConnection.getConnection()) {
            // Table 1: Selected for me
            String sql1 = "SELECT a.application_id, a.job_id, a.application_status, j.job_title, j.hourly_rate, j.application_deadline " +
                          "FROM APPLICATION a JOIN JOB j ON a.job_id = j.job_id " +
                          "WHERE a.user_id = ? AND a.application_status = 'Hired' ORDER BY a.application_date DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql1)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        GigApplication app = new GigApplication();
                        app.setApplicationId(rs.getInt("application_id"));
                        app.setJobId(rs.getInt("job_id"));
                        app.setApplicationStatus(rs.getString("application_status"));
                        app.setJobTitle(rs.getString("job_title"));
                        app.setHourlyRate(rs.getDouble("hourly_rate"));
                        app.setApplicationDeadline(rs.getDate("application_deadline"));
                        selectedJobs.add(app);
                    }
                }
            }

            // Table 2: Gigs I posted
            String sql2 = "SELECT j.job_id, j.job_title, j.hourly_rate, j.job_status, COUNT(a.application_id) AS app_count " +
                          "FROM JOB j " +
                          "JOIN EMPLOYER e ON j.employer_id = e.employer_id " +
                          "LEFT JOIN APPLICATION a ON j.job_id = a.job_id " +
                          "WHERE e.user_id = ? " +
                          "GROUP BY j.job_id, j.job_title, j.hourly_rate, j.job_status";
            try (PreparedStatement ps = conn.prepareStatement(sql2)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        postedJobs.add(new String[]{
                            String.valueOf(rs.getInt("job_id")),
                            rs.getString("job_title"),
                            String.format("%.2f", rs.getDouble("hourly_rate")),
                            rs.getString("job_status"),
                            String.valueOf(rs.getInt("app_count"))
                        });
                    }
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Error loading my jobs", e);
        }

        request.setAttribute("selectedJobs", selectedJobs);
        request.setAttribute("postedJobs", postedJobs);
        request.getRequestDispatcher("/WEB-INF/views/applications/my-jobs.jsp").forward(request, response);
    }
}