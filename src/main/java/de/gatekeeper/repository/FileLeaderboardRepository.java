package de.gatekeeper.repository;

import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.LeaderboardEntry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class FileLeaderboardRepository implements LeaderboardRepository {
    private static final String FILE_PREFIX = "leaderboard_";
    private static final String FILE_SUFFIX = ".tsv";

    private final Path directory;

    public FileLeaderboardRepository() {
        this(Path.of(System.getProperty("user.home"), ".gatekeeper", "leaderboards"));
    }

    public FileLeaderboardRepository(Path directory) {
        this.directory = Objects.requireNonNull(directory, "directory must not be null");
    }

    @Override
    public List<LeaderboardEntry> load(GameStage stage) throws IOException {
        Path file = resolveFile(stage);
        if (!Files.exists(file)) {
            return List.of();
        }
        return Files.readAllLines(file, StandardCharsets.UTF_8).stream()
                .map(FileLeaderboardRepository::parseLine)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public void save(GameStage stage, List<LeaderboardEntry> entries) throws IOException {
        Objects.requireNonNull(entries, "entries must not be null");
        Path file = resolveFile(stage);
        Files.createDirectories(directory);

        List<String> lines = new ArrayList<>(entries.size());
        for (LeaderboardEntry entry : entries) {
            if (entry == null || entry.name() == null || entry.score() < 0) {
                continue;
            }
            String sanitizedName = LeaderboardEntry.sanitizeName(entry.name());
            if (sanitizedName.isEmpty()) {
                continue;
            }
            lines.add(sanitizedName + "\t" + entry.score());
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    private Path resolveFile(GameStage stage) {
        Objects.requireNonNull(stage, "stage must not be null");
        String fileName = FILE_PREFIX + stage.name().toLowerCase(Locale.ROOT) + FILE_SUFFIX;
        return directory.resolve(fileName);
    }

    private static LeaderboardEntry parseLine(String line) {
        if (line.isBlank()) {
            return null;
        }
        String[] parts = line.split("\t", -1);
        if (parts.length != 2) {
            return null;
        }
        String name = parts[0].trim();
        if (name.isEmpty()) {
            return null;
        }
        int score;
        try {
            score = Integer.parseInt(parts[1].trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
        if (score < 0) {
            return null;
        }
        return new LeaderboardEntry(name, score);
    }
}
