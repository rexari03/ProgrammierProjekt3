package de.gatekeeper.ui;

import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Gemeinsame HUD-Leiste für Punkte, Leben und Spielsteuerung in Spiel- und Feedback-Ansicht.
 */
final class GameplayHudBar extends JPanel {
    private final AssetLoader assets;
    private final BooleanSupplier isSoundEnabled;
    private final ImageIcon fullHeartIcon;
    private final ImageIcon emptyHeartIcon;
    private final JLabel scoreLabel = new JLabel("Punkte: 0");
    private final List<JLabel> heartLabels = new ArrayList<>();
    private final JButton soundButton;

    GameplayHudBar(AssetLoader assets,
                   int maxLives,
                   Runnable onRules,
                   Runnable onPause,
                   Runnable onToggleSound,
                   BooleanSupplier isSoundEnabled,
                   Runnable onMenu) {
        this.assets = Objects.requireNonNull(assets, "assets");
        this.isSoundEnabled = Objects.requireNonNull(isSoundEnabled, "isSoundEnabled");
        this.fullHeartIcon = assets.loadIcon(ImageAsset.ICON_HEART_FULL, 26);
        this.emptyHeartIcon = assets.loadIcon(ImageAsset.ICON_HEART_EMPTY, 26);

        setLayout(new BorderLayout(10, 0));
        setBackground(PixelTheme.BG_PANEL);
        setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_MUTED, 8, 12));

        scoreLabel.setFont(PixelTheme.FONT_HUD);
        scoreLabel.setForeground(PixelTheme.ACCENT_AMBER);
        add(scoreLabel, BorderLayout.WEST);

        JPanel hearts = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        hearts.setOpaque(false);
        for (int i = 0; i < maxLives; i++) {
            JLabel heart = new JLabel(fullHeartIcon);
            heartLabels.add(heart);
            hearts.add(heart);
        }
        add(hearts, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        actions.add(UiControls.compactButton("Regeln", 'R', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_RULES, 18), null, PixelTheme.BORDER_ACCENT, onRules));
        actions.add(UiControls.compactButton("Pause", 'P', PixelTheme.ACCENT_AMBER,
                assets.loadIcon(ImageAsset.ICON_PAUSE, 18), null, PixelTheme.BORDER_ACCENT, onPause));

        this.soundButton = UiControls.compactButton("", 'T', PixelTheme.BG_SURFACE,
                null, null, PixelTheme.BORDER_ACCENT, () -> {
                    onToggleSound.run();
                    syncSound();
                });
        syncSound();
        actions.add(soundButton);

        actions.add(UiControls.compactButton("Menü", 'M', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_EXIT, 18),
                "Zum Hauptmenü (beendet die laufende Runde)", PixelTheme.BORDER_ACCENT, onMenu));
        add(actions, BorderLayout.EAST);
    }

    void update(int score, int remainingLives) {
        scoreLabel.setText("Punkte: " + score);
        int clampedLives = Math.max(0, remainingLives);
        for (int i = 0; i < heartLabels.size(); i++) {
            heartLabels.get(i).setIcon(i < clampedLives ? fullHeartIcon : emptyHeartIcon);
        }
        syncSound();
    }

    void syncSound() {
        boolean enabled = isSoundEnabled.getAsBoolean();
        soundButton.setText(enabled ? "Ton: An" : "Ton: Aus");
        soundButton.setIcon(assets.loadIcon(
                enabled ? ImageAsset.ICON_SOUND_ON : ImageAsset.ICON_SOUND_OFF, 18));
    }
}
