package com.pawflip.memorymatch.storage;

import android.content.Context;

import com.pawflip.memorymatch.models.Difficulty;
import com.pawflip.memorymatch.models.GameResult;
import com.pawflip.memorymatch.utils.SharedPref;

import java.util.List;

public class GameHistoryManager {

    private final SharedPref sharedPref;

    public GameHistoryManager(Context context) {
        sharedPref = SharedPref.getInstance(context);
    }

    public void saveResult(GameResult result) {
        sharedPref.saveResult(result);
    }

    public List<GameResult> getAllResults() {
        return sharedPref.getAllResults();
    }

    public List<GameResult> getResultsByDifficulty(
            Difficulty difficulty
    ) {
        return sharedPref.getResultsByDifficulty(difficulty);
    }

    public List<GameResult> getLeaderboard(
            Difficulty difficulty
    ) {
        return sharedPref.getTopResults(difficulty);
    }

    public GameResult getBestResult(
            Difficulty difficulty
    ) {
        return sharedPref.getBestResult(difficulty);
    }

    public GameResult getLatestResult() {
        return sharedPref.getLatestResult();
    }

    public int getHighScore() {
        return sharedPref.getHighScore();
    }

    public int getHighScore(Difficulty difficulty) {
        return sharedPref.getHighScore(difficulty);
    }

    public int getTotalGamesPlayed() {
        return sharedPref.getTotalGamesPlayed();
    }

    public int getTotalGamesPlayed(
            Difficulty difficulty
    ) {
        return sharedPref.getTotalGamesPlayed(difficulty);
    }

    public int getHistoryCount() {
        return sharedPref.getHistoryCount();
    }

    public long getTotalPlayTime() {
        return sharedPref.getTotalPlayTime();
    }

    public void clearHistory() {
        sharedPref.clearHistory();
    }

    public void resetStatistics() {
        sharedPref.resetStatistics();
    }
}