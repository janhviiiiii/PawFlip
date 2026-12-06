package com.pawflip.memorymatch.activities;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.utils.Constants;
import com.pawflip.memorymatch.utils.Helper;
import com.pawflip.memorymatch.utils.SharedPref;
import com.pawflip.memorymatch.utils.SoundManager;
import com.pawflip.memorymatch.utils.VibrationManager;

public class SettingsActivity extends AppCompatActivity {

    private ImageButton btnBack;

    private TextView tvPlayerName;
    private TextView tvTotalGames;
    private TextView tvTotalTime;
    private TextView tvHighScore;
    private TextView tvSavedGames;
    private TextView tvAppVersion;

    private TextInputLayout inputPlayerName;
    private TextInputEditText etPlayerName;

    private Button btnSaveName;

    private SwitchCompat switchMusic;
    private SwitchCompat switchSound;
    private SwitchCompat switchVibration;
    private View btnResetStatistics;
    private View btnRestoreDefaults;

    private SharedPref sharedPref;

    private SoundManager soundManager;

    private boolean loadingSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_settings);

        Helper.setupWindowInsets(
                this,
                R.id.settingsRoot
        );

        sharedPref = SharedPref.getInstance(this);

        soundManager = SoundManager.getInstance(this);

        initializeViews();

        setupSwitchColors();

        loadSettings();

        setupClickListeners();

        displayAppVersion();
    }

    private void initializeViews() {

        btnBack = findViewById(R.id.btn_back);

        tvPlayerName = findViewById(
                R.id.tv_player_name
        );

        inputPlayerName = findViewById(
                R.id.input_player_name
        );

        etPlayerName = findViewById(
                R.id.et_player_name
        );

        btnSaveName = findViewById(
                R.id.btn_save_name
        );

        switchMusic = findViewById(
                R.id.switch_music
        );

        switchSound = findViewById(
                R.id.switch_sound
        );

        switchVibration = findViewById(
                R.id.switch_vibration
        );

        tvTotalGames = findViewById(
                R.id.tv_total_games
        );

        tvTotalTime = findViewById(
                R.id.tv_total_time
        );

        tvHighScore = findViewById(
                R.id.tv_high_score
        );

        tvSavedGames = findViewById(
                R.id.tv_saved_games
        );

        btnResetStatistics = findViewById(
                R.id.btn_reset_statistics
        );

        btnRestoreDefaults = findViewById(
                R.id.btn_restore_defaults
        );

        tvAppVersion = findViewById(
                R.id.tv_app_version
        );
    }

    private void setupSwitchColors() {

        int[][] states = new int[][]{

                new int[]{
                        android.R.attr.state_checked
                },

                new int[]{}
        };

        int[] thumbColors = new int[]{

                ContextCompat.getColor(
                        this,
                        R.color.paw_primary
                ),

                ContextCompat.getColor(
                        this,
                        R.color.paw_switch_unchecked
                )
        };

        int[] trackColors = new int[]{

                ContextCompat.getColor(
                        this,
                        R.color.paw_switch_checked
                ),

                ContextCompat.getColor(
                        this,
                        R.color.paw_divider
                )
        };

        ColorStateList thumbTint =
                new ColorStateList(
                        states,
                        thumbColors
                );

        ColorStateList trackTint =
                new ColorStateList(
                        states,
                        trackColors
                );

        SwitchCompat[] switches = {

                switchMusic,
                switchSound,
                switchVibration
        };

        for (SwitchCompat settingSwitch : switches) {

            settingSwitch.setThumbTintList(
                    thumbTint
            );

            settingSwitch.setTrackTintList(
                    trackTint
            );
        }
    }

    private void loadSettings() {

        loadingSettings = true;

        String playerName =
                sharedPref.getPlayerName();

        tvPlayerName.setText(playerName);

        etPlayerName.setText(playerName);

        switchMusic.setChecked(
                sharedPref.isMusicEnabled()
        );

        switchSound.setChecked(
                sharedPref.isSoundEnabled()
        );

        switchVibration.setChecked(
                sharedPref.isVibrationEnabled()
        );

        updateStatistics();

        loadingSettings = false;
    }

    private void setupClickListeners() {

        btnBack.setOnClickListener(v -> {

            Helper.hideKeyboard(this);

            Helper.goBack(this);
        });

        btnSaveName.setOnClickListener(v ->
                savePlayerName()
        );

        etPlayerName.setOnEditorActionListener(
                (view, actionId, event) -> {

                    if (actionId
                            == EditorInfo.IME_ACTION_DONE) {

                        savePlayerName();

                        return true;
                    }

                    return false;
                }
        );

        switchMusic.setOnCheckedChangeListener(
                (button, checked) -> {

                    if (loadingSettings) {
                        return;
                    }

                    sharedPref.setMusicEnabled(checked);

                    soundManager.updateMusicPreference();
                }
        );

        switchSound.setOnCheckedChangeListener(
                (button, checked) -> {

                    if (loadingSettings) {
                        return;
                    }

                    sharedPref.setSoundEnabled(checked);

                    if (checked) {

                        if (soundManager.hasSoundAssets()) {

                            soundManager.playClick();

                        } else {

                            Helper.showToast(
                                    this,
                                    R.string.audio_assets_pending
                            );
                        }
                    }
                }
        );

        switchVibration.setOnCheckedChangeListener(
                (button, checked) -> {

                    if (loadingSettings) {
                        return;
                    }

                    sharedPref.setVibrationEnabled(
                            checked
                    );

                    if (checked) {

                        VibrationManager.vibrate(
                                this,
                                Constants.VIBRATION_PREVIEW
                        );

                    } else {

                        VibrationManager.cancel(this);
                    }
                }
        );

        btnResetStatistics.setOnClickListener(v ->
                showResetStatisticsDialog()
        );

        btnRestoreDefaults.setOnClickListener(v ->
                showRestoreDefaultsDialog()
        );
    }

    private void savePlayerName() {

        String playerName =
                etPlayerName.getText() != null
                        ? etPlayerName.getText()
                        .toString()
                        .trim()
                        : "";

        if (playerName.isEmpty()) {

            inputPlayerName.setError(
                    getString(
                            R.string.invalid_player_name
                    )
            );

            etPlayerName.requestFocus();

            return;
        }

        inputPlayerName.setError(null);

        sharedPref.setPlayerName(playerName);

        tvPlayerName.setText(
                sharedPref.getPlayerName()
        );

        etPlayerName.setText(
                sharedPref.getPlayerName()
        );

        Helper.hideKeyboard(this);

        soundManager.playClick();

        Helper.showToast(
                this,
                R.string.name_saved
        );
    }

    private void updateStatistics() {

        tvTotalGames.setText(
                String.valueOf(
                        sharedPref.getTotalGamesPlayed()
                )
        );

        tvTotalTime.setText(
                Helper.formatTime(
                        sharedPref.getTotalPlayTime()
                )
        );

        tvHighScore.setText(
                String.valueOf(
                        sharedPref.getHighScore()
                )
        );

        tvSavedGames.setText(
                String.valueOf(
                        sharedPref.getHistoryCount()
                )
        );
    }

    private void showResetStatisticsDialog() {

        new AlertDialog.Builder(this)

                .setTitle(
                        R.string.reset_statistics
                )

                .setMessage(
                        R.string.reset_statistics_confirmation
                )

                .setNegativeButton(
                        R.string.cancel,
                        null
                )

                .setPositiveButton(
                        R.string.reset,
                        (dialog, which) ->
                                resetStatistics()
                )

                .show();
    }

    private void resetStatistics() {

        sharedPref.resetStatistics();

        updateStatistics();

        Helper.showToast(
                this,
                R.string.statistics_reset
        );
    }

    private void showRestoreDefaultsDialog() {

        new AlertDialog.Builder(this)

                .setTitle(
                        R.string.restore_defaults
                )

                .setMessage(
                        R.string.restore_defaults_confirmation
                )

                .setNegativeButton(
                        R.string.cancel,
                        null
                )

                .setPositiveButton(
                        R.string.restore,
                        (dialog, which) ->
                                restoreDefaultSettings()
                )

                .show();
    }

    private void restoreDefaultSettings() {

        sharedPref.resetSettings();

        soundManager.updateMusicPreference();

        if (!sharedPref.isVibrationEnabled()) {

            VibrationManager.cancel(this);
        }

        loadSettings();

        Helper.showToast(
                this,
                R.string.settings_restored
        );
    }

    private void displayAppVersion() {

        tvAppVersion.setText(
                getString(
                        R.string.app_version,
                        Helper.getAppVersion(this)
                )
        );
    }

    @Override
    protected void onResume() {

        super.onResume();

        updateStatistics();
    }
}