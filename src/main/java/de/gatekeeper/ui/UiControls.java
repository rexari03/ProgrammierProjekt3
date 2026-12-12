package de.gatekeeper.ui;

import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.event.ActionEvent;
import java.util.Objects;

/**
 * Hilfsmethoden für konsistent gestylte Swing-Controls und Pixel-Panels.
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

    static JPanel headerBar(String title, ImageIcon icon) {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(PixelTheme.BG_PANEL);
        bar.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 10, 14));
        JLabel label = new JLabel(title, icon, SwingConstants.CENTER);
        label.setFont(PixelTheme.FONT_TITLE);
        label.setForeground(PixelTheme.TEXT_LIGHT);
        label.setIconTextGap(12);
        bar.add(label, BorderLayout.CENTER);
        return bar;
    }

    static JPanel mockupHeader(String centerTitle, JComponent rightComponent) {
        return mockupHeaderWithTitle(centerTitle, rightComponent).panel();
    }

    static HeaderBar mockupHeaderWithTitle(String centerTitle, JComponent rightComponent) {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(PixelTheme.BG_PANEL);
        bar.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 8, 12));

        JLabel badge = new JLabel("GateKeeper");
        badge.setFont(PixelTheme.FONT_HEADING);
        badge.setForeground(PixelTheme.TEXT_LIGHT);
        badge.setBackground(PixelTheme.BG_SURFACE);
        badge.setOpaque(true);
        badge.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 4, 10));
        bar.add(badge, BorderLayout.WEST);

        JLabel title = new JLabel(centerTitle == null ? "" : centerTitle, SwingConstants.CENTER);
        title.setFont(PixelTheme.FONT_HEADING);
        title.setForeground(PixelTheme.TEXT_LIGHT);
        bar.add(title, BorderLayout.CENTER);

        if (rightComponent != null) {
            bar.add(rightComponent, BorderLayout.EAST);
        }
        return new HeaderBar(bar, title);
    }

    static JLabel timeBox(AssetLoader assets, int initialSeconds) {
        JLabel box = new JLabel(formatTime(initialSeconds), assets.loadIcon(ImageAsset.ICON_CLOCK, 20),
                SwingConstants.CENTER);
        box.setFont(PixelTheme.FONT_HUD);
        box.setForeground(PixelTheme.ACCENT_AMBER);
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
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        footer.setOpaque(false);
        footer.add(button("Zurück", 'Z', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_EXIT, 22), onBack));
        return footer;
    }

    static JPanel cardPanel(LayoutManager layout, Color bg, Color accentBorder) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(bg);
        panel.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, accentBorder, 12, 14));
        return panel;
    }

    static JPanel wrapCentered(JComponent component) {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        wrap.add(component);
        return wrap;
    }

    static void addRow(JPanel panel, GridBagConstraints gbc, JComponent component, int top, int bottom) {
        gbc.insets = new Insets(top, 0, bottom, 0);
        panel.add(component, gbc);
        gbc.gridy++;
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
}
