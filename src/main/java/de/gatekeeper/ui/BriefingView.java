package de.gatekeeper.ui;

import de.gatekeeper.logic.EverydaySafetyAdvice;
import de.gatekeeper.logic.GameStage;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.Objects;

public final class BriefingView extends JPanel {
    private final JLabel metaLabel = Theme.label("", Theme.FONT_HUD, Theme.ACCENT_AMBER, SwingConstants.RIGHT);
    private final JLabel stageHeading = Theme.label("", Theme.FONT_HEADING, Theme.TEXT_DARK, SwingConstants.LEFT);
    private final JLabel rulesContent = Theme.label("", Theme.FONT_BODY, Theme.TEXT_DARK, SwingConstants.LEFT);
    private final JLabel securityContent = Theme.label("", Theme.FONT_BODY, Theme.TEXT_DARK, SwingConstants.LEFT);
    private final JLabel shiftInfoContent = Theme.label("", Theme.FONT_BODY, Theme.TEXT_DARK, SwingConstants.LEFT);

    public BriefingView(Runnable onStartShift, Runnable onBack) {
        Theme.configureScreen(this, 14, 16, 24);
        add(Theme.header("Einsatz-Briefing", metaLabel).panel(), BorderLayout.NORTH);

        JPanel body = Theme.cardPanel(new BorderLayout(0, 12), Theme.BG_CARD, Theme.BORDER_ACCENT);
        body.add(stageHeading, BorderLayout.NORTH);

        JPanel columns = Theme.transparentPanel(new GridLayout(1, 2, 12, 0));
        columns.add(buildBox("Heutige Ticket-Vorgaben", Theme.BORDER_MUTED, rulesContent, null));
        columns.add(buildBox("Worauf du heute achten musst", Theme.ACCENT_AMBER, securityContent, shiftInfoContent));

        JPanel content = Theme.transparentPanel(new BorderLayout(0, 10));
        content.add(columns, BorderLayout.CENTER);
        content.add(Theme.safetyPanel(), BorderLayout.SOUTH);
        body.add(content, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        JPanel footer = Theme.transparentPanel(new BorderLayout(12, 0));
        footer.add(Theme.backFooter(onBack), BorderLayout.WEST);
        footer.add(Theme.button("Schicht starten", 'S', Theme.ACCENT_GREEN,
                Theme.icon("/images/ui/icon_play.png", 22), onStartShift), BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        Theme.bindEscape(this, "back", onBack);
        Theme.bindKey(this, "ENTER", "startShift", onStartShift);
        prepare(GameStage.OBERLIGA);
    }

    public void prepare(GameStage stage) {
        Objects.requireNonNull(stage, "stage");
        metaLabel.setText(stage.displayName() + " • " + stage.controlCaseCount()
                + " Tickets • " + stage.timeLimitSeconds() + "s");
        stageHeading.setText("Heutiger Spieltag: " + stage.displayName() + " (" + stage.difficultyLabel() + ")");
        rulesContent.setText(formatRulesHtml(stage.referenceSummary()));
        securityContent.setText(Theme.htmlBlock(stage.securityBriefing(), 270, false));
        shiftInfoContent.setText("<html><div style='width:270px'><b>Ablauf:</b> "
                + stage.controlCaseCount() + " Besucher, je " + stage.timeLimitSeconds()
                + " Sekunden Zeit, " + GameStage.STARTING_LIVES + " Leben.<br><b>Ruhig prüfen:</b> "
                + Theme.escapeHtml(EverydaySafetyAdvice.LEARNING_REMINDER) + "</div></html>");
    }

    private static JPanel buildBox(String heading, Color border, JLabel primary, JLabel secondary) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(Theme.BG_CARD_ALT);
        box.setBorder(Theme.pixelBorder(Theme.BORDER_DARK, border, 12, 14));
        JLabel title = Theme.label(heading, Theme.FONT_HEADING, Theme.TEXT_DARK, SwingConstants.LEFT);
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
                    ? "<b>" + Theme.escapeHtml(lines[i].substring(0, sep + 1)) + "</b> "
                            + Theme.escapeHtml(lines[i].substring(sep + 2))
                    : Theme.escapeHtml(lines[i]));
        }
        return html.append("</div></html>").toString();
    }
}
