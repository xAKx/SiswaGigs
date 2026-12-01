package com.siswagigs.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Direct connection to Java DB (Derby)
    private static final String URL = "jdbc:derby://localhost:1527/SiswaGigsDB";
    private static final String USER = "app";
    private static final String PASS = "app";

    public static Connection getConnection() throws SQLException {
        try {
            // Load the Derby driver
            Class.forName("org.apache.derby.jdbc.ClientDriver");
            // Connect directly using the URL, User, and Password
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Derby Driver not found!", e);
        }
    }
}