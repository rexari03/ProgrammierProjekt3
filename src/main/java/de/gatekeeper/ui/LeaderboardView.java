package de.gatekeeper.ui;

import de.gatekeeper.logic.GameStage;
import de.gatekeeper.logic.Leaderboard;
import de.gatekeeper.logic.Leaderboard.Entry;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public final class LeaderboardView extends JPanel {
    private static final String TABLE_CARD = "table";
    private static final String EMPTY_CARD = "empty";

    private final Map<GameStage, JButton> filterButtons = new EnumMap<>(GameStage.class);
    private final CardLayout contentCards = new CardLayout();
    private final JPanel contentPanel = Theme.transparentPanel(contentCards);
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{"Rang", "Name", "Punkte"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };

    public LeaderboardView(Consumer<GameStage> onStageSelected, Runnable onBack) {
        Theme.configureScreen(this, 14, 16, 24);
        JPanel top = Theme.transparentPanel(new BorderLayout(0, 12));
        top.add(Theme.header("Bestenliste", null).panel(), BorderLayout.NORTH);
        JPanel filterRow = Theme.transparentPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        for (GameStage candidate : GameStage.values()) {
            JButton button = Theme.sizedButton(candidate.displayName(), candidate.displayName().charAt(0),
                    Theme.BG_SURFACE, null, 190, 44, () -> onStageSelected.accept(candidate));
            filterButtons.put(candidate, button);
            filterRow.add(button);
        }
        top.add(filterRow, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JPanel card = Theme.cardPanel(new BorderLayout(), Theme.BG_CARD, Theme.BORDER_ACCENT);
        contentPanel.add(buildTableScrollPane(), TABLE_CARD);
        contentPanel.add(Theme.label("Noch keine Einträge für diese Spielstufe.",
                Theme.FONT_SUBTITLE, Theme.TEXT_DARK), EMPTY_CARD);
        card.add(contentPanel, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
        add(Theme.backFooter(onBack), BorderLayout.SOUTH);
        Theme.bindEscape(this, "back", onBack);
    }

    public void showStage(GameStage stage, List<Entry> entries) {
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(entries, "entries");
        filterButtons.forEach((candidate, button) -> {
            boolean active = candidate == stage;
            button.setBackground(active ? Theme.ACCENT_BLUE : Theme.BG_SURFACE);
            button.setBorder(Theme.pixelBorder(Theme.BORDER_DARK,
                    active ? Theme.ACCENT_AMBER : Theme.BORDER_MUTED, 8, 14));
        });
        tableModel.setRowCount(0);
        int limit = Math.min(Leaderboard.MAX_ENTRIES, entries.size());
        for (int i = 0; i < limit; i++) {
            Entry entry = entries.get(i);
            tableModel.addRow(new Object[]{(i + 1) + ".", entry.name(), entry.score()});
        }
        contentCards.show(contentPanel, limit == 0 ? EMPTY_CARD : TABLE_CARD);
        revalidate();
        repaint();
    }

    private JScrollPane buildTableScrollPane() {
        JTable table = new JTable(tableModel);
        table.setFont(Theme.FONT_SUBTITLE);
        table.setRowHeight(34);
        table.setBackground(Theme.BG_CARD);
        table.setForeground(Theme.TEXT_DARK);
        table.setGridColor(Theme.BG_CARD_ALT);
        table.setShowVerticalLines(false);
        table.setRowSelectionAllowed(false);
        table.setFocusable(false);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(0).setMaxWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(460);
        table.getColumnModel().getColumn(2).setMaxWidth(180);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(cellRenderer(true));
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.setDefaultRenderer(Object.class, cellRenderer(false));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader());
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_DARK, 2));
        scroll.getViewport().setBackground(Theme.BG_CARD);
        return scroll;
    }

    private static DefaultTableCellRenderer cellRenderer(boolean header) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setFont(Theme.FONT_SUBTITLE);
                setBackground(header ? Theme.BG_PANEL : (row % 2 == 0 ? Theme.BG_CARD : Theme.BG_CARD_ALT));
                setForeground(header ? Theme.TEXT_LIGHT : Theme.TEXT_DARK);
                setHorizontalAlignment(column == 1 ? LEFT : CENTER);
                setBorder(BorderFactory.createEmptyBorder(header ? 8 : 4, 12, header ? 8 : 4, 12));
                return this;
            }
        };
    }
}
