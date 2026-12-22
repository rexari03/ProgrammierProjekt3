package de.gatekeeper.ui;

import de.gatekeeper.app.GatekeeperPanel;
import de.gatekeeper.logic.ControlCase;
import de.gatekeeper.logic.GameStage;
import de.gatekeeper.logic.GameStage.Decision;
import de.gatekeeper.logic.Leaderboard;
import de.gatekeeper.logic.Leaderboard.Entry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameplayFlowUiTest {
    @TempDir
    Path tempDir;

    @Test
    void mainMenuHandlesSoundToggleRulesAndExit() throws Exception {
        AtomicBoolean exited = new AtomicBoolean();
        AtomicReference<GatekeeperPanel> ref = new AtomicReference<>();
        runOnEdt(() -> ref.set(new GatekeeperPanel(new Leaderboard(tempDir), false, () -> exited.set(true))));
        GatekeeperPanel panel = ref.get();

        runOnEdt(() -> {
            assertTrue(findComponent(panel, MainMenuView.class).isVisible());
            JButton sound = findButton(panel, "Ton: An");
            sound.doClick();
            assertEquals("Ton: Aus", sound.getText());
            sound.doClick();
            assertEquals("Ton: An", sound.getText());

            findButton(panel, "Regeln").doClick();
            assertTrue(findComponent(panel, RulesView.class).isVisible());
            findButton(findComponent(panel, RulesView.class), "Zurück").doClick();
            assertTrue(findComponent(panel, MainMenuView.class).isVisible());

            findButton(panel, "Beenden").doClick();
            assertTrue(exited.get());
        });
    }

    @Test
    void fullOberligaFlowWithPauseFeedbackAndIntegratedLeaderboardEntry() throws Exception {
        Leaderboard leaderboard = new Leaderboard(tempDir);
        AtomicReference<GatekeeperPanel> ref = new AtomicReference<>();
        runOnEdt(() -> ref.set(new GatekeeperPanel(leaderboard, false, () -> { })));
        GatekeeperPanel panel = ref.get();

        runOnEdt(() -> findButton(panel, "Neues Spiel").doClick());
        runOnEdt(() -> findButton(findComponent(panel, StageSelectionView.class), "Stufe 1").doClick());
        runOnEdt(() -> {
            BriefingView briefing = findComponent(panel, BriefingView.class);
            assertTrue(briefing.isVisible());
            assertTrue(containsLabelText(briefing, "Heutiger Spieltag: Oberliga"));
            findButton(briefing, "Schicht starten").doClick();
        });

        runOnEdt(() -> {
            GameView gameView = findComponent(panel, GameView.class);
            assertTrue(gameView.isVisible());
            assertTrue(containsLabelText(gameView, "Heute gültig:"));
            assertTrue(containsLabelText(gameView, "OL-1042"));

            findButton(gameView, "Pause").doClick();
            assertTrue(findButton(gameView, "Fortsetzen").isVisible());
            panel.tickOnce();
            assertTrue(containsLabelText(gameView, "Zeit: 00:30"));
            findButton(gameView, "Fortsetzen").doClick();
            assertTrue(findButton(gameView, "Einlass gewähren").isVisible());

            findButton(gameView, "Regeln").doClick();
            assertTrue(findComponent(panel, RulesView.class).isVisible());
            panel.tickOnce();
            findButton(findComponent(panel, RulesView.class), "Zurück").doClick();
            assertTrue(containsLabelText(gameView, "Zeit: 00:30"));
        });

        List<ControlCase> cases = ControlCase.loadFor(GameStage.OBERLIGA);
        for (ControlCase controlCase : cases) {
            Decision expected = GameStage.OBERLIGA.evaluate(controlCase, Decision.ADMIT).correctDecision();
            runOnEdt(() -> findVisibleButton(panel,
                    expected == Decision.ADMIT ? "Einlass gewähren" : "Abweisen").doClick());
            runOnEdt(() -> findButton(findComponent(panel, FeedbackView.class), "Weiter").doClick());
        }

        runOnEdt(() -> {
            ResultView resultView = findComponent(panel, ResultView.class);
            assertTrue(resultView.isVisible());
            assertTrue(containsLabelText(resultView, "50 Punkte"));

            findButton(resultView, "In Bestenliste eintragen").doClick();
            assertTrue(containsLabelText(resultView, "Bitte gib einen Namen ein."));
            findComponent(resultView, JTextField.class).setText("Mia");
            findButton(resultView, "In Bestenliste eintragen").doClick();

            LeaderboardView boardView = findComponent(panel, LeaderboardView.class);
            assertTrue(boardView.isVisible());
            JTable table = findComponent(boardView, JTable.class);
            assertEquals(1, table.getRowCount());
            assertEquals("Mia", table.getValueAt(0, 1));
            assertEquals(50, table.getValueAt(0, 2));
            assertEquals(List.of(new Entry("Mia", 50)), leaderboard.getEntries(GameStage.OBERLIGA));
        });
    }

    @Test
    void bundesligaDisruptionRecoversViaButtonsAndKeyboard() throws Exception {
        AtomicReference<GatekeeperPanel> ref = new AtomicReference<>();
        runOnEdt(() -> ref.set(new GatekeeperPanel(new Leaderboard(tempDir), false, () -> { })));
        GatekeeperPanel panel = ref.get();

        runOnEdt(() -> findButton(panel, "Neues Spiel").doClick());
        runOnEdt(() -> findButton(panel, "Stufe 3").doClick());
        runOnEdt(() -> findButton(findComponent(panel, BriefingView.class), "Schicht starten").doClick());

        for (ControlCase controlCase : ControlCase.loadFor(GameStage.BUNDESLIGA)) {
            if (controlCase.causesTerminalDisruption()) {
                break;
            }
            Decision expected = GameStage.BUNDESLIGA.evaluate(controlCase, Decision.ADMIT).correctDecision();
            runOnEdt(() -> findVisibleButton(panel,
                    expected == Decision.ADMIT ? "Einlass gewähren" : "Abweisen").doClick());
            runOnEdt(() -> findButton(findComponent(panel, FeedbackView.class), "Weiter").doClick());
        }

        runOnEdt(() -> {
            TerminalDisruptionView view = findComponent(panel, TerminalDisruptionView.class);
            assertNotNull(view);
            assertTrue(view.isVisible());
            findButton(view, "Wiederherstellung starten").doClick();
            assertTrue(containsLabelText(view, "Schritt 1/3"));
            findButton(view, "A").doClick();
            pressKey(view, 'S');
            assertTrue(containsLabelText(view, "Schritt 2/3"));
            for (char key : "DFGHJKL".toCharArray()) {
                pressKey(view, key);
            }
            assertFalse(view.isVisible());
            GameView gameView = findComponent(panel, GameView.class);
            assertTrue(gameView.isVisible());
            assertTrue(containsLabelText(gameView, "BL-ERR-999"));
        });
    }

    private static void pressKey(JComponent component, char key) {
        Object actionKey = component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .get(KeyStroke.getKeyStroke(String.valueOf(key)));
        assertNotNull(actionKey, "Kein KeyBinding für " + key);
        component.getActionMap().get(actionKey)
                .actionPerformed(new ActionEvent(component, ActionEvent.ACTION_PERFORMED, actionKey.toString()));
    }

    private static void runOnEdt(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    private static <T extends Component> T findComponent(Container root, Class<T> type) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) {
                return type.cast(child);
            }
            if (child instanceof Container container) {
                T nested = findComponent(container, type);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }

    private static JButton findButton(Container root, String text) {
        return findButtons(root).stream()
                .filter(button -> text.equals(button.getText()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Button nicht gefunden: " + text));
    }

    private static JButton findVisibleButton(Container root, String text) {
        return findButtons(root).stream()
                .filter(button -> button.isVisible() && text.equals(button.getText()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Sichtbarer Button nicht gefunden: " + text));
    }

    private static List<JButton> findButtons(Container root) {
        List<JButton> result = new ArrayList<>();
        collectButtons(root, result);
        return result;
    }

    private static void collectButtons(Container root, List<JButton> out) {
        for (Component child : root.getComponents()) {
            if (child instanceof JButton button) {
                out.add(button);
            } else if (child instanceof Container container) {
                collectButtons(container, out);
            }
        }
    }

    private static boolean containsLabelText(Container root, String fragment) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel label && label.getText() != null && label.getText().contains(fragment)) {
                return true;
            }
            if (child instanceof Container container && containsLabelText(container, fragment)) {
                return true;
            }
        }
        return false;
    }
}
