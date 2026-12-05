package de.gatekeeper.controller;

import de.gatekeeper.domain.GameSession;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.GameState;
import de.gatekeeper.service.GameSessionService;

import java.util.Objects;
import java.util.Optional;

public final class GameController {
    private final GameSessionService sessionService;
    private GameSession currentSession;
    private GameState previousStateBeforePause;
    private boolean soundEnabled = true;
    private ScreenType currentScreen = ScreenType.MAIN_MENU;
    private ScreenType previousScreen = ScreenType.MAIN_MENU;

    public GameController(GameSessionService sessionService) {
        this.sessionService = Objects.requireNonNull(sessionService, "sessionService");
    }

    public GameSession startNewGame(GameStage stage) {
        currentSession = sessionService.startSession(stage);
        previousStateBeforePause = null;
        showScreen(ScreenType.GAME);
        return currentSession;
    }

    public GameSession startNewRound(GameStage stage) {
        return startNewGame(stage);
    }

    public Optional<GameSession> getCurrentSession() {
        return Optional.ofNullable(currentSession);
    }

    public void returnToMenu() {
        currentSession = null;
        previousStateBeforePause = null;
        showScreen(ScreenType.MAIN_MENU);
    }

    public GameSession pause() {
        if (currentSession != null) {
            previousStateBeforePause = currentSession.state();
            currentSession = currentSession.pause();
        }
        showScreen(ScreenType.PAUSE);
        return currentSession;
    }

    public GameSession resume() {
        if (currentSession != null) {
            currentSession = previousStateBeforePause == null
                    ? currentSession.resume()
                    : currentSession.resume(previousStateBeforePause);
            previousStateBeforePause = null;
        }
        showScreen(ScreenType.GAME);
        return currentSession;
    }

    public boolean toggleSound() {
        soundEnabled = !soundEnabled;
        return soundEnabled;
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public void showScreen(ScreenType screen) {
        Objects.requireNonNull(screen, "screen");
        if (screen != currentScreen
                && (screen == ScreenType.RULES
                || screen == ScreenType.SETTINGS
                || screen == ScreenType.PAUSE)) {
            previousScreen = currentScreen;
        }
        currentScreen = screen;
    }

    public void openSettings() {
        showScreen(ScreenType.SETTINGS);
    }

    public void openRules() {
        showScreen(ScreenType.RULES);
    }

    public void closeRules() {
        showScreen(previousScreen);
    }

    public void closeSettings() {
        showScreen(previousScreen);
    }

    public ScreenType getCurrentScreen() {
        return currentScreen;
    }

    public ScreenType getPreviousScreen() {
        return previousScreen;
    }

    public void quitGame() {
        returnToMenu();
    }
}
