package de.gatekeeper.ui;

import de.gatekeeper.ui.AssetLoader.ImageAsset;
import de.gatekeeper.ui.PixelTheme.PixelImagePanel;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Objects;

public final class MainMenuView extends JPanel {
    public MainMenuView(Runnable onNewGame, Runnable onRules, Runnable onSettings, Runnable onExit) {
        this(new AssetLoader(), onNewGame, onRules, onSettings, onExit);
    }

    public MainMenuView(AssetLoader assets,
                        Runnable onNewGame,
                        Runnable onRules,
                        Runnable onSettings,
                        Runnable onExit) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(onNewGame, "onNewGame");
        Objects.requireNonNull(onRules, "onRules");
        Objects.requireNonNull(onSettings, "onSettings");
        Objects.requireNonNull(onExit, "onExit");

        setBackground(PixelTheme.BG_DARK);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 28, 18, 28));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        PixelImagePanel banner = new PixelImagePanel(assets.load(ImageAsset.MENU_BANNER));
        banner.setPreferredSize(new Dimension(640, 156));
        top.add(banner, BorderLayout.CENTER);
        JLabel subtitle = new JLabel("DAS FAKE-TICKET-FOUL", SwingConstants.CENTER);
        subtitle.setFont(PixelTheme.FONT_SUBTITLE);
        subtitle.setForeground(PixelTheme.ACCENT_AMBER);
        top.add(subtitle, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JPanel showcase = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, PixelTheme.BORDER_ACCENT);
        JPanel sprites = new JPanel(new GridLayout(1, 4, 10, 0));
        sprites.setOpaque(false);
        for (ImageAsset fan : new ImageAsset[]{
                ImageAsset.FAN_CASUAL_01,
                ImageAsset.FAN_CASUAL_02,
                ImageAsset.FAN_SUPPORTER_03,
                ImageAsset.TECHNICIAN_SUSPICIOUS}) {
            sprites.add(new PixelImagePanel(assets.load(fan)));
        }
        showcase.add(sprites, BorderLayout.CENTER);
        JLabel tagline = new JLabel(
                "Prüfe Tickets, erkenne Fälschungen und sichere den Stadioneinlass!",
                SwingConstants.CENTER);
        tagline.setFont(PixelTheme.FONT_BODY);
        tagline.setForeground(PixelTheme.TEXT_MUTED);
        showcase.add(tagline, BorderLayout.SOUTH);
        add(showcase, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(2, 2, 12, 12));
        actions.setOpaque(false);
        actions.add(UiControls.button("Neues Spiel", 'N', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_PLAY, 24), onNewGame));
        actions.add(UiControls.button("Regeln", 'R', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_RULES, 24), onRules));
        actions.add(UiControls.button("Einstellungen", 'E', PixelTheme.BG_SURFACE,
                assets.loadIcon(ImageAsset.ICON_SETTINGS, 24), onSettings));
        actions.add(UiControls.button("Beenden", 'B', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_EXIT, 24), onExit));
        add(actions, BorderLayout.SOUTH);

        UiControls.bindEscape(this, "exit", onExit);
    }
}
