package de.gatekeeper.ui;

import de.gatekeeper.logic.GatekeeperGame;
import de.gatekeeper.logic.TerminalRecovery;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class TerminalDisruptionView extends JPanel {
    private static final String INSTRUCTIONS = "Das Spielterminal ist gestört. Starte die Wiederherstellung "
            + "und gib die angezeigten Tasten der Reihe nach ein. Ein Fehler oder Zeitablauf kostet ein Leben.";

    private final JLabel sequence = Theme.label("", Theme.FONT_TITLE, Theme.TEXT_DARK);
    private final JLabel progress = Theme.label("", Theme.FONT_HEADING, Theme.TEXT_DARK);
    private final JLabel time = Theme.label("", Theme.FONT_HEADING, Theme.TEXT_DARK);
    private final JLabel lives = Theme.label("", Theme.FONT_HEADING, Theme.TEXT_DARK);
    private final JLabel statusHint = Theme.label(" ", Theme.FONT_BODY, Theme.ACCENT_RED);
    private final JButton start;
    private final List<JButton> keys = new ArrayList<>();
    private int lastLives = -1;
    private int lastStep = -1;
    private boolean lastStarted;

    public TerminalDisruptionView(Runnable onStart, Consumer<Character> onKey, Runnable onMenu) {
        Theme.configureScreen(this, 12, 12, 16);
        add(Theme.header("Terminalstörung - Simulation", null).panel(), BorderLayout.NORTH);

        this.start = Theme.button("Wiederherstellung starten", 'W', Theme.ACCENT_BLUE,
                Theme.icon("/images/ui/icon_play.png", 20), onStart);
        JPanel keyPanel = Theme.transparentPanel(new FlowLayout(FlowLayout.CENTER));
        for (char key : "ASDFGHJKL".toCharArray()) {
            JButton button = Theme.button(String.valueOf(key), key, Theme.ACCENT_BLUE, null, () -> onKey.accept(key));
            keys.add(button);
            keyPanel.add(button);
        }

        JPanel card = Theme.cardPanel(new GridBagLayout(), Theme.BG_CARD, Theme.ACCENT_RED);
        GridBagConstraints gbc = Theme.columnGbc();
        Theme.addRow(card, gbc, Theme.label(Theme.htmlBlock(INSTRUCTIONS, 520, true),
                Theme.FONT_HEADING, Theme.TEXT_DARK), 4, 12);
        Theme.addRow(card, gbc, sequence, 4, 4);
        Theme.addRow(card, gbc, progress, 4, 4);
        Theme.addRow(card, gbc, time, 4, 4);
        Theme.addRow(card, gbc, lives, 4, 4);
        Theme.addRow(card, gbc, statusHint, 2, 4);
        Theme.addRow(card, gbc, start, 6, 6);
        Theme.addRow(card, gbc, keyPanel, 4, 4);
        add(Theme.wrapCentered(card), BorderLayout.CENTER);

        JPanel footer = Theme.transparentPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        footer.add(Theme.button("Zum Hauptmenü", 'M', Theme.ACCENT_RED,
                Theme.icon("/images/ui/icon_exit.png", 20), onMenu));
        add(footer, BorderLayout.SOUTH);

        Theme.bindKey(this, "ENTER", "start-recovery", onStart);
        for (char key = 'A'; key <= 'Z'; key++) {
            char selected = key;
            Theme.bindKey(this, String.valueOf(key), "recovery-" + key, () -> onKey.accept(selected));
            Theme.bindKey(this, "shift " + key, "recovery-shift-" + key, () -> onKey.accept(selected));
        }
        for (char key = '0'; key <= '9'; key++) {
            char selected = key;
            Theme.bindKey(this, String.valueOf(key), "recovery-" + key, () -> onKey.accept(selected));
        }
    }

    public void update(GatekeeperGame game) {
        Objects.requireNonNull(game, "game");
        TerminalRecovery recovery = game.getTerminalRecovery();
        if (recovery == null) {
            return;
        }
        boolean started = recovery.isStarted();
        int currentLives = game.getRemainingLives();
        int currentStep = recovery.getStep();
        if (!started || !lastStarted || currentStep != lastStep) {
            statusHint.setText(" ");
        } else if (lastLives >= 0 && currentLives < lastLives) {
            statusHint.setText("Falsche Taste oder Zeit abgelaufen – 1 Leben weniger! Versuche diesen Schritt erneut.");
        }
        lastLives = currentLives;
        lastStep = currentStep;
        lastStarted = started;

        sequence.setText(started
                ? "Schritt " + currentStep + "/" + recovery.getTotalSteps() + ": "
                        + String.join("  ", recovery.currentSequence().split(""))
                : "Bereit zur Wiederherstellung");
        progress.setText(started ? "Eingegeben: " + recovery.getEnteredCount()
                + "/" + recovery.currentSequence().length() : "");
        time.setText(started ? "Zeit: " + recovery.getRemainingSeconds() + " Sekunden" : "");
        lives.setText("Leben: " + currentLives);
        start.setVisible(!started);
        keys.forEach(button -> button.setEnabled(started));
        revalidate();
        repaint();
    }
}
