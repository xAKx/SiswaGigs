package com.siswagigs.controller;

import com.siswagigs.model.Gig;
import com.siswagigs.util.DBConnection;
import java.io.IOException;
import java.sql.Clob;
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

@WebServlet(name = "GigListServlet", urlPatterns = {"/gigs"})
public class GigListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String keyword = request.getParameter("q");
        String category = request.getParameter("category");
        if (keyword == null) keyword = "";
        if (category == null) category = "";

        List<Gig> gigs = new ArrayList<>();
        boolean hasKeyword = !keyword.trim().isEmpty();
        boolean hasCategory = !category.trim().isEmpty();

        StringBuilder sql = new StringBuilder(
            "SELECT j.job_id, j.job_title, j.job_description, j.job_type, j.job_location, j.job_status, " +
            "j.hourly_rate, j.required_hours, j.application_deadline, e.company_name AS employer_name " +
            "FROM JOB j JOIN EMPLOYER e ON j.employer_id = e.employer_id " +
            "WHERE j.job_status = 'Open' ");

        if (hasKeyword) sql.append("AND LOWER(j.job_title) LIKE ? ");
        if (hasCategory) sql.append("AND j.job_type = ? ");
        sql.append("ORDER BY j.application_deadline ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            if (hasKeyword) ps.setString(idx++, "%" + keyword.trim().toLowerCase() + "%");
            if (hasCategory) ps.setString(idx++, category);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Gig gig = new Gig();
                    gig.setJobId(rs.getInt("job_id"));
                    gig.setJobTitle(rs.getString("job_title"));
                    gig.setJobType(rs.getString("job_type"));
                    gig.setJobLocation(rs.getString("job_location"));
                    gig.setJobStatus(rs.getString("job_status"));
                    gig.setHourlyRate(rs.getDouble("hourly_rate"));
                    gig.setRequiredHours(rs.getDouble("required_hours"));
                    gig.setApplicationDeadline(rs.getDate("application_deadline"));
                    
                    // Safely handle CLOB for description
                    gig.setJobDescription(clobToString(rs.getClob("job_description")));
                    
                    String company = rs.getString("employer_name");
                    gig.setEmployerName(company != null ? company : "UiTM Organisation");
                    
                    gigs.add(gig);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Error loading gigs", e);
        }

        request.setAttribute("gigs", gigs);
        request.setAttribute("keyword", keyword);
        request.setAttribute("selectedCategory", category);
        response.setHeader("Cache-Control", "no-store");
        request.getRequestDispatcher("/WEB-INF/views/gigs/list.jsp").forward(request, response);
    }

    // Helper method to safely read CLOB data
    private String clobToString(Clob clob) throws SQLException {
        if (clob == null) return "";
        return clob.getSubString(1, (int) clob.length());
    }
}
