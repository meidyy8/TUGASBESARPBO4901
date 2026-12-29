package com.preloved.ui;
import com.preloved.config.DbConnection;
import com.preloved.models.User;
import com.preloved.payments.MidtransSimulatorGateway;
import com.preloved.services.*;
import java.awt.*; import java.sql.*;
import javax.swing.*; import javax.swing.table.DefaultTableModel;
public class MainFrame extends JFrame {
    private User currentUser;
    private final AuthService auth = new AuthService();
    private final StoreService store = new StoreService();
    private final ChatReportService chatRep = new ChatReportService();
    private final MidtransSimulatorGateway midtrans = new MidtransSimulatorGateway();
    private final JLabel lblUser = new JLabel("Status: Belum login");
    private final DefaultTableModel prodModel = new DefaultTableModel(new String[]{"ID","Barang","Kondisi","Harga","Stok"}, 0);
    private final DefaultTableModel orderModel = new DefaultTableModel(new String[]{"Order","Total","Status","Ref","Bayar","Kurir","Resi"}, 0);
    private final DefaultTableModel repModel = new DefaultTableModel(new String[]{"ID","Pelapor","Order","Subjek","Status","Catatan"}, 0);
    private final JTextArea txtChat = new JTextArea(8, 50);

    public MainFrame() {
        setTitle("PreLovedHub - Tubes PBO Java Swing");
        setSize(960, 640); setDefaultCloseOperation(EXIT_ON_CLOSE); setLocationRelativeTo(null);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bIn = new JButton("Login"), bReg = new JButton("Register"), bOut = new JButton("Logout"), bRef = new JButton("Refresh");
        top.add(lblUser); top.add(bIn); top.add(bReg); top.add(bOut); top.add(bRef);
        add(top, BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Katalog & Keranjang", catalogTab());
        tabs.addTab("Pesanan & Midtrans", ordersTab());
        tabs.addTab("Chat & Laporan", chatTab());
        add(tabs, BorderLayout.CENTER);
        bIn.addActionListener(e -> doLogin());
        bReg.addActionListener(e -> doReg());
        bOut.addActionListener(e -> { currentUser = null; lblUser.setText("Status: Belum login"); });
        bRef.addActionListener(e -> reloadAll());
        reloadAll();
    }
    private JPanel catalogTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(new JTable(prodModel)), BorderLayout.CENTER);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField tId = new JTextField(4), tQty = new JTextField("1", 3);
        JButton bCart = new JButton("+ Keranjang"), bCo = new JButton("Checkout"), bAdd = new JButton("Admin: +Barang"), bDel = new JButton("Admin: Hapus");
        bar.add(new JLabel("ID:")); bar.add(tId); bar.add(new JLabel("Qty:")); bar.add(tQty);
        bar.add(bCart); bar.add(bCo); bar.add(bAdd); bar.add(bDel); p.add(bar, BorderLayout.SOUTH);
        bCart.addActionListener(e -> { if (!reqLogin()) return; try { store.addToCart(currentUser.getId(), Integer.parseInt(tId.getText()), Integer.parseInt(tQty.getText())); JOptionPane.showMessageDialog(this,"Masuk keranjang."); } catch (Exception ex) { err(ex); } });
        bCo.addActionListener(e -> { if (!reqLogin()) return; try { String ref = store.checkout(currentUser.getId(), currentUser.getAddress()); JOptionPane.showMessageDialog(this,"Ref: "+ref); reloadAll(); } catch (Exception ex) { err(ex); } });
        bAdd.addActionListener(e -> { if (!reqAdmin()) return; try { String t = JOptionPane.showInputDialog(this,"Nama:"); String pr = JOptionPane.showInputDialog(this,"Harga:"); String st = JOptionPane.showInputDialog(this,"Stok:"); if (t!=null&&pr!=null&&st!=null) { store.addProduct(t,"GOOD",Double.parseDouble(pr),Integer.parseInt(st),"Bekas"); reloadAll(); } } catch (Exception ex) { err(ex); } });
        bDel.addActionListener(e -> { if (!reqAdmin()) return; try { store.deleteProduct(Integer.parseInt(tId.getText())); reloadAll(); } catch (Exception ex) { err(ex); } });
        return p;
    }
    private JPanel ordersTab() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(new JTable(orderModel)), BorderLayout.CENTER);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField tRef = new JTextField(18), tOrd = new JTextField(5);
        JButton bOk = new JButton("Bayar Sukses"), bFail = new JButton("Bayar Gagal"), bShip = new JButton("Admin: Update Kurir");
        JComboBox<String> cb = new JComboBox<>(new String[]{"WAITING_PAYMENT","WAITING_PICKUP","IN_TRANSIT","DELIVERED"});
        bar.add(new JLabel("Ref:")); bar.add(tRef); bar.add(bOk); bar.add(bFail); bar.add(new JLabel("Order:")); bar.add(tOrd); bar.add(cb); bar.add(bShip);
        p.add(bar, BorderLayout.SOUTH);
        bOk.addActionListener(e -> settle(tRef.getText(), "SUCCESS"));
        bFail.addActionListener(e -> settle(tRef.getText(), "FAILED"));
        bShip.addActionListener(e -> { if (!reqAdmin()) return; try { store.updateShipmentStatus(Integer.parseInt(tOrd.getText()), (String)cb.getSelectedItem()); reloadAll(); } catch (Exception ex) { err(ex); } });
        return p;
    }
    private JPanel chatTab() {
        JPanel p = new JPanel(new BorderLayout(8,8));
        txtChat.setEditable(false); p.add(new JScrollPane(txtChat), BorderLayout.NORTH); p.add(new JScrollPane(new JTable(repModel)), BorderLayout.CENTER);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField tMsg = new JTextField(20), tSub = new JTextField(12);
        JButton bSend = new JButton("Kirim"), bRep = new JButton("Lapor");
        bar.add(new JLabel("Chat:")); bar.add(tMsg); bar.add(bSend); bar.add(new JLabel("Subjek:")); bar.add(tSub); bar.add(bRep);
        p.add(bar, BorderLayout.SOUTH);
        bSend.addActionListener(e -> { if (!reqLogin()) return; try { chatRep.sendMessage(currentUser.getId(), currentUser.canAccessAdminPanel()?2:1, tMsg.getText()); tMsg.setText(""); reloadAll(); } catch (Exception ex) { err(ex); } });
        bRep.addActionListener(e -> { if (!reqLogin()) return; try { chatRep.submitReport(currentUser.getId(), null, tSub.getText(), "Laporan Swing"); tSub.setText(""); reloadAll(); } catch (Exception ex) { err(ex); } });
        return p;
    }
    private void settle(String ref, String st) { if (!reqLogin()) return; try { midtrans.settlePayment(ref.trim(), st); reloadAll(); } catch (Exception ex) { err(ex); } }
    private void doLogin() {
        String em = JOptionPane.showInputDialog(this,"Email:","buyer@preloved.test"), pw = JOptionPane.showInputDialog(this,"Pass:","buyer123");
        if (em==null||pw==null) return;
        try { currentUser = auth.login(em, pw); lblUser.setText(currentUser==null ? "Login gagal" : "Login: "+currentUser.getName()+" ("+currentUser.getRole()+")"); } catch (Exception ex) { err(ex); }
    }
    private void doReg() {
        String n = JOptionPane.showInputDialog(this,"Nama:"), em = JOptionPane.showInputDialog(this,"Email:"), pw = JOptionPane.showInputDialog(this,"Pass:"), a = JOptionPane.showInputDialog(this,"Alamat:");
        if (n==null||em==null||pw==null) return;
        try { auth.registerBuyer(n, em, pw, a==null?"":a); JOptionPane.showMessageDialog(this,"Berhasil."); } catch (Exception ex) { err(ex); }
    }
    private boolean reqLogin() { if (currentUser==null) { JOptionPane.showMessageDialog(this,"Login dulu."); return false; } return true; }
    private boolean reqAdmin() { if (!reqLogin()) return false; if (!currentUser.canAccessAdminPanel()) { JOptionPane.showMessageDialog(this,"Khusus Admin."); return false; } return true; }
    private void reloadAll() {
        try (Connection c = DbConnection.getConnection()) {
            prodModel.setRowCount(0);
            try (ResultSet rs = c.createStatement().executeQuery("SELECT * FROM products ORDER BY id DESC")) {
                while (rs.next()) prodModel.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getDouble(4),rs.getInt(5)});
            }
            orderModel.setRowCount(0);
            try (ResultSet rs = c.createStatement().executeQuery("SELECT o.id,o.total_amount,o.status,p.reference_code,p.status,s.status,s.tracking_code FROM orders o LEFT JOIN payments p ON p.order_id=o.id LEFT JOIN shipments s ON s.order_id=o.id ORDER BY o.id DESC")) {
                while (rs.next()) orderModel.addRow(new Object[]{rs.getInt(1),rs.getDouble(2),rs.getString(3),rs.getString(4),rs.getString(5),rs.getString(6),rs.getString(7)});
            }
            repModel.setRowCount(0);
            try (ResultSet rs = c.createStatement().executeQuery("SELECT r.id,u.name,r.order_id,r.subject,r.status,r.admin_note FROM reports r JOIN users u ON u.id=r.reporter_id ORDER BY r.id DESC")) {
                while (rs.next()) repModel.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getObject(3),rs.getString(4),rs.getString(5),rs.getString(6)});
            }
            StringBuilder sb = new StringBuilder();
            try (ResultSet rs = c.createStatement().executeQuery("SELECT u.name,m.content FROM messages m JOIN users u ON u.id=m.sender_id ORDER BY m.id ASC")) {
                while (rs.next()) sb.append(rs.getString(1)).append(": ").append(rs.getString(2)).append("\n");
            }
            txtChat.setText(sb.toString());
        } catch (Exception ignored) {}
    }
    private void err(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true)); }
}
