package de.gatekeeper.domain;

public final class TicketTimer {
    private final int timeLimitSeconds;
    private int remainingTimeSeconds;
    private boolean running;

    public TicketTimer(int timeLimitSeconds) {
        if (timeLimitSeconds <= 0) {
            throw new IllegalArgumentException("timeLimitSeconds muss größer als 0 sein");
        }
        this.timeLimitSeconds = timeLimitSeconds;
        this.remainingTimeSeconds = timeLimitSeconds;
    }

    public int getTimeLimitSeconds() {
        return timeLimitSeconds;
    }

    public int getRemainingTimeSeconds() {
        return remainingTimeSeconds;
    }

    public void start() {
        if (remainingTimeSeconds <= 0) {
            throw new IllegalStateException("Der Timer ist abgelaufen");
        }
        running = true;
    }

    public void pause() {
        running = false;
    }

    public void resume() {
        start();
    }

    public void reset() {
        remainingTimeSeconds = timeLimitSeconds;
        running = false;
    }

    public void tick() {
        if (running && remainingTimeSeconds > 0) {
            remainingTimeSeconds--;
        }
    }

    public boolean hasExpired() {
        return remainingTimeSeconds <= 0;
    }

    public boolean isRunning() {
        return running;
    }
}
