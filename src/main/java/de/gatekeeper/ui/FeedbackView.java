package de.gatekeeper.ui;

import de.gatekeeper.logic.EverydaySafetyAdvice;
import de.gatekeeper.logic.GameStage;
import de.gatekeeper.logic.GameStage.Decision;
import de.gatekeeper.logic.GameStage.DecisionResult;
import de.gatekeeper.logic.GatekeeperGame;
import de.gatekeeper.ui.Theme.HeaderBar;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class FeedbackView extends JPanel {
    private final JLabel headerTitleLabel;
    private final JLabel timeBox;
    private final JPanel feedbackCard;
    private final JLabel statusLabel = Theme.label("", Theme.FONT_TITLE, Theme.ACCENT_GREEN);
    private final JLabel actionLabel = Theme.label("", Theme.FONT_HEADING, Theme.TEXT_DARK);
    private final JLabel explanationLabel = Theme.label("", Theme.font(20f), Theme.TEXT_DARK);
    private final JLabel deltaLabel = Theme.label("", Theme.FONT_HEADING, Theme.ACCENT_GREEN);
    private final GameplayHudBar hudBar;
    private final JButton nextButton;
    private final JScrollPane educationalScroll;

    public FeedbackView(Runnable onNext, Runnable onRules, Runnable onPause,
                        Runnable onToggleSound, BooleanSupplier isSoundEnabled, Runnable onMenu) {
        Objects.requireNonNull(onNext, "onNext");
        Theme.configureScreen(this, 12, 12, 16);
        this.timeBox = Theme.timeBox(0);
        HeaderBar header = Theme.header("", timeBox);
        this.headerTitleLabel = header.title();
        add(header.panel(), BorderLayout.NORTH);

        this.nextButton = Theme.sizedButton("Weiter", 'W', Theme.ACCENT_BLUE,
                Theme.icon("/images/ui/icon_play.png", 20), 220, 50, onNext);

        JPanel content = Theme.transparentPanel(new GridBagLayout());
        GridBagConstraints gbc = Theme.columnGbc();
        gbc.weightx = 1.0;
        Theme.addRow(content, gbc, buildExplanationCard(), 0, 8);
        Theme.addRow(content, gbc, Theme.safetyPanel(), 0, 0);
        this.educationalScroll = Theme.verticalScrollPane(content);

        JPanel footer = Theme.transparentPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        footer.add(nextButton);
        this.feedbackCard = Theme.cardPanel(new BorderLayout(0, 10), Theme.BG_CARD, Theme.ACCENT_GREEN);
        feedbackCard.add(buildSummaryHeader(), BorderLayout.NORTH);
        feedbackCard.add(educationalScroll, BorderLayout.CENTER);
        feedbackCard.add(footer, BorderLayout.SOUTH);
        add(feedbackCard, BorderLayout.CENTER);

        this.hudBar = new GameplayHudBar(GameStage.STARTING_LIVES, onRules, onPause,
                onToggleSound, isSoundEnabled, onMenu);
        add(hudBar, BorderLayout.SOUTH);
        Theme.bindKey(this, "ENTER", "next", onNext);
        Theme.bindEscape(this, "pause", onPause);
    }

    public void update(GatekeeperGame game) {
        GameStage stage = game.getStage();
        DecisionResult result = game.getLastDecision();
        if (stage == null || result == null) {
            return;
        }
        timeBox.setText(Theme.formatTime(game.getRemainingSeconds()));
        headerTitleLabel.setText(stage.displayName() + " - Runde "
                + game.getCurrentTicketNumber() + "/" + stage.controlCaseCount());

        boolean correct = result.correct();
        Color accent = correct ? Theme.ACCENT_GREEN : Theme.ACCENT_RED;
        feedbackCard.setBorder(Theme.pixelBorder(Theme.BORDER_DARK, accent, 14, 32));
        statusLabel.setText(correct ? "Richtig!" : "Falsch!");
        statusLabel.setForeground(accent);
        statusLabel.setIcon(Theme.icon(correct ? "/images/ui/icon_allow.png" : "/images/ui/icon_reject.png", 34));
        actionLabel.setText(correct
                ? (result.correctDecision() == Decision.ADMIT ? "Fan erfolgreich eingelassen." : "Fan erfolgreich abgewiesen.")
                : (result.correctDecision() == Decision.ADMIT ? "Fan hätte eingelassen werden müssen."
                        : "Fan hätte abgewiesen werden müssen."));
        explanationLabel.setText(Theme.htmlBlock(result.explanation(), 420, true));

        if (result.scoreChange() > 0) {
            deltaLabel.setText("+" + result.scoreChange() + " Punkte");
            deltaLabel.setForeground(Theme.ACCENT_GREEN);
        } else if (result.livesChange() < 0) {
            deltaLabel.setText(result.livesChange() + " Leben");
            deltaLabel.setForeground(Theme.ACCENT_RED);
        } else {
            deltaLabel.setText("");
        }

        hudBar.update(game.getScore(), game.getRemainingLives());
        educationalScroll.getViewport().setViewPosition(new Point(0, 0));
        revalidate();
        repaint();
        SwingUtilities.invokeLater(() -> {
            educationalScroll.getViewport().setViewPosition(new Point(0, 0));
            nextButton.requestFocusInWindow();
        });
    }

    private JPanel buildSummaryHeader() {
        statusLabel.setIconTextGap(12);
        JPanel summary = Theme.transparentPanel(new GridBagLayout());
        summary.add(statusLabel, Theme.gbc(0, 0, 1.0, GridBagConstraints.HORIZONTAL, new Insets(0, 0, 4, 0)));
        summary.add(deltaLabel, Theme.gbc(1, 0, 1.0, GridBagConstraints.HORIZONTAL, new Insets(0, 12, 4, 0)));
        GridBagConstraints actionGbc = Theme.gbc(0, 1, 1.0, GridBagConstraints.HORIZONTAL, new Insets(2, 0, 0, 0));
        actionGbc.gridwidth = 2;
        summary.add(actionLabel, actionGbc);
        return summary;
    }

    private JPanel buildExplanationCard() {
        JPanel card = Theme.cardPanel(new BorderLayout(0, 6), Theme.BG_CARD_ALT, Theme.ACCENT_AMBER);
        card.add(Theme.label("Erklärung", Theme.FONT_HEADING, Theme.TEXT_DARK), BorderLayout.NORTH);
        card.add(explanationLabel, BorderLayout.CENTER);
        card.add(Theme.label(Theme.htmlBlock(EverydaySafetyAdvice.FEEDBACK_REMINDER, 420, true),
                Theme.FONT_BODY, Theme.TEXT_DARK), BorderLayout.SOUTH);
        return card;
    }
}
