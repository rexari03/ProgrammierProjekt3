package de.gatekeeper.ui;

import de.gatekeeper.logic.ControlCase;
import de.gatekeeper.logic.FeatureType;
import de.gatekeeper.logic.GameStage;
import de.gatekeeper.logic.GameStage.Decision;
import de.gatekeeper.logic.GatekeeperGame;
import de.gatekeeper.logic.GatekeeperGame.State;
import de.gatekeeper.ui.Theme.HeaderBar;
import de.gatekeeper.ui.Theme.PixelImagePanel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class GameView extends JPanel {
    private static final String PLAY_CARD = "play";
    private static final String PAUSE_CARD = "pause";
    private static final int MAX_TOKEN_CHARS = 26;
    private static final String[] FAN_SPRITES = {
            "/images/fans/fan_casual_01.png", "/images/fans/fan_casual_02.png", "/images/fans/fan_supporter_03.png",
            "/images/fans/fan_jersey_04.png", "/images/fans/fan_cap_05.png", "/images/fans/fan_senior_06.png",
            "/images/fans/fan_vip_09.png", "/images/fans/fan_beanie_07.png", "/images/fans/fan_scarf_08.png"
    };

    private final JLabel headerTitleLabel;
    private final JLabel timeBox;
    private final JLabel fanHeaderLabel = Theme.label("Fan", Theme.FONT_HEADING, Theme.TEXT_LIGHT);
    private final PixelImagePanel fanScene;
    private final JLabel fanDialogLabel = Theme.label("", Theme.FONT_BODY, Theme.TEXT_DARK);
    private final Map<FeatureType, JLabel> featureLabels = new EnumMap<>(FeatureType.class);
    private final GameplayHudBar hudBar;
    private final CardLayout centerCards = new CardLayout();
    private final JPanel centerPanel = Theme.transparentPanel(centerCards);
    private boolean paused;

    public GameView(GameStage stage, Consumer<Decision> onDecision, Runnable onBack, Runnable onRules,
                    Runnable onPause, Runnable onResume, Runnable onToggleSound, BooleanSupplier isSoundEnabled) {
        Objects.requireNonNull(stage, "stage");
        Theme.configureScreen(this, 12, 12, 16);
        this.timeBox = Theme.timeBox(stage.timeLimitSeconds());
        HeaderBar header = Theme.header(stage.displayName() + " - Runde 1/" + stage.controlCaseCount(), timeBox);
        this.headerTitleLabel = header.title();
        add(header.panel(), BorderLayout.NORTH);

        this.fanScene = new PixelImagePanel(Theme.stageBackground(stage), Theme.loadImage(FAN_SPRITES[0]));
        JPanel workspace = Theme.transparentPanel(new GridLayout(1, 2, 14, 0));
        workspace.add(buildFanPanel());
        workspace.add(buildTerminalPanel(stage, onDecision));

        centerPanel.add(workspace, PLAY_CARD);
        centerPanel.add(Theme.wrapCentered(buildPauseCard(onResume, onRules, onBack)), PAUSE_CARD);
        add(centerPanel, BorderLayout.CENTER);

        this.hudBar = new GameplayHudBar(GameStage.STARTING_LIVES, onRules, onPause,
                onToggleSound, isSoundEnabled, onBack);
        add(hudBar, BorderLayout.SOUTH);
        Theme.bindEscape(this, "toggle-pause", () -> (paused ? onResume : onPause).run());
    }

    public void updateFromState(GatekeeperGame game) {
        GameStage stage = game.getStage();
        if (stage == null) {
            return;
        }
        paused = game.getState() == State.PAUSED;
        centerCards.show(centerPanel, paused ? PAUSE_CARD : PLAY_CARD);
        headerTitleLabel.setText(stage.displayName() + " - Runde "
                + game.getCurrentTicketNumber() + "/" + stage.controlCaseCount());
        int remaining = game.getRemainingSeconds();
        timeBox.setText(Theme.formatTime(remaining));
        timeBox.setForeground(remaining <= 5 ? Theme.ACCENT_RED : Theme.ACCENT_AMBER);
        hudBar.update(game.getScore(), game.getRemainingLives());

        ControlCase controlCase = game.getCurrentCase();
        if (controlCase == null) {
            return;
        }
        fanHeaderLabel.setText("Fan: " + controlCase.fanName());
        String sprite = controlCase.fanName().startsWith("Techniker")
                ? "/images/fans/technician_suspicious.png"
                : FAN_SPRITES[Math.floorMod(stage.ordinal() * 3 + Math.max(0, game.getCurrentTicketNumber() - 1),
                        FAN_SPRITES.length)];
        fanScene.setImages(Theme.stageBackground(stage), Theme.loadImage(sprite));
        fanDialogLabel.setText(Theme.htmlBlock("„" + controlCase.dialog() + "“", 280, true));

        for (FeatureType type : stage.requiredFeatures()) {
            JLabel label = featureLabels.get(type);
            if (label != null) {
                String value = controlCase.feature(type);
                label.setText(value == null ? "— (fehlt)" : wrapFeatureHtml(value));
                label.setForeground(value == null ? Theme.TEXT_MUTED : Theme.TEXT_LIGHT);
            }
        }
    }

    private JPanel buildFanPanel() {
        JPanel panel = Theme.cardPanel(new BorderLayout(0, 10), Theme.BG_PANEL, Theme.BORDER_MUTED);
        panel.add(fanHeaderLabel, BorderLayout.NORTH);
        fanScene.setBorder(BorderFactory.createLineBorder(Theme.BORDER_DARK, 3));
        panel.add(fanScene, BorderLayout.CENTER);
        fanDialogLabel.setOpaque(true);
        fanDialogLabel.setBackground(Theme.BG_CARD);
        fanDialogLabel.setBorder(Theme.pixelBorder(Theme.BORDER_DARK, Theme.BORDER_ACCENT, 10, 12));
        panel.add(fanDialogLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTerminalPanel(GameStage stage, Consumer<Decision> onDecision) {
        JPanel panel = Theme.cardPanel(new BorderLayout(0, 10), Theme.BG_PANEL, Theme.BORDER_ACCENT);
        panel.add(Theme.label("Kontrollterminal", Theme.FONT_HEADING, Theme.TEXT_LIGHT), BorderLayout.NORTH);

        JPanel ticketStage = Theme.cardPanel(new GridBagLayout(), Theme.BG_SURFACE, Theme.BORDER_MUTED, 10, 12);
        GridBagConstraints left = Theme.gbc(0, 0, 0.0, GridBagConstraints.NONE, new Insets(0, 2, 0, 14));
        left.weighty = 1.0;
        ticketStage.add(buildTicketPreview(stage), left);
        GridBagConstraints right = Theme.gbc(1, 0, 1.0, GridBagConstraints.HORIZONTAL, new Insets(0, 0, 0, 0));
        right.weighty = 1.0;
        ticketStage.add(buildFeatureList(stage), right);

        JLabel referenceBanner = Theme.label(wrapReferenceHtml(stage), Theme.font(15f), Theme.TEXT_DARK,
                SwingConstants.LEFT);
        referenceBanner.setOpaque(true);
        referenceBanner.setBackground(Theme.BG_CARD);
        referenceBanner.setBorder(Theme.pixelBorder(Theme.BORDER_DARK, Theme.BORDER_ACCENT, 6, 8));

        JPanel center = Theme.transparentPanel(new BorderLayout(0, 10));
        center.add(ticketStage, BorderLayout.CENTER);
        center.add(referenceBanner, BorderLayout.SOUTH);
        panel.add(center, BorderLayout.CENTER);
        panel.add(buildDecisionButtons(onDecision), BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel buildTicketPreview(GameStage stage) {
        String template = switch (stage) {
            case OBERLIGA -> "/images/tickets/paper_ticket_template.png";
            case REGIONALLIGA -> "/images/tickets/smartphone_ticket_template.png";
            case BUNDESLIGA -> "/images/tickets/security_badge_template.png";
        };
        Dimension size = stage == GameStage.OBERLIGA ? new Dimension(108, 76) : new Dimension(94, 112);
        PixelImagePanel preview = new PixelImagePanel(Theme.loadImage(template));
        preview.setPreferredSize(size);
        preview.setMinimumSize(size);

        JPanel column = Theme.transparentPanel(new BorderLayout(0, 8));
        column.add(preview, BorderLayout.CENTER);
        if (stage.supportsTerminalDisruption()) {
            JPanel badges = Theme.transparentPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
            badges.add(new JLabel(Theme.icon("/images/ui/hologram_seal.png", 30)));
            column.add(badges, BorderLayout.SOUTH);
        }
        column.setMinimumSize(column.getPreferredSize());
        return column;
    }

    private JPanel buildFeatureList(GameStage stage) {
        JPanel list = Theme.transparentPanel(new GridBagLayout());
        Font font = stage == GameStage.OBERLIGA ? Theme.font(17f) : Theme.font(16f);
        Insets insets = new Insets(stage == GameStage.OBERLIGA ? 5 : 2, 0, stage == GameStage.OBERLIGA ? 5 : 2, 8);
        int row = 0;
        for (FeatureType type : stage.requiredFeatures()) {
            GridBagConstraints keyGbc = Theme.gbc(0, row, 0.0, GridBagConstraints.NONE, insets);
            keyGbc.anchor = GridBagConstraints.NORTHWEST;
            list.add(Theme.label(type.displayName() + ":", font, Theme.BORDER_ACCENT, SwingConstants.LEFT), keyGbc);
            GridBagConstraints valGbc = Theme.gbc(1, row++, 1.0, GridBagConstraints.HORIZONTAL, insets);
            valGbc.anchor = GridBagConstraints.NORTHWEST;
            JLabel value = Theme.label("", font, Theme.TEXT_LIGHT, SwingConstants.LEFT);
            featureLabels.put(type, value);
            list.add(value, valGbc);
        }
        return list;
    }

    private static JPanel buildDecisionButtons(Consumer<Decision> onDecision) {
        JPanel decisions = Theme.transparentPanel(new GridBagLayout());
        JButton allow = Theme.button("Einlass gewähren", 'E', Theme.ACCENT_GREEN,
                Theme.icon("/images/ui/icon_allow.png", 20), () -> onDecision.accept(Decision.ADMIT));
        JButton reject = Theme.button("Abweisen", 'A', Theme.ACCENT_RED,
                Theme.icon("/images/ui/icon_reject.png", 20), () -> onDecision.accept(Decision.REJECT));
        allow.setIconTextGap(8);
        reject.setIconTextGap(8);
        decisions.add(allow, Theme.gbc(0, 0, 0.58, GridBagConstraints.HORIZONTAL, new Insets(0, 0, 0, 5)));
        decisions.add(reject, Theme.gbc(1, 0, 0.42, GridBagConstraints.HORIZONTAL, new Insets(0, 5, 0, 0)));
        return decisions;
    }

    private static JPanel buildPauseCard(Runnable onResume, Runnable onRules, Runnable onBack) {
        JPanel card = Theme.cardPanel(new BorderLayout(0, 18), Theme.BG_PANEL, Theme.ACCENT_AMBER, 24, 34);
        card.setPreferredSize(new Dimension(380, 320));
        card.add(Theme.label("Pause", Theme.FONT_TITLE, Theme.TEXT_LIGHT), BorderLayout.NORTH);
        JPanel buttons = Theme.transparentPanel(new GridLayout(3, 1, 0, 12));
        buttons.add(Theme.button("Fortsetzen", 'F', Theme.ACCENT_GREEN,
                Theme.icon("/images/ui/icon_play.png", 22), onResume));
        buttons.add(Theme.button("Regeln", 'R', Theme.ACCENT_BLUE,
                Theme.icon("/images/ui/icon_rules.png", 22), onRules));
        buttons.add(Theme.button("Zum Hauptmenü", 'H', Theme.ACCENT_RED,
                Theme.icon("/images/ui/icon_exit.png", 22), onBack));
        card.add(buttons, BorderLayout.CENTER);
        return card;
    }

    private static String wrapReferenceHtml(GameStage stage) {
        StringBuilder html = new StringBuilder("<html><div><b>Heute gültig:</b> ");
        String[] lines = stage.referenceSummary().split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String line = i == 0 && lines[i].startsWith("Event: ")
                    ? lines[i].substring("Event: ".length()) : lines[i];
            if (i > 0) {
                html.append(line.startsWith("Code-Start") ? " &bull; " : "<br>");
            }
            html.append(Theme.escapeHtml(line));
        }
        return html.append("</div></html>").toString();
    }

    private static String wrapFeatureHtml(String rawValue) {
        StringBuilder html = new StringBuilder("<html><div style='width:148px;'>");
        for (String word : rawValue.split(" ", -1)) {
            if (html.charAt(html.length() - 1) != '>') {
                html.append(' ');
            }
            html.append(word.length() <= MAX_TOKEN_CHARS ? Theme.escapeHtml(word) : wrapLongToken(word));
        }
        return html.append("</div></html>").toString();
    }

    private static String wrapLongToken(String token) {
        StringBuilder out = new StringBuilder();
        int lineLen = 0;
        for (String seg : token.split("(?<=[/@\\-.?&])")) {
            if (lineLen > 0 && lineLen + seg.length() > MAX_TOKEN_CHARS) {
                out.append("<br>");
                lineLen = 0;
            }
            out.append(Theme.escapeHtml(seg));
            lineLen += seg.length();
        }
        return out.toString();
    }
}
