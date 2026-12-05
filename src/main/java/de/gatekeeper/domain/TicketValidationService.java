package de.gatekeeper.domain;

import java.util.Objects;

public final class TicketValidationService {
    public DecisionResult evaluateDecision(ControlCase controlCase, GameStage stage,
                                            AdmissionDecision decision) {
        Objects.requireNonNull(controlCase, "controlCase");
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(decision, "decision");

        Ticket ticket = controlCase.ticket();
        boolean valid = !ticket.causesTerminalDisruption();
        for (ValidationRule rule : stage.getValidationRules()) {
            TicketFeature feature = ticket.getFeature(rule.type());
            if (feature == null || !rule.validate(feature)) {
                valid = false;
                break;
            }
        }
        if (valid) {
            for (ValidationRule rule : controlCase.validationRules()) {
                TicketFeature feature = ticket.getFeature(rule.type());
                if (feature == null || !rule.validate(feature)) {
                    valid = false;
                    break;
                }
            }
        }

        AdmissionDecision correctDecision = valid ? AdmissionDecision.ADMIT : AdmissionDecision.REJECT;
        boolean correct = decision == correctDecision;
        String explanation = (correct ? "Richtig! " : "Nicht ganz. ")
                + controlCase.decisionExplanation();

        int scoreChange = correct ? stage.getPointsPerCorrectDecision() : 0;
        int livesChange = correct ? 0 : -1;
        return new DecisionResult(correct, correctDecision, explanation, scoreChange, livesChange);
    }
}
