package de.gatekeeper.domain;

import java.util.Objects;

public record GameSession(GameStage stage, GameState state) {
    public GameSession {
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(state, "state");
    }
}
