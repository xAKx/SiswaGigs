package com.siswagigs.controller;

import com.siswagigs.model.SessionUser;
import com.siswagigs.security.PasswordHash;
import com.siswagigs.security.UserSession;
import com.siswagigs.util.DBConnection;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String INVALID_CREDENTIALS = "The email or password is incorrect.";
    private static final String FIND_USER = "SELECT USER_ID, FULL_NAME, EMAIL, ROLE, PASSWORD_HASH "
            + "FROM USERS WHERE EMAIL = ?";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        SessionUser user = UserSession.get(request.getSession(false));
        if (user != null) {
            response.sendRedirect(request.getContextPath() + landingPath(request, user));
            return;
        }
        showLogin(request, response, HttpServletResponse.SC_OK, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        SessionUser user = UserSession.get(session);
        if (user != null) {
            redirectAfterLogin(request, response, user);
            return;
        }
        if (!UserSession.hasValidCsrfToken(session, request.getParameter("csrfToken"))) {
            showLogin(request, response, HttpServletResponse.SC_FORBIDDEN,
                    "This form expired. Enter your details and try again.");
            return;
        }

        String enteredEmail = request.getParameter("email");
        String email = enteredEmail == null ? "" : enteredEmail.trim().toLowerCase(Locale.ROOT);
        String password = request.getParameter("password");
        if (email.length() <= 100) {
            request.setAttribute("email", email);
        }
        if (email.isEmpty() || email.length() > 100 || password == null
                || password.length() < 8 || password.length() > 128) {
            showLogin(request, response, HttpServletResponse.SC_BAD_REQUEST, INVALID_CREDENTIALS);
            return;
        }

        try {
            user = authenticate(email, password);
        } catch (SQLException | GeneralSecurityException ex) {
            log("SiswaGigs could not complete sign-in.", ex);
            showLogin(request, response, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Login is temporarily unavailable. Please try again later.");
            return;
        }
        if (user == null) {
            showLogin(request, response, HttpServletResponse.SC_BAD_REQUEST, INVALID_CREDENTIALS);
            return;
        }

        UserSession.signIn(request, session, user);
        redirectAfterLogin(request, response, user);
    }

    private SessionUser authenticate(String email, String password)
            throws SQLException, GeneralSecurityException {
        
        // CHANGED HERE: Using DBConnection instead of InitialContext
        SessionUser user = null;
        String storedHash = null;
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_USER)) {
            
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    user = new SessionUser(result.getInt("USER_ID"), result.getString("FULL_NAME"),
                            result.getString("EMAIL"), result.getString("ROLE"));
                    storedHash = result.getString("PASSWORD_HASH");
                }
            }
        }
        return PasswordHash.matches(password, storedHash) ? user : null;
    }

    private void showLogin(HttpServletRequest request, HttpServletResponse response,
            int status, String error) throws ServletException, IOException {
        request.setAttribute("csrfToken", UserSession.csrfToken(request.getSession()));
        request.setAttribute("gigId", requestedGigId(request));
        request.setAttribute("error", error);
        response.setStatus(status);
        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
    }

    private static String landingPath(HttpServletRequest request, SessionUser user) {
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return "/AdminServlet";
        }
        Integer gigId = requestedGigId(request);
        return gigId == null ? "/dashboard" : "/gigs/details?id=" + gigId;
    }

    private static Integer requestedGigId(HttpServletRequest request) {
        try {
            int gigId = Integer.parseInt(request.getParameter("gigId"));
            return gigId > 0 ? gigId : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void redirectAfterLogin(HttpServletRequest request, HttpServletResponse response,
            SessionUser user) {
        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader("Location", request.getContextPath() + landingPath(request, user));
    }
}
