
package com.siswagigs.controller;

import com.siswagigs.util.DBConnection;
import com.siswagigs.model.SessionUser;
import com.siswagigs.security.UserSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard"})
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // STEP 1: Check login session
        HttpSession session = request.getSession(false);
        SessionUser currentUser = UserSession.get(session);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (!"STUDENT".equals(currentUser.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        int userId = currentUser.getUserId();
        response.setHeader("Cache-Control", "no-store");

        Map<String, Object> profile = new HashMap<>();
        List<Map<String, Object>> postedGigs = new ArrayList<>();
        List<Map<String, Object>> myApplications = new ArrayList<>();
        List<Map<String, Object>> activeGigs = new ArrayList<>();
        List<Map<String, Object>> completedGigs = new ArrayList<>();

        int pendingCount = 0;

        try (Connection con = DBConnection.getConnection()) {

            // STEP 2: Retrieve student profile
            String profileSQL =
                "SELECT USER_ID, FULL_NAME, EMAIL, ROLE " +
                "FROM USERS WHERE USER_ID = ?";

            try (PreparedStatement ps =
                    con.prepareStatement(profileSQL)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        profile.put("userId", rs.getInt("USER_ID"));
                        profile.put("name", rs.getString("FULL_NAME"));
                        profile.put("email", rs.getString("EMAIL"));
                        profile.put("role", rs.getString("ROLE"));
                    }
                }
            }

            // Prevent access if user does not exist
            if (profile.isEmpty()) {
                session.invalidate();
                response.sendRedirect(
                    request.getContextPath() + "/login");
                return;
            }

            // Allow student accounts only
            if (!"STUDENT".equalsIgnoreCase(
                    String.valueOf(profile.get("role")))) {

                response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Student access only.");
                return;
            }

            // STEP 3: Retrieve student's posted gigs
            String gigsSQL =
                "SELECT J.JOB_ID AS GIG_ID, J.JOB_TITLE AS TITLE, J.JOB_STATUS AS STATUS, J.HOURLY_RATE AS PRICE " +
                "FROM JOB J JOIN EMPLOYER E ON J.EMPLOYER_ID = E.EMPLOYER_ID WHERE E.USER_ID = ? " +
                "ORDER BY J.JOB_ID DESC";

            try (PreparedStatement ps =
                    con.prepareStatement(gigsSQL)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {

                        Map<String, Object> gig = new HashMap<>();

                        gig.put("id", rs.getInt("GIG_ID"));
                        gig.put("title", rs.getString("TITLE"));
                        gig.put("status", rs.getString("STATUS"));
                        gig.put("price", rs.getBigDecimal("PRICE"));

                        postedGigs.add(gig);
                    }
                }
            }

            // STEP 4: Retrieve student's applications
            String applicationSQL =
                "SELECT A.APPLICATION_ID, A.APPLICATION_STATUS AS STATUS, " +
                "G.JOB_ID AS GIG_ID, G.JOB_TITLE AS TITLE " +
                "FROM APPLICATION A " +
                "JOIN JOB G ON A.JOB_ID = G.JOB_ID " +
                "WHERE A.USER_ID = ? " +
                "ORDER BY A.APPLICATION_ID DESC";

            try (PreparedStatement ps =
                    con.prepareStatement(applicationSQL)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {

                        Map<String, Object> application =
                            new HashMap<>();

                        application.put("id",
                            rs.getInt("APPLICATION_ID"));

                        application.put("gigId",
                            rs.getInt("GIG_ID"));

                        application.put("title",
                            rs.getString("TITLE"));

                        application.put("status",
                            rs.getString("STATUS"));

                        myApplications.add(application);
                    }
                }
            }

            // STEP 5: Categorize applications
            for (Map<String, Object> application :
                    myApplications) {

                String status = String.valueOf(
                    application.get("status")).toUpperCase(java.util.Locale.ROOT);

                switch (status) {

                    case "PENDING":
                        pendingCount++;
                        break;

                    case "HIRED":
                        activeGigs.add(application);
                        break;


                    default:
                        break;
                }
            }

            // STEP 6: Dashboard statistics
            request.setAttribute("profile", profile);
            request.setAttribute("postedGigs", postedGigs);
            request.setAttribute("myApplications", myApplications);
            request.setAttribute("activeGigs", activeGigs);
            request.setAttribute("completedGigs", completedGigs);

            request.setAttribute("statPosted",
                postedGigs.size());

            request.setAttribute("statApplied",
                myApplications.size());

            request.setAttribute("statPending",
                pendingCount);

            request.setAttribute("statActive",
                activeGigs.size());

            request.setAttribute("statCompleted",
                completedGigs.size());

            // STEP 7: Display student dashboard
            request.getRequestDispatcher(
                "/WEB-INF/views/student.jsp"
            ).forward(request, response);

        } catch (SQLException e) {
            log("Dashboard database error", e);

            throw new ServletException(
                "Unable to load student dashboard.", e);
        }
    }
}
