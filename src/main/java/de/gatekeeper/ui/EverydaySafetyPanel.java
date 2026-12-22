package de.gatekeeper.ui;

import de.gatekeeper.domain.EverydaySafetyAdvice;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;

final class EverydaySafetyPanel extends JPanel {
    EverydaySafetyPanel() {
        super(new BorderLayout(0, 8));
        setBackground(PixelTheme.BG_CARD_ALT);
        setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.ACCENT_AMBER, 8, 12));
        add(UiControls.label(EverydaySafetyAdvice.TITLE, PixelTheme.FONT_SUBTITLE, PixelTheme.TEXT_DARK),
                BorderLayout.NORTH);

        JPanel actions = UiControls.transparentPanel(new GridLayout(1, EverydaySafetyAdvice.actions().size(), 10, 0));
        for (String action : EverydaySafetyAdvice.actions()) {
            JLabel label = UiControls.label(UiControls.htmlBlock(action, 135, true),
                    PixelTheme.FONT_BODY, PixelTheme.TEXT_DARK);
            label.setAlignmentY(Component.CENTER_ALIGNMENT);
            actions.add(label);
        }
        add(actions, BorderLayout.CENTER);
    }
}
