package com.pawflip.memorymatch.network.model;

import com.pawflip.memorymatch.models.GameResult;

/** Body of POST /games. Built from the app's GameResult. */
public class GameResultRequest {

    private final String clientResultId;
    private final String difficulty;
    private final int score;
    private final int moves;
    private final int matchedPairs;
    private final long elapsedSeconds;
    private final long playedAt;

    public GameResultRequest(GameResult result) {
        this.clientResultId = result.getId();
        this.difficulty = result.getDifficulty().name();
        this.score = result.getScore();
        this.moves = result.getMoves();
        this.matchedPairs = result.getMatchedPairs();
        this.elapsedSeconds = result.getElapsedSeconds();
        this.playedAt = result.getPlayedAt();
    }
}
