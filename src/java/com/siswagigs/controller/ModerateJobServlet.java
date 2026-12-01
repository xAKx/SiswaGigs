package com.siswagigs.controller;

import com.siswagigs.model.Job;
import com.siswagigs.util.DBConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/ModerateJobServlet")
public class ModerateJobServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        List<Job> jobList = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection()) {
            // Using table JOB and columns job_title, job_status from schema
            String sql = "SELECT job_id, job_title, job_status FROM JOB"; 
            
            try (PreparedStatement ps = conn.prepareStatement(sql); 
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jobList.add(new Job(
                        rs.getInt("job_id"), 
                        rs.getString("job_title"), 
                        rs.getString("job_status")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        request.setAttribute("jobList", jobList);
        request.getRequestDispatcher("/jobs.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        String jobIdStr = request.getParameter("jobId");

        if ("hide".equals(action) && jobIdStr != null) {
            try (Connection conn = DBConnection.getConnection()) {
                // Update job_status to 'Hidden' in the JOB table
                String sql = "UPDATE JOB SET job_status = 'Hidden' WHERE job_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, Integer.parseInt(jobIdStr));
                    ps.executeUpdate();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        response.sendRedirect("ModerateJobServlet");
    }
}