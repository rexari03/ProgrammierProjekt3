package de.gatekeeper.controller;

public enum ScreenType {
    MAIN_MENU("main-menu"),
    STAGE_SELECTION("stage-selection"),
    SETTINGS("settings"),
    GAME("game"),
    FEEDBACK("feedback"),
    RESULT("result"),
    RULES("rules"),
    PAUSE("pause"),
    TERMINAL_DISRUPTION("terminal-disruption"),
    LEADERBOARD("leaderboard"),
    LEADERBOARD_NAME_ENTRY("leaderboard-name-entry");

    private final String cardName;

    ScreenType(String cardName) {
        this.cardName = cardName;
    }

    public String cardName() {
        return cardName;
    }
}
