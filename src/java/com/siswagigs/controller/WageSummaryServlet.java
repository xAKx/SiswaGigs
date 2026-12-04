package com.siswagigs.controller;

import com.siswagigs.util.DBConnection;
import com.siswagigs.model.SessionUser;
import com.siswagigs.security.UserSession;
import java.io.IOException;
import java.math.BigDecimal;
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

@WebServlet(name = "WageSummaryServlet", urlPatterns = {"/wages"})
public class WageSummaryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Check student login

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

        // 2. Get payment filter

        String filter = request.getParameter("status");

        if (!"PAID".equals(filter)
                && !"PENDING".equals(filter)) {
            filter = "ALL";
        }

        // 3. Prepare payment records and totals

        List<Map<String, Object>> payments =
                new ArrayList<Map<String, Object>>();

        BigDecimal totalEarnings = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalPending = BigDecimal.ZERO;

        // 4. SQL query

        String sql = "SELECT P.WAGE_ID AS PAYMENT_ID, "
                + "G.JOB_TITLE AS TITLE, P.NET_PAY AS AMOUNT, "
                + "P.PAYMENT_STATUS, P.PAYMENT_DATE "
                + "FROM WAGE P "
                + "JOIN APPLICATION A "
                + "ON P.APPLICATION_ID = A.APPLICATION_ID "
                + "JOIN JOB G "
                + "ON A.JOB_ID = G.JOB_ID "
                + "WHERE A.USER_ID = ? "
                + "ORDER BY P.WAGE_ID DESC";

        String studentName = "";

        try (Connection con = DBConnection.getConnection()) {

            // 5. Retrieve student name

            String userSql = "SELECT FULL_NAME, ROLE FROM USERS "
                    + "WHERE USER_ID = ?";

            try (PreparedStatement ps =
                    con.prepareStatement(userSql)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        if (!"STUDENT".equals(rs.getString("ROLE"))) {
                            response.sendError(HttpServletResponse.SC_FORBIDDEN);
                            return;
                        }
                        studentName = rs.getString("FULL_NAME");
                    } else {
                        response.sendError(404,
                                "Student account not found.");
                        return;
                    }
                }
            }

            // 6. Retrieve payment information

            try (PreparedStatement ps =
                    con.prepareStatement(sql)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        BigDecimal amount =
                                rs.getBigDecimal("AMOUNT");

                        String status =
                                rs.getString("PAYMENT_STATUS");

                        // Calculate total earnings

                        totalEarnings =
                                totalEarnings.add(amount);

                        // Calculate paid amount

                        if ("PAID".equalsIgnoreCase(status)) {

                            totalPaid = totalPaid.add(amount);

                        } else if ("PENDING".equalsIgnoreCase(status)) {

                            totalPending =
                                    totalPending.add(amount);
                        }

                        // Apply payment status filter

                        if ("ALL".equals(filter)
                                || filter.equalsIgnoreCase(status)) {

                            Map<String, Object> payment =
                                    new HashMap<String, Object>();

                            payment.put("paymentId",
                                    rs.getInt("PAYMENT_ID"));

                            payment.put("title",
                                    rs.getString("TITLE"));

                            payment.put("amount", amount);

                            payment.put("status", status);

                            payment.put("paymentDate",
                                    rs.getDate("PAYMENT_DATE"));

                            payments.add(payment);
                        }
                    }
                }
            }

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to retrieve wage information.", e);
        }

        // 7. Send information to JSP

        request.setAttribute("studentName", studentName);
        request.setAttribute("payments", payments);
        request.setAttribute("totalEarnings", totalEarnings);
        request.setAttribute("totalPaid", totalPaid);
        request.setAttribute("totalPending", totalPending);
        request.setAttribute("filter", filter);

        // 8. Display Wage Summary page

        request.getRequestDispatcher("/WEB-INF/views/summary.jsp")
                .forward(request, response);
    }
}