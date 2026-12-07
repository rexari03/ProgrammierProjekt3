package de.gatekeeper.ui;

import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Objects;

public final class RulesView extends JPanel {
    private static final String RULES_TEXT = """
            Prüfe Fan und Ticket sorgfältig am Stadioneinlass.

            1. Vergleiche Eventname, Datum und Barcode bzw. QR-Code.
            2. In höheren Ligen kommen Absender, URL und Sicherheitsmerkmale hinzu.
            3. Mit „Einlass gewähren“ oder „Abweisen“ triffst du deine Entscheidung.
               Richtige Entscheidungen bringen Punkte; Fehler oder abgelaufene Zeit
               kosten ein Leben.
            4. Vorsicht in der Bundesliga: Verdächtige Techniker mit USB-Sticks oder
               präparierte QR-Codes lösen einen simulierten Terminal-Alarm aus!""";

    public RulesView(Runnable onBack) {
        this(new AssetLoader(), onBack);
    }

    public RulesView(AssetLoader assets, Runnable onBack) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(onBack, "onBack");

        setBackground(PixelTheme.BG_DARK);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        add(UiControls.headerBar("SPIELREGELN", assets.loadIcon(ImageAsset.ICON_RULES, 28)),
                BorderLayout.NORTH);

        JPanel body = UiControls.cardPanel(new BorderLayout(0, 12), PixelTheme.BG_CARD, PixelTheme.BORDER_ACCENT);
        JTextArea rules = new JTextArea(RULES_TEXT);
        rules.setFont(PixelTheme.FONT_BODY);
        rules.setForeground(PixelTheme.TEXT_DARK);
        rules.setEditable(false);
        rules.setLineWrap(true);
        rules.setWrapStyleWord(true);
        rules.setOpaque(false);
        JScrollPane scroll = new JScrollPane(rules);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        body.add(scroll, BorderLayout.CENTER);

        JPanel legend = new JPanel(new GridLayout(1, 4, 8, 0));
        legend.setBackground(PixelTheme.BG_CARD_ALT);
        legend.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_MUTED, 6, 8));
        legend.add(legendItem(assets, ImageAsset.ICON_ALLOW, "Einlass OK"));
        legend.add(legendItem(assets, ImageAsset.ICON_REJECT, "Abweisen"));
        legend.add(legendItem(assets, ImageAsset.ICON_HEART_FULL, "Leben"));
        legend.add(legendItem(assets, ImageAsset.ICON_USB_WARNING, "USB-Gefahr"));
        body.add(legend, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);

        add(UiControls.button("Zurück", 'Z', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_EXIT, 22), "Zurück zur vorherigen Ansicht", onBack),
                BorderLayout.SOUTH);
        UiControls.bindEscape(this, "back", onBack);
    }

    private static JLabel legendItem(AssetLoader assets, ImageAsset icon, String label) {
        JLabel item = new JLabel(label, assets.loadIcon(icon, 24), SwingConstants.CENTER);
        item.setFont(PixelTheme.FONT_HUD);
        item.setForeground(PixelTheme.TEXT_DARK);
        return item;
    }
}
