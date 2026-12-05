package com.pawflip.memorymatch.game;

import com.pawflip.memorymatch.models.Difficulty;
import com.pawflip.memorymatch.models.MemoryCard;
import com.pawflip.memorymatch.utils.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// The main class responsible for
// generating pairs, shuffling, selecting cards,
// checking matches, counting moves,
// calculating scores and detecting game completion.
public class GameEngine {

    public enum FlipResult {
        INVALID,
        FIRST_CARD,
        MATCH,
        MISMATCH,
        GAME_COMPLETED
    }

    private final Difficulty difficulty;
    private final List<MemoryCard> cards = new ArrayList<>();

    private int firstCardIndex;
    private int secondCardIndex;

    private int moves;
    private int score;
    private int matchedPairs;

    private boolean boardLocked;

    public GameEngine(Difficulty difficulty) {

        if (difficulty == null) {
            throw new IllegalArgumentException(
                    "Difficulty cannot be null"
            );
        }

        this.difficulty = difficulty;

        startNewGame();
    }

    public void startNewGame() {

        cards.clear();

        moves = Constants.INITIAL_MOVES;
        score = Constants.INITIAL_SCORE;
        matchedPairs = 0;

        firstCardIndex = -1;
        secondCardIndex = -1;
        boardLocked = false;

        generateCards();
        CardShuffler.shuffle(cards);
    }

    private void generateCards() {

        int cardId = 0;

        for (int pairId = 0;
             pairId < difficulty.getTotalPairs();
             pairId++) {

            for (int i = 0;
                 i < Constants.CARDS_PER_PAIR;
                 i++) {

                cards.add(new MemoryCard(cardId++, pairId));
            }
        }
    }

    public FlipResult flipCard(int position) {

        if (boardLocked || isGameCompleted()) {
            return FlipResult.INVALID;
        }

        if (position < 0 || position >= cards.size()) {
            return FlipResult.INVALID;
        }

        MemoryCard selectedCard = cards.get(position);

        if (!selectedCard.canFlip()) {
            return FlipResult.INVALID;
        }

        selectedCard.flip();

        if (firstCardIndex == -1) {

            firstCardIndex = position;

            return FlipResult.FIRST_CARD;
        }

        secondCardIndex = position;
        moves++;

        return checkMatch();
    }

    private FlipResult checkMatch() {

        MemoryCard firstCard = cards.get(firstCardIndex);
        MemoryCard secondCard = cards.get(secondCardIndex);

        if (firstCard.matches(secondCard)) {

            firstCard.markMatched();
            secondCard.markMatched();

            matchedPairs++;

            score += Constants.POINTS_PER_MATCH;

            resetSelection();

            if (isGameCompleted()) {
                return FlipResult.GAME_COMPLETED;
            }

            return FlipResult.MATCH;
        }

        boardLocked = true;

        score = Math.max(
                0,
                score - Constants.MISMATCH_PENALTY
        );

        return FlipResult.MISMATCH;
    }

    public void hideUnmatchedCards() {

        if (!boardLocked
                || firstCardIndex == -1
                || secondCardIndex == -1) {
            return;
        }

        cards.get(firstCardIndex).hide();
        cards.get(secondCardIndex).hide();

        resetSelection();
    }

    private void resetSelection() {

        firstCardIndex = -1;
        secondCardIndex = -1;
        boardLocked = false;
    }

    public boolean isGameCompleted() {
        return matchedPairs == difficulty.getTotalPairs();
    }

    public boolean isBoardLocked() {
        return boardLocked;
    }

    public List<MemoryCard> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public MemoryCard getCard(int position) {
        return cards.get(position);
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public int getMoves() {
        return moves;
    }

    public int getScore() {
        return score;
    }

    public int getMatchedPairs() {
        return matchedPairs;
    }

    public int getTotalPairs() {
        return difficulty.getTotalPairs();
    }

    public int getFirstCardIndex() {
        return firstCardIndex;
    }

    public int getSecondCardIndex() {
        return secondCardIndex;
    }

    public int getTotalCards() {
        return cards.size();
    }
}