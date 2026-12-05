package de.gatekeeper.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControlCaseCatalogTest {
    private final TicketValidationService validationService = new TicketValidationService();

    @Test
    void everyStageHasCompletePlayableCases() {
        for (GameStage stage : GameStage.values()) {
            List<ControlCase> cases = ControlCaseCatalog.forStage(stage);
            assertEquals(stage.getControlCaseCount(), cases.size(), stage.getDisplayName());

            long validCount = cases.stream()
                    .filter(controlCase -> controlCase.category() == ControlCaseCategory.VALID_TICKET)
                    .count();
            assertTrue(validCount >= 2, stage.getDisplayName());
            assertTrue(cases.size() - validCount >= 2, stage.getDisplayName());

            for (ControlCase controlCase : cases) {
                assertFalse(controlCase.fan().dialogue().isBlank());
                assertFalse(controlCase.fan().hint().isBlank());
                assertFalse(controlCase.decisionExplanation().isBlank());
                assertFalse(controlCase.validationRules().isEmpty());
                assertEquals(stage.getRequiredFeatureTypes(),
                        controlCase.ticket().features().stream().map(TicketFeature::type).toList());

                AdmissionDecision expected = controlCase.category() == ControlCaseCategory.VALID_TICKET
                        ? AdmissionDecision.ADMIT : AdmissionDecision.REJECT;
                DecisionResult result = validationService.evaluateDecision(controlCase, stage, expected);
                assertTrue(result.isDecisionCorrect(), controlCase.fan().name());
                assertEquals(expected, result.correctDecision(), controlCase.fan().name());
                assertTrue(result.getExplanation().contains(controlCase.decisionExplanation()));
            }
        }
    }

    @Test
    void bundesligaLabelsTheUsbAndPreparedQrCases() {
        List<ControlCase> cases = ControlCaseCatalog.forStage(GameStage.BUNDESLIGA);

        ControlCase usbCase = cases.stream()
                .filter(controlCase -> controlCase.category()
                        == ControlCaseCategory.UNAUTHORIZED_TECHNICIAN_USB)
                .findFirst()
                .orElseThrow();
        assertTrue(usbCase.fan().dialogue().contains("USB-Stick"));
        assertTrue(usbCase.decisionExplanation().contains("nicht autorisiert"));

        ControlCase qrCase = cases.stream()
                .filter(controlCase -> controlCase.category() == ControlCaseCategory.QR_CODE_TAMPERING)
                .findFirst()
                .orElseThrow();
        assertTrue(qrCase.decisionExplanation().contains("präpariert"));
    }

    @Test
    void defaultGameRoundLoadsItsStagesCases() {
        for (GameStage stage : GameStage.values()) {
            GameRound round = new GameRound(stage);
            assertEquals(ControlCaseCatalog.forStage(stage).get(0), round.nextControlCase());
            for (int i = 1; i < stage.getControlCaseCount(); i++) {
                assertNotNull(round.nextControlCase());
            }
            assertThrows(IllegalStateException.class, round::nextControlCase);
        }
    }

    @Test
    void catalogRejectsNullStageAndIsImmutable() {
        assertThrows(NullPointerException.class, () -> ControlCaseCatalog.forStage(null));
        assertThrows(UnsupportedOperationException.class,
                () -> ControlCaseCatalog.forStage(GameStage.OBERLIGA).clear());
    }
}
