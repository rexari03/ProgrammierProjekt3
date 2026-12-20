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
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class FeedbackView extends JPanel {
    private final AssetLoader assets;
    private final JLabel headerTitleLabel;
    private final JLabel timeBox;
    private final JPanel feedbackCard;
    private final JLabel statusLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel actionLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel explanationLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel deltaLabel = new JLabel("", SwingConstants.CENTER);
    private final GameplayHudBar hudBar;

    public FeedbackView(AssetLoader assets,
                        Runnable onNext,
                        Runnable onRules,
                        Runnable onPause,
                        Runnable onToggleSound,
                        BooleanSupplier isSoundEnabled,
                        Runnable onMenu) {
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

        this.feedbackCard = buildCenterCard(assets, onNext);
        add(UiControls.wrapCentered(feedbackCard), BorderLayout.CENTER);

        this.hudBar = new GameplayHudBar(
                assets,
                GameStage.STARTING_LIVES,
                onRules,
                onPause,
                onToggleSound,
                isSoundEnabled,
                onMenu);
        add(hudBar, BorderLayout.SOUTH);

        UiControls.bindKey(this, "ENTER", "next", onNext);
        UiControls.bindEscape(this, "pause", onPause);
    }

    public void update(GameRound round, DecisionResult result) {
        Objects.requireNonNull(round, "round");
        Objects.requireNonNull(result, "result");

        GameStage stage = round.getStage();
        timeBox.setText(UiControls.formatTime(round.getTicketTimer().getRemainingTimeSeconds()));
        headerTitleLabel.setText(
                stage.getDisplayName() + " - Runde " + round.getCurrentTicketNumber() + "/" + stage.getControlCaseCount());

        boolean correct = result.decisionCorrect();
        Color accent = correct ? PixelTheme.ACCENT_GREEN : PixelTheme.ACCENT_RED;
        feedbackCard.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, accent, 22, 32));
        statusLabel.setText(correct ? "Richtig!" : "Falsch!");
        statusLabel.setForeground(accent);
        statusLabel.setIcon(assets.loadIcon(correct ? ImageAsset.ICON_ALLOW : ImageAsset.ICON_REJECT, 34));
        actionLabel.setText(actionSentence(correct, result.correctDecision()));
        explanationLabel.setText("<html><div style='text-align:center; width:540px;'>"
                + UiControls.escapeHtml(result.explanation()) + "</div></html>");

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
        revalidate();
        repaint();
    }

    private JPanel buildCenterCard(AssetLoader assets, Runnable onNext) {
        JPanel card = UiControls.cardPanel(new GridBagLayout(), PixelTheme.BG_CARD, PixelTheme.ACCENT_GREEN);
        statusLabel.setFont(PixelTheme.FONT_TITLE);
        statusLabel.setIconTextGap(12);
        actionLabel.setFont(PixelTheme.FONT_HEADING);
        actionLabel.setForeground(PixelTheme.TEXT_DARK);
        explanationLabel.setFont(PixelTheme.font(20f));
        explanationLabel.setForeground(PixelTheme.TEXT_DARK);
        deltaLabel.setFont(PixelTheme.FONT_HEADING);

        JPanel explanationCard = UiControls.cardPanel(
                new BorderLayout(0, 6), PixelTheme.BG_CARD_ALT, PixelTheme.ACCENT_AMBER);
        JLabel explanationHeading = new JLabel("Erklärung", SwingConstants.CENTER);
        explanationHeading.setFont(PixelTheme.FONT_HEADING);
        explanationHeading.setForeground(PixelTheme.TEXT_DARK);
        explanationCard.add(explanationHeading, BorderLayout.NORTH);
        explanationCard.add(explanationLabel, BorderLayout.CENTER);
        JLabel readingReminder = new JLabel(
                EverydaySafetyAdvice.FEEDBACK_REMINDER, SwingConstants.CENTER);
        readingReminder.setFont(PixelTheme.FONT_BODY);
        readingReminder.setForeground(PixelTheme.TEXT_DARK);
        explanationCard.add(readingReminder, BorderLayout.SOUTH);

        EverydaySafetyPanel everydaySafetyPanel = new EverydaySafetyPanel();
        JButton nextButton = UiControls.sizedButton("Weiter", 'W', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_PLAY, 20), 220, 50, onNext);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        UiControls.addRow(card, gbc, statusLabel, 4, 6);
        UiControls.addRow(card, gbc, actionLabel, 4, 6);
        UiControls.addRow(card, gbc, explanationCard, 8, 8);
        UiControls.addRow(card, gbc, everydaySafetyPanel, 6, 6);
        UiControls.addRow(card, gbc, deltaLabel, 4, 8);
        gbc.fill = GridBagConstraints.NONE;
        UiControls.addRow(card, gbc, nextButton, 10, 0);
        return card;
    }

    private static String actionSentence(boolean correct, AdmissionDecision correctDecision) {
        if (correct) {
            return correctDecision == AdmissionDecision.ADMIT
                    ? "Fan erfolgreich eingelassen."
                    : "Fan erfolgreich abgewiesen.";
        }
        return correctDecision == AdmissionDecision.ADMIT
                ? "Fan hätte eingelassen werden müssen."
                : "Fan hätte abgewiesen werden müssen.";
    }
}
