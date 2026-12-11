package com.pawflip.memorymatch.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.pawflip.memorymatch.algorithms.LeaderboardSorter;
import com.pawflip.memorymatch.models.Difficulty;
import com.pawflip.memorymatch.models.GameResult;
import com.pawflip.memorymatch.network.SessionManager;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public final class SharedPref {

    private static SharedPref instance;

    private final SharedPreferences preferences;
    private final SessionManager session;
    private final Gson gson;

    // Preference file
    private static final String PREF_NAME = "pawflip_preferences";

    // Preference keys
    private static final String KEY_PLAYER_NAME = "player_name";
    private static final String KEY_MUSIC = "music_enabled";
    private static final String KEY_SOUND = "sound_enabled";
    private static final String KEY_VIBRATION = "vibration_enabled";
    private static final String KEY_THEME = "app_theme";
    private static final String KEY_GAME_HISTORY = "game_history";

    private static final String KEY_HIGH_SCORE = "high_score";
    private static final String KEY_HIGH_SCORE_EASY = "high_score_easy";
    private static final String KEY_HIGH_SCORE_MEDIUM = "high_score_medium";
    private static final String KEY_HIGH_SCORE_HARD = "high_score_hard";

    private static final String KEY_TOTAL_GAMES = "total_games_played";
    private static final String KEY_TOTAL_PLAY_TIME = "total_play_time";
    private static final String KEY_FIRST_LAUNCH = "first_launch";

    // Default values
    public static final String DEFAULT_PLAYER_NAME = "Guest";

    public static final boolean DEFAULT_MUSIC = true;
    public static final boolean DEFAULT_SOUND = true;
    public static final boolean DEFAULT_VIBRATION = true;
    public static final boolean DEFAULT_FIRST_LAUNCH = true;

    public static final String THEME_LIGHT = "light";
    public static final String THEME_DARK = "dark";
    public static final String THEME_SYSTEM = "system";

    public static final String DEFAULT_THEME = THEME_LIGHT;

    public static final int DEFAULT_HIGH_SCORE = 0;
    public static final int DEFAULT_TOTAL_GAMES = 0;
    public static final long DEFAULT_TOTAL_PLAY_TIME = 0L;

    public static final int MAX_GAME_HISTORY = 100;

    private static final String KEY_TOP_RESULTS_EASY = "top_results_easy";
    private static final String KEY_TOP_RESULTS_MEDIUM = "top_results_medium";
    private static final String KEY_TOP_RESULTS_HARD = "top_results_hard";
    private static final String KEY_TOTAL_GAMES_EASY = "total_games_easy";
    private static final String KEY_TOTAL_GAMES_MEDIUM = "total_games_medium";
    private static final String KEY_TOTAL_GAMES_HARD = "total_games_hard";
    private static final String KEY_LEADERBOARD_INITIALIZED = "leaderboard_initialized";
    public static final int MAX_LEADERBOARD_RESULTS = 10;

    private static final Type HISTORY_TYPE =
            new TypeToken<List<GameResult>>() {
            }.getType();

    private SharedPref(Context context) {

        preferences = context.getApplicationContext()
                .getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        session = SessionManager.getInstance(context);

        gson = new Gson();

        initializeLeaderboard();
    }

    /**
     * Scores and statistics belong to whoever is playing: a logged-in
     * account gets its own keys ("player_7_high_score"), so accounts
     * sharing a phone never see each other's games. Guests use the
     * plain keys. Settings (music, theme, ...) stay device-wide.
     */
    private String k(String key) {

        int playerId = session.getPlayerId();

        return playerId >= 0
                ? "player_" + playerId + "_" + key
                : key;
    }

    private void initializeLeaderboard() {

        if (getBoolean(
                KEY_LEADERBOARD_INITIALIZED,
                false
        )) {
            return;
        }

        List<GameResult> history = getAllResults();

        SharedPreferences.Editor editor =
                preferences.edit();

        int overallHighScore = getHighScore();

        long totalPlayTime = 0L;

        for (GameResult result : history) {

            overallHighScore = Math.max(
                    overallHighScore,
                    result.getScore()
            );

            totalPlayTime += result.getElapsedSeconds();
        }

        for (Difficulty difficulty : Difficulty.values()) {

            List<GameResult> filteredResults =
                    new ArrayList<>();

            int highScore = getHighScore(difficulty);

            for (GameResult result : history) {

                if (result.getDifficulty() == difficulty) {

                    filteredResults.add(result);

                    highScore = Math.max(
                            highScore,
                            result.getScore()
                    );
                }
            }

            List<GameResult> topResults =
                    LeaderboardSorter.getTopResults(
                            filteredResults,
                            MAX_LEADERBOARD_RESULTS
                    );

            editor.putString(
                    getTopResultsKey(difficulty),
                    gson.toJson(topResults)
            );

            editor.putInt(
                    getTotalGamesKey(difficulty),
                    Math.max(
                            getTotalGamesPlayed(difficulty),
                            filteredResults.size()
                    )
            );

            editor.putInt(
                    getHighScoreKey(difficulty),
                    highScore
            );
        }

        editor.putInt(
                k(KEY_HIGH_SCORE),
                overallHighScore
        );

        editor.putInt(
                k(KEY_TOTAL_GAMES),
                Math.max(
                        getTotalGamesPlayed(),
                        history.size()
                )
        );

        editor.putLong(
                k(KEY_TOTAL_PLAY_TIME),
                Math.max(
                        getTotalPlayTime(),
                        totalPlayTime
                )
        );

        editor.putBoolean(
                KEY_LEADERBOARD_INITIALIZED,
                true
        );

        editor.apply();
    }

    public List<GameResult> getTopResults(
            Difficulty difficulty
    ) {

        List<GameResult> results = getObject(
                getTopResultsKey(difficulty),
                HISTORY_TYPE
        );

        return results != null
                ? results
                : new ArrayList<>();
    }

    public int getTotalGamesPlayed(
            Difficulty difficulty
    ) {

        return getInt(
                getTotalGamesKey(difficulty),
                DEFAULT_TOTAL_GAMES
        );
    }

    public GameResult getBestResult(
            Difficulty difficulty
    ) {

        List<GameResult> results =
                getTopResults(difficulty);

        return results.isEmpty()
                ? null
                : results.get(0);
    }

    private String getTopResultsKey(Difficulty difficulty) {

        switch (difficulty) {

            case EASY:
                return k(KEY_TOP_RESULTS_EASY);

            case MEDIUM:
                return k(KEY_TOP_RESULTS_MEDIUM);

            case HARD:
                return k(KEY_TOP_RESULTS_HARD);

            default:
                throw new IllegalArgumentException(
                        "Invalid difficulty"
                );
        }
    }

    private String getTotalGamesKey(Difficulty difficulty) {

        switch (difficulty) {

            case EASY:
                return k(KEY_TOTAL_GAMES_EASY);

            case MEDIUM:
                return k(KEY_TOTAL_GAMES_MEDIUM);

            case HARD:
                return k(KEY_TOTAL_GAMES_HARD);

            default:
                throw new IllegalArgumentException(
                        "Invalid difficulty"
                );
        }
    }

    public static synchronized SharedPref getInstance(
            Context context
    ) {

        if (instance == null) {
            instance = new SharedPref(context);
        }

        return instance;
    }

    // Generic storage methods

    public void putString(String key, String value) {
        preferences.edit().putString(key, value).apply();
    }

    public String getString(String key, String defaultValue) {
        return preferences.getString(key, defaultValue);
    }

    public void putInt(String key, int value) {
        preferences.edit().putInt(key, value).apply();
    }

    public int getInt(String key, int defaultValue) {
        return preferences.getInt(key, defaultValue);
    }

    public void putBoolean(String key, boolean value) {
        preferences.edit().putBoolean(key, value).apply();
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return preferences.getBoolean(key, defaultValue);
    }

    public void putLong(String key, long value) {
        preferences.edit().putLong(key, value).apply();
    }

    public long getLong(String key, long defaultValue) {
        return preferences.getLong(key, defaultValue);
    }

    public void putFloat(String key, float value) {
        preferences.edit().putFloat(key, value).apply();
    }

    public float getFloat(String key, float defaultValue) {
        return preferences.getFloat(key, defaultValue);
    }

    public boolean contains(String key) {
        return preferences.contains(key);
    }

    public void remove(String key) {
        preferences.edit().remove(key).apply();
    }

    // Object storage

    public <T> void putObject(String key, T object) {

        String json = gson.toJson(object);

        putString(key, json);
    }

    public <T> T getObject(
            String key,
            Class<T> classType
    ) {

        String json = getString(key, null);

        if (json == null) {
            return null;
        }

        try {
            return gson.fromJson(json, classType);
        } catch (JsonParseException e) {
            return null;
        }
    }

    public <T> T getObject(
            String key,
            Type type
    ) {

        String json = getString(key, null);

        if (json == null) {
            return null;
        }

        try {
            return gson.fromJson(json, type);
        } catch (JsonParseException e) {
            return null;
        }
    }

    // Player information

    public void setPlayerName(String playerName) {

        if (playerName == null
                || playerName.trim().isEmpty()) {

            playerName = DEFAULT_PLAYER_NAME;
        }

        putString(KEY_PLAYER_NAME, playerName.trim());
    }

    public String getPlayerName() {

        return getString(
                KEY_PLAYER_NAME,
                DEFAULT_PLAYER_NAME
        );
    }

    // Music settings

    public void setMusicEnabled(boolean enabled) {
        putBoolean(KEY_MUSIC, enabled);
    }

    public boolean isMusicEnabled() {
        return getBoolean(KEY_MUSIC, DEFAULT_MUSIC);
    }

    // Sound settings

    public void setSoundEnabled(boolean enabled) {
        putBoolean(KEY_SOUND, enabled);
    }

    public boolean isSoundEnabled() {
        return getBoolean(KEY_SOUND, DEFAULT_SOUND);
    }

    // Vibration settings

    public void setVibrationEnabled(boolean enabled) {
        putBoolean(KEY_VIBRATION, enabled);
    }

    public boolean isVibrationEnabled() {
        return getBoolean(
                KEY_VIBRATION,
                DEFAULT_VIBRATION
        );
    }

    // Theme settings

    public void setTheme(String theme) {

        if (!THEME_LIGHT.equals(theme)
                && !THEME_DARK.equals(theme)
                && !THEME_SYSTEM.equals(theme)) {

            theme = DEFAULT_THEME;
        }

        putString(KEY_THEME, theme);
    }

    public String getTheme() {
        return getString(KEY_THEME, DEFAULT_THEME);
    }

    // First launch

    public boolean isFirstLaunch() {

        return getBoolean(
                KEY_FIRST_LAUNCH,
                DEFAULT_FIRST_LAUNCH
        );
    }

    public void setFirstLaunch(boolean firstLaunch) {
        putBoolean(KEY_FIRST_LAUNCH, firstLaunch);
    }

    // Game history

    public synchronized void saveResult(GameResult result) {

        if (result == null || !result.isCompleted()) {
            return;
        }

        Difficulty difficulty = result.getDifficulty();

        List<GameResult> history = getAllResults();

        List<GameResult> topResults =
                getTopResults(difficulty);

        for (GameResult existing : history) {

            if (result.getId().equals(existing.getId())) {
                return;
            }
        }

        for (GameResult existing : topResults) {

            if (result.getId().equals(existing.getId())) {
                return;
            }
        }

        history.add(0, result);

        while (history.size() > MAX_GAME_HISTORY) {

            history.remove(history.size() - 1);
        }

        topResults.add(result);

        topResults = LeaderboardSorter.getTopResults(
                topResults,
                MAX_LEADERBOARD_RESULTS
        );

        int overallHighScore = Math.max(
                getHighScore(),
                result.getScore()
        );

        int difficultyHighScore = Math.max(
                getHighScore(difficulty),
                result.getScore()
        );

        preferences.edit()
                .putString(
                        k(KEY_GAME_HISTORY),
                        gson.toJson(history)
                )
                .putString(
                        getTopResultsKey(difficulty),
                        gson.toJson(topResults)
                )
                .putInt(
                        k(KEY_HIGH_SCORE),
                        overallHighScore
                )
                .putInt(
                        getHighScoreKey(difficulty),
                        difficultyHighScore
                )
                .putInt(
                        k(KEY_TOTAL_GAMES),
                        getTotalGamesPlayed() + 1
                )
                .putInt(
                        getTotalGamesKey(difficulty),
                        getTotalGamesPlayed(difficulty) + 1
                )
                .putLong(
                        k(KEY_TOTAL_PLAY_TIME),
                        getTotalPlayTime()
                                + result.getElapsedSeconds()
                )
                .apply();
    }

    public List<GameResult> getAllResults() {

        List<GameResult> history = getObject(
                k(KEY_GAME_HISTORY),
                HISTORY_TYPE
        );

        return history != null
                ? history
                : new ArrayList<>();
    }

    public List<GameResult> getResultsByDifficulty(
            Difficulty difficulty
    ) {

        List<GameResult> filteredResults =
                new ArrayList<>();

        for (GameResult result : getAllResults()) {

            if (result.getDifficulty() == difficulty) {
                filteredResults.add(result);
            }
        }

        return filteredResults;
    }

    public GameResult getLatestResult() {

        List<GameResult> history = getAllResults();

        return history.isEmpty()
                ? null
                : history.get(0);
    }

    public int getHistoryCount() {
        return getAllResults().size();
    }

    // High scores

    public int getHighScore() {

        return getInt(
                k(KEY_HIGH_SCORE),
                DEFAULT_HIGH_SCORE
        );
    }

    public int getHighScore(Difficulty difficulty) {

        return getInt(
                getHighScoreKey(difficulty),
                DEFAULT_HIGH_SCORE
        );
    }

    private String getHighScoreKey(
            Difficulty difficulty
    ) {

        switch (difficulty) {

            case EASY:
                return k(KEY_HIGH_SCORE_EASY);

            case MEDIUM:
                return k(KEY_HIGH_SCORE_MEDIUM);

            case HARD:
                return k(KEY_HIGH_SCORE_HARD);

            default:
                throw new IllegalArgumentException(
                        "Invalid difficulty"
                );
        }
    }

    // Lifetime statistics

    public int getTotalGamesPlayed() {

        return getInt(
                k(KEY_TOTAL_GAMES),
                DEFAULT_TOTAL_GAMES
        );
    }

    public long getTotalPlayTime() {

        return getLong(
                k(KEY_TOTAL_PLAY_TIME),
                DEFAULT_TOTAL_PLAY_TIME
        );
    }

    // Reset operations

    public synchronized void clearHistory() {
        remove(k(KEY_GAME_HISTORY));
    }

    public synchronized void resetStatistics() {

        preferences.edit()
                .remove(k(KEY_GAME_HISTORY))
                .remove(k(KEY_HIGH_SCORE))
                .remove(k(KEY_HIGH_SCORE_EASY))
                .remove(k(KEY_HIGH_SCORE_MEDIUM))
                .remove(k(KEY_HIGH_SCORE_HARD))
                .remove(k(KEY_TOTAL_GAMES))
                .remove(k(KEY_TOTAL_PLAY_TIME))
                .remove(k(KEY_TOP_RESULTS_EASY))
                .remove(k(KEY_TOP_RESULTS_MEDIUM))
                .remove(k(KEY_TOP_RESULTS_HARD))
                .remove(k(KEY_TOTAL_GAMES_EASY))
                .remove(k(KEY_TOTAL_GAMES_MEDIUM))
                .remove(k(KEY_TOTAL_GAMES_HARD))
                .apply();
    }

    public void resetSettings() {

        preferences.edit()
                .remove(KEY_MUSIC)
                .remove(KEY_SOUND)
                .remove(KEY_VIBRATION)
                .remove(KEY_THEME)
                .apply();
    }

    public synchronized void clearAll() {
        preferences.edit().clear().apply();
    }
}