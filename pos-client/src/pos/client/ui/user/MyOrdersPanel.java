package pos.client.ui.user;

import pos.client.net.ServerConnection;
import pos.client.ui.shared.Theme;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class MyOrdersPanel extends JPanel {

    private final int userId;
    private JTable             table;
    private DefaultTableModel  model;

    private static final String[] COLS = {"#", "Статус", "Захиалга", "Нийт", "Тэмдэглэл", "Огноо"};

    public MyOrdersPanel(int userId) {
        super(new BorderLayout(0, 8));
        this.userId = userId;
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        buildUI();
        refresh();
    }

    private void buildUI() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(Theme.BG);
        JLabel title = new JLabel("Миний захиалгын түүх");
        title.setFont(Theme.FONT_HEADER);
        title.setForeground(Theme.ACCENT);
        JButton refreshBtn = Theme.secondaryButton("↻ Шинэчлэх");
        refreshBtn.addActionListener(e -> refresh());
        top.add(title);
        top.add(refreshBtn);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);

        // Статусын өнгөт renderer
        table.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBackground(statusColor((String) v));
                setForeground(Color.WHITE);
                setHorizontalAlignment(CENTER);
                return this;
            }
        });

        add(Theme.darkScroll(table), BorderLayout.CENTER);
    }

    public void refresh() {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            protected String doInBackground() {
                return ServerConnection.getInstance().send("GET_MY_ORDERS|" + userId);
            }
            protected void done() {
                try {
                    String resp = get();
                    model.setRowCount(0);
                    if (!resp.startsWith("OK")) return;
                    String[] tokens = resp.split("\\|");
                    for (int i = 1; i < tokens.length; i++) {
                        String[] f = tokens[i].split("~", -1);
                        // id~status~total~note~created_at~items
                        model.addRow(new Object[]{
                            f[0], toMN(f[1]), f[5], "$" + f[2], f[3], f[4]
                        });
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    private static String toMN(String s) {
        return switch (s == null ? "" : s) {
            case "pending"   -> "Хүлээгдэж буй";
            case "confirmed" -> "Баталгаажсан";
            case "ready"     -> "Бэлэн";
            case "completed" -> "Дууссан";
            case "cancelled" -> "Цуцлагдсан";
            default          -> s;
        };
    }

    private Color statusColor(String s) {
        return switch (s == null ? "" : s) {
            case "Хүлээгдэж буй" -> Theme.WARNING;
            case "Баталгаажсан"  -> Theme.INFO;
            case "Бэлэн"         -> Theme.SUCCESS;
            case "Дууссан"       -> Theme.ACCENT2;
            case "Цуцлагдсан"   -> Theme.DANGER;
            default              -> Theme.TEXT_MUTED;
        };
    }
}
