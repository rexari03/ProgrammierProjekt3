package de.gatekeeper.logic;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record ControlCase(
        String fanName,
        Map<FeatureType, String> features,
        boolean causesTerminalDisruption,
        String dialog,
        String explanation,
        boolean socialEngineering) {

    public static final String DEFAULT_RESOURCE = "/data/control_cases.txt";
    private static volatile Map<GameStage, List<ControlCase>> cachedCases;

    public ControlCase {
        requireText(fanName, "fanName");
        requireText(dialog, "dialog");
        requireText(explanation, "explanation");
        features = Map.copyOf(Objects.requireNonNull(features, "features"));
        if (features.isEmpty()) {
            throw new IllegalArgumentException("features darf nicht leer sein");
        }
    }

    public String feature(FeatureType type) {
        return features.get(Objects.requireNonNull(type, "type"));
    }

    public static List<ControlCase> loadFor(GameStage stage) {
        Objects.requireNonNull(stage, "stage");
        Map<GameStage, List<ControlCase>> cases = cachedCases;
        if (cases == null) {
            cases = loadAll(DEFAULT_RESOURCE);
            cachedCases = cases;
        }
        return cases.get(stage);
    }

    public static Map<GameStage, List<ControlCase>> loadAll(String resourcePath) {
        Objects.requireNonNull(resourcePath, "resourcePath");
        EnumMap<GameStage, List<ControlCase>> grouped = new EnumMap<>(GameStage.class);
        for (GameStage stage : GameStage.values()) {
            grouped.put(stage, new ArrayList<>());
        }
        try (InputStream stream = ControlCase.class.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IllegalStateException("Fehlende Kontrollfall-Ressource: " + resourcePath);
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            reader.lines().map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                    .forEach(line -> parseLine(line, grouped));
        } catch (IOException ex) {
            throw new IllegalStateException("Kontrollfälle nicht lesbar: " + resourcePath, ex);
        }

        EnumMap<GameStage, List<ControlCase>> result = new EnumMap<>(GameStage.class);
        for (GameStage stage : GameStage.values()) {
            List<ControlCase> cases = List.copyOf(grouped.get(stage));
            if (cases.size() != stage.controlCaseCount()) {
                throw new IllegalStateException(stage + " benötigt " + stage.controlCaseCount()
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
        GameStage.Decision.valueOf(parts[1].trim());
        grouped.get(stage).add(new ControlCase(
                parts[2].trim(),
                parseFeatures(parts[7].trim()),
                Boolean.parseBoolean(parts[5].trim()),
                parts[3].trim(),
                parts[4].trim(),
                Boolean.parseBoolean(parts[6].trim())));
    }

    private static Map<FeatureType, String> parseFeatures(String rawFeatures) {
        EnumMap<FeatureType, String> features = new EnumMap<>(FeatureType.class);
        for (String entry : rawFeatures.split(";")) {
            int sep = entry.indexOf('=');
            if (sep <= 0) {
                throw new IllegalStateException("Ungültiges Ticketmerkmal: " + entry);
            }
            FeatureType type = FeatureType.valueOf(entry.substring(0, sep).trim());
            String value = entry.substring(sep + 1).trim();
            if (value.isBlank()) {
                throw new IllegalStateException("Leeres Ticketmerkmal: " + type);
            }
            if (features.putIfAbsent(type, value) != null) {
                throw new IllegalStateException("Doppeltes Ticketmerkmal: " + type);
            }
        }
        return features;
    }

    private static void requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " darf nicht leer sein");
        }
    }
}
