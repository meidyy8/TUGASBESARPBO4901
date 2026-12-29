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
        JTextField text = new JTextField(30);
        bar.add(new JLabel(isAdmin() ? "Tanggapan:" : "Subjek:"));
        bar.add(text);
        button(isAdmin() ? "Tanggapi" : "Lapor", () -> {
            if (text.getText().trim().isEmpty()) return;
            if (isAdmin()) service.replyReport((int) selected(t, 0), text.getText().trim());
            else service.submitReport(user.getId(), null, text.getText().trim(), "Laporan Swing");
            text.setText("");
        });
    }

    @Override void refresh() throws Exception {
        load(m, "SELECT r.id,u.name,r.order_id,r.subject,r.status,r.admin_note FROM reports r "
                + "JOIN users u ON u.id=r.reporter_id WHERE ? OR r.reporter_id=? ORDER BY r.id DESC",
                isAdmin(), user.getId());
    }
}
