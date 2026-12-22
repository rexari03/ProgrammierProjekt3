package de.gatekeeper.ui;

import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class SettingsView extends JPanel {
    private final AssetLoader assets;
    private final BooleanSupplier isSoundEnabled;
    private final JCheckBox soundCheckBox = new JCheckBox("Spiel-Sounds & Stadion-Atmosphäre");
    private final JLabel soundIconLabel = new JLabel("", SwingConstants.CENTER);

    public SettingsView(BooleanSupplier isSoundEnabled, Runnable onToggleSound, Runnable onBack) {
        this(new AssetLoader(), isSoundEnabled, onToggleSound, onBack);
    }

    public SettingsView(AssetLoader assets, BooleanSupplier isSoundEnabled,
                        Runnable onToggleSound, Runnable onBack) {
        this.assets = Objects.requireNonNull(assets, "assets");
        this.isSoundEnabled = Objects.requireNonNull(isSoundEnabled, "isSoundEnabled");
        Objects.requireNonNull(onToggleSound, "onToggleSound");
        Objects.requireNonNull(onBack, "onBack");

        UiControls.configureScreen(this, 14, 16, 24);
        add(UiControls.mockupHeader("Einstellungen", null), BorderLayout.NORTH);

        JPanel card = UiControls.cardPanel(new BorderLayout(18, 14),
                PixelTheme.BG_PANEL, PixelTheme.BORDER_ACCENT, 22, 26);
        card.add(UiControls.label("Audio & Stadion-Ton", PixelTheme.FONT_HEADING,
                PixelTheme.TEXT_LIGHT, SwingConstants.LEFT), BorderLayout.NORTH);

        soundCheckBox.setMnemonic('T');
        soundCheckBox.setFont(PixelTheme.FONT_SUBTITLE);
        soundCheckBox.setForeground(PixelTheme.TEXT_LIGHT);
        soundCheckBox.setOpaque(false);
        soundCheckBox.setFocusPainted(true);
        soundCheckBox.setIconTextGap(12);
        soundCheckBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        soundCheckBox.addActionListener(event -> {
            onToggleSound.run();
            syncSound();
        });
        syncSound();

        JPanel toggleRow = UiControls.transparentPanel(new BorderLayout(16, 0));
        toggleRow.add(soundIconLabel, BorderLayout.WEST);
        toggleRow.add(soundCheckBox, BorderLayout.CENTER);
        card.add(toggleRow, BorderLayout.CENTER);
        card.add(UiControls.label("Aktiviert Soundeffekte beim Ticket-Check sowie die Stadion-Atmosphäre.",
                PixelTheme.FONT_BODY, PixelTheme.TEXT_MUTED, SwingConstants.LEFT), BorderLayout.SOUTH);

        add(UiControls.wrapCentered(card), BorderLayout.CENTER);
        add(UiControls.backFooter(assets, onBack), BorderLayout.SOUTH);
        UiControls.bindEscape(this, "back", onBack);
    }

    /**
     * Gleischt Checkbox und Icon mit dem aktuellen Ton-Zustand (z. B. nach Änderung im Spiel) ab.
     */
    public void syncSound() {
        boolean enabled = isSoundEnabled.getAsBoolean();
        soundCheckBox.setSelected(enabled);
        soundIconLabel.setIcon(assets.loadIcon(enabled ? ImageAsset.ICON_SOUND_ON : ImageAsset.ICON_SOUND_OFF, 36));
    }
}
