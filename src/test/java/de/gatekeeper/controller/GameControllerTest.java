package de.gatekeeper.controller;

import de.gatekeeper.domain.AdmissionDecision;
import de.gatekeeper.domain.DecisionResult;
import de.gatekeeper.domain.GameRound;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.GameState;
import de.gatekeeper.domain.RoundResult;
import de.gatekeeper.domain.TicketValidationService;
import de.gatekeeper.service.ControlCaseCatalog;
import de.gatekeeper.service.GameSessionService;
import de.gatekeeper.service.TickScheduler;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameControllerTest {
    @Test
    void markedCaseTriggersRecoveryAndResumesSameTicketWithoutLosingTime() {
        FakeScheduler scheduler = new FakeScheduler();
        AtomicLong clock = new AtomicLong();
        GameController controller = newController(scheduler, clock);
        controller.startNewGame(GameStage.BUNDESLIGA);
        advanceToDisruption(controller);
        GameRound round = controller.getCurrentRound().orElseThrow();
        int ticketNumber = round.getCurrentTicketNumber();
        int ticketTime = round.getTicketTimer().getRemainingTimeSeconds();
        assertEquals(GameState.TERMINAL_DISRUPTED, round.getState());
        assertEquals(GameState.TERMINAL_DISRUPTED, controller.getCurrentSession().orElseThrow().state());
        assertTrue(controller.makeDecision(AdmissionDecision.REJECT).isEmpty());

        clock.addAndGet(TimeUnit.SECONDS.toNanos(30));
        scheduler.tickSeconds(3);
        assertEquals(3, round.getRemainingLives());
        assertEquals(ticketTime, round.getTicketTimer().getRemainingTimeSeconds());
        controller.startTerminalRecovery();
        for (char key : "ASDFGHJKL".toCharArray()) {
            controller.enterRecoveryKey(key);
        }

        assertEquals(ScreenType.GAME, controller.getCurrentScreen());
        assertEquals(GameState.RUNNING, round.getState());
        assertEquals(GameState.RUNNING, controller.getCurrentSession().orElseThrow().state());
        assertEquals(ticketNumber, round.getCurrentTicketNumber());
        assertEquals(ticketTime, round.getTicketTimer().getRemainingTimeSeconds());
        assertTrue(round.getTicketTimer().isRunning());
        assertTrue(controller.makeDecision(AdmissionDecision.REJECT).orElseThrow().decisionCorrect());
    }

    @Test
    void recoveryFailureAndTimeoutCostOneLifeEachAndLastFailureEndsRound() {
        FakeScheduler scheduler = new FakeScheduler();
        AtomicLong clock = new AtomicLong();
        GameController controller = newController(scheduler, clock);
        controller.startNewGame(GameStage.BUNDESLIGA);
        advanceToDisruption(controller);
        GameRound round = controller.getCurrentRound().orElseThrow();
        controller.startTerminalRecovery();

        controller.enterRecoveryKey('X');
        assertEquals(2, round.getRemainingLives());
        assertEquals(1, controller.getTerminalRecovery().orElseThrow().getStep());
        scheduler.tickSeconds(1);
        assertEquals(2, round.getRemainingLives());
        clock.addAndGet(TimeUnit.SECONDS.toNanos(6));
        scheduler.tickSeconds(1);
        assertEquals(1, round.getRemainingLives());
        assertEquals(1, controller.getTerminalRecovery().orElseThrow().getStep());
        assertEquals(6, controller.getTerminalRecovery().orElseThrow().getRemainingSeconds());
        scheduler.tickSeconds(1);
        assertEquals(1, round.getRemainingLives());

        controller.enterRecoveryKey('X');
        assertEquals(0, round.getRemainingLives());
        assertEquals(ScreenType.RESULT, controller.getCurrentScreen());
        assertEquals(0, controller.getLastRoundResult().orElseThrow().remainingLives());
        assertTrue(scheduler.closed.get());
        controller.enterRecoveryKey('X');
        assertEquals(0, round.getRemainingLives());
    }

    @Test
    void caseReachedByTicketTimeoutAlsoTriggersDisruptionAndMenuStopsRecovery() {
        FakeScheduler scheduler = new FakeScheduler();
        AtomicLong clock = new AtomicLong();
        GameController controller = newController(scheduler, clock);
        controller.startNewGame(GameStage.BUNDESLIGA);
        int disruptionIndex = 0;
        var cases = new ControlCaseCatalog().loadCases(GameStage.BUNDESLIGA);
        while (!cases.get(disruptionIndex).ticket().causesTerminalDisruption()) {
            disruptionIndex++;
        }
        for (int i = 0; i < disruptionIndex - 1; i++) {
            assertTrue(controller.makeDecision(expectedDecision(controller)).orElseThrow().decisionCorrect());
            assertTrue(controller.goToNextTicket().isPresent());
        }
        scheduler.tickSeconds(GameStage.BUNDESLIGA.getTimeLimitPerTicketSeconds());
        assertEquals(ScreenType.TERMINAL_DISRUPTION, controller.getCurrentScreen());
        assertEquals(2, controller.getCurrentRound().orElseThrow().getRemainingLives());
        controller.startTerminalRecovery();
        controller.returnToMenu();
        assertTrue(scheduler.closed.get());
        assertTrue(controller.getTerminalRecovery().isEmpty());
        controller.enterRecoveryKey('X');
        assertEquals(ScreenType.MAIN_MENU, controller.getCurrentScreen());
    }

    @Test
    void inputAtDeadlineCostsOnlyOneLifeAndRepeatsCurrentStep() {
        FakeScheduler scheduler = new FakeScheduler();
        AtomicLong clock = new AtomicLong();
        GameController controller = newController(scheduler, clock);
        controller.startNewGame(GameStage.BUNDESLIGA);
        advanceToDisruption(controller);
        controller.startTerminalRecovery();
        controller.enterRecoveryKey('A');
        controller.enterRecoveryKey('S');
        controller.enterRecoveryKey('D');
        clock.addAndGet(TimeUnit.SECONDS.toNanos(4));
        controller.enterRecoveryKey('F');

        GameRound round = controller.getCurrentRound().orElseThrow();
        assertEquals(2, round.getRemainingLives());
        assertEquals(2, controller.getTerminalRecovery().orElseThrow().getStep());
        assertEquals(0, controller.getTerminalRecovery().orElseThrow().getEnteredCount());
        scheduler.tickSeconds(1);
        assertEquals(2, round.getRemainingLives());
        for (char key : "DFGHJKL".toCharArray()) {
            controller.enterRecoveryKey(key);
        }
        assertEquals(ScreenType.GAME, controller.getCurrentScreen());
        assertEquals(2, round.getRemainingLives());
    }

    @Test
    void pauseAndResumeKeepTheCurrentStageAndFreezeRemainingTime() {
        FakeScheduler scheduler = new FakeScheduler();
        GameController controller = newController(scheduler);

        controller.startNewGame(GameStage.REGIONALLIGA);
        GameRound round = controller.getCurrentRound().orElseThrow();
        assertEquals(30, round.getTicketTimer().getRemainingTimeSeconds());

        scheduler.tickSeconds(7);
        assertEquals(23, round.getTicketTimer().getRemainingTimeSeconds());

        controller.pause();
        assertEquals(GameState.PAUSED, controller.getCurrentSession().orElseThrow().state());
        assertEquals(ScreenType.PAUSE, controller.getCurrentScreen());
        assertFalse(round.getTicketTimer().isRunning());

        scheduler.tickSeconds(5);
        assertEquals(23, round.getTicketTimer().getRemainingTimeSeconds());

        controller.resume();
        assertEquals(GameState.RUNNING, controller.getCurrentSession().orElseThrow().state());
        assertEquals(ScreenType.GAME, controller.getCurrentScreen());
        assertTrue(round.getTicketTimer().isRunning());

        scheduler.tickSeconds(3);
        assertEquals(20, round.getTicketTimer().getRemainingTimeSeconds());
    }

    @Test
    void rulesDoNotChangeTheRunningSession() {
        GameController controller = new GameController(new GameSessionService());
        controller.startNewRound(GameStage.OBERLIGA);

        controller.openRules();
        assertEquals(GameState.RUNNING, controller.getCurrentSession().orElseThrow().state());
        assertEquals(ScreenType.RULES, controller.getCurrentScreen());

        controller.closeRules();
        assertEquals(ScreenType.GAME, controller.getCurrentScreen());
        assertTrue(controller.getCurrentSession().isPresent());
    }

    @Test
    void soundAndMenuNavigationAreCoordinatedAndTimerStopsOnQuit() {
        FakeScheduler scheduler = new FakeScheduler();
        GameController controller = newController(scheduler);

        assertTrue(controller.isSoundEnabled());
        assertFalse(controller.toggleSound());
        assertFalse(controller.isSoundEnabled());

        controller.openSettings();
        assertEquals(ScreenType.SETTINGS, controller.getCurrentScreen());
        controller.closeSettings();
        assertEquals(ScreenType.MAIN_MENU, controller.getCurrentScreen());

        controller.startNewGame(GameStage.OBERLIGA);
        assertFalse(scheduler.closed.get());
        controller.quitGame();

        assertTrue(scheduler.closed.get());
        assertTrue(controller.getCurrentSession().isEmpty());
        assertTrue(controller.getCurrentRound().isEmpty());
        assertEquals(ScreenType.MAIN_MENU, controller.getCurrentScreen());
    }

    @Test
    void fullRoundUpdatesScoreLivesFeedbackAndFinishesAfterLastTicket() {
        FakeScheduler scheduler = new FakeScheduler();
        GameController controller = newController(scheduler);
        controller.startNewGame(GameStage.OBERLIGA);

        for (int i = 0; i < 3; i++) {
            AdmissionDecision expected = expectedDecision(controller);
            DecisionResult res = controller.makeDecision(expected).orElseThrow();
            assertTrue(res.decisionCorrect());
            assertEquals(ScreenType.FEEDBACK, controller.getCurrentScreen());
            // Konkurrierende zweite Entscheidung auf demselben Fall wird ignoriert
            assertTrue(controller.makeDecision(opposite(expected)).isEmpty());
            assertTrue(controller.goToNextTicket().isPresent());
            assertEquals(30, controller.getCurrentRound().orElseThrow()
                    .getTicketTimer().getRemainingTimeSeconds());
        }

        // Fall 4 falsch beantworten -> -1 Leben, danach Fall 5 richtig -> Runde endet
        DecisionResult wrong = controller.makeDecision(opposite(expectedDecision(controller))).orElseThrow();
        assertFalse(wrong.decisionCorrect());
        assertTrue(controller.goToNextTicket().isPresent());

        DecisionResult last = controller.makeDecision(expectedDecision(controller)).orElseThrow();
        assertTrue(last.decisionCorrect());
        assertTrue(controller.goToNextTicket().isEmpty());

        assertEquals(ScreenType.RESULT, controller.getCurrentScreen());
        assertTrue(scheduler.closed.get());
        RoundResult summary = controller.getLastRoundResult().orElseThrow();
        assertEquals(40, summary.totalScore());
        assertEquals(4, summary.correctDecisions());
        assertEquals(1, summary.incorrectDecisions());
        assertEquals(2, summary.remainingLives());
    }

    @Test
    void timeoutDeductsOneLifeWithoutScoringAsDecisionAndEndsRoundAtZeroLives() {
        FakeScheduler scheduler = new FakeScheduler();
        GameController controller = newController(scheduler);
        controller.startNewGame(GameStage.BUNDESLIGA);
        GameRound round = controller.getCurrentRound().orElseThrow();

        // 25 Sekunden pro Ticket in Bundesliga -> 2 Timeouts lassen 1 Leben uebrig
        scheduler.tickSeconds(25);
        assertEquals(2, round.getRemainingLives());
        assertEquals(2, round.getCurrentTicketNumber());
        assertEquals(1, round.getTimedOutCases());
        assertEquals(0, round.getCorrectDecisions());
        assertEquals(0, round.getIncorrectDecisions());

        scheduler.tickSeconds(25);
        assertEquals(1, round.getRemainingLives());
        assertEquals(3, round.getCurrentTicketNumber());

        // 3. Timeout beendet die Runde sofort (0 Leben) und schliesst Timer
        scheduler.tickSeconds(25);
        assertEquals(0, round.getRemainingLives());
        assertEquals(3, round.getTimedOutCases());
        assertEquals(ScreenType.RESULT, controller.getCurrentScreen());
        assertTrue(scheduler.closed.get());
        assertTrue(controller.makeDecision(AdmissionDecision.ADMIT).isEmpty());
    }

    @Test
    void ticksAreIgnoredWhileRulesOrFeedbackScreenIsOpen() {
        FakeScheduler scheduler = new FakeScheduler();
        GameController controller = newController(scheduler);
        controller.startNewGame(GameStage.OBERLIGA);
        GameRound round = controller.getCurrentRound().orElseThrow();

        scheduler.tickSeconds(5);
        assertEquals(25, round.getTicketTimer().getRemainingTimeSeconds());

        controller.openRules();
        scheduler.tickSeconds(25);
        assertEquals(25, round.getTicketTimer().getRemainingTimeSeconds());
        assertEquals(3, round.getRemainingLives());

        controller.closeRules();
        scheduler.tickSeconds(5);
        assertEquals(20, round.getTicketTimer().getRemainingTimeSeconds());

        assertTrue(controller.makeDecision(AdmissionDecision.ADMIT).isPresent());
        assertEquals(ScreenType.FEEDBACK, controller.getCurrentScreen());
        scheduler.tickSeconds(30);
        assertEquals(20, round.getTicketTimer().getRemainingTimeSeconds());
        assertEquals(3, round.getRemainingLives());
        assertEquals(0, round.getTimedOutCases());
    }

    @Test
    void timeoutOnLastTicketFinishesRoundWithRemainingLife() {
        FakeScheduler scheduler = new FakeScheduler();
        GameController controller = newController(scheduler);
        controller.startNewGame(GameStage.OBERLIGA);
        GameRound round = controller.getCurrentRound().orElseThrow();

        // 4 regulaere Faelle: 3 richtig, 1 falsch -> 2 Leben uebrig vor Ticket 5
        for (int i = 0; i < 3; i++) {
            assertTrue(controller.makeDecision(expectedDecision(controller)).orElseThrow().decisionCorrect());
            assertTrue(controller.goToNextTicket().isPresent());
        }
        assertFalse(controller.makeDecision(opposite(expectedDecision(controller))).orElseThrow().decisionCorrect());
        assertTrue(controller.goToNextTicket().isPresent());
        assertEquals(2, round.getRemainingLives());
        assertEquals(5, round.getCurrentTicketNumber());

        // Timeout beim letzten Ticket beendet Runde mit 1 verbleibendem Leben
        scheduler.tickSeconds(30);
        assertEquals(ScreenType.RESULT, controller.getCurrentScreen());
        assertTrue(scheduler.closed.get());
        RoundResult result = controller.getLastRoundResult().orElseThrow();
        assertEquals(1, result.remainingLives());
        assertEquals(1, round.getTimedOutCases());
        assertEquals(30, result.totalScore());
    }

    private static AdmissionDecision expectedDecision(GameController controller) {
        GameStage stage = controller.getCurrentRound().orElseThrow().getStage();
        return new TicketValidationService()
                .evaluateDecision(controller.getCurrentControlCase().orElseThrow(), stage, AdmissionDecision.ADMIT)
                .correctDecision();
    }

    private static AdmissionDecision opposite(AdmissionDecision decision) {
        return decision == AdmissionDecision.ADMIT ? AdmissionDecision.REJECT : AdmissionDecision.ADMIT;
    }

    @Test
    void pauseAndResumeFromFeedbackRestoreFeedbackScreenEvenAfterOpeningRules() {
        FakeScheduler scheduler = new FakeScheduler();
        GameController controller = newController(scheduler);
        controller.startNewGame(GameStage.OBERLIGA);

        assertTrue(controller.makeDecision(expectedDecision(controller)).isPresent());
        assertEquals(ScreenType.FEEDBACK, controller.getCurrentScreen());

        controller.pause();
        assertEquals(ScreenType.PAUSE, controller.getCurrentScreen());

        controller.openRules();
        assertEquals(ScreenType.RULES, controller.getCurrentScreen());
        controller.closeRules();
        assertEquals(ScreenType.PAUSE, controller.getCurrentScreen());

        controller.resume();
        assertEquals(ScreenType.FEEDBACK, controller.getCurrentScreen());
    }

    private static GameController newController(FakeScheduler scheduler) {
        return new GameController(
                new GameSessionService(),
                new ControlCaseCatalog(),
                new TicketValidationService(),
                scheduler);
    }

    private static GameController newController(FakeScheduler scheduler, AtomicLong clock) {
        return new GameController(new GameSessionService(), new ControlCaseCatalog(),
                new TicketValidationService(), scheduler, clock::get);
    }

    private static void advanceToDisruption(GameController controller) {
        while (controller.getCurrentScreen() == ScreenType.GAME) {
            assertTrue(controller.makeDecision(expectedDecision(controller)).orElseThrow().decisionCorrect());
            assertTrue(controller.goToNextTicket().isPresent());
        }
        assertEquals(ScreenType.TERMINAL_DISRUPTION, controller.getCurrentScreen());
        assertTrue(controller.getCurrentControlCase().orElseThrow().ticket().causesTerminalDisruption());
    }

    private static final class FakeScheduler implements TickScheduler {
        private Runnable tick;
        private final AtomicBoolean closed = new AtomicBoolean();

        @Override
        public AutoCloseable scheduleEverySecond(Runnable onTick) {
            this.tick = onTick;
            this.closed.set(false);
            return () -> closed.set(true);
        }

        void tickSeconds(int seconds) {
            for (int i = 0; i < seconds; i++) {
                if (!closed.get()) {
                    tick.run();
                }
            }
        }
    }
}
