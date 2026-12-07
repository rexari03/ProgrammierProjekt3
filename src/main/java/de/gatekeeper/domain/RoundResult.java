package de.gatekeeper.domain;

import java.util.Objects;

public record RoundResult(
        GameStage stage,
        int totalScore,
        int correctDecisions,
        int incorrectDecisions,
        int remainingLives) {
    public RoundResult {
        Objects.requireNonNull(stage, "stage");
        DomainChecks.requireNonNegative(totalScore, "totalScore");
        DomainChecks.requireNonNegative(correctDecisions, "correctDecisions");
        DomainChecks.requireNonNegative(incorrectDecisions, "incorrectDecisions");
        DomainChecks.requireNonNegative(remainingLives, "remainingLives");
    }
}
