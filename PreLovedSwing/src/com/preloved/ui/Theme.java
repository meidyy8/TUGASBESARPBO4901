package com.preloved.ui;

import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.*;
import javax.swing.table.*;

/** Semua urusan tampilan ada di sini. Ganti warna cukup di konstanta. */
public final class Theme {
    static final Color PRIMARY = new Color(0x0F766E), DANGER = new Color(0xB91C1C),
            BG = new Color(0xF4F6F5), TEXT = new Color(0x1F2937), LINE = new Color(0xD9DEDC),
            SOFT = new Color(0xCCFBF1), ZEBRA = new Color(0xF8FAF9);
    static final Font FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public static void install() {
        for (String k : new String[]{"Label", "Button", "TextField", "TextArea", "Table", "TableHeader",
                "TabbedPane", "ComboBox", "OptionPane"}) {
            UIManager.put(k + ".font", FONT);
        }
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", BG);
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("TabbedPane.contentAreaColor", Color.WHITE);
        UIManager.put("TabbedPane.focus", Color.WHITE);
        UIManager.put("TabbedPane.tabInsets", new Insets(8, 18, 8, 18));
    }

    public static void apply(JFrame f) {
        Container root = f.getContentPane();
        style(root);
        // Header: nama aplikasi di kiri, tombol akun di kanan
        JPanel top = (JPanel) ((BorderLayout) root.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        root.remove(top);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(new EmptyBorder(10, 16, 10, 10));
        JLabel title = new JLabel("PreLovedHub");
        title.setFont(FONT.deriveFont(Font.BOLD, 22f));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        top.setOpaque(false);
        ((FlowLayout) top.getLayout()).setAlignment(FlowLayout.RIGHT);
        for (Component c : top.getComponents()) {
            if (c instanceof JLabel) c.setForeground(Color.WHITE);
            if (c instanceof JButton) { c.setBackground(Color.WHITE); c.setForeground(PRIMARY); }
        }
        header.add(top, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);
    }

    static void style(Component c) {
        if (c instanceof JButton) {
            JButton b = (JButton) c;
            String t = b.getText() == null ? "" : b.getText();
            b.setUI(new BasicButtonUI());
            b.setBackground(t.contains("Hapus") || t.contains("Gagal") ? DANGER : PRIMARY);
            b.setForeground(Color.WHITE);
            b.setBorder(new EmptyBorder(8, 14, 8, 14));
            b.setFocusPainted(false);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return;
        }
        if (c instanceof JTextField) {
            ((JTextField) c).setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(LINE), new EmptyBorder(6, 8, 6, 8)));
        }
        if (c instanceof JTextArea) ((JTextArea) c).setMargin(new Insets(8, 10, 8, 10));
        if (c instanceof JTable) { table((JTable) c); return; }
        if (c instanceof JScrollPane) {
            JScrollPane s = (JScrollPane) c;
            s.setBorder(BorderFactory.createLineBorder(LINE));
            s.getViewport().setBackground(Color.WHITE);
        }
        if (c instanceof Container) {
            for (Component child : ((Container) c).getComponents()) style(child);
        }
    }

    private static void table(JTable t) {
        t.setRowHeight(32);
        t.setShowVerticalLines(false);
        t.setGridColor(LINE);
        t.setDefaultEditor(Object.class, null); // tabel cuma untuk dibaca
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 34));
        DefaultTableCellRenderer head = new DefaultTableCellRenderer();
        head.setBackground(SOFT);
        head.setForeground(TEXT);
        head.setFont(FONT.deriveFont(Font.BOLD));
        head.setBorder(new EmptyBorder(0, 10, 0, 10));
        h.setDefaultRenderer((tb, v, sel, foc, row, col) -> {
            head.setText(String.valueOf(v));
            return head;
        });
        NumberFormat rupiah = NumberFormat.getIntegerInstance(new Locale("id", "ID"));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel,
                    boolean foc, int row, int col) {
                Object shown = v instanceof Double ? "Rp " + rupiah.format(v) : v;
                super.getTableCellRendererComponent(tb, shown, sel, false, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setBackground(sel ? SOFT : row % 2 == 0 ? Color.WHITE : ZEBRA);
                setForeground(TEXT);
                return this;
            }
        });
    }
}
