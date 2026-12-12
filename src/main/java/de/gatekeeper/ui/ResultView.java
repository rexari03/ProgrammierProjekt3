package de.gatekeeper.ui;

import de.gatekeeper.domain.RoundResult;
import de.gatekeeper.ui.AssetLoader.ImageAsset;
import de.gatekeeper.ui.UiControls.HeaderBar;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.Objects;

public final class ResultView extends JPanel {
    private final JLabel headerTitleLabel;
    private final JLabel reasonLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel scoreLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel summaryLabel = new JLabel("", SwingConstants.CENTER);
    private final JButton enterLeaderboardButton;

    public ResultView(AssetLoader assets,
                      Runnable onPlayAgain,
                      Runnable onEnterLeaderboard,
                      Runnable onShowLeaderboard,
                      Runnable onMainMenu) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(onPlayAgain, "onPlayAgain");
        Objects.requireNonNull(onEnterLeaderboard, "onEnterLeaderboard");
        Objects.requireNonNull(onShowLeaderboard, "onShowLeaderboard");
        Objects.requireNonNull(onMainMenu, "onMainMenu");

        UiControls.configureScreen(this, 12, 12, 16);

        HeaderBar header = UiControls.mockupHeaderWithTitle("Runde beendet", null);
        this.headerTitleLabel = header.title();
        add(header.panel(), BorderLayout.NORTH);

        enterLeaderboardButton = UiControls.sizedButton("In Bestenliste eintragen", 'I', PixelTheme.ACCENT_AMBER,
                assets.loadIcon(ImageAsset.ICON_ALLOW, 20), 320, 44, onEnterLeaderboard);
        enterLeaderboardButton.setForeground(PixelTheme.TEXT_DARK);

        add(UiControls.wrapCentered(buildCard(assets, onPlayAgain, onShowLeaderboard, onMainMenu)), BorderLayout.CENTER);
        UiControls.bindEscape(this, "menu", onMainMenu);
    }

    public void update(RoundResult result, int timedOutCases, boolean qualifiedForLeaderboard) {
        Objects.requireNonNull(result, "result");
        if (timedOutCases < 0) {
            throw new IllegalArgumentException("timedOutCases muss >= 0 sein");
        }

        headerTitleLabel.setText(result.stage().getDisplayName() + " - Runde beendet");
        reasonLabel.setText(result.remainingLives() == 0
                ? "Keine Leben mehr übrig."
                : "Alle Tickets wurden bearbeitet.");
        scoreLabel.setText(result.totalScore() + " Punkte");

        String summary = "Richtig: " + result.correctDecisions()
                + " · Falsch: " + result.incorrectDecisions()
                + " · Leben: " + result.remainingLives();
        if (timedOutCases > 0) {
            summary += "<br>Zeit abgelaufen: " + timedOutCases;
        }
        summaryLabel.setText("<html><div style='text-align:center;'>" + summary + "</div></html>");

        enterLeaderboardButton.setVisible(qualifiedForLeaderboard);
        revalidate();
        repaint();
    }

    private JPanel buildCard(AssetLoader assets,
                             Runnable onPlayAgain,
                             Runnable onShowLeaderboard,
                             Runnable onMainMenu) {
        JPanel card = UiControls.cardPanel(new GridBagLayout(), PixelTheme.BG_CARD, PixelTheme.BORDER_ACCENT);
        card.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 22, 40));

        JLabel heading = new JLabel("Runde beendet!", SwingConstants.CENTER);
        heading.setFont(PixelTheme.FONT_TITLE);
        heading.setForeground(PixelTheme.TEXT_DARK);

        reasonLabel.setFont(PixelTheme.FONT_SUBTITLE);
        reasonLabel.setForeground(PixelTheme.TEXT_DARK);

        scoreLabel.setFont(PixelTheme.font(40f));
        scoreLabel.setForeground(PixelTheme.ACCENT_BLUE);

        summaryLabel.setFont(PixelTheme.FONT_SUBTITLE);
        summaryLabel.setForeground(PixelTheme.TEXT_DARK);

        JButton playAgain = UiControls.sizedButton("Erneut spielen", 'E', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_PLAY, 20), 320, 44, onPlayAgain);
        JButton leaderboard = UiControls.sizedButton("Bestenliste", 'B', PixelTheme.ACCENT_BLUE,
                null, 320, 44, onShowLeaderboard);
        JButton mainMenu = UiControls.sizedButton("Hauptmenü", 'H', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_EXIT, 20), 320, 44, onMainMenu);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        UiControls.addRow(card, gbc, heading, 2, 4);
        UiControls.addRow(card, gbc, reasonLabel, 2, 4);
        UiControls.addRow(card, gbc, scoreLabel, 10, 6);
        UiControls.addRow(card, gbc, summaryLabel, 4, 14);

        gbc.fill = GridBagConstraints.NONE;
        UiControls.addRow(card, gbc, enterLeaderboardButton, 0, 10);
        UiControls.addRow(card, gbc, playAgain, 0, 10);
        UiControls.addRow(card, gbc, leaderboard, 0, 10);
        UiControls.addRow(card, gbc, mainMenu, 0, 0);
        return card;
    }
}
