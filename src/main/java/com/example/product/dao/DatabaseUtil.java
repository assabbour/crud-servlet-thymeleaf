package com.example.product.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseUtil {

    private static final String URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("org.h2.Driver");
            initSchema();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void initSchema() throws SQLException {
        Connection conn = getConnection();
        Statement st = null;
        try {
            st = conn.createStatement();
            st.execute("CREATE TABLE IF NOT EXISTS product (" +
                       "id IDENTITY PRIMARY KEY," +
                       "name VARCHAR(255)," +
                       "price DOUBLE)");
        } finally {
            if (st != null) st.close();
            conn.close();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
