package de.gatekeeper.domain;

import java.util.Objects;

public final class RoundResult {
    private final int totalScore;
    private final int correctDecisions;
    private final int incorrectDecisions;
    private final int remainingLives;
    private final GameStage stage;

    public RoundResult(int totalScore, int correctDecisions, int incorrectDecisions,
                       int remainingLives) {
        this(totalScore, correctDecisions, incorrectDecisions, remainingLives, null);
    }

    public RoundResult(int totalScore, int correctDecisions, int incorrectDecisions,
                       int remainingLives, GameStage stage) {
        if (totalScore < 0) {
            throw new IllegalArgumentException("totalScore darf nicht negativ sein");
        }
        if (correctDecisions < 0) {
            throw new IllegalArgumentException("correctDecisions darf nicht negativ sein");
        }
        if (incorrectDecisions < 0) {
            throw new IllegalArgumentException("incorrectDecisions darf nicht negativ sein");
        }
        if (remainingLives < 0) {
            throw new IllegalArgumentException("remainingLives darf nicht negativ sein");
        }
        this.totalScore = totalScore;
        this.correctDecisions = correctDecisions;
        this.incorrectDecisions = incorrectDecisions;
        this.remainingLives = remainingLives;
        this.stage = stage;
    }

    public RoundResult(GameStage stage, int totalScore, int correctDecisions,
                       int incorrectDecisions, int remainingLives) {
        this(totalScore, correctDecisions, incorrectDecisions, remainingLives,
                Objects.requireNonNull(stage, "stage"));
    }

    public int totalScore() {
        return totalScore;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getScore() {
        return totalScore;
    }

    public int correctDecisions() {
        return correctDecisions;
    }

    public int getCorrectDecisions() {
        return correctDecisions;
    }

    public int incorrectDecisions() {
        return incorrectDecisions;
    }

    public int getIncorrectDecisions() {
        return incorrectDecisions;
    }

    public int remainingLives() {
        return remainingLives;
    }

    public int getRemainingLives() {
        return remainingLives;
    }

    public GameStage stage() {
        return stage;
    }

    public GameStage getStage() {
        return stage;
    }
}
