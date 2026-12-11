package com.pawflip.memorymatch;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.pawflip.memorymatch.models.Difficulty;
import com.pawflip.memorymatch.models.GameResult;
import com.pawflip.memorymatch.network.SessionManager;
import com.pawflip.memorymatch.network.model.ApiResponse;
import com.pawflip.memorymatch.network.model.AuthData;
import com.pawflip.memorymatch.network.model.GameResultRequest;
import com.pawflip.memorymatch.network.model.LeaderboardData;

import org.junit.Test;

/** Checks that the app's JSON matches the PawFlip API's field names. */
public class ApiContractTest {

    private final Gson gson = new Gson();

    @Test
    public void gameResultRequestUsesApiFieldNames() {

        GameResult result = new GameResult(Difficulty.MEDIUM, 770, 11, 8, 64);

        JsonObject json = gson.toJsonTree(new GameResultRequest(result)).getAsJsonObject();

        assertEquals(result.getId(), json.get("clientResultId").getAsString());
        assertEquals("MEDIUM", json.get("difficulty").getAsString());
        assertEquals(770, json.get("score").getAsInt());
        assertEquals(11, json.get("moves").getAsInt());
        assertEquals(8, json.get("matchedPairs").getAsInt());
        assertEquals(64, json.get("elapsedSeconds").getAsInt());
        assertEquals(result.getPlayedAt(), json.get("playedAt").getAsLong());
        assertEquals(7, json.size());
    }

    @Test
    public void parsesLoginResponse() {

        String body = "{\"success\":true,\"message\":\"Login successful\",\"data\":{"
                + "\"token\":\"abc\",\"tokenType\":\"Bearer\","
                + "\"expiresAt\":\"2026-12-17T18:59:53.804Z\","
                + "\"player\":{\"playerId\":1,\"username\":\"smoke_user\",\"email\":\"s@e.com\"}}}";

        ApiResponse<AuthData> response = gson.fromJson(body,
                new TypeToken<ApiResponse<AuthData>>() {
                }.getType());

        assertTrue(response.isSuccess());
        assertEquals("abc", response.getData().getToken());
        assertEquals(1, response.getData().getPlayer().getPlayerId());
        assertEquals("smoke_user", response.getData().getPlayer().getUsername());
    }

    @Test
    public void parsesLeaderboardResponse() {

        String body = "{\"success\":true,\"message\":\"Leaderboard\",\"data\":{"
                + "\"difficulty\":\"MEDIUM\",\"entries\":[{\"rank\":1,\"playerId\":1,"
                + "\"username\":\"smoke_user\",\"score\":770,\"moves\":11,\"elapsedSeconds\":64,"
                + "\"accuracy\":72.7,\"stars\":3,\"playedAt\":\"2025-12-10T20:53:20Z\"}]}}";

        ApiResponse<LeaderboardData> response = gson.fromJson(body,
                new TypeToken<ApiResponse<LeaderboardData>>() {
                }.getType());

        assertNotNull(response.getData().getEntries());
        assertEquals(1, response.getData().getEntries().size());
        assertEquals(72.7, response.getData().getEntries().get(0).getAccuracy(), 0.001);
    }

    @Test
    public void parsesErrorResponseWithFieldErrors() {

        String body = "{\"success\":false,\"message\":\"Validation failed\","
                + "\"errors\":{\"email\":\"Email must be a valid email address\"}}";

        ApiResponse<?> response = gson.fromJson(body, ApiResponse.class);

        assertEquals("Email must be a valid email address", response.getErrors().get("email"));
    }

    @Test
    public void parsesIsoTimestamps() {

        // 2025-12-10T20:53:20Z == 1765400000000 ms
        assertEquals(1765400000000L, SessionManager.parseIsoMillis("2025-12-10T20:53:20Z"));
        assertEquals(1765400000804L, SessionManager.parseIsoMillis("2025-12-10T20:53:20.804Z"));
        assertEquals(1765400000500L, SessionManager.parseIsoMillis("2025-12-10T20:53:20.5Z"));
        assertEquals(-1L, SessionManager.parseIsoMillis("not a date"));
        assertEquals(-1L, SessionManager.parseIsoMillis(null));
    }
}
