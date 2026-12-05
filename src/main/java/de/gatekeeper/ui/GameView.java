package de.gatekeeper.ui;

import de.gatekeeper.domain.GameSession;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.util.Objects;

public final class GameView extends JPanel {
    public GameView(GameSession session, Runnable onBack) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(onBack, "onBack");

        setLayout(new BorderLayout(12, 12));
        String message = String.format(
                "%s - %d Kontrollfälle, %d Sekunden pro Ticket",
                session.stage().getDisplayName(),
                session.stage().getControlCaseCount(),
                session.stage().getTimeLimitPerTicketSeconds());
        add(new JLabel(message, SwingConstants.CENTER), BorderLayout.CENTER);

        JButton back = new JButton("Zurück zum Hauptmenü");
        back.addActionListener(event -> onBack.run());
        add(back, BorderLayout.SOUTH);
    }
}
