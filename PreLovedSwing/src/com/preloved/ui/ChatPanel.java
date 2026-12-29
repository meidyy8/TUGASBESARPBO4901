package com.preloved.ui;

import com.preloved.models.User;
import com.preloved.services.ChatReportService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class ChatPanel extends Page {
    private final DefaultTableModel m = model("ID Pengirim", "Dari", "Untuk", "Pesan");
    private final ChatReportService chat = new ChatReportService();

    ChatPanel(User user) {
        super(user);
        JTable t = addTable(m);
        JTextField msg = new JTextField(30);
        bar.add(new JLabel(isAdmin() ? "Klik chat pembeli, lalu balas:" : "Pesan ke admin:"));
        bar.add(msg);
        button("Kirim", () -> {
            if (msg.getText().trim().isEmpty()) return;
            int to = 1; // id akun admin
            if (isAdmin()) {
                to = (int) selected(t, 0);
                if (to == user.getId()) throw new IllegalStateException("Klik pesan dari pembeli.");
            }
            chat.sendMessage(user.getId(), to, msg.getText().trim());
            msg.setText("");
        });
    }

    @Override void refresh() throws Exception {
        load(m, "SELECT a.id,a.name,b.name,x.content FROM messages x JOIN users a ON a.id=x.sender_id "
                + "JOIN users b ON b.id=x.receiver_id WHERE ? OR x.sender_id=? OR x.receiver_id=? ORDER BY x.id",
                isAdmin(), user.getId(), user.getId());
    }
}
