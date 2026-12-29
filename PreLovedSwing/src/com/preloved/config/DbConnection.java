package com.preloved.config;
import java.sql.*;
public class DbConnection {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/preloved_swing?useSSL=false&serverTimezone=Asia/Jakarta";
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, "root", "");
    }
}
