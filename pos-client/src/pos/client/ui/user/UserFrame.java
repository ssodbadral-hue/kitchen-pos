package pos.client.ui.user;

import pos.client.net.ServerConnection;
import pos.client.ui.shared.LoginFrame;
import pos.client.ui.shared.Theme;
import javax.swing.*;
import java.awt.*;

public class UserFrame extends JFrame {

    private final int    userId;
    private final String fullName;
    private double balance;

    private JLabel      balanceLabel;
    private JTabbedPane tabs;

    public UserFrame(int userId, String fullName, double balance) {
        super("Гал тогооны POS — " + fullName);
        this.userId   = userId;
        this.fullName = fullName;
        this.balance  = balance;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 680);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        // ── Дээд тал ────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.PANEL);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JLabel nameLabel = new JLabel("👤  " + fullName);
        nameLabel.setFont(Theme.FONT_HEADER);
        nameLabel.setForeground(Theme.TEXT);
        topBar.add(nameLabel, BorderLayout.WEST);

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        rightBar.setBackground(Theme.PANEL);
        balanceLabel = new JLabel("Үлдэгдэл: $" + String.format("%.2f", balance));
        balanceLabel.setFont(Theme.FONT_HEADER);
        balanceLabel.setForeground(Theme.SUCCESS);
        JButton logoutBtn = Theme.dangerButton("Гарах");
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        rightBar.add(balanceLabel);
        rightBar.add(logoutBtn);
        topBar.add(rightBar, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // ── Табууд ───────────────────────────────────────────────────────────
        tabs = new JTabbedPane();
        tabs.setBackground(Theme.BG);
        tabs.setForeground(Color.BLACK);
        tabs.setFont(Theme.FONT_BODY);

        OrderPanel orderPanel = new OrderPanel(userId, this);
        tabs.addTab("🛒  Захиалга", orderPanel);

        MyOrdersPanel myOrders = new MyOrdersPanel(userId);
        tabs.addTab("📋  Миний захиалга", myOrders);

        DepositPanel deposit = new DepositPanel(userId, this);
        tabs.addTab("💰  Цэнэглэх", deposit);

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 1)
                myOrders.refresh();
        });

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    public void updateBalance(double newBalance) {
        this.balance = newBalance;
        SwingUtilities.invokeLater(() ->
            balanceLabel.setText("Үлдэгдэл: $" + String.format("%.2f", newBalance)));
    }

    public double getBalance() { return balance; }
    public int getUserId()     { return userId; }
}
