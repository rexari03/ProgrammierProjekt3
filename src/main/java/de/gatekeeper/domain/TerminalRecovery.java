package de.gatekeeper.domain;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

public final class TerminalRecovery {
    public enum Outcome {
        IN_PROGRESS, FAILED, COMPLETED
    }

    private record Step(String sequence, int limitSeconds) {
    }

    private static final List<Step> STEPS = List.of(
            new Step("AS", 6),
            new Step("DFG", 4),
            new Step("HJKL", 3));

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
            if (step == STEPS.size()) {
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

    public int getTotalSteps() {
        return STEPS.size();
    }

    public String currentSequence() {
        return STEPS.get(step).sequence();
    }

    public int getEnteredCount() {
        return entered;
    }

    public int getRemainingSeconds() {
        if (!started) {
            return currentLimitSeconds();
        }
        long remaining = TimeUnit.SECONDS.toNanos(currentLimitSeconds()) - (nanoTime.getAsLong() - startedAt);
        return (int) Math.max(0, (remaining + TimeUnit.SECONDS.toNanos(1) - 1)
                / TimeUnit.SECONDS.toNanos(1));
    }

    private int currentLimitSeconds() {
        return STEPS.get(step).limitSeconds();
    }

    private boolean expired(long now) {
        return now - startedAt >= TimeUnit.SECONDS.toNanos(currentLimitSeconds());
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
