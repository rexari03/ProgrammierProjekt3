package de.gatekeeper.controller;

import de.gatekeeper.domain.GameSession;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.service.GameSessionService;

import java.util.Objects;
import java.util.Optional;

public final class GameController {
    private final GameSessionService sessionService;
    private GameSession currentSession;

    public GameController(GameSessionService sessionService) {
        this.sessionService = Objects.requireNonNull(sessionService, "sessionService");
    }

    public GameSession startNewGame(GameStage stage) {
        currentSession = sessionService.startSession(stage);
        return currentSession;
    }

    public Optional<GameSession> getCurrentSession() {
        return Optional.ofNullable(currentSession);
    }

    public void returnToMenu() {
        currentSession = null;
    }
}
