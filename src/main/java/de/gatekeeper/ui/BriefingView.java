package de.gatekeeper.ui;

import de.gatekeeper.domain.EverydaySafetyAdvice;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.Objects;

/**
 * Einsatz-Briefing vor Schichtbeginn: erklaert den Spieltag, die Soll-Werte und Schutzregeln.
 */
public final class BriefingView extends JPanel {
    private final JLabel metaLabel = new JLabel();
    private final JLabel stageHeading = new JLabel();
    private final JLabel rulesContent = new JLabel();
    private final JLabel securityContent = new JLabel();
    private final JLabel shiftInfoContent = new JLabel();

    public BriefingView(AssetLoader assets, Runnable onStartShift, Runnable onBack) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(onStartShift, "onStartShift");
        Objects.requireNonNull(onBack, "onBack");

        UiControls.configureScreen(this, 14, 16, 24);

        metaLabel.setFont(PixelTheme.FONT_HUD);
        metaLabel.setForeground(PixelTheme.ACCENT_AMBER);
        add(UiControls.mockupHeader("Einsatz-Briefing", metaLabel), BorderLayout.NORTH);

        JPanel body = UiControls.cardPanel(new BorderLayout(0, 12), PixelTheme.BG_CARD, PixelTheme.BORDER_ACCENT);

        stageHeading.setFont(PixelTheme.FONT_HEADING);
        stageHeading.setForeground(PixelTheme.TEXT_DARK);
        body.add(stageHeading, BorderLayout.NORTH);

        JPanel columns = new JPanel(new GridLayout(1, 2, 12, 0));
        columns.setOpaque(false);
        columns.add(buildBox("Heutige Ticket-Vorgaben", PixelTheme.BORDER_MUTED, rulesContent, null));
        columns.add(buildBox("Worauf du heute achten musst", PixelTheme.ACCENT_AMBER,
                securityContent, shiftInfoContent));
        JPanel learningContent = new JPanel(new BorderLayout(0, 10));
        learningContent.setOpaque(false);
        learningContent.add(columns, BorderLayout.CENTER);
        learningContent.add(new EverydaySafetyPanel(), BorderLayout.SOUTH);
        body.add(learningContent, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.add(UiControls.backFooter(assets, onBack), BorderLayout.WEST);
        JButton startButton = UiControls.button(
                "Schicht starten",
                'S',
                PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_PLAY, 22),
                onStartShift);
        footer.add(startButton, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        UiControls.bindEscape(this, "back", onBack);
        UiControls.bindKey(this, "ENTER", "startShift", onStartShift);

        prepare(GameStage.OBERLIGA);
    }

    /**
     * Aktualisiert das Briefing fuer die gewaehlte Spielstufe.
     */
    public void prepare(GameStage stage) {
        Objects.requireNonNull(stage, "stage");
        metaLabel.setText(stage.getDisplayName()
                + " • " + stage.getControlCaseCount() + " Tickets"
                + " • " + stage.getTimeLimitPerTicketSeconds() + "s");
        stageHeading.setText("Heutiger Spieltag: " + stage.getDisplayName()
                + " (" + stage.getDifficulty().getDisplayName() + ")");
        rulesContent.setText(formatRulesHtml(stage.getReferenceSummary()));
        securityContent.setText("<html><div style='width:270px'>"
                + UiControls.escapeHtml(stage.getSecurityBriefing())
                + "</div></html>");
        shiftInfoContent.setText("<html><div style='width:270px'><b>Ablauf:</b> "
                + stage.getControlCaseCount() + " Besucher, je "
                + stage.getTimeLimitPerTicketSeconds() + " Sekunden Zeit, "
                + GameStage.STARTING_LIVES + " Leben. "
                + "<br><b>Ruhig prüfen:</b> "
                + UiControls.escapeHtml(EverydaySafetyAdvice.LEARNING_REMINDER)
                + "</div></html>");
    }

    private static JPanel buildBox(String heading, Color border, JLabel primary, JLabel secondary) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(PixelTheme.BG_CARD_ALT);
        box.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, border, 12, 14));

        JLabel title = new JLabel(heading);
        title.setFont(PixelTheme.FONT_HEADING);
        title.setForeground(PixelTheme.TEXT_DARK);
        title.setAlignmentX(LEFT_ALIGNMENT);
        box.add(title);
        box.add(Box.createVerticalStrut(10));

        primary.setFont(PixelTheme.FONT_BODY);
        primary.setForeground(PixelTheme.TEXT_DARK);
        primary.setAlignmentX(LEFT_ALIGNMENT);
        box.add(primary);

        if (secondary != null) {
            box.add(Box.createVerticalGlue());
            box.add(Box.createVerticalStrut(12));
            secondary.setFont(PixelTheme.FONT_BODY);
            secondary.setForeground(PixelTheme.TEXT_DARK);
            secondary.setAlignmentX(LEFT_ALIGNMENT);
            box.add(secondary);
        }
        return box;
    }

    private static String formatRulesHtml(String summary) {
        StringBuilder html = new StringBuilder("<html><div style='width:270px'>");
        String[] lines = summary.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) {
                html.append("<br>");
            }
            int sep = lines[i].indexOf(": ");
            if (sep > 0) {
                html.append("<b>")
                        .append(UiControls.escapeHtml(lines[i].substring(0, sep + 1)))
                        .append("</b> ")
                        .append(UiControls.escapeHtml(lines[i].substring(sep + 2)));
            } else {
                html.append(UiControls.escapeHtml(lines[i]));
            }
        }
        return html.append("</div></html>").toString();
    }
}
