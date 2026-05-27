package pos.client.ui.shared;

import pos.client.net.ServerConnection;
import pos.client.ui.user.UserFrame;
import pos.client.ui.staff.StaffFrame;
import pos.client.ui.admin.AdminFrame;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField    usernameField;
    private JPasswordField passwordField;
    private JRadioButton  rbUser, rbStaff;
    private JLabel        statusLabel;

    public LoginFrame() {
        super("Гал тогооны POS — Нэвтрэх");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 540);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        // ── Гарчиг ──────────────────────────────────────────────────────────
        JPanel header = new JPanel();
        header.setBackground(Theme.PANEL);
        header.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));
        JLabel title = new JLabel("🍽  Гал тогооны POS", JLabel.CENTER);
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT);
        header.add(title);
        root.add(header, BorderLayout.NORTH);

        // ── Маягт ────────────────────────────────────────────────────────────
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG);
        form.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridx = 0; gbc.gridwidth = 2;

        // Үүрэг сонгох
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        rolePanel.setBackground(Theme.BG);
        rbUser  = new JRadioButton("Хэрэглэгч");
        rbStaff = new JRadioButton("Ажилтан / Админ");
        styleRadio(rbUser);
        styleRadio(rbStaff);
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbUser); bg.add(rbStaff);
        rbUser.setSelected(true);
        rolePanel.add(rbUser);
        rolePanel.add(rbStaff);
        gbc.gridy = 0;
        form.add(rolePanel, gbc);

        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.CARD);
        sep.setBackground(Theme.CARD);
        gbc.gridy = 1;
        form.add(sep, gbc);

        gbc.gridy = 2;
        form.add(Theme.label("Нэвтрэх нэр"), gbc);
        usernameField = Theme.darkField();
        gbc.gridy = 3;
        form.add(usernameField, gbc);

        gbc.gridy = 4;
        form.add(Theme.label("Нууц үг"), gbc);
        passwordField = Theme.darkPasswordField();
        gbc.gridy = 5;
        form.add(passwordField, gbc);

        statusLabel = new JLabel(" ", JLabel.CENTER);
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.DANGER);
        gbc.gridy = 6;
        form.add(statusLabel, gbc);

        JButton loginBtn = Theme.primaryButton("НЭВТРЭХ");
        loginBtn.setPreferredSize(new Dimension(0, 40));
        loginBtn.addActionListener(e -> doLogin());
        gbc.gridy = 7;
        form.add(loginBtn, gbc);

        JButton regBtn = new JButton("Бүртгэлгүй юу? Бүртгүүлэх");
        regBtn.setFont(Theme.FONT_SMALL);
        regBtn.setForeground(Theme.INFO);
        regBtn.setBackground(Theme.BG);
        regBtn.setBorderPainted(false);
        regBtn.setFocusPainted(false);
        regBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regBtn.addActionListener(e -> openRegister());
        gbc.gridy = 8;
        form.add(regBtn, gbc);

        root.add(form, BorderLayout.CENTER);

        passwordField.addActionListener(e -> doLogin());
        usernameField.addActionListener(e -> doLogin());

        setContentPane(root);
    }

    private void styleRadio(JRadioButton rb) {
        rb.setForeground(Theme.TEXT);
        rb.setBackground(Theme.BG);
        rb.setFont(Theme.FONT_BODY);
        rb.setFocusPainted(false);
    }

    private void doLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("Бүх талбарыг бөглөнө үү.");
            return;
        }
        statusLabel.setText("Нэвтэрч байна...");
        statusLabel.setForeground(Theme.TEXT_MUTED);

        SwingWorker<String, Void> worker = new SwingWorker<>() {
            protected String doInBackground() {
                String cmd = rbUser.isSelected()
                    ? "LOGIN_USER|"  + user + "|" + pass
                    : "LOGIN_STAFF|" + user + "|" + pass;
                return ServerConnection.getInstance().send(cmd);
            }
            protected void done() {
                try {
                    String resp = get();
                    if (resp.startsWith("OK|")) {
                        String[] parts = resp.split("\\|", -1);
                        dispose();
                        if (rbUser.isSelected()) {
                            int    id       = Integer.parseInt(parts[1]);
                            String fullName = parts[2];
                            double balance  = Double.parseDouble(parts[3]);
                            SwingUtilities.invokeLater(() ->
                                new UserFrame(id, fullName, balance).setVisible(true));
                        } else {
                            int    id       = Integer.parseInt(parts[1]);
                            String fullName = parts[2];
                            String role     = parts[3];
                            SwingUtilities.invokeLater(() -> {
                                if ("admin".equals(role))
                                    new AdminFrame(id, fullName).setVisible(true);
                                else
                                    new StaffFrame(id, fullName).setVisible(true);
                            });
                        }
                    } else {
                        String msg = resp.contains("|") ? resp.split("\\|", 2)[1] : resp;
                        statusLabel.setForeground(Theme.DANGER);
                        statusLabel.setText(msg);
                    }
                } catch (Exception ex) {
                    statusLabel.setForeground(Theme.DANGER);
                    statusLabel.setText("Алдаа: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void openRegister() {
        new RegisterDialog(this).setVisible(true);
    }
}
