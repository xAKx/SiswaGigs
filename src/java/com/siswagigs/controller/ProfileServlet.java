package com.siswagigs.controller;

import com.siswagigs.model.SessionUser;
import com.siswagigs.security.PasswordHash;
import com.siswagigs.security.UserSession;
import com.siswagigs.util.AccountEmail;
import com.siswagigs.util.DBConnection;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String SAVED = "profileSaved";
    private static final String FIND_ACCOUNT = "SELECT FULL_NAME, EMAIL, PHONE_NUMBER, ROLE, PASSWORD_HASH "
            + "FROM USERS WHERE USER_ID = ?";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        SessionUser user = UserSession.get(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {
            Account account = loadAccount(connection, user.getUserId());
            if (account == null) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            user = account.user;
            UserSession.refreshUser(session, user);
            request.setAttribute("fullName", user.getFullName());
            request.setAttribute("email", user.getEmail());
            request.setAttribute("phone", account.phone);
            if (isStudent(user)) {
                request.setAttribute("skills", String.join("\n",
                        ProfileSkills.load(connection, user.getUserId()).values()));
            }
        } catch (SQLException ex) {
            log("SiswaGigs could not read the profile.", ex);
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Profile is temporarily unavailable. Please try again later.");
            return;
        }
        request.setAttribute("saved", session.getAttribute(SAVED));
        session.removeAttribute(SAVED);
        showForm(request, response, session, user, HttpServletResponse.SC_OK, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        SessionUser user = UserSession.get(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (!UserSession.hasValidCsrfToken(session, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Reopen your profile and try again.");
            return;
        }

        String fullName = input(request, "full_name");
        String email = AccountEmail.normalize(input(request, "email"));
        String phone = input(request, "phone_number");
        String skillsText = isStudent(user) ? request.getParameter("skills") : null;
        request.setAttribute("fullName", fullName);
        request.setAttribute("email", email);
        request.setAttribute("phone", phone);
        request.setAttribute("skills", skillsText);

        SessionUser updated;
        try {
            validateContact(fullName, email, phone);
            Map<String, String> skills = skillsText == null ? null : parseSkills(skillsText);
            updated = save(user.getUserId(), fullName, email, phone,
                    request.getParameter("current_password"), skills);
        } catch (FormProblem ex) {
            showForm(request, response, session, user, ex.status, ex.getMessage());
            return;
        } catch (SQLException | GeneralSecurityException ex) {
            log("SiswaGigs could not save the profile.", ex);
            showForm(request, response, session, user, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Profile could not be saved. Please try again later.");
            return;
        }
        if (updated == null) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        UserSession.refreshUser(session, updated);
        session.setAttribute(SAVED, true);
        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader("Location", request.getContextPath() + "/profile");
    }

    private SessionUser save(int userId, String fullName, String email, String phone,
            String password, Map<String, String> skills)
            throws SQLException, GeneralSecurityException, FormProblem {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Account account = loadAccount(connection, userId);
                if (account == null) {
                    connection.rollback();
                    return null;
                }
                String previousEmail = account.user.getEmail();
                if (!email.equals(previousEmail) && (password == null || password.isEmpty()
                        || password.length() > 128 || !PasswordHash.matches(password, account.passwordHash))) {
                    throw new FormProblem(HttpServletResponse.SC_BAD_REQUEST,
                            "Enter your current password to change your email address.");
                }
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE USERS SET FULL_NAME = ?, EMAIL = ?, PHONE_NUMBER = ? "
                        + "WHERE USER_ID = ? AND EMAIL = ?")) {
                    update.setString(1, fullName);
                    update.setString(2, email);
                    update.setString(3, phone.isEmpty() ? null : phone);
                    update.setInt(4, userId);
                    update.setString(5, previousEmail);
                    if (update.executeUpdate() != 1) {
                        throw new FormProblem(HttpServletResponse.SC_CONFLICT,
                                "Your account changed while you were editing. Reopen your profile and try again.");
                    }
                } catch (SQLException ex) {
                    if ("23505".equals(ex.getSQLState())) {
                        throw new FormProblem(HttpServletResponse.SC_CONFLICT,
                                "An account already uses this email address.");
                    }
                    throw ex;
                }
                if (skills != null && isStudent(account.user)) {
                    ProfileSkills.save(connection, userId, skills);
                }
                connection.commit();
                return new SessionUser(userId, fullName, email, account.user.getRole());
            } catch (SQLException | GeneralSecurityException | FormProblem ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    ex.addSuppressed(rollbackFailure);
                }
                throw ex;
            }
        }
    }

    private Account loadAccount(Connection connection, int userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(FIND_ACCOUNT)) {
            statement.setInt(1, userId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return null;
                }
                SessionUser user = new SessionUser(userId, rows.getString("FULL_NAME"),
                        rows.getString("EMAIL"), rows.getString("ROLE"));
                return new Account(user, rows.getString("PHONE_NUMBER"), rows.getString("PASSWORD_HASH"));
            }
        }
    }

    private static String input(HttpServletRequest request, String field) {
        String value = request.getParameter(field);
        return value == null ? "" : value.trim();
    }

    private static boolean isStudent(SessionUser user) {
        return "STUDENT".equals(user.getRole());
    }

    private static void validateContact(String fullName, String email, String phone) throws FormProblem {
        if (fullName.isEmpty() || fullName.length() > 100) {
            throw new FormProblem(HttpServletResponse.SC_BAD_REQUEST,
                    "Enter your full name using up to 100 characters.");
        }
        if (!AccountEmail.isValid(email)) {
            throw new FormProblem(HttpServletResponse.SC_BAD_REQUEST, "Enter a valid UiTM email address.");
        }
        if (phone.length() > 20) {
            throw new FormProblem(HttpServletResponse.SC_BAD_REQUEST,
                    "Enter a phone number using up to 20 characters.");
        }
    }

    private static Map<String, String> parseSkills(String text) throws FormProblem {
        Map<String, String> skills = new LinkedHashMap<>();
        for (String line : text.split("\\R")) {
            String name = line.trim();
            if (name.length() > 100) {
                throw new FormProblem(HttpServletResponse.SC_BAD_REQUEST,
                        "Use up to 100 characters per skill.");
            }
            if (!name.isEmpty()) {
                skills.putIfAbsent(ProfileSkills.key(name), name);
            }
        }
        return skills;
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, HttpSession session,
            SessionUser user, int status, String error) throws ServletException, IOException {
        request.setAttribute("csrfToken", UserSession.csrfToken(session));
        request.setAttribute("student", isStudent(user));
        request.setAttribute("error", error);
        response.setStatus(status);
        request.getRequestDispatcher("/WEB-INF/views/auth/profile.jsp").forward(request, response);
    }

    private static final class Account {
        private final SessionUser user;
        private final String phone;
        private final String passwordHash;

        private Account(SessionUser user, String phone, String passwordHash) {
            this.user = user;
            this.phone = phone;
            this.passwordHash = passwordHash;
        }
    }

    private static final class FormProblem extends Exception {
        private static final long serialVersionUID = 1L;
        private final int status;

        private FormProblem(int status, String message) {
            super(message);
            this.status = status;
        }
    }
}
