package de.gatekeeper.ui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Objects;

public final class PauseView extends JPanel {
    public PauseView(Runnable onResume, Runnable onBackToMenu, Runnable onRules) {
        Objects.requireNonNull(onResume, "onResume");
        Objects.requireNonNull(onBackToMenu, "onBackToMenu");
        Objects.requireNonNull(onRules, "onRules");

        setLayout(new BorderLayout(12, 12));
        add(new JLabel("Runde pausiert", SwingConstants.CENTER), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 3, 8, 8));
        actions.add(UiControls.button("Fortsetzen", 'F', onResume));
        actions.add(UiControls.button("Regeln", 'R', onRules));
        actions.add(UiControls.button("Zum Hauptmenü", 'H',
                "Die laufende Runde wird dabei beendet.", onBackToMenu));
        add(actions, BorderLayout.SOUTH);

        UiControls.bindEscape(this, "resume", onResume);
    }
}
