package com.pawflip.memorymatch.activities;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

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
import com.pawflip.memorymatch.network.model.AuthData;
import com.pawflip.memorymatch.network.model.LoginRequest;
import com.pawflip.memorymatch.network.model.PlayerData;
import com.pawflip.memorymatch.network.model.RegisterRequest;
import com.pawflip.memorymatch.utils.Constants;
import com.pawflip.memorymatch.utils.Helper;
import com.pawflip.memorymatch.utils.SharedPref;

import java.util.Locale;
import java.util.regex.Pattern;

import retrofit2.Call;

/**
 * Login and registration screen.
 *
 * Opened by SplashActivity on first launch (with "Continue as Guest"), or from
 * Settings. When opened from the splash screen it continues to MainActivity;
 * otherwise it simply closes and returns to the previous screen.
 */
public class AuthActivity extends AppCompatActivity {

    private static final String STATE_REGISTER_MODE = "register_mode";

    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[A-Za-z0-9_.-]{3,24}$");

    private static final int MIN_PASSWORD_LENGTH = 8;

    private ImageButton btnBack;
    private TextView tvTitle;
    private TextView tvSubtitle;
    private TextView tvSwitchMode;
    private TextView tvGuestNote;

    private TextInputLayout inputUsername;
    private TextInputLayout inputEmail;
    private TextInputLayout inputPassword;

    private TextInputEditText etUsername;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;

    private Button btnSubmit;
    private Button btnGuest;
    private ProgressBar progressAuth;

    private SessionManager sessionManager;

    private boolean openedFromSplash;
    private boolean registerMode;
    private boolean loading;

    private Call<?> activeCall;

    /** Android 17+: ask to reach the local server, then retry the submit. */
    private final ActivityResultLauncher<String> localNetworkPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    submit();
                } else {
                    Helper.showLongToast(this,
                            getString(R.string.error_local_network_permission));
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_auth);
        Helper.setupWindowInsets(this, R.id.authRoot);

        sessionManager = SessionManager.getInstance(this);

        openedFromSplash = Helper.getBooleanExtra(
                this, Constants.EXTRA_OPENED_FROM_SPLASH, false);

        registerMode = savedInstanceState != null
                && savedInstanceState.getBoolean(STATE_REGISTER_MODE, false);

        initializeViews();
        setupClickListeners();
        updateMode();
    }

    private void initializeViews() {

        btnBack = findViewById(R.id.btn_back);
        tvTitle = findViewById(R.id.tv_auth_title);
        tvSubtitle = findViewById(R.id.tv_auth_subtitle);
        tvSwitchMode = findViewById(R.id.tv_switch_mode);
        tvGuestNote = findViewById(R.id.tv_guest_note);

        inputUsername = findViewById(R.id.input_username);
        inputEmail = findViewById(R.id.input_email);
        inputPassword = findViewById(R.id.input_password);

        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);

        btnSubmit = findViewById(R.id.btn_submit);
        btnGuest = findViewById(R.id.btn_guest);
        progressAuth = findViewById(R.id.progress_auth);

        if (openedFromSplash) {
            Helper.hide(btnBack);
        } else {
            // Opened from Settings: the player is already a guest
            Helper.show(btnBack);
            Helper.hide(btnGuest, tvGuestNote);
        }
    }

    private void setupClickListeners() {

        btnBack.setOnClickListener(v -> close());

        btnSubmit.setOnClickListener(v -> submit());

        tvSwitchMode.setOnClickListener(v -> {
            if (!loading) {
                registerMode = !registerMode;
                clearErrors();
                updateMode();
            }
        });

        btnGuest.setOnClickListener(v -> {
            if (!loading) {
                sessionManager.continueAsGuest();
                openNextScreen();
            }
        });

        etPassword.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (openedFromSplash) {
                    Helper.showExitDialog(AuthActivity.this);
                } else {
                    close();
                }
            }
        });
    }

    private void updateMode() {

        tvTitle.setText(registerMode
                ? R.string.auth_register_title
                : R.string.auth_login_title);

        tvSubtitle.setText(registerMode
                ? R.string.auth_register_subtitle
                : R.string.auth_login_subtitle);

        btnSubmit.setText(registerMode ? R.string.register : R.string.login);

        tvSwitchMode.setText(registerMode
                ? R.string.auth_switch_to_login
                : R.string.auth_switch_to_register);

        inputUsername.setVisibility(registerMode ? View.VISIBLE : View.GONE);
    }

    // ------------------------------------------------------------ submit

    private void submit() {

        if (loading) {
            return;
        }

        clearErrors();

        String username = text(etUsername);
        String email = text(etEmail).toLowerCase(Locale.ROOT);
        String password = etPassword.getText() != null
                ? etPassword.getText().toString()
                : "";

        if (!validate(username, email, password)) {
            return;
        }

        if (LocalNetworkPermission.isMissing(this)) {
            localNetworkPermissionLauncher.launch(LocalNetworkPermission.PERMISSION);
            return;
        }

        Helper.hideKeyboard(this);

        if (registerMode) {
            register(username, email, password);
        } else {
            login(email, password);
        }
    }

    private boolean validate(String username, String email, String password) {

        boolean valid = true;

        if (registerMode && !USERNAME_PATTERN.matcher(username).matches()) {
            inputUsername.setError(getString(R.string.error_username_invalid));
            valid = false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            inputEmail.setError(getString(R.string.error_email_invalid));
            valid = false;
        }

        if (password.isEmpty()) {
            inputPassword.setError(getString(R.string.error_password_required));
            valid = false;
        } else if (registerMode && password.length() < MIN_PASSWORD_LENGTH) {
            inputPassword.setError(getString(R.string.error_password_short));
            valid = false;
        }

        return valid;
    }

    private void register(String username, String email, String password) {

        setLoading(true);

        Call<ApiResponse<PlayerData>> call = ApiClient.getApi(this)
                .register(new RegisterRequest(username, email, password));

        activeCall = call;

        call.enqueue(new ApiCallback<PlayerData>(this) {

            @Override
            public void onSuccess(@Nullable PlayerData data, @Nullable String message) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                Helper.showToast(AuthActivity.this, R.string.registration_complete);

                // Account created: log straight in with the same credentials
                login(email, password);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                handleError(error);
            }
        });
    }

    private void login(String email, String password) {

        setLoading(true);

        Call<ApiResponse<AuthData>> call = ApiClient.getApi(this)
                .login(new LoginRequest(email, password));

        activeCall = call;

        call.enqueue(new ApiCallback<AuthData>(this) {

            @Override
            public void onSuccess(@Nullable AuthData data, @Nullable String message) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                if (data == null || data.getToken() == null || data.getPlayer() == null) {
                    setLoading(false);
                    Helper.showToast(AuthActivity.this, R.string.error_unexpected);
                    return;
                }

                onLoggedIn(data);
            }

            @Override
            public void onError(@NonNull ApiError error) {
                handleError(error);
            }
        });
    }

    private void onLoggedIn(AuthData data) {

        sessionManager.saveLogin(data);

        String username = data.getPlayer().getUsername();

        // The online username becomes the local player name
        SharedPref.getInstance(this).setPlayerName(username);

        // Upload any games that were waiting from an earlier session
        GameSyncManager.getInstance(this).syncPending(null);

        Helper.showToast(this, getString(R.string.welcome_player, username));

        openNextScreen();
    }

    private void handleError(ApiError error) {

        if (isFinishing() || isDestroyed()) {
            return;
        }

        setLoading(false);

        boolean shown = showFieldError(inputUsername, error.getFieldError("username"))
                | showFieldError(inputEmail, error.getFieldError("email"))
                | showFieldError(inputPassword, error.getFieldError("password"));

        if (shown) {
            return;
        }

        String message = error.getMessage();

        if (error.getStatusCode() == 409) {
            if (message.toLowerCase(Locale.ROOT).contains("email")) {
                inputEmail.setError(message);
                return;
            }
            if (message.toLowerCase(Locale.ROOT).contains("username")) {
                inputUsername.setError(message);
                return;
            }
        }

        if (error.isUnauthorized()) {
            inputPassword.setError(message);
            return;
        }

        Helper.showLongToast(this, message);
    }

    private static boolean showFieldError(TextInputLayout layout, @Nullable String message) {

        if (message == null || layout.getVisibility() != View.VISIBLE) {
            return false;
        }

        layout.setError(message);
        return true;
    }

    // ------------------------------------------------------------ helpers

    private void setLoading(boolean loading) {

        this.loading = loading;

        progressAuth.setVisibility(loading ? View.VISIBLE : View.GONE);

        if (loading) {
            btnSubmit.setText("");
        } else {
            btnSubmit.setText(registerMode ? R.string.register : R.string.login);
        }

        Helper.setEnabled(!loading,
                btnSubmit, btnGuest, tvSwitchMode, etUsername, etEmail, etPassword);
    }

    private void clearErrors() {
        inputUsername.setError(null);
        inputEmail.setError(null);
        inputPassword.setError(null);
    }

    private void openNextScreen() {

        if (openedFromSplash) {
            Helper.goTo(this, MainActivity.class, true);
        } else {
            setResult(RESULT_OK);
            finish();
        }
    }

    private void close() {
        Helper.hideKeyboard(this);
        finish();
    }

    private static String text(TextInputEditText editText) {
        return editText.getText() != null
                ? editText.getText().toString().trim()
                : "";
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putBoolean(STATE_REGISTER_MODE, registerMode);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {

        if (activeCall != null) {
            activeCall.cancel();
        }

        super.onDestroy();
    }
}
