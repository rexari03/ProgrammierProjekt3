package de.gatekeeper.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameRoundTest {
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
