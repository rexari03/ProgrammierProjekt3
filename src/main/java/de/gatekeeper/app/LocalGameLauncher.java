package de.gatekeeper.app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

public final class LocalGameLauncher {
    private LocalGameLauncher() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Gatekeeper - Das Fake-Ticket-Foul");
            window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            window.setContentPane(new GatekeeperPanel(window::dispose));
            window.setSize(960, 640);
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }
}
