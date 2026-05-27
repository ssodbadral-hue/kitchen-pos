package pos.client.ui.staff;

import pos.client.net.ServerConnection;
import pos.client.ui.shared.LoginFrame;
import pos.client.ui.shared.Theme;
import javax.swing.*;
import java.awt.*;
import java.util.concurrent.*;

public class StaffFrame extends JFrame {

    private final int    staffId;
    private final String fullName;
    private OrderQueuePanel       queuePanel;
    private ScheduledExecutorService scheduler;

    public StaffFrame(int staffId, String fullName) {
        super("Гал тогооны POS — Ажилтан: " + fullName);
        this.staffId  = staffId;
        this.fullName = fullName;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) { shutdown(); }
        });
        setSize(1000, 700);
        setLocationRelativeTo(null);
        buildUI();
        startAutoRefresh();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.PANEL);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JLabel nameLabel = new JLabel("👨‍🍳  Ажилтан: " + fullName);
        nameLabel.setFont(Theme.FONT_HEADER);
        nameLabel.setForeground(Theme.TEXT);
        topBar.add(nameLabel, BorderLayout.WEST);

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightBar.setBackground(Theme.PANEL);

        JLabel autoLabel = new JLabel("Автоматаар шинэчлэх: 5с");
        autoLabel.setFont(Theme.FONT_SMALL);
        autoLabel.setForeground(Theme.TEXT_MUTED);

        JButton logoutBtn = Theme.dangerButton("Гарах");
        logoutBtn.addActionListener(e -> { shutdown(); new LoginFrame().setVisible(true); });
        rightBar.add(autoLabel);
        rightBar.add(logoutBtn);
        topBar.add(rightBar, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        queuePanel = new OrderQueuePanel();
        root.add(queuePanel, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void startAutoRefresh() {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "staff-refresh");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(() ->
            SwingUtilities.invokeLater(() -> queuePanel.refresh()), 0, 5, TimeUnit.SECONDS);
    }

    private void shutdown() {
        if (scheduler != null) scheduler.shutdownNow();
        dispose();
    }
}
