package com.pawflip.memorymatch.game;

import java.util.List;
import java.util.Random;

// Implementing the Fisher–Yates algorithm
// manually instead of using Collections.shuffle()
public final class CardShuffler {

    private CardShuffler() {
    }

    public static <T> void shuffle(List<T> items) {

        Random random = new Random();

        for (int i = items.size() - 1; i > 0; i--) {

            int j = random.nextInt(i + 1);

            T temp = items.get(i);
            items.set(i, items.get(j));
            items.set(j, temp);
        }
    }
}