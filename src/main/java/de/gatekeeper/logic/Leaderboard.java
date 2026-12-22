package de.gatekeeper.logic;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class Leaderboard {
    public record Entry(String name, int score) {
        public static String sanitizeName(String name) {
            return name.replace('\t', ' ').replace('\r', ' ').replace('\n', ' ').trim();
        }
    }

    public static final int MAX_ENTRIES = 10;
    private static final Comparator<Entry> ENTRY_ORDER =
            Comparator.comparingInt(Entry::score).reversed().thenComparing(Entry::name);

    private final Path directory;

    public Leaderboard() {
        this(Path.of(System.getProperty("user.home"), ".gatekeeper", "leaderboards"));
    }

    public Leaderboard(Path directory) {
        this.directory = Objects.requireNonNull(directory, "directory");
    }

    public List<Entry> getEntries(GameStage stage) {
        Path file = resolveFile(stage);
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            return normalize(Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                    .map(Leaderboard::parseLine)
                    .filter(Objects::nonNull)
                    .toList());
        } catch (IOException ignored) {
            return List.of();
        }
    }

    public boolean isQualified(GameStage stage, int score) {
        Objects.requireNonNull(stage, "stage");
        if (score <= 0) {
            return false;
        }
        List<Entry> entries = getEntries(stage);
        return entries.size() < MAX_ENTRIES || score > entries.getLast().score();
    }

    public List<Entry> addEntry(GameStage stage, String playerName, int score) {
        Objects.requireNonNull(stage, "stage");
        if (playerName == null) {
            throw new IllegalArgumentException("playerName darf nicht leer sein");
        }
        if (score < 0) {
            throw new IllegalArgumentException("score darf nicht negativ sein");
        }
        String sanitized = Entry.sanitizeName(playerName);
        if (sanitized.isEmpty()) {
            throw new IllegalArgumentException("playerName darf nicht leer sein");
        }

        List<Entry> updated = new ArrayList<>(getEntries(stage));
        updated.add(new Entry(sanitized, score));
        List<Entry> sorted = normalize(updated);
        try {
            Files.createDirectories(directory);
            List<String> lines = sorted.stream()
                    .map(e -> Entry.sanitizeName(e.name()) + "\t" + e.score())
                    .toList();
            Files.write(resolveFile(stage), lines, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new UncheckedIOException("Bestenliste konnte nicht gespeichert werden für " + stage, ex);
        }
        return sorted;
    }

    private Path resolveFile(GameStage stage) {
        Objects.requireNonNull(stage, "stage");
        return directory.resolve("leaderboard_" + stage.name().toLowerCase(Locale.ROOT) + ".tsv");
    }

    private static List<Entry> normalize(List<Entry> entries) {
        return entries.stream()
                .filter(e -> e.score() >= 0 && !e.name().isBlank())
                .map(e -> new Entry(e.name().trim(), e.score()))
                .sorted(ENTRY_ORDER)
                .limit(MAX_ENTRIES)
                .toList();
    }

    private static Entry parseLine(String line) {
        if (line.isBlank()) {
            return null;
        }
        String[] parts = line.split("\t", -1);
        if (parts.length != 2 || parts[0].trim().isEmpty()) {
            return null;
        }
        try {
            int score = Integer.parseInt(parts[1].trim());
            return score < 0 ? null : new Entry(parts[0].trim(), score);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
