package de.gatekeeper.service;

import de.gatekeeper.domain.AdmissionDecision;
import de.gatekeeper.domain.ControlCase;
import de.gatekeeper.domain.Fan;
import de.gatekeeper.domain.FeatureType;
import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.Ticket;
import de.gatekeeper.domain.TicketFeature;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Lädt die vordefinierten Kontrollfälle pro Spielstufe aus dem Klassenpfad.
 */
public final class ControlCaseCatalog {
    public static final String DEFAULT_RESOURCE = "/data/control_cases.txt";

    private final Map<GameStage, List<ControlCase>> casesByStage;

    public ControlCaseCatalog() {
        this(DEFAULT_RESOURCE);
    }

    public ControlCaseCatalog(String resourcePath) {
        this.casesByStage = loadAndValidate(Objects.requireNonNull(resourcePath, "resourcePath"));
    }

    public List<ControlCase> loadCases(GameStage stage) {
        Objects.requireNonNull(stage, "stage");
        return casesByStage.get(stage);
    }

    private static Map<GameStage, List<ControlCase>> loadAndValidate(String resourcePath) {
        EnumMap<GameStage, List<ControlCase>> grouped = new EnumMap<>(GameStage.class);
        for (GameStage stage : GameStage.values()) {
            grouped.put(stage, new ArrayList<>());
        }
        try (InputStream stream = ControlCaseCatalog.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IllegalStateException("Fehlende Kontrollfall-Ressource: " + resourcePath);
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                parseLine(trimmed, grouped);
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Kontrollfälle nicht lesbar: " + resourcePath, ex);
        }

        EnumMap<GameStage, List<ControlCase>> result = new EnumMap<>(GameStage.class);
        for (GameStage stage : GameStage.values()) {
            List<ControlCase> cases = List.copyOf(grouped.get(stage));
            if (cases.size() != stage.getControlCaseCount()) {
                throw new IllegalStateException(stage + " benötigt " + stage.getControlCaseCount()
                        + " Kontrollfälle, gefunden: " + cases.size());
            }
            result.put(stage, cases);
        }
        return result;
    }

    private static void parseLine(String line, Map<GameStage, List<ControlCase>> grouped) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 8) {
            throw new IllegalStateException("Ungültiges Kontrollfall-Format: " + line);
        }
        GameStage stage = GameStage.valueOf(parts[0].trim());
        AdmissionDecision.valueOf(parts[1].trim());
        Fan fan = new Fan(parts[2].trim());
        String dialog = parts[3].trim();
        String explanation = parts[4].trim();
        boolean disruption = Boolean.parseBoolean(parts[5].trim());
        boolean socialEngineering = Boolean.parseBoolean(parts[6].trim());
        List<TicketFeature> features = parseFeatures(parts[7].trim());
        grouped.get(stage).add(new ControlCase(
                fan, new Ticket(features, disruption), dialog, explanation, socialEngineering));
    }

    private static List<TicketFeature> parseFeatures(String rawFeatures) {
        List<TicketFeature> features = new ArrayList<>();
        EnumSet<FeatureType> seenTypes = EnumSet.noneOf(FeatureType.class);
        for (String entry : rawFeatures.split(";")) {
            int sep = entry.indexOf('=');
            if (sep <= 0) {
                throw new IllegalStateException("Ungültiges Ticketmerkmal: " + entry);
            }
            FeatureType type = FeatureType.valueOf(entry.substring(0, sep).trim());
            if (!seenTypes.add(type)) {
                throw new IllegalStateException("Doppeltes Ticketmerkmal: " + type);
            }
            String value = entry.substring(sep + 1).trim();
            features.add(new TicketFeature(type, value));
        }
        return features;
    }
}
