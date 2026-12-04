package com.siswagigs.controller;

import com.siswagigs.model.User;
import com.siswagigs.util.DBConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/ManageUsersServlet")
public class ManageUsersServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        List<User> userList = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection()) {
            // Using full_name from the SQL schema
            String sql = "SELECT user_id, full_name, email, role FROM USERS";
            
            try (PreparedStatement ps = conn.prepareStatement(sql); 
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    userList.add(new User(
                        rs.getInt("user_id"), 
                        rs.getString("full_name"), 
                        rs.getString("email"), 
                        rs.getString("role")
                    ));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error loading users.");
        }
        
        request.setAttribute("userList", userList);
        request.getRequestDispatcher("/users.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        String userIdStr = request.getParameter("userId");

        if ("delete".equals(action) && userIdStr != null) {
            try (Connection conn = DBConnection.getConnection()) {
                String sql = "DELETE FROM USERS WHERE user_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, Integer.parseInt(userIdStr));
                    ps.executeUpdate();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        response.sendRedirect("ManageUsersServlet");
    }
}