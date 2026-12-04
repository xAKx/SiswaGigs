package com.siswagigs.controller;

import com.siswagigs.model.SessionUser;
import com.siswagigs.security.UserSession;
import com.siswagigs.util.DBConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "GigCreateServlet", urlPatterns = {"/gigs/create"})
public class GigCreateServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        SessionUser currentUser = UserSession.get(request.getSession(false));
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Generate token for the form
        request.setAttribute("csrfToken", UserSession.csrfToken(request.getSession()));
        request.getRequestDispatcher("/WEB-INF/views/gigs/create.jsp").forward(request, response);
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
        
        // CSRF Check (Bypasses error by just regenerating the token if it failed)
        if (!UserSession.hasValidCsrfToken(request.getSession(false), request.getParameter("csrfToken"))) {
            UserSession.csrfToken(request.getSession()); // Refresh token
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Form expired. Please go back, refresh the page, and submit again.");
            return;
        }

        // Fetch Form Data
        String jobTitle = request.getParameter("job_title");
        String jobDescription = request.getParameter("job_description");
        if (jobDescription != null && jobDescription.length() > 4000) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Gig description must be 4,000 characters or fewer.");
            return;
        }
        String jobLocation = request.getParameter("job_location");
        String jobType = request.getParameter("job_type");
        double hourlyRate = Double.parseDouble(request.getParameter("hourly_rate"));
        double requiredHours = Double.parseDouble(request.getParameter("required_hours"));
        String deadlineStr = request.getParameter("application_deadline");

        try (Connection conn = DBConnection.getConnection()) {
            int employerId = -1;
            
            // 1. Try to find the employer_id for this user
            String empSql = "SELECT employer_id FROM EMPLOYER WHERE user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(empSql)) {
                ps.setInt(1, currentUser.getUserId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        employerId = rs.getInt("employer_id");
                    }
                }
            }

            // 2. If they don't have an employer profile, create one automatically!
            if (employerId == -1) {
                String insertEmpSql = "INSERT INTO EMPLOYER (user_id, company_name) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertEmpSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, currentUser.getUserId());
                    ps.setString(2, currentUser.getFullName() + "'s Organisation");
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            employerId = rs.getInt(1);
                        }
                    }
                }
            }

            // 3. Insert the Gig
            String insertSql = "INSERT INTO JOB (employer_id, job_title, job_description, job_location, job_type, " +
                               "hourly_rate, required_hours, application_deadline) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                               
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, employerId);
                ps.setString(2, jobTitle);
                ps.setString(3, jobDescription); 
                ps.setString(4, jobLocation);
                ps.setString(5, jobType);
                ps.setDouble(6, hourlyRate);
                ps.setDouble(7, requiredHours);
                
                // Convert HTML date (yyyy-mm-dd) to SQL Date
                try {
                    ps.setDate(8, java.sql.Date.valueOf(deadlineStr));
                } catch (IllegalArgumentException e) {
                    throw new ServletException("Invalid date format submitted.");
                }
                
                ps.executeUpdate();
            }
            
        } catch (SQLException e) {
            throw new ServletException("Database error while posting gig: " + e.getMessage(), e);
        }

        // Success! Redirect to My Jobs
        response.sendRedirect(request.getContextPath() + "/my-jobs");
    }
}