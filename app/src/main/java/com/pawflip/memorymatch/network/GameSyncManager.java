package com.pawflip.memorymatch.network;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.pawflip.memorymatch.models.GameResult;
import com.pawflip.memorymatch.network.model.GameResultData;
import com.pawflip.memorymatch.network.model.GameResultRequest;
import com.pawflip.memorymatch.utils.Constants;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Uploads completed games to the server.
 *
 * Every game is first added to a persistent queue, then uploaded one at a time.
 * If the phone is offline or the server is down, the games stay queued and are
 * retried on the next app start, login or finished game. Each upload carries the
 * game's UUID, so the server never stores the same game twice.
 *
 * All methods must be called on the main thread.
 */
public final class GameSyncManager {

    public interface SyncListener {
        /**
         * @param uploaded       games uploaded during this sync
         * @param remaining      games still waiting for the current player
         * @param stoppedOffline true if the sync stopped because the server was unreachable
         */
        void onSyncFinished(int uploaded, int remaining, boolean stoppedOffline);
    }

    /** A queued game and the account it belongs to. */
    private static final class PendingGame {
        int playerId;
        GameResult result;

        PendingGame(int playerId, GameResult result) {
            this.playerId = playerId;
            this.result = result;
        }
    }

    private static final String PREF_NAME = "pawflip_sync";
    private static final String KEY_PENDING = "pending_games";
    private static final int MAX_PENDING = 200;

    private static final Type PENDING_TYPE =
            new TypeToken<List<PendingGame>>() {
            }.getType();

    private static GameSyncManager instance;

    private final Context appContext;
    private final SharedPreferences preferences;
    private final SessionManager sessionManager;
    private final Gson gson = new Gson();
    private final List<SyncListener> listeners = new ArrayList<>();

    private boolean syncing;
    private int uploadedThisRun;

    private GameSyncManager(Context context) {
        appContext = context.getApplicationContext();
        preferences = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sessionManager = SessionManager.getInstance(appContext);
    }

    public static synchronized GameSyncManager getInstance(Context context) {

        if (instance == null) {
            instance = new GameSyncManager(context);
        }

        return instance;
    }

    /** Queues a completed game for the logged-in player. Does nothing for guests. */
    public void enqueue(GameResult result) {

        int playerId = sessionManager.getPlayerId();

        if (playerId < 0 || result == null || !result.isCompleted()) {
            return;
        }

        List<PendingGame> pending = loadPending();

        for (PendingGame game : pending) {
            if (game.playerId == playerId && game.result.getId().equals(result.getId())) {
                return;
            }
        }

        pending.add(new PendingGame(playerId, result));

        while (pending.size() > MAX_PENDING) {
            pending.remove(0);
        }

        savePending(pending);
    }

    /** Number of games waiting to be uploaded for the logged-in player. */
    public int getPendingCount() {

        int playerId = sessionManager.getPlayerId();
        int count = 0;

        for (PendingGame game : loadPending()) {
            if (game.playerId == playerId) {
                count++;
            }
        }

        return count;
    }

    /** Drops queued games for the logged-in player (used by "Reset statistics"). */
    public void clearPendingForCurrentPlayer() {

        int playerId = sessionManager.getPlayerId();
        List<PendingGame> pending = loadPending();
        Iterator<PendingGame> iterator = pending.iterator();

        while (iterator.hasNext()) {
            if (iterator.next().playerId == playerId) {
                iterator.remove();
            }
        }

        savePending(pending);
    }

    /** Uploads queued games for the logged-in player. Safe to call at any time. */
    public void syncPending(@Nullable SyncListener listener) {

        if (listener != null) {
            listeners.add(listener);
        }

        if (syncing) {
            return;
        }

        if (!sessionManager.isLoggedIn()) {
            finish(false);
            return;
        }

        syncing = true;
        uploadedThisRun = 0;

        uploadNext();
    }

    private void uploadNext() {

        int playerId = sessionManager.getPlayerId();

        if (playerId < 0) {
            finish(false);
            return;
        }

        PendingGame next = null;

        for (PendingGame game : loadPending()) {
            if (game.playerId == playerId) {
                next = game;
                break;
            }
        }

        if (next == null) {
            finish(false);
            return;
        }

        final String resultId = next.result.getId();

        ApiClient.getApi(appContext)
                .submitGame(new GameResultRequest(next.result))
                .enqueue(new ApiCallback<GameResultData>(appContext) {

                    @Override
                    public void onSuccess(@Nullable GameResultData data, @Nullable String message) {
                        remove(playerId, resultId);
                        uploadedThisRun++;
                        uploadNext();
                    }

                    @Override
                    public void onError(@NonNull ApiError error) {

                        if (error.isClientError()) {
                            // The server rejected this game; retrying will never succeed
                            Log.w(Constants.TAG_NETWORK,
                                    "Dropping rejected game " + resultId + ": " + error.getMessage());
                            remove(playerId, resultId);
                            uploadNext();
                            return;
                        }

                        // Offline, server error or logged out: keep the queue and stop
                        finish(error.isNetworkError() || error.getStatusCode() >= 500);
                    }
                });
    }

    private void finish(boolean stoppedOffline) {

        syncing = false;

        int uploaded = uploadedThisRun;
        int remaining = getPendingCount();

        List<SyncListener> toNotify = new ArrayList<>(listeners);
        listeners.clear();

        for (SyncListener listener : toNotify) {
            listener.onSyncFinished(uploaded, remaining, stoppedOffline);
        }
    }

    private void remove(int playerId, String resultId) {

        List<PendingGame> pending = loadPending();
        Iterator<PendingGame> iterator = pending.iterator();

        while (iterator.hasNext()) {
            PendingGame game = iterator.next();
            if (game.playerId == playerId && game.result.getId().equals(resultId)) {
                iterator.remove();
            }
        }

        savePending(pending);
    }

    private List<PendingGame> loadPending() {

        String json = preferences.getString(KEY_PENDING, null);

        if (json == null) {
            return new ArrayList<>();
        }

        try {
            List<PendingGame> pending = gson.fromJson(json, PENDING_TYPE);
            List<PendingGame> valid = new ArrayList<>();

            if (pending != null) {
                for (PendingGame game : pending) {
                    if (game != null && game.result != null && game.result.getId() != null
                            && game.result.getDifficulty() != null) {
                        valid.add(game);
                    }
                }
            }

            return valid;

        } catch (JsonParseException e) {
            return new ArrayList<>();
        }
    }

    private void savePending(List<PendingGame> pending) {
        preferences.edit().putString(KEY_PENDING, gson.toJson(pending)).apply();
    }
}
