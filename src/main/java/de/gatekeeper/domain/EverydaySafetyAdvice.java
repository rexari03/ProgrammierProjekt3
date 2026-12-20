package de.gatekeeper.domain;

import java.util.List;

public final class EverydaySafetyAdvice {
    public static final String TITLE = "Bei verdächtigen Nachrichten: drei sichere Schritte";
    public static final String LEARNING_REMINDER =
            "Nicht raten: Prüfe die Hinweise. Nach einer Entscheidung hält der Timer an, "
                    + "damit du die Erklärung in Ruhe lesen kannst.";
    public static final String FEEDBACK_REMINDER =
            "Der Timer ist angehalten. Lies die Erklärung, bevor du weitergehst.";

    private static final List<String> ACTIONS = List.of(
            "1. Nicht klicken und nicht antworten.",
            "2. Keine Geheimnisse, Passwörter oder Codes teilen.",
            "3. Eine vertraute erwachsene Person fragen.");

    private EverydaySafetyAdvice() {
    }

    public static List<String> actions() {
        return ACTIONS;
    }
}
