package com.pawflip.memorymatch.utils;

public final class Constants {

    private Constants() {
    }

    // Intent extra keys
    private static final String PREFIX = "com.pawflip.memorymatch.";

    public static final String EXTRA_DIFFICULTY = PREFIX + "DIFFICULTY";
    public static final String EXTRA_GAME_RESULT = PREFIX + "GAME_RESULT";
    public static final String EXTRA_SCORE = PREFIX + "SCORE";
    public static final String EXTRA_MOVES = PREFIX + "MOVES";
    public static final String EXTRA_TIME = PREFIX + "TIME";
    public static final String EXTRA_PLAYER_NAME = PREFIX + "PLAYER_NAME";
    public static final String EXTRA_IS_WIN = PREFIX + "IS_WIN";

    // Shared preferences
    public static final String PREF_NAME = "pawflip_preferences";
    public static final String PREF_MUSIC = "music_enabled";
    public static final String PREF_SOUND = "sound_enabled";
    public static final String PREF_VIBRATION = "vibration_enabled";
    public static final String PREF_THEME = "app_theme";
    public static final String PREF_HIGH_SCORE = "high_score";
    public static final String PREF_PLAYER_NAME = "player_name";

    // Default settings
    public static final boolean DEFAULT_MUSIC = true;
    public static final boolean DEFAULT_SOUND = true;
    public static final boolean DEFAULT_VIBRATION = true;

    public static final String DEFAULT_PLAYER_NAME = "Guest";
    public static final String DEFAULT_THEME = "light";
    public static final int DEFAULT_HIGH_SCORE = 0;

    // Game configuration
    public static final long CARD_FLIP_DELAY = 800L;
    public static final long TIMER_INTERVAL = 1000L;
    public static final long CARD_ANIMATION_DURATION = 200L;

    public static final int INITIAL_SCORE = 0;
    public static final int INITIAL_MOVES = 0;
    public static final long INITIAL_TIME = 0L;
    public static final int CARDS_PER_PAIR = 2;

    public static final int POINTS_PER_MATCH = 100;
    public static final int MISMATCH_PENALTY = 10;

    // Logging tags
    public static final String TAG_APP = "PawFlip";
    public static final String TAG_GAME = "PawFlip_Game";
    public static final String TAG_NETWORK = "PawFlip_Network";
    public static final String TAG_DATABASE = "PawFlip_Database";


}