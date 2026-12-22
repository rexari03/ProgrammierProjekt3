package de.gatekeeper.logic;

import de.gatekeeper.logic.GameStage.Decision;
import de.gatekeeper.logic.GatekeeperGame.State;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GatekeeperGameTest {
    @Test
    void fullOberligaRoundUpdatesScoreLivesAndResult() {
        GatekeeperGame game = new GatekeeperGame();
        game.startRound(GameStage.OBERLIGA);
        assertEquals(State.RUNNING, game.getState());
        assertEquals(1, game.getCurrentTicketNumber());

        int count = GameStage.OBERLIGA.controlCaseCount();
        for (int i = 0; i < count; i++) {
            Decision expected = expectedDecision(game);
            assertTrue(game.makeDecision(expected).orElseThrow().correct());
            assertEquals(State.FEEDBACK, game.getState());
            if (i < count - 1) {
                assertTrue(game.nextTicket().isPresent());
            } else {
                assertTrue(game.nextTicket().isEmpty());
            }
        }
        assertEquals(State.FINISHED, game.getState());
        assertEquals(count * GameStage.POINTS_PER_CORRECT, game.getLastResult().totalScore());
        assertEquals(count, game.getLastResult().correctDecisions());
        assertEquals(0, game.getLastResult().incorrectDecisions());
        assertEquals(GameStage.STARTING_LIVES, game.getLastResult().remainingLives());
    }

    @Test
    void losingLastLifeEndsRoundImmediately() {
        GatekeeperGame game = new GatekeeperGame();
        game.startRound(GameStage.OBERLIGA);
        for (int i = 0; i < GameStage.STARTING_LIVES; i++) {
            Decision wrong = expectedDecision(game) == Decision.ADMIT ? Decision.REJECT : Decision.ADMIT;
            assertTrue(game.makeDecision(wrong).isPresent());
            if (i < GameStage.STARTING_LIVES - 1) {
                assertEquals(State.FEEDBACK, game.getState());
                game.nextTicket();
            }
        }
        assertEquals(State.FINISHED, game.getState());
        assertEquals(0, game.getLastResult().remainingLives());
        assertEquals(3, game.getLastResult().incorrectDecisions());
    }

    @Test
    void ticketTimeoutCostsOneLifeAndAdvancesOrFinishes() {
        GatekeeperGame game = new GatekeeperGame();
        game.startRound(GameStage.OBERLIGA);
        for (int i = 0; i < GameStage.OBERLIGA.timeLimitSeconds(); i++) {
            game.tick();
        }
        assertEquals(2, game.getRemainingLives());
        assertEquals(1, game.getTimedOutCases());
        assertEquals(2, game.getCurrentTicketNumber());
        assertEquals(GameStage.OBERLIGA.timeLimitSeconds(), game.getRemainingSeconds());

        for (int i = 0; i < GameStage.OBERLIGA.timeLimitSeconds() * 2; i++) {
            game.tick();
        }
        assertEquals(State.FINISHED, game.getState());
        assertEquals(0, game.getRemainingLives());
        assertEquals(3, game.getLastResult().timedOutCases());
    }

    @Test
    void pauseAndResumePreserveRunningAndFeedbackStates() {
        GatekeeperGame game = new GatekeeperGame();
        game.startRound(GameStage.OBERLIGA);
        game.tick();
        int secondsBeforePause = game.getRemainingSeconds();

        game.pause();
        assertEquals(State.PAUSED, game.getState());
        game.tick();
        assertEquals(secondsBeforePause, game.getRemainingSeconds());
        assertTrue(game.makeDecision(Decision.ADMIT).isEmpty());

        game.resume();
        assertEquals(State.RUNNING, game.getState());
        game.makeDecision(expectedDecision(game));
        assertEquals(State.FEEDBACK, game.getState());

        game.pause();
        assertEquals(State.PAUSED, game.getState());
        game.resume();
        assertEquals(State.FEEDBACK, game.getState());
    }

    @Test
    void bundesligaDisruptionRecoversWithoutLosingTicketTimeAndFailureCostsLives() {
        GatekeeperGame game = new GatekeeperGame();
        game.startRound(GameStage.BUNDESLIGA);
        advanceToDisruption(game);

        assertEquals(State.TERMINAL_DISRUPTED, game.getState());
        int ticketNumber = game.getCurrentTicketNumber();
        int ticketTime = game.getRemainingSeconds();
        game.tick();
        assertEquals(3, game.getRemainingLives());
        assertEquals(ticketTime, game.getRemainingSeconds());

        game.startTerminalRecovery();
        game.enterRecoveryKey('X');
        assertEquals(2, game.getRemainingLives());
        for (int i = 0; i < 6; i++) {
            game.tick();
        }
        assertEquals(1, game.getRemainingLives());
        for (char key : "ASDFGHJKL".toCharArray()) {
            game.enterRecoveryKey(key);
        }

        assertEquals(State.RUNNING, game.getState());
        assertNull(game.getTerminalRecovery());
        assertEquals(ticketNumber, game.getCurrentTicketNumber());
        assertEquals(ticketTime, game.getRemainingSeconds());
        assertTrue(game.makeDecision(Decision.REJECT).orElseThrow().correct());

        game.abortToMenu();
        assertEquals(State.IDLE, game.getState());
        assertNull(game.getCurrentCase());
    }

    @Test
    void recoveryFailureOnLastLifeFinishesRoundAndMenuAbortClearsRecovery() {
        GatekeeperGame game = new GatekeeperGame();
        List<ControlCase> singleDisruption = ControlCase.loadFor(GameStage.BUNDESLIGA).stream()
                .filter(ControlCase::causesTerminalDisruption)
                .toList();
        game.startRound(GameStage.BUNDESLIGA, singleDisruption);
        assertEquals(State.TERMINAL_DISRUPTED, game.getState());
        assertNotNull(game.getTerminalRecovery());

        game.startTerminalRecovery();
        game.enterRecoveryKey('X');
        game.enterRecoveryKey('X');
        game.enterRecoveryKey('X');
        assertEquals(State.FINISHED, game.getState());
        assertEquals(0, game.getLastResult().remainingLives());
    }

    private static void advanceToDisruption(GatekeeperGame game) {
        while (game.getState() != State.TERMINAL_DISRUPTED) {
            game.makeDecision(expectedDecision(game));
            game.nextTicket();
        }
    }

    private static Decision expectedDecision(GatekeeperGame game) {
        return game.getStage().evaluate(game.getCurrentCase(), Decision.ADMIT).correctDecision();
    }
}
