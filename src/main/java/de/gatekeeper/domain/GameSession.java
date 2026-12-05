package de.gatekeeper.domain;

import java.util.Objects;

public record GameSession(GameStage stage, GameState state) {
    public GameSession {
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(state, "state");
    }

    public static GameSession start(GameStage stage) {
        return new GameSession(Objects.requireNonNull(stage, "stage"), GameState.RUNNING);
    }

    public GameSession pause() {
        return withState(state.transitionTo(GameState.PAUSED));
    }

    public GameSession resume() {
        return withState(state.transitionTo(GameState.RUNNING));
    }

    public GameSession resume(GameState previousState) {
        Objects.requireNonNull(previousState, "previousState");
        if (previousState == GameState.PAUSED) {
            return resume();
        }
        return withState(previousState);
    }

    public GameSession simulateTerminalDisruption() {
        if (!stage.supportsTerminalDisruption()) {
            throw new IllegalStateException("Diese Spielstufe simuliert keinen Terminalabsturz");
        }
        return withState(state.transitionTo(GameState.TERMINAL_DISRUPTED));
    }

    public GameSession restoreTerminal() {
        return withState(state.transitionTo(GameState.RUNNING));
    }

    public GameSession finish() {
        return withState(state.transitionTo(GameState.FINISHED));
    }

    public GameSession pauseGame() {
        return pause();
    }

    public GameSession resumeGame() {
        return resume();
    }

    public GameSession finishGame() {
        return finish();
    }

    public GameSession withState(GameState targetState) {
        GameState newState = Objects.requireNonNull(targetState, "targetState");
        if (newState == state) {
            return this;
        }
        return new GameSession(stage, state.transitionTo(newState));
    }
}
