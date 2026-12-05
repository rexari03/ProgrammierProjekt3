package de.gatekeeper.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class GameRound {
    private final GameStage stage;
    private final List<ControlCase> controlCases;
    private final TicketTimer timer;
    private GameState state;
    private int score;
    private int remainingLives;
    private int currentTicketNumber;
    private int correctDecisions;
    private int incorrectDecisions;

    public GameRound(GameStage stage) {
        this(stage, ControlCaseCatalog.forStage(stage));
    }

    public GameRound(GameStage stage, List<ControlCase> controlCases) {
        this.stage = Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(controlCases, "controlCases");
        var copy = new ArrayList<ControlCase>(controlCases.size());
        for (ControlCase controlCase : controlCases) {
            copy.add(Objects.requireNonNull(controlCase, "controlCase"));
        }
        if (copy.size() > stage.getControlCaseCount()) {
            throw new IllegalArgumentException("Zu viele Kontrollfälle für die Spielstufe");
        }
        this.controlCases = List.copyOf(copy);
        this.timer = new TicketTimer(stage.getTimeLimitPerTicketSeconds());
        this.state = GameState.RUNNING;
        this.remainingLives = stage.getStartingLives();
    }

    public GameState getState() {
        return state;
    }

    public int getScore() {
        return score;
    }

    public int getRemainingLives() {
        return remainingLives;
    }

    public int getCurrentTicketNumber() {
        return currentTicketNumber;
    }

    public int getCorrectDecisions() {
        return correctDecisions;
    }

    public int getIncorrectDecisions() {
        return incorrectDecisions;
    }

    public GameStage getStage() {
        return stage;
    }

    public TicketTimer getTicketTimer() {
        return timer;
    }

    public void applyResult(DecisionResult result) {
        Objects.requireNonNull(result, "result");
        if (state != GameState.RUNNING) {
            throw new IllegalStateException("Eine Entscheidung ist nur während des laufenden Spiels möglich");
        }
        score += result.getScoreChange();
        remainingLives += result.getLivesChange();
        if (remainingLives < 0) {
            remainingLives = 0;
        }
        if (result.isDecisionCorrect()) {
            correctDecisions++;
        } else {
            incorrectDecisions++;
        }
    }

    public ControlCase nextControlCase() {
        if (state != GameState.RUNNING) {
            throw new IllegalStateException("Ein nächster Kontrollfall ist nur während des laufenden Spiels verfügbar");
        }
        if (remainingLives == 0) {
            throw new IllegalStateException("Die Runde ist wegen fehlender Leben beendet");
        }
        if (currentTicketNumber >= controlCases.size()) {
            throw new IllegalStateException("Keine weiteren Kontrollfälle verfügbar");
        }
        ControlCase controlCase = controlCases.get(currentTicketNumber);
        currentTicketNumber++;
        timer.reset();
        timer.start();
        return controlCase;
    }

    public boolean hasTimerExpired() {
        return timer.hasExpired();
    }

    public void pause() {
        state = state.transitionTo(GameState.PAUSED);
        timer.pause();
    }

    public void resume() {
        state = state.transitionTo(GameState.RUNNING);
        timer.resume();
    }

    public void simulateTerminalDisruption() {
        if (!stage.supportsTerminalDisruption()) {
            throw new IllegalStateException("Diese Spielstufe simuliert keinen Terminalabsturz");
        }
        state = state.transitionTo(GameState.TERMINAL_DISRUPTED);
        timer.pause();
    }

    public void restoreTerminal() {
        state = state.transitionTo(GameState.RUNNING);
        timer.resume();
    }

    public RoundResult finish() {
        state = state.transitionTo(GameState.FINISHED);
        timer.pause();
        return new RoundResult(stage, score, correctDecisions, incorrectDecisions, remainingLives);
    }

    public boolean isFinished() {
        return state == GameState.FINISHED;
    }
}
