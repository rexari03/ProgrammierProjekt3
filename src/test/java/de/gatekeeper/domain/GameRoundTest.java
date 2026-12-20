package de.gatekeeper.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameRoundTest {
    @Test
    void disruptionRequiresFlaggedBundesligaCaseAndOnlyHappensOncePerRound() {
        List<TicketFeature> features = List.of(new TicketFeature(FeatureType.BARCODE_QR_CODE, "BL-TEST"));
        ControlCase flagged = new ControlCase(new Fan("Test"), new Ticket(features, true));
        for (GameStage stage : List.of(GameStage.OBERLIGA, GameStage.REGIONALLIGA)) {
            GameRound round = new GameRound(stage, List.of(flagged));
            round.nextControlCase();
            assertFalse(round.beginTerminalDisruptionIfApplicable());
            assertEquals(GameState.RUNNING, round.getState());
        }

        ControlCase ordinary = new ControlCase(new Fan("Test"), new Ticket(features, false));
        GameRound round = new GameRound(GameStage.BUNDESLIGA, List.of(ordinary, flagged, flagged));
        round.nextControlCase();
        assertFalse(round.beginTerminalDisruptionIfApplicable());
        round.nextControlCase();
        assertTrue(round.beginTerminalDisruptionIfApplicable());
        assertFalse(round.getTicketTimer().isRunning());
        round.restoreTerminal();
        assertTrue(round.getTicketTimer().isRunning());
        round.nextControlCase();
        assertFalse(round.beginTerminalDisruptionIfApplicable());
    }

    @Test
    void appliesCorrectAndIncorrectDecisions() {
        Ticket ticket = new Ticket(List.of(
                new TicketFeature(FeatureType.EVENT, "Calvin & Harry"),
                new TicketFeature(FeatureType.DATE, "2026-12-05"),
                new TicketFeature(FeatureType.BARCODE_QR_CODE, "QR-123")));
        GameRound round = new GameRound(GameStage.OBERLIGA,
                List.of(new ControlCase(new Fan("Ada"), ticket)));

        round.applyResult(new DecisionResult(true, AdmissionDecision.ADMIT,
                "Richtig", 10, 0));
        round.applyResult(new DecisionResult(false, AdmissionDecision.ADMIT,
                "Falsch", 0, -1));

        assertEquals(10, round.getScore());
        assertEquals(2, round.getRemainingLives());
        assertEquals(1, round.getCorrectDecisions());
        assertEquals(1, round.getIncorrectDecisions());
    }

    @Test
    void finishCreatesRoundResult() {
        GameRound round = new GameRound(GameStage.OBERLIGA);

        RoundResult result = round.finish();

        assertEquals(GameStage.OBERLIGA, result.stage());
        assertEquals(0, result.totalScore());
        assertEquals(3, result.remainingLives());
    }

    @Test
    void nullControlCaseIsRejected() {
        assertThrows(NullPointerException.class,
                () -> new GameRound(GameStage.OBERLIGA, List.of((ControlCase) null)));
    }
}
