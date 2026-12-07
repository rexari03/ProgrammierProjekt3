package de.gatekeeper.ui;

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
