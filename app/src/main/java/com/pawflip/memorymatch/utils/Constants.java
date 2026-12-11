package com.pawflip.memorymatch.utils;

public final class Constants {

    private Constants() {
    }

    // Intent extra keys

    private static final String PREFIX =
            "com.pawflip.memorymatch.";

    public static final String EXTRA_DIFFICULTY = PREFIX + "DIFFICULTY";
    public static final String EXTRA_GAME_RESULT = PREFIX + "GAME_RESULT";
    public static final String EXTRA_SCORE = PREFIX + "SCORE";
    public static final String EXTRA_MOVES = PREFIX + "MOVES";
    public static final String EXTRA_TIME = PREFIX + "TIME";
    public static final String EXTRA_PLAYER_NAME = PREFIX + "PLAYER_NAME";
    public static final String EXTRA_IS_WIN = PREFIX + "IS_WIN";
    public static final String EXTRA_OPENED_FROM_SPLASH = PREFIX + "OPENED_FROM_SPLASH";

    // Online leaderboard
    public static final int GLOBAL_LEADERBOARD_LIMIT = 10;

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

    // Settings
    public static final long VIBRATION_FLIP = 20L;

    public static final long VIBRATION_MATCH = 50L;

    public static final long VIBRATION_MISMATCH = 100L;

    public static final long VIBRATION_PREVIEW = 40L;

    public static final float BACKGROUND_MUSIC_VOLUME = 0.25f;

    public static final float SOUND_EFFECT_VOLUME = 1.0f;
    public static final long SPLASH_DURATION = 1800L;

    public static final long SPLASH_LOGO_ANIMATION_DURATION = 700L;

    public static final long SPLASH_TEXT_ANIMATION_DURATION = 600L;

    public static final long SPLASH_TEXT_ANIMATION_DELAY = 250L;
}