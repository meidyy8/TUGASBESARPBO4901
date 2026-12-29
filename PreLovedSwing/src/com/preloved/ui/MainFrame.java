package com.preloved.ui;
import com.preloved.models.User;
import com.preloved.services.*;
import java.awt.*;
import javax.swing.*;
public class MainFrame extends JFrame {
    private User currentUser;
    private final AuthService auth = new AuthService();
    private final JLabel lblUser = new JLabel("Status: Belum login");
    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame() {
        setTitle("PreLovedHub - Tubes PBO Java Swing");
        setSize(960, 640); setDefaultCloseOperation(EXIT_ON_CLOSE); setLocationRelativeTo(null);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bIn = new JButton("Login"), bReg = new JButton("Register"), bOut = new JButton("Logout"), bRef = new JButton("Refresh");
        top.add(lblUser); top.add(bIn); top.add(bReg); top.add(bOut); top.add(bRef);
        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        tabs.addChangeListener(e -> reload());
        bIn.addActionListener(e -> doLogin());
        bReg.addActionListener(e -> doReg());
        bOut.addActionListener(e -> { currentUser = null; lblUser.setText("Status: Belum login"); buildTabs(); });
        bRef.addActionListener(e -> reload());
        buildTabs();
    }
    private void buildTabs() {
        tabs.removeAll();
        tabs.addTab("Katalog", new KatalogPanel(currentUser));
        if (currentUser != null) {
            if (!currentUser.canAccessAdminPanel())
                tabs.addTab("Keranjang", new KeranjangPanel(currentUser, () -> tabs.setSelectedIndex(2)));
            tabs.addTab("Pesanan", new PesananPanel(currentUser));
            tabs.addTab("Chat", new ChatPanel(currentUser));
            tabs.addTab("Komplain", new LaporanPanel(currentUser));
            tabs.addTab(currentUser.canAccessAdminPanel() ? "User" : "Profil", new UserPanel(currentUser));
        }
        Theme.style(tabs);
    }
    private void reload() {
        Page p = (Page) tabs.getSelectedComponent();
        if (p != null) p.run(p::refresh);
    }
    private void doLogin() {
        String em = JOptionPane.showInputDialog(this,"Email:","buyer@preloved.test"), pw = JOptionPane.showInputDialog(this,"Pass:","buyer123");
        if (em==null||pw==null) return;
        try { currentUser = auth.login(em, pw); buildTabs(); lblUser.setText(currentUser==null ? "Login gagal" : "Login: "+currentUser.getName()+" ("+currentUser.getRole()+")"); } catch (Exception ex) { err(ex); }
    }
    private void doReg() {
        String n = JOptionPane.showInputDialog(this,"Nama:"), em = JOptionPane.showInputDialog(this,"Email:"), pw = JOptionPane.showInputDialog(this,"Pass:"), a = JOptionPane.showInputDialog(this,"Alamat:");
        if (n==null||em==null||pw==null) return;
        try { auth.registerBuyer(n, em, pw, a==null?"":a); JOptionPane.showMessageDialog(this,"Berhasil."); } catch (Exception ex) { err(ex); }
    }
    private void err(Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    public static void main(String[] args) { SwingUtilities.invokeLater(() -> { Theme.install(); try { new com.preloved.services.CrudService().exec("CREATE TABLE IF NOT EXISTS order_items (order_id INT NOT NULL, product_id INT NOT NULL, qty INT NOT NULL)"); } catch (Exception e) { JOptionPane.showMessageDialog(null, "Database belum siap: " + e.getMessage()); } MainFrame f = new MainFrame(); Theme.apply(f); f.setVisible(true); }); }
}
