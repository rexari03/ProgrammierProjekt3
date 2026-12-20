package de.gatekeeper.ui;

import de.gatekeeper.domain.GameRound;
import de.gatekeeper.domain.TerminalRecovery;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class TerminalDisruptionView extends JPanel {
    private final JLabel instructions = label();
    private final JLabel sequence = label();
    private final JLabel progress = label();
    private final JLabel time = label();
    private final JLabel lives = label();
    private final JButton start;
    private final List<JButton> keys = new ArrayList<>();

    public TerminalDisruptionView(Runnable onStart, Consumer<Character> onKey, Runnable onMenu) {
        Objects.requireNonNull(onStart, "onStart");
        Objects.requireNonNull(onKey, "onKey");
        Objects.requireNonNull(onMenu, "onMenu");
        UiControls.configureScreen(this, 12, 12, 16);
        add(UiControls.headerBar("Terminalstörung - Simulation", null), BorderLayout.NORTH);

        JPanel card = UiControls.cardPanel(new GridBagLayout(), PixelTheme.BG_CARD, PixelTheme.ACCENT_RED);
        instructions.setText("<html><div style='text-align:center; width:520px'>Das Spielterminal ist gestört. "
                + "Starte die Wiederherstellung und gib die angezeigten Tasten der Reihe nach ein. "
                + "Ein Fehler oder Zeitablauf kostet ein Leben.</div></html>");
        sequence.setFont(PixelTheme.FONT_TITLE);
        start = UiControls.button("Wiederherstellung starten", 'W', PixelTheme.ACCENT_BLUE, null, onStart);
        JPanel keyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        keyPanel.setOpaque(false);
        for (char key : "ASDFGHJKL".toCharArray()) {
            JButton button = UiControls.button(String.valueOf(key), key, PixelTheme.ACCENT_BLUE, null,
                    () -> onKey.accept(key));
            keys.add(button);
            keyPanel.add(button);
        }
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        UiControls.addRow(card, gbc, instructions, 4, 12);
        UiControls.addRow(card, gbc, sequence, 4, 4);
        UiControls.addRow(card, gbc, progress, 4, 4);
        UiControls.addRow(card, gbc, time, 4, 4);
        UiControls.addRow(card, gbc, lives, 4, 4);
        UiControls.addRow(card, gbc, start, 8, 8);
        UiControls.addRow(card, gbc, keyPanel, 4, 4);
        add(UiControls.wrapCentered(card), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.setOpaque(false);
        footer.add(UiControls.button("Zum Hauptmenü", 'M', PixelTheme.ACCENT_BLUE, null, onMenu));
        add(footer, BorderLayout.SOUTH);

        UiControls.bindKey(this, "ENTER", "start-recovery", onStart);
        for (char key = 'A'; key <= 'Z'; key++) {
            char selected = key;
            UiControls.bindKey(this, String.valueOf(key), "recovery-" + key, () -> onKey.accept(selected));
            UiControls.bindKey(this, "shift " + key, "recovery-shift-" + key, () -> onKey.accept(selected));
        }
        for (char key = '0'; key <= '9'; key++) {
            char selected = key;
            UiControls.bindKey(this, String.valueOf(key), "recovery-" + key, () -> onKey.accept(selected));
        }
        for (char key : "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~".toCharArray()) {
            char selected = key;
            UiControls.bindKey(this, "typed " + key, "recovery-symbol-" + (int) key,
                    () -> onKey.accept(selected));
        }
    }

    public void update(GameRound round, TerminalRecovery recovery) {
        Objects.requireNonNull(round, "round");
        Objects.requireNonNull(recovery, "recovery");
        boolean started = recovery.isStarted();
        sequence.setText(started
                ? "Schritt " + recovery.getStep() + "/3: "
                        + String.join("  ", recovery.currentSequence().split(""))
                : "Bereit zur Wiederherstellung");
        progress.setText(started ? "Eingegeben: " + recovery.getEnteredCount()
                + "/" + recovery.currentSequence().length() : "");
        time.setText(started ? "Zeit: " + recovery.getRemainingSeconds() + " Sekunden" : "");
        lives.setText("Leben: " + round.getRemainingLives());
        start.setVisible(!started);
        keys.forEach(button -> button.setEnabled(started));
    }

    private static JLabel label() {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setFont(PixelTheme.FONT_HEADING);
        label.setForeground(PixelTheme.TEXT_DARK);
        return label;
    }
}
