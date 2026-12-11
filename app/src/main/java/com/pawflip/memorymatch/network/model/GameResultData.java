package com.pawflip.memorymatch.network.model;

public class GameResultData {

    private long resultId;
    private String clientResultId;
    private String difficulty;
    private int score;
    private int moves;
    private int matchedPairs;
    private int totalPairs;
    private int elapsedSeconds;
    private double accuracy;
    private int stars;
    private String playedAt;

    public long getResultId() {
        return resultId;
    }

    public String getClientResultId() {
        return clientResultId;
    }

    public String getDifficulty() {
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

    public int getTotalPairs() {
        return totalPairs;
    }

    public int getElapsedSeconds() {
        return elapsedSeconds;
    }

    public double getAccuracy() {
        return accuracy;
    }

    public int getStars() {
        return stars;
    }

    public String getPlayedAt() {
        return playedAt;
    }
}
