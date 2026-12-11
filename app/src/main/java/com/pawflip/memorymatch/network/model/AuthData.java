package com.pawflip.memorymatch.network.model;

/** Data returned by POST /auth/login. */
public class AuthData {

    private String token;
    private String tokenType;
    private String expiresAt;
    private PlayerData player;

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    /** ISO-8601 UTC timestamp, e.g. 2026-12-17T18:59:53.804Z */
    public String getExpiresAt() {
        return expiresAt;
    }

    public PlayerData getPlayer() {
        return player;
    }
}
