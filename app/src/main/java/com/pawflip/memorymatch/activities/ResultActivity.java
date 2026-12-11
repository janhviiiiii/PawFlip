package com.pawflip.memorymatch.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.models.GameResult;
import com.pawflip.memorymatch.network.GameSyncManager;
import com.pawflip.memorymatch.network.SessionManager;
import com.pawflip.memorymatch.utils.Constants;
import com.pawflip.memorymatch.utils.Helper;
import com.pawflip.memorymatch.utils.SharedPref;

public class ResultActivity extends AppCompatActivity {

    private TextView tvDifficulty;
    private TextView tvScore;
    private TextView tvTime;
    private TextView tvMoves;
    private TextView tvPairs;
    private TextView tvAccuracy;
    private TextView tvRatingMessage;

    private TextView starOne;
    private TextView starTwo;
    private TextView starThree;

    private View starContainer;

    private Button btnPlayAgain;
    private Button btnSelectLevel;
    private Button btnHome;

    private GameResult gameResult;
    private SharedPref sharedPref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_result);

        Helper.setupWindowInsets(this, R.id.resultRoot);

        sharedPref = SharedPref.getInstance(this);

        receiveIntentData();

        if (gameResult == null || !gameResult.isCompleted()) {

            Helper.showToast(
                    this,
                    R.string.result_unavailable
            );

            Helper.goBack(this);
            return;
        }

        initializeViews();
        setupClickListeners();
        displayResult();
        saveGameResult();

        // Upload only once, not again after a screen rotation
        if (savedInstanceState == null) {
            uploadGameResult();
        }
    }

    private void receiveIntentData() {

        gameResult = Helper.getSerializableExtra(
                this,
                Constants.EXTRA_GAME_RESULT,
                GameResult.class
        );
    }

    private void initializeViews() {

        tvDifficulty = findViewById(R.id.tv_result_difficulty);
        tvScore = findViewById(R.id.tv_result_score);
        tvTime = findViewById(R.id.tv_result_time);
        tvMoves = findViewById(R.id.tv_result_moves);
        tvPairs = findViewById(R.id.tv_result_pairs);
        tvAccuracy = findViewById(R.id.tv_result_accuracy);
        tvRatingMessage = findViewById(R.id.tv_rating_message);

        starContainer = findViewById(R.id.star_container);

        starOne = findViewById(R.id.star_one);
        starTwo = findViewById(R.id.star_two);
        starThree = findViewById(R.id.star_three);

        btnPlayAgain = findViewById(R.id.btn_play_again);
        btnSelectLevel = findViewById(R.id.btn_select_level);
        btnHome = findViewById(R.id.btn_home);
    }

    private void setupClickListeners() {

        btnPlayAgain.setOnClickListener(v -> playAgain());

        btnSelectLevel.setOnClickListener(v -> openLevelSelection());

        btnHome.setOnClickListener(v -> openHome());

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {
                        openLevelSelection();
                    }
                }
        );
    }

    private void displayResult() {

        displayDifficulty();

        tvScore.setText(
                String.valueOf(gameResult.getScore())
        );

        tvTime.setText(
                Helper.formatTime(
                        gameResult.getElapsedSeconds()
                )
        );

        tvMoves.setText(
                String.valueOf(gameResult.getMoves())
        );

        tvPairs.setText(
                getString(
                        R.string.pairs_count,
                        gameResult.getMatchedPairs(),
                        gameResult.getTotalPairs()
                )
        );

        tvAccuracy.setText(
                getString(
                        R.string.accuracy_value,
                        gameResult.getAccuracy()
                )
        );

        displayStars();
    }

    private void displayDifficulty() {

        int levelName;
        int background;
        int textColor;

        switch (gameResult.getDifficulty()) {

            case MEDIUM:

                levelName = R.string.level_medium;
                background = R.drawable.bg_level_medium;
                textColor = R.color.medium_icon;
                break;

            case HARD:

                levelName = R.string.level_hard;
                background = R.drawable.bg_level_hard;
                textColor = R.color.hard_icon;
                break;

            case EASY:
            default:

                levelName = R.string.level_easy;
                background = R.drawable.bg_level_easy;
                textColor = R.color.easy_icon;
                break;
        }

        tvDifficulty.setText(
                getString(
                        R.string.level_completed,
                        getString(levelName)
                )
        );

        tvDifficulty.setBackgroundResource(background);

        tvDifficulty.setTextColor(
                ContextCompat.getColor(this, textColor)
        );
    }

    private void displayStars() {

        int stars = gameResult.getStars();

        updateStar(starOne, stars >= 1);
        updateStar(starTwo, stars >= 2);
        updateStar(starThree, stars >= 3);

        starContainer.setContentDescription(
                getString(
                        R.string.star_rating,
                        stars
                )
        );

        displayRatingMessage(stars);
    }

    private void updateStar(TextView star, boolean active) {

        star.setText(
                active
                        ? R.string.star_filled
                        : R.string.star_empty
        );

        star.setTextColor(
                ContextCompat.getColor(
                        this,
                        active
                                ? R.color.star_active
                                : R.color.star_inactive
                )
        );
    }

    private void displayRatingMessage(int stars) {

        switch (stars) {

            case 3:

                tvRatingMessage.setText(
                        R.string.rating_excellent
                );
                break;

            case 2:

                tvRatingMessage.setText(
                        R.string.rating_good
                );
                break;

            default:

                tvRatingMessage.setText(
                        R.string.rating_practice
                );
                break;
        }
    }

    private void saveGameResult() {

        sharedPref.saveResult(gameResult);
    }

    private void uploadGameResult() {

        if (!SessionManager.getInstance(this).isLoggedIn()) {
            return;
        }

        GameSyncManager syncManager = GameSyncManager.getInstance(this);

        syncManager.enqueue(gameResult);

        Context appContext = getApplicationContext();

        syncManager.syncPending((uploaded, remaining, stoppedOffline) -> {

            if (stoppedOffline && remaining > 0) {
                Helper.showLongToast(
                        appContext,
                        appContext.getString(R.string.score_upload_pending)
                );
            } else if (uploaded > 0) {
                Helper.showToast(appContext, R.string.score_uploaded);
            }
        });
    }

    private void playAgain() {

        Helper.goTo(
                this,
                GameActivity.class,
                Constants.EXTRA_DIFFICULTY,
                gameResult.getDifficulty(),
                0,
                true
        );
    }

    private void openLevelSelection() {

        Helper.goTo(
                this,
                LevelSelectionActivity.class,
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP,
                true
        );
    }

    private void openHome() {

        Helper.goToAndClearTask(this, MainActivity.class);
    }
}