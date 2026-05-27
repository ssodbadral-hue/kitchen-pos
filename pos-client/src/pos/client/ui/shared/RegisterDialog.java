package pos.client.ui.shared;

import pos.client.net.ServerConnection;
import javax.swing.*;
import java.awt.*;

public class RegisterDialog extends JDialog {

    private JTextField     fullNameField, usernameField;
    private JPasswordField passwordField, confirmField;
    private JLabel         statusLabel;

    public RegisterDialog(Frame parent) {
        super(parent, "Бүртгүүлэх — Шинэ хэрэглэгч", true);
        setSize(380, 400);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.gridx = 0; gbc.gridwidth = 1;

        JLabel title = new JLabel("Бүртгэл үүсгэх", JLabel.CENTER);
        title.setFont(Theme.FONT_HEADER);
        title.setForeground(Theme.ACCENT);
        gbc.gridy = 0; root.add(title, gbc);

        gbc.gridy = 1; root.add(Theme.label("Бүтэн нэр"), gbc);
        fullNameField = Theme.darkField();
        gbc.gridy = 2; root.add(fullNameField, gbc);

        gbc.gridy = 3; root.add(Theme.label("Нэвтрэх нэр"), gbc);
        usernameField = Theme.darkField();
        gbc.gridy = 4; root.add(usernameField, gbc);

        gbc.gridy = 5; root.add(Theme.label("Нууц үг"), gbc);
        passwordField = Theme.darkPasswordField();
        gbc.gridy = 6; root.add(passwordField, gbc);

        gbc.gridy = 7; root.add(Theme.label("Нууц үгийг давтах"), gbc);
        confirmField = Theme.darkPasswordField();
        gbc.gridy = 8; root.add(confirmField, gbc);

        statusLabel = new JLabel(" ", JLabel.CENTER);
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.DANGER);
        gbc.gridy = 9; root.add(statusLabel, gbc);

        JButton btn = Theme.primaryButton("БҮРТГҮҮЛЭХ");
        btn.addActionListener(e -> doRegister());
        gbc.gridy = 10; root.add(btn, gbc);

        setContentPane(root);
    }

    private void doRegister() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String pass     = new String(passwordField.getPassword());
        String confirm  = new String(confirmField.getPassword());

        if (fullName.isEmpty() || username.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("Бүх талбарыг бөглөнө үү."); return;
        }
        if (!pass.equals(confirm)) {
            statusLabel.setText("Нууц үг таарахгүй байна."); return;
        }

        SwingWorker<String, Void> w = new SwingWorker<>() {
            protected String doInBackground() {
                return ServerConnection.getInstance().send(
                    "REGISTER|" + username + "|" + pass + "|" + fullName);
            }
            protected void done() {
                try {
                    String resp = get();
                    if (resp.startsWith("OK|")) {
                        JOptionPane.showMessageDialog(RegisterDialog.this,
                            "Бүртгэл үүслээ! Одоо нэвтэрч болно.",
                            "Амжилттай", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else {
                        statusLabel.setForeground(Theme.DANGER);
                        statusLabel.setText(resp.split("\\|", 2)[1]);
                    }
                } catch (Exception ex) {
                    statusLabel.setText(ex.getMessage());
                }
            }
        };
        w.execute();
    }
}
