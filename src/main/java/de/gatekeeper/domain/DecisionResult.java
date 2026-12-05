package de.gatekeeper.domain;

import java.util.Objects;

public final class DecisionResult {
    private final boolean decisionCorrect;
    private final AdmissionDecision correctDecision;
    private final String explanation;
    private final int scoreChange;
    private final int livesChange;

    public DecisionResult(boolean decisionCorrect, AdmissionDecision correctDecision,
                          String explanation, int scoreChange, int livesChange) {
        this.decisionCorrect = decisionCorrect;
        this.correctDecision = Objects.requireNonNull(correctDecision, "correctDecision");
        this.explanation = requireText(explanation, "explanation");
        this.scoreChange = scoreChange;
        this.livesChange = livesChange;
    }

    public boolean decisionCorrect() {
        return decisionCorrect;
    }

    public boolean isDecisionCorrect() {
        return decisionCorrect;
    }

    public AdmissionDecision correctDecision() {
        return correctDecision;
    }

    public AdmissionDecision getCorrectDecision() {
        return correctDecision;
    }

    public String explanation() {
        return explanation;
    }

    public String getExplanation() {
        return explanation;
    }

    public int scoreChange() {
        return scoreChange;
    }

    public int getScoreChange() {
        return scoreChange;
    }

    public int livesChange() {
        return livesChange;
    }

    public int getLivesChange() {
        return livesChange;
    }

    private static String requireText(String value, String parameterName) {
        Objects.requireNonNull(value, parameterName);
        if (value.isBlank()) {
            throw new IllegalArgumentException(parameterName + " darf nicht leer sein");
        }
        return value;
    }
}
