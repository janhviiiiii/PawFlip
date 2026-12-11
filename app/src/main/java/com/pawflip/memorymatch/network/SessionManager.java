package com.pawflip.memorymatch.network;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.pawflip.memorymatch.network.model.AuthData;
import com.pawflip.memorymatch.network.model.PlayerData;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

/**
 * Stores the logged-in player's session in its own preferences file
 * (excluded from backups, see res/xml/backup_rules.xml).
 */
public final class SessionManager {

    private static final String PREF_NAME = "pawflip_session";

    private static final String KEY_TOKEN = "token";
    private static final String KEY_EXPIRES_AT = "expires_at";
    private static final String KEY_PLAYER_ID = "player_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_GUEST_CHOSEN = "guest_chosen";

    private static final long DEFAULT_VALIDITY_MILLIS = TimeUnit.DAYS.toMillis(7);

    private static volatile SessionManager instance;

    private final SharedPreferences preferences;

    private SessionManager(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static SessionManager getInstance(Context context) {

        if (instance == null) {
            synchronized (SessionManager.class) {
                if (instance == null) {
                    instance = new SessionManager(context);
                }
            }
        }

        return instance;
    }

    public void saveLogin(AuthData auth) {

        PlayerData player = auth.getPlayer();

        long expiresAt = parseIsoMillis(auth.getExpiresAt());

        if (expiresAt <= 0) {
            expiresAt = System.currentTimeMillis() + DEFAULT_VALIDITY_MILLIS;
        }

        preferences.edit()
                .putString(KEY_TOKEN, auth.getToken())
                .putLong(KEY_EXPIRES_AT, expiresAt)
                .putInt(KEY_PLAYER_ID, player.getPlayerId())
                .putString(KEY_USERNAME, player.getUsername())
                .putString(KEY_EMAIL, player.getEmail())
                .putBoolean(KEY_GUEST_CHOSEN, false)
                .apply();
    }

    public void updatePlayer(PlayerData player) {

        preferences.edit()
                .putString(KEY_USERNAME, player.getUsername())
                .putString(KEY_EMAIL, player.getEmail())
                .apply();
    }

    /** Logs out locally. The player keeps using the app as a guest. */
    public void clearSession() {

        preferences.edit()
                .remove(KEY_TOKEN)
                .remove(KEY_EXPIRES_AT)
                .remove(KEY_PLAYER_ID)
                .remove(KEY_USERNAME)
                .remove(KEY_EMAIL)
                .putBoolean(KEY_GUEST_CHOSEN, true)
                .apply();
    }

    public boolean isLoggedIn() {

        return preferences.getString(KEY_TOKEN, null) != null
                && preferences.getLong(KEY_EXPIRES_AT, 0L) > System.currentTimeMillis();
    }

    /** True once the player has logged in or chosen "Continue as Guest". */
    public boolean hasChosenPlayMode() {
        return isLoggedIn() || preferences.getBoolean(KEY_GUEST_CHOSEN, false);
    }

    public void continueAsGuest() {
        preferences.edit().putBoolean(KEY_GUEST_CHOSEN, true).apply();
    }

    @Nullable
    public String getToken() {
        return isLoggedIn() ? preferences.getString(KEY_TOKEN, null) : null;
    }

    /** -1 when not logged in. */
    public int getPlayerId() {
        return isLoggedIn() ? preferences.getInt(KEY_PLAYER_ID, -1) : -1;
    }

    @Nullable
    public String getUsername() {
        return isLoggedIn() ? preferences.getString(KEY_USERNAME, null) : null;
    }

    @Nullable
    public String getEmail() {
        return isLoggedIn() ? preferences.getString(KEY_EMAIL, null) : null;
    }

    /**
     * Parses the API's ISO-8601 UTC timestamps (e.g. 2026-12-17T18:59:53.804Z).
     * java.time is not available on API 24-25, so SimpleDateFormat is used.
     * Returns -1 if the value cannot be parsed.
     */
    public static long parseIsoMillis(@Nullable String value) {

        if (value == null || value.length() < 19) {
            return -1L;
        }

        try {
            SimpleDateFormat format =
                    new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            format.setTimeZone(TimeZone.getTimeZone("UTC"));

            Date date = format.parse(value.substring(0, 19));

            if (date == null) {
                return -1L;
            }

            long millis = date.getTime();

            // Optional fraction of a second: ".804Z"
            if (value.length() > 20 && value.charAt(19) == '.') {

                StringBuilder digits = new StringBuilder();

                for (int i = 20; i < value.length() && Character.isDigit(value.charAt(i)); i++) {
                    digits.append(value.charAt(i));
                }

                while (digits.length() < 3) {
                    digits.append('0');
                }

                millis += Long.parseLong(digits.substring(0, 3));
            }

            return millis;

        } catch (ParseException | NumberFormatException e) {
            return -1L;
        }
    }
}
