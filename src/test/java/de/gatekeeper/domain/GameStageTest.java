package de.gatekeeper.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GameStageTest {
    @Test
    void stagesUseTheDocumentedCaseCountsAndTimeLimits() {
        assertEquals(5, GameStage.OBERLIGA.getControlCaseCount());
        assertEquals(30, GameStage.OBERLIGA.getTimeLimitPerTicketSeconds());
        assertEquals(10, GameStage.REGIONALLIGA.getControlCaseCount());
        assertEquals(30, GameStage.REGIONALLIGA.getTimeLimitPerTicketSeconds());
        assertEquals(15, GameStage.BUNDESLIGA.getControlCaseCount());
        assertEquals(25, GameStage.BUNDESLIGA.getTimeLimitPerTicketSeconds());
    }
}
