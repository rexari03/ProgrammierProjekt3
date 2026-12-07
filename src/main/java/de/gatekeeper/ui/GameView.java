package de.gatekeeper.ui;

import de.gatekeeper.domain.FeatureType;
import de.gatekeeper.domain.GameSession;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.ui.AssetLoader.ImageAsset;
import de.gatekeeper.ui.AssetLoader.SoundEffect;
import de.gatekeeper.ui.PixelTheme.PixelImagePanel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

public final class GameView extends JPanel {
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
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        add(buildStatusBar(assets, stage), BorderLayout.NORTH);

        JPanel workspace = new JPanel(new GridLayout(1, 2, 12, 0));
        workspace.setOpaque(false);
        workspace.add(buildFanPanel(assets, stage));
        workspace.add(buildTerminalPanel(assets, soundPlayer, stage));
        add(workspace, BorderLayout.CENTER);

        add(buildBottomBar(assets, onBack, onRules, onPause, onToggleSound, isSoundEnabled), BorderLayout.SOUTH);
        UiControls.bindEscape(this, "pause", onPause);
    }

    private static JPanel buildStatusBar(AssetLoader assets, GameStage stage) {
        JPanel bar = UiControls.cardPanel(new BorderLayout(12, 0), PixelTheme.BG_PANEL, PixelTheme.BORDER_ACCENT);
        JLabel left = new JLabel(String.format(
                "GATEKEEPER  |  %s  |  Runde 1/%d",
                stage.getDisplayName().toUpperCase(Locale.ROOT),
                stage.getControlCaseCount()));
        left.setFont(PixelTheme.FONT_HUD);
        left.setForeground(PixelTheme.TEXT_LIGHT);
        bar.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JLabel timer = new JLabel(
                String.format("00:%02d", stage.getTimeLimitPerTicketSeconds()),
                assets.loadIcon(ImageAsset.ICON_CLOCK, 22),
                SwingConstants.LEFT);
        timer.setFont(PixelTheme.FONT_HUD);
        timer.setForeground(PixelTheme.BORDER_ACCENT);
        right.add(timer);
        for (int i = 0; i < stage.getStartingLives(); i++) {
            right.add(new JLabel(assets.loadIcon(ImageAsset.ICON_HEART_FULL, 22)));
        }
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private static JPanel buildFanPanel(AssetLoader assets, GameStage stage) {
        JPanel panel = UiControls.cardPanel(new BorderLayout(0, 8), PixelTheme.BG_PANEL, PixelTheme.BORDER_MUTED);
        JLabel header = new JLabel("FAN / EINLASS", SwingConstants.CENTER);
        header.setFont(PixelTheme.FONT_SUBTITLE);
        header.setForeground(PixelTheme.BORDER_ACCENT);
        panel.add(header, BorderLayout.NORTH);

        ImageAsset fanSprite = switch (stage) {
            case OBERLIGA -> ImageAsset.FAN_CASUAL_01;
            case REGIONALLIGA -> ImageAsset.FAN_CASUAL_02;
            case BUNDESLIGA -> ImageAsset.TECHNICIAN_SUSPICIOUS;
        };
        panel.add(new PixelImagePanel(assets.loadStageBackground(stage), assets.load(fanSprite)),
                BorderLayout.CENTER);

        String quote = stage == GameStage.BUNDESLIGA
                ? "„Technik-Check! Kurz mein USB-Update einstecken?“"
                : "„Hallo! Hier ist mein Ticket für das Spiel.“";
        JLabel dialog = new JLabel(quote, SwingConstants.CENTER);
        dialog.setFont(PixelTheme.FONT_BODY);
        dialog.setOpaque(true);
        dialog.setBackground(PixelTheme.BG_CARD);
        dialog.setForeground(PixelTheme.TEXT_DARK);
        dialog.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 8, 10));
        panel.add(dialog, BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel buildTerminalPanel(AssetLoader assets, SoundPlayer soundPlayer, GameStage stage) {
        JPanel panel = UiControls.cardPanel(new BorderLayout(0, 10), PixelTheme.BG_PANEL, PixelTheme.BORDER_ACCENT);
        JLabel header = new JLabel("KONTROLLTERMINAL", SwingConstants.CENTER);
        header.setFont(PixelTheme.FONT_SUBTITLE);
        header.setForeground(PixelTheme.TEXT_LIGHT);
        panel.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);

        ImageAsset template = switch (stage) {
            case OBERLIGA -> ImageAsset.TICKET_PAPER;
            case REGIONALLIGA -> ImageAsset.TICKET_SMARTPHONE;
            case BUNDESLIGA -> ImageAsset.TICKET_SECURITY_BADGE;
        };
        JPanel ticketStage = UiControls.cardPanel(new BorderLayout(8, 0), PixelTheme.BG_SURFACE, PixelTheme.BORDER_MUTED);
        PixelImagePanel ticketPreview = new PixelImagePanel(assets.load(template));
        ticketPreview.setPreferredSize(new Dimension(240, 150));
        ticketStage.add(ticketPreview, BorderLayout.CENTER);
        if (stage.supportsTerminalDisruption()) {
            JPanel sealBox = new JPanel(new GridLayout(2, 1, 0, 6));
            sealBox.setOpaque(false);
            sealBox.add(new JLabel(assets.loadIcon(ImageAsset.HOLOGRAM_SEAL, 56)));
            sealBox.add(new JLabel(assets.loadIcon(ImageAsset.ICON_USB_WARNING, 36)));
            ticketStage.add(sealBox, BorderLayout.EAST);
        }
        center.add(ticketStage, BorderLayout.CENTER);

        String features = stage.getRequiredFeatureTypes().stream()
                .map(GameView::featureLabel)
                .collect(Collectors.joining(" · "));
        JLabel feedback = new JLabel(
                "<html><center><b>Prüfen:</b> " + features
                        + "<br><span style='color:#475569'>Entscheidung wählen…</span></center></html>",
                SwingConstants.CENTER);
        feedback.setFont(PixelTheme.FONT_BODY);
        feedback.setOpaque(true);
        feedback.setBackground(PixelTheme.BG_CARD);
        feedback.setForeground(PixelTheme.TEXT_DARK);
        feedback.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_MUTED, 8, 10));
        feedback.setPreferredSize(new Dimension(0, 84));
        center.add(feedback, BorderLayout.SOUTH);
        panel.add(center, BorderLayout.CENTER);

        JPanel decisions = new JPanel(new GridLayout(1, 2, 10, 0));
        decisions.setOpaque(false);
        decisions.add(UiControls.button("Einlass gewähren", 'E', PixelTheme.ACCENT_GREEN,
                assets.loadIcon(ImageAsset.ICON_ALLOW, 24), () -> {
                    if (soundPlayer != null) {
                        soundPlayer.playEffect(SoundEffect.SCAN_OK);
                    }
                    feedback.setText("<html><center><b>SCAN OK</b><br>Einlass gewähren gewählt.</center></html>");
                }));
        decisions.add(UiControls.button("Abweisen", 'A', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_REJECT, 24), () -> {
                    if (soundPlayer != null) {
                        soundPlayer.playEffect(SoundEffect.SCAN_ERROR);
                    }
                    feedback.setText("<html><center><b>ABGEWIESEN</b><br>Zutritt verweigert gewählt.</center></html>");
                }));
        panel.add(decisions, BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel buildBottomBar(AssetLoader assets,
                                         Runnable onBack,
                                         Runnable onRules,
                                         Runnable onPause,
                                         Runnable onToggleSound,
                                         BooleanSupplier isSoundEnabled) {
        JPanel bar = UiControls.cardPanel(new BorderLayout(12, 0), PixelTheme.BG_PANEL, PixelTheme.BORDER_MUTED);
        JLabel score = new JLabel("Punkte: 0");
        score.setFont(PixelTheme.FONT_HUD);
        score.setForeground(PixelTheme.ACCENT_AMBER);
        bar.add(score, BorderLayout.WEST);

        JPanel actions = new JPanel(new GridLayout(1, 4, 8, 0));
        actions.setOpaque(false);
        actions.add(UiControls.button("Regeln", 'R', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_RULES, 18), onRules));
        actions.add(UiControls.button("Pause", 'P', PixelTheme.ACCENT_AMBER,
                assets.loadIcon(ImageAsset.ICON_PAUSE, 18), onPause));
        JButton sound = UiControls.button(
                soundLabel(isSoundEnabled), 'T', PixelTheme.BG_SURFACE,
                soundIcon(assets, isSoundEnabled), null);
        sound.addActionListener(event -> {
            if (onToggleSound != null) {
                onToggleSound.run();
                sound.setText(soundLabel(isSoundEnabled));
                sound.setIcon(soundIcon(assets, isSoundEnabled));
            }
        });
        actions.add(sound);
        actions.add(UiControls.button("Zum Hauptmenü", 'H', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_EXIT, 18),
                "Die laufende Runde wird dabei beendet.", onBack));
        bar.add(actions, BorderLayout.EAST);
        return bar;
    }

    private static String featureLabel(FeatureType type) {
        return switch (type) {
            case EVENT -> "Event";
            case DATE -> "Datum";
            case BARCODE_QR_CODE -> "Code";
            case SENDER -> "Absender";
            case URL -> "URL";
            case SECURITY_FEATURE -> "Sicherheit";
        };
    }

    private static String soundLabel(BooleanSupplier isSoundEnabled) {
        return isSoundEnabled.getAsBoolean() ? "Ton: An" : "Ton: Aus";
    }

    private static javax.swing.ImageIcon soundIcon(AssetLoader assets, BooleanSupplier isSoundEnabled) {
        return assets.loadIcon(
                isSoundEnabled.getAsBoolean() ? ImageAsset.ICON_SOUND_ON : ImageAsset.ICON_SOUND_OFF, 18);
    }
}
