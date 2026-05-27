package pos.client;

import pos.client.net.ServerConnection;
import pos.client.ui.shared.LoginFrame;
import javax.swing.*;

public class PosClient {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            try {
                ServerConnection.fromProperties();
                new LoginFrame().setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Cannot connect to server.\n" + e.getMessage(),
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
