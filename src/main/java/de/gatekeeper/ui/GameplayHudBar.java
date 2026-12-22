package de.gatekeeper.ui;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

final class GameplayHudBar extends JPanel {
    private final BooleanSupplier isSoundEnabled;
    private final ImageIcon fullHeart = Theme.icon("/images/ui/icon_heart_full.png", 26);
    private final ImageIcon emptyHeart = Theme.icon("/images/ui/icon_heart_empty.png", 26);
    private final JLabel scoreLabel = Theme.label("Punkte: 0", Theme.FONT_HUD, Theme.ACCENT_AMBER, SwingConstants.LEFT);
    private final List<JLabel> heartLabels = new ArrayList<>();
    private final JButton soundButton;

    GameplayHudBar(int maxLives, Runnable onRules, Runnable onPause,
                   Runnable onToggleSound, BooleanSupplier isSoundEnabled, Runnable onMenu) {
        this.isSoundEnabled = Objects.requireNonNull(isSoundEnabled, "isSoundEnabled");
        setLayout(new BorderLayout(10, 0));
        setBackground(Theme.BG_PANEL);
        setBorder(Theme.pixelBorder(Theme.BORDER_DARK, Theme.BORDER_MUTED, 8, 12));
        add(scoreLabel, BorderLayout.WEST);

        JPanel hearts = Theme.transparentPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        for (int i = 0; i < maxLives; i++) {
            JLabel heart = new JLabel(fullHeart);
            heartLabels.add(heart);
            hearts.add(heart);
        }
        add(hearts, BorderLayout.CENTER);

        JPanel actions = Theme.transparentPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.add(Theme.compactButton("Regeln", 'R', Theme.ACCENT_BLUE,
                Theme.icon("/images/ui/icon_rules.png", 18), null, onRules));
        actions.add(Theme.compactButton("Pause", 'P', Theme.ACCENT_AMBER,
                Theme.icon("/images/ui/icon_pause.png", 18), null, onPause));
        this.soundButton = Theme.compactButton("", 'T', Theme.BG_SURFACE, null, null, () -> {
            onToggleSound.run();
            syncSound();
        });
        syncSound();
        actions.add(soundButton);
        actions.add(Theme.compactButton("Menü", 'M', Theme.ACCENT_RED,
                Theme.icon("/images/ui/icon_exit.png", 18),
                "Zum Hauptmenü (beendet die laufende Runde)", onMenu));
        add(actions, BorderLayout.EAST);
    }

    void update(int score, int remainingLives) {
        scoreLabel.setText("Punkte: " + score);
        int clamped = Math.max(0, remainingLives);
        for (int i = 0; i < heartLabels.size(); i++) {
            heartLabels.get(i).setIcon(i < clamped ? fullHeart : emptyHeart);
        }
        syncSound();
    }

    void syncSound() {
        boolean enabled = isSoundEnabled.getAsBoolean();
        soundButton.setText(enabled ? "Ton: An" : "Ton: Aus");
        soundButton.setIcon(Theme.icon(enabled ? "/images/ui/icon_sound_on.png" : "/images/ui/icon_sound_off.png", 18));
    }
}
