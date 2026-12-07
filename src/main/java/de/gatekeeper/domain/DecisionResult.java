package de.gatekeeper.domain;

import java.util.Objects;

public record DecisionResult(
        boolean decisionCorrect,
        AdmissionDecision correctDecision,
        String explanation,
        int scoreChange,
        int livesChange) {
    public DecisionResult {
        Objects.requireNonNull(correctDecision, "correctDecision");
        DomainChecks.requireText(explanation, "explanation");
    }
}
