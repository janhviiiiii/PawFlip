package com.pawflip.memorymatch.network.model;

import java.util.List;

public class LeaderboardData {

    private String difficulty;
    private List<LeaderboardEntryData> entries;

    public String getDifficulty() {
        return difficulty;
    }

    public List<LeaderboardEntryData> getEntries() {
        return entries;
    }
}
