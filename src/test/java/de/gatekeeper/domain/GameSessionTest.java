package de.gatekeeper.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameSessionTest {
    @Test
    void newSessionStartsRunning() {
        GameSession session = new GameSessionServiceStub().startSession(GameStage.OBERLIGA);

        assertEquals(GameStage.OBERLIGA, session.stage());
        assertEquals(GameState.RUNNING, session.state());
    }

    @Test
    void runningSessionCanPauseResumeAndFinish() {
        GameSession session = GameSession.start(GameStage.OBERLIGA);

        session = session.pause();
        assertEquals(GameState.PAUSED, session.state());
        session = session.resume();
        assertEquals(GameState.RUNNING, session.state());
        assertEquals(GameState.FINISHED, session.finish().state());
    }

    @Test
    void terminalDisruptionRequiresBundesligaAndCanBeRestored() {
        GameSession bundesliga = GameSession.start(GameStage.BUNDESLIGA);
        GameSession disrupted = bundesliga.simulateTerminalDisruption();

        assertEquals(GameState.TERMINAL_DISRUPTED, disrupted.state());
        assertEquals(GameState.RUNNING, disrupted.restoreTerminal().state());
        assertThrows(IllegalStateException.class,
                () -> GameSession.start(GameStage.REGIONALLIGA).simulateTerminalDisruption());
    }

    @Test
    void finishedSessionRejectsFurtherTransitions() {
        GameSession finished = GameSession.start(GameStage.OBERLIGA).finish();

        assertEquals(GameState.FINISHED, finished.state());
        assertThrows(IllegalStateException.class, finished::pause);
        assertThrows(IllegalStateException.class, finished::resume);
    }

    private static final class GameSessionServiceStub {
        GameSession startSession(GameStage stage) {
            return GameSession.start(stage);
        }
    }
}
