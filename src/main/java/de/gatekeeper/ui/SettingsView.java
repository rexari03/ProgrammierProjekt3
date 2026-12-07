package de.gatekeeper.ui;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class SettingsView extends JPanel {
    public SettingsView(BooleanSupplier isSoundEnabled, Runnable onToggleSound, Runnable onBack) {
        Objects.requireNonNull(isSoundEnabled, "isSoundEnabled");
        Objects.requireNonNull(onToggleSound, "onToggleSound");
        Objects.requireNonNull(onBack, "onBack");

        setLayout(new BorderLayout(12, 12));
        add(new JLabel("Einstellungen", SwingConstants.CENTER), BorderLayout.NORTH);

        JPanel settings = new JPanel(new GridLayout(1, 1, 8, 8));
        JCheckBox sound = new JCheckBox("Ton", isSoundEnabled.getAsBoolean());
        sound.setMnemonic('T');
        sound.addActionListener(event -> onToggleSound.run());
        settings.add(sound);
        add(settings, BorderLayout.CENTER);
        add(UiControls.button("Zurück", 'Z', onBack), BorderLayout.SOUTH);

        UiControls.bindEscape(this, "back", onBack);
    }
}
