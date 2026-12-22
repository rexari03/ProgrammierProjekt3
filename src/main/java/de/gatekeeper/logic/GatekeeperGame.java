package de.gatekeeper.logic;

import de.gatekeeper.logic.GameStage.Decision;
import de.gatekeeper.logic.GameStage.DecisionResult;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class GatekeeperGame {
    public enum State {
        IDLE, RUNNING, FEEDBACK, PAUSED, TERMINAL_DISRUPTED, FINISHED
    }

    public record RoundResult(GameStage stage, int totalScore, int correctDecisions,
                              int incorrectDecisions, int remainingLives, int timedOutCases) {
    }

    private State state = State.IDLE;
    private State stateBeforePause;
    private GameStage stage;
    private List<ControlCase> cases = List.of();
    private int ticketIndex;
    private int score;
    private int remainingLives;
    private int remainingSeconds;
    private int correctDecisions;
    private int incorrectDecisions;
    private int timedOutCases;
    private boolean disruptionOccurred;
    private DecisionResult lastDecision;
    private RoundResult lastResult;
    private TerminalRecovery recovery;
    private Runnable onStateChanged = () -> { };

    public void setOnStateChanged(Runnable onStateChanged) {
        this.onStateChanged = Objects.requireNonNull(onStateChanged, "onStateChanged");
    }

    public void startRound(GameStage stage) {
        Objects.requireNonNull(stage, "stage");
        startRound(stage, ControlCase.loadFor(stage));
    }

    public void startRound(GameStage stage, List<ControlCase> roundCases) {
        Objects.requireNonNull(stage, "stage");
        List<ControlCase> copy = List.copyOf(Objects.requireNonNull(roundCases, "roundCases"));
        if (copy.isEmpty() || copy.size() > stage.controlCaseCount()) {
            throw new IllegalArgumentException("Ungültige Anzahl Kontrollfälle für " + stage);
        }
        this.stage = stage;
        this.cases = copy;
        this.ticketIndex = 0;
        this.score = 0;
        this.remainingLives = GameStage.STARTING_LIVES;
        this.remainingSeconds = stage.timeLimitSeconds();
        this.correctDecisions = 0;
        this.incorrectDecisions = 0;
        this.timedOutCases = 0;
        this.disruptionOccurred = false;
        this.lastDecision = null;
        this.lastResult = null;
        this.recovery = null;
        this.stateBeforePause = null;
        this.state = State.RUNNING;
        triggerDisruptionIfApplicable();
        onStateChanged.run();
    }

    public Optional<DecisionResult> makeDecision(Decision decision) {
        Objects.requireNonNull(decision, "decision");
        if (state != State.RUNNING) {
            return Optional.empty();
        }
        DecisionResult result = stage.evaluate(getCurrentCase(), decision);
        score += result.scoreChange();
        remainingLives = Math.max(0, remainingLives + result.livesChange());
        if (result.correct()) {
            correctDecisions++;
        } else {
            incorrectDecisions++;
        }
        lastDecision = result;
        if (remainingLives == 0) {
            finishRound();
        } else {
            state = State.FEEDBACK;
        }
        onStateChanged.run();
        return Optional.of(result);
    }

    public Optional<ControlCase> nextTicket() {
        if (state != State.FEEDBACK && state != State.RUNNING) {
            return Optional.empty();
        }
        if (!hasMoreCases()) {
            finishRound();
            onStateChanged.run();
            return Optional.empty();
        }
        ticketIndex++;
        remainingSeconds = stage.timeLimitSeconds();
        state = State.RUNNING;
        triggerDisruptionIfApplicable();
        onStateChanged.run();
        return Optional.of(getCurrentCase());
    }

    public void tick() {
        if (state == State.TERMINAL_DISRUPTED && recovery != null && recovery.isStarted()) {
            handleRecoveryOutcome(recovery.tick());
            onStateChanged.run();
            return;
        }
        if (state != State.RUNNING) {
            return;
        }
        remainingSeconds--;
        if (remainingSeconds <= 0) {
            remainingSeconds = 0;
            remainingLives = Math.max(0, remainingLives - 1);
            timedOutCases++;
            if (hasMoreCases()) {
                ticketIndex++;
                remainingSeconds = stage.timeLimitSeconds();
                triggerDisruptionIfApplicable();
            } else {
                finishRound();
            }
        }
        onStateChanged.run();
    }

    public void startTerminalRecovery() {
        if (state == State.TERMINAL_DISRUPTED && recovery != null && !recovery.isStarted()) {
            recovery.start();
            onStateChanged.run();
        }
    }

    public void enterRecoveryKey(char key) {
        if (state == State.TERMINAL_DISRUPTED && recovery != null && recovery.isStarted()) {
            handleRecoveryOutcome(recovery.input(key));
            onStateChanged.run();
        }
    }

    public void pause() {
        if (state == State.RUNNING || state == State.FEEDBACK) {
            stateBeforePause = state;
            state = State.PAUSED;
            onStateChanged.run();
        }
    }

    public void resume() {
        if (state == State.PAUSED) {
            state = stateBeforePause != null ? stateBeforePause : State.RUNNING;
            stateBeforePause = null;
            onStateChanged.run();
        }
    }

    public void abortToMenu() {
        state = State.IDLE;
        stateBeforePause = null;
        stage = null;
        cases = List.of();
        recovery = null;
        lastDecision = null;
        lastResult = null;
        onStateChanged.run();
    }

    public State getState() { return state; }
    public GameStage getStage() { return stage; }
    public int getCurrentTicketNumber() { return ticketIndex + 1; }
    public int getScore() { return score; }
    public int getRemainingLives() { return remainingLives; }
    public int getRemainingSeconds() { return Math.max(0, remainingSeconds); }
    public int getTimedOutCases() { return timedOutCases; }
    public DecisionResult getLastDecision() { return lastDecision; }
    public RoundResult getLastResult() { return lastResult; }
    public TerminalRecovery getTerminalRecovery() { return recovery; }

    public ControlCase getCurrentCase() {
        return (state == State.IDLE || state == State.FINISHED || cases.isEmpty())
                ? null : cases.get(ticketIndex);
    }

    public boolean hasMoreCases() {
        return remainingLives > 0 && ticketIndex + 1 < cases.size();
    }

    private void triggerDisruptionIfApplicable() {
        ControlCase active = cases.get(ticketIndex);
        if (!disruptionOccurred && stage.supportsTerminalDisruption() && active.causesTerminalDisruption()) {
            disruptionOccurred = true;
            recovery = new TerminalRecovery();
            state = State.TERMINAL_DISRUPTED;
        }
    }

    private void handleRecoveryOutcome(TerminalRecovery.Outcome outcome) {
        if (outcome == TerminalRecovery.Outcome.FAILED) {
            remainingLives = Math.max(0, remainingLives - 1);
            if (remainingLives == 0) {
                finishRound();
            }
        } else if (outcome == TerminalRecovery.Outcome.COMPLETED) {
            recovery = null;
            state = State.RUNNING;
        }
    }

    private void finishRound() {
        recovery = null;
        stateBeforePause = null;
        state = State.FINISHED;
        lastResult = new RoundResult(stage, score, correctDecisions, incorrectDecisions,
                remainingLives, timedOutCases);
    }
}
