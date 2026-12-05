package com.siswagigs.controller;

import com.siswagigs.util.DBConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "AdminServlet", urlPatterns = {"/AdminServlet", "/my-admin"})
public class AdminServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        int totalUsers = 0;
        int totalJobs = 0;

        try (Connection conn = DBConnection.getConnection()) {
            // Count users
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM USERS"); 
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalUsers = rs.getInt(1);
            }
            // Count jobs (Table is named JOB)
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM JOB"); 
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) totalJobs = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        request.setAttribute("totalUsers", totalUsers);
        request.setAttribute("totalJobs", totalJobs);
        request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
    }
}
