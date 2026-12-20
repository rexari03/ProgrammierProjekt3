package de.gatekeeper.ui;

import de.gatekeeper.domain.EverydaySafetyAdvice;
import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.Objects;

public final class RulesView extends JPanel {
    public RulesView(Runnable onBack) {
        this(new AssetLoader(), onBack);
    }

    public RulesView(AssetLoader assets, Runnable onBack) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(onBack, "onBack");

        setBackground(PixelTheme.BG_DARK);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        add(UiControls.mockupHeader("Regeln", null), BorderLayout.NORTH);

        JPanel body = UiControls.cardPanel(new BorderLayout(0, 14), PixelTheme.BG_CARD, PixelTheme.BORDER_ACCENT);

        JPanel sections = new JPanel();
        sections.setLayout(new BoxLayout(sections, BoxLayout.Y_AXIS));
        sections.setOpaque(false);
        sections.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        addSection(sections, "Ziel",
                "Prüfe die Tickets und entscheide, ob ein Fan hinein darf.");
        sections.add(Box.createVerticalStrut(14));
        addSection(sections, "So funktioniert's",
                "1. Prüfe die angezeigten Ticketmerkmale.",
                "2. Entscheide zwischen „Einlass gewähren“ und „Abweisen“.",
                "3. Lies die Rückmeldung und prüfe den nächsten Fan.",
                EverydaySafetyAdvice.LEARNING_REMINDER);
        sections.add(Box.createVerticalStrut(14));
        sections.add(new EverydaySafetyPanel());
        sections.add(Box.createVerticalStrut(14));
        addSection(sections, "Punkte und Leben",
                "Richtige Entscheidung: +10 Punkte",
                "Falsche Entscheidung: 1 Leben weniger",
                "Du startest mit 3 Leben. Bei 0 Leben endet die Runde.");

        JScrollPane scroll = new JScrollPane(sections);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        body.add(scroll, BorderLayout.CENTER);

        JPanel legend = new JPanel(new GridLayout(1, 4, 8, 0));
        legend.setBackground(PixelTheme.BG_CARD_ALT);
        legend.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_MUTED, 8, 10));
        legend.add(legendItem(assets, ImageAsset.ICON_ALLOW, "Einlass OK"));
        legend.add(legendItem(assets, ImageAsset.ICON_REJECT, "Abweisen"));
        legend.add(legendItem(assets, ImageAsset.ICON_HEART_FULL, "Leben"));
        legend.add(legendItem(assets, ImageAsset.ICON_USB_WARNING, "USB-Gefahr"));
        body.add(legend, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);
        add(UiControls.backFooter(assets, onBack), BorderLayout.SOUTH);

        UiControls.bindEscape(this, "back", onBack);
    }

    private static void addSection(JPanel parent, String heading, String... lines) {
        JLabel title = new JLabel(heading);
        title.setFont(PixelTheme.FONT_HEADING);
        title.setForeground(PixelTheme.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(title);
        parent.add(Box.createVerticalStrut(4));

        for (String line : lines) {
            JLabel entry = new JLabel(line);
            entry.setFont(PixelTheme.FONT_BODY);
            entry.setForeground(PixelTheme.TEXT_DARK);
            entry.setAlignmentX(Component.LEFT_ALIGNMENT);
            parent.add(entry);
            parent.add(Box.createVerticalStrut(2));
        }
    }

    private static JLabel legendItem(AssetLoader assets, ImageAsset icon, String label) {
        JLabel item = new JLabel(label, assets.loadIcon(icon, 24), SwingConstants.CENTER);
        item.setFont(PixelTheme.FONT_HUD);
        item.setForeground(PixelTheme.TEXT_DARK);
        return item;
    }
}
