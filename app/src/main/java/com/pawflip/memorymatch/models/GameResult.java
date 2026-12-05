package com.pawflip.memorymatch.models;

import java.io.Serializable;
import java.util.UUID;

public class GameResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final Difficulty difficulty;
    private final int score;
    private final int moves;
    private final int matchedPairs;
    private final long elapsedSeconds;
    private final long playedAt;

    public GameResult(
            Difficulty difficulty,
            int score,
            int moves,
            int matchedPairs,
            long elapsedSeconds
    ) {
        this.id = UUID.randomUUID().toString();
        this.difficulty = difficulty;
        this.score = score;
        this.moves = moves;
        this.matchedPairs = matchedPairs;
        this.elapsedSeconds = elapsedSeconds;
        this.playedAt = System.currentTimeMillis();
    }

    public String getId() {
        return id;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getScore() {
        return score;
    }

    public int getMoves() {
        return moves;
    }

    public int getMatchedPairs() {
        return matchedPairs;
    }

    public long getElapsedSeconds() {
        return elapsedSeconds;
    }

    public long getPlayedAt() {
        return playedAt;
    }

    public int getTotalPairs() {
        return difficulty.getTotalPairs();
    }

    public boolean isCompleted() {
        return matchedPairs == getTotalPairs();
    }

    public double getAccuracy() {

        if (moves == 0) {
            return 0.0;
        }

        return (matchedPairs * 100.0) / moves;
    }

    public int getStars() {

        double accuracy = getAccuracy();

        if (!isCompleted()) {
            return 0;
        }

        if (accuracy >= 60.0) {
            return 3;
        }

        if (accuracy >= 40.0) {
            return 2;
        }

        return 1;
    }
}