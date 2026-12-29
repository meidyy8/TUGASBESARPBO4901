package com.preloved.ui;

import com.preloved.models.User;
import com.preloved.services.CrudService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class UserPanel extends Page {
    private final DefaultTableModel m = model("ID", "Nama", "Email", "Role", "Alamat");
    private final CrudService crud = new CrudService();

    UserPanel(User user) {
        super(user);
        JTable t = addTable(m);
        button("Edit", () -> {
            int id = (int) selected(t, 0);
            JTextField name = new JTextField(String.valueOf(selected(t, 1)));
            JTextField address = new JTextField(String.valueOf(selected(t, 4)));
            Object[] form = {"Nama:", name, "Alamat:", address};
            if (JOptionPane.showConfirmDialog(this, form, "Edit User", JOptionPane.OK_CANCEL_OPTION) != 0) return;
            if (name.getText().trim().isEmpty()) throw new IllegalArgumentException("Nama wajib diisi.");
            crud.exec("UPDATE users SET name=?,address=? WHERE id=?", name.getText().trim(), address.getText().trim(), id);
            if (id == user.getId()) info("Tersimpan. Login ulang agar data baru dipakai.");
        });
        if (isAdmin()) button("Hapus User", () -> {
            if (!"BUYER".equals(selected(t, 3))) throw new IllegalStateException("Hanya akun pembeli yang bisa dihapus.");
            Object id = selected(t, 0);
            DefaultTableModel cek = model("n");
            load(cek, "SELECT (SELECT COUNT(*) FROM orders WHERE buyer_id=?) + (SELECT COUNT(*) FROM messages WHERE sender_id=? OR receiver_id=?) + (SELECT COUNT(*) FROM reports WHERE reporter_id=?)", id, id, id, id);
            if (((Number) cek.getValueAt(0, 0)).intValue() > 0) throw new IllegalStateException("User masih punya pesanan, chat, atau komplain.");
            crud.exec("DELETE FROM cart_items WHERE user_id=?", id);
            crud.exec("DELETE FROM users WHERE id=?", id);
        });
    }

    @Override void refresh() throws Exception {
        load(m, "SELECT id,name,email,role,address FROM users WHERE ? OR id=? ORDER BY id", isAdmin(), user.getId());
    }
}
