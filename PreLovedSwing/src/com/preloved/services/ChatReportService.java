package com.preloved.services;
import com.preloved.config.DbConnection;
import com.preloved.interfaces.Reportable;
import java.sql.*;
public class ChatReportService implements Reportable {
    public void sendMessage(int senderId, int receiverId, String content) throws SQLException {
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO messages(sender_id,receiver_id,content) VALUES(?,?,?)")) {
            ps.setInt(1, senderId); ps.setInt(2, receiverId); ps.setString(3, content); ps.executeUpdate();
        }
    }
    public void replyReport(int reportId, String note) throws SQLException {
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE reports SET admin_note=? WHERE id=?")) {
            ps.setString(1, note); ps.setInt(2, reportId); ps.executeUpdate();
        }
    }
    @Override public void submitReport(int reporterId, Integer orderId, String subject, String description) throws SQLException {
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO reports(reporter_id,order_id,subject,description) VALUES(?,?,?,?)")) {
            ps.setInt(1, reporterId);
            if (orderId == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, orderId);
            ps.setString(3, subject); ps.setString(4, description); ps.executeUpdate();
        }
    }
}
