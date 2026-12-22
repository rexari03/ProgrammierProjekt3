package de.gatekeeper.logic;

public final class TerminalRecovery {
    public enum Outcome {
        IN_PROGRESS, FAILED, COMPLETED
    }

    private static final String[] SEQUENCES = {"AS", "DFG", "HJKL"};
    private static final int[] LIMITS = {6, 4, 3};

    private int step;
    private int entered;
    private int remainingSeconds = LIMITS[0];
    private boolean started;
    private boolean completed;

    public void start() {
        if (started || completed) {
            throw new IllegalStateException("Wiederherstellung wurde bereits gestartet");
        }
        started = true;
        remainingSeconds = LIMITS[0];
    }

    public Outcome input(char key) {
        ensureActive();
        if (remainingSeconds <= 0 || Character.toUpperCase(key) != currentSequence().charAt(entered)) {
            return retry();
        }
        entered++;
        if (entered == currentSequence().length()) {
            step++;
            entered = 0;
            if (step == SEQUENCES.length) {
                completed = true;
                return Outcome.COMPLETED;
            }
            remainingSeconds = LIMITS[step];
        }
        return Outcome.IN_PROGRESS;
    }

    public Outcome tick() {
        ensureActive();
        remainingSeconds--;
        return remainingSeconds <= 0 ? retry() : Outcome.IN_PROGRESS;
    }

    public boolean isStarted() { return started; }
    public int getStep() { return step + 1; }
    public int getTotalSteps() { return SEQUENCES.length; }
    public String currentSequence() { return SEQUENCES[step]; }
    public int getEnteredCount() { return entered; }
    public int getRemainingSeconds() { return Math.max(0, remainingSeconds); }

    private Outcome retry() {
        entered = 0;
        remainingSeconds = LIMITS[step];
        return Outcome.FAILED;
    }

    private void ensureActive() {
        if (!started || completed) {
            throw new IllegalStateException("Keine aktive Terminal-Wiederherstellung");
        }
    }
}
