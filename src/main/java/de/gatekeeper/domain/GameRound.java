package de.gatekeeper.domain;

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
    private int timedOutCases;
    private ControlCase currentControlCase;
    private boolean currentCaseResolved = true;
    private boolean terminalDisruptionOccurred;

    public GameRound(GameStage stage) {
        this(stage, List.of());
    }

    public GameRound(GameStage stage, List<ControlCase> controlCases) {
        this.stage = Objects.requireNonNull(stage, "stage");
        List<ControlCase> copy = List.copyOf(controlCases);
        if (copy.size() > stage.getControlCaseCount()) {
            throw new IllegalArgumentException("Zu viele Kontrollfälle für die Spielstufe");
        }
        this.controlCases = copy;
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

    public int getTimedOutCases() {
        return timedOutCases;
    }

    public GameStage getStage() {
        return stage;
    }

    public TicketTimer getTicketTimer() {
        return timer;
    }

    public ControlCase getCurrentControlCase() {
        return currentControlCase;
    }

    public boolean isCurrentCaseResolved() {
        return currentCaseResolved;
    }

    public boolean isOutOfLives() {
        return remainingLives == 0;
    }

    public boolean hasMoreControlCases() {
        return remainingLives > 0 && currentTicketNumber < controlCases.size();
    }

    public void applyResult(DecisionResult result) {
        Objects.requireNonNull(result, "result");
        if (state != GameState.RUNNING) {
            throw new IllegalStateException("Eine Entscheidung ist nur während des laufenden Spiels möglich");
        }
        currentCaseResolved = true;
        timer.pause();
        score += result.scoreChange();
        remainingLives = Math.max(0, remainingLives + result.livesChange());
        if (result.decisionCorrect()) {
            correctDecisions++;
        } else {
            incorrectDecisions++;
        }
    }

    /**
     * Verarbeitet ein abgelaufenes Ticket-Zeitlimit genau einmal und zieht ein Leben ab,
     * ohne die Zähler für richtige oder falsche Ticketentscheidungen zu verändern.
     */
    public boolean applyTimeout() {
        if (state != GameState.RUNNING || currentControlCase == null
                || currentCaseResolved || !timer.hasExpired()) {
            return false;
        }
        currentCaseResolved = true;
        timer.pause();
        remainingLives = Math.max(0, remainingLives - 1);
        timedOutCases++;
        return true;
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
        currentControlCase = controlCases.get(currentTicketNumber);
        currentTicketNumber++;
        currentCaseResolved = false;
        timer.reset();
        timer.start();
        return currentControlCase;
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
        if (!currentCaseResolved && !timer.hasExpired()) {
            timer.resume();
        }
    }

    public void simulateTerminalDisruption() {
        if (!stage.supportsTerminalDisruption()) {
            throw new IllegalStateException("Diese Spielstufe simuliert keinen Terminalabsturz");
        }
        state = state.transitionTo(GameState.TERMINAL_DISRUPTED);
        timer.pause();
    }

    public boolean beginTerminalDisruptionIfApplicable() {
        if (state != GameState.RUNNING || terminalDisruptionOccurred || !stage.supportsTerminalDisruption()
                || currentControlCase == null || currentCaseResolved
                || !currentControlCase.ticket().causesTerminalDisruption()) {
            return false;
        }
        simulateTerminalDisruption();
        terminalDisruptionOccurred = true;
        return true;
    }

    public void applyTerminalRecoveryFailure() {
        if (state != GameState.TERMINAL_DISRUPTED || remainingLives == 0) {
            throw new IllegalStateException("Keine aktive Terminal-Wiederherstellung");
        }
        remainingLives--;
    }

    public void restoreTerminal() {
        state = state.transitionTo(GameState.RUNNING);
        if (!currentCaseResolved && !timer.hasExpired()) {
            timer.resume();
        }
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
