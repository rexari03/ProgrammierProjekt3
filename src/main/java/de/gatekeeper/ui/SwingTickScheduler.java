package de.gatekeeper.ui;

import de.gatekeeper.service.TickScheduler;

import javax.swing.Timer;
import java.util.Objects;

/**
 * Swing-EDT-basierter 1-Sekunden-Taktgeber für den Ticket-Timer.
 */
public final class SwingTickScheduler implements TickScheduler {
    @Override
    public AutoCloseable scheduleEverySecond(Runnable onTick) {
        Objects.requireNonNull(onTick, "onTick");
        Timer timer = new Timer(1000, event -> onTick.run());
        timer.start();
        return timer::stop;
    }
}
