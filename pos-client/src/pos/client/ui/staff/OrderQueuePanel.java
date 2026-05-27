package pos.client.ui.staff;

import pos.client.net.ServerConnection;
import pos.client.ui.shared.Theme;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class OrderQueuePanel extends JPanel {

    private JPanel pendingCol, confirmedCol, readyCol;
    private JLabel pendingCount, confirmedCount, readyCount;

    public OrderQueuePanel() {
        super(new BorderLayout(0, 8));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buildUI();
    }

    private void buildUI() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.BG);
        JLabel title = new JLabel("📋  Захиалгын дараалал — Шууд харагдац");
        title.setFont(Theme.FONT_HEADER);
        title.setForeground(Theme.ACCENT);
        JButton refreshBtn = Theme.secondaryButton("↻ Одоо шинэчлэх");
        refreshBtn.addActionListener(e -> refresh());
        top.add(title,      BorderLayout.WEST);
        top.add(refreshBtn, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel cols = new JPanel(new GridLayout(1, 3, 12, 0));
        cols.setBackground(Theme.BG);

        pendingCol   = buildColumn("⏳ ХҮЛЭЭГДЭЖ БУЙ", Theme.WARNING,  c -> { pendingCount   = c; });
        confirmedCol = buildColumn("🔥 БАТАЛГААЖСАН",   Theme.INFO,     c -> { confirmedCount = c; });
        readyCol     = buildColumn("✅ БЭЛЭН",          Theme.SUCCESS,  c -> { readyCount     = c; });

        cols.add(wrapColumn(pendingCol));
        cols.add(wrapColumn(confirmedCol));
        cols.add(wrapColumn(readyCol));
        add(Theme.darkScroll(cols), BorderLayout.CENTER);
    }

    private JPanel buildColumn(String title, Color color,
                               java.util.function.Consumer<JLabel> setCounter) {
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBackground(Theme.PANEL);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(color);
        header.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JLabel lbl = new JLabel(title);
        lbl.setFont(Theme.FONT_HEADER);
        lbl.setForeground(Color.WHITE);
        JLabel count = new JLabel("0");
        count.setFont(Theme.FONT_HEADER);
        count.setForeground(Color.WHITE);
        setCounter.accept(count);
        header.add(lbl,   BorderLayout.WEST);
        header.add(count, BorderLayout.EAST);
        col.add(header);
        return col;
    }

    private JScrollPane wrapColumn(JPanel col) {
        JScrollPane sp = new JScrollPane(col);
        sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getViewport().setBackground(Theme.PANEL);
        sp.setBorder(BorderFactory.createLineBorder(Theme.CARD));
        return sp;
    }

    public void refresh() {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            protected String doInBackground() {
                return ServerConnection.getInstance().send("GET_ACTIVE_ORDERS");
            }
            protected void done() {
                try {
                    String resp = get();
                    clearOrders();
                    if (!resp.startsWith("OK")) return;
                    String[] tokens = resp.split("\\|");
                    int p = 0, con = 0, r = 0;
                    for (int i = 1; i < tokens.length; i++) {
                        String[] f = tokens[i].split("~", -1);
                        // id~status~total~note~created_at~username~fullName~items~updated_at
                        int    id       = Integer.parseInt(f[0]);
                        String status   = f[1];
                        String total    = f[2];
                        String note     = f[3];
                        String time     = f[4];
                        String username = f[5];
                        String fname    = f[6];
                        String items    = f[7];

                        JPanel card = buildOrderCard(id, status, total, note, time, username, fname, items);
                        switch (status) {
                            case "pending"   -> { pendingCol.add(card);   p++;   }
                            case "confirmed" -> { confirmedCol.add(card); con++; }
                            case "ready"     -> { readyCol.add(card);     r++;   }
                        }
                    }
                    pendingCount.setText(String.valueOf(p));
                    confirmedCount.setText(String.valueOf(con));
                    readyCount.setText(String.valueOf(r));

                    pendingCol.revalidate();   pendingCol.repaint();
                    confirmedCol.revalidate(); confirmedCol.repaint();
                    readyCol.revalidate();     readyCol.repaint();
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    private void clearOrders() {
        for (JPanel col : new JPanel[]{pendingCol, confirmedCol, readyCol}) {
            while (col.getComponentCount() > 1) col.remove(1);
        }
    }

    private JPanel buildOrderCard(int id, String status, String total, String note,
                                  String time, String username, String fname, String items) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, statusColor(status)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.CARD);
        JLabel idLabel    = new JLabel("Захиалга #" + id);
        idLabel.setFont(Theme.FONT_HEADER);
        idLabel.setForeground(Theme.ACCENT);
        JLabel totalLabel = new JLabel("$" + total);
        totalLabel.setFont(Theme.FONT_HEADER);
        totalLabel.setForeground(Theme.SUCCESS);
        header.add(idLabel,    BorderLayout.WEST);
        header.add(totalLabel, BorderLayout.EAST);

        JLabel customerLabel = new JLabel("👤 " + fname + " (" + username + ")");
        customerLabel.setFont(Theme.FONT_SMALL);
        customerLabel.setForeground(Theme.TEXT_MUTED);

        JLabel itemsLabel = new JLabel("<html><small>" + items + "</small></html>");
        itemsLabel.setFont(Theme.FONT_SMALL);
        itemsLabel.setForeground(Theme.TEXT);

        JLabel timeLabel = new JLabel("🕐 " + time.substring(0, Math.min(16, time.length())));
        timeLabel.setFont(Theme.FONT_SMALL);
        timeLabel.setForeground(Theme.TEXT_MUTED);

        JPanel info = new JPanel(new GridLayout(0, 1, 0, 2));
        info.setBackground(Theme.CARD);
        info.add(header);
        info.add(customerLabel);
        info.add(itemsLabel);
        if (!note.isEmpty()) {
            JLabel noteLabel = new JLabel("📝 " + note);
            noteLabel.setFont(Theme.FONT_SMALL);
            noteLabel.setForeground(Theme.WARNING);
            info.add(noteLabel);
        }
        info.add(timeLabel);
        card.add(info, BorderLayout.CENTER);

        JButton actionBtn = getActionButton(id, status);
        if (actionBtn != null) card.add(actionBtn, BorderLayout.SOUTH);

        card.add(Box.createVerticalStrut(6), BorderLayout.NORTH);
        return card;
    }

    private JButton getActionButton(int id, String status) {
        return switch (status) {
            case "pending" -> {
                JButton b = Theme.successButton("✓ Баталгаажуулах");
                b.addActionListener(e -> doAction("CONFIRM_ORDER|" + id));
                yield b;
            }
            case "confirmed" -> {
                JButton b = Theme.warningButton("🔔 Бэлэн болсон");
                b.addActionListener(e -> doAction("MARK_READY|" + id));
                yield b;
            }
            case "ready" -> {
                JButton b = Theme.primaryButton("✅ Дуусгах");
                b.addActionListener(e -> doAction("COMPLETE_ORDER|" + id));
                yield b;
            }
            default -> null;
        };
    }

    private void doAction(String cmd) {
        SwingWorker<String, Void> w = new SwingWorker<>() {
            protected String doInBackground() {
                return ServerConnection.getInstance().send(cmd);
            }
            protected void done() {
                try {
                    String resp = get();
                    if (!resp.startsWith("OK")) {
                        JOptionPane.showMessageDialog(OrderQueuePanel.this,
                            resp.split("\\|", 2)[1], "Алдаа", JOptionPane.ERROR_MESSAGE);
                    }
                    refresh();
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        };
        w.execute();
    }

    private Color statusColor(String s) {
        return switch (s) {
            case "pending"   -> Theme.WARNING;
            case "confirmed" -> Theme.INFO;
            case "ready"     -> Theme.SUCCESS;
            default          -> Theme.TEXT_MUTED;
        };
    }
}
