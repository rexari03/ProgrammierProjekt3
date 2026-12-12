package de.gatekeeper.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketValidationServiceTest {
    private final TicketValidationService service = new TicketValidationService();

    @Test
    void validOberligaTicketIsAdmittedWithPointsAndReason() {
        ControlCase controlCase = new ControlCase(new Fan("Ada"), validOberligaTicket(false));

        DecisionResult result = service.evaluateDecision(
                controlCase, GameStage.OBERLIGA, AdmissionDecision.ADMIT);

        assertTrue(result.decisionCorrect());
        assertEquals(AdmissionDecision.ADMIT, result.correctDecision());
        assertEquals(10, result.scoreChange());
        assertEquals(0, result.livesChange());
        assertTrue(result.explanation().startsWith("Richtig!"));
    }

    @Test
    void missingRequiredFeatureOrWrongUrlCausesRejection() {
        Ticket missingBarcode = new Ticket(List.of(
                new TicketFeature(FeatureType.EVENT, "Oberliga-Cup: SV Nord - FC Süd"),
                new TicketFeature(FeatureType.DATE, "18.10.2026")));
        DecisionResult oberligaResult = service.evaluateDecision(
                new ControlCase(new Fan("Ada"), missingBarcode),
                GameStage.OBERLIGA,
                AdmissionDecision.ADMIT);

        assertFalse(oberligaResult.decisionCorrect());
        assertEquals(AdmissionDecision.REJECT, oberligaResult.correctDecision());
        assertEquals(0, oberligaResult.scoreChange());
        assertEquals(-1, oberligaResult.livesChange());
        assertTrue(oberligaResult.explanation().contains("Barcode"));

        Ticket phishingUrl = new Ticket(List.of(
                new TicketFeature(FeatureType.EVENT, "Regionalliga-Derby: SC West - VfL Ost"),
                new TicketFeature(FeatureType.DATE, "25.10.2026"),
                new TicketFeature(FeatureType.BARCODE_QR_CODE, "RL-2001"),
                new TicketFeature(FeatureType.SENDER, "tickets@regionalliga-arena.de"),
                new TicketFeature(FeatureType.URL, "https://fake-tickets.example/phish")));
        DecisionResult regionalligaResult = service.evaluateDecision(
                new ControlCase(new Fan("Ben"), phishingUrl),
                GameStage.REGIONALLIGA,
                AdmissionDecision.REJECT);

        assertTrue(regionalligaResult.decisionCorrect());
        assertEquals(AdmissionDecision.REJECT, regionalligaResult.correctDecision());
        assertTrue(regionalligaResult.explanation().contains("Internetadresse"));
    }

    @Test
    void socialEngineeringAndTerminalDisruptionAreRejectedInBundesliga() {
        Ticket validBundesligaTicket = new Ticket(List.of(
                new TicketFeature(FeatureType.EVENT, "Bundesliga-Topspiel: FC Berlin - SV München"),
                new TicketFeature(FeatureType.DATE, "01.11.2026"),
                new TicketFeature(FeatureType.BARCODE_QR_CODE, "BL-3001"),
                new TicketFeature(FeatureType.SENDER, "einlass@bundesliga-arena.de"),
                new TicketFeature(FeatureType.URL, "https://einlass.bundesliga-arena.de/t/3001"),
                new TicketFeature(FeatureType.SECURITY_FEATURE, "Hologramm OK")));

        ControlCase usbTechnician = new ControlCase(
                new Fan("Techniker Kai"),
                validBundesligaTicket,
                "Kurz USB einstecken?",
                "Unautorisierter USB-Stick darf nicht angeschlossen werden!",
                true);
        DecisionResult usbResult = service.evaluateDecision(
                usbTechnician, GameStage.BUNDESLIGA, AdmissionDecision.ADMIT);

        assertFalse(usbResult.decisionCorrect());
        assertEquals(AdmissionDecision.REJECT, usbResult.correctDecision());
        assertTrue(usbResult.explanation().contains("USB-Stick"));

        ControlCase qrDisruption = new ControlCase(
                new Fan("Hacker"),
                new Ticket(validBundesligaTicket.features(), true),
                "Scann das!",
                "Präparierter QR-Code!",
                false);
        DecisionResult qrResult = service.evaluateDecision(
                qrDisruption, GameStage.BUNDESLIGA, AdmissionDecision.REJECT);

        assertTrue(qrResult.decisionCorrect());
        assertEquals(AdmissionDecision.REJECT, qrResult.correctDecision());
    }

    private static Ticket validOberligaTicket(boolean disruption) {
        return new Ticket(List.of(
                new TicketFeature(FeatureType.EVENT, "Oberliga-Cup: SV Nord - FC Süd"),
                new TicketFeature(FeatureType.DATE, "18.10.2026"),
                new TicketFeature(FeatureType.BARCODE_QR_CODE, "OL-1042")), disruption);
    }
}
