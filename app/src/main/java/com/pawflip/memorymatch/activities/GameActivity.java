package com.pawflip.memorymatch.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.models.Difficulty;
import com.pawflip.memorymatch.utils.Constants;
import com.pawflip.memorymatch.utils.Helper;

public class GameActivity extends AppCompatActivity {

    private Difficulty difficulty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);

        Helper.setupWindowInsets(this, R.id.main);

        receiveIntentData();
        initializeGame();
    }

    private void receiveIntentData() {

        difficulty = Helper.getSerializableExtra(
                this,
                Constants.EXTRA_DIFFICULTY,
                Difficulty.class,
                Difficulty.EASY
        );
    }

    private void initializeGame() {

        // Temporary testing message
        Helper.showToast(
                this,
                difficulty.name()
                        + " | Cards: "
                        + difficulty.getTotalCards()
        );

        // TODO: Initialize GameEngine
        // TODO: Generate dynamic card grid
        // TODO: Initialize timer and moves
    }
}