package com.pawflip.memorymatch.activities;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.network.ApiCallback;
import com.pawflip.memorymatch.network.ApiClient;
import com.pawflip.memorymatch.network.ApiError;
import com.pawflip.memorymatch.network.GameSyncManager;
import com.pawflip.memorymatch.network.LocalNetworkPermission;
import com.pawflip.memorymatch.network.SessionManager;
import com.pawflip.memorymatch.network.model.ApiResponse;
import com.pawflip.memorymatch.network.model.PlayerData;
import com.pawflip.memorymatch.network.model.UpdateProfileRequest;
import com.pawflip.memorymatch.utils.Constants;
import com.pawflip.memorymatch.utils.Helper;
import com.pawflip.memorymatch.utils.SharedPref;
import com.pawflip.memorymatch.utils.SoundManager;
import com.pawflip.memorymatch.utils.VibrationManager;

import java.util.regex.Pattern;

import retrofit2.Call;

public class SettingsActivity extends AppCompatActivity {

    /** Same rule as the server and the registration screen. */
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[A-Za-z0-9_.-]{3,24}$");

    private ImageButton btnBack;

    private TextView tvAccountStatus;
    private TextView tvAccountDetails;
    private TextView tvProfileDescription;
    private Button btnAccount;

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

    private SessionManager sessionManager;

    private GameSyncManager syncManager;

    private boolean loadingSettings;

    private Call<?> activeCall;

    /** Android 17+: permission to reach the local server; the player then retries. */
    private final ActivityResultLauncher<String> localNetworkPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (!granted) {
                    Helper.showLongToast(this,
                            getString(R.string.error_local_network_permission));
                }
            });

    /** Returns true if the API can be called now; otherwise asks for the permission. */
    private boolean ensureLocalNetworkPermission() {

        if (LocalNetworkPermission.isMissing(this)) {
            localNetworkPermissionLauncher.launch(LocalNetworkPermission.PERMISSION);
            return false;
        }

        return true;
    }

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

        sessionManager = SessionManager.getInstance(this);

        syncManager = GameSyncManager.getInstance(this);

        initializeViews();

        setupSwitchColors();

        loadSettings();

        setupClickListeners();

        displayAppVersion();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btn_back);
        tvAccountStatus = findViewById(R.id.tv_account_status);
        tvAccountDetails = findViewById(R.id.tv_account_details);
        tvProfileDescription = findViewById(R.id.tv_profile_description);
        btnAccount = findViewById(R.id.btn_account);
        tvPlayerName = findViewById(R.id.tv_player_name);
        inputPlayerName = findViewById(R.id.input_player_name);
        etPlayerName = findViewById(R.id.et_player_name);
        btnSaveName = findViewById(R.id.btn_save_name);
        switchMusic = findViewById(R.id.switch_music);
        switchSound = findViewById(R.id.switch_sound);
        switchVibration = findViewById(R.id.switch_vibration);
        tvTotalGames = findViewById(R.id.tv_total_games);
        tvTotalTime = findViewById(R.id.tv_total_time);
        tvHighScore = findViewById(R.id.tv_high_score);
        tvSavedGames = findViewById(R.id.tv_saved_games);
        btnResetStatistics = findViewById(R.id.btn_reset_statistics);
        btnRestoreDefaults = findViewById(R.id.btn_restore_defaults);
        tvAppVersion = findViewById(R.id.tv_app_version);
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

        String playerName = sharedPref.getPlayerName();

        tvPlayerName.setText(playerName);
        etPlayerName.setText(playerName);

        switchMusic.setChecked(sharedPref.isMusicEnabled());
        switchSound.setChecked(sharedPref.isSoundEnabled());
        switchVibration.setChecked(sharedPref.isVibrationEnabled());

        updateStatistics();

        updateAccountSection();

        loadingSettings = false;
    }

    // ------------------------------------------------------------ account

    private void updateAccountSection() {

        if (sessionManager.isLoggedIn()) {

            tvAccountStatus.setText(getString(
                    R.string.account_signed_in_as,
                    sessionManager.getUsername()));

            int pending = syncManager.getPendingCount();

            String syncStatus = pending > 0
                    ? getString(R.string.account_pending_uploads, pending)
                    : getString(R.string.account_all_synced);

            tvAccountDetails.setText(sessionManager.getEmail() + "\n" + syncStatus);

            btnAccount.setText(R.string.logout);

            tvProfileDescription.setText(R.string.online_player_profile);

        } else {

            tvAccountStatus.setText(R.string.account_guest);
            tvAccountDetails.setText(R.string.account_guest_description);
            btnAccount.setText(R.string.account_login_register);
            tvProfileDescription.setText(R.string.player_profile);
        }
    }

    private void onAccountButtonClicked() {

        if (sessionManager.isLoggedIn()) {
            showLogoutDialog();
        } else {
            Helper.goTo(this, AuthActivity.class);
        }
    }

    private void showLogoutDialog() {

        new AlertDialog.Builder(this)
                .setTitle(R.string.logout)
                .setMessage(getString(
                        R.string.logout_confirmation,
                        sessionManager.getUsername()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.logout, (dialog, which) -> logout())
                .show();
    }

    private void logout() {

        String token = sessionManager.getToken();

        if (token != null) {

            // Best effort: end the session on the server too. The result is not needed.
            ApiClient.getApi(this)
                    .logout("Bearer " + token)
                    .enqueue(new ApiCallback<Void>(this) {
                        @Override
                        public void onSuccess(@Nullable Void data, @Nullable String message) {
                        }

                        @Override
                        public void onError(@NonNull ApiError error) {
                        }
                    });
        }

        sessionManager.clearSession();

        updateAccountSection();

        Helper.showToast(this, R.string.logged_out);
    }

    private void setupClickListeners() {

        btnBack.setOnClickListener(v -> {
            Helper.hideKeyboard(this);
            Helper.goBack(this);
        });

        btnAccount.setOnClickListener(v ->
                onAccountButtonClicked()
        );

        btnSaveName.setOnClickListener(v ->
                savePlayerName()
        );

        etPlayerName.setOnEditorActionListener(
                (view, actionId, event) -> {

                    if (actionId == EditorInfo.IME_ACTION_DONE) {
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

        if (sessionManager.isLoggedIn()) {
            saveOnlineUsername(playerName);
            return;
        }

        sharedPref.setPlayerName(playerName);
        tvPlayerName.setText(sharedPref.getPlayerName());
        etPlayerName.setText(sharedPref.getPlayerName());
        Helper.hideKeyboard(this);
        soundManager.playClick();

        Helper.showToast(this, R.string.name_saved);
    }

    /** When logged in, the player name is the online username. */
    private void saveOnlineUsername(String username) {

        if (!USERNAME_PATTERN.matcher(username).matches()) {
            inputPlayerName.setError(getString(R.string.error_username_invalid));
            etPlayerName.requestFocus();
            return;
        }

        if (username.equals(sessionManager.getUsername())) {
            Helper.hideKeyboard(this);
            return;
        }

        if (!ensureLocalNetworkPermission()) {
            return;
        }

        Helper.hideKeyboard(this);
        btnSaveName.setEnabled(false);

        Call<ApiResponse<PlayerData>> call = ApiClient.getApi(this)
                .updateProfile(new UpdateProfileRequest(username));

        activeCall = call;

        call.enqueue(new ApiCallback<PlayerData>(this) {

            @Override
            public void onSuccess(@Nullable PlayerData data, @Nullable String message) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                btnSaveName.setEnabled(true);

                if (data != null) {
                    sessionManager.updatePlayer(data);
                    sharedPref.setPlayerName(data.getUsername());
                }

                tvPlayerName.setText(sharedPref.getPlayerName());
                etPlayerName.setText(sharedPref.getPlayerName());
                updateAccountSection();
                soundManager.playClick();

                Helper.showToast(SettingsActivity.this, R.string.name_saved_online);
            }

            @Override
            public void onError(@NonNull ApiError error) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                btnSaveName.setEnabled(true);

                String fieldError = error.getFieldError("username");
                inputPlayerName.setError(fieldError != null ? fieldError : error.getMessage());

                // A 401 means the session expired and was cleared
                updateAccountSection();
            }
        });
    }

    private void updateStatistics() {
        tvTotalGames.setText(String.valueOf(sharedPref.getTotalGamesPlayed()));
        tvTotalTime.setText(Helper.formatTime(sharedPref.getTotalPlayTime()));
        tvHighScore.setText(String.valueOf(sharedPref.getHighScore()));
        tvSavedGames.setText(String.valueOf(sharedPref.getHistoryCount())
        );
    }

    private void showResetStatisticsDialog() {

        boolean online = sessionManager.isLoggedIn();

        new AlertDialog.Builder(this)
                .setTitle(R.string.reset_statistics)
                .setMessage(online
                        ? R.string.reset_statistics_online_confirmation
                        : R.string.reset_statistics_confirmation)
                .setNegativeButton(
                        R.string.cancel,
                        null
                )
                .setPositiveButton(
                        R.string.reset,
                        (dialog, which) -> {
                            if (online) {
                                resetOnlineStatistics();
                            } else {
                                resetStatistics();
                            }
                        }
                )

                .show();
    }

    private void resetStatistics() {

        sharedPref.resetStatistics();

        updateStatistics();

        Helper.showToast(this, R.string.statistics_reset);
    }

    /** Deletes the online games first; local data is only cleared if that succeeds. */
    private void resetOnlineStatistics() {

        if (!ensureLocalNetworkPermission()) {
            return;
        }

        btnResetStatistics.setEnabled(false);

        Call<ApiResponse<Void>> call = ApiClient.getApi(this).resetStats();

        activeCall = call;

        call.enqueue(new ApiCallback<Void>(this) {

            @Override
            public void onSuccess(@Nullable Void data, @Nullable String message) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                btnResetStatistics.setEnabled(true);

                syncManager.clearPendingForCurrentPlayer();
                sharedPref.resetStatistics();

                updateStatistics();
                updateAccountSection();

                Helper.showToast(SettingsActivity.this, R.string.statistics_reset_online);
            }

            @Override
            public void onError(@NonNull ApiError error) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                btnResetStatistics.setEnabled(true);
                updateAccountSection();

                Helper.showLongToast(SettingsActivity.this, error.getMessage());
            }
        });
    }

    private void showRestoreDefaultsDialog() {

        new AlertDialog.Builder(this)
                .setTitle(R.string.restore_defaults)
                .setMessage(R.string.restore_defaults_confirmation)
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
        tvAppVersion.setText(getString(
                R.string.app_version,
                Helper.getAppVersion(this)
        ));
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Returning from the login screen: show the new name and account state.
        // The text field is only replaced if the name changed, so typing is not lost.
        String playerName = sharedPref.getPlayerName();

        if (!playerName.contentEquals(tvPlayerName.getText())) {
            tvPlayerName.setText(playerName);
            etPlayerName.setText(playerName);
            inputPlayerName.setError(null);
        }

        updateStatistics();
        updateAccountSection();
    }

    @Override
    protected void onDestroy() {

        if (activeCall != null) {
            activeCall.cancel();
        }

        super.onDestroy();
    }
}