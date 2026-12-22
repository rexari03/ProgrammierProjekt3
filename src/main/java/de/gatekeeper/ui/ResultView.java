package de.gatekeeper.ui;

import de.gatekeeper.domain.RoundResult;
import de.gatekeeper.ui.AssetLoader.ImageAsset;
import de.gatekeeper.ui.UiControls.HeaderBar;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.Objects;

public final class ResultView extends JPanel {
    private final JLabel headerTitleLabel;
    private final JLabel reasonLabel = UiControls.label("", PixelTheme.FONT_SUBTITLE, PixelTheme.TEXT_DARK);
    private final JLabel scoreLabel = UiControls.label("", PixelTheme.font(40f), PixelTheme.ACCENT_BLUE);
    private final JLabel summaryLabel = UiControls.label("", PixelTheme.FONT_SUBTITLE, PixelTheme.TEXT_DARK);
    private final JButton enterLeaderboardButton;

    public ResultView(AssetLoader assets, Runnable onPlayAgain, Runnable onEnterLeaderboard,
                      Runnable onShowLeaderboard, Runnable onMainMenu) {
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
                ? "Keine Leben mehr übrig." : "Alle Tickets wurden bearbeitet.");
        scoreLabel.setText(result.totalScore() + " Punkte");

        String summary = "Richtig: " + result.correctDecisions()
                + " · Falsch: " + result.incorrectDecisions()
                + " · Leben: " + result.remainingLives()
                + (timedOutCases > 0 ? "<br>Zeit abgelaufen: " + timedOutCases : "");
        summaryLabel.setText("<html><div style='text-align:center;'>" + summary + "</div></html>");
        enterLeaderboardButton.setVisible(qualifiedForLeaderboard);
        revalidate();
        repaint();
    }

    private JPanel buildCard(AssetLoader assets, Runnable onPlayAgain,
                             Runnable onShowLeaderboard, Runnable onMainMenu) {
        JPanel card = UiControls.cardPanel(new GridBagLayout(), PixelTheme.BG_CARD, PixelTheme.BORDER_ACCENT, 22, 40);
        GridBagConstraints gbc = UiControls.columnGbc();
        UiControls.addRow(card, gbc, UiControls.label("Runde beendet!", PixelTheme.FONT_TITLE, PixelTheme.TEXT_DARK), 2, 4);
        UiControls.addRow(card, gbc, reasonLabel, 2, 4);
        UiControls.addRow(card, gbc, scoreLabel, 10, 6);
        UiControls.addRow(card, gbc, summaryLabel, 4, 14);

        gbc.fill = GridBagConstraints.NONE;
        UiControls.addRow(card, gbc, enterLeaderboardButton, 0, 10);
        UiControls.addRow(card, gbc, UiControls.sizedButton("Erneut spielen", 'E', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_PLAY, 20), 320, 44, onPlayAgain), 0, 10);
        UiControls.addRow(card, gbc, UiControls.sizedButton("Bestenliste", 'B', PixelTheme.ACCENT_BLUE,
                null, 320, 44, onShowLeaderboard), 0, 10);
        UiControls.addRow(card, gbc, UiControls.sizedButton("Hauptmenü", 'H', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_EXIT, 20), 320, 44, onMainMenu), 0, 0);
        return card;
    }
}
