package com.pawflip.memorymatch.adapters;

import android.content.Context;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.models.GameResult;
import com.pawflip.memorymatch.network.SessionManager;
import com.pawflip.memorymatch.network.model.LeaderboardEntryData;

/** One leaderboard row: either a local game or an online (global) entry. */
public final class LeaderboardItem {

    private final int rank;
    private final String title;
    private final int score;
    private final int moves;
    private final long elapsedSeconds;
    private final double accuracy;
    private final int stars;
    /** Epoch millis, or -1 if unknown. */
    private final long playedAt;

    private LeaderboardItem(int rank, String title, int score, int moves,
                            long elapsedSeconds, double accuracy, int stars, long playedAt) {
        this.rank = rank;
        this.title = title;
        this.score = score;
        this.moves = moves;
        this.elapsedSeconds = elapsedSeconds;
        this.accuracy = accuracy;
        this.stars = stars;
        this.playedAt = playedAt;
    }

    /** A game from this device's personal leaderboard. */
    public static LeaderboardItem fromLocal(Context context, GameResult result, int rank) {

        String title = context.getString(rank == 1
                ? R.string.best_performance
                : R.string.game_attempt);

        return new LeaderboardItem(
                rank,
                title,
                result.getScore(),
                result.getMoves(),
                result.getElapsedSeconds(),
                result.getAccuracy(),
                result.getStars(),
                result.getPlayedAt()
        );
    }

    /** A player's best game from the online leaderboard. */
    public static LeaderboardItem fromGlobal(Context context,
                                             LeaderboardEntryData entry,
                                             int currentPlayerId) {

        String username = entry.getUsername() != null ? entry.getUsername() : "?";

        String title = entry.getPlayerId() == currentPlayerId
                ? context.getString(R.string.leaderboard_you, username)
                : username;

        return new LeaderboardItem(
                entry.getRank(),
                title,
                entry.getScore(),
                entry.getMoves(),
                entry.getElapsedSeconds(),
                entry.getAccuracy(),
                entry.getStars(),
                SessionManager.parseIsoMillis(entry.getPlayedAt())
        );
    }

    public int getRank() {
        return rank;
    }

    public String getTitle() {
        return title;
    }

    public int getScore() {
        return score;
    }

    public int getMoves() {
        return moves;
    }

    public long getElapsedSeconds() {
        return elapsedSeconds;
    }

    public double getAccuracy() {
        return accuracy;
    }

    public int getStars() {
        return stars;
    }

    public long getPlayedAt() {
        return playedAt;
    }
}
