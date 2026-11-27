package com.siswagigs.controller;

import com.siswagigs.security.UserSession;
import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setHeader("Cache-Control", "no-store");
        HttpSession session = request.getSession(false);
        if (UserSession.get(session) != null) {
            if (!UserSession.hasValidCsrfToken(session, request.getParameter("csrfToken"))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "This form expired. Reopen your account page and try again.");
                return;
            }
            session.invalidate();
        }
        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader("Location", request.getContextPath() + "/login");
    }
}
