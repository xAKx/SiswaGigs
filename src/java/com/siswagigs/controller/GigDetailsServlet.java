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
import javax.servlet.http.HttpSession;

@WebServlet(name = "GigDetailsServlet", urlPatterns = {"/gigs/details"})
public class GigDetailsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");
        if (idParam == null || !idParam.matches("\\d+")) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid gig id.");
            return;
        }
        int jobId = Integer.parseInt(idParam);
        Gig gig = null;

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT j.job_id, j.job_title, j.job_description, j.job_type, " +
                         "j.job_location, j.job_status, j.hourly_rate, j.required_hours, " +
                         "j.application_deadline, e.company_name AS employer_name " +
                         "FROM JOB j JOIN EMPLOYER e ON j.employer_id = e.employer_id " +
                         "WHERE j.job_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, jobId);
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
                        
                        // Handle potentially null company names
                        String company = rs.getString("employer_name");
                        gig.setEmployerName(company != null ? company : "UiTM Organisation");
                    }
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Error loading gig details", e);
        }

        if (gig == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Gig not found.");
            return;
        }

        request.setAttribute("gig", gig);
        HttpSession session = request.getSession(false);
        SessionUser viewer = UserSession.get(session);
        boolean acceptingApplications = "Open".equalsIgnoreCase(gig.getJobStatus());
        request.setAttribute("viewer", viewer);
        request.setAttribute("acceptingApplications", acceptingApplications);
        if (viewer != null && acceptingApplications) {
            request.setAttribute("csrfToken", UserSession.csrfToken(session));
        }
        response.setHeader("Cache-Control", "no-store");
        request.getRequestDispatcher("/WEB-INF/views/gigs/details.jsp").forward(request, response);
    }
}
