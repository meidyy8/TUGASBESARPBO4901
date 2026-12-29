package com.preloved.ui;

import com.preloved.models.User;
import com.preloved.services.StoreService;
import java.awt.BorderLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class KeranjangPanel extends Page {
    private final DefaultTableModel m = model("ID", "Barang", "Harga", "Qty", "Subtotal");
    private final JLabel total = new JLabel();
    private final StoreService store = new StoreService();

    KeranjangPanel(User user, Runnable goToOrders) {
        super(user);
        JTable t = addTable(m);
        add(total, BorderLayout.NORTH);
        button("Hapus dari Keranjang", () -> store.removeFromCart(user.getId(), (int) selected(t, 0)));
        button("Checkout", () -> {
            String ref = store.checkout(user.getId(), user.getAddress());
            info("Pesanan dibuat (" + ref + ").\nLanjut bayar di tab Pesanan.");
            goToOrders.run();
        });
    }

    @Override void refresh() throws Exception {
        load(m, "SELECT p.id,p.title,p.price,SUM(c.qty),SUM(c.qty*p.price) FROM cart_items c "
                + "JOIN products p ON p.id=c.product_id WHERE c.user_id=? GROUP BY p.id,p.title,p.price", user.getId());
        double sum = 0;
        for (int i = 0; i < m.getRowCount(); i++) sum += ((Number) m.getValueAt(i, 4)).doubleValue();
        total.setText("  Total: Rp " + java.text.NumberFormat.getIntegerInstance(new java.util.Locale("id", "ID")).format(sum));
    }
}
