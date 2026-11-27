/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.siswagigs.controller;

import com.siswagigs.model.GigApplication;
import com.siswagigs.model.SessionUser;
import com.siswagigs.model.WageLog;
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

@WebServlet(name = "WorkLogServlet", urlPatterns = {"/worklog"})
public class WorkLogServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        SessionUser currentUser = UserSession.get(request.getSession(false));
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        int userId = currentUser.getUserId();

        List<GigApplication> acceptedJobs = new ArrayList<>();
        List<WageLog> logs = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {
            // Dropdown options: accepted applications for this student
            String jobSql = "SELECT a.application_id, j.job_title FROM APPLICATION a " +
                            "JOIN JOB j ON a.job_id = j.job_id " +
                            "WHERE a.user_id = ? AND a.application_status = 'Hired'";
            try (PreparedStatement ps = conn.prepareStatement(jobSql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        GigApplication app = new GigApplication();
                        app.setApplicationId(rs.getInt("application_id"));
                        app.setJobTitle(rs.getString("job_title"));
                        acceptedJobs.add(app);
                    }
                }
            }

            // Logged hours table
            String logSql = "SELECT w.wage_id, w.application_id, w.hours_worked, w.payment_status, j.job_id, j.job_title " +
                            "FROM WAGE w " +
                            "JOIN APPLICATION a ON w.application_id = a.application_id " +
                            "JOIN JOB j ON a.job_id = j.job_id " +
                            "WHERE a.user_id = ? ORDER BY w.wage_id DESC";
            try (PreparedStatement ps = conn.prepareStatement(logSql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        WageLog w = new WageLog();
                        w.setWageId(rs.getInt("wage_id"));
                        w.setApplicationId(rs.getInt("application_id"));
                        w.setJobId(rs.getInt("job_id"));
                        w.setJobTitle(rs.getString("job_title"));
                        w.setHoursWorked(rs.getDouble("hours_worked"));
                        w.setPaymentStatus(rs.getString("payment_status"));
                        logs.add(w);
                    }
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Error loading work log", e);
        }

        request.setAttribute("acceptedJobs", acceptedJobs);
        request.setAttribute("logs", logs);
        request.setAttribute("selectedAppId", request.getParameter("id"));
        request.setAttribute("csrfToken", UserSession.csrfToken(request.getSession(false)));
        request.getRequestDispatcher("/WEB-INF/views/worklog/log.jsp").forward(request, response);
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

        int appId = Integer.parseInt(request.getParameter("application_id"));
        double hours = Double.parseDouble(request.getParameter("hours_worked"));
        if (hours < 0.5 || hours > 12) {
            response.sendRedirect(request.getContextPath() + "/worklog?error=invalid_hours");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            // Verify ownership & get hourly_rate from JOB
            String rateSql = "SELECT j.hourly_rate FROM APPLICATION a " +
                             "JOIN JOB j ON a.job_id = j.job_id " +
                             "WHERE a.application_id = ? AND a.user_id = ? AND a.application_status = 'Hired'";
            double rate = 0;
            try (PreparedStatement ps = conn.prepareStatement(rateSql)) {
                ps.setInt(1, appId);
                ps.setInt(2, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid application.");
                        return;
                    }
                    rate = rs.getDouble("hourly_rate");
                }
            }

            double gross = Math.round(hours * rate * 100.0) / 100.0;
            double fee = Math.round(gross * 0.10 * 100.0) / 100.0;
            double net = Math.round((gross - fee) * 100.0) / 100.0;

            String insertSql = "INSERT INTO WAGE (application_id, hours_worked, hourly_rate, gross_pay, platform_fee, net_pay, payment_status) " +
                               "VALUES (?, ?, ?, ?, ?, ?, 'Pending')";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, appId);
                ps.setDouble(2, hours);
                ps.setDouble(3, rate);
                ps.setDouble(4, gross);
                ps.setDouble(5, fee);
                ps.setDouble(6, net);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new ServletException("Error saving work hours", e);
        }

        response.sendRedirect(request.getContextPath() + "/worklog");
    }
}