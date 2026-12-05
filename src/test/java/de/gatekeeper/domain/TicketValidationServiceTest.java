package de.gatekeeper.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketValidationServiceTest {
    private final TicketValidationService service = new TicketValidationService();

    @Test
    void completeTicketIsAdmitted() {
        Ticket ticket = oberligaTicket(false);
        ControlCase controlCase = new ControlCase(new Fan("Ada"), ticket);

        DecisionResult result = service.evaluateDecision(
                controlCase, GameStage.OBERLIGA, AdmissionDecision.ADMIT);

        assertTrue(result.isDecisionCorrect());
        assertEquals(AdmissionDecision.ADMIT, result.correctDecision());
        assertEquals(10, result.scoreChange());
    }

    @Test
    void missingRequiredFeatureCausesRejection() {
        Ticket ticket = new Ticket(List.of(
                new TicketFeature(FeatureType.EVENT, "Calvin & Harry"),
                new TicketFeature(FeatureType.DATE, "2026-12-05")));
        ControlCase controlCase = new ControlCase(new Fan("Ada"), ticket);

        DecisionResult result = service.evaluateDecision(
                controlCase, GameStage.OBERLIGA, AdmissionDecision.ADMIT);

        assertFalse(result.isDecisionCorrect());
        assertEquals(AdmissionDecision.REJECT, result.correctDecision());
        assertEquals(-1, result.livesChange());
    }

    @Test
    void terminalDisruptionTicketIsRejected() {
        Ticket ticket = oberligaTicket(true);
        ControlCase controlCase = new ControlCase(new Fan("Ada"), ticket);

        DecisionResult result = service.evaluateDecision(
                controlCase, GameStage.BUNDESLIGA, AdmissionDecision.REJECT);

        assertFalse(result.isDecisionCorrect() && result.correctDecision() == AdmissionDecision.ADMIT);
        assertEquals(AdmissionDecision.REJECT, result.correctDecision());
    }

    private Ticket oberligaTicket(boolean disruption) {
        return new Ticket(List.of(
                new TicketFeature(FeatureType.EVENT, "Calvin & Harry"),
                new TicketFeature(FeatureType.DATE, "2026-12-05"),
                new TicketFeature(FeatureType.BARCODE_QR_CODE, "QR-123")), disruption);
    }
}
