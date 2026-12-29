package com.preloved.ui;

import com.preloved.models.User;
import com.preloved.payments.MidtransSimulatorGateway;
import com.preloved.services.StoreService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class PesananPanel extends Page {
    private final DefaultTableModel m = model("Order", "Total", "Status", "Ref", "Bayar", "Kurir", "Resi");

    PesananPanel(User user) {
        super(user);
        JTable t = addTable(m);
        if (isAdmin()) {
            JComboBox<String> status = new JComboBox<>(new String[]{"WAITING_PICKUP", "IN_TRANSIT", "DELIVERED"});
            bar.add(new JLabel("Status kirim:"));
            bar.add(status);
            button("Update Kurir", () -> {
                if (!"PAID".equals(selected(t, 2))) throw new IllegalStateException("Pesanan ini belum dibayar.");
                new StoreService().updateShipmentStatus((int) selected(t, 0), (String) status.getSelectedItem());
            });
        } else {
            button("Bayar", () -> {
                if (!"PENDING".equals(selected(t, 4))) throw new IllegalStateException("Pesanan ini sudah diproses.");
                String[] opsi = {"Pembayaran Berhasil", "Pembayaran Gagal", "Batal"};
                int pilih = JOptionPane.showOptionDialog(this, "Simulasi Midtrans\nRef: " + selected(t, 3), "Bayar",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opsi, opsi[0]);
                if (pilih == 0 || pilih == 1)
                    new MidtransSimulatorGateway().settlePayment((String) selected(t, 3), pilih == 0 ? "SUCCESS" : "FAILED");
            });
        }
    }

    @Override void refresh() throws Exception {
        load(m, "SELECT o.id,o.total_amount,o.status,p.reference_code,p.status,s.status,s.tracking_code FROM orders o "
                + "LEFT JOIN payments p ON p.order_id=o.id LEFT JOIN shipments s ON s.order_id=o.id "
                + "WHERE ? OR o.buyer_id=? ORDER BY o.id DESC", isAdmin(), user.getId());
    }
}
