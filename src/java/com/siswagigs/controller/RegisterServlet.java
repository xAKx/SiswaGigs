package com.siswagigs.controller;

import com.siswagigs.security.PasswordHash;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.sql.DataSource;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String CSRF_TOKEN = "registrationToken";
    private static final String REGISTERED = "registrationComplete";
    private static final Pattern UITM_EMAIL = Pattern.compile(
            "[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*"
            + "@(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\\.)*uitm\\.edu\\.my");
    private static final String INSERT_STUDENT = "INSERT INTO USERS "
            + "(FULL_NAME, EMAIL, PHONE_NUMBER, PASSWORD_HASH, ROLE) "
            + "VALUES (?, ?, ?, ?, 'STUDENT')";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute(REGISTERED) != null) {
            session.removeAttribute(REGISTERED);
            request.setAttribute("registrationComplete", true);
        }
        showForm(request, response, HttpServletResponse.SC_OK, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        String csrfToken = request.getParameter("csrfToken");
        if (session == null || csrfToken == null || !csrfToken.equals(session.getAttribute(CSRF_TOKEN))) {
            showForm(request, response, HttpServletResponse.SC_FORBIDDEN,
                    "This form expired. Enter your details and try again.");
            return;
        }

        String fullName = input(request, "full_name");
        String email = input(request, "email").toLowerCase(Locale.ROOT);
        String phone = input(request, "phone_number");
        String password = request.getParameter("password");
        String error = validate(fullName, email, phone, password, request.getParameter("confirm"));
        request.setAttribute("fullName", fullName);
        request.setAttribute("email", email);
        request.setAttribute("phone", phone);
        if (error != null) {
            showForm(request, response, HttpServletResponse.SC_BAD_REQUEST, error);
            return;
        }

        try {
            DataSource dataSource = InitialContext.doLookup("jdbc/SiswaGigs");
            String passwordHash = PasswordHash.create(password);
            try (Connection connection = dataSource.getConnection();
                    PreparedStatement statement = connection.prepareStatement(INSERT_STUDENT)) {
                statement.setString(1, fullName);
                statement.setString(2, email);
                statement.setString(3, phone.isEmpty() ? null : phone);
                statement.setString(4, passwordHash);
                statement.executeUpdate();
            }
        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) {
                showForm(request, response, HttpServletResponse.SC_CONFLICT,
                        "An account already uses this email address.");
            } else {
                showDatabaseError(request, response, ex);
            }
            return;
        } catch (NamingException ex) {
            showDatabaseError(request, response, ex);
            return;
        } catch (GeneralSecurityException ex) {
            log("Could not hash a SiswaGigs password.", ex);
            showForm(request, response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Registration is temporarily unavailable. Please try again later.");
            return;
        }

        session.setAttribute(REGISTERED, true);
        response.setHeader("Cache-Control", "no-store");
        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader("Location", request.getContextPath() + "/register");
    }

    private static String input(HttpServletRequest request, String field) {
        String value = request.getParameter(field);
        return value == null ? "" : value.trim();
    }

    private static String validate(String fullName, String email, String phone,
            String password, String confirmation) {
        if (fullName.isEmpty() || fullName.length() > 100) {
            return "Enter your full name using up to 100 characters.";
        }
        if (email.length() > 100 || !UITM_EMAIL.matcher(email).matches()) {
            return "Enter a valid UiTM email address.";
        }
        if (phone.length() > 20) {
            return "Enter a phone number using up to 20 characters.";
        }
        if (password == null || password.length() < 8 || password.length() > 128) {
            return "Use a password between 8 and 128 characters.";
        }
        if (!password.equals(confirmation)) {
            return "Enter the same password in both password fields.";
        }
        return null;
    }

    private void showDatabaseError(HttpServletRequest request, HttpServletResponse response,
            Exception cause) throws ServletException, IOException {
        log("SiswaGigs registration could not reach or write to the database.", cause);
        showForm(request, response, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                "Registration is temporarily unavailable. Please try again later.");
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response,
            int status, String error) throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute(CSRF_TOKEN) == null) {
            session.setAttribute(CSRF_TOKEN, UUID.randomUUID().toString());
        }
        request.setAttribute("error", error);
        response.setHeader("Cache-Control", "no-store");
        response.setStatus(status);
        request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
    }
}
