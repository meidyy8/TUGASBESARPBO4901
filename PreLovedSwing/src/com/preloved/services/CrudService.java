package com.preloved.services;

import com.preloved.config.DbConnection;
import java.sql.*;

/** Operasi ubah dan hapus data. */
public class CrudService {
    public int exec(String sql, Object... args) throws SQLException {
        try (Connection c = DbConnection.getConnection()) { return exec(c, sql, args); }
    }

    private int exec(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            return ps.executeUpdate();
        }
    }

    public void deleteOrder(int orderId) throws SQLException {
        try (Connection c = DbConnection.getConnection()) {
            c.setAutoCommit(false);
            for (String table : new String[]{"reports", "order_items", "payments", "shipments"}) {
                exec(c, "DELETE FROM " + table + " WHERE order_id=?", orderId);
            }
            exec(c, "DELETE FROM orders WHERE id=?", orderId);
            c.commit(); // kalau gagal di tengah, koneksi ditutup dan semua batal
        }
    }

    /** qty 0 berarti barang dihapus dari pesanan. */
    public void changeItem(int orderId, int productId, int qty) throws SQLException {
        try (Connection c = DbConnection.getConnection()) {
            c.setAutoCommit(false);
            int n = qty == 0
                    ? exec(c, "DELETE FROM order_items WHERE order_id=? AND product_id=?", orderId, productId)
                    : exec(c, "UPDATE order_items SET qty=? WHERE order_id=? AND product_id=? AND ? <= (SELECT stock FROM products WHERE id=?)",
                            qty, orderId, productId, qty, productId);
            if (n == 0) throw new IllegalStateException("Barang tidak ada di pesanan atau stok kurang.");
            try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM order_items WHERE order_id=?")) {
                ps.setInt(1, orderId);
                ResultSet rs = ps.executeQuery();
                rs.next();
                if (rs.getInt(1) == 0) throw new IllegalStateException("Barang terakhir: pakai Batalkan Pesanan.");
            }
            exec(c, "UPDATE orders SET total_amount=(SELECT SUM(i.qty*p.price) FROM order_items i JOIN products p ON p.id=i.product_id WHERE i.order_id=?) WHERE id=?", orderId, orderId);
            c.commit();
        }
    }
}
