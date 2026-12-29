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
            button("+ Barang", () -> productForm(null));
            button("Edit Barang", () -> { selected(t, 0); productForm(t); });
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

    private void productForm(JTable edit) throws Exception {
        JTextField name = new JTextField(), price = new JTextField(), stock = new JTextField();
        JComboBox<String> grade = new JComboBox<>(new String[]{"LIKE_NEW", "GOOD", "FAIR"});
        if (edit != null) {
            name.setText(String.valueOf(selected(edit, 1)));
            grade.setSelectedItem(selected(edit, 2));
            price.setText(new java.math.BigDecimal(String.valueOf(selected(edit, 3))).toPlainString());
            stock.setText(String.valueOf(selected(edit, 4)));
        }
        Object[] form = {"Nama:", name, "Kondisi:", grade, "Harga:", price, "Stok:", stock};
        if (JOptionPane.showConfirmDialog(this, form, "Data Barang", JOptionPane.OK_CANCEL_OPTION) != 0) return;
        double p = Double.parseDouble(price.getText().trim());
        int s = Integer.parseInt(stock.getText().trim());
        if (name.getText().trim().isEmpty() || p <= 0 || s < 0) throw new IllegalArgumentException("Data barang tidak valid.");
        if (edit != null) {
            new com.preloved.services.CrudService().exec("UPDATE products SET title=?,condition_grade=?,price=?,stock=? WHERE id=?",
                    name.getText().trim(), grade.getSelectedItem(), p, s, selected(edit, 0));
        } else store.addProduct(name.getText().trim(), (String) grade.getSelectedItem(), p, s, "Bekas");
    }

    @Override void refresh() throws Exception {
        load(m, "SELECT id,title,condition_grade,price,stock FROM products ORDER BY id DESC");
    }
}
