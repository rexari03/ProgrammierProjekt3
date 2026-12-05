package de.gatekeeper.service;

import de.gatekeeper.domain.GameSession;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.GameState;

import java.util.Objects;

public final class GameSessionService {
    public GameSession startSession(GameStage stage) {
        return new GameSession(Objects.requireNonNull(stage, "stage"), GameState.RUNNING);
    }
}
