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

public final class MainMenuView extends JPanel {
    public MainMenuView(Runnable onNewGame, Runnable onRules, Runnable onSettings, Runnable onExit) {
        Objects.requireNonNull(onNewGame, "onNewGame");
        Objects.requireNonNull(onRules, "onRules");
        Objects.requireNonNull(onSettings, "onSettings");
        Objects.requireNonNull(onExit, "onExit");

        setLayout(new BorderLayout(12, 12));
        add(new JLabel("Gatekeeper - Das Fake-Ticket-Foul", SwingConstants.CENTER),
                BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(2, 2, 8, 8));
        JButton newGame = new JButton("Neues Spiel");
        newGame.setMnemonic('N');
        newGame.addActionListener(event -> onNewGame.run());
        JButton rules = new JButton("Regeln");
        rules.setMnemonic('R');
        rules.addActionListener(event -> onRules.run());
        JButton settings = new JButton("Einstellungen");
        settings.setMnemonic('E');
        settings.addActionListener(event -> onSettings.run());
        JButton exit = new JButton("Beenden");
        exit.setMnemonic('B');
        exit.addActionListener(event -> onExit.run());
        actions.add(newGame);
        actions.add(rules);
        actions.add(settings);
        actions.add(exit);
        add(actions, BorderLayout.SOUTH);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ESCAPE"), "exit");
        getActionMap().put("exit", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onExit.run();
            }
        });
    }

    public MainMenuView(Runnable onNewGame, Runnable onExit) {
        this(onNewGame, () -> { }, () -> { }, onExit);
    }
}
