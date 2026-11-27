package com.siswagigs.util;

import java.sql.Connection;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class DBConnection {

    public static Connection getConnection() throws SQLException {
        try {
            DataSource ds = (DataSource) InitialContext.doLookup("jdbc/SiswaGigs");
            return ds.getConnection();
        } catch (NamingException e) {
            throw new SQLException("Could not look up DataSource jdbc/SiswaGigs", e);
        }
    }
}
