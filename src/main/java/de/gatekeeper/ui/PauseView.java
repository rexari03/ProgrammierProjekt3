package de.gatekeeper.ui;

import de.gatekeeper.domain.GameStage;
import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.Objects;

public final class PauseView extends JPanel {
    private static final Color DIMMED_BG = new Color(0x10, 0x18, 0x2F);
    private static final Color DIMMED_TEXT = new Color(0x64, 0x74, 0x8B);

    private final JLabel dimmedStageLabel;
    private final JLabel dimmedTimeLabel;

    public PauseView(Runnable onResume, Runnable onBackToMenu, Runnable onRules) {
        this(new AssetLoader(), GameStage.OBERLIGA, onResume, onBackToMenu, onRules);
    }

    public PauseView(AssetLoader assets, Runnable onResume, Runnable onBackToMenu, Runnable onRules) {
        this(assets, GameStage.OBERLIGA, onResume, onBackToMenu, onRules);
    }

    public PauseView(AssetLoader assets,
                     GameStage stage,
                     Runnable onResume,
                     Runnable onBackToMenu,
                     Runnable onRules) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(onResume, "onResume");
        Objects.requireNonNull(onBackToMenu, "onBackToMenu");
        Objects.requireNonNull(onRules, "onRules");

        setBackground(PixelTheme.BG_DARK);
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        dimmedStageLabel = new JLabel("", SwingConstants.CENTER);
        dimmedTimeLabel = new JLabel("", assets.loadIcon(ImageAsset.ICON_CLOCK, 18), SwingConstants.CENTER);
        add(buildDimmedHeader(), BorderLayout.NORTH);
        add(buildPauseCard(assets, onResume, onBackToMenu, onRules), BorderLayout.CENTER);
        add(buildDimmedBottomBar(assets), BorderLayout.SOUTH);

        setStage(stage);
        UiControls.bindEscape(this, "resume", onResume);
    }

    public void setStage(GameStage stage) {
        Objects.requireNonNull(stage, "stage");
        dimmedStageLabel.setText(stage.getDisplayName() + " - Runde 1/" + stage.getControlCaseCount());
        dimmedTimeLabel.setText(String.format("Zeit: 00:%02d", stage.getTimeLimitPerTicketSeconds()));
    }

    private JPanel buildDimmedHeader() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(DIMMED_BG);
        bar.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_MUTED, 8, 12));

        JLabel brand = new JLabel("GateKeeper");
        brand.setFont(PixelTheme.FONT_HEADING);
        brand.setForeground(DIMMED_TEXT);
        brand.setBackground(PixelTheme.BG_DARK);
        brand.setOpaque(true);
        brand.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_MUTED, 4, 10));
        bar.add(brand, BorderLayout.WEST);

        dimmedStageLabel.setFont(PixelTheme.FONT_HEADING);
        dimmedStageLabel.setForeground(DIMMED_TEXT);
        bar.add(dimmedStageLabel, BorderLayout.CENTER);

        dimmedTimeLabel.setFont(PixelTheme.FONT_HUD);
        dimmedTimeLabel.setForeground(DIMMED_TEXT);
        dimmedTimeLabel.setIconTextGap(6);
        dimmedTimeLabel.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_MUTED, 4, 10));
        bar.add(dimmedTimeLabel, BorderLayout.EAST);
        return bar;
    }

    private static JPanel buildPauseCard(AssetLoader assets,
                                         Runnable onResume,
                                         Runnable onBackToMenu,
                                         Runnable onRules) {
        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);

        JPanel card = UiControls.cardPanel(new BorderLayout(0, 18), PixelTheme.BG_PANEL, PixelTheme.ACCENT_AMBER);
        card.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.ACCENT_AMBER, 24, 34));
        card.setPreferredSize(new Dimension(380, 320));

        JLabel heading = new JLabel("Pause", SwingConstants.CENTER);
        heading.setFont(PixelTheme.FONT_TITLE);
        heading.setForeground(PixelTheme.TEXT_LIGHT);
        card.add(heading, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(3, 1, 0, 12));
        buttons.setOpaque(false);
        buttons.add(UiControls.button("Fortsetzen", 'F', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_PLAY, 22), onResume));
        buttons.add(UiControls.button("Regeln", 'R', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_RULES, 22), onRules));
        buttons.add(UiControls.button("Zum Hauptmenü", 'H', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_EXIT, 22),
                "Die laufende Runde wird dabei beendet.", onBackToMenu));
        card.add(buttons, BorderLayout.CENTER);

        centerWrap.add(card);
        return centerWrap;
    }

    private static JPanel buildDimmedBottomBar(AssetLoader assets) {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(DIMMED_BG);
        bar.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_MUTED, 8, 12));

        JLabel score = new JLabel("Punkte: 0");
        score.setFont(PixelTheme.FONT_HUD);
        score.setForeground(DIMMED_TEXT);
        bar.add(score, BorderLayout.WEST);

        JPanel hearts = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        hearts.setOpaque(false);
        ImageIcon emptyHeart = assets.loadIcon(ImageAsset.ICON_HEART_EMPTY, 26);
        for (int i = 0; i < GameStage.STARTING_LIVES; i++) {
            hearts.add(new JLabel(emptyHeart));
        }
        bar.add(hearts, BorderLayout.CENTER);

        JPanel mutedControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        mutedControls.setOpaque(false);
        for (String label : new String[]{"[Regeln]", "[Pause]", "[Ton]", "[Menü]"}) {
            JLabel muted = new JLabel(label);
            muted.setFont(PixelTheme.FONT_HUD);
            muted.setForeground(DIMMED_TEXT);
            mutedControls.add(muted);
        }
        bar.add(mutedControls, BorderLayout.EAST);
        return bar;
    }
}
