package pos.client.ui.admin;

import pos.client.net.ServerConnection;
import pos.client.ui.shared.Theme;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class UserListPanel extends JPanel {

    private JTable            table;
    private DefaultTableModel model;

    private static final String[] COLS = {"ID", "Нэвтрэх нэр", "Бүтэн нэр", "Үлдэгдэл", "Бүртгэгдсэн"};

    public UserListPanel() {
        super(new BorderLayout(0, 8));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buildUI();
        refresh();
    }

    private void buildUI() {
        JPanel toolbar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(Theme.BG);
        JLabel title = new JLabel("Бүртгэлтэй хэрэглэгчид");
        title.setFont(Theme.FONT_HEADER);
        title.setForeground(Theme.ACCENT);
        JButton refreshBtn = Theme.secondaryButton("↻ Шинэчлэх");
        refreshBtn.addActionListener(e -> refresh());
        toolbar.add(title);
        toolbar.add(refreshBtn);
        add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);

        // Үлдэгдлийн өнгөт renderer
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBackground(sel ? Theme.ACCENT2 : Theme.PANEL);
                setForeground(Theme.SUCCESS);
                setHorizontalAlignment(RIGHT);
                return this;
            }
        });

        add(Theme.darkScroll(table), BorderLayout.CENTER);
    }

    public void refresh() {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            protected String doInBackground() {
                return ServerConnection.getInstance().send("GET_ALL_USERS");
            }
            protected void done() {
                try {
                    String resp = get();
                    model.setRowCount(0);
                    if (!resp.startsWith("OK")) return;
                    String[] tokens = resp.split("\\|");
                    for (int i = 1; i < tokens.length; i++) {
                        String[] f = tokens[i].split("~", -1);
                        // id~username~fullName~balance~created_at
                        model.addRow(new Object[]{
                            Integer.parseInt(f[0]), f[1], f[2], "$" + f[3], f[4]
                        });
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }
}
