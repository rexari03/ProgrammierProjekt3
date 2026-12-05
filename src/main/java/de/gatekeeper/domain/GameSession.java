package de.gatekeeper.domain;

import java.util.Objects;

public record GameSession(GameStage stage, GameState state) {
    public GameSession {
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(state, "state");
    }

    public GameSession pause() {
        return new GameSession(stage, GameState.PAUSED);
    }

    public GameSession resume() {
        return new GameSession(stage, GameState.RUNNING);
    }

    public GameSession resume(GameState previousState) {
        Objects.requireNonNull(previousState, "previousState");
        if (previousState == GameState.PAUSED) {
            return new GameSession(stage, GameState.RUNNING);
        }
        return new GameSession(stage, previousState);
    }
}
