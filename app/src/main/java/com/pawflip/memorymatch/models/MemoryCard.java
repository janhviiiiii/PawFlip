package com.pawflip.memorymatch.models;

public class MemoryCard {

    private final int id;
    private final int pairId;

    private boolean flipped;
    private boolean matched;

    public MemoryCard(int id, int pairId) {
        this.id = id;
        this.pairId = pairId;
        this.flipped = false;
        this.matched = false;
    }

    public int getId() {
        return id;
    }

    public int getPairId() {
        return pairId;
    }

    public boolean isFlipped() {
        return flipped;
    }

    public boolean isMatched() {
        return matched;
    }

    public void flip() {
        if (!matched) {
            flipped = true;
        }
    }

    public void hide() {
        if (!matched) {
            flipped = false;
        }
    }

    public void markMatched() {
        matched = true;
        flipped = true;
    }

    public boolean canFlip() {
        return !flipped && !matched;
    }

    public boolean matches(MemoryCard other) {
        return other != null
                && id != other.id
                && pairId == other.pairId;
    }
}