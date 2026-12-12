package de.gatekeeper.ui;

import de.gatekeeper.domain.AdmissionDecision;
import de.gatekeeper.domain.ControlCase;
import de.gatekeeper.domain.FeatureType;
import de.gatekeeper.domain.GameRound;
import de.gatekeeper.domain.GameSession;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.TicketFeature;
import de.gatekeeper.ui.AssetLoader.ImageAsset;
import de.gatekeeper.ui.PixelTheme.PixelImagePanel;
import de.gatekeeper.ui.UiControls.HeaderBar;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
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
    private static final Font TICKET_FEATURE_FONT = PixelTheme.font(16f);
    private static final Font REFERENCE_FONT = PixelTheme.font(15f);
    private static final int FEATURE_VALUE_MAX_TOKEN_CHARS = 26;
    private static final ImageAsset[] FAN_SPRITES = {
            ImageAsset.FAN_CASUAL_01,
            ImageAsset.FAN_CASUAL_02,
            ImageAsset.FAN_SUPPORTER_03,
            ImageAsset.FAN_JERSEY_04,
            ImageAsset.FAN_CAP_05,
            ImageAsset.FAN_SENIOR_06,
            ImageAsset.FAN_VIP_09,
            ImageAsset.FAN_BEANIE_07,
            ImageAsset.FAN_SCARF_08
    };

    private final AssetLoader assets;
    private final JLabel headerTitleLabel;
    private final JLabel timeBox;
    private final JLabel fanHeaderLabel = new JLabel("Fan", SwingConstants.CENTER);
    private final PixelImagePanel fanScene;
    private final JLabel fanDialogLabel = new JLabel("", SwingConstants.CENTER);
    private final Map<FeatureType, JLabel> featureValueLabels = new EnumMap<>(FeatureType.class);
    private final GameplayHudBar hudBar;

    public GameView(AssetLoader assets,
                    GameSession session,
                    Consumer<AdmissionDecision> onDecision,
                    Runnable onBack,
                    Runnable onRules,
                    Runnable onPause,
                    Runnable onToggleSound,
                    BooleanSupplier isSoundEnabled) {
        this.assets = Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(onDecision, "onDecision");
        Objects.requireNonNull(onBack, "onBack");
        Objects.requireNonNull(onRules, "onRules");
        Objects.requireNonNull(onPause, "onPause");
        Objects.requireNonNull(onToggleSound, "onToggleSound");
        Objects.requireNonNull(isSoundEnabled, "isSoundEnabled");

        GameStage stage = session.stage();
        UiControls.configureScreen(this, 12, 12, 16);

        this.timeBox = UiControls.timeBox(assets, stage.getTimeLimitPerTicketSeconds());
        HeaderBar header = UiControls.mockupHeaderWithTitle(
                stage.getDisplayName() + " - Runde 1/" + stage.getControlCaseCount(),
                timeBox);
        this.headerTitleLabel = header.title();
        add(header.panel(), BorderLayout.NORTH);

        this.fanScene = new PixelImagePanel(
                assets.loadStageBackground(stage),
                assets.load(ImageAsset.FAN_CASUAL_01));

        JPanel workspace = new JPanel(new GridLayout(1, 2, 14, 0));
        workspace.setOpaque(false);
        workspace.add(buildFanPanel());
        workspace.add(buildTerminalPanel(stage, onDecision));
        add(workspace, BorderLayout.CENTER);

        this.hudBar = new GameplayHudBar(
                assets,
                stage.getStartingLives(),
                onRules,
                onPause,
                onToggleSound,
                isSoundEnabled,
                onBack);
        add(hudBar, BorderLayout.SOUTH);
        UiControls.bindEscape(this, "pause", onPause);
    }

    public void updateFromState(GameRound round, ControlCase controlCase) {
        Objects.requireNonNull(round, "round");
        Objects.requireNonNull(controlCase, "controlCase");
        GameStage stage = round.getStage();

        headerTitleLabel.setText(
                stage.getDisplayName() + " - Runde " + round.getCurrentTicketNumber() + "/" + stage.getControlCaseCount());

        int remainingSeconds = Math.max(0, round.getTicketTimer().getRemainingTimeSeconds());
        timeBox.setText(UiControls.formatTime(remainingSeconds));
        timeBox.setForeground(remainingSeconds <= 5 ? PixelTheme.ACCENT_RED : PixelTheme.ACCENT_AMBER);

        fanHeaderLabel.setText("Fan: " + controlCase.fan().name());
        ImageAsset fanSprite = selectFanSprite(controlCase, stage, round.getCurrentTicketNumber());
        fanScene.setImages(assets.loadStageBackground(stage), assets.load(fanSprite));
        fanDialogLabel.setText("<html><div style='width:280px; text-align:center;'>"
                + "„" + UiControls.escapeHtml(controlCase.dialog()) + "“</div></html>");

        for (FeatureType type : stage.getRequiredFeatureTypes()) {
            JLabel valueLabel = featureValueLabels.get(type);
            if (valueLabel == null) {
                continue;
            }
            TicketFeature feature = controlCase.ticket().getFeature(type);
            if (feature == null) {
                valueLabel.setText("— (fehlt)");
                valueLabel.setForeground(PixelTheme.TEXT_MUTED);
            } else {
                valueLabel.setText(wrapFeatureHtml(feature.value()));
                valueLabel.setForeground(PixelTheme.TEXT_LIGHT);
            }
        }

        hudBar.update(round.getScore(), round.getRemainingLives());
    }

    private JPanel buildFanPanel() {
        JPanel panel = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, PixelTheme.BORDER_MUTED);
        fanHeaderLabel.setFont(PixelTheme.FONT_HEADING);
        fanHeaderLabel.setForeground(PixelTheme.TEXT_LIGHT);
        panel.add(fanHeaderLabel, BorderLayout.NORTH);

        fanScene.setBorder(BorderFactory.createLineBorder(PixelTheme.BORDER_DARK, 3));
        panel.add(fanScene, BorderLayout.CENTER);

        fanDialogLabel.setFont(PixelTheme.FONT_BODY);
        fanDialogLabel.setOpaque(true);
        fanDialogLabel.setBackground(PixelTheme.BG_CARD);
        fanDialogLabel.setForeground(PixelTheme.TEXT_DARK);
        fanDialogLabel.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 10, 12));
        panel.add(fanDialogLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTerminalPanel(GameStage stage, Consumer<AdmissionDecision> onDecision) {
        JPanel panel = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, PixelTheme.BORDER_ACCENT);
        JLabel header = new JLabel("Kontrollterminal", SwingConstants.CENTER);
        header.setFont(PixelTheme.FONT_HEADING);
        header.setForeground(PixelTheme.TEXT_LIGHT);
        panel.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);

        JPanel ticketStage = UiControls.cardPanel(
                new GridBagLayout(), PixelTheme.BG_SURFACE, PixelTheme.BORDER_MUTED);
        ticketStage.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_MUTED, 10, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 2, 0, 14);
        ticketStage.add(buildTicketPreviewColumn(stage), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);
        ticketStage.add(buildFeatureList(stage), gbc);
        center.add(ticketStage, BorderLayout.CENTER);

        JLabel referenceBanner = new JLabel(wrapReferenceHtml(stage), SwingConstants.LEFT);
        referenceBanner.setFont(REFERENCE_FONT);
        referenceBanner.setOpaque(true);
        referenceBanner.setBackground(PixelTheme.BG_CARD);
        referenceBanner.setForeground(PixelTheme.TEXT_DARK);
        referenceBanner.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 6, 8));
        center.add(referenceBanner, BorderLayout.SOUTH);

        panel.add(center, BorderLayout.CENTER);
        panel.add(buildDecisionButtons(onDecision), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTicketPreviewColumn(GameStage stage) {
        ImageAsset template = switch (stage) {
            case OBERLIGA -> ImageAsset.TICKET_PAPER;
            case REGIONALLIGA -> ImageAsset.TICKET_SMARTPHONE;
            case BUNDESLIGA -> ImageAsset.TICKET_SECURITY_BADGE;
        };
        JPanel column = new JPanel(new BorderLayout(0, 8));
        column.setOpaque(false);

        Dimension previewSize = stage == GameStage.OBERLIGA
                ? new Dimension(108, 76)
                : new Dimension(94, 112);
        PixelImagePanel preview = new PixelImagePanel(assets.load(template));
        preview.setPreferredSize(previewSize);
        preview.setMinimumSize(previewSize);
        column.add(preview, BorderLayout.CENTER);

        if (stage.supportsTerminalDisruption()) {
            JPanel badges = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
            badges.setOpaque(false);
            badges.add(new JLabel(assets.loadIcon(ImageAsset.HOLOGRAM_SEAL, 30)));
            column.add(badges, BorderLayout.SOUTH);
        }
        column.setMinimumSize(column.getPreferredSize());
        return column;
    }

    private JPanel buildFeatureList(GameStage stage) {
        JPanel list = new JPanel(new GridBagLayout());
        list.setOpaque(false);

        Font featureFont = stage == GameStage.OBERLIGA ? PixelTheme.font(17f) : TICKET_FEATURE_FONT;
        int verticalPad = stage == GameStage.OBERLIGA ? 5 : 2;

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(verticalPad, 0, verticalPad, 8);

        for (FeatureType type : stage.getRequiredFeatureTypes()) {
            gbc.gridx = 0;
            gbc.weightx = 0.0;
            gbc.fill = GridBagConstraints.NONE;
            JLabel keyLabel = new JLabel(type.getDisplayName() + ":");
            keyLabel.setFont(featureFont);
            keyLabel.setForeground(PixelTheme.BORDER_ACCENT);
            list.add(keyLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            JLabel valueLabel = new JLabel();
            valueLabel.setFont(featureFont);
            valueLabel.setForeground(PixelTheme.TEXT_LIGHT);
            featureValueLabels.put(type, valueLabel);
            list.add(valueLabel, gbc);

            gbc.gridy++;
        }
        return list;
    }

    private JPanel buildDecisionButtons(Consumer<AdmissionDecision> onDecision) {
        JPanel decisions = new JPanel(new GridBagLayout());
        decisions.setOpaque(false);

        JButton allow = UiControls.button(
                "Einlass gewähren", 'E', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_ALLOW, 20),
                () -> onDecision.accept(AdmissionDecision.ADMIT));
        allow.setIconTextGap(8);

        JButton reject = UiControls.button(
                "Abweisen", 'A', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_REJECT, 20),
                () -> onDecision.accept(AdmissionDecision.REJECT));
        reject.setIconTextGap(8);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.58;
        gbc.insets = new Insets(0, 0, 0, 5);
        decisions.add(allow, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.42;
        gbc.insets = new Insets(0, 5, 0, 0);
        decisions.add(reject, gbc);
        return decisions;
    }

    private static ImageAsset selectFanSprite(ControlCase controlCase, GameStage stage, int ticketNumber) {
        if (controlCase.fan().name().startsWith("Techniker")) {
            return ImageAsset.TECHNICIAN_SUSPICIOUS;
        }
        int index = Math.floorMod(stage.ordinal() * 3 + Math.max(0, ticketNumber - 1), FAN_SPRITES.length);
        return FAN_SPRITES[index];
    }

    private static String wrapReferenceHtml(GameStage stage) {
        StringBuilder html = new StringBuilder("<html><div><b>Heute gültig:</b> ");
        String[] lines = stage.getReferenceSummary().split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String line = i == 0 && lines[i].startsWith("Event: ")
                    ? lines[i].substring("Event: ".length())
                    : lines[i];
            if (i > 0) {
                html.append(line.startsWith("Code-Start") ? " &bull; " : "<br>");
            }
            html.append(UiControls.escapeHtml(line));
        }
        return html.append("</div></html>").toString();
    }

    private static String wrapFeatureHtml(String rawValue) {
        String[] words = rawValue.split(" ", -1);
        StringBuilder html = new StringBuilder("<html><div style='width:148px;'>");
        for (int i = 0; i < words.length; i++) {
            if (i > 0) {
                html.append(' ');
            }
            html.append(wrapLongToken(words[i]));
        }
        return html.append("</div></html>").toString();
    }

    private static String wrapLongToken(String token) {
        if (token.length() <= FEATURE_VALUE_MAX_TOKEN_CHARS) {
            return UiControls.escapeHtml(token);
        }
        StringBuilder out = new StringBuilder();
        int currentLen = 0;
        int start = 0;
        for (int i = 0; i < token.length(); i++) {
            char ch = token.charAt(i);
            boolean isDelimiter = ch == '/' || ch == '@' || ch == '-' || ch == '.' || ch == '?' || ch == '&';
            if (isDelimiter && ch == '/' && i + 1 < token.length() && token.charAt(i + 1) == '/') {
                i++;
            }
            if (!isDelimiter && i < token.length() - 1) {
                continue;
            }
            String segment = token.substring(start, i + 1);
            start = i + 1;
            if (currentLen > 0 && currentLen + segment.length() > FEATURE_VALUE_MAX_TOKEN_CHARS) {
                out.append("<br>");
                currentLen = 0;
            }
            for (int offset = 0; offset < segment.length(); offset += FEATURE_VALUE_MAX_TOKEN_CHARS) {
                if (offset > 0) {
                    out.append("<br>");
                    currentLen = 0;
                }
                String chunk = segment.substring(offset, Math.min(segment.length(), offset + FEATURE_VALUE_MAX_TOKEN_CHARS));
                out.append(UiControls.escapeHtml(chunk));
                currentLen += chunk.length();
            }
        }
        return out.toString();
    }
}
