package de.gatekeeper.ui;

import de.gatekeeper.domain.GameSession;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class GameView extends JPanel {
    public GameView(GameSession session,
                    Runnable onBack,
                    Runnable onRules,
                    Runnable onPause,
                    Runnable onToggleSound,
                    BooleanSupplier isSoundEnabled) {
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(onBack, "onBack");
        Objects.requireNonNull(onRules, "onRules");
        Objects.requireNonNull(onPause, "onPause");
        Objects.requireNonNull(isSoundEnabled, "isSoundEnabled");

        setLayout(new BorderLayout(12, 12));
        String status = String.format(
                "%s - %d Kontrollfälle, %d Sekunden pro Ticket",
                session.stage().getDisplayName(),
                session.stage().getControlCaseCount(),
                session.stage().getTimeLimitPerTicketSeconds());
        add(new JLabel(status, SwingConstants.CENTER), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 4, 8, 8));
        actions.add(UiControls.button("Regeln", 'R', onRules));
        actions.add(UiControls.button("Pause", 'P', onPause));
        JButton sound = UiControls.button(soundLabel(isSoundEnabled), 'T', null);
        sound.addActionListener(event -> {
            if (onToggleSound != null) {
                onToggleSound.run();
                sound.setText(soundLabel(isSoundEnabled));
            }
        });
        actions.add(sound);
        actions.add(UiControls.button("Zum Hauptmenü", 'H',
                "Die laufende Runde wird dabei beendet.", onBack));
        add(actions, BorderLayout.SOUTH);

        UiControls.bindEscape(this, "pause", onPause);
    }

    private static String soundLabel(BooleanSupplier isSoundEnabled) {
        return isSoundEnabled.getAsBoolean() ? "Ton: An" : "Ton: Aus";
    }
}
