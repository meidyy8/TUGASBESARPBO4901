package com.preloved.ui;

import com.preloved.models.User;
import com.preloved.services.ChatReportService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class ChatPanel extends Page {
    private final DefaultTableModel m = model("ID Pengirim", "Dari", "Untuk", "Pesan", "No");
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
        com.preloved.services.CrudService crud = new com.preloved.services.CrudService();
        button("Edit", () -> {
            own(t);
            String baru = JOptionPane.showInputDialog(this, "Ubah pesan:", selected(t, 3));
            if (baru != null && !baru.trim().isEmpty()) crud.exec("UPDATE messages SET content=? WHERE id=?", baru.trim(), selected(t, 4));
        });
        button("Hapus", () -> { own(t); crud.exec("DELETE FROM messages WHERE id=?", selected(t, 4)); });
    }

    private void own(JTable t) {
        if ((int) selected(t, 0) != user.getId()) throw new IllegalStateException("Hanya pesan sendiri.");
    }

    @Override void refresh() throws Exception {
        load(m, "SELECT a.id,a.name,b.name,x.content,x.id FROM messages x JOIN users a ON a.id=x.sender_id "
                + "JOIN users b ON b.id=x.receiver_id WHERE ? OR x.sender_id=? OR x.receiver_id=? ORDER BY x.id",
                isAdmin(), user.getId(), user.getId());
    }
}
