package de.gatekeeper.ui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Objects;

public final class MainMenuView extends JPanel {
    public MainMenuView(Runnable onNewGame, Runnable onRules, Runnable onSettings, Runnable onExit) {
        Objects.requireNonNull(onNewGame, "onNewGame");
        Objects.requireNonNull(onRules, "onRules");
        Objects.requireNonNull(onSettings, "onSettings");
        Objects.requireNonNull(onExit, "onExit");

        setLayout(new BorderLayout(12, 12));
        add(new JLabel("Gatekeeper - Das Fake-Ticket-Foul", SwingConstants.CENTER), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(2, 2, 8, 8));
        actions.add(UiControls.button("Neues Spiel", 'N', onNewGame));
        actions.add(UiControls.button("Regeln", 'R', onRules));
        actions.add(UiControls.button("Einstellungen", 'E', onSettings));
        actions.add(UiControls.button("Beenden", 'B', onExit));
        add(actions, BorderLayout.SOUTH);

        UiControls.bindEscape(this, "exit", onExit);
    }
}
