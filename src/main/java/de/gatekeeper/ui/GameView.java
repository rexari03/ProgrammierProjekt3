package de.gatekeeper.ui;

import de.gatekeeper.domain.GameSession;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.util.function.BooleanSupplier;
import java.util.Objects;

public final class GameView extends JPanel {
    private final JLabel message;

    public GameView(GameSession session, Runnable onBack) {
        this(session, onBack, () -> { }, () -> { }, () -> false);
    }

    public GameView(GameSession session,
                    Runnable onBack,
                    Runnable onRules,
                    Runnable onPause,
                    Runnable onToggleSound) {
        this(session, onBack, onRules, onPause, onToggleSound, () -> false);
    }

    public GameView(GameSession session,
                    Runnable onBack,
                    Runnable onRules,
                    Runnable onPause,
                    BooleanSupplier isSoundEnabled) {
        this(session, onBack, onRules, onPause, null, isSoundEnabled);
    }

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
        String message = String.format(
                "%s - %d Kontrollfälle, %d Sekunden pro Ticket",
                session.stage().getDisplayName(),
                session.stage().getControlCaseCount(),
                session.stage().getTimeLimitPerTicketSeconds());
        this.message = new JLabel(message, SwingConstants.CENTER);
        add(this.message, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 4, 8, 8));
        JButton rules = new JButton("Regeln");
        rules.setMnemonic('R');
        rules.addActionListener(event -> onRules.run());
        JButton pause = new JButton("Pause");
        pause.setMnemonic('P');
        pause.addActionListener(event -> onPause.run());
        JButton sound = new JButton(isSoundEnabled.getAsBoolean() ? "Ton: An" : "Ton: Aus");
        sound.setMnemonic('T');
        sound.addActionListener(event -> {
            if (onToggleSound != null) {
                onToggleSound.run();
                sound.setText(isSoundEnabled.getAsBoolean() ? "Ton: An" : "Ton: Aus");
            }
        });
        JButton back = new JButton("Zum Hauptmenü");
        back.setMnemonic('H');
        back.setToolTipText("Die laufende Runde wird dabei beendet.");
        back.addActionListener(event -> onBack.run());
        actions.add(rules);
        actions.add(pause);
        actions.add(sound);
        actions.add(back);
        add(actions, BorderLayout.SOUTH);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ESCAPE"), "pause");
        getActionMap().put("pause", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onPause.run();
            }
        });
    }
}
