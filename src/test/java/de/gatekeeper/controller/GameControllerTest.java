package de.gatekeeper.controller;

import de.gatekeeper.domain.GameState;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.service.GameSessionService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameControllerTest {
    @Test
    void pauseAndResumeKeepTheCurrentStage() {
        GameController controller = new GameController(new GameSessionService());

        controller.startNewGame(GameStage.REGIONALLIGA);
        controller.pause();

        assertEquals(GameState.PAUSED,
                controller.getCurrentSession().orElseThrow().state());
        assertEquals(ScreenType.PAUSE, controller.getCurrentScreen());

        controller.resume();

        assertEquals(GameState.RUNNING,
                controller.getCurrentSession().orElseThrow().state());
        assertEquals(ScreenType.GAME, controller.getCurrentScreen());
    }

    @Test
    void rulesDoNotChangeTheRunningSession() {
        GameController controller = new GameController(new GameSessionService());
        controller.startNewRound(GameStage.OBERLIGA);

        controller.openRules();

        assertEquals(GameState.RUNNING,
                controller.getCurrentSession().orElseThrow().state());
        assertEquals(ScreenType.RULES, controller.getCurrentScreen());

        controller.closeRules();

        assertEquals(ScreenType.GAME, controller.getCurrentScreen());
        assertTrue(controller.getCurrentSession().isPresent());
    }

    @Test
    void soundAndMenuNavigationAreCoordinatedByTheController() {
        GameController controller = new GameController(new GameSessionService());

        assertTrue(controller.isSoundEnabled());
        assertFalse(controller.toggleSound());
        assertFalse(controller.isSoundEnabled());

        controller.openSettings();
        assertEquals(ScreenType.SETTINGS, controller.getCurrentScreen());
        controller.closeSettings();
        assertEquals(ScreenType.MAIN_MENU, controller.getCurrentScreen());

        controller.quitGame();
        assertTrue(controller.getCurrentSession().isEmpty());
        assertEquals(ScreenType.MAIN_MENU, controller.getCurrentScreen());
    }
}
