package de.gatekeeper.service;

/**
 * Taktgeber für den sekundengenauen Ticket-Timer, austauschbar für Swing und Tests.
 */
@FunctionalInterface
public interface TickScheduler {
    TickScheduler MANUAL = onTick -> () -> { };

    AutoCloseable scheduleEverySecond(Runnable onTick);
}
