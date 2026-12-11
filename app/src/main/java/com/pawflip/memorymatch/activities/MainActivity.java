package com.pawflip.memorymatch.activities;

import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.network.GameSyncManager;
import com.pawflip.memorymatch.utils.Helper;

public class MainActivity extends AppCompatActivity {

    private Button btnPlay;
    private Button btnSettings;
    private Button btnLeaderboard;
    private Button btnAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Helper.setupWindowInsets(this, R.id.flMainActivity);

        initializeViews();
        setupClickListeners();

        setupBackNavigation();
    }

    private void setupBackNavigation() {

        getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {

                    @Override
                    public void handleOnBackPressed() {
                        Helper.showExitDialog(MainActivity.this);
                    }
                }
        );
    }

    private void initializeViews() {

        btnPlay = findViewById(R.id.btn_play);
        btnSettings = findViewById(R.id.btn_settings);
        btnLeaderboard = findViewById(R.id.btn_leaderboard);
        btnAbout = findViewById(R.id.btn_about);
    }

    private void setupClickListeners() {

        btnPlay.setOnClickListener(v ->
                Helper.goTo(this, LevelSelectionActivity.class));

        btnSettings.setOnClickListener(v ->
                Helper.goTo(this, SettingsActivity.class)
        );

        btnLeaderboard.setOnClickListener(v ->
                Helper.goTo(this, LeaderboardActivity.class)
        );

        btnAbout.setOnClickListener(
                view -> Helper.goTo(this, AboutActivity.class)
        );
    }

    @Override
    protected void onResume() {

        super.onResume();

        // Retry uploads that were queued while offline
        GameSyncManager syncManager = GameSyncManager.getInstance(this);

        if (syncManager.getPendingCount() > 0) {
            syncManager.syncPending(null);
        }
    }
}