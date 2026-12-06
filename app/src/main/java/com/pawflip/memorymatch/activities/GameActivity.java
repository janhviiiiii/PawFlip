package com.pawflip.memorymatch.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.adapters.MemoryCardAdapter;
import com.pawflip.memorymatch.game.GameEngine;
import com.pawflip.memorymatch.models.Difficulty;
import com.pawflip.memorymatch.models.GameResult;
import com.pawflip.memorymatch.utils.CardAssets;
import com.pawflip.memorymatch.utils.Constants;
import com.pawflip.memorymatch.utils.Helper;
import com.pawflip.memorymatch.utils.SoundManager;
import com.pawflip.memorymatch.utils.VibrationManager;

public class GameActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private ImageButton btnPause;
    private Button btnRestart;

    private TextView tvDifficulty;
    private TextView tvTimer;
    private TextView tvMoves;
    private TextView tvScore;
    private TextView tvPairs;

    private ProgressBar progressPairs;
    private RecyclerView rvCards;

    private Difficulty difficulty;
    private GameEngine gameEngine;
    private MemoryCardAdapter cardAdapter;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private long elapsedMillis;
    private long timerStartedAt;

    private boolean timerRunning;
    private boolean gamePaused;
    private boolean activityResumed;
    private boolean gameCompleted;
    private SoundManager soundManager;
    private AlertDialog activeDialog;

    private final Runnable timerRunnable = new Runnable() {

        @Override
        public void run() {

            if (!timerRunning) {
                return;
            }

            updateTimer();

            handler.postDelayed(
                    this,
                    Constants.TIMER_INTERVAL
            );
        }
    };

    private final Runnable mismatchRunnable = () -> {

        if (gameEngine == null) {
            return;
        }

        int firstPosition = gameEngine.getFirstCardIndex();
        int secondPosition = gameEngine.getSecondCardIndex();

        gameEngine.hideUnmatchedCards();

        cardAdapter.refreshCard(firstPosition);
        cardAdapter.refreshCard(secondPosition);

        updateGameStats();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);

        Helper.setupWindowInsets(this, R.id.main);
        soundManager = SoundManager.getInstance(this);
        receiveIntentData();
        initializeViews();
        setupClickListeners();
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

    private void initializeViews() {

        btnBack = findViewById(R.id.btn_back);
        btnPause = findViewById(R.id.btn_pause);
        btnRestart = findViewById(R.id.btn_restart);

        tvDifficulty = findViewById(R.id.tv_difficulty);
        tvTimer = findViewById(R.id.tv_timer);
        tvMoves = findViewById(R.id.tv_moves);
        tvScore = findViewById(R.id.tv_score);
        tvPairs = findViewById(R.id.tv_pairs);

        progressPairs = findViewById(R.id.progress_pairs);
        rvCards = findViewById(R.id.rv_cards);
    }

    private void setupClickListeners() {

        btnBack.setOnClickListener(v ->
                showQuitDialog());

        btnPause.setOnClickListener(v ->
                showPauseDialog());

        btnRestart.setOnClickListener(v ->
                showRestartDialog());

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {
                        showQuitDialog();
                    }
                }
        );
    }

    private void initializeGame() {

        if (difficulty.getTotalPairs()
                > CardAssets.getAvailableFaces()) {

            throw new IllegalStateException(
                    "Not enough animal card faces"
            );
        }

        gameEngine = new GameEngine(difficulty);

        setupDifficultyLabel();
        setupRecyclerView();

        progressPairs.setMax(
                gameEngine.getTotalPairs()
        );

        resetTimer();
        updateGameStats();
    }

    private void setupDifficultyLabel() {

        int levelName;

        switch (difficulty) {

            case MEDIUM:
                levelName = R.string.level_medium;
                break;

            case HARD:
                levelName = R.string.level_hard;
                break;

            case EASY:
            default:
                levelName = R.string.level_easy;
                break;
        }

        tvDifficulty.setText(
                getString(
                        R.string.game_level,
                        getString(levelName)
                )
        );
    }

    private void setupRecyclerView() {

        GridLayoutManager layoutManager =
                new GridLayoutManager(
                        this,
                        difficulty.getColumns()
                );

        rvCards.setLayoutManager(layoutManager);
        rvCards.setNestedScrollingEnabled(false);
        rvCards.setHasFixedSize(false);
        rvCards.setItemAnimator(null);

        cardAdapter = new MemoryCardAdapter(
                gameEngine.getCards(),
                this::handleCardClick
        );

        rvCards.setAdapter(cardAdapter);
    }

    private void handleCardClick(int position) {

        if (gamePaused
                || gameCompleted
                || !activityResumed) {
            return;
        }

        int firstPosition =
                gameEngine.getFirstCardIndex();

        GameEngine.FlipResult result =
                gameEngine.flipCard(position);

        if (result == GameEngine.FlipResult.INVALID) {
            return;
        }

        cardAdapter.refreshCard(position);

        switch (result) {

            case FIRST_CARD:

                soundManager.playFlip();

                VibrationManager.cardFlip(this);

                break;

            case MATCH:

                cardAdapter.refreshCard(
                        firstPosition
                );

                soundManager.playMatch();

                VibrationManager.match(this);

                break;

            case MISMATCH:

                soundManager.playMismatch();

                VibrationManager.mismatch(this);

                handler.removeCallbacks(
                        mismatchRunnable
                );

                handler.postDelayed(
                        mismatchRunnable,
                        Constants.CARD_FLIP_DELAY
                );

                break;

            case GAME_COMPLETED:

                cardAdapter.refreshCard(
                        firstPosition
                );

                soundManager.playWin();

                VibrationManager.gameCompleted(this);

                handleGameCompleted();

                break;

            default:
                break;
        }

        updateGameStats();
    }

    private void updateGameStats() {

        tvMoves.setText(
                String.valueOf(gameEngine.getMoves())
        );

        tvScore.setText(
                String.valueOf(gameEngine.getScore())
        );

        tvPairs.setText(
                getString(
                        R.string.pairs_count,
                        gameEngine.getMatchedPairs(),
                        gameEngine.getTotalPairs()
                )
        );

        progressPairs.setProgress(
                gameEngine.getMatchedPairs()
        );
    }

    private void startTimer() {

        if (timerRunning
                || gamePaused
                || gameCompleted
                || !activityResumed) {
            return;
        }

        timerStartedAt = SystemClock.elapsedRealtime();
        timerRunning = true;

        handler.removeCallbacks(timerRunnable);
        handler.post(timerRunnable);
    }

    private void stopTimer() {

        if (timerRunning) {

            elapsedMillis += SystemClock.elapsedRealtime()
                    - timerStartedAt;

            timerRunning = false;
        }

        handler.removeCallbacks(timerRunnable);

        updateTimer();
    }

    private void resetTimer() {

        handler.removeCallbacks(timerRunnable);

        timerRunning = false;
        elapsedMillis = 0L;
        timerStartedAt = 0L;

        updateTimer();
    }

    private long getElapsedSeconds() {

        long totalMillis = elapsedMillis;

        if (timerRunning) {

            totalMillis += SystemClock.elapsedRealtime()
                    - timerStartedAt;
        }

        return totalMillis / 1000L;
    }

    private void updateTimer() {

        tvTimer.setText(
                Helper.formatTime(getElapsedSeconds())
        );
    }

    private void pauseGame() {

        gamePaused = true;

        stopTimer();

        cardAdapter.setInteractionEnabled(false);

        resolvePendingMismatch();
    }

    private void resumeGame() {

        if (gameCompleted || isFinishing()) {
            return;
        }

        gamePaused = false;

        cardAdapter.setInteractionEnabled(true);

        startTimer();
    }

    private void resolvePendingMismatch() {

        handler.removeCallbacks(mismatchRunnable);

        if (gameEngine != null
                && gameEngine.isBoardLocked()) {

            mismatchRunnable.run();
        }
    }

    private void restartGame() {

        handler.removeCallbacks(mismatchRunnable);

        stopTimer();

        gameCompleted = false;

        gamePaused = false;

        gameEngine.startNewGame();

        cardAdapter.setInteractionEnabled(true);

        cardAdapter.refreshCards();

        btnPause.setEnabled(true);

        btnRestart.setEnabled(true);

        resetTimer();

        updateGameStats();

        startTimer();
    }

    private void showPauseDialog() {

        if (gameCompleted || activeDialog != null) {
            return;
        }

        pauseGame();

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.game_paused)
                .setPositiveButton(
                        R.string.resume_game,
                        (d, which) -> resumeGame()
                )
                .setNeutralButton(
                        R.string.restart_game,
                        (d, which) -> restartGame()
                )
                .setNegativeButton(
                        R.string.quit_game,
                        (d, which) -> Helper.goBack(this)
                )
                .create();

        dialog.setOnCancelListener(d -> resumeGame());

        displayDialog(dialog);
    }

    private void showRestartDialog() {

        if (activeDialog != null) {
            return;
        }

        pauseGame();

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.restart_game)
                .setMessage(R.string.restart_confirmation)
                .setPositiveButton(
                        R.string.restart_game,
                        (d, which) -> restartGame()
                )
                .setNegativeButton(
                        R.string.cancel,
                        (d, which) -> resumeGame()
                )
                .create();

        dialog.setOnCancelListener(d -> resumeGame());

        displayDialog(dialog);
    }

    private void showQuitDialog() {

        if (activeDialog != null) {
            return;
        }

        if (gameCompleted) {

            Helper.goBack(this);
            return;
        }

        pauseGame();

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.quit_game)
                .setMessage(R.string.quit_confirmation)
                .setPositiveButton(
                        R.string.quit_game,
                        (d, which) -> Helper.goBack(this)
                )
                .setNegativeButton(
                        R.string.cancel,
                        (d, which) -> resumeGame()
                )
                .create();

        dialog.setOnCancelListener(d -> resumeGame());

        displayDialog(dialog);
    }

    private void handleGameCompleted() {

        gameCompleted = true;

        stopTimer();

        cardAdapter.setInteractionEnabled(false);

        btnPause.setEnabled(false);

        btnRestart.setEnabled(false);

        handler.postDelayed(
                this::openResultScreen,
                Constants.CARD_ANIMATION_DURATION
        );
    }

    private void openResultScreen() {

        if (!gameCompleted
                || !activityResumed
                || isFinishing()
                || isDestroyed()) {
            return;
        }

        GameResult result = new GameResult(
                difficulty,
                gameEngine.getScore(),
                gameEngine.getMoves(),
                gameEngine.getMatchedPairs(),
                getElapsedSeconds()
        );

        Helper.goTo(
                this,
                ResultActivity.class,
                Constants.EXTRA_GAME_RESULT,
                result,
                0,
                true
        );
    }


    private void displayDialog(AlertDialog dialog) {

        activeDialog = dialog;

        dialog.setOnDismissListener(d -> {

            if (activeDialog == dialog) {
                activeDialog = null;
            }
        });

        dialog.show();
    }

    @Override
    protected void onResume() {

        super.onResume();

        activityResumed = true;

        if (gameCompleted) {

            openResultScreen();

        } else if (!gamePaused) {

            startTimer();
        }
    }

    @Override
    protected void onPause() {

        activityResumed = false;

        stopTimer();

        VibrationManager.cancel(this);

        resolvePendingMismatch();

        super.onPause();
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        if (activeDialog != null) {

            activeDialog.dismiss();

            activeDialog = null;
        }

        super.onDestroy();
    }

    private void showGameCompletedDialog() {

        String message = getString(
                R.string.game_completed_message,
                gameEngine.getScore(),
                gameEngine.getMoves(),
                Helper.formatTime(getElapsedSeconds())
        );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.game_completed)
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton(
                        R.string.play_again,
                        (d, which) -> restartGame()
                )
                .setNegativeButton(
                        R.string.select_another_level,
                        (d, which) -> Helper.goBack(this)
                )
                .create();

        displayDialog(dialog);
    }

}