package com.preloved.services;
import com.preloved.config.DbConnection;
import com.preloved.interfaces.PaymentGateway;
import com.preloved.payments.MidtransSimulatorGateway;
import java.sql.*;
public class StoreService {
    private final PaymentGateway gateway = new MidtransSimulatorGateway();
    public void addProduct(String title, String grade, double price, int stock, String desc) throws SQLException {
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO products(title,condition_grade,price,stock,description) VALUES(?,?,?,?,?)")) {
            ps.setString(1, title); ps.setString(2, grade); ps.setDouble(3, price); ps.setInt(4, stock); ps.setString(5, desc);
            ps.executeUpdate();
        }
    }
    public void deleteProduct(int id) throws SQLException {
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM products WHERE id=?")) {
            ps.setInt(1, id); ps.executeUpdate();
        }
    }
    public void addToCart(int userId, int productId, int qty) throws SQLException {
        if (qty <= 0) throw new IllegalArgumentException("Qty minimal 1.");
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT stock - COALESCE((SELECT SUM(qty) FROM cart_items WHERE user_id=? AND product_id=?),0) FROM products WHERE id=?")) {
            ps.setInt(1, userId); ps.setInt(2, productId); ps.setInt(3, productId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next() || rs.getInt(1) < qty) throw new IllegalStateException("Stok tidak cukup.");
        }
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO cart_items(user_id,product_id,qty) VALUES(?,?,?) ON DUPLICATE KEY UPDATE qty=qty+VALUES(qty)")) {
            ps.setInt(1, userId); ps.setInt(2, productId); ps.setInt(3, qty); ps.executeUpdate();
        }
    }
    public void removeFromCart(int userId, int productId) throws SQLException {
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM cart_items WHERE user_id=? AND product_id=?")) {
            ps.setInt(1, userId); ps.setInt(2, productId); ps.executeUpdate();
        }
    }
    public String checkout(int buyerId, String address) throws Exception {
        try (Connection c = DbConnection.getConnection()) {
            c.createStatement().execute("CREATE TABLE IF NOT EXISTS order_items (order_id INT NOT NULL, product_id INT NOT NULL, qty INT NOT NULL)");
            c.setAutoCommit(false);
            try {
                double total = 0;
                try (PreparedStatement ps = c.prepareStatement("SELECT SUM(ci.qty*p.price) tot FROM cart_items ci JOIN products p ON p.id=ci.product_id WHERE ci.user_id=?")) {
                    ps.setInt(1, buyerId); ResultSet rs = ps.executeQuery();
                    if (rs.next()) total = rs.getDouble("tot");
                }
                if (total <= 0) throw new IllegalStateException("Keranjang kosong.");
                int orderId;
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO orders(buyer_id,total_amount,status,shipping_address) VALUES(?,?,'PENDING_PAYMENT',?)", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, buyerId); ps.setDouble(2, total); ps.setString(3, address); ps.executeUpdate();
                    ResultSet k = ps.getGeneratedKeys(); k.next(); orderId = k.getInt(1);
                }
                String ref = gateway.createReference(orderId);
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO payments(order_id,provider,reference_code,status) VALUES(?,'MIDTRANS_SIM',?,'PENDING')")) {
                    ps.setInt(1, orderId); ps.setString(2, ref); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO shipments(order_id,courier_name,tracking_code,status) VALUES(?,'Kurir PreLoved',?,'WAITING_PAYMENT')")) {
                    ps.setInt(1, orderId); ps.setString(2, "TMP-" + orderId); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO order_items(order_id,product_id,qty) SELECT ?,product_id,qty FROM cart_items WHERE user_id=?")) {
                    ps.setInt(1, orderId); ps.setInt(2, buyerId); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM cart_items WHERE user_id=?")) {
                    ps.setInt(1, buyerId); ps.executeUpdate();
                }
                c.commit(); return ref;
            } catch (Exception e) { c.rollback(); throw e; }
        }
    }
    public void updateShipmentStatus(int orderId, String status) throws SQLException {
        try (Connection c = DbConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE shipments SET status=? WHERE order_id=?")) {
            ps.setString(1, status); ps.setInt(2, orderId); ps.executeUpdate();
        }
    }
}
