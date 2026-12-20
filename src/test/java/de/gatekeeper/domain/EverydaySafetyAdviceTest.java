package de.gatekeeper.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EverydaySafetyAdviceTest {
    @Test
    void providesThreeReusableActionsForSuspiciousMessages() {
        List<String> actions = EverydaySafetyAdvice.actions();

        assertEquals(3, actions.size());
        assertTrue(EverydaySafetyAdvice.TITLE.contains("verdächtigen Nachrichten"));
        assertTrue(actions.get(0).contains("Nicht klicken"));
        assertTrue(actions.get(0).contains("nicht antworten"));
        assertTrue(actions.get(1).contains("Keine Geheimnisse"));
        assertTrue(actions.get(2).contains("vertraute erwachsene Person"));
    }

    @Test
    void learningCopyPrioritisesUnderstandingOverGuessing() {
        assertTrue(EverydaySafetyAdvice.LEARNING_REMINDER.contains("Nicht raten"));
        assertTrue(EverydaySafetyAdvice.FEEDBACK_REMINDER.contains("Timer ist angehalten"));
        assertTrue(EverydaySafetyAdvice.FEEDBACK_REMINDER.contains("Erklärung"));
    }
}
