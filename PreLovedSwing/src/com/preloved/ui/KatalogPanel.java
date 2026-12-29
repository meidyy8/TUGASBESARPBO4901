package com.preloved.ui;

import com.preloved.models.User;
import com.preloved.services.StoreService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class KatalogPanel extends Page {
    private final DefaultTableModel m = model("ID", "Barang", "Kondisi", "Harga", "Stok");
    private final StoreService store = new StoreService();

    KatalogPanel(User user) {
        super(user);
        JTable t = addTable(m);
        if (isAdmin()) {
            button("+ Barang", this::addProduct);
            button("Hapus Barang", () -> {
                int id = (int) selected(t, 0);
                if (JOptionPane.showConfirmDialog(this, "Hapus barang ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == 0)
                    store.deleteProduct(id);
            });
        } else if (user != null) {
            JTextField qty = new JTextField("1", 3);
            bar.add(new JLabel("Qty:"));
            bar.add(qty);
            button("+ Keranjang", () -> {
                store.addToCart(user.getId(), (int) selected(t, 0), Integer.parseInt(qty.getText().trim()));
                info("Masuk keranjang.");
            });
        } else {
            bar.add(new JLabel("Login dulu untuk belanja."));
        }
    }

    private void addProduct() throws Exception {
        JTextField name = new JTextField(), price = new JTextField(), stock = new JTextField();
        JComboBox<String> grade = new JComboBox<>(new String[]{"LIKE_NEW", "GOOD", "FAIR"});
        Object[] form = {"Nama:", name, "Kondisi:", grade, "Harga:", price, "Stok:", stock};
        if (JOptionPane.showConfirmDialog(this, form, "Tambah Barang", JOptionPane.OK_CANCEL_OPTION) != 0) return;
        double p = Double.parseDouble(price.getText().trim());
        int s = Integer.parseInt(stock.getText().trim());
        if (name.getText().trim().isEmpty() || p <= 0 || s < 0) throw new IllegalArgumentException("Data barang tidak valid.");
        store.addProduct(name.getText().trim(), (String) grade.getSelectedItem(), p, s, "Bekas");
    }

    @Override void refresh() throws Exception {
        load(m, "SELECT id,title,condition_grade,price,stock FROM products ORDER BY id DESC");
    }
}
