package pos.client.ui.admin;

import pos.client.net.ServerConnection;
import pos.client.ui.shared.Theme;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class StaffManagementPanel extends JPanel {

    private JTable            table;
    private DefaultTableModel model;

    private static final String[] COLS = {"ID", "Нэвтрэх нэр", "Бүтэн нэр", "Үүрэг", "Бүртгэгдсэн"};

    public StaffManagementPanel() {
        super(new BorderLayout(0, 8));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buildUI();
        refresh();
    }

    private void buildUI() {
        JPanel toolbar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(Theme.BG);

        JButton addBtn = Theme.successButton("+ Ажилтан нэмэх");
        addBtn.addActionListener(e -> showAddDialog());
        JButton deleteBtn = Theme.dangerButton("🗑 Устгах");
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { alert("Мөр сонгоно уу."); return; }
            int    id   = (int)    model.getValueAt(row, 0);
            String name = (String) model.getValueAt(row, 1);
            if ("admin".equals(name)) { alert("Админ бүртгэлийг устгах боломжгүй."); return; }
            if (JOptionPane.showConfirmDialog(this,
                    "Ажилтан #" + id + "-г устгах уу?",
                    "Баталгаажуулах", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                doSend("DELETE_STAFF|" + id);
            }
        });
        JButton refreshBtn = Theme.secondaryButton("↻ Шинэчлэх");
        refreshBtn.addActionListener(e -> refresh());
        toolbar.add(addBtn); toolbar.add(deleteBtn); toolbar.add(refreshBtn);
        add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);

        // Үүргийн өнгөт renderer
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBackground("admin".equals(v) ? Theme.ACCENT : Theme.CARD);
                setForeground(Color.WHITE);
                setHorizontalAlignment(CENTER);
                return this;
            }
        });

        add(Theme.darkScroll(table), BorderLayout.CENTER);
    }

    private void showAddDialog() {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Ажилтан нэмэх", true);
        d.setSize(360, 320);
        d.setLocationRelativeTo(this);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.BG);
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.gridx = 0;

        JTextField     usernameField = Theme.darkField();
        JTextField     fullNameField = Theme.darkField();
        JPasswordField passField     = Theme.darkPasswordField();
        JComboBox<String> roleBox    = new JComboBox<>(new String[]{"staff", "admin"});
        roleBox.setBackground(Theme.CARD);
        roleBox.setForeground(Theme.TEXT);
        roleBox.setFont(Theme.FONT_BODY);

        gbc.gridy = 0; p.add(Theme.label("Нэвтрэх нэр"), gbc);
        gbc.gridy = 1; p.add(usernameField,               gbc);
        gbc.gridy = 2; p.add(Theme.label("Бүтэн нэр"),   gbc);
        gbc.gridy = 3; p.add(fullNameField,               gbc);
        gbc.gridy = 4; p.add(Theme.label("Нууц үг"),      gbc);
        gbc.gridy = 5; p.add(passField,                   gbc);
        gbc.gridy = 6; p.add(Theme.label("Үүрэг"),        gbc);
        gbc.gridy = 7; p.add(roleBox,                     gbc);

        JButton saveBtn = Theme.primaryButton("НЭМЭХ");
        saveBtn.addActionListener(e -> {
            String u    = usernameField.getText().trim();
            String fn   = fullNameField.getText().trim();
            String pw   = new String(passField.getPassword());
            String role = (String) roleBox.getSelectedItem();
            if (u.isEmpty() || fn.isEmpty() || pw.isEmpty()) {
                alert("Бүх талбарыг бөглөнө үү."); return;
            }
            doSend("ADD_STAFF|" + u + "|" + pw + "|" + fn + "|" + role);
            d.dispose();
        });
        gbc.gridy = 8; p.add(saveBtn, gbc);
        d.setContentPane(p);
        d.setVisible(true);
    }

    public void refresh() {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            protected String doInBackground() {
                return ServerConnection.getInstance().send("GET_ALL_STAFF");
            }
            protected void done() {
                try {
                    String resp = get();
                    model.setRowCount(0);
                    if (!resp.startsWith("OK")) return;
                    String[] tokens = resp.split("\\|");
                    for (int i = 1; i < tokens.length; i++) {
                        String[] f = tokens[i].split("~", -1);
                        model.addRow(new Object[]{Integer.parseInt(f[0]), f[1], f[2], f[3], f[4]});
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void doSend(String cmd) {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            protected String doInBackground() { return ServerConnection.getInstance().send(cmd); }
            protected void done() {
                try {
                    String resp = get();
                    if (!resp.startsWith("OK")) alert(resp.split("\\|", 2)[1]);
                    refresh();
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void alert(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Мэдэгдэл", JOptionPane.WARNING_MESSAGE);
    }
}
