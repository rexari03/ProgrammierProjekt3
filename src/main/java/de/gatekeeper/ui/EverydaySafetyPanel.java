package de.gatekeeper.ui;

import de.gatekeeper.domain.EverydaySafetyAdvice;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;

final class EverydaySafetyPanel extends JPanel {
    EverydaySafetyPanel() {
        super(new BorderLayout(0, 8));
        setBackground(PixelTheme.BG_CARD_ALT);
        setBorder(PixelTheme.pixelBorder(
                PixelTheme.BORDER_DARK, PixelTheme.ACCENT_AMBER, 8, 12));

        JLabel heading = new JLabel(EverydaySafetyAdvice.TITLE, SwingConstants.CENTER);
        heading.setFont(PixelTheme.FONT_SUBTITLE);
        heading.setForeground(PixelTheme.TEXT_DARK);
        add(heading, BorderLayout.NORTH);

        JPanel actions = new JPanel(new GridLayout(1, EverydaySafetyAdvice.actions().size(), 10, 0));
        actions.setOpaque(false);
        for (String action : EverydaySafetyAdvice.actions()) {
            JLabel label = new JLabel("<html><div style='text-align:center; width:135px;'>"
                    + UiControls.escapeHtml(action) + "</div></html>", SwingConstants.CENTER);
            label.setFont(PixelTheme.FONT_BODY);
            label.setForeground(PixelTheme.TEXT_DARK);
            label.setAlignmentY(Component.CENTER_ALIGNMENT);
            actions.add(label);
        }
        add(actions, BorderLayout.CENTER);
    }
}
