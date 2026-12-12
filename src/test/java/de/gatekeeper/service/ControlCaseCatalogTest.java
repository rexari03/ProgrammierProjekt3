package de.gatekeeper.service;

import de.gatekeeper.domain.AdmissionDecision;
import de.gatekeeper.domain.ControlCase;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.TicketValidationService;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ControlCaseCatalogTest {
    @Test
    void loadsExactCaseCountsAndExpectedDecisionsForAllStages() throws Exception {
        ControlCaseCatalog catalog = new ControlCaseCatalog();
        TicketValidationService validator = new TicketValidationService();
        Map<GameStage, List<AdmissionDecision>> expectedByStage = loadExpectedDecisions();

        for (GameStage stage : GameStage.values()) {
            List<ControlCase> cases = catalog.loadCases(stage);
            List<AdmissionDecision> expected = expectedByStage.get(stage);
            assertEquals(stage.getControlCaseCount(), cases.size());
            assertEquals(cases.size(), expected.size());

            long admitCount = expected.stream().filter(d -> d == AdmissionDecision.ADMIT).count();
            long rejectCount = expected.stream().filter(d -> d == AdmissionDecision.REJECT).count();
            assertTrue(admitCount >= 2 && rejectCount >= 2, "Mischung für " + stage);

            for (int i = 0; i < cases.size(); i++) {
                AdmissionDecision actual = validator
                        .evaluateDecision(cases.get(i), stage, AdmissionDecision.ADMIT)
                        .correctDecision();
                assertEquals(expected.get(i), actual, "Fall " + i + " in " + stage);
            }
        }

        List<ControlCase> bundesliga = catalog.loadCases(GameStage.BUNDESLIGA);
        assertTrue(bundesliga.stream().anyMatch(ControlCase::socialEngineering));
        assertTrue(bundesliga.stream().anyMatch(c -> c.ticket().causesTerminalDisruption()));
    }

    private static Map<GameStage, List<AdmissionDecision>> loadExpectedDecisions() throws Exception {
        EnumMap<GameStage, List<AdmissionDecision>> map = new EnumMap<>(GameStage.class);
        for (GameStage stage : GameStage.values()) {
            map.put(stage, new java.util.ArrayList<>());
        }
        try (var stream = ControlCaseCatalog.class.getResourceAsStream(ControlCaseCatalog.DEFAULT_RESOURCE);
             var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                String[] parts = trimmed.split("\\|", -1);
                map.get(GameStage.valueOf(parts[0].trim()))
                        .add(AdmissionDecision.valueOf(parts[1].trim()));
            }
        }
        return map;
    }
}
