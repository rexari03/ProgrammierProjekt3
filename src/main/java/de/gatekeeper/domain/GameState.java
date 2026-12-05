package de.gatekeeper.domain;

public enum GameState {
    RUNNING,
    PAUSED,
    TERMINAL_DISRUPTED,
    FINISHED;

    public boolean canTransitionTo(GameState target) {
        if (target == null) {
            return false;
        }
        if (target == this) {
            return true;
        }
        return switch (this) {
            case RUNNING -> target == PAUSED || target == TERMINAL_DISRUPTED || target == FINISHED;
            case PAUSED -> target == RUNNING || target == FINISHED;
            case TERMINAL_DISRUPTED -> target == RUNNING || target == FINISHED;
            case FINISHED -> false;
        };
    }

    public GameState transitionTo(GameState target) {
        if (!canTransitionTo(target)) {
            throw new IllegalStateException("Zustandsübergang von " + this + " zu " + target + " ist nicht erlaubt");
        }
        return target;
    }
}
