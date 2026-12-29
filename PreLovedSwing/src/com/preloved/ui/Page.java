package com.preloved.ui;

import com.preloved.config.DbConnection;
import com.preloved.models.User;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Induk semua halaman (tab). */
abstract class Page extends JPanel {
    interface Action { void run() throws Exception; }

    protected final User user; // null kalau belum login
    protected final JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));

    Page(User user) {
        super(new BorderLayout(8, 8));
        this.user = user;
        add(bar, BorderLayout.SOUTH);
    }

    abstract void refresh() throws Exception;

    boolean isAdmin() { return user != null && user.canAccessAdminPanel(); }

    static DefaultTableModel model(String... cols) { return new DefaultTableModel(cols, 0); }

    JTable addTable(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(t), BorderLayout.CENTER);
        return t;
    }

    void button(String text, Action a) {
        JButton b = new JButton(text);
        b.addActionListener(e -> run(() -> { a.run(); refresh(); }));
        bar.add(b);
    }

    void run(Action a) {
        try { a.run(); } catch (Exception ex) { info(ex.getMessage()); }
    }

    void info(String msg) { JOptionPane.showMessageDialog(this, msg); }

    /** Nilai kolom pada baris yang diklik. */
    static Object selected(JTable t, int col) {
        if (t.getSelectedRow() < 0) throw new IllegalStateException("Klik salah satu baris di tabel dulu.");
        return t.getValueAt(t.getSelectedRow(), col);
    }

    static void load(DefaultTableModel m, String sql, Object... args) throws SQLException {
        try (Connection c = DbConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            try (ResultSet rs = ps.executeQuery()) {
                m.setRowCount(0);
                while (rs.next()) {
                    Object[] row = new Object[m.getColumnCount()];
                    for (int i = 0; i < row.length; i++) {
                        Object v = rs.getObject(i + 1);
                        row[i] = v instanceof java.math.BigDecimal ? ((java.math.BigDecimal) v).doubleValue() : v;
                    }
                    m.addRow(row);
                }
            }
        }
    }
}
