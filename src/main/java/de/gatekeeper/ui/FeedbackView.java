package de.gatekeeper.ui;

import de.gatekeeper.domain.AdmissionDecision;
import de.gatekeeper.domain.DecisionResult;
import de.gatekeeper.domain.EverydaySafetyAdvice;
import de.gatekeeper.domain.GameRound;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.ui.AssetLoader.ImageAsset;
import de.gatekeeper.ui.UiControls.HeaderBar;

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
    private final AssetLoader assets;
    private final JLabel headerTitleLabel;
    private final JLabel timeBox;
    private final JPanel feedbackCard;
    private final JLabel statusLabel = UiControls.label("", PixelTheme.FONT_TITLE, PixelTheme.ACCENT_GREEN);
    private final JLabel actionLabel = UiControls.label("", PixelTheme.FONT_HEADING, PixelTheme.TEXT_DARK);
    private final JLabel explanationLabel = UiControls.label("", PixelTheme.font(20f), PixelTheme.TEXT_DARK);
    private final JLabel deltaLabel = UiControls.label("", PixelTheme.FONT_HEADING, PixelTheme.ACCENT_GREEN);
    private final GameplayHudBar hudBar;
    private final JButton nextButton;
    private JScrollPane educationalScroll;

    public FeedbackView(AssetLoader assets, Runnable onNext, Runnable onRules, Runnable onPause,
                        Runnable onToggleSound, BooleanSupplier isSoundEnabled, Runnable onMenu) {
        this.assets = Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(onNext, "onNext");
        Objects.requireNonNull(onRules, "onRules");
        Objects.requireNonNull(onPause, "onPause");
        Objects.requireNonNull(onToggleSound, "onToggleSound");
        Objects.requireNonNull(isSoundEnabled, "isSoundEnabled");
        Objects.requireNonNull(onMenu, "onMenu");

        UiControls.configureScreen(this, 12, 12, 16);
        this.timeBox = UiControls.timeBox(assets, 0);
        HeaderBar header = UiControls.mockupHeaderWithTitle("", timeBox);
        this.headerTitleLabel = header.title();
        add(header.panel(), BorderLayout.NORTH);

        this.nextButton = UiControls.sizedButton("Weiter", 'W', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_PLAY, 20), 220, 50, onNext);
        this.feedbackCard = buildCenterCard();
        add(feedbackCard, BorderLayout.CENTER);

        this.hudBar = new GameplayHudBar(assets, GameStage.STARTING_LIVES,
                onRules, onPause, onToggleSound, isSoundEnabled, onMenu);
        add(hudBar, BorderLayout.SOUTH);

        UiControls.bindKey(this, "ENTER", "next", onNext);
        UiControls.bindEscape(this, "pause", onPause);
    }

    public void update(GameRound round, DecisionResult result) {
        Objects.requireNonNull(round, "round");
        Objects.requireNonNull(result, "result");

        GameStage stage = round.getStage();
        timeBox.setText(UiControls.formatTime(round.getTicketTimer().getRemainingTimeSeconds()));
        headerTitleLabel.setText(stage.getDisplayName() + " - Runde "
                + round.getCurrentTicketNumber() + "/" + stage.getControlCaseCount());

        boolean correct = result.decisionCorrect();
        Color accent = correct ? PixelTheme.ACCENT_GREEN : PixelTheme.ACCENT_RED;
        feedbackCard.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, accent, 14, 32));
        statusLabel.setText(correct ? "Richtig!" : "Falsch!");
        statusLabel.setForeground(accent);
        statusLabel.setIcon(assets.loadIcon(correct ? ImageAsset.ICON_ALLOW : ImageAsset.ICON_REJECT, 34));
        actionLabel.setText(actionSentence(correct, result.correctDecision()));
        explanationLabel.setText(UiControls.htmlBlock(result.explanation(), 420, true));

        if (result.scoreChange() > 0) {
            deltaLabel.setText("+" + result.scoreChange() + " Punkte");
            deltaLabel.setForeground(PixelTheme.ACCENT_GREEN);
        } else if (result.livesChange() < 0) {
            deltaLabel.setText(result.livesChange() + " Leben");
            deltaLabel.setForeground(PixelTheme.ACCENT_RED);
        } else {
            deltaLabel.setText("");
        }

        hudBar.update(round.getScore(), round.getRemainingLives());
        educationalScroll.getViewport().setViewPosition(new Point(0, 0));
        revalidate();
        repaint();
        SwingUtilities.invokeLater(() -> {
            educationalScroll.getViewport().setViewPosition(new Point(0, 0));
            nextButton.requestFocusInWindow();
        });
    }

    private JPanel buildCenterCard() {
        JPanel card = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_CARD, PixelTheme.ACCENT_GREEN);
        JPanel educationalContent = UiControls.transparentPanel(new GridBagLayout());
        GridBagConstraints gbc = UiControls.columnGbc();
        gbc.weightx = 1.0;
        UiControls.addRow(educationalContent, gbc, buildExplanationCard(), 0, 8);
        UiControls.addRow(educationalContent, gbc, new EverydaySafetyPanel(), 0, 0);
        this.educationalScroll = UiControls.verticalScrollPane(educationalContent);

        JPanel footer = UiControls.transparentPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        footer.add(nextButton);

        card.add(buildSummaryHeader(), BorderLayout.NORTH);
        card.add(educationalScroll, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildSummaryHeader() {
        statusLabel.setIconTextGap(12);
        JPanel summary = UiControls.transparentPanel(new GridBagLayout());
        GridBagConstraints gbc = UiControls.columnGbc();
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 4, 0);
        summary.add(statusLabel, gbc);
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 12, 4, 0);
        summary.add(deltaLabel, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(2, 0, 0, 0);
        summary.add(actionLabel, gbc);
        return summary;
    }

    private JPanel buildExplanationCard() {
        JPanel card = UiControls.cardPanel(new BorderLayout(0, 6), PixelTheme.BG_CARD_ALT, PixelTheme.ACCENT_AMBER);
        card.add(UiControls.label("Erklärung", PixelTheme.FONT_HEADING, PixelTheme.TEXT_DARK), BorderLayout.NORTH);
        card.add(explanationLabel, BorderLayout.CENTER);
        card.add(UiControls.label(UiControls.htmlBlock(EverydaySafetyAdvice.FEEDBACK_REMINDER, 420, true),
                PixelTheme.FONT_BODY, PixelTheme.TEXT_DARK), BorderLayout.SOUTH);
        return card;
    }

    private static String actionSentence(boolean correct, AdmissionDecision correctDecision) {
        if (correct) {
            return correctDecision == AdmissionDecision.ADMIT
                    ? "Fan erfolgreich eingelassen." : "Fan erfolgreich abgewiesen.";
        }
        return correctDecision == AdmissionDecision.ADMIT
                ? "Fan hätte eingelassen werden müssen." : "Fan hätte abgewiesen werden müssen.";
    }
}
