package de.gatekeeper.service;

import de.gatekeeper.domain.GameSession;
import de.gatekeeper.domain.GameStage;

import java.util.Objects;

public final class GameSessionService {
    public GameSession startSession(GameStage stage) {
        return GameSession.start(Objects.requireNonNull(stage, "stage"));
    }
}
