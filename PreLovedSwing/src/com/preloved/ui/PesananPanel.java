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
        addCrudButtons(t);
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

    private void addCrudButtons(JTable t) {
        com.preloved.services.CrudService crud = new com.preloved.services.CrudService();
        button("Detail", () -> {
            javax.swing.table.DefaultTableModel d = model("ID Barang", "Barang", "Qty");
            load(d, "SELECT i.product_id,p.title,i.qty FROM order_items i LEFT JOIN products p ON p.id=i.product_id WHERE i.order_id=?", selected(t, 0));
            JOptionPane.showMessageDialog(this, new JScrollPane(new JTable(d)), "Isi Pesanan", JOptionPane.PLAIN_MESSAGE);
        });
        button(isAdmin() ? "Hapus Pesanan" : "Batalkan Pesanan", () -> {
            Object status = selected(t, 2);
            boolean selesai = isAdmin() && "DELIVERED".equals(selected(t, 5));
            if ("PAID".equals(status) && !selesai) throw new IllegalStateException("Pesanan yang sudah dibayar tidak bisa dihapus sebelum sampai.");
            if (JOptionPane.showConfirmDialog(this, "Hapus pesanan beserta datanya?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == 0)
                crud.deleteOrder((int) selected(t, 0));
        });
        if (isAdmin()) return;
        button("Ubah Qty", () -> {
            if (!"PENDING".equals(selected(t, 4))) throw new IllegalStateException("Hanya pesanan yang belum dibayar.");
            JTextField id = new JTextField(), qty = new JTextField();
            Object[] form = {"ID Barang (lihat di Detail):", id, "Qty baru (0 = hapus):", qty};
            if (JOptionPane.showConfirmDialog(this, form, "Ubah Qty", JOptionPane.OK_CANCEL_OPTION) != 0) return;
            int q = Integer.parseInt(qty.getText().trim());
            if (q < 0) throw new IllegalArgumentException("Qty tidak boleh minus.");
            crud.changeItem((int) selected(t, 0), Integer.parseInt(id.getText().trim()), q);
        });
        button("Ajukan Komplain", () -> {
            if (!"DELIVERED".equals(selected(t, 5))) throw new IllegalStateException("Komplain hanya untuk pesanan yang sudah sampai (DELIVERED).");
            String alasan = JOptionPane.showInputDialog(this, "Apa masalahnya?");
            if (alasan == null || alasan.trim().isEmpty()) return;
            new com.preloved.services.ChatReportService().submitReport(user.getId(), (int) selected(t, 0), alasan.trim(), "Komplain pesanan");
            info("Komplain terkirim. Cek di tab Komplain.");
        });
    }

    @Override void refresh() throws Exception {
        load(m, "SELECT o.id,o.total_amount,o.status,p.reference_code,p.status,s.status,s.tracking_code FROM orders o "
                + "LEFT JOIN payments p ON p.order_id=o.id LEFT JOIN shipments s ON s.order_id=o.id "
                + "WHERE ? OR o.buyer_id=? ORDER BY o.id DESC", isAdmin(), user.getId());
    }
}
