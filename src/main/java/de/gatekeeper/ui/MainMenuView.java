package de.gatekeeper.ui;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Objects;

public final class MainMenuView extends JPanel {
    public MainMenuView(Runnable onNewGame, Runnable onExit) {
        Objects.requireNonNull(onNewGame, "onNewGame");
        Objects.requireNonNull(onExit, "onExit");

        setLayout(new BorderLayout(12, 12));
        add(new JLabel("Gatekeeper - Das Fake-Ticket-Foul", SwingConstants.CENTER),
                BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout());
        JButton newGame = new JButton("Neues Spiel");
        newGame.addActionListener(event -> onNewGame.run());
        JButton exit = new JButton("Beenden");
        exit.addActionListener(event -> onExit.run());
        actions.add(newGame);
        actions.add(exit);
        add(actions, BorderLayout.SOUTH);
    }
}
