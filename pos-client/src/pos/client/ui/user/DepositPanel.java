package pos.client.ui.user;

import pos.client.net.ServerConnection;
import pos.client.ui.shared.Theme;
import javax.swing.*;
import java.awt.*;

public class DepositPanel extends JPanel {

    private final int       userId;
    private final UserFrame parent;
    private JTextField amountField, noteField;
    private JLabel     statusLabel;

    public DepositPanel(int userId, UserFrame parent) {
        super(new GridBagLayout());
        this.userId = userId;
        this.parent = parent;
        setBackground(Theme.BG);
        buildUI();
    }

    private void buildUI() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.CARD, 2),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridx = 0; gbc.gridwidth = 1;

        JLabel title = new JLabel("💰 Данс цэнэглэх", JLabel.CENTER);
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT);
        gbc.gridy = 0; card.add(title, gbc);

        gbc.gridy = 1; card.add(Theme.label("Дүн ($):"), gbc);
        amountField = Theme.darkField();
        amountField.setPreferredSize(new Dimension(280, 34));
        gbc.gridy = 2; card.add(amountField, gbc);

        gbc.gridy = 3; card.add(Theme.label("Тэмдэглэл (заавал биш):"), gbc);
        noteField = Theme.darkField();
        gbc.gridy = 4; card.add(noteField, gbc);

        // Хурдан дүн сонгох товчлолууд
        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        quickPanel.setBackground(Theme.PANEL);
        for (int amt : new int[]{10, 20, 50, 100}) {
            JButton qb = Theme.secondaryButton("$" + amt);
            final int a = amt;
            qb.addActionListener(e -> amountField.setText(String.valueOf(a)));
            quickPanel.add(qb);
        }
        gbc.gridy = 5; card.add(quickPanel, gbc);

        statusLabel = new JLabel(" ", JLabel.CENTER);
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.DANGER);
        gbc.gridy = 6; card.add(statusLabel, gbc);

        JButton btn = Theme.primaryButton("ЦЭНЭГЛЭХ");
        btn.setPreferredSize(new Dimension(0, 40));
        btn.addActionListener(e -> doDeposit());
        gbc.gridy = 7; card.add(btn, gbc);

        add(card);
    }

    private void doDeposit() {
        String amtStr = amountField.getText().trim();
        if (amtStr.isEmpty()) { statusLabel.setText("Дүн оруулна уу."); return; }
        double amount;
        try { amount = Double.parseDouble(amtStr); } catch (Exception e) {
            statusLabel.setText("Буруу дүн."); return;
        }
        if (amount <= 0) { statusLabel.setText("Дүн эерэг байх ёстой."); return; }

        String note = noteField.getText().trim().replace("|", " ").replace("~", " ");
        statusLabel.setText("Боловсруулж байна...");
        statusLabel.setForeground(Theme.TEXT_MUTED);

        SwingWorker<String, Void> w = new SwingWorker<>() {
            protected String doInBackground() {
                return ServerConnection.getInstance().send(
                    "DEPOSIT|" + userId + "|" + amtStr + "|" + note);
            }
            protected void done() {
                try {
                    String resp = get();
                    if (resp.startsWith("OK|")) {
                        double newBal = Double.parseDouble(resp.split("\\|")[1]);
                        parent.updateBalance(newBal);
                        amountField.setText("");
                        noteField.setText("");
                        statusLabel.setForeground(Theme.SUCCESS);
                        statusLabel.setText("Цэнэглэлт: $" + String.format("%.2f", amount)
                            + " — Шинэ үлдэгдэл: $" + String.format("%.2f", newBal));
                    } else {
                        statusLabel.setForeground(Theme.DANGER);
                        statusLabel.setText(resp.split("\\|", 2)[1]);
                    }
                } catch (Exception ex) { statusLabel.setText(ex.getMessage()); }
            }
        };
        w.execute();
    }
}
