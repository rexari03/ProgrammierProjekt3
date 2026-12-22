package de.gatekeeper.ui;

import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.util.Objects;

/**
 * Hilfsmethoden und Factory-Methoden für konsistent gestylte Swing-Controls und Pixel-Panels.
 */
final class UiControls {
    record HeaderBar(JPanel panel, JLabel title) {
    }

    private UiControls() {
    }

    static void configureScreen(JPanel panel, int gap, int padY, int padX) {
        panel.setBackground(PixelTheme.BG_DARK);
        panel.setLayout(new BorderLayout(gap, gap));
        panel.setBorder(BorderFactory.createEmptyBorder(padY, padX, padY, padX));
    }

    static JLabel label(String text, Font font, Color color) {
        return label(text, font, color, SwingConstants.CENTER);
    }

    static JLabel label(String text, Font font, Color color, int align) {
        JLabel label = new JLabel(text, align);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    static String htmlBlock(String plainText, int widthPx, boolean centered) {
        String style = (centered ? "text-align:center; " : "")
                + (widthPx > 0 ? "width:" + widthPx + "px;" : "");
        return "<html><div style='" + style + "'>" + escapeHtml(plainText) + "</div></html>";
    }

    static JPanel transparentPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JPanel cardPanel(LayoutManager layout, Color bg, Color accentBorder) {
        return cardPanel(layout, bg, accentBorder, 12, 14);
    }

    static JPanel cardPanel(LayoutManager layout, Color bg, Color accentBorder, int padY, int padX) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(bg);
        panel.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, accentBorder, padY, padX));
        return panel;
    }

    static JButton button(String label, char mnemonic, Color bg, ImageIcon icon, Runnable action) {
        return button(label, mnemonic, bg, icon, null, action);
    }

    static JButton sizedButton(String label, char mnemonic, Color bg, ImageIcon icon,
                               int width, int height, Runnable action) {
        JButton button = button(label, mnemonic, bg, icon, action);
        button.setPreferredSize(new Dimension(width, height));
        return button;
    }

    static JButton compactButton(String label, char mnemonic, Color bg, ImageIcon icon,
                                 String tooltip, Color borderAccent, Runnable action) {
        JButton button = button(label, mnemonic, bg, icon, tooltip, action);
        button.setIconTextGap(6);
        button.setFocusPainted(true);
        button.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, borderAccent, 6, 10));
        return button;
    }

    static JButton button(String label, char mnemonic, Color bg, ImageIcon icon, String tooltip, Runnable action) {
        JButton button = new JButton(label, icon);
        button.setMnemonic(mnemonic);
        if (tooltip != null) {
            button.setToolTipText(tooltip);
        }
        if (action != null) {
            button.addActionListener(event -> action.run());
        }
        PixelTheme.styleButton(button, bg, PixelTheme.TEXT_LIGHT);
        return button;
    }

    static JPanel mockupHeader(String centerTitle, JComponent rightComponent) {
        return mockupHeaderWithTitle(centerTitle, rightComponent).panel();
    }

    static HeaderBar mockupHeaderWithTitle(String centerTitle, JComponent rightComponent) {
        JPanel bar = cardPanel(new BorderLayout(12, 0), PixelTheme.BG_PANEL, PixelTheme.BORDER_ACCENT, 8, 12);

        JLabel badge = label("GateKeeper", PixelTheme.FONT_HEADING, PixelTheme.TEXT_LIGHT, SwingConstants.LEFT);
        badge.setBackground(PixelTheme.BG_SURFACE);
        badge.setOpaque(true);
        badge.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 4, 10));
        bar.add(badge, BorderLayout.WEST);

        JLabel title = label(centerTitle == null ? "" : centerTitle, PixelTheme.FONT_HEADING, PixelTheme.TEXT_LIGHT);
        bar.add(title, BorderLayout.CENTER);
        if (rightComponent != null) {
            bar.add(rightComponent, BorderLayout.EAST);
        }
        return new HeaderBar(bar, title);
    }

    static JLabel timeBox(AssetLoader assets, int initialSeconds) {
        JLabel box = label(formatTime(initialSeconds), PixelTheme.FONT_HUD, PixelTheme.ACCENT_AMBER);
        box.setIcon(assets.loadIcon(ImageAsset.ICON_CLOCK, 20));
        box.setBackground(PixelTheme.BG_SURFACE);
        box.setOpaque(true);
        box.setIconTextGap(8);
        box.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 4, 10));
        return box;
    }

    static String formatTime(int seconds) {
        int safe = Math.max(0, seconds);
        return String.format("Zeit: %02d:%02d", safe / 60, safe % 60);
    }

    static JPanel backFooter(AssetLoader assets, Runnable onBack) {
        Objects.requireNonNull(assets, "assets");
        JPanel footer = transparentPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        footer.add(button("Zurück", 'Z', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_EXIT, 22), onBack));
        return footer;
    }

    static JPanel wrapCentered(JComponent component) {
        JPanel wrap = transparentPanel(new GridBagLayout());
        wrap.add(component);
        return wrap;
    }

    static GridBagConstraints columnGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    static void addRow(JPanel panel, GridBagConstraints gbc, JComponent component, int top, int bottom) {
        gbc.insets = new Insets(top, 0, bottom, 0);
        panel.add(component, gbc);
        gbc.gridy++;
    }

    static JScrollPane verticalScrollPane(JComponent content) {
        JScrollPane scroll = new JScrollPane(new VerticalScrollPanel(content));
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        return scroll;
    }

    static void bindEscape(JComponent component, String actionKey, Runnable action) {
        bindKey(component, "ESCAPE", actionKey, action);
    }

    static void bindKey(JComponent component, String keyStroke, String actionKey, Runnable action) {
        Objects.requireNonNull(action, "action");
        component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(keyStroke), actionKey);
        component.getActionMap().put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }

    static String escapeHtml(String text) {
        StringBuilder escaped = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            switch (ch) {
                case '&' -> escaped.append("&amp;");
                case '<' -> escaped.append("&lt;");
                case '>' -> escaped.append("&gt;");
                case '"' -> escaped.append("&quot;");
                case '\'' -> escaped.append("&#39;");
                default -> escaped.append(ch);
            }
        }
        return escaped.toString();
    }

    private static final class VerticalScrollPanel extends JPanel implements Scrollable {
        private VerticalScrollPanel(JComponent content) {
            super(new BorderLayout());
            setOpaque(false);
            add(content, BorderLayout.CENTER);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 48; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
