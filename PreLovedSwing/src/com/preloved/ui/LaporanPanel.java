package com.preloved.ui;

import com.preloved.models.User;
import com.preloved.services.ChatReportService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class LaporanPanel extends Page {
    private final DefaultTableModel m = model("ID", "Pelapor", "Order", "Subjek", "Status", "Catatan Admin");
    private final ChatReportService service = new ChatReportService();

    LaporanPanel(User user) {
        super(user);
        JTable t = addTable(m);
        com.preloved.services.CrudService crud = new com.preloved.services.CrudService();
        if (isAdmin()) {
            button("Tanggapi", () -> {
                int id = (int) selected(t, 0);
                String note = JOptionPane.showInputDialog(this, "Tanggapan:");
                if (note != null && !note.trim().isEmpty()) service.replyReport(id, note.trim());
            });
            button("Selesai", () -> setStatus(crud, t, "SELESAI"));
            button("Tolak", () -> setStatus(crud, t, "DITOLAK"));
        } else {
            bar.add(new JLabel("Ajukan komplain dari tab Pesanan."));
        }
        button("Hapus", () -> {
            if (!isAdmin() && !"OPEN".equals(selected(t, 4))) throw new IllegalStateException("Komplain sudah diproses.");
            crud.exec("DELETE FROM reports WHERE id=?", selected(t, 0));
        });
    }

    private void setStatus(com.preloved.services.CrudService crud, JTable t, String status) throws Exception {
        int id = (int) selected(t, 0);
        crud.exec("ALTER TABLE reports MODIFY status VARCHAR(20) DEFAULT 'OPEN'"); // agar status baru diterima
        crud.exec("UPDATE reports SET status=? WHERE id=?", status, id);
    }

    @Override void refresh() throws Exception {
        load(m, "SELECT r.id,u.name,r.order_id,r.subject,r.status,r.admin_note FROM reports r "
                + "JOIN users u ON u.id=r.reporter_id WHERE ? OR r.reporter_id=? ORDER BY r.id DESC",
                isAdmin(), user.getId());
    }
}
