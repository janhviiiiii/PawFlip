package com.pawflip.memorymatch.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.models.Difficulty;
import com.pawflip.memorymatch.utils.Constants;
import com.pawflip.memorymatch.utils.Helper;

public class LevelSelectionActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private View cardEasy;
    private View cardMedium;
    private View cardHard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_level_selection);

        Helper.setupWindowInsets(this, R.id.levelSelectionRoot);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {

        btnBack = findViewById(R.id.btn_back);
        cardEasy = findViewById(R.id.card_easy);
        cardMedium = findViewById(R.id.card_medium);
        cardHard = findViewById(R.id.card_hard);
    }

    private void setupClickListeners() {

        btnBack.setOnClickListener(v ->
                Helper.goBack(this));

        cardEasy.setOnClickListener(v ->
                selectDifficulty(Difficulty.EASY));

        cardMedium.setOnClickListener(v ->
                selectDifficulty(Difficulty.MEDIUM));

        cardHard.setOnClickListener(v ->
                selectDifficulty(Difficulty.HARD));
    }

    private void selectDifficulty(Difficulty difficulty) {

        Helper.goTo(
                this,
                GameActivity.class,
                Constants.EXTRA_DIFFICULTY,
                difficulty
        );
    }
}