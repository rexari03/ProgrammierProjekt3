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
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

        UiControls.configureScreen(this, 14, 20, 28);
        setLayout(new BorderLayout(14, 18));

        JPanel header = UiControls.transparentPanel(new BorderLayout(0, 4));
        header.add(UiControls.label("Stufenauswahl", PixelTheme.FONT_TITLE, PixelTheme.TEXT_LIGHT), BorderLayout.CENTER);
        header.add(UiControls.label("Jede Stufe bringt neue Schwierigkeiten und Mechaniken",
                PixelTheme.FONT_BODY, PixelTheme.TEXT_MUTED), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        GameStage[] stages = GameStage.values();
        JPanel grid = UiControls.transparentPanel(new GridLayout(1, stages.length, 14, 0));
        for (int i = 0; i < stages.length; i++) {
            grid.add(buildStageColumn(assets, stages[i], i + 1, onStageSelected));
        }
        add(grid, BorderLayout.CENTER);
        add(UiControls.backFooter(assets, onBack), BorderLayout.SOUTH);

        UiControls.bindEscape(this, "back", onBack);
    }

    private static JPanel buildStageColumn(AssetLoader assets, GameStage stage, int stageNumber,
                                           Consumer<GameStage> onSelect) {
        Color accent = difficultyColor(stage.getDifficulty());
        JPanel column = UiControls.transparentPanel(new BorderLayout(0, 12));
        column.add(UiControls.sizedButton("Stufe " + stageNumber, Character.forDigit(stageNumber, 10), accent,
                assets.loadIcon(ImageAsset.ICON_PLAY, 20), 200, 52, () -> onSelect.accept(stage)), BorderLayout.NORTH);

        JPanel card = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, accent);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onSelect.accept(stage);
            }
        });

        JPanel titles = UiControls.transparentPanel(new GridLayout(2, 1, 0, 2));
        titles.add(UiControls.label(stage.getDifficulty().getDisplayName(), PixelTheme.FONT_HEADING, PixelTheme.TEXT_LIGHT));
        titles.add(UiControls.label(stage.getDisplayName(), PixelTheme.FONT_SUBTITLE, accent));
        card.add(titles, BorderLayout.NORTH);

        PixelImagePanel stageImage = new PixelImagePanel(assets.loadStageBackground(stage));
        stageImage.setPreferredSize(new Dimension(220, 150));
        card.add(stageImage, BorderLayout.CENTER);

        JLabel description = UiControls.label(
                "<html><div style='text-align:center;'>" + stageDescriptionHtml(stage) + "</div></html>",
                PixelTheme.FONT_BODY, PixelTheme.TEXT_MUTED);
        description.setVerticalAlignment(SwingConstants.TOP);
        description.setPreferredSize(new Dimension(220, 76));
        description.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        card.add(description, BorderLayout.SOUTH);

        column.add(card, BorderLayout.CENTER);
        return column;
    }

    private static Color difficultyColor(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> PixelTheme.ACCENT_GREEN;
            case MEDIUM -> PixelTheme.ACCENT_AMBER;
            case HARD -> PixelTheme.ACCENT_RED;
        };
    }

    private static String stageDescriptionHtml(GameStage stage) {
        return switch (stage) {
            case OBERLIGA -> "Prüfe Eventnamen,<br>Datum und Barcode";
            case REGIONALLIGA -> "Achte zusätzlich auf<br>Absender und<br>verdächtige Links";
            case BUNDESLIGA -> "Erkenne raffinierte<br>Fälschungen und<br>Social Engineering";
        };
    }
}
