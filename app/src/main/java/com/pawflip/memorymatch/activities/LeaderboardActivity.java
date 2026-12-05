package com.pawflip.memorymatch.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.adapters.LeaderboardAdapter;
import com.pawflip.memorymatch.models.Difficulty;
import com.pawflip.memorymatch.models.GameResult;
import com.pawflip.memorymatch.storage.GameHistoryManager;
import com.pawflip.memorymatch.utils.Constants;
import com.pawflip.memorymatch.utils.Helper;

import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {

    private ImageButton btnBack;

    private Button btnEasy;
    private Button btnMedium;
    private Button btnHard;
    private Button btnPlayNow;

    private TextView tvBestScore;
    private TextView tvGamesPlayed;
    private TextView tvTopPerformances;

    private View layoutEmptyState;

    private RecyclerView rvLeaderboard;

    private LeaderboardAdapter leaderboardAdapter;

    private GameHistoryManager historyManager;

    private Difficulty selectedDifficulty = Difficulty.EASY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_leaderboard);

        Helper.setupWindowInsets(this, R.id.leaderboardRoot);

        historyManager = new GameHistoryManager(this);

        restoreDifficulty(savedInstanceState);

        initializeViews();
        setupRecyclerView();
        setupClickListeners();
        updateFilterButtons();
    }

    private void restoreDifficulty(
            Bundle savedInstanceState
    ) {

        if (savedInstanceState == null) {

            selectedDifficulty =
                    Helper.getSerializableExtra(
                            this,
                            Constants.EXTRA_DIFFICULTY,
                            Difficulty.class,
                            Difficulty.EASY
                    );

            return;
        }

        String difficultyName =
                savedInstanceState.getString(
                        Constants.EXTRA_DIFFICULTY,
                        Difficulty.EASY.name()
                );

        try {
            selectedDifficulty = Difficulty.valueOf(difficultyName);
        } catch (IllegalArgumentException e) {
            selectedDifficulty = Difficulty.EASY;
        }
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btn_back);
        btnEasy = findViewById(R.id.btn_filter_easy);
        btnMedium = findViewById(R.id.btn_filter_medium);
        btnHard = findViewById(R.id.btn_filter_hard);
        btnPlayNow = findViewById(R.id.btn_play_now);
        tvBestScore = findViewById(R.id.tv_best_score);
        tvGamesPlayed = findViewById(R.id.tv_games_played);
        tvTopPerformances = findViewById(R.id.tv_top_performances);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        rvLeaderboard = findViewById(R.id.rv_leaderboard);
    }

    private void setupRecyclerView() {

        leaderboardAdapter = new LeaderboardAdapter();

        rvLeaderboard.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvLeaderboard.setNestedScrollingEnabled(false);

        rvLeaderboard.setHasFixedSize(false);

        rvLeaderboard.setAdapter(leaderboardAdapter);
    }

    private void setupClickListeners() {

        btnBack.setOnClickListener(v -> Helper.goBack(this));

        btnEasy.setOnClickListener(v -> selectDifficulty(Difficulty.EASY));
        btnMedium.setOnClickListener(v -> selectDifficulty(Difficulty.MEDIUM));
        btnHard.setOnClickListener(v -> selectDifficulty(Difficulty.HARD));

        btnPlayNow.setOnClickListener(v ->
                Helper.goTo(this, LevelSelectionActivity.class)
        );
    }

    private void selectDifficulty(Difficulty difficulty) {

        selectedDifficulty = difficulty;

        updateFilterButtons();

        loadLeaderboard();
    }

    private void updateFilterButtons() {

        updateFilterButton(
                btnEasy,
                selectedDifficulty == Difficulty.EASY,
                R.drawable.bg_level_easy
        );

        updateFilterButton(
                btnMedium,
                selectedDifficulty == Difficulty.MEDIUM,
                R.drawable.bg_level_medium
        );

        updateFilterButton(
                btnHard,
                selectedDifficulty == Difficulty.HARD,
                R.drawable.bg_level_hard
        );
    }

    private void updateFilterButton(
            Button button,
            boolean selected,
            int unselectedBackground
    ) {

        button.setSelected(selected);

        button.setBackgroundResource(
                selected
                        ? R.drawable.bg_filter_selected
                        : unselectedBackground
        );

        button.setTextColor(
                ContextCompat.getColor(
                        this,
                        selected
                                ? R.color.white
                                : R.color.paw_heading
                )
        );
    }

    private void loadLeaderboard() {

        List<GameResult> results = historyManager.getLeaderboard(selectedDifficulty);

        updateStatistics();

        leaderboardAdapter.submitResults(results);

        updateEmptyState(results.isEmpty());
    }

    private void updateStatistics() {

        int highScore = historyManager.getHighScore(
                selectedDifficulty
        );

        int gamesPlayed =
                historyManager.getTotalGamesPlayed(
                        selectedDifficulty
                );

        tvBestScore.setText(
                String.valueOf(highScore)
        );

        tvGamesPlayed.setText(
                String.valueOf(gamesPlayed)
        );
    }

    private void updateEmptyState(boolean empty) {

        if (empty) {

            Helper.show(layoutEmptyState);

            Helper.hide(
                    rvLeaderboard,
                    tvTopPerformances
            );

        } else {

            Helper.hide(layoutEmptyState);

            Helper.show(
                    rvLeaderboard,
                    tvTopPerformances
            );
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        loadLeaderboard();
    }

    @Override
    protected void onSaveInstanceState(
            Bundle outState
    ) {

        outState.putString(
                Constants.EXTRA_DIFFICULTY,
                selectedDifficulty.name()
        );

        super.onSaveInstanceState(outState);
    }
}