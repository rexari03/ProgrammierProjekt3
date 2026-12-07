package de.gatekeeper.ui;

import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.AbstractAction;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.LayoutManager;
import java.awt.event.ActionEvent;
import java.util.Objects;

/**
 * Hilfsmethoden für konsistent gestylte Swing-Controls und Pixel-Panels.
 */
final class UiControls {
    private UiControls() {
    }

    static JButton button(String label, char mnemonic, Color bg, ImageIcon icon, Runnable action) {
        return button(label, mnemonic, bg, icon, null, action);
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
        return bar;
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

    static void bindEscape(JComponent component, String actionKey, Runnable action) {
        Objects.requireNonNull(action, "action");
        component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ESCAPE"), actionKey);
        component.getActionMap().put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
            }
        });
    }
}
