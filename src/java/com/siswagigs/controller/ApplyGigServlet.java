/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.siswagigs.controller;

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
import com.siswagigs.model.SessionUser;
import com.siswagigs.security.UserSession;

@WebServlet(name = "ApplyGigServlet", urlPatterns = {"/apply-gig"})
public class ApplyGigServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        SessionUser currentUser = UserSession.get(request.getSession(false));
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        int userId = currentUser.getUserId();

        int jobId = Integer.parseInt(request.getParameter("job_id"));
        String coverLetter = request.getParameter("cover_letter");
        if (coverLetter == null || coverLetter.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/gigs/details?id=" + jobId + "&error=empty");
            return;
        }
        if (coverLetter.length() > 4000) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Cover letter must be 4,000 characters or fewer.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            // 1. Check job exists, is Open, and user is not the poster
            String jobSql = "SELECT e.user_id, j.job_status FROM JOB j " +
                            "JOIN EMPLOYER e ON j.employer_id = e.employer_id WHERE j.job_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(jobSql)) {
                ps.setInt(1, jobId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Gig not found.");
                        return;
                    }
                    if (rs.getInt("user_id") == userId) {
                        response.sendRedirect(request.getContextPath() + "/gigs/details?id=" + jobId + "&error=own_gig");
                        return;
                    }
                    if (!"Open".equalsIgnoreCase(rs.getString("job_status"))) {
                        response.sendRedirect(request.getContextPath() + "/gigs/details?id=" + jobId + "&error=closed");
                        return;
                    }
                }
            }

            // 2. Prevent duplicate application
            String dupSql = "SELECT application_id FROM APPLICATION WHERE job_id = ? AND user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(dupSql)) {
                ps.setInt(1, jobId);
                ps.setInt(2, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        response.sendRedirect(request.getContextPath() + "/my-applications?error=duplicate");
                        return;
                    }
                }
            }

            // 3. Insert application
            String insertSql = "INSERT INTO APPLICATION (user_id, job_id, application_status, cover_letter) VALUES (?, ?, 'Pending', ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, userId);
                ps.setInt(2, jobId);
                ps.setString(3, coverLetter.trim());
                ps.executeUpdate();
            }

            response.sendRedirect(request.getContextPath() + "/my-applications");
        } catch (SQLException e) {
            throw new ServletException("Database error while applying", e);
        }
    }
}