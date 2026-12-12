package de.gatekeeper.domain;

public enum Difficulty {
    EASY("Einfach"),
    MEDIUM("Mittel"),
    HARD("Schwer");

    private final String displayName;

    Difficulty(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
