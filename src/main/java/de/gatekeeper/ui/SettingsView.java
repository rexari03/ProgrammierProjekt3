package de.gatekeeper.ui;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public final class SettingsView extends JPanel {
    private final JCheckBox sound;

    public SettingsView(BooleanSupplier isSoundEnabled,
                        java.util.function.BooleanSupplier onToggleSound,
                        Runnable onBack) {
        Objects.requireNonNull(isSoundEnabled, "isSoundEnabled");
        Objects.requireNonNull(onToggleSound, "onToggleSound");
        Objects.requireNonNull(onBack, "onBack");

        setLayout(new BorderLayout(12, 12));
        add(new JLabel("Einstellungen", SwingConstants.CENTER), BorderLayout.NORTH);

        JPanel settings = new JPanel(new GridLayout(1, 1, 8, 8));
        sound = new JCheckBox("Ton", isSoundEnabled.getAsBoolean());
        sound.setMnemonic('T');
        sound.addActionListener(event -> onToggleSound.getAsBoolean());
        settings.add(sound);
        add(settings, BorderLayout.CENTER);

        JButton back = new JButton("Zurück");
        back.setMnemonic('Z');
        back.addActionListener(event -> onBack.run());
        add(back, BorderLayout.SOUTH);

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("ESCAPE"), "back");
        getActionMap().put("back", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                onBack.run();
            }
        });
    }

    public SettingsView(Supplier<Boolean> isSoundEnabled,
                        Runnable onToggleSound,
                        Runnable onBack) {
        this(() -> isSoundEnabled.get(), () -> {
            onToggleSound.run();
            return true;
        }, onBack);
    }

    public SettingsView(Runnable onToggleSound, Runnable onBack) {
        this(() -> true, onToggleSound, onBack);
    }
}
