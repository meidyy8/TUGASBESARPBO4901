package com.preloved.payments;
import com.preloved.config.DbConnection;
import com.preloved.interfaces.PaymentGateway;
import java.sql.*; import java.util.UUID;
public class MidtransSimulatorGateway implements PaymentGateway {
    @Override public String createReference(int orderId) {
        return "MID-SIM-" + orderId + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
    @Override public boolean settlePayment(String ref, String outcome) throws Exception {
        String st = outcome.toUpperCase();
        if (!st.equals("SUCCESS") && !st.equals("FAILED")) return false;
        try (Connection c = DbConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int orderId;
                try (PreparedStatement ps = c.prepareStatement("SELECT order_id FROM payments WHERE reference_code=? FOR UPDATE")) {
                    ps.setString(1, ref); ResultSet rs = ps.executeQuery();
                    if (!rs.next()) { c.rollback(); return false; }
                    orderId = rs.getInt("order_id");
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE payments SET status=?, paid_at=IF(?='SUCCESS',NOW(),NULL) WHERE reference_code=?")) {
                    ps.setString(1, st); ps.setString(2, st); ps.setString(3, ref); ps.executeUpdate();
                }
                if (st.equals("SUCCESS")) {
                    try (PreparedStatement ps = c.prepareStatement("UPDATE products p JOIN cart_items ci ON ci.product_id=p.id SET p.stock=GREATEST(0,p.stock-ci.qty) WHERE ci.user_id=(SELECT buyer_id FROM orders WHERE id=?)")) {
                        ps.setInt(1, orderId); ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement("UPDATE orders SET status='PAID' WHERE id=?")) {
                        ps.setInt(1, orderId); ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement("UPDATE shipments SET status='WAITING_PICKUP', tracking_code=? WHERE order_id=?")) {
                        ps.setString(1, "RESI-" + orderId + "-" + (int)(Math.random()*900+100));
                        ps.setInt(2, orderId); ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = c.prepareStatement("UPDATE orders SET status='FAILED' WHERE id=?")) {
                        ps.setInt(1, orderId); ps.executeUpdate();
                    }
                }
                c.commit(); return true;
            } catch (Exception e) { c.rollback(); throw e; }
        }
    }
}
