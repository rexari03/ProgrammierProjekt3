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
    private static final int MAX_TOKEN_CHARS = 26;
    private static final ImageAsset[] FAN_SPRITES = {
            ImageAsset.FAN_CASUAL_01, ImageAsset.FAN_CASUAL_02, ImageAsset.FAN_SUPPORTER_03,
            ImageAsset.FAN_JERSEY_04, ImageAsset.FAN_CAP_05, ImageAsset.FAN_SENIOR_06,
            ImageAsset.FAN_VIP_09, ImageAsset.FAN_BEANIE_07, ImageAsset.FAN_SCARF_08
    };

    private final AssetLoader assets;
    private final JLabel headerTitleLabel;
    private final JLabel timeBox;
    private final JLabel fanHeaderLabel = UiControls.label("Fan", PixelTheme.FONT_HEADING, PixelTheme.TEXT_LIGHT);
    private final PixelImagePanel fanScene;
    private final JLabel fanDialogLabel = UiControls.label("", PixelTheme.FONT_BODY, PixelTheme.TEXT_DARK);
    private final Map<FeatureType, JLabel> featureValueLabels = new EnumMap<>(FeatureType.class);
    private final GameplayHudBar hudBar;

    public GameView(AssetLoader assets, GameSession session, Consumer<AdmissionDecision> onDecision,
                    Runnable onBack, Runnable onRules, Runnable onPause,
                    Runnable onToggleSound, BooleanSupplier isSoundEnabled) {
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
                stage.getDisplayName() + " - Runde 1/" + stage.getControlCaseCount(), timeBox);
        this.headerTitleLabel = header.title();
        add(header.panel(), BorderLayout.NORTH);

        this.fanScene = new PixelImagePanel(assets.loadStageBackground(stage), assets.load(ImageAsset.FAN_CASUAL_01));
        JPanel workspace = UiControls.transparentPanel(new GridLayout(1, 2, 14, 0));
        workspace.add(buildFanPanel());
        workspace.add(buildTerminalPanel(stage, onDecision));
        add(workspace, BorderLayout.CENTER);

        this.hudBar = new GameplayHudBar(assets, stage.getStartingLives(),
                onRules, onPause, onToggleSound, isSoundEnabled, onBack);
        add(hudBar, BorderLayout.SOUTH);
        UiControls.bindEscape(this, "pause", onPause);
    }

    public void updateFromState(GameRound round, ControlCase controlCase) {
        Objects.requireNonNull(round, "round");
        Objects.requireNonNull(controlCase, "controlCase");
        GameStage stage = round.getStage();

        headerTitleLabel.setText(stage.getDisplayName() + " - Runde "
                + round.getCurrentTicketNumber() + "/" + stage.getControlCaseCount());
        int remaining = Math.max(0, round.getTicketTimer().getRemainingTimeSeconds());
        timeBox.setText(UiControls.formatTime(remaining));
        timeBox.setForeground(remaining <= 5 ? PixelTheme.ACCENT_RED : PixelTheme.ACCENT_AMBER);

        fanHeaderLabel.setText("Fan: " + controlCase.fan().name());
        fanScene.setImages(assets.loadStageBackground(stage),
                assets.load(selectFanSprite(controlCase, stage, round.getCurrentTicketNumber())));
        fanDialogLabel.setText(UiControls.htmlBlock("„" + controlCase.dialog() + "“", 280, true));

        for (FeatureType type : stage.getRequiredFeatureTypes()) {
            JLabel valueLabel = featureValueLabels.get(type);
            if (valueLabel == null) {
                continue;
            }
            TicketFeature feature = controlCase.ticket().getFeature(type);
            valueLabel.setText(feature == null ? "— (fehlt)" : wrapFeatureHtml(feature.value()));
            valueLabel.setForeground(feature == null ? PixelTheme.TEXT_MUTED : PixelTheme.TEXT_LIGHT);
        }
        hudBar.update(round.getScore(), round.getRemainingLives());
    }

    private JPanel buildFanPanel() {
        JPanel panel = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, PixelTheme.BORDER_MUTED);
        panel.add(fanHeaderLabel, BorderLayout.NORTH);
        fanScene.setBorder(BorderFactory.createLineBorder(PixelTheme.BORDER_DARK, 3));
        panel.add(fanScene, BorderLayout.CENTER);
        fanDialogLabel.setOpaque(true);
        fanDialogLabel.setBackground(PixelTheme.BG_CARD);
        fanDialogLabel.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 10, 12));
        panel.add(fanDialogLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTerminalPanel(GameStage stage, Consumer<AdmissionDecision> onDecision) {
        JPanel panel = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, PixelTheme.BORDER_ACCENT);
        panel.add(UiControls.label("Kontrollterminal", PixelTheme.FONT_HEADING, PixelTheme.TEXT_LIGHT), BorderLayout.NORTH);

        JPanel center = UiControls.transparentPanel(new BorderLayout(0, 10));
        JPanel ticketStage = UiControls.cardPanel(
                new GridBagLayout(), PixelTheme.BG_SURFACE, PixelTheme.BORDER_MUTED, 10, 12);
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

        JLabel referenceBanner = UiControls.label(wrapReferenceHtml(stage),
                PixelTheme.font(15f), PixelTheme.TEXT_DARK, SwingConstants.LEFT);
        referenceBanner.setOpaque(true);
        referenceBanner.setBackground(PixelTheme.BG_CARD);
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
        JPanel column = UiControls.transparentPanel(new BorderLayout(0, 8));
        Dimension previewSize = stage == GameStage.OBERLIGA ? new Dimension(108, 76) : new Dimension(94, 112);
        PixelImagePanel preview = new PixelImagePanel(assets.load(template));
        preview.setPreferredSize(previewSize);
        preview.setMinimumSize(previewSize);
        column.add(preview, BorderLayout.CENTER);

        if (stage.supportsTerminalDisruption()) {
            JPanel badges = UiControls.transparentPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
            badges.add(new JLabel(assets.loadIcon(ImageAsset.HOLOGRAM_SEAL, 30)));
            column.add(badges, BorderLayout.SOUTH);
        }
        column.setMinimumSize(column.getPreferredSize());
        return column;
    }

    private JPanel buildFeatureList(GameStage stage) {
        JPanel list = UiControls.transparentPanel(new GridBagLayout());
        Font featureFont = stage == GameStage.OBERLIGA ? PixelTheme.font(17f) : TICKET_FEATURE_FONT;
        int padY = stage == GameStage.OBERLIGA ? 5 : 2;
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(padY, 0, padY, 8);

        for (FeatureType type : stage.getRequiredFeatureTypes()) {
            gbc.gridx = 0;
            gbc.weightx = 0.0;
            gbc.fill = GridBagConstraints.NONE;
            list.add(UiControls.label(type.getDisplayName() + ":", featureFont,
                    PixelTheme.BORDER_ACCENT, SwingConstants.LEFT), gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            JLabel valueLabel = UiControls.label("", featureFont, PixelTheme.TEXT_LIGHT, SwingConstants.LEFT);
            featureValueLabels.put(type, valueLabel);
            list.add(valueLabel, gbc);
            gbc.gridy++;
        }
        return list;
    }

    private JPanel buildDecisionButtons(Consumer<AdmissionDecision> onDecision) {
        JPanel decisions = UiControls.transparentPanel(new GridBagLayout());
        JButton allow = UiControls.button("Einlass gewähren", 'E', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_ALLOW, 20), () -> onDecision.accept(AdmissionDecision.ADMIT));
        JButton reject = UiControls.button("Abweisen", 'A', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_REJECT, 20), () -> onDecision.accept(AdmissionDecision.REJECT));
        allow.setIconTextGap(8);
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
        return FAN_SPRITES[Math.floorMod(stage.ordinal() * 3 + Math.max(0, ticketNumber - 1), FAN_SPRITES.length)];
    }

    private static String wrapReferenceHtml(GameStage stage) {
        StringBuilder html = new StringBuilder("<html><div><b>Heute gültig:</b> ");
        String[] lines = stage.getReferenceSummary().split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String line = i == 0 && lines[i].startsWith("Event: ")
                    ? lines[i].substring("Event: ".length()) : lines[i];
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
        if (token.length() <= MAX_TOKEN_CHARS) {
            return UiControls.escapeHtml(token);
        }
        StringBuilder out = new StringBuilder();
        int currentLen = 0;
        int start = 0;
        for (int i = 0; i < token.length(); i++) {
            char ch = token.charAt(i);
            boolean delim = ch == '/' || ch == '@' || ch == '-' || ch == '.' || ch == '?' || ch == '&';
            if (delim && ch == '/' && i + 1 < token.length() && token.charAt(i + 1) == '/') {
                i++;
            }
            if (!delim && i < token.length() - 1) {
                continue;
            }
            String segment = token.substring(start, i + 1);
            start = i + 1;
            if (currentLen > 0 && currentLen + segment.length() > MAX_TOKEN_CHARS) {
                out.append("<br>");
                currentLen = 0;
            }
            for (int off = 0; off < segment.length(); off += MAX_TOKEN_CHARS) {
                if (off > 0) {
                    out.append("<br>");
                    currentLen = 0;
                }
                String chunk = segment.substring(off, Math.min(segment.length(), off + MAX_TOKEN_CHARS));
                out.append(UiControls.escapeHtml(chunk));
                currentLen += chunk.length();
            }
        }
        return out.toString();
    }
}
