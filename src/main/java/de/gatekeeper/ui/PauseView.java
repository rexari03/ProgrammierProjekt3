package de.gatekeeper.ui;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.util.Objects;

public final class PauseView extends JPanel {
    public PauseView(Runnable onResume, Runnable onBackToMenu) {
        this(onResume, onBackToMenu, () -> { });
    }

    public PauseView(Runnable onResume, Runnable onBackToMenu, Runnable onRules) {
        Objects.requireNonNull(onResume, "onResume");
        Objects.requireNonNull(onBackToMenu, "onBackToMenu");
        Objects.requireNonNull(onRules, "onRules");

        setLayout(new BorderLayout(12, 12));
        add(new JLabel("Runde pausiert", SwingConstants.CENTER), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 3, 8, 8));
        JButton resume = new JButton("Fortsetzen");
        resume.setMnemonic('F');
        resume.addActionListener(event -> onResume.run());
        JButton rules = new JButton("Regeln");
        rules.setMnemonic('R');
        rules.addActionListener(event -> onRules.run());
        JButton menu = new JButton("Zum Hauptmenü");
        menu.setMnemonic('H');
        menu.setToolTipText("Die laufende Runde wird dabei beendet.");
        menu.addActionListener(event -> onBackToMenu.run());
        actions.add(resume);
        actions.add(rules);
        actions.add(menu);
        add(actions, BorderLayout.SOUTH);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ESCAPE"), "resume");
        getActionMap().put("resume", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onResume.run();
            }
        });
    }
}
