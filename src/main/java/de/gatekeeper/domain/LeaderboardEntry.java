package de.gatekeeper.domain;

public record LeaderboardEntry(String name, int score) {
    public static String sanitizeName(String name) {
        return name.replace('\t', ' ')
                .replace('\r', ' ')
                .replace('\n', ' ')
                .trim();
    }
}
