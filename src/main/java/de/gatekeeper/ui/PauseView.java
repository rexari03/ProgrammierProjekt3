package de.gatekeeper.ui;

import de.gatekeeper.domain.GameStage;
import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Objects;

public final class PauseView extends JPanel {
    private static final Color DIMMED_BG = new Color(0x10, 0x18, 0x2F);
    private static final Color DIMMED_TEXT = new Color(0x64, 0x74, 0x8B);

    private final JLabel dimmedStageLabel = UiControls.label("", PixelTheme.FONT_HEADING, DIMMED_TEXT);
    private final JLabel dimmedTimeLabel;

    public PauseView(Runnable onResume, Runnable onBackToMenu, Runnable onRules) {
        this(new AssetLoader(), GameStage.OBERLIGA, onResume, onBackToMenu, onRules);
    }

    public PauseView(AssetLoader assets, Runnable onResume, Runnable onBackToMenu, Runnable onRules) {
        this(assets, GameStage.OBERLIGA, onResume, onBackToMenu, onRules);
    }

    public PauseView(AssetLoader assets, GameStage stage, Runnable onResume,
                     Runnable onBackToMenu, Runnable onRules) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(onResume, "onResume");
        Objects.requireNonNull(onBackToMenu, "onBackToMenu");
        Objects.requireNonNull(onRules, "onRules");

        UiControls.configureScreen(this, 12, 12, 16);
        this.dimmedTimeLabel = UiControls.label("", PixelTheme.FONT_HUD, DIMMED_TEXT);
        dimmedTimeLabel.setIcon(assets.loadIcon(ImageAsset.ICON_CLOCK, 18));
        dimmedTimeLabel.setIconTextGap(6);
        dimmedTimeLabel.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_MUTED, 4, 10));

        add(buildDimmedHeader(), BorderLayout.NORTH);
        add(UiControls.wrapCentered(buildPauseCard(assets, onResume, onBackToMenu, onRules)), BorderLayout.CENTER);
        add(buildDimmedBottomBar(assets), BorderLayout.SOUTH);

        setStage(stage);
        UiControls.bindEscape(this, "resume", onResume);
    }

    public void setStage(GameStage stage) {
        Objects.requireNonNull(stage, "stage");
        dimmedStageLabel.setText(stage.getDisplayName() + " - Runde 1/" + stage.getControlCaseCount());
        dimmedTimeLabel.setText(UiControls.formatTime(stage.getTimeLimitPerTicketSeconds()));
    }

    private JPanel buildDimmedHeader() {
        JPanel bar = UiControls.cardPanel(new BorderLayout(12, 0), DIMMED_BG, PixelTheme.BORDER_MUTED, 8, 12);
        JLabel brand = UiControls.label("GateKeeper", PixelTheme.FONT_HEADING, DIMMED_TEXT, SwingConstants.LEFT);
        brand.setBackground(PixelTheme.BG_DARK);
        brand.setOpaque(true);
        brand.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_MUTED, 4, 10));
        bar.add(brand, BorderLayout.WEST);
        bar.add(dimmedStageLabel, BorderLayout.CENTER);
        bar.add(dimmedTimeLabel, BorderLayout.EAST);
        return bar;
    }

    private static JPanel buildPauseCard(AssetLoader assets, Runnable onResume,
                                         Runnable onBackToMenu, Runnable onRules) {
        JPanel card = UiControls.cardPanel(new BorderLayout(0, 18), PixelTheme.BG_PANEL, PixelTheme.ACCENT_AMBER, 24, 34);
        card.setPreferredSize(new Dimension(380, 320));
        card.add(UiControls.label("Pause", PixelTheme.FONT_TITLE, PixelTheme.TEXT_LIGHT), BorderLayout.NORTH);

        JPanel buttons = UiControls.transparentPanel(new GridLayout(3, 1, 0, 12));
        buttons.add(UiControls.button("Fortsetzen", 'F', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_PLAY, 22), onResume));
        buttons.add(UiControls.button("Regeln", 'R', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_RULES, 22), onRules));
        buttons.add(UiControls.button("Zum Hauptmenü", 'H', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_EXIT, 22),
                "Die laufende Runde wird dabei beendet.", onBackToMenu));
        card.add(buttons, BorderLayout.CENTER);
        return card;
    }

    private static JPanel buildDimmedBottomBar(AssetLoader assets) {
        JPanel bar = UiControls.cardPanel(new BorderLayout(10, 0), DIMMED_BG, PixelTheme.BORDER_MUTED, 8, 12);
        bar.add(UiControls.label("Punkte: 0", PixelTheme.FONT_HUD, DIMMED_TEXT, SwingConstants.LEFT), BorderLayout.WEST);

        JPanel hearts = UiControls.transparentPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        ImageIcon emptyHeart = assets.loadIcon(ImageAsset.ICON_HEART_EMPTY, 26);
        for (int i = 0; i < GameStage.STARTING_LIVES; i++) {
            hearts.add(new JLabel(emptyHeart));
        }
        bar.add(hearts, BorderLayout.CENTER);

        JPanel controls = UiControls.transparentPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        for (String label : new String[]{"[Regeln]", "[Pause]", "[Ton]", "[Menü]"}) {
            controls.add(UiControls.label(label, PixelTheme.FONT_HUD, DIMMED_TEXT));
        }
        bar.add(controls, BorderLayout.EAST);
        return bar;
    }
}
