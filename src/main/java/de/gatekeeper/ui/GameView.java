package de.gatekeeper.ui;

import de.gatekeeper.domain.FeatureType;
import de.gatekeeper.domain.GameSession;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.ui.AssetLoader.ImageAsset;
import de.gatekeeper.ui.AssetLoader.SoundEffect;
import de.gatekeeper.ui.PixelTheme.PixelImagePanel;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class GameView extends JPanel {
    private static final Font TICKET_FEATURE_FONT = PixelTheme.font(21f);

    public GameView(GameSession session,
                    Runnable onBack,
                    Runnable onRules,
                    Runnable onPause,
                    Runnable onToggleSound,
                    BooleanSupplier isSoundEnabled) {
        this(new AssetLoader(), null, session, onBack, onRules, onPause, onToggleSound, isSoundEnabled);
    }

    public GameView(AssetLoader assets,
                    SoundPlayer soundPlayer,
                    GameSession session,
                    Runnable onBack,
                    Runnable onRules,
                    Runnable onPause,
                    Runnable onToggleSound,
                    BooleanSupplier isSoundEnabled) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(session, "session");
        Objects.requireNonNull(onBack, "onBack");
        Objects.requireNonNull(onRules, "onRules");
        Objects.requireNonNull(onPause, "onPause");
        Objects.requireNonNull(isSoundEnabled, "isSoundEnabled");

        GameStage stage = session.stage();
        setBackground(PixelTheme.BG_DARK);
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel timeBox = buildTimeBox(assets, stage);
        add(UiControls.mockupHeader(
                stage.getDisplayName() + " - Runde 1/" + stage.getControlCaseCount(),
                timeBox), BorderLayout.NORTH);

        JPanel workspace = new JPanel(new GridLayout(1, 2, 14, 0));
        workspace.setOpaque(false);
        workspace.add(buildFanPanel(assets, stage));
        workspace.add(buildTerminalPanel(assets, soundPlayer, stage));
        add(workspace, BorderLayout.CENTER);

        add(buildBottomBar(assets, stage, onBack, onRules, onPause, onToggleSound, isSoundEnabled),
                BorderLayout.SOUTH);
        UiControls.bindEscape(this, "pause", onPause);
    }

    private static JLabel buildTimeBox(AssetLoader assets, GameStage stage) {
        JLabel timeBox = new JLabel(
                "Zeit: 00:" + twoDigits(stage.getTimeLimitPerTicketSeconds()),
                assets.loadIcon(ImageAsset.ICON_CLOCK, 20),
                SwingConstants.CENTER);
        timeBox.setFont(PixelTheme.FONT_HUD);
        timeBox.setForeground(PixelTheme.ACCENT_AMBER);
        timeBox.setBackground(PixelTheme.BG_SURFACE);
        timeBox.setOpaque(true);
        timeBox.setIconTextGap(8);
        timeBox.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 4, 10));
        return timeBox;
    }

    private static JPanel buildFanPanel(AssetLoader assets, GameStage stage) {
        JPanel panel = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, PixelTheme.BORDER_MUTED);
        JLabel header = new JLabel("Fan", SwingConstants.CENTER);
        header.setFont(PixelTheme.FONT_HEADING);
        header.setForeground(PixelTheme.TEXT_LIGHT);
        panel.add(header, BorderLayout.NORTH);

        ImageAsset fanSprite = switch (stage) {
            case OBERLIGA -> ImageAsset.FAN_CASUAL_01;
            case REGIONALLIGA -> ImageAsset.FAN_CASUAL_02;
            case BUNDESLIGA -> ImageAsset.TECHNICIAN_SUSPICIOUS;
        };
        PixelImagePanel scene = new PixelImagePanel(assets.loadStageBackground(stage), assets.load(fanSprite));
        scene.setBorder(BorderFactory.createLineBorder(PixelTheme.BORDER_DARK, 3));
        panel.add(scene, BorderLayout.CENTER);

        String quote = stage == GameStage.BUNDESLIGA
                ? "„Technik-Check! Kurz mein USB-Update?“"
                : "„Hier ist mein Ticket“";
        JLabel dialog = new JLabel("<html><div style='text-align:center;'>" + quote + "</div></html>",
                SwingConstants.CENTER);
        dialog.setFont(PixelTheme.FONT_BODY);
        dialog.setOpaque(true);
        dialog.setBackground(PixelTheme.BG_CARD);
        dialog.setForeground(PixelTheme.TEXT_DARK);
        dialog.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 10, 12));
        panel.add(dialog, BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel buildTerminalPanel(AssetLoader assets, SoundPlayer soundPlayer, GameStage stage) {
        JPanel panel = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, PixelTheme.BORDER_ACCENT);
        JLabel header = new JLabel("Kontrollterminal", SwingConstants.CENTER);
        header.setFont(PixelTheme.FONT_HEADING);
        header.setForeground(PixelTheme.TEXT_LIGHT);
        panel.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);

        JPanel ticketStage = UiControls.cardPanel(
                new BorderLayout(12, 0), PixelTheme.BG_SURFACE, PixelTheme.BORDER_MUTED);
        ticketStage.add(buildTicketPreviewColumn(assets, stage), BorderLayout.WEST);
        ticketStage.add(buildFeatureList(stage), BorderLayout.CENTER);
        center.add(ticketStage, BorderLayout.CENTER);

        JLabel feedback = new JLabel(
                "<html><div style='text-align:center;'>Ticketmerkmale prüfen und Entscheidung wählen…</div></html>",
                SwingConstants.CENTER);
        feedback.setFont(PixelTheme.FONT_BODY);
        feedback.setOpaque(true);
        feedback.setBackground(PixelTheme.BG_CARD);
        feedback.setForeground(PixelTheme.TEXT_DARK);
        feedback.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_MUTED, 8, 10));
        feedback.setPreferredSize(new Dimension(0, 58));
        center.add(feedback, BorderLayout.SOUTH);
        panel.add(center, BorderLayout.CENTER);

        panel.add(buildDecisionButtons(assets, soundPlayer, feedback), BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel buildTicketPreviewColumn(AssetLoader assets, GameStage stage) {
        ImageAsset template = switch (stage) {
            case OBERLIGA -> ImageAsset.TICKET_PAPER;
            case REGIONALLIGA -> ImageAsset.TICKET_SMARTPHONE;
            case BUNDESLIGA -> ImageAsset.TICKET_SECURITY_BADGE;
        };
        JPanel column = new JPanel(new BorderLayout(0, 8));
        column.setOpaque(false);

        PixelImagePanel preview = new PixelImagePanel(assets.load(template));
        preview.setPreferredSize(new Dimension(118, 148));
        column.add(preview, BorderLayout.CENTER);

        if (stage.supportsTerminalDisruption()) {
            JPanel badges = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
            badges.setOpaque(false);
            badges.add(new JLabel(assets.loadIcon(ImageAsset.HOLOGRAM_SEAL, 38)));
            badges.add(new JLabel(assets.loadIcon(ImageAsset.ICON_USB_WARNING, 32)));
            column.add(badges, BorderLayout.SOUTH);
        }
        return column;
    }

    private static JPanel buildFeatureList(GameStage stage) {
        JPanel list = new JPanel(new GridBagLayout());
        list.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.VERTICAL;
        JPanel topSpacer = new JPanel();
        topSpacer.setOpaque(false);
        list.add(topSpacer, gbc);

        gbc.gridwidth = 1;
        gbc.weighty = 0.0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 0, 4, 10);

        for (FeatureType type : stage.getRequiredFeatureTypes()) {
            gbc.gridx = 0;
            gbc.weightx = 0.0;
            gbc.fill = GridBagConstraints.NONE;
            JLabel keyLabel = new JLabel(featureLabel(type) + ":");
            keyLabel.setFont(TICKET_FEATURE_FONT);
            keyLabel.setForeground(PixelTheme.BORDER_ACCENT);
            list.add(keyLabel, gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            JLabel valueLabel = new JLabel(sampleFeatureValue(stage, type));
            valueLabel.setFont(TICKET_FEATURE_FONT);
            valueLabel.setForeground(PixelTheme.TEXT_LIGHT);
            list.add(valueLabel, gbc);

            gbc.gridy++;
        }

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.VERTICAL;
        JPanel bottomSpacer = new JPanel();
        bottomSpacer.setOpaque(false);
        list.add(bottomSpacer, gbc);
        return list;
    }

    private static JPanel buildDecisionButtons(AssetLoader assets, SoundPlayer soundPlayer, JLabel feedback) {
        JPanel decisions = new JPanel(new GridBagLayout());
        decisions.setOpaque(false);

        JButton allow = UiControls.button(
                "Einlass gewähren", 'E', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_ALLOW, 20), () -> {
                    if (soundPlayer != null) {
                        soundPlayer.playEffect(SoundEffect.SCAN_OK);
                    }
                    feedback.setBorder(PixelTheme.pixelBorder(
                            PixelTheme.BORDER_DARK, PixelTheme.ACCENT_GREEN, 8, 10));
                    feedback.setText(
                            "<html><div style='text-align:center;'><b>SCAN OK:</b> Einlass gewähren gewählt.</div></html>");
                });
        allow.setIconTextGap(8);

        JButton reject = UiControls.button(
                "Abweisen", 'A', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_REJECT, 20), () -> {
                    if (soundPlayer != null) {
                        soundPlayer.playEffect(SoundEffect.SCAN_ERROR);
                    }
                    feedback.setBorder(PixelTheme.pixelBorder(
                            PixelTheme.BORDER_DARK, PixelTheme.ACCENT_RED, 8, 10));
                    feedback.setText(
                            "<html><div style='text-align:center;'><b>ABGEWIESEN:</b> Zutritt verweigert gewählt.</div></html>");
                });
        reject.setIconTextGap(8);

        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = 0;
        left.weightx = 0.58;
        left.fill = GridBagConstraints.HORIZONTAL;
        left.insets = new Insets(0, 0, 0, 5);
        decisions.add(allow, left);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = 0;
        right.weightx = 0.42;
        right.fill = GridBagConstraints.HORIZONTAL;
        right.insets = new Insets(0, 5, 0, 0);
        decisions.add(reject, right);

        return decisions;
    }

    private static JPanel buildBottomBar(AssetLoader assets,
                                         GameStage stage,
                                         Runnable onBack,
                                         Runnable onRules,
                                         Runnable onPause,
                                         Runnable onToggleSound,
                                         BooleanSupplier isSoundEnabled) {
        JPanel bar = UiControls.cardPanel(new BorderLayout(10, 0), PixelTheme.BG_PANEL, PixelTheme.BORDER_MUTED);
        bar.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_MUTED, 8, 12));

        JLabel score = new JLabel("Punkte: 0");
        score.setFont(PixelTheme.FONT_HUD);
        score.setForeground(PixelTheme.ACCENT_AMBER);
        bar.add(score, BorderLayout.WEST);

        JPanel hearts = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        hearts.setOpaque(false);
        ImageIcon heartIcon = assets.loadIcon(ImageAsset.ICON_HEART_FULL, 26);
        for (int i = 0; i < stage.getStartingLives(); i++) {
            hearts.add(new JLabel(heartIcon));
        }
        bar.add(hearts, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        actions.add(compactActionButton("Regeln", 'R', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_RULES, 18), null, onRules));
        actions.add(compactActionButton("Pause", 'P', PixelTheme.ACCENT_AMBER,
                assets.loadIcon(ImageAsset.ICON_PAUSE, 18), null, onPause));

        JButton sound = compactActionButton(
                soundLabel(isSoundEnabled), 'T', PixelTheme.BG_SURFACE,
                soundIcon(assets, isSoundEnabled), null, null);
        sound.addActionListener(event -> {
            if (onToggleSound != null) {
                onToggleSound.run();
                sound.setText(soundLabel(isSoundEnabled));
                sound.setIcon(soundIcon(assets, isSoundEnabled));
            }
        });
        actions.add(sound);

        actions.add(compactActionButton("Menü", 'M', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_EXIT, 18),
                "Zum Hauptmenü (beendet die laufende Runde)", onBack));

        bar.add(actions, BorderLayout.EAST);
        return bar;
    }

    private static JButton compactActionButton(String label,
                                               char mnemonic,
                                               Color bg,
                                               ImageIcon icon,
                                               String tooltip,
                                               Runnable action) {
        JButton button = UiControls.button(label, mnemonic, bg, icon, tooltip, action);
        button.setIconTextGap(6);
        button.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, brighten(bg), 6, 10));
        return button;
    }

    private static Color brighten(Color c) {
        return new Color(
                Math.min(255, c.getRed() + 45),
                Math.min(255, c.getGreen() + 45),
                Math.min(255, c.getBlue() + 45));
    }

    private static String featureLabel(FeatureType type) {
        return switch (type) {
            case EVENT -> "Event";
            case DATE -> "Datum";
            case BARCODE_QR_CODE -> "Barcode";
            case SENDER -> "Absender";
            case URL -> "URL";
            case SECURITY_FEATURE -> "Sicherheit";
        };
    }

    private static String sampleFeatureValue(GameStage stage, FeatureType type) {
        return switch (type) {
            case EVENT -> switch (stage) {
                case OBERLIGA -> "FC Entenhausen";
                case REGIONALLIGA -> "Stadion-Derby";
                case BUNDESLIGA -> "Pokalfinale";
            };
            case DATE -> "18. Oktober 2026";
            case BARCODE_QR_CODE -> switch (stage) {
                case OBERLIGA -> "GK-1042-OK";
                case REGIONALLIGA -> "QR-4821-OK";
                case BUNDESLIGA -> "SEC-9012-OK";
            };
            case SENDER -> stage == GameStage.BUNDESLIGA ? "technik@arena.de" : "info@verein.de";
            case URL -> stage == GameStage.BUNDESLIGA ? "arena.de/check" : "verein.de/ticket";
            case SECURITY_FEATURE -> "Hologramm + USB";
        };
    }

    private static String twoDigits(int value) {
        return String.format("%02d", value);
    }

    private static String soundLabel(BooleanSupplier isSoundEnabled) {
        return isSoundEnabled.getAsBoolean() ? "Ton: An" : "Ton: Aus";
    }

    private static ImageIcon soundIcon(AssetLoader assets, BooleanSupplier isSoundEnabled) {
        return assets.loadIcon(
                isSoundEnabled.getAsBoolean() ? ImageAsset.ICON_SOUND_ON : ImageAsset.ICON_SOUND_OFF, 18);
    }
}
