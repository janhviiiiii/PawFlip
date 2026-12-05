package com.pawflip.memorymatch.utils;

import androidx.annotation.DrawableRes;

import com.pawflip.memorymatch.R;

// This class connects the pure Java card model
// with Android drawable resources
public final class CardAssets {

    private CardAssets() {
    }

    private static final int[] CARD_FACES = {
            R.drawable.ic_card_cat,
            R.drawable.ic_card_dog,
            R.drawable.ic_card_rabbit,
            R.drawable.ic_card_bear,
            R.drawable.ic_card_fox,
            R.drawable.ic_card_panda,
            R.drawable.ic_card_koala,
            R.drawable.ic_card_pig,
            R.drawable.ic_card_mouse,
            R.drawable.ic_card_lion
    };

    @DrawableRes
    public static int getCardFace(int pairId) {

        if (pairId < 0 || pairId >= CARD_FACES.length) {
            throw new IllegalArgumentException(
                    "Invalid pair ID: " + pairId
            );
        }

        return CARD_FACES[pairId];
    }

    @DrawableRes
    public static int getCardBack() {
        return R.drawable.ic_card_paw;
    }

    public static int getAvailableFaces() {
        return CARD_FACES.length;
    }
}