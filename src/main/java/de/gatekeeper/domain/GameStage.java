package de.gatekeeper.domain;

public enum GameStage {
    OBERLIGA("Oberliga", 5, 30),
    REGIONALLIGA("Regionalliga", 10, 20),
    BUNDESLIGA("Bundesliga", 15, 15);

    private final String displayName;
    private final int controlCaseCount;
    private final int timeLimitPerTicketSeconds;

    GameStage(String displayName, int controlCaseCount, int timeLimitPerTicketSeconds) {
        this.displayName = displayName;
        this.controlCaseCount = controlCaseCount;
        this.timeLimitPerTicketSeconds = timeLimitPerTicketSeconds;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getControlCaseCount() {
        return controlCaseCount;
    }

    public int getTimeLimitPerTicketSeconds() {
        return timeLimitPerTicketSeconds;
    }
}
