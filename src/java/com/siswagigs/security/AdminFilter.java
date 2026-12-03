package com.siswagigs.security;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter(urlPatterns = {"/AdminServlet", "/ManageUsersServlet", "/ModerateJobServlet"})
public class AdminFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        // Assuming Raziq stores the user in session under "authenticatedUser"
        // (If he uses a different name, change "authenticatedUser" below)
        Object userObj = (session != null) ? session.getAttribute("authenticatedUser") : null;

        boolean isAdmin = false;
        
        if (userObj != null) {
            // We have to cast it to check the role. 
            // If your team doesn't have a SessionUser class in this new project, 
            // you can change this to check a String role from the session directly.
            try {
                // Assuming your team uses a class with a getRole() method
                java.lang.reflect.Method getRoleMethod = userObj.getClass().getMethod("getRole");
                String role = (String) getRoleMethod.invoke(userObj);
                if ("ADMIN".equalsIgnoreCase(role) || "admin".equalsIgnoreCase(role)) {
                    isAdmin = true;
                }
            } catch (Exception e) {
                // If reflection fails, just check if it's stored as a string
                isAdmin = "ADMIN".equalsIgnoreCase(String.valueOf(userObj));
            }
        }

        if (isAdmin) {
            chain.doFilter(request, response);
        } else {
            res.sendRedirect(req.getContextPath() + "/index.html"); // Send unauthorized users home
        }
    }

    @Override public void init(FilterConfig filterConfig) throws ServletException {}
    @Override public void destroy() {}
}