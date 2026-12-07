package de.gatekeeper.ui;

import de.gatekeeper.domain.Difficulty;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.ui.AssetLoader.ImageAsset;
import de.gatekeeper.ui.PixelTheme.PixelImagePanel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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

        setBackground(PixelTheme.BG_DARK);
        setLayout(new BorderLayout(14, 18));
        setBorder(BorderFactory.createEmptyBorder(20, 28, 18, 28));

        add(buildHeader(), BorderLayout.NORTH);

        GameStage[] stages = GameStage.values();
        JPanel grid = new JPanel(new GridLayout(1, stages.length, 14, 0));
        grid.setOpaque(false);
        for (int i = 0; i < stages.length; i++) {
            grid.add(buildStageColumn(assets, stages[i], i + 1, onStageSelected));
        }
        add(grid, BorderLayout.CENTER);
        add(UiControls.backFooter(assets, onBack), BorderLayout.SOUTH);

        UiControls.bindEscape(this, "back", onBack);
    }

    private static JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);

        JLabel title = new JLabel("Stufenauswahl", SwingConstants.CENTER);
        title.setFont(PixelTheme.FONT_TITLE);
        title.setForeground(PixelTheme.TEXT_LIGHT);
        header.add(title, BorderLayout.CENTER);

        JLabel subline = new JLabel(
                "Jede Stufe bringt neue Schwierigkeiten und Mechaniken",
                SwingConstants.CENTER);
        subline.setFont(PixelTheme.FONT_BODY);
        subline.setForeground(PixelTheme.TEXT_MUTED);
        header.add(subline, BorderLayout.SOUTH);

        return header;
    }

    private static JPanel buildStageColumn(AssetLoader assets,
                                           GameStage stage,
                                           int stageNumber,
                                           Consumer<GameStage> onSelect) {
        Color accent = difficultyColor(stage.getDifficulty());
        JPanel column = new JPanel(new BorderLayout(0, 12));
        column.setOpaque(false);

        JButton stageButton = UiControls.button(
                "Stufe " + stageNumber,
                Character.forDigit(stageNumber, 10),
                accent,
                assets.loadIcon(ImageAsset.ICON_PLAY, 20),
                () -> onSelect.accept(stage));
        stageButton.setPreferredSize(new Dimension(200, 52));
        column.add(stageButton, BorderLayout.NORTH);

        JPanel card = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, accent);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onSelect.accept(stage);
            }
        });

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);

        JLabel difficulty = new JLabel(difficultyLabel(stage.getDifficulty()), SwingConstants.CENTER);
        difficulty.setFont(PixelTheme.FONT_HEADING);
        difficulty.setForeground(PixelTheme.TEXT_LIGHT);
        titles.add(difficulty);

        JLabel league = new JLabel(stage.getDisplayName(), SwingConstants.CENTER);
        league.setFont(PixelTheme.FONT_SUBTITLE);
        league.setForeground(accent);
        titles.add(league);
        card.add(titles, BorderLayout.NORTH);

        PixelImagePanel stageImage = new PixelImagePanel(assets.loadStageBackground(stage));
        stageImage.setPreferredSize(new Dimension(220, 150));
        card.add(stageImage, BorderLayout.CENTER);

        JLabel description = new JLabel(
                "<html><div style='text-align:center;'>" + stageDescriptionHtml(stage) + "</div></html>",
                SwingConstants.CENTER);
        description.setVerticalAlignment(SwingConstants.TOP);
        description.setFont(PixelTheme.FONT_BODY);
        description.setForeground(PixelTheme.TEXT_MUTED);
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

    private static String difficultyLabel(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> "Einfach";
            case MEDIUM -> "Mittel";
            case HARD -> "Schwer";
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
