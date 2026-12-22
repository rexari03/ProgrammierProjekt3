package de.gatekeeper.ui;

import de.gatekeeper.domain.EverydaySafetyAdvice;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.Objects;

/**
 * Einsatz-Briefing vor Schichtbeginn: erklärt Spieltag, Soll-Werte und Schutzregeln.
 */
public final class BriefingView extends JPanel {
    private final JLabel metaLabel = UiControls.label("", PixelTheme.FONT_HUD,
            PixelTheme.ACCENT_AMBER, SwingConstants.RIGHT);
    private final JLabel stageHeading = UiControls.label("", PixelTheme.FONT_HEADING,
            PixelTheme.TEXT_DARK, SwingConstants.LEFT);
    private final JLabel rulesContent = UiControls.label("", PixelTheme.FONT_BODY,
            PixelTheme.TEXT_DARK, SwingConstants.LEFT);
    private final JLabel securityContent = UiControls.label("", PixelTheme.FONT_BODY,
            PixelTheme.TEXT_DARK, SwingConstants.LEFT);
    private final JLabel shiftInfoContent = UiControls.label("", PixelTheme.FONT_BODY,
            PixelTheme.TEXT_DARK, SwingConstants.LEFT);

    public BriefingView(AssetLoader assets, Runnable onStartShift, Runnable onBack) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(onStartShift, "onStartShift");
        Objects.requireNonNull(onBack, "onBack");

        UiControls.configureScreen(this, 14, 16, 24);
        add(UiControls.mockupHeader("Einsatz-Briefing", metaLabel), BorderLayout.NORTH);

        JPanel body = UiControls.cardPanel(new BorderLayout(0, 12), PixelTheme.BG_CARD, PixelTheme.BORDER_ACCENT);
        body.add(stageHeading, BorderLayout.NORTH);

        JPanel columns = UiControls.transparentPanel(new GridLayout(1, 2, 12, 0));
        columns.add(buildBox("Heutige Ticket-Vorgaben", PixelTheme.BORDER_MUTED, rulesContent, null));
        columns.add(buildBox("Worauf du heute achten musst", PixelTheme.ACCENT_AMBER,
                securityContent, shiftInfoContent));

        JPanel learningContent = UiControls.transparentPanel(new BorderLayout(0, 10));
        learningContent.add(columns, BorderLayout.CENTER);
        learningContent.add(new EverydaySafetyPanel(), BorderLayout.SOUTH);
        body.add(learningContent, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        JPanel footer = UiControls.transparentPanel(new BorderLayout(12, 0));
        footer.add(UiControls.backFooter(assets, onBack), BorderLayout.WEST);
        footer.add(UiControls.button("Schicht starten", 'S', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_PLAY, 22), onStartShift), BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        UiControls.bindEscape(this, "back", onBack);
        UiControls.bindKey(this, "ENTER", "startShift", onStartShift);
        prepare(GameStage.OBERLIGA);
    }

    public void prepare(GameStage stage) {
        Objects.requireNonNull(stage, "stage");
        metaLabel.setText(stage.getDisplayName() + " • " + stage.getControlCaseCount()
                + " Tickets • " + stage.getTimeLimitPerTicketSeconds() + "s");
        stageHeading.setText("Heutiger Spieltag: " + stage.getDisplayName()
                + " (" + stage.getDifficulty().getDisplayName() + ")");
        rulesContent.setText(formatRulesHtml(stage.getReferenceSummary()));
        securityContent.setText(UiControls.htmlBlock(stage.getSecurityBriefing(), 270, false));
        shiftInfoContent.setText("<html><div style='width:270px'><b>Ablauf:</b> "
                + stage.getControlCaseCount() + " Besucher, je "
                + stage.getTimeLimitPerTicketSeconds() + " Sekunden Zeit, "
                + GameStage.STARTING_LIVES + " Leben.<br><b>Ruhig prüfen:</b> "
                + UiControls.escapeHtml(EverydaySafetyAdvice.LEARNING_REMINDER) + "</div></html>");
    }

    private static JPanel buildBox(String heading, Color border, JLabel primary, JLabel secondary) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(PixelTheme.BG_CARD_ALT);
        box.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, border, 12, 14));

        JLabel title = UiControls.label(heading, PixelTheme.FONT_HEADING, PixelTheme.TEXT_DARK, SwingConstants.LEFT);
        title.setAlignmentX(LEFT_ALIGNMENT);
        primary.setAlignmentX(LEFT_ALIGNMENT);
        box.add(title);
        box.add(Box.createVerticalStrut(10));
        box.add(primary);
        if (secondary != null) {
            secondary.setAlignmentX(LEFT_ALIGNMENT);
            box.add(Box.createVerticalGlue());
            box.add(Box.createVerticalStrut(12));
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
            html.append(sep > 0
                    ? "<b>" + UiControls.escapeHtml(lines[i].substring(0, sep + 1)) + "</b> "
                            + UiControls.escapeHtml(lines[i].substring(sep + 2))
                    : UiControls.escapeHtml(lines[i]));
        }
        return html.append("</div></html>").toString();
    }
}
