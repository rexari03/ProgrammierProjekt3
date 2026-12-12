package de.gatekeeper.domain;

import java.util.Objects;

/**
 * Bewertet Einlassentscheidungen anhand der Stufenregeln und liefert eine fachliche Begründung.
 */
public final class TicketValidationService {
    private static final String DEFAULT_CASE_EXPLANATION = "Ticketmerkmale gemäß Stufenregeln prüfen.";

    public DecisionResult evaluateDecision(ControlCase controlCase, GameStage stage,
                                            AdmissionDecision decision) {
        Objects.requireNonNull(controlCase, "controlCase");
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(decision, "decision");

        String rejectionReason = findRejectionReason(controlCase, stage);
        AdmissionDecision correctDecision = rejectionReason == null
                ? AdmissionDecision.ADMIT
                : AdmissionDecision.REJECT;
        boolean correct = decision == correctDecision;

        String detail = rejectionReason != null ? rejectionReason : positiveReason(controlCase);
        String actionText = correctDecision == AdmissionDecision.ADMIT
                ? "„Einlass gewähren“"
                : "„Abweisen“";
        String explanation = correct
                ? "Richtig! " + detail
                : "Falsch – richtig wäre " + actionText + ". " + detail;

        int scoreChange = correct ? stage.getPointsPerCorrectDecision() : 0;
        int livesChange = correct ? 0 : -1;
        return new DecisionResult(correct, correctDecision, explanation, scoreChange, livesChange);
    }

    private static String findRejectionReason(ControlCase controlCase, GameStage stage) {
        if (controlCase.socialEngineering()) {
            return controlCase.explanation();
        }
        Ticket ticket = controlCase.ticket();
        if (ticket.causesTerminalDisruption()) {
            return controlCase.explanation();
        }
        for (ValidationRule rule : stage.getValidationRules()) {
            TicketFeature feature = ticket.getFeature(rule.type());
            if (feature == null || !rule.validate(feature)) {
                return hasCustomExplanation(controlCase)
                        ? controlCase.explanation()
                        : rule.explanation();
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
