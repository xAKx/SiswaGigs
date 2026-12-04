package com.siswagigs.security;

import com.siswagigs.model.SessionUser;
import java.util.UUID;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public final class UserSession {
    private static final String USER = "authenticatedUser";
    private static final String CSRF_TOKEN = "authCsrfToken";

    private UserSession() {
    }

    public static SessionUser get(HttpSession session) {
        return session == null ? null : (SessionUser) session.getAttribute(USER);
    }

    public static String csrfToken(HttpSession session) {
        String token = (String) session.getAttribute(CSRF_TOKEN);
        if (token == null) {
            token = UUID.randomUUID().toString();
            session.setAttribute(CSRF_TOKEN, token);
        }
        return token;
    }

    public static boolean hasValidCsrfToken(HttpSession session, String submittedToken) {
        return session != null && submittedToken != null
                && submittedToken.equals(session.getAttribute(CSRF_TOKEN));
    }

    public static void signIn(HttpServletRequest request, HttpSession session, SessionUser user) {
        request.changeSessionId();
        session.setAttribute(CSRF_TOKEN, UUID.randomUUID().toString());
        refreshUser(session, user);
    }

    public static void refreshUser(HttpSession session, SessionUser user) {
        session.setAttribute(USER, user);
    }
}
