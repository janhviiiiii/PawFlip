package com.pawflip.memorymatch.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import android.widget.Button;
import android.widget.Toast;

import com.pawflip.memorymatch.R;

public class MainActivity extends AppCompatActivity {
    private Button btnPlay;
    private Button btnSettings;
    private Button btnLeaderboard;
    private Button btnAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        findViewById(R.id.flMainActivity)
                .setBackgroundColor(0xFFF8F0FF);

        android.util.Log.d("PawFlip", "Home layout loaded");
        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        btnPlay = findViewById(R.id.btn_play);
        btnSettings = findViewById(R.id.btn_settings);
        btnLeaderboard = findViewById(R.id.btn_leaderboard);
        btnAbout = findViewById(R.id.btn_about);
    }

    private void setupClickListeners() {

        btnPlay.setOnClickListener(v -> showMessage("Play"));

        btnSettings.setOnClickListener(v -> showMessage("Settings"));

        btnLeaderboard.setOnClickListener(v -> showMessage("Leaderboard"));

        btnAbout.setOnClickListener(v -> showMessage("About"));
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}