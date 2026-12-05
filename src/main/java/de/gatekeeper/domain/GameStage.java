package de.gatekeeper.domain;

import java.util.List;

public enum GameStage {
    OBERLIGA("Oberliga", Difficulty.EASY, 5, 30,
            List.of(FeatureType.EVENT, FeatureType.DATE, FeatureType.BARCODE_QR_CODE)),
    REGIONALLIGA("Regionalliga", Difficulty.MEDIUM, 10, 20,
            List.of(FeatureType.EVENT, FeatureType.DATE, FeatureType.BARCODE_QR_CODE,
                    FeatureType.SENDER, FeatureType.URL)),
    BUNDESLIGA("Bundesliga", Difficulty.HARD, 15, 15,
            List.of(FeatureType.EVENT, FeatureType.DATE, FeatureType.BARCODE_QR_CODE,
                    FeatureType.SENDER, FeatureType.URL, FeatureType.SECURITY_FEATURE));

    public static final int STARTING_LIVES = 3;
    public static final int POINTS_PER_CORRECT_DECISION = 10;

    private final String displayName;
    private final Difficulty difficulty;
    private final int controlCaseCount;
    private final int timeLimitPerTicketSeconds;
    private final List<ValidationRule> validationRules;

    GameStage(String displayName, Difficulty difficulty, int controlCaseCount,
              int timeLimitPerTicketSeconds, List<FeatureType> requiredFeatureTypes) {
        this.displayName = displayName;
        this.difficulty = difficulty;
        this.controlCaseCount = controlCaseCount;
        this.timeLimitPerTicketSeconds = timeLimitPerTicketSeconds;
        this.validationRules = requiredFeatureTypes.stream()
                .map(type -> new ValidationRule(type, "*",
                        "Das Ticketmerkmal " + type.name() + " muss vorhanden und plausibel sein"))
                .toList();
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getName() {
        return displayName;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getControlCaseCount() {
        return controlCaseCount;
    }

    public int getTicketCount() {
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
}
