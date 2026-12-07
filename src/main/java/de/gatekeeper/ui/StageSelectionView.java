package de.gatekeeper.ui;

import de.gatekeeper.domain.Difficulty;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.ui.AssetLoader.ImageAsset;
import de.gatekeeper.ui.PixelTheme.PixelImagePanel;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.Objects;
import java.util.function.Consumer;

public final class StageSelectionView extends JPanel {
    public StageSelectionView(Consumer<GameStage> onStageSelected, Runnable onBack) {
        this(new AssetLoader(), onStageSelected, onBack);
    }

    public StageSelectionView(AssetLoader assets, Consumer<GameStage> onStageSelected, Runnable onBack) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(onStageSelected, "onStageSelected");
        Objects.requireNonNull(onBack, "onBack");

        setBackground(PixelTheme.BG_DARK);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        add(UiControls.headerBar("SPIELSTUFE AUSWÄHLEN", assets.loadIcon(ImageAsset.ICON_PLAY, 28)),
                BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, GameStage.values().length, 14, 0));
        grid.setOpaque(false);
        for (GameStage stage : GameStage.values()) {
            grid.add(buildStageCard(assets, stage, onStageSelected));
        }
        add(grid, BorderLayout.CENTER);
        add(UiControls.button("Zurück", 'Z', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_EXIT, 24), onBack), BorderLayout.SOUTH);

        UiControls.bindEscape(this, "back", onBack);
    }

    private static JPanel buildStageCard(AssetLoader assets, GameStage stage, Consumer<GameStage> onSelect) {
        Color accent = difficultyColor(stage.getDifficulty());
        JPanel card = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, accent);

        JLabel badge = new JLabel(difficultyLabel(stage.getDifficulty()), SwingConstants.CENTER);
        badge.setFont(PixelTheme.FONT_HUD);
        badge.setOpaque(true);
        badge.setBackground(accent);
        badge.setForeground(PixelTheme.TEXT_LIGHT);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        card.add(badge, BorderLayout.NORTH);

        card.add(new PixelImagePanel(assets.loadStageBackground(stage)), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(0, 8));
        footer.setOpaque(false);
        String extra = stage.supportsTerminalDisruption() ? "<br>inkl. USB &amp; Terminal-Alarm" : "";
        JLabel info = new JLabel(String.format(
                "<html><center>%d Kontrollfälle<br>%ds pro Ticket%s</center></html>",
                stage.getControlCaseCount(), stage.getTimeLimitPerTicketSeconds(), extra),
                SwingConstants.CENTER);
        info.setFont(PixelTheme.FONT_BODY);
        info.setForeground(PixelTheme.TEXT_MUTED);
        footer.add(info, BorderLayout.NORTH);
        footer.add(UiControls.button(stage.getDisplayName(), stage.getDisplayName().charAt(0), accent,
                assets.loadIcon(ImageAsset.ICON_PLAY, 20), () -> onSelect.accept(stage)),
                BorderLayout.SOUTH);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private static Color difficultyColor(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> PixelTheme.ACCENT_GREEN;
            case MEDIUM -> PixelTheme.ACCENT_AMBER;
            case HARD -> PixelTheme.ACCENT_RED;
        };
    }

    private static String difficultyLabel(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> "EINFACH";
            case MEDIUM -> "MITTEL";
            case HARD -> "SCHWER";
        };
    }
}
