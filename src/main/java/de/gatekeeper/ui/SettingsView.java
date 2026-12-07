package de.gatekeeper.ui;

import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.GridBagLayout;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class SettingsView extends JPanel {
    public SettingsView(BooleanSupplier isSoundEnabled, Runnable onToggleSound, Runnable onBack) {
        this(new AssetLoader(), isSoundEnabled, onToggleSound, onBack);
    }

    public SettingsView(AssetLoader assets,
                        BooleanSupplier isSoundEnabled,
                        Runnable onToggleSound,
                        Runnable onBack) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(isSoundEnabled, "isSoundEnabled");
        Objects.requireNonNull(onToggleSound, "onToggleSound");
        Objects.requireNonNull(onBack, "onBack");

        setBackground(PixelTheme.BG_DARK);
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        add(UiControls.mockupHeader("Einstellungen", null), BorderLayout.NORTH);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);

        JPanel card = UiControls.cardPanel(new BorderLayout(18, 14), PixelTheme.BG_PANEL, PixelTheme.BORDER_ACCENT);
        card.setBorder(PixelTheme.pixelBorder(PixelTheme.BORDER_DARK, PixelTheme.BORDER_ACCENT, 22, 26));

        JLabel heading = new JLabel("Audio & Stadion-Ton", SwingConstants.LEFT);
        heading.setFont(PixelTheme.FONT_HEADING);
        heading.setForeground(PixelTheme.TEXT_LIGHT);
        card.add(heading, BorderLayout.NORTH);

        JPanel toggleRow = new JPanel(new BorderLayout(16, 0));
        toggleRow.setOpaque(false);

        JLabel soundIcon = new JLabel(soundIconFor(assets, isSoundEnabled.getAsBoolean()), SwingConstants.CENTER);
        JCheckBox sound = new JCheckBox("Spiel-Sounds & Stadion-Atmosphäre", isSoundEnabled.getAsBoolean());
        sound.setMnemonic('T');
        sound.setFont(PixelTheme.FONT_SUBTITLE);
        sound.setForeground(PixelTheme.TEXT_LIGHT);
        sound.setOpaque(false);
        sound.setFocusPainted(false);
        sound.setIconTextGap(12);
        sound.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sound.addActionListener(event -> {
            onToggleSound.run();
            boolean enabled = isSoundEnabled.getAsBoolean();
            sound.setSelected(enabled);
            soundIcon.setIcon(soundIconFor(assets, enabled));
        });

        toggleRow.add(soundIcon, BorderLayout.WEST);
        toggleRow.add(sound, BorderLayout.CENTER);
        card.add(toggleRow, BorderLayout.CENTER);

        JLabel hint = new JLabel("Aktiviert Soundeffekte beim Ticket-Check sowie die Stadion-Atmosphäre.");
        hint.setFont(PixelTheme.FONT_BODY);
        hint.setForeground(PixelTheme.TEXT_MUTED);
        card.add(hint, BorderLayout.SOUTH);

        centerWrap.add(card);

        add(centerWrap, BorderLayout.CENTER);
        add(UiControls.backFooter(assets, onBack), BorderLayout.SOUTH);

        UiControls.bindEscape(this, "back", onBack);
    }

    private static ImageIcon soundIconFor(AssetLoader assets, boolean enabled) {
        return assets.loadIcon(enabled ? ImageAsset.ICON_SOUND_ON : ImageAsset.ICON_SOUND_OFF, 36);
    }
}
