package de.gatekeeper.service;

import de.gatekeeper.domain.GameStage;
import de.gatekeeper.domain.LeaderboardEntry;
import de.gatekeeper.repository.FileLeaderboardRepository;
import de.gatekeeper.repository.LeaderboardRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class LeaderboardService {
    public static final int MAX_ENTRIES = 10;

    private static final Comparator<LeaderboardEntry> ENTRY_ORDER =
            Comparator.comparingInt(LeaderboardEntry::score)
                    .reversed()
                    .thenComparing(LeaderboardEntry::name);

    private final LeaderboardRepository repository;

    public LeaderboardService() {
        this(new FileLeaderboardRepository());
    }

    public LeaderboardService(LeaderboardRepository repository) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
    }

    public List<LeaderboardEntry> getEntries(GameStage stage) {
        Objects.requireNonNull(stage, "stage must not be null");
        try {
            return normalizeEntries(repository.load(stage));
        } catch (IOException ignored) {
            return List.of();
        }
    }

    public boolean isQualified(GameStage stage, int score) {
        Objects.requireNonNull(stage, "stage must not be null");
        if (score <= 0) {
            return false;
        }
        List<LeaderboardEntry> entries = getEntries(stage);
        return entries.size() < MAX_ENTRIES || score > entries.getLast().score();
    }

    public List<LeaderboardEntry> addEntry(GameStage stage, String playerName, int score) {
        Objects.requireNonNull(stage, "stage must not be null");
        if (playerName == null) {
            throw new IllegalArgumentException("playerName must not be blank");
        }
        if (score < 0) {
            throw new IllegalArgumentException("score must not be negative");
        }
        String sanitizedName = LeaderboardEntry.sanitizeName(playerName);
        if (sanitizedName.isEmpty()) {
            throw new IllegalArgumentException("playerName must not be blank");
        }

        List<LeaderboardEntry> updated = new ArrayList<>(getEntries(stage));
        updated.add(new LeaderboardEntry(sanitizedName, score));
        List<LeaderboardEntry> sortedAndCapped = normalizeEntries(updated);
        try {
            repository.save(stage, sortedAndCapped);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save leaderboard for " + stage, e);
        }
        return sortedAndCapped;
    }

    private static List<LeaderboardEntry> normalizeEntries(List<LeaderboardEntry> entries) {
        return entries.stream()
                .filter(entry -> entry != null
                        && entry.name() != null
                        && !entry.name().isBlank()
                        && entry.score() >= 0)
                .map(entry -> new LeaderboardEntry(entry.name().trim(), entry.score()))
                .sorted(ENTRY_ORDER)
                .limit(MAX_ENTRIES)
                .toList();
    }
}
