package de.gatekeeper.ui;

import de.gatekeeper.domain.GameRound;
import de.gatekeeper.domain.TerminalRecovery;
import de.gatekeeper.ui.AssetLoader.ImageAsset;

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

    private final JLabel sequence = UiControls.label("", PixelTheme.FONT_TITLE, PixelTheme.TEXT_DARK);
    private final JLabel progress = UiControls.label("", PixelTheme.FONT_HEADING, PixelTheme.TEXT_DARK);
    private final JLabel time = UiControls.label("", PixelTheme.FONT_HEADING, PixelTheme.TEXT_DARK);
    private final JLabel lives = UiControls.label("", PixelTheme.FONT_HEADING, PixelTheme.TEXT_DARK);
    private final JLabel statusHint = UiControls.label(" ", PixelTheme.FONT_BODY, PixelTheme.ACCENT_RED);
    private final JButton start;
    private final List<JButton> keys = new ArrayList<>();

    private int lastLives = -1;
    private int lastStep = -1;
    private boolean lastStarted;

    public TerminalDisruptionView(Runnable onStart, Consumer<Character> onKey, Runnable onMenu) {
        this(new AssetLoader(), onStart, onKey, onMenu);
    }

    public TerminalDisruptionView(AssetLoader assets, Runnable onStart,
                                  Consumer<Character> onKey, Runnable onMenu) {
        Objects.requireNonNull(assets, "assets");
        Objects.requireNonNull(onStart, "onStart");
        Objects.requireNonNull(onKey, "onKey");
        Objects.requireNonNull(onMenu, "onMenu");

        UiControls.configureScreen(this, 12, 12, 16);
        add(UiControls.mockupHeader("Terminalstörung - Simulation", null), BorderLayout.NORTH);

        this.start = UiControls.button("Wiederherstellung starten", 'W', PixelTheme.ACCENT_BLUE,
                assets.loadIcon(ImageAsset.ICON_PLAY, 20), onStart);
        JPanel keyPanel = UiControls.transparentPanel(new FlowLayout(FlowLayout.CENTER));
        for (char key : "ASDFGHJKL".toCharArray()) {
            JButton button = UiControls.button(String.valueOf(key), key, PixelTheme.ACCENT_BLUE,
                    null, () -> onKey.accept(key));
            keys.add(button);
            keyPanel.add(button);
        }

        JPanel card = UiControls.cardPanel(new GridBagLayout(), PixelTheme.BG_CARD, PixelTheme.ACCENT_RED);
        GridBagConstraints gbc = UiControls.columnGbc();
        UiControls.addRow(card, gbc, UiControls.label(UiControls.htmlBlock(INSTRUCTIONS, 520, true),
                PixelTheme.FONT_HEADING, PixelTheme.TEXT_DARK), 4, 12);
        UiControls.addRow(card, gbc, sequence, 4, 4);
        UiControls.addRow(card, gbc, progress, 4, 4);
        UiControls.addRow(card, gbc, time, 4, 4);
        UiControls.addRow(card, gbc, lives, 4, 4);
        UiControls.addRow(card, gbc, statusHint, 2, 4);
        UiControls.addRow(card, gbc, start, 6, 6);
        UiControls.addRow(card, gbc, keyPanel, 4, 4);
        add(UiControls.wrapCentered(card), BorderLayout.CENTER);

        JPanel footer = UiControls.transparentPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        footer.add(UiControls.button("Zum Hauptmenü", 'M', PixelTheme.ACCENT_RED,
                assets.loadIcon(ImageAsset.ICON_EXIT, 20), onMenu));
        add(footer, BorderLayout.SOUTH);

        UiControls.bindKey(this, "ENTER", "start-recovery", onStart);
        bindRecoveryKeys(onKey);
    }

    public void update(GameRound round, TerminalRecovery recovery) {
        Objects.requireNonNull(round, "round");
        Objects.requireNonNull(recovery, "recovery");

        boolean started = recovery.isStarted();
        int currentLives = round.getRemainingLives();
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

    private void bindRecoveryKeys(Consumer<Character> onKey) {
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
}
