package com.preloved.services;
import com.preloved.config.DbConnection;
import com.preloved.models.*;
import java.sql.*;
public class AuthService {
    public User login(String email, String pass) throws SQLException {
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE email=? AND password_hash=? LIMIT 1")) {
            ps.setString(1, email.trim().toLowerCase()); ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return null;
            int id = rs.getInt("id"); String name = rs.getString("name");
            String role = rs.getString("role"); String addr = rs.getString("address");
            return "ADMIN".equals(role) ? new Admin(id, name, email, addr) : new Buyer(id, name, email, addr);
        }
    }
    public void registerBuyer(String name, String email, String pass, String addr) throws SQLException {
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO users(name,email,password_hash,role,address) VALUES(?,?,?,'BUYER',?)")) {
            ps.setString(1, name.trim()); ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, pass); ps.setString(4, addr.trim()); ps.executeUpdate();
        }
    }
}
