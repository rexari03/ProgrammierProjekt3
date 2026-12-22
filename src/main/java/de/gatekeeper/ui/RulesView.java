package de.gatekeeper.ui;

import de.gatekeeper.logic.EverydaySafetyAdvice;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;

public final class RulesView extends JPanel {
    public RulesView(Runnable onBack) {
        Theme.configureScreen(this, 14, 16, 24);
        add(Theme.header("Regeln", null).panel(), BorderLayout.NORTH);

        JPanel sections = Theme.transparentPanel(null);
        sections.setLayout(new BoxLayout(sections, BoxLayout.Y_AXIS));
        sections.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        addSection(sections, "Ziel", "Prüfe die Tickets und entscheide, ob ein Fan hinein darf.");
        sections.add(Box.createVerticalStrut(14));
        addSection(sections, "So funktioniert's",
                "1. Prüfe die angezeigten Ticketmerkmale.",
                "2. Entscheide zwischen „Einlass gewähren“ und „Abweisen“.",
                "3. Lies die Rückmeldung und prüfe den nächsten Fan.",
                EverydaySafetyAdvice.LEARNING_REMINDER);
        sections.add(Box.createVerticalStrut(14));
        JPanel safety = Theme.safetyPanel();
        safety.setAlignmentX(Component.LEFT_ALIGNMENT);
        sections.add(safety);
        sections.add(Box.createVerticalStrut(14));
        addSection(sections, "Punkte und Leben",
                "Richtige Entscheidung: +10 Punkte",
                "Falsche Entscheidung: 1 Leben weniger",
                "Du startest mit 3 Leben. Bei 0 Leben endet die Runde.");

        JPanel legend = Theme.cardPanel(new GridLayout(1, 4, 8, 0), Theme.BG_CARD_ALT, Theme.BORDER_MUTED, 8, 10);
        legend.add(legendItem("/images/ui/icon_allow.png", "Einlass OK"));
        legend.add(legendItem("/images/ui/icon_reject.png", "Abweisen"));
        legend.add(legendItem("/images/ui/icon_heart_full.png", "Leben"));
        legend.add(legendItem("/images/ui/icon_usb_warning.png", "USB-Gefahr"));

        JPanel body = Theme.cardPanel(new BorderLayout(0, 14), Theme.BG_CARD, Theme.BORDER_ACCENT);
        body.add(Theme.verticalScrollPane(sections), BorderLayout.CENTER);
        body.add(legend, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);
        add(Theme.backFooter(onBack), BorderLayout.SOUTH);
        Theme.bindEscape(this, "back", onBack);
    }

    private static void addSection(JPanel parent, String heading, String... lines) {
        JLabel title = Theme.label(heading, Theme.FONT_HEADING, Theme.TEXT_DARK, SwingConstants.LEFT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(title);
        parent.add(Box.createVerticalStrut(4));
        for (String line : lines) {
            JLabel entry = Theme.label(Theme.htmlBlock(line, 650, false), Theme.FONT_BODY, Theme.TEXT_DARK,
                    SwingConstants.LEFT);
            entry.setAlignmentX(Component.LEFT_ALIGNMENT);
            parent.add(entry);
            parent.add(Box.createVerticalStrut(2));
        }
    }

    private static JLabel legendItem(String iconPath, String label) {
        JLabel item = Theme.label(label, Theme.FONT_HUD, Theme.TEXT_DARK);
        item.setIcon(Theme.icon(iconPath, 24));
        return item;
    }
}
