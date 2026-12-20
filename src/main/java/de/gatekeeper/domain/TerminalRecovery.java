package de.gatekeeper.domain;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

public final class TerminalRecovery {
    public enum Outcome {
        IN_PROGRESS, FAILED, COMPLETED
    }

    private static final List<String> SEQUENCES = List.of("AS", "DFG", "HJKL");
    private static final int[] LIMITS = {6, 4, 3};

    private final LongSupplier nanoTime;
    private int step;
    private int entered;
    private long startedAt;
    private boolean started;
    private boolean completed;

    public TerminalRecovery(LongSupplier nanoTime) {
        this.nanoTime = Objects.requireNonNull(nanoTime, "nanoTime");
    }

    public void start() {
        if (started || completed) {
            throw new IllegalStateException("Wiederherstellung wurde bereits gestartet");
        }
        started = true;
        startedAt = nanoTime.getAsLong();
    }

    public Outcome input(char key) {
        ensureActive();
        long now = nanoTime.getAsLong();
        if (expired(now) || Character.toUpperCase(key) != currentSequence().charAt(entered)) {
            return retry(now);
        }
        entered++;
        if (entered == currentSequence().length()) {
            step++;
            entered = 0;
            if (step == SEQUENCES.size()) {
                completed = true;
                return Outcome.COMPLETED;
            }
            startedAt = now;
        }
        return Outcome.IN_PROGRESS;
    }

    public Outcome tick() {
        ensureActive();
        long now = nanoTime.getAsLong();
        return expired(now) ? retry(now) : Outcome.IN_PROGRESS;
    }

    public boolean isStarted() {
        return started;
    }

    public int getStep() {
        return step + 1;
    }

    public String currentSequence() {
        return SEQUENCES.get(step);
    }

    public int getEnteredCount() {
        return entered;
    }

    public int getRemainingSeconds() {
        if (!started) {
            return LIMITS[step];
        }
        long remaining = TimeUnit.SECONDS.toNanos(LIMITS[step]) - (nanoTime.getAsLong() - startedAt);
        return (int) Math.max(0, (remaining + TimeUnit.SECONDS.toNanos(1) - 1)
                / TimeUnit.SECONDS.toNanos(1));
    }

    private boolean expired(long now) {
        return now - startedAt >= TimeUnit.SECONDS.toNanos(LIMITS[step]);
    }

    private Outcome retry(long now) {
        entered = 0;
        startedAt = now;
        return Outcome.FAILED;
    }

    private void ensureActive() {
        if (!started || completed) {
            throw new IllegalStateException("Keine aktive Terminal-Wiederherstellung");
        }
    }
}
