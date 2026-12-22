package de.gatekeeper.ui;

import de.gatekeeper.app.GatekeeperPanel;
import de.gatekeeper.domain.AdmissionDecision;
import de.gatekeeper.domain.ControlCase;
import de.gatekeeper.domain.DecisionResult;
import de.gatekeeper.domain.EverydaySafetyAdvice;
import de.gatekeeper.domain.GameRound;
import de.gatekeeper.domain.GameSession;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.LeaderboardEntry;
import de.gatekeeper.domain.RoundResult;
import de.gatekeeper.domain.TicketValidationService;
import de.gatekeeper.repository.FileLeaderboardRepository;
import de.gatekeeper.service.ControlCaseCatalog;
import de.gatekeeper.service.LeaderboardService;
import de.gatekeeper.service.TickScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameplayFlowUiTest {
    @TempDir
    Path tempDir;

    @Test
    void bundesligaDisruptionCanBeRecoveredUsingButtonsAndKeyboard() throws Exception {
        LeaderboardService leaderboardService = new LeaderboardService(new FileLeaderboardRepository(tempDir));
        ManualScheduler scheduler = new ManualScheduler();
        AtomicReference<GatekeeperPanel> panelRef = new AtomicReference<>();
        runOnEdt(() -> panelRef.set(new GatekeeperPanel(leaderboardService, scheduler, () -> { })));
        GatekeeperPanel panel = panelRef.get();

        runOnEdt(() -> findButton(panel, "Neues Spiel").doClick());
        runOnEdt(() -> findButton(panel, "Stufe 3").doClick());
        runOnEdt(() -> findButton(findComponent(panel, BriefingView.class), "Schicht starten").doClick());

        List<ControlCase> cases = new ControlCaseCatalog().loadCases(GameStage.BUNDESLIGA);
        for (ControlCase controlCase : cases) {
            if (controlCase.ticket().causesTerminalDisruption()) {
                break;
            }
            AdmissionDecision correct = new TicketValidationService()
                    .evaluateDecision(controlCase, GameStage.BUNDESLIGA, AdmissionDecision.ADMIT)
                    .correctDecision();
            runOnEdt(() -> findVisibleButton(panel,
                    correct == AdmissionDecision.ADMIT ? "Einlass gewähren" : "Abweisen").doClick());
            runOnEdt(() -> findButton(findComponent(panel, FeedbackView.class), "Weiter").doClick());
        }

        runOnEdt(() -> {
            TerminalDisruptionView view = findComponent(panel, TerminalDisruptionView.class);
            assertNotNull(view);
            assertTrue(view.isVisible());
            assertTrue(containsLabelText(view, "Simulation"));
            findButton(view, "Wiederherstellung starten").doClick();
            assertTrue(containsLabelText(view, "Schritt 1/3"));
            findButton(view, "A").doClick();
            pressRecoveryKey(view, 'S');
            assertTrue(containsLabelText(view, "Schritt 2/3"));
            for (char key : "DFGHJKL".toCharArray()) {
                pressRecoveryKey(view, key);
            }
            assertFalse(view.isVisible());
            assertTrue(findComponent(panel, GameView.class).isVisible());
            assertTrue(containsLabelText(findComponent(panel, GameView.class), "BL-ERR-999"));
        });
    }

    @Test
    void gameViewUpdatesFromStateAndDispatchesDecision() {
        List<ControlCase> cases = new ControlCaseCatalog().loadCases(GameStage.OBERLIGA);
        GameRound round = new GameRound(GameStage.OBERLIGA, cases);
        ControlCase firstCase = round.nextControlCase();

        AtomicReference<AdmissionDecision> chosen = new AtomicReference<>();
        GameView view = new GameView(
                new AssetLoader(),
                GameSession.start(GameStage.OBERLIGA),
                chosen::set,
                () -> { },
                () -> { },
                () -> { },
                () -> { },
                () -> true);

        view.updateFromState(round, firstCase);

        assertTrue(containsLabelText(view, "Oberliga - Runde 1/5"));
        assertTrue(containsLabelText(view, "OL-1042"));
        assertTrue(containsLabelText(view, "Heute gültig:"));

        findButton(view, "Einlass gewähren").doClick();
        assertEquals(AdmissionDecision.ADMIT, chosen.get());
    }

    @Test
    void briefingViewDisplaysMatchdayReferenceAndSecurityHints() {
        AtomicBoolean started = new AtomicBoolean();
        BriefingView view = new BriefingView(new AssetLoader(), () -> started.set(true), () -> { });

        for (StageTime expected : List.of(
                new StageTime(GameStage.OBERLIGA, 30, "00:30"),
                new StageTime(GameStage.REGIONALLIGA, 30, "00:30"),
                new StageTime(GameStage.BUNDESLIGA, 25, "00:25"))) {
            view.prepare(expected.stage());
            assertTrue(containsLabelText(view, expected.stage().getDisplayName()
                    + " • " + expected.stage().getControlCaseCount() + " Tickets • "
                    + expected.seconds() + "s"));
            assertTrue(containsLabelText(view,
                    "je " + expected.seconds() + " Sekunden Zeit"));
        }

        assertTrue(containsLabelText(view, "Heutiger Spieltag: Bundesliga"));
        assertTrue(containsLabelText(view, "Hologramm OK"));
        assertTrue(containsLabelText(view, "USB-Sticks"));
        assertEverydaySafetyAdvice(view);
        assertTrue(containsLabelText(view, "Nicht raten"));

        findButton(view, "Schicht starten").doClick();
        assertTrue(started.get());
    }

    @Test
    void gameAndPauseViewsDisplayAllStageTimerValues() {
        for (StageTime expected : List.of(
                new StageTime(GameStage.OBERLIGA, 30, "00:30"),
                new StageTime(GameStage.REGIONALLIGA, 30, "00:30"),
                new StageTime(GameStage.BUNDESLIGA, 25, "00:25"))) {
            List<ControlCase> cases = new ControlCaseCatalog().loadCases(expected.stage());
            GameRound round = new GameRound(expected.stage(), cases);
            ControlCase firstCase = round.nextControlCase();
            GameView gameView = new GameView(
                    new AssetLoader(),
                    GameSession.start(expected.stage()),
                    ignored -> { },
                    () -> { },
                    () -> { },
                    () -> { },
                    () -> { },
                    () -> true);
            gameView.updateFromState(round, firstCase);
            assertTrue(containsLabelText(gameView, "Zeit: " + expected.display()));

            PauseView pauseView = new PauseView(
                    new AssetLoader(),
                    expected.stage(),
                    () -> { },
                    () -> { },
                    () -> { });
            assertTrue(containsLabelText(pauseView, "Zeit: " + expected.display()));
        }
    }

    @Test
    void rulesViewExplainsEverydayActionsWithoutRushingThePlayer() {
        RulesView view = new RulesView(new AssetLoader(), () -> { });

        assertEverydaySafetyAdvice(view);
        assertTrue(containsLabelText(view, "Nicht raten"));
        assertTrue(containsLabelText(view, "Punkte und Leben"));
    }

    @Test
    void settingsViewSyncSoundReflectsExternalSoundChanges() {
        AtomicBoolean soundEnabled = new AtomicBoolean(true);
        SettingsView view = new SettingsView(
                new AssetLoader(),
                soundEnabled::get,
                () -> soundEnabled.set(!soundEnabled.get()),
                () -> { });

        JCheckBox checkBox = findComponent(view, JCheckBox.class);
        assertNotNull(checkBox);
        assertTrue(checkBox.isSelected());

        soundEnabled.set(false);
        view.syncSound();
        assertFalse(checkBox.isSelected());

        soundEnabled.set(true);
        view.syncSound();
        assertTrue(checkBox.isSelected());
    }

    @Test
    void feedbackViewDisplaysCorrectAndWrongDecisionsAndTriggersNext() {
        GameRound round = new GameRound(GameStage.OBERLIGA, new ControlCaseCatalog().loadCases(GameStage.OBERLIGA));
        round.nextControlCase();
        DecisionResult correct = new DecisionResult(
                true, AdmissionDecision.REJECT, "Der Barcode fehlt.", 10, 0);
        round.applyResult(correct);

        AtomicBoolean nextClicked = new AtomicBoolean();
        FeedbackView view = new FeedbackView(
                new AssetLoader(),
                () -> nextClicked.set(true),
                () -> { },
                () -> { },
                () -> { },
                () -> true,
                () -> { });

        view.update(round, correct);
        assertTrue(containsLabelText(view, "Richtig!"));
        assertTrue(containsLabelText(view, "Fan erfolgreich abgewiesen."));
        assertTrue(containsLabelText(view, "+10 Punkte"));
        assertTrue(containsLabelText(view, "Der Barcode fehlt."));
        assertTrue(containsLabelText(view, "Punkte: 10"));
        assertTrue(containsLabelText(view, "Erklärung"));
        assertTrue(containsLabelText(view, EverydaySafetyAdvice.FEEDBACK_REMINDER));
        assertEverydaySafetyAdvice(view);

        DecisionResult wrong = new DecisionResult(
                false, AdmissionDecision.REJECT, "Ticketdatum abgelaufen.", 0, -1);
        round.applyResult(wrong);
        view.update(round, wrong);
        assertTrue(containsLabelText(view, "Falsch!"));
        assertTrue(containsLabelText(view, "Fan hätte abgewiesen werden müssen."));
        assertTrue(containsLabelText(view, "-1 Leben"));
        assertTrue(containsLabelText(view, "Ticketdatum abgelaufen."));
        assertTrue(containsLabelText(view, EverydaySafetyAdvice.FEEDBACK_REMINDER));
        assertEverydaySafetyAdvice(view);

        findButton(view, "Weiter").doClick();
        assertTrue(nextClicked.get());
    }

    @Test
    void wrongRegionalligaDecisionKeepsEducationalFeedbackAndContinuationReachable() throws Exception {
        LeaderboardService leaderboardService = new LeaderboardService(new FileLeaderboardRepository(tempDir));
        AtomicReference<GatekeeperPanel> panelRef = new AtomicReference<>();
        runOnEdt(() -> {
            GatekeeperPanel panel = new GatekeeperPanel(
                    leaderboardService, new ManualScheduler(), () -> { });
            panel.setSize(960, 640);
            panelRef.set(panel);
        });
        GatekeeperPanel panel = panelRef.get();

        runOnEdt(() -> findButton(panel, "Neues Spiel").doClick());
        runOnEdt(() -> findButton(panel, "Stufe 2").doClick());
        runOnEdt(() -> findButton(findComponent(panel, BriefingView.class), "Schicht starten").doClick());

        ControlCase firstCase = new ControlCaseCatalog().loadCases(GameStage.REGIONALLIGA).getFirst();
        AdmissionDecision correct = new TicketValidationService()
                .evaluateDecision(firstCase, GameStage.REGIONALLIGA, AdmissionDecision.ADMIT)
                .correctDecision();
        AdmissionDecision wrong = correct == AdmissionDecision.ADMIT
                ? AdmissionDecision.REJECT
                : AdmissionDecision.ADMIT;
        runOnEdt(() -> findVisibleButton(
                panel, wrong == AdmissionDecision.ADMIT ? "Einlass gewähren" : "Abweisen").doClick());

        runOnEdt(() -> {
            FeedbackView feedback = findComponent(panel, FeedbackView.class);
            assertNotNull(feedback);
            assertTrue(feedback.isVisible());
            assertTrue(containsLabelText(feedback, "Falsch!"));
            assertTrue(containsLabelText(feedback, "-1 Leben"));
            assertTrue(containsLabelText(feedback, "Erklärung"));
            assertTrue(containsLabelText(feedback, firstCase.explanation()));
            assertTrue(containsLabelText(feedback, EverydaySafetyAdvice.FEEDBACK_REMINDER));

            layoutRecursively(panel);
            JButton next = findButton(feedback, "Weiter");
            assertFullyWithinAncestors(next, panel);
            assertTrue(next.getWidth() >= 200);
            assertTrue(next.isFocusPainted());
            next.doClick();
        });

        runOnEdt(() -> {
            GameView game = findComponent(panel, GameView.class);
            assertNotNull(game);
            assertTrue(game.isVisible());
            assertTrue(containsLabelText(game, "Regionalliga - Runde 2/10"));
        });
    }

    @Test
    void feedbackContinuationAndEducationFitRepresentativeDesktopBounds() throws Exception {
        runOnEdt(() -> {
            GameRound round = new GameRound(
                    GameStage.REGIONALLIGA,
                    new ControlCaseCatalog().loadCases(GameStage.REGIONALLIGA));
            round.nextControlCase();
            DecisionResult wrong = new DecisionResult(
                    false,
                    AdmissionDecision.REJECT,
                    "Die Domain rechts im Link ist nicht die offizielle Arena-Domain.",
                    0,
                    -1);
            round.applyResult(wrong);

            FeedbackView view = new FeedbackView(
                    new AssetLoader(),
                    () -> { },
                    () -> { },
                    () -> { },
                    () -> { },
                    () -> true,
                    () -> { });
            view.update(round, wrong);
            JScrollPane educationScroll = findComponent(view, JScrollPane.class);
            assertNotNull(educationScroll);
            assertEquals(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER,
                    educationScroll.getHorizontalScrollBarPolicy());

            for (Dimension size : List.of(
                    new Dimension(960, 640),
                    new Dimension(800, 600),
                    new Dimension(720, 600))) {
                view.setSize(size);
                layoutRecursively(view);

                JButton next = findButton(view, "Weiter");
                Rectangle visibleBounds = SwingUtilities.convertRectangle(
                        next.getParent(), next.getBounds(), view);
                assertTrue(view.getBounds().contains(visibleBounds),
                        () -> "Weiter outside " + size + ": " + visibleBounds);
                assertFullyWithinAncestors(next, view);
                assertTrue(next.getWidth() >= 200, () -> "Weiter too narrow at " + size);
                assertTrue(containsLabelText(view, wrong.explanation()));
                assertEverydaySafetyAdvice(view);
            }
        });
    }

    @Test
    void newFeedbackStartsAtTheBeginningOfEducationalContent() throws Exception {
        runOnEdt(() -> {
            GameRound round = new GameRound(
                    GameStage.REGIONALLIGA,
                    new ControlCaseCatalog().loadCases(GameStage.REGIONALLIGA));
            round.nextControlCase();
            DecisionResult wrong = new DecisionResult(
                    false,
                    AdmissionDecision.REJECT,
                    "Die Domain rechts im Link ist nicht die offizielle Arena-Domain.",
                    0,
                    -1);
            round.applyResult(wrong);

            FeedbackView view = new FeedbackView(
                    new AssetLoader(),
                    () -> { },
                    () -> { },
                    () -> { },
                    () -> { },
                    () -> true,
                    () -> { });
            view.setSize(720, 600);
            view.update(round, wrong);
            layoutRecursively(view);
            JScrollPane educationScroll = findComponent(view, JScrollPane.class);
            educationScroll.getViewport().setViewPosition(new Point(
                    0, educationScroll.getVerticalScrollBar().getMaximum()));

            view.update(round, wrong);
            assertEquals(new Point(0, 0), educationScroll.getViewport().getViewPosition());
        });
    }

    @Test
    void resultViewShowsSummaryAndTogglesLeaderboardButton() {
        AtomicBoolean enterClicked = new AtomicBoolean();
        ResultView view = new ResultView(
                new AssetLoader(),
                () -> { },
                () -> enterClicked.set(true),
                () -> { },
                () -> { });

        view.update(new RoundResult(GameStage.OBERLIGA, 40, 4, 1, 2), 1, true);
        assertTrue(containsLabelText(view, "Oberliga - Runde beendet"));
        assertTrue(containsLabelText(view, "40 Punkte"));
        assertTrue(containsLabelText(view, "Alle Tickets wurden bearbeitet."));
        assertTrue(containsLabelText(view, "Zeit abgelaufen: 1"));
        JButton enterButton = findButton(view, "In Bestenliste eintragen");
        assertTrue(enterButton.isVisible());
        enterButton.doClick();
        assertTrue(enterClicked.get());

        view.update(new RoundResult(GameStage.OBERLIGA, 0, 0, 3, 0), 0, false);
        assertTrue(containsLabelText(view, "Keine Leben mehr übrig."));
        assertFalse(enterButton.isVisible());
    }

    @Test
    void leaderboardAndNameEntryViewsHandleEmptyDataValidationAndSubmit() {
        AtomicReference<GameStage> selectedStage = new AtomicReference<>();
        LeaderboardView leaderboardView = new LeaderboardView(
                new AssetLoader(),
                selectedStage::set,
                () -> { });

        leaderboardView.showStage(GameStage.OBERLIGA, List.of());
        assertTrue(containsLabelText(leaderboardView, "Noch keine Einträge für diese Spielstufe."));

        leaderboardView.showStage(GameStage.REGIONALLIGA, List.of(
                new LeaderboardEntry("Max Mustermann", 150),
                new LeaderboardEntry("Anna", 90)));
        JTable table = findComponent(leaderboardView, JTable.class);
        assertNotNull(table);
        assertEquals(2, table.getRowCount());
        assertEquals("1.", table.getValueAt(0, 0));
        assertEquals("Max Mustermann", table.getValueAt(0, 1));
        assertEquals(150, table.getValueAt(0, 2));

        findButton(leaderboardView, "Bundesliga").doClick();
        assertEquals(GameStage.BUNDESLIGA, selectedStage.get());

        AtomicReference<String> submittedName = new AtomicReference<>();
        LeaderboardNameEntryView entryView = new LeaderboardNameEntryView(
                new AssetLoader(),
                submittedName::set,
                () -> { });
        entryView.prepare(GameStage.REGIONALLIGA, 150);

        findButton(entryView, "Eintragen").doClick();
        assertNull(submittedName.get());
        JLabel warning = findLabelContaining(entryView, "Bitte gib einen Namen ein.");
        assertNotNull(warning);
        assertTrue(warning.isVisible());

        JTextField nameField = findComponent(entryView, JTextField.class);
        assertNotNull(nameField);
        nameField.setText("  Ada  ");
        findButton(entryView, "Eintragen").doClick();
        assertEquals("Ada", submittedName.get());
        assertFalse(warning.isVisible());
    }

    @Test
    void gatekeeperPanelPlaysFullRoundAndSavesLeaderboardEntry() throws Exception {
        LeaderboardService leaderboardService = new LeaderboardService(new FileLeaderboardRepository(tempDir));
        ManualScheduler scheduler = new ManualScheduler();
        AtomicReference<GatekeeperPanel> panelRef = new AtomicReference<>();

        runOnEdt(() -> panelRef.set(new GatekeeperPanel(leaderboardService, scheduler, () -> { })));
        GatekeeperPanel panel = panelRef.get();

        // MainMenu -> Bestenliste -> Zurück
        runOnEdt(() -> findButton(panel, "Bestenliste").doClick());
        assertTrue(containsLabelText(panel, "Noch keine Einträge für diese Spielstufe."));
        runOnEdt(() -> findButton(panel, "Zurück").doClick());

        // MainMenu -> Neues Spiel -> Stufe 1 (Oberliga) -> Briefing -> Schicht starten
        runOnEdt(() -> findButton(panel, "Neues Spiel").doClick());
        runOnEdt(() -> findButton(panel, "Stufe 1").doClick());
        runOnEdt(() -> {
            BriefingView briefing = findComponent(panel, BriefingView.class);
            assertNotNull(briefing);
            assertTrue(briefing.isVisible());
            assertTrue(containsLabelText(briefing, "Heutiger Spieltag: Oberliga"));
            findButton(briefing, "Schicht starten").doClick();
        });

        // 5 gemischte Oberliga-Faelle (ADMIT, REJECT, REJECT, ADMIT, REJECT) -> 50 Punkte
        String[] actions = {
                "Einlass gewähren",
                "Abweisen",
                "Abweisen",
                "Einlass gewähren",
                "Abweisen"
        };
        for (String action : actions) {
            runOnEdt(() -> findVisibleButton(panel, action).doClick());
            runOnEdt(() -> {
                FeedbackView feedback = findComponent(panel, FeedbackView.class);
                assertNotNull(feedback);
                assertTrue(feedback.isVisible());
                findButton(feedback, "Weiter").doClick();
            });
        }

        // ResultView -> In Bestenliste eintragen -> Name eintragen -> LeaderboardView
        runOnEdt(() -> {
            ResultView result = findComponent(panel, ResultView.class);
            assertNotNull(result);
            assertTrue(result.isVisible());
            assertTrue(containsLabelText(result, "50 Punkte"));
            findButton(result, "In Bestenliste eintragen").doClick();
        });

        runOnEdt(() -> {
            LeaderboardNameEntryView entry = findComponent(panel, LeaderboardNameEntryView.class);
            assertNotNull(entry);
            assertTrue(entry.isVisible());
            JTextField field = findComponent(entry, JTextField.class);
            assertNotNull(field);
            field.setText("Calvin");
            findButton(entry, "Eintragen").doClick();
        });

        runOnEdt(() -> {
            LeaderboardView leaderboard = findComponent(panel, LeaderboardView.class);
            assertNotNull(leaderboard);
            assertTrue(leaderboard.isVisible());
            JTable table = findComponent(leaderboard, JTable.class);
            assertNotNull(table);
            assertEquals(1, table.getRowCount());
            assertEquals("Calvin", table.getValueAt(0, 1));
            assertEquals(50, table.getValueAt(0, 2));
        });

        assertEquals(List.of(new LeaderboardEntry("Calvin", 50)),
                leaderboardService.getEntries(GameStage.OBERLIGA));

        // Zweite Runde mit 3 Timeouts -> ResultView ohne Bestenlisten-Qualifikation
        runOnEdt(() -> findButton(findComponent(panel, LeaderboardView.class), "Zurück").doClick());
        runOnEdt(() -> findButton(findComponent(panel, ResultView.class), "Erneut spielen").doClick());
        runOnEdt(() -> scheduler.tickSeconds(90));

        runOnEdt(() -> {
            ResultView result = findComponent(panel, ResultView.class);
            assertNotNull(result);
            assertTrue(result.isVisible());
            assertTrue(containsLabelText(result, "Keine Leben mehr übrig."));
            assertFalse(findButton(result, "In Bestenliste eintragen").isVisible());
        });
    }

    private static void runOnEdt(Runnable action) throws Exception {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeAndWait(action);
        }
    }

    private static void layoutRecursively(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container nested) {
                layoutRecursively(nested);
            }
        }
    }

    private static void assertFullyWithinAncestors(Component component, Container root) {
        Rectangle componentBounds = SwingUtilities.convertRectangle(
                component.getParent(), component.getBounds(), root);
        assertFalse(componentBounds.isEmpty(), "Component has no visible bounds");
        for (Container parent = component.getParent(); parent != null && parent != root;
             parent = parent.getParent()) {
            Rectangle parentBounds = SwingUtilities.convertRectangle(
                    parent.getParent(), parent.getBounds(), root);
            assertTrue(parentBounds.contains(componentBounds),
                    "Component clipped by " + parent.getClass().getSimpleName()
                            + ": " + componentBounds + " outside " + parentBounds);
        }
    }

    private static void pressRecoveryKey(TerminalDisruptionView view, char key) {
        Object actionKey = view.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .get(KeyStroke.getKeyStroke(String.valueOf(key)));
        assertNotNull(actionKey);
        view.getActionMap().get(actionKey).actionPerformed(
                new ActionEvent(view, ActionEvent.ACTION_PERFORMED, actionKey.toString()));
    }

    private static boolean containsLabelText(Container root, String snippet) {
        return findLabelContaining(root, snippet) != null;
    }

    private static void assertEverydaySafetyAdvice(Container root) {
        assertTrue(containsLabelText(root, EverydaySafetyAdvice.TITLE));
        for (String action : EverydaySafetyAdvice.actions()) {
            assertTrue(containsLabelText(root, action));
        }
    }

    private static JLabel findLabelContaining(Container root, String snippet) {
        for (Component child : root.getComponents()) {
            if (child instanceof JLabel label && label.getText() != null && label.getText().contains(snippet)) {
                return label;
            }
            if (child instanceof Container container) {
                JLabel nested = findLabelContaining(container, snippet);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }

    private static JButton findButton(Container root, String text) {
        List<JButton> buttons = new ArrayList<>();
        collectComponents(root, JButton.class, buttons);
        return buttons.stream()
                .filter(button -> text.equals(button.getText()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Button nicht gefunden: " + text));
    }

    private static JButton findVisibleButton(Container root, String text) {
        List<JButton> buttons = new ArrayList<>();
        collectComponents(root, JButton.class, buttons);
        return buttons.stream()
                .filter(Component::isShowing)
                .filter(button -> text.equals(button.getText()))
                .findFirst()
                .or(() -> buttons.stream()
                        .filter(Component::isVisible)
                        .filter(button -> text.equals(button.getText()))
                        .findFirst())
                .orElseThrow(() -> new AssertionError("Sichtbarer Button nicht gefunden: " + text));
    }

    private static <T extends Component> T findComponent(Container root, Class<T> type) {
        List<T> found = new ArrayList<>();
        collectComponents(root, type, found);
        return found.isEmpty() ? null : found.getFirst();
    }

    private static <T extends Component> void collectComponents(Container root, Class<T> type, List<T> out) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) {
                out.add(type.cast(child));
            }
            if (child instanceof Container container) {
                collectComponents(container, type, out);
            }
        }
    }

    private static final class ManualScheduler implements TickScheduler {
        private Runnable tick;
        private boolean closed;

        @Override
        public AutoCloseable scheduleEverySecond(Runnable onTick) {
            this.tick = onTick;
            this.closed = false;
            return () -> closed = true;
        }

        void tickSeconds(int seconds) {
            for (int i = 0; i < seconds; i++) {
                if (!closed && tick != null) {
                    tick.run();
                }
            }
        }
    }

    private record StageTime(GameStage stage, int seconds, String display) {
    }
}
