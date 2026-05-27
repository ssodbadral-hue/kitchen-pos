package pos.client.ui.admin;

import pos.client.net.ServerConnection;
import pos.client.ui.shared.Theme;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

public class OrderHistoryPanel extends JPanel {

    private JTable            table;
    private DefaultTableModel model;
    private JComboBox<String> statusFilter;

    // Монгол дэлгэц болон серверт явуулах англи утгуудыг зэрэгцүүлсэн массив
    private static final String[] STATUS_MN  = {"Бүгд", "Хүлээгдэж буй", "Баталгаажсан", "Бэлэн", "Дууссан", "Цуцлагдсан"};
    private static final String[] STATUS_ENG = {"",     "pending",        "confirmed",    "ready", "completed","cancelled"};

    private static final String[] COLS = {"#", "Хэрэглэгч", "Статус", "Захиалга", "Нийт", "Тэмдэглэл", "Огноо"};

    public OrderHistoryPanel() {
        super(new BorderLayout(0, 8));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buildUI();
        refresh();
    }

    private void buildUI() {
        JPanel toolbar = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        toolbar.setBackground(Theme.BG);

        toolbar.add(Theme.label("Шүүх:"));
        statusFilter = new JComboBox<>(STATUS_MN);
        statusFilter.setBackground(Theme.CARD);
        statusFilter.setForeground(Color.BLACK);
        statusFilter.setFont(Theme.FONT_BODY);
        toolbar.add(statusFilter);

        JButton refreshBtn = Theme.secondaryButton("↻ Шинэчлэх");
        refreshBtn.addActionListener(e -> refresh());
        toolbar.add(refreshBtn);
        add(toolbar, BorderLayout.NORTH);

        model = new DefaultTableModel(COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Theme.styleTable(table);

        // Статусын өнгөт renderer
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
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
        int idx    = statusFilter.getSelectedIndex();
        String eng = (idx >= 0 && idx < STATUS_ENG.length) ? STATUS_ENG[idx] : "";
        SwingWorker<String, Void> w = new SwingWorker<>() {
            protected String doInBackground() {
                return ServerConnection.getInstance().send("GET_ALL_ORDERS|" + eng);
            }
            protected void done() {
                try {
                    String resp = get();
                    model.setRowCount(0);
                    if (!resp.startsWith("OK")) return;
                    String[] tokens = resp.split("\\|");
                    for (int i = 1; i < tokens.length; i++) {
                        String[] f = tokens[i].split("~", -1);
                        // id~status~total~note~created_at~username~fullName~items
                        model.addRow(new Object[]{
                            f[0], f[6] + " (" + f[5] + ")", toMN(f[1]), f[7], "$" + f[2], f[3], f[4]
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
