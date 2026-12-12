package de.gatekeeper.ui;

import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.LeaderboardEntry;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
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
    private static final int MAX_ROWS = 10;

    private final Map<GameStage, JButton> filterButtons = new EnumMap<>(GameStage.class);
    private final CardLayout contentCards = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentCards);
    private final DefaultTableModel tableModel = new DefaultTableModel(new Object[]{"Rang", "Name", "Punkte"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public LeaderboardView(AssetLoader assets, Consumer<GameStage> onStageSelected, Runnable onBack) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(onStageSelected, "onStageSelected");
        Objects.requireNonNull(onBack, "onBack");

        UiControls.configureScreen(this, 14, 16, 24);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(UiControls.mockupHeader("Bestenliste", null), BorderLayout.NORTH);
        top.add(buildFilterRow(onStageSelected), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JPanel card = UiControls.cardPanel(new BorderLayout(), PixelTheme.BG_CARD, PixelTheme.BORDER_ACCENT);
        contentPanel.setOpaque(false);
        contentPanel.add(buildTableScrollPane(), TABLE_CARD);

        JLabel emptyLabel = new JLabel("Noch keine Einträge für diese Spielstufe.", SwingConstants.CENTER);
        emptyLabel.setFont(PixelTheme.FONT_SUBTITLE);
        emptyLabel.setForeground(PixelTheme.TEXT_DARK);
        contentPanel.add(emptyLabel, EMPTY_CARD);

        card.add(contentPanel, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
        add(UiControls.backFooter(assets, onBack), BorderLayout.SOUTH);

        UiControls.bindEscape(this, "back", onBack);
    }

    public void showStage(GameStage stage, List<LeaderboardEntry> entries) {
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(entries, "entries");

        filterButtons.forEach((candidate, button) -> {
            boolean active = candidate == stage;
            button.setBackground(active ? PixelTheme.ACCENT_BLUE : PixelTheme.BG_SURFACE);
            button.setBorder(PixelTheme.pixelBorder(
                    PixelTheme.BORDER_DARK,
                    active ? PixelTheme.ACCENT_AMBER : PixelTheme.BORDER_MUTED,
                    8, 14));
        });

        tableModel.setRowCount(0);
        int limit = Math.min(MAX_ROWS, entries.size());
        for (int i = 0; i < limit; i++) {
            LeaderboardEntry entry = entries.get(i);
            tableModel.addRow(new Object[]{(i + 1) + ".", entry.name(), entry.score()});
        }
        contentCards.show(contentPanel, limit == 0 ? EMPTY_CARD : TABLE_CARD);
        revalidate();
        repaint();
    }

    private JPanel buildFilterRow(Consumer<GameStage> onStageSelected) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        row.setOpaque(false);
        for (GameStage candidate : GameStage.values()) {
            JButton button = UiControls.sizedButton(
                    candidate.getDisplayName(),
                    candidate.getDisplayName().charAt(0),
                    PixelTheme.BG_SURFACE,
                    null,
                    190, 44,
                    () -> onStageSelected.accept(candidate));
            filterButtons.put(candidate, button);
            row.add(button);
        }
        return row;
    }

    private JScrollPane buildTableScrollPane() {
        JTable table = new JTable(tableModel);
        table.setFont(PixelTheme.FONT_SUBTITLE);
        table.setRowHeight(34);
        table.setBackground(PixelTheme.BG_CARD);
        table.setForeground(PixelTheme.TEXT_DARK);
        table.setGridColor(PixelTheme.BG_CARD_ALT);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setRowSelectionAllowed(false);
        table.setFocusable(false);
        table.setFillsViewportHeight(true);

        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(0).setMaxWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(460);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setMaxWidth(180);

        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new CellRenderer(true));
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.setDefaultRenderer(Object.class, new CellRenderer(false));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setColumnHeaderView(table.getTableHeader());
        scroll.setBorder(BorderFactory.createLineBorder(PixelTheme.BORDER_DARK, 2));
        scroll.getViewport().setBackground(PixelTheme.BG_CARD);
        return scroll;
    }

    private static final class CellRenderer extends DefaultTableCellRenderer {
        private final boolean header;

        private CellRenderer(boolean header) {
            this.header = header;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(PixelTheme.FONT_SUBTITLE);
            setBackground(header ? PixelTheme.BG_PANEL
                    : (row % 2 == 0 ? PixelTheme.BG_CARD : PixelTheme.BG_CARD_ALT));
            setForeground(header ? PixelTheme.TEXT_LIGHT : PixelTheme.TEXT_DARK);
            setHorizontalAlignment(column == 1 ? LEFT : CENTER);
            setBorder(BorderFactory.createEmptyBorder(header ? 8 : 4, 12, header ? 8 : 4, 12));
            return this;
        }
    }
}
