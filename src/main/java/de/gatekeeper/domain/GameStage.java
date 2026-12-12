package de.gatekeeper.domain;

import java.util.List;
import java.util.stream.Collectors;

public enum GameStage {
    OBERLIGA("Oberliga", Difficulty.EASY, 5, 30, List.of(
            new ValidationRule(FeatureType.EVENT, "Oberliga-Cup: SV Nord - FC Süd",
                    "Das Event auf dem Ticket stimmt nicht mit dem Oberliga-Cup überein."),
            new ValidationRule(FeatureType.DATE, "18.10.2026",
                    "Das Datum auf dem Ticket ist ungültig oder abgelaufen."),
            new ValidationRule(FeatureType.BARCODE_QR_CODE, "prefix:OL-",
                    "Der Oberliga-Barcode fehlt oder hat ein ungültiges Format."))),
    REGIONALLIGA("Regionalliga", Difficulty.MEDIUM, 10, 20, List.of(
            new ValidationRule(FeatureType.EVENT, "Regionalliga-Derby: SC West - VfL Ost",
                    "Das Event auf dem Ticket stimmt nicht mit dem Regionalliga-Derby überein."),
            new ValidationRule(FeatureType.DATE, "25.10.2026",
                    "Das Datum passt nicht zum heutigen Regionalliga-Spieltag."),
            new ValidationRule(FeatureType.BARCODE_QR_CODE, "prefix:RL-",
                    "Der Regionalliga-Code fehlt oder hat ein ungültiges Format."),
            new ValidationRule(FeatureType.SENDER, "tickets@regionalliga-arena.de",
                    "Die Absenderadresse gehört nicht zum offiziellen Ticketanbieter."),
            new ValidationRule(FeatureType.URL, "prefix:https://tickets.regionalliga-arena.de/",
                    "Die Internetadresse ist verdächtig oder gehört nicht zur offiziellen Arena-Domain."))),
    BUNDESLIGA("Bundesliga", Difficulty.HARD, 15, 15, List.of(
            new ValidationRule(FeatureType.EVENT, "Bundesliga-Topspiel: FC Berlin - SV München",
                    "Das Event auf dem Ticket stimmt nicht mit dem Bundesliga-Topspiel überein."),
            new ValidationRule(FeatureType.DATE, "01.11.2026",
                    "Das Ticketdatum ist ungültig oder abgelaufen."),
            new ValidationRule(FeatureType.BARCODE_QR_CODE, "prefix:BL-",
                    "Der Bundesliga-Code fehlt oder hat ein ungültiges Format."),
            new ValidationRule(FeatureType.SENDER, "einlass@bundesliga-arena.de",
                    "Die Absenderadresse gehört nicht zum offiziellen Einlass-System."),
            new ValidationRule(FeatureType.URL, "prefix:https://einlass.bundesliga-arena.de/",
                    "Die Internetadresse ist eine Phishing-URL außerhalb der offiziellen Arena-Domain."),
            new ValidationRule(FeatureType.SECURITY_FEATURE, "Hologramm OK",
                    "Das Sicherheitsmerkmal (Hologramm) fehlt oder ist ungültig.")));

    public static final int STARTING_LIVES = 3;
    public static final int POINTS_PER_CORRECT_DECISION = 10;

    private final String displayName;
    private final Difficulty difficulty;
    private final int controlCaseCount;
    private final int timeLimitPerTicketSeconds;
    private final List<ValidationRule> validationRules;

    GameStage(String displayName, Difficulty difficulty, int controlCaseCount,
              int timeLimitPerTicketSeconds, List<ValidationRule> validationRules) {
        this.displayName = displayName;
        this.difficulty = difficulty;
        this.controlCaseCount = controlCaseCount;
        this.timeLimitPerTicketSeconds = timeLimitPerTicketSeconds;
        this.validationRules = List.copyOf(validationRules);
    }

    public String getDisplayName() {
        return displayName;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getControlCaseCount() {
        return controlCaseCount;
    }

    public int getTimeLimitPerTicketSeconds() {
        return timeLimitPerTicketSeconds;
    }

    public int getStartingLives() {
        return STARTING_LIVES;
    }

    public int getPointsPerCorrectDecision() {
        return POINTS_PER_CORRECT_DECISION;
    }

    public List<ValidationRule> getValidationRules() {
        return validationRules;
    }

    public List<FeatureType> getRequiredFeatureTypes() {
        return validationRules.stream()
                .map(ValidationRule::type)
                .toList();
    }

    public boolean supportsTerminalDisruption() {
        return this == BUNDESLIGA;
    }

    /**
     * Liefert die Sicherheits-Hinweise fuer das Einsatz-Briefing vor Schichtbeginn.
     */
    public String getSecurityBriefing() {
        return switch (this) {
            case OBERLIGA -> "Achte genau auf Event, Datum und Barcode. "
                    + "Gib niemals PINs weiter und lasse niemanden aus Mitleid ohne Code durch.";
            case REGIONALLIGA -> "Prüfe Absender und URL auf Tippfehler, falsche Endungen oder Subdomain-Phishing "
                    + "sowie unsicheres http://. Vorsicht vor VIP-Hektik und Bonus-Links!";
            case BUNDESLIGA -> "Höchste Wachsamkeit: Achte auf Hologramm-Tricks (0 statt O), "
                    + "gefälschte Support-Domains, falsche Autoritäten, USB-Sticks und präparierte QR-Codes!";
        };
    }

    /**
     * Formatiert die gueltigen Zielwerte dieser Stufe fuer Briefing und Kontrollterminal.
     */
    public String getReferenceSummary() {
        return validationRules.stream()
                .map(GameStage::formatRule)
                .collect(Collectors.joining("\n"));
    }

    private static String formatRule(ValidationRule rule) {
        String value = rule.expectedValue().startsWith("prefix:")
                ? rule.expectedValue().substring("prefix:".length())
                : rule.expectedValue();
        return rule.type().getReferenceLabel() + ": " + value;
    }
}
