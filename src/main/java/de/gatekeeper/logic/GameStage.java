package de.gatekeeper.logic;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

public enum GameStage {
    OBERLIGA("Oberliga", "Leicht", 5, 30, List.of(
            new Rule(FeatureType.EVENT, "Oberliga-Cup: SV Nord - FC Süd",
                    "Das Event auf dem Ticket stimmt nicht mit dem Oberliga-Cup überein."),
            new Rule(FeatureType.DATE, "18.10.2026",
                    "Das Datum auf dem Ticket ist ungültig oder abgelaufen."),
            new Rule(FeatureType.BARCODE_QR_CODE, "prefix:OL-",
                    "Der Oberliga-Barcode fehlt oder hat ein ungültiges Format."))),
    REGIONALLIGA("Regionalliga", "Mittel", 10, 30, List.of(
            new Rule(FeatureType.EVENT, "Regionalliga-Derby: SC West - VfL Ost",
                    "Das Event auf dem Ticket stimmt nicht mit dem Regionalliga-Derby überein."),
            new Rule(FeatureType.DATE, "25.10.2026",
                    "Das Datum passt nicht zum heutigen Regionalliga-Spieltag."),
            new Rule(FeatureType.BARCODE_QR_CODE, "prefix:RL-",
                    "Der Regionalliga-Code fehlt oder hat ein ungültiges Format."),
            new Rule(FeatureType.SENDER, "tickets@regionalliga-arena.de",
                    "Die Absenderadresse gehört nicht zum offiziellen Ticketanbieter."),
            new Rule(FeatureType.URL, "prefix:https://tickets.regionalliga-arena.de/",
                    "Die Internetadresse ist verdächtig oder gehört nicht zur offiziellen Arena-Domain."))),
    BUNDESLIGA("Bundesliga", "Schwer", 15, 25, List.of(
            new Rule(FeatureType.EVENT, "Bundesliga-Topspiel: FC Berlin - SV München",
                    "Das Event auf dem Ticket stimmt nicht mit dem Bundesliga-Topspiel überein."),
            new Rule(FeatureType.DATE, "01.11.2026",
                    "Das Ticketdatum ist ungültig oder abgelaufen."),
            new Rule(FeatureType.BARCODE_QR_CODE, "prefix:BL-",
                    "Der Bundesliga-Code fehlt oder hat ein ungültiges Format."),
            new Rule(FeatureType.SENDER, "einlass@bundesliga-arena.de",
                    "Die Absenderadresse gehört nicht zum offiziellen Einlass-System."),
            new Rule(FeatureType.URL, "prefix:https://einlass.bundesliga-arena.de/",
                    "Die Internetadresse ist eine Phishing-URL außerhalb der offiziellen Arena-Domain."),
            new Rule(FeatureType.SECURITY_FEATURE, "Hologramm OK",
                    "Das Sicherheitsmerkmal (Hologramm) fehlt oder ist ungültig.")));

    public enum Decision {
        ADMIT, REJECT
    }

    public record DecisionResult(boolean correct, Decision correctDecision, String explanation,
                                 int scoreChange, int livesChange) {
    }

    public record Rule(FeatureType type, String expectedValue, String explanation) {
        private static final String PREFIX_MARKER = "prefix:";

        public Rule {
            Objects.requireNonNull(type, "type");
            if (expectedValue == null || expectedValue.isBlank()) {
                throw new IllegalArgumentException("expectedValue darf nicht leer sein");
            }
            if (explanation == null || explanation.isBlank()) {
                throw new IllegalArgumentException("explanation darf nicht leer sein");
            }
        }

        public boolean matches(String value) {
            if (value == null) {
                return false;
            }
            if ("*".equals(expectedValue)) {
                return true;
            }
            if (expectedValue.startsWith(PREFIX_MARKER)) {
                String prefix = expectedValue.substring(PREFIX_MARKER.length()).toLowerCase(Locale.ROOT);
                String normalized = value.trim().toLowerCase(Locale.ROOT);
                return normalized.startsWith(prefix) && normalized.length() > prefix.length();
            }
            return expectedValue.equalsIgnoreCase(value.trim());
        }
    }

    public static final int STARTING_LIVES = 3;
    public static final int POINTS_PER_CORRECT = 10;
    private static final String DEFAULT_CASE_EXPLANATION = "Ticketmerkmale gemäß Stufenregeln prüfen.";

    private final String displayName;
    private final String difficultyLabel;
    private final int controlCaseCount;
    private final int timeLimitSeconds;
    private final List<Rule> rules;

    GameStage(String displayName, String difficultyLabel, int controlCaseCount,
              int timeLimitSeconds, List<Rule> rules) {
        this.displayName = displayName;
        this.difficultyLabel = difficultyLabel;
        this.controlCaseCount = controlCaseCount;
        this.timeLimitSeconds = timeLimitSeconds;
        this.rules = List.copyOf(rules);
    }

    public String displayName() { return displayName; }
    public String difficultyLabel() { return difficultyLabel; }
    public int controlCaseCount() { return controlCaseCount; }
    public int timeLimitSeconds() { return timeLimitSeconds; }
    public List<Rule> rules() { return rules; }
    public boolean supportsTerminalDisruption() { return this == BUNDESLIGA; }

    public List<FeatureType> requiredFeatures() {
        return rules.stream().map(Rule::type).toList();
    }

    public DecisionResult evaluate(ControlCase controlCase, Decision decision) {
        Objects.requireNonNull(controlCase, "controlCase");
        Objects.requireNonNull(decision, "decision");

        String rejectionReason = findRejectionReason(controlCase);
        Decision correctDecision = rejectionReason == null ? Decision.ADMIT : Decision.REJECT;
        boolean correct = decision == correctDecision;

        String detail = rejectionReason != null ? rejectionReason : positiveReason(controlCase);
        String actionText = correctDecision == Decision.ADMIT ? "„Einlass gewähren“" : "„Abweisen“";
        String explanation = correct
                ? "Richtig! " + detail
                : "Falsch – richtig wäre " + actionText + ". " + detail;
        return new DecisionResult(correct, correctDecision, explanation,
                correct ? POINTS_PER_CORRECT : 0, correct ? 0 : -1);
    }

    public String securityBriefing() {
        return switch (this) {
            case OBERLIGA -> "Achte genau auf Event, Datum und Barcode. "
                    + "Gib niemals PINs weiter und lasse niemanden aus Mitleid ohne Code durch.";
            case REGIONALLIGA -> "Prüfe Absender und URL auf Tippfehler, falsche Endungen oder Subdomain-Phishing "
                    + "sowie unsicheres http://. Vorsicht vor VIP-Hektik und Bonus-Links!";
            case BUNDESLIGA -> "Höchste Wachsamkeit: Achte auf Hologramm-Tricks (0 statt O), "
                    + "gefälschte Support-Domains, falsche Autoritäten, USB-Sticks und präparierte QR-Codes!";
        };
    }

    public String referenceSummary() {
        return rules.stream()
                .map(rule -> rule.type().referenceLabel() + ": " + (rule.expectedValue().startsWith("prefix:")
                        ? rule.expectedValue().substring("prefix:".length()) : rule.expectedValue()))
                .collect(Collectors.joining("\n"));
    }

    private String findRejectionReason(ControlCase controlCase) {
        if (controlCase.socialEngineering() || controlCase.causesTerminalDisruption()) {
            return controlCase.explanation();
        }
        for (Rule rule : rules) {
            String value = controlCase.feature(rule.type());
            if (!rule.matches(value)) {
                return hasCustomExplanation(controlCase) ? controlCase.explanation() : rule.explanation();
            }
        }
        return null;
    }

    private static String positiveReason(ControlCase controlCase) {
        return hasCustomExplanation(controlCase)
                ? controlCase.explanation()
                : "Alle erforderlichen Ticketmerkmale sind gültig.";
    }

    private static boolean hasCustomExplanation(ControlCase controlCase) {
        return !DEFAULT_CASE_EXPLANATION.equals(controlCase.explanation());
    }
}
