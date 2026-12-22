package de.gatekeeper.logic;

import de.gatekeeper.logic.TerminalRecovery.Outcome;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TerminalRecoveryTest {
    @Test
    void completesAllThreeStepsCaseInsensitively() {
        TerminalRecovery recovery = new TerminalRecovery();
        assertFalse(recovery.isStarted());
        assertEquals(6, recovery.getRemainingSeconds());
        assertThrows(IllegalStateException.class, () -> recovery.input('A'));
        assertThrows(IllegalStateException.class, recovery::tick);

        recovery.start();
        assertTrue(recovery.isStarted());
        assertThrows(IllegalStateException.class, recovery::start);
        assertEquals("AS", recovery.currentSequence());
        assertEquals(Outcome.IN_PROGRESS, recovery.input('a'));
        assertEquals(1, recovery.getEnteredCount());
        assertEquals(Outcome.IN_PROGRESS, recovery.input('S'));

        assertEquals(2, recovery.getStep());
        assertEquals("DFG", recovery.currentSequence());
        assertEquals(4, recovery.getRemainingSeconds());
        assertEquals(Outcome.IN_PROGRESS, recovery.input('D'));
        assertEquals(Outcome.IN_PROGRESS, recovery.input('F'));
        assertEquals(Outcome.IN_PROGRESS, recovery.input('G'));

        assertEquals(3, recovery.getStep());
        assertEquals("HJKL", recovery.currentSequence());
        assertEquals(3, recovery.getRemainingSeconds());
        assertEquals(Outcome.IN_PROGRESS, recovery.input('H'));
        assertEquals(Outcome.IN_PROGRESS, recovery.input('J'));
        assertEquals(Outcome.IN_PROGRESS, recovery.input('K'));
        assertEquals(Outcome.COMPLETED, recovery.input('L'));
        assertThrows(IllegalStateException.class, () -> recovery.input('A'));
    }

    @Test
    void wrongKeyAndTimeoutResetCurrentStepAndLimit() {
        TerminalRecovery recovery = new TerminalRecovery();
        recovery.start();
        assertEquals(Outcome.IN_PROGRESS, recovery.input('A'));
        assertEquals(Outcome.FAILED, recovery.input('X'));
        assertEquals(1, recovery.getStep());
        assertEquals(0, recovery.getEnteredCount());
        assertEquals(6, recovery.getRemainingSeconds());

        for (int i = 0; i < 5; i++) {
            assertEquals(Outcome.IN_PROGRESS, recovery.tick());
        }
        assertEquals(Outcome.FAILED, recovery.tick());
        assertEquals(1, recovery.getStep());
        assertEquals(6, recovery.getRemainingSeconds());
    }
}
