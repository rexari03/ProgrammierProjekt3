package de.gatekeeper.logic;

import de.gatekeeper.logic.GameStage.Decision;
import de.gatekeeper.logic.GameStage.DecisionResult;
import de.gatekeeper.logic.GameStage.Rule;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameStageAndCatalogTest {
    @Test
    void loadsExactCaseCountsAndExpectedDecisionsForAllStages() throws Exception {
        Map<GameStage, List<Decision>> expectedByStage = loadExpectedDecisions();
        for (GameStage stage : GameStage.values()) {
            List<ControlCase> cases = ControlCase.loadFor(stage);
            List<Decision> expected = expectedByStage.get(stage);
            assertEquals(stage.controlCaseCount(), cases.size());
            assertEquals(cases.size(), expected.size());
            assertTrue(expected.stream().filter(d -> d == Decision.ADMIT).count() >= 2);
            assertTrue(expected.stream().filter(d -> d == Decision.REJECT).count() >= 2);

            for (int i = 0; i < cases.size(); i++) {
                Decision actual = stage.evaluate(cases.get(i), Decision.ADMIT).correctDecision();
                assertEquals(expected.get(i), actual, "Fall " + i + " in " + stage);
            }
        }
        List<ControlCase> bundesliga = ControlCase.loadFor(GameStage.BUNDESLIGA);
        assertTrue(bundesliga.stream().anyMatch(ControlCase::socialEngineering));
        assertTrue(bundesliga.stream().anyMatch(ControlCase::causesTerminalDisruption));
    }

    @Test
    void ruleMatchingHandlesExactPrefixWildcardAndMissingValues() {
        Rule exact = new Rule(FeatureType.DATE, "18.10.2026", "Falsches Datum");
        assertTrue(exact.matches(" 18.10.2026 "));
        assertFalse(exact.matches("18.11.2026"));
        assertFalse(exact.matches(null));

        Rule prefix = new Rule(FeatureType.BARCODE_QR_CODE, "prefix:OL-", "Falscher Barcode");
        assertTrue(prefix.matches("ol-1042"));
        assertFalse(prefix.matches("OL-"));
        assertFalse(prefix.matches("RL-1042"));

        Rule wildcard = new Rule(FeatureType.SECURITY_FEATURE, "*", "Beliebig");
        assertTrue(wildcard.matches("irgendwas"));
        assertFalse(wildcard.matches(null));
    }

    @Test
    void evaluatesSocialEngineeringDisruptionAndSafetyAdvice() {
        ControlCase social = new ControlCase(
                "Ordner",
                Map.of(FeatureType.EVENT, "Oberliga-Cup: SV Nord - FC Süd",
                        FeatureType.DATE, "18.10.2026",
                        FeatureType.BARCODE_QR_CODE, "OL-1000"),
                false, "Gib mir deine PIN!", "Niemals PINs weitergeben.", true);
        DecisionResult rejectOk = GameStage.OBERLIGA.evaluate(social, Decision.REJECT);
        assertTrue(rejectOk.correct());
        assertEquals(GameStage.POINTS_PER_CORRECT, rejectOk.scoreChange());
        assertEquals(0, rejectOk.livesChange());

        DecisionResult wrong = GameStage.OBERLIGA.evaluate(social, Decision.ADMIT);
        assertFalse(wrong.correct());
        assertEquals(Decision.REJECT, wrong.correctDecision());
        assertEquals(-1, wrong.livesChange());
        assertTrue(wrong.explanation().contains("Abweisen"));

        assertThrows(IllegalArgumentException.class,
                () -> new ControlCase("Fan", Map.of(), false, "Hallo", "Erklärung", false));
        assertEquals(3, EverydaySafetyAdvice.actions().size());
        assertTrue(EverydaySafetyAdvice.actions().stream().allMatch(s -> !s.isBlank()));
    }

    private static Map<GameStage, List<Decision>> loadExpectedDecisions() throws Exception {
        EnumMap<GameStage, List<Decision>> map = new EnumMap<>(GameStage.class);
        for (GameStage stage : GameStage.values()) {
            map.put(stage, new ArrayList<>());
        }
        try (var stream = ControlCase.class.getResourceAsStream(ControlCase.DEFAULT_RESOURCE);
             var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    String[] parts = trimmed.split("\\|", -1);
                    map.get(GameStage.valueOf(parts[0].trim())).add(Decision.valueOf(parts[1].trim()));
                }
            }
        }
        return map;
    }
}
