package de.gatekeeper.ui;

import de.gatekeeper.ui.Theme.PixelImagePanel;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class MainMenuView extends JPanel {
    private static final String[] SHOWCASE_SPRITES = {
            "/images/fans/fan_casual_01.png",
            "/images/fans/fan_jersey_04.png",
            "/images/fans/fan_cap_05.png",
            "/images/fans/fan_beanie_07.png",
            "/images/fans/fan_senior_06.png",
            "/images/fans/technician_suspicious.png"
    };

    private final BooleanSupplier isSoundEnabled;
    private final JButton soundButton;

    public MainMenuView(Runnable onNewGame, Runnable onRules, BooleanSupplier isSoundEnabled,
                        Runnable onToggleSound, Runnable onLeaderboard, Runnable onExit) {
        this.isSoundEnabled = Objects.requireNonNull(isSoundEnabled, "isSoundEnabled");
        Theme.configureScreen(this, 0, 22, 36);
        setLayout(new BorderLayout(0, 18));

        JPanel header = Theme.transparentPanel(new BorderLayout(0, 4));
        header.add(Theme.label("GateKeeper", Theme.font(48f), Theme.TEXT_LIGHT), BorderLayout.CENTER);
        header.add(Theme.label("Das Fake-Ticket-Foul", Theme.FONT_SUBTITLE, Theme.ACCENT_AMBER), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel showcase = Theme.cardPanel(new BorderLayout(0, 10), Theme.BG_PANEL, Theme.BORDER_ACCENT);
        JPanel sprites = Theme.transparentPanel(new GridLayout(1, SHOWCASE_SPRITES.length, 14, 0));
        sprites.setPreferredSize(new Dimension(640, 138));
        for (String path : SHOWCASE_SPRITES) {
            sprites.add(new PixelImagePanel(Theme.loadImage(path)));
        }
        showcase.add(sprites, BorderLayout.CENTER);
        showcase.add(Theme.label("Prüfe Tickets, erkenne Fälschungen und sichere den Stadioneinlass!",
                Theme.FONT_BODY, Theme.TEXT_MUTED), BorderLayout.SOUTH);

        this.soundButton = Theme.sizedButton("", 'T', Theme.BG_SURFACE, null, 210, 58, () -> {
            onToggleSound.run();
            syncSound();
        });
        syncSound();

        JPanel center = Theme.transparentPanel(new BorderLayout(0, 22));
        center.add(showcase, BorderLayout.CENTER);
        center.add(buildActionRow(onNewGame, onRules), BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        JPanel footer = Theme.transparentPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        footer.add(Theme.sizedButton("Bestenliste", 'L', Theme.ACCENT_BLUE, null, 210, 50, onLeaderboard));
        footer.add(Theme.sizedButton("Beenden", 'B', Theme.ACCENT_RED,
                Theme.icon("/images/ui/icon_exit.png", 22), 210, 50, onExit));
        add(footer, BorderLayout.SOUTH);

        Theme.bindEscape(this, "exit", onExit);
    }

    public void syncSound() {
        boolean enabled = isSoundEnabled.getAsBoolean();
        soundButton.setText(enabled ? "Ton: An" : "Ton: Aus");
        soundButton.setIcon(Theme.icon(enabled ? "/images/ui/icon_sound_on.png" : "/images/ui/icon_sound_off.png", 24));
    }

    private JPanel buildActionRow(Runnable onNewGame, Runnable onRules) {
        JPanel row = Theme.transparentPanel(new GridBagLayout());
        JButton rules = Theme.sizedButton("Regeln", 'R', Theme.ACCENT_BLUE,
                Theme.icon("/images/ui/icon_rules.png", 24), 210, 58, onRules);
        JButton newGame = Theme.sizedButton("Neues Spiel", 'N', Theme.ACCENT_GREEN,
                Theme.icon("/images/ui/icon_play.png", 28), 270, 74, onNewGame);
        newGame.setFont(Theme.font(28f));

        row.add(rules, Theme.gbc(0, 0, 1.0, GridBagConstraints.HORIZONTAL, new Insets(8, 0, 8, 16)));
        row.add(newGame, Theme.gbc(1, 0, 1.3, GridBagConstraints.HORIZONTAL, new Insets(0, 0, 0, 16)));
        row.add(soundButton, Theme.gbc(2, 0, 1.0, GridBagConstraints.HORIZONTAL, new Insets(8, 0, 8, 0)));
        return row;
    }
}
