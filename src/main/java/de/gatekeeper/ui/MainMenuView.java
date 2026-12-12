package de.gatekeeper.ui;

import de.gatekeeper.ui.AssetLoader.ImageAsset;
import de.gatekeeper.ui.PixelTheme.PixelImagePanel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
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

    public MainMenuView(AssetLoader assets,
                        Runnable onNewGame,
                        Runnable onRules,
                        Runnable onSettings,
                        Runnable onExit) {
        this(assets, onNewGame, onRules, onSettings, null, onExit);
    }

    public MainMenuView(AssetLoader assets,
                        Runnable onNewGame,
                        Runnable onRules,
                        Runnable onSettings,
                        Runnable onLeaderboard,
                        Runnable onExit) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(onNewGame, "onNewGame");
        Objects.requireNonNull(onRules, "onRules");
        Objects.requireNonNull(onSettings, "onSettings");
        Objects.requireNonNull(onExit, "onExit");

        setBackground(PixelTheme.BG_DARK);
        setLayout(new BorderLayout(0, 18));
        setBorder(BorderFactory.createEmptyBorder(22, 36, 22, 36));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(assets, onNewGame, onRules, onSettings), BorderLayout.CENTER);
        add(buildFooter(assets, onLeaderboard, onExit), BorderLayout.SOUTH);

        UiControls.bindEscape(this, "exit", onExit);
    }

    private static JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);

        JLabel title = new JLabel("GateKeeper", SwingConstants.CENTER);
        title.setFont(PixelTheme.font(48f));
        title.setForeground(PixelTheme.TEXT_LIGHT);
        header.add(title, BorderLayout.CENTER);

        JLabel subtitle = new JLabel("Das Fake-Ticket-Foul", SwingConstants.CENTER);
        subtitle.setFont(PixelTheme.FONT_SUBTITLE);
        subtitle.setForeground(PixelTheme.ACCENT_AMBER);
        header.add(subtitle, BorderLayout.SOUTH);

        return header;
    }

    private static JPanel buildCenter(AssetLoader assets,
                                      Runnable onNewGame,
                                      Runnable onRules,
                                      Runnable onSettings) {
        JPanel center = new JPanel(new BorderLayout(0, 22));
        center.setOpaque(false);

        JPanel showcase = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, PixelTheme.BORDER_ACCENT);
        JPanel sprites = new JPanel(new GridLayout(1, SHOWCASE_SPRITES.length, 14, 0));
        sprites.setOpaque(false);
        sprites.setPreferredSize(new Dimension(640, 138));
        for (ImageAsset fan : SHOWCASE_SPRITES) {
            sprites.add(new PixelImagePanel(assets.load(fan)));
        }
        showcase.add(sprites, BorderLayout.CENTER);

        JLabel tagline = new JLabel(
                "Prüfe Tickets, erkenne Fälschungen und sichere den Stadioneinlass!",
                SwingConstants.CENTER);
        tagline.setFont(PixelTheme.FONT_BODY);
        tagline.setForeground(PixelTheme.TEXT_MUTED);
        showcase.add(tagline, BorderLayout.SOUTH);
        center.add(showcase, BorderLayout.CENTER);

        center.add(buildActionRow(assets, onNewGame, onRules, onSettings), BorderLayout.SOUTH);
        return center;
    }

    private static JPanel buildActionRow(AssetLoader assets,
                                         Runnable onNewGame,
                                         Runnable onRules,
                                         Runnable onSettings) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);

        JButton rulesButton = UiControls.button("Regeln", 'R', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_RULES, 24), onRules);
        rulesButton.setPreferredSize(new Dimension(210, 58));

        JButton newGameButton = UiControls.button("Neues Spiel", 'N', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_PLAY, 28), onNewGame);
        newGameButton.setFont(PixelTheme.font(28f));
        newGameButton.setPreferredSize(new Dimension(270, 74));

        JButton settingsButton = UiControls.button("Einstellungen", 'E', PixelTheme.BG_SURFACE,
                assets.loadIcon(ImageAsset.ICON_SETTINGS, 24), onSettings);
        settingsButton.setPreferredSize(new Dimension(210, 58));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(8, 0, 8, 16);
        row.add(rulesButton, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.3;
        gbc.insets = new Insets(0, 0, 0, 16);
        row.add(newGameButton, gbc);

        gbc.gridx = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(8, 0, 8, 0);
        row.add(settingsButton, gbc);

        return row;
    }

    private static JPanel buildFooter(AssetLoader assets, Runnable onLeaderboard, Runnable onExit) {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        footer.setOpaque(false);
        if (onLeaderboard != null) {
            JButton leaderboardButton = UiControls.button("Bestenliste", 'L', PixelTheme.ACCENT_BLUE,
                    null, onLeaderboard);
            leaderboardButton.setPreferredSize(new Dimension(210, 50));
            footer.add(leaderboardButton);
        }
        JButton exitButton = UiControls.button("Beenden", 'B', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_EXIT, 22), onExit);
        exitButton.setPreferredSize(new Dimension(210, 50));
        footer.add(exitButton);
        return footer;
    }
}
