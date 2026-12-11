package com.pawflip.memorymatch.network.model;

public class LeaderboardEntryData {

    private int rank;
    private int playerId;
    private String username;
    private int score;
    private int moves;
    private int elapsedSeconds;
    private double accuracy;
    private int stars;
    private String playedAt;

    public int getRank() {
        return rank;
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getUsername() {
        return username;
    }

    public int getScore() {
        return score;
    }

    public int getMoves() {
        return moves;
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
