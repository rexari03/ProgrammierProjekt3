package de.gatekeeper.ui;

import de.gatekeeper.logic.GameStage;
import de.gatekeeper.ui.Theme.PixelImagePanel;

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
import java.util.function.Consumer;

public final class StageSelectionView extends JPanel {
    public StageSelectionView(Consumer<GameStage> onStageSelected, Runnable onBack) {
        Theme.configureScreen(this, 14, 20, 28);
        setLayout(new BorderLayout(14, 18));

        JPanel header = Theme.transparentPanel(new BorderLayout(0, 4));
        header.add(Theme.label("Stufenauswahl", Theme.FONT_TITLE, Theme.TEXT_LIGHT), BorderLayout.CENTER);
        header.add(Theme.label("Jede Stufe bringt neue Schwierigkeiten und Mechaniken",
                Theme.FONT_BODY, Theme.TEXT_MUTED), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        GameStage[] stages = GameStage.values();
        JPanel grid = Theme.transparentPanel(new GridLayout(1, stages.length, 14, 0));
        for (int i = 0; i < stages.length; i++) {
            grid.add(buildStageColumn(stages[i], i + 1, onStageSelected));
        }
        add(grid, BorderLayout.CENTER);
        add(Theme.backFooter(onBack), BorderLayout.SOUTH);
        Theme.bindEscape(this, "back", onBack);
    }

    private static JPanel buildStageColumn(GameStage stage, int stageNumber, Consumer<GameStage> onSelect) {
        Color accent = switch (stage) {
            case OBERLIGA -> Theme.ACCENT_GREEN;
            case REGIONALLIGA -> Theme.ACCENT_AMBER;
            case BUNDESLIGA -> Theme.ACCENT_RED;
        };
        JPanel column = Theme.transparentPanel(new BorderLayout(0, 12));
        column.add(Theme.sizedButton("Stufe " + stageNumber, Character.forDigit(stageNumber, 10), accent,
                Theme.icon("/images/ui/icon_play.png", 20), 200, 52, () -> onSelect.accept(stage)),
                BorderLayout.NORTH);

        JPanel card = Theme.cardPanel(new BorderLayout(0, 10), Theme.BG_PANEL, accent);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { onSelect.accept(stage); }
        });

        JPanel titles = Theme.transparentPanel(new GridLayout(2, 1, 0, 2));
        titles.add(Theme.label(stage.difficultyLabel(), Theme.FONT_HEADING, Theme.TEXT_LIGHT));
        titles.add(Theme.label(stage.displayName(), Theme.FONT_SUBTITLE, accent));
        card.add(titles, BorderLayout.NORTH);

        PixelImagePanel stageImage = new PixelImagePanel(Theme.stageBackground(stage));
        stageImage.setPreferredSize(new Dimension(220, 150));
        card.add(stageImage, BorderLayout.CENTER);

        String desc = switch (stage) {
            case OBERLIGA -> "Prüfe Eventnamen,<br>Datum und Barcode";
            case REGIONALLIGA -> "Achte zusätzlich auf<br>Absender und<br>verdächtige Links";
            case BUNDESLIGA -> "Erkenne raffinierte<br>Fälschungen und<br>Social Engineering";
        };
        JLabel description = Theme.label("<html><div style='text-align:center;'>" + desc + "</div></html>",
                Theme.FONT_BODY, Theme.TEXT_MUTED);
        description.setVerticalAlignment(SwingConstants.TOP);
        description.setPreferredSize(new Dimension(220, 76));
        description.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        card.add(description, BorderLayout.SOUTH);

        column.add(card, BorderLayout.CENTER);
        return column;
    }
}
