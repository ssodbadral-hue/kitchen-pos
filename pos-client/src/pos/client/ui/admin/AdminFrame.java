package pos.client.ui.admin;

import pos.client.ui.shared.LoginFrame;
import pos.client.ui.shared.Theme;
import javax.swing.*;
import java.awt.*;

public class AdminFrame extends JFrame {

    private final int    adminId;
    private final String fullName;

    public AdminFrame(int adminId, String fullName) {
        super("Гал тогооны POS — Админ: " + fullName);
        this.adminId  = adminId;
        this.fullName = fullName;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.PANEL);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        JLabel nameLabel = new JLabel("🛡  Админ: " + fullName);
        nameLabel.setFont(Theme.FONT_HEADER);
        nameLabel.setForeground(Theme.ACCENT);
        topBar.add(nameLabel, BorderLayout.WEST);
        JButton logoutBtn = Theme.dangerButton("Гарах");
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        topBar.add(logoutBtn, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.BG);
        tabs.setForeground(Color.BLACK);
        tabs.setFont(Theme.FONT_BODY);

        MenuManagementPanel menuPanel    = new MenuManagementPanel();
        OrderHistoryPanel   historyPanel = new OrderHistoryPanel();
        StaffManagementPanel staffPanel  = new StaffManagementPanel();
        UserListPanel        userPanel   = new UserListPanel();

        tabs.addTab("🍽  Цэс",       menuPanel);
        tabs.addTab("📋  Захиалга",  historyPanel);
        tabs.addTab("👥  Ажилтан",   staffPanel);
        tabs.addTab("👤  Хэрэглэгч", userPanel);

        tabs.addChangeListener(e -> {
            int idx = tabs.getSelectedIndex();
            if      (idx == 0) menuPanel.refresh();
            else if (idx == 1) historyPanel.refresh();
            else if (idx == 2) staffPanel.refresh();
            else if (idx == 3) userPanel.refresh();
        });

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }
}
