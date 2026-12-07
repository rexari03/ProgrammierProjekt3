package de.gatekeeper.ui;

import de.gatekeeper.ui.AssetLoader.ImageAsset;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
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
        add(UiControls.headerBar("EINSTELLUNGEN", assets.loadIcon(ImageAsset.ICON_SETTINGS, 28)),
                BorderLayout.NORTH);

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setOpaque(false);
        JPanel card = UiControls.cardPanel(new BorderLayout(16, 8), PixelTheme.BG_PANEL, PixelTheme.BORDER_ACCENT);
        JLabel soundIcon = new JLabel(soundIconFor(assets, isSoundEnabled.getAsBoolean()), SwingConstants.CENTER);
        JCheckBox sound = new JCheckBox("Spiel-Sounds & Stadion-Atmosphäre", isSoundEnabled.getAsBoolean());
        sound.setMnemonic('T');
        sound.setFont(PixelTheme.FONT_SUBTITLE);
        sound.setForeground(PixelTheme.TEXT_LIGHT);
        sound.setOpaque(false);
        sound.addActionListener(event -> {
            onToggleSound.run();
            boolean enabled = isSoundEnabled.getAsBoolean();
            sound.setSelected(enabled);
            soundIcon.setIcon(soundIconFor(assets, enabled));
        });
        card.add(soundIcon, BorderLayout.WEST);
        card.add(sound, BorderLayout.CENTER);
        centerWrap.add(card);
        add(centerWrap, BorderLayout.CENTER);

        add(UiControls.button("Zurück", 'Z', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_EXIT, 22), onBack), BorderLayout.SOUTH);
        UiControls.bindEscape(this, "back", onBack);
    }

    private static javax.swing.ImageIcon soundIconFor(AssetLoader assets, boolean enabled) {
        return assets.loadIcon(enabled ? ImageAsset.ICON_SOUND_ON : ImageAsset.ICON_SOUND_OFF, 36);
    }
}
