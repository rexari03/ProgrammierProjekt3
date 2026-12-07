package de.gatekeeper.ui;

import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.Objects;

public final class PauseView extends JPanel {
    public PauseView(Runnable onResume, Runnable onBackToMenu, Runnable onRules) {
        this(new AssetLoader(), onResume, onBackToMenu, onRules);
    }

    public PauseView(AssetLoader assets, Runnable onResume, Runnable onBackToMenu, Runnable onRules) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(onResume, "onResume");
        Objects.requireNonNull(onBackToMenu, "onBackToMenu");
        Objects.requireNonNull(onRules, "onRules");

        setBackground(PixelTheme.BG_DARK);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        add(UiControls.headerBar("RUNDE PAUSIERT", assets.loadIcon(ImageAsset.ICON_PAUSE, 28)),
                BorderLayout.NORTH);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        JPanel card = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, PixelTheme.ACCENT_AMBER);
        JLabel iconLabel = new JLabel(assets.loadIcon(ImageAsset.ICON_PAUSE, 56), SwingConstants.CENTER);
        JLabel info = new JLabel("Der Ticket-Timer ist angehalten.", SwingConstants.CENTER);
        info.setFont(PixelTheme.FONT_SUBTITLE);
        info.setForeground(PixelTheme.TEXT_LIGHT);
        card.add(iconLabel, BorderLayout.CENTER);
        card.add(info, BorderLayout.SOUTH);
        centerWrap.add(card);
        add(centerWrap, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 3, 12, 0));
        actions.setOpaque(false);
        actions.add(UiControls.button("Fortsetzen", 'F', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_PLAY, 22), onResume));
        actions.add(UiControls.button("Regeln", 'R', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_RULES, 22), onRules));
        actions.add(UiControls.button("Zum Hauptmenü", 'H', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_EXIT, 22),
                "Die laufende Runde wird dabei beendet.", onBackToMenu));
        add(actions, BorderLayout.SOUTH);

        UiControls.bindEscape(this, "resume", onResume);
    }
}
