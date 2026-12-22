package de.gatekeeper.ui;

import de.gatekeeper.logic.GatekeeperGame.RoundResult;
import de.gatekeeper.ui.Theme.HeaderBar;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.Objects;
import java.util.function.Consumer;

public final class ResultView extends JPanel {
    private final Consumer<String> onSubmitLeaderboard;
    private final JLabel headerTitleLabel;
    private final JLabel reasonLabel = Theme.label("", Theme.FONT_SUBTITLE, Theme.TEXT_DARK);
    private final JLabel scoreLabel = Theme.label("", Theme.font(40f), Theme.ACCENT_BLUE);
    private final JLabel summaryLabel = Theme.label("", Theme.FONT_SUBTITLE, Theme.TEXT_DARK);
    private final JPanel entryPanel;
    private final JTextField nameField = new JTextField(18);
    private final JLabel warningLabel = Theme.label("Bitte gib einen Namen ein.", Theme.FONT_BODY, Theme.ACCENT_RED);

    public ResultView(Consumer<String> onSubmitLeaderboard, Runnable onPlayAgain,
                      Runnable onShowLeaderboard, Runnable onMainMenu) {
        this.onSubmitLeaderboard = Objects.requireNonNull(onSubmitLeaderboard, "onSubmitLeaderboard");
        Theme.configureScreen(this, 12, 12, 16);
        HeaderBar header = Theme.header("Runde beendet", null);
        this.headerTitleLabel = header.title();
        add(header.panel(), BorderLayout.NORTH);

        this.entryPanel = buildEntryPanel();
        add(Theme.wrapCentered(buildCard(onPlayAgain, onShowLeaderboard, onMainMenu)), BorderLayout.CENTER);
        Theme.bindEscape(this, "menu", onMainMenu);
    }

    public void update(RoundResult result, boolean qualifiedForLeaderboard) {
        Objects.requireNonNull(result, "result");
        headerTitleLabel.setText(result.stage().displayName() + " - Runde beendet");
        reasonLabel.setText(result.remainingLives() == 0
                ? "Keine Leben mehr übrig." : "Alle Tickets wurden bearbeitet.");
        scoreLabel.setText(result.totalScore() + " Punkte");
        String summary = "Richtig: " + result.correctDecisions()
                + " · Falsch: " + result.incorrectDecisions()
                + " · Leben: " + result.remainingLives()
                + (result.timedOutCases() > 0 ? "<br>Zeit abgelaufen: " + result.timedOutCases() : "");
        summaryLabel.setText("<html><div style='text-align:center;'>" + summary + "</div></html>");

        nameField.setText("");
        warningLabel.setVisible(false);
        entryPanel.setVisible(qualifiedForLeaderboard);
        revalidate();
        repaint();
        if (qualifiedForLeaderboard) {
            SwingUtilities.invokeLater(nameField::requestFocusInWindow);
        }
    }

    private JPanel buildCard(Runnable onPlayAgain, Runnable onShowLeaderboard, Runnable onMainMenu) {
        JPanel card = Theme.cardPanel(new GridBagLayout(), Theme.BG_CARD, Theme.BORDER_ACCENT, 20, 38);
        GridBagConstraints gbc = Theme.columnGbc();
        Theme.addRow(card, gbc, Theme.label("Runde beendet!", Theme.FONT_TITLE, Theme.TEXT_DARK), 0, 4);
        Theme.addRow(card, gbc, reasonLabel, 2, 4);
        Theme.addRow(card, gbc, scoreLabel, 8, 4);
        Theme.addRow(card, gbc, summaryLabel, 2, 12);
        Theme.addRow(card, gbc, entryPanel, 0, 12);

        gbc.fill = GridBagConstraints.NONE;
        Theme.addRow(card, gbc, Theme.sizedButton("Erneut spielen", 'E', Theme.ACCENT_GREEN,
                Theme.icon("/images/ui/icon_play.png", 20), 320, 44, onPlayAgain), 0, 8);
        Theme.addRow(card, gbc, Theme.sizedButton("Bestenliste", 'B', Theme.ACCENT_BLUE,
                null, 320, 44, onShowLeaderboard), 0, 8);
        Theme.addRow(card, gbc, Theme.sizedButton("Hauptmenü", 'H', Theme.ACCENT_RED,
                Theme.icon("/images/ui/icon_exit.png", 20), 320, 44, onMainMenu), 0, 0);
        return card;
    }

    private JPanel buildEntryPanel() {
        JPanel panel = Theme.cardPanel(new GridBagLayout(), Theme.BG_CARD_ALT, Theme.ACCENT_AMBER, 10, 14);
        nameField.setFont(Theme.FONT_BUTTON);
        nameField.setForeground(Theme.TEXT_DARK);
        nameField.setBackground(Theme.BG_CARD);
        nameField.setBorder(Theme.pixelBorder(Theme.BORDER_DARK, Theme.BORDER_ACCENT, 5, 8));
        nameField.setPreferredSize(new Dimension(292, 40));
        nameField.addActionListener(event -> submit());
        warningLabel.setVisible(false);

        JButton save = Theme.sizedButton("In Bestenliste eintragen", 'I', Theme.ACCENT_AMBER,
                Theme.icon("/images/ui/icon_allow.png", 20), 292, 42, this::submit);
        save.setForeground(Theme.TEXT_DARK);

        GridBagConstraints gbc = Theme.columnGbc();
        Theme.addRow(panel, gbc, Theme.label("Name:", Theme.FONT_BODY, Theme.TEXT_DARK, SwingConstants.LEFT), 0, 2);
        Theme.addRow(panel, gbc, nameField, 0, 4);
        Theme.addRow(panel, gbc, warningLabel, 0, 4);
        Theme.addRow(panel, gbc, save, 2, 0);
        return panel;
    }

    private void submit() {
        String trimmed = nameField.getText().trim();
        if (trimmed.isEmpty()) {
            warningLabel.setVisible(true);
            revalidate();
            repaint();
            nameField.requestFocusInWindow();
            return;
        }
        warningLabel.setVisible(false);
        onSubmitLeaderboard.accept(trimmed);
    }
}
