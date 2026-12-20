package de.gatekeeper.domain;

import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TerminalRecoveryTest {
    @Test
    void acceptsEachSequenceBeforeItsDeadline() {
        AtomicLong clock = new AtomicLong();
        TerminalRecovery recovery = new TerminalRecovery(clock::get);
        recovery.start();

        assertEquals("AS", recovery.currentSequence());
        clock.set(TimeUnit.SECONDS.toNanos(6) - 1);
        assertEquals(TerminalRecovery.Outcome.IN_PROGRESS, recovery.input('a'));
        assertEquals(TerminalRecovery.Outcome.IN_PROGRESS, recovery.input('s'));
        assertEquals("DFG", recovery.currentSequence());
        clock.addAndGet(TimeUnit.SECONDS.toNanos(4) - 1);
        for (char key : "DFG".toCharArray()) {
            assertEquals(TerminalRecovery.Outcome.IN_PROGRESS, recovery.input(key));
        }
        assertEquals("HJKL", recovery.currentSequence());
        clock.addAndGet(TimeUnit.SECONDS.toNanos(3) - 1);
        for (char key : "HJK".toCharArray()) {
            assertEquals(TerminalRecovery.Outcome.IN_PROGRESS, recovery.input(key));
        }
        assertEquals(TerminalRecovery.Outcome.COMPLETED, recovery.input('L'));
    }

    @Test
    void wrongAndExpiredInputRestartSameSequenceWithFreshDeadline() {
        AtomicLong clock = new AtomicLong();
        TerminalRecovery recovery = new TerminalRecovery(clock::get);
        recovery.start();
        assertEquals(TerminalRecovery.Outcome.IN_PROGRESS, recovery.input('A'));
        assertEquals(TerminalRecovery.Outcome.FAILED, recovery.input('X'));
        assertEquals(1, recovery.getStep());
        assertEquals(0, recovery.getEnteredCount());
        assertEquals(6, recovery.getRemainingSeconds());

        clock.addAndGet(TimeUnit.SECONDS.toNanos(6));
        assertEquals(TerminalRecovery.Outcome.FAILED, recovery.input('A'));
        assertEquals(1, recovery.getStep());
        assertEquals(0, recovery.getEnteredCount());
        assertEquals(TerminalRecovery.Outcome.IN_PROGRESS, recovery.tick());
        assertEquals(TerminalRecovery.Outcome.IN_PROGRESS, recovery.input('A'));
        assertEquals(TerminalRecovery.Outcome.IN_PROGRESS, recovery.input('S'));
        clock.addAndGet(TimeUnit.SECONDS.toNanos(4));
        assertEquals(TerminalRecovery.Outcome.FAILED, recovery.tick());
        assertEquals(2, recovery.getStep());
        assertEquals(4, recovery.getRemainingSeconds());
        for (char key : "DFG".toCharArray()) {
            recovery.input(key);
        }
        clock.addAndGet(TimeUnit.SECONDS.toNanos(3));
        assertEquals(TerminalRecovery.Outcome.FAILED, recovery.tick());
        assertEquals(3, recovery.getStep());
        assertEquals(3, recovery.getRemainingSeconds());
    }
}
