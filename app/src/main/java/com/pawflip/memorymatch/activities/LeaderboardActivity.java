package com.pawflip.memorymatch.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.adapters.LeaderboardAdapter;
import com.pawflip.memorymatch.adapters.LeaderboardItem;
import com.pawflip.memorymatch.models.Difficulty;
import com.pawflip.memorymatch.models.GameResult;
import com.pawflip.memorymatch.network.ApiCallback;
import com.pawflip.memorymatch.network.ApiClient;
import com.pawflip.memorymatch.network.ApiError;
import com.pawflip.memorymatch.network.LocalNetworkPermission;
import com.pawflip.memorymatch.network.SessionManager;
import com.pawflip.memorymatch.network.model.ApiResponse;
import com.pawflip.memorymatch.network.model.LeaderboardData;
import com.pawflip.memorymatch.network.model.LeaderboardEntryData;
import com.pawflip.memorymatch.storage.GameHistoryManager;
import com.pawflip.memorymatch.utils.Constants;
import com.pawflip.memorymatch.utils.Helper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;

/**
 * Shows either the player's own top games on this device ("My Scores")
 * or the online leaderboard from the PawFlip API ("Global").
 */
public class LeaderboardActivity extends AppCompatActivity {

    private static final String STATE_GLOBAL_MODE = "global_mode";

    private ImageButton btnBack;

    private Button btnModeMine;
    private Button btnModeGlobal;
    private Button btnEasy;
    private Button btnMedium;
    private Button btnHard;
    private Button btnPlayNow;

    private TextView tvBoardTitle;
    private TextView tvBoardSubtitle;
    private TextView tvBoardFooter;
    private TextView tvBestScore;
    private TextView tvGamesPlayed;
    private TextView tvTopPerformances;
    private TextView tvEmptyTitle;
    private TextView tvEmptyMessage;

    private View layoutStats;
    private View layoutEmptyState;
    private ProgressBar progressLeaderboard;

    private RecyclerView rvLeaderboard;

    private LeaderboardAdapter leaderboardAdapter;

    private GameHistoryManager historyManager;

    private Difficulty selectedDifficulty = Difficulty.EASY;

    private boolean globalMode;
    /** True when the empty-state button should retry instead of opening the game. */
    private boolean showingError;

    private Call<ApiResponse<LeaderboardData>> globalCall;

    /** Android 17+: ask to reach the local server, then load (or explain why not). */
    private final ActivityResultLauncher<String> localNetworkPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (globalMode) {
                    loadLeaderboard();
                }
            });

    private boolean localNetworkPermissionAsked;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_leaderboard);

        Helper.setupWindowInsets(this, R.id.leaderboardRoot);

        historyManager = new GameHistoryManager(this);

        restoreState(savedInstanceState);

        initializeViews();
        setupRecyclerView();
        setupClickListeners();
        updateFilterButtons();
    }

    private void restoreState(Bundle savedInstanceState) {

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

        globalMode = savedInstanceState.getBoolean(STATE_GLOBAL_MODE, false);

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
        btnModeMine = findViewById(R.id.btn_mode_mine);
        btnModeGlobal = findViewById(R.id.btn_mode_global);
        btnEasy = findViewById(R.id.btn_filter_easy);
        btnMedium = findViewById(R.id.btn_filter_medium);
        btnHard = findViewById(R.id.btn_filter_hard);
        btnPlayNow = findViewById(R.id.btn_play_now);
        tvBoardTitle = findViewById(R.id.tv_board_title);
        tvBoardSubtitle = findViewById(R.id.tv_board_subtitle);
        tvBoardFooter = findViewById(R.id.tv_board_footer);
        tvBestScore = findViewById(R.id.tv_best_score);
        tvGamesPlayed = findViewById(R.id.tv_games_played);
        tvTopPerformances = findViewById(R.id.tv_top_performances);
        tvEmptyTitle = findViewById(R.id.tv_empty_title);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);
        layoutStats = findViewById(R.id.layout_stats);
        layoutEmptyState = findViewById(R.id.layout_empty_state);
        progressLeaderboard = findViewById(R.id.progress_leaderboard);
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

        btnModeMine.setOnClickListener(v -> selectMode(false));
        btnModeGlobal.setOnClickListener(v -> selectMode(true));

        btnEasy.setOnClickListener(v -> selectDifficulty(Difficulty.EASY));
        btnMedium.setOnClickListener(v -> selectDifficulty(Difficulty.MEDIUM));
        btnHard.setOnClickListener(v -> selectDifficulty(Difficulty.HARD));

        btnPlayNow.setOnClickListener(v -> {
            if (showingError && LocalNetworkPermission.isMissing(this)) {
                localNetworkPermissionLauncher.launch(LocalNetworkPermission.PERMISSION);
            } else if (showingError) {
                loadLeaderboard();
            } else {
                Helper.goTo(this, LevelSelectionActivity.class);
            }
        });
    }

    private void selectMode(boolean global) {

        if (globalMode == global) {
            return;
        }

        globalMode = global;

        updateFilterButtons();

        loadLeaderboard();
    }

    private void selectDifficulty(Difficulty difficulty) {

        selectedDifficulty = difficulty;

        updateFilterButtons();

        loadLeaderboard();
    }

    private void updateFilterButtons() {

        updateFilterButton(btnModeMine, !globalMode, R.drawable.bg_filter_unselected);
        updateFilterButton(btnModeGlobal, globalMode, R.drawable.bg_filter_unselected);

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

        cancelGlobalCall();

        if (globalMode) {
            loadGlobalLeaderboard();
        } else {
            loadLocalLeaderboard();
        }
    }

    // ------------------------------------------------------------ my scores

    private void loadLocalLeaderboard() {

        showHeader(false);

        Helper.hide(progressLeaderboard);
        Helper.show(layoutStats);

        List<GameResult> results = historyManager.getLeaderboard(selectedDifficulty);
        List<LeaderboardItem> items = new ArrayList<>();

        for (int i = 0; i < results.size(); i++) {
            items.add(LeaderboardItem.fromLocal(this, results.get(i), i + 1));
        }

        updateStatistics();

        leaderboardAdapter.submitItems(items);

        showEmptyState(
                items.isEmpty(),
                R.string.no_records,
                getString(R.string.no_records_message),
                false
        );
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

    // ------------------------------------------------------------ global

    private void loadGlobalLeaderboard() {

        showHeader(true);

        if (LocalNetworkPermission.isMissing(this)) {

            Helper.hide(progressLeaderboard, layoutStats);
            leaderboardAdapter.submitItems(null);

            showEmptyState(
                    true,
                    R.string.leaderboard_offline_title,
                    getString(R.string.error_local_network_permission),
                    true
            );

            // Ask automatically once; afterwards only when the player taps Retry
            if (!localNetworkPermissionAsked) {
                localNetworkPermissionAsked = true;
                localNetworkPermissionLauncher.launch(LocalNetworkPermission.PERMISSION);
            }

            return;
        }

        Helper.hide(layoutStats, layoutEmptyState, rvLeaderboard, tvTopPerformances);
        Helper.show(progressLeaderboard);

        final Difficulty requestedDifficulty = selectedDifficulty;

        globalCall = ApiClient.getApi(this).getLeaderboard(
                requestedDifficulty.name(),
                Constants.GLOBAL_LEADERBOARD_LIMIT
        );

        globalCall.enqueue(new ApiCallback<LeaderboardData>(this) {

            @Override
            public void onSuccess(@Nullable LeaderboardData data, @Nullable String message) {

                if (!isStillShowing(requestedDifficulty)) {
                    return;
                }

                Helper.hide(progressLeaderboard);

                int currentPlayerId =
                        SessionManager.getInstance(LeaderboardActivity.this).getPlayerId();

                List<LeaderboardItem> items = new ArrayList<>();

                if (data != null && data.getEntries() != null) {
                    for (LeaderboardEntryData entry : data.getEntries()) {
                        items.add(LeaderboardItem.fromGlobal(
                                LeaderboardActivity.this, entry, currentPlayerId));
                    }
                }

                leaderboardAdapter.submitItems(items);

                showEmptyState(
                        items.isEmpty(),
                        R.string.no_global_records,
                        getString(R.string.no_global_records_message),
                        false
                );
            }

            @Override
            public void onError(@NonNull ApiError error) {

                if (!isStillShowing(requestedDifficulty)) {
                    return;
                }

                Helper.hide(progressLeaderboard);

                leaderboardAdapter.submitItems(null);

                showEmptyState(
                        true,
                        R.string.leaderboard_offline_title,
                        error.getMessage(),
                        true
                );
            }
        });
    }

    /** Ignores responses for a difficulty or mode the player has already left. */
    private boolean isStillShowing(Difficulty requestedDifficulty) {
        return !isFinishing() && !isDestroyed()
                && globalMode && selectedDifficulty == requestedDifficulty;
    }

    private void cancelGlobalCall() {

        if (globalCall != null) {
            globalCall.cancel();
            globalCall = null;
        }
    }

    // ------------------------------------------------------------ shared UI

    private void showHeader(boolean global) {

        tvBoardTitle.setText(global ? R.string.global_leaderboard : R.string.personal_best);
        tvBoardSubtitle.setText(global
                ? R.string.global_leaderboard_subtitle
                : R.string.leaderboard_subtitle);
        tvTopPerformances.setText(global ? R.string.top_players : R.string.top_performances);
        tvBoardFooter.setText(global ? R.string.online_leaderboard : R.string.offline_leaderboard);
    }

    private void showEmptyState(boolean empty, int titleRes, String message, boolean isError) {

        showingError = isError;

        if (empty) {

            tvEmptyTitle.setText(titleRes);
            tvEmptyMessage.setText(message);
            btnPlayNow.setText(isError ? R.string.retry : R.string.play_now);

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
            @NonNull Bundle outState
    ) {

        outState.putString(
                Constants.EXTRA_DIFFICULTY,
                selectedDifficulty.name()
        );

        outState.putBoolean(STATE_GLOBAL_MODE, globalMode);

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {

        cancelGlobalCall();

        super.onDestroy();
    }
}
