package de.gatekeeper.ui;

import de.gatekeeper.ui.AssetLoader.ImageAsset;
import de.gatekeeper.ui.PixelTheme.PixelImagePanel;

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

public final class MainMenuView extends JPanel {
    private static final ImageAsset[] SHOWCASE_SPRITES = {
            ImageAsset.FAN_CASUAL_01,
            ImageAsset.FAN_JERSEY_04,
            ImageAsset.FAN_CAP_05,
            ImageAsset.FAN_BEANIE_07,
            ImageAsset.FAN_SENIOR_06,
            ImageAsset.TECHNICIAN_SUSPICIOUS
    };

    public MainMenuView(Runnable onNewGame, Runnable onRules, Runnable onSettings, Runnable onExit) {
        this(new AssetLoader(), onNewGame, onRules, onSettings, null, onExit);
    }

    public MainMenuView(AssetLoader assets, Runnable onNewGame, Runnable onRules,
                        Runnable onSettings, Runnable onExit) {
        this(assets, onNewGame, onRules, onSettings, null, onExit);
    }

    public MainMenuView(AssetLoader assets, Runnable onNewGame, Runnable onRules,
                        Runnable onSettings, Runnable onLeaderboard, Runnable onExit) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(onNewGame, "onNewGame");
        Objects.requireNonNull(onRules, "onRules");
        Objects.requireNonNull(onSettings, "onSettings");
        Objects.requireNonNull(onExit, "onExit");

        UiControls.configureScreen(this, 0, 22, 36);
        setLayout(new BorderLayout(0, 18));

        JPanel header = UiControls.transparentPanel(new BorderLayout(0, 4));
        header.add(UiControls.label("GateKeeper", PixelTheme.font(48f), PixelTheme.TEXT_LIGHT), BorderLayout.CENTER);
        header.add(UiControls.label("Das Fake-Ticket-Foul", PixelTheme.FONT_SUBTITLE, PixelTheme.ACCENT_AMBER),
                BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel center = UiControls.transparentPanel(new BorderLayout(0, 22));
        center.add(buildShowcase(assets), BorderLayout.CENTER);
        center.add(buildActionRow(assets, onNewGame, onRules, onSettings), BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
        add(buildFooter(assets, onLeaderboard, onExit), BorderLayout.SOUTH);

        UiControls.bindEscape(this, "exit", onExit);
    }

    private static JPanel buildShowcase(AssetLoader assets) {
        JPanel showcase = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, PixelTheme.BORDER_ACCENT);
        JPanel sprites = UiControls.transparentPanel(new GridLayout(1, SHOWCASE_SPRITES.length, 14, 0));
        sprites.setPreferredSize(new Dimension(640, 138));
        for (ImageAsset fan : SHOWCASE_SPRITES) {
            sprites.add(new PixelImagePanel(assets.load(fan)));
        }
        showcase.add(sprites, BorderLayout.CENTER);
        showcase.add(UiControls.label("Prüfe Tickets, erkenne Fälschungen und sichere den Stadioneinlass!",
                PixelTheme.FONT_BODY, PixelTheme.TEXT_MUTED), BorderLayout.SOUTH);
        return showcase;
    }

    private static JPanel buildActionRow(AssetLoader assets, Runnable onNewGame,
                                         Runnable onRules, Runnable onSettings) {
        JPanel row = UiControls.transparentPanel(new GridBagLayout());
        JButton rules = UiControls.sizedButton("Regeln", 'R', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_RULES, 24), 210, 58, onRules);
        JButton newGame = UiControls.sizedButton("Neues Spiel", 'N', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_PLAY, 28), 270, 74, onNewGame);
        newGame.setFont(PixelTheme.font(28f));
        JButton settings = UiControls.sizedButton("Einstellungen", 'E', PixelTheme.BG_SURFACE,
                assets.loadIcon(ImageAsset.ICON_SETTINGS, 24), 210, 58, onSettings);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(8, 0, 8, 16);
        row.add(rules, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.3;
        gbc.insets = new Insets(0, 0, 0, 16);
        row.add(newGame, gbc);

        gbc.gridx = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(8, 0, 8, 0);
        row.add(settings, gbc);
        return row;
    }

    private static JPanel buildFooter(AssetLoader assets, Runnable onLeaderboard, Runnable onExit) {
        JPanel footer = UiControls.transparentPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        if (onLeaderboard != null) {
            footer.add(UiControls.sizedButton("Bestenliste", 'L', PixelTheme.ACCENT_BLUE,
                    null, 210, 50, onLeaderboard));
        }
        footer.add(UiControls.sizedButton("Beenden", 'B', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_EXIT, 22), 210, 50, onExit));
        return footer;
    }
}
