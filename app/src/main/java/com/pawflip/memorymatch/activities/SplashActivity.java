package com.pawflip.memorymatch.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.network.SessionManager;
import com.pawflip.memorymatch.utils.Constants;
import com.pawflip.memorymatch.utils.Helper;

public class SplashActivity extends AppCompatActivity {

    private ImageView ivSplashLogo;

    private View splashTextContainer;

    private boolean navigationStarted = false;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Runnable navigationRunnable =
            this::openHomeScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_splash);

        Helper.setupWindowInsets(this, R.id.splashRoot);

        initializeViews();

        startSplashAnimation();
    }

    private void initializeViews() {

        ivSplashLogo = findViewById(R.id.iv_splash_logo);

        splashTextContainer =
                findViewById(R.id.splash_text_container);
    }

    private void startSplashAnimation() {

        animateLogo();

        animateText();
    }

    private void animateLogo() {

        ivSplashLogo.setAlpha(0f);

        ivSplashLogo.setScaleX(0.75f);

        ivSplashLogo.setScaleY(0.75f);

        ivSplashLogo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(
                        Constants.SPLASH_LOGO_ANIMATION_DURATION
                )
                .setInterpolator(
                        new DecelerateInterpolator()
                )
                .start();
    }

    private void animateText() {

        splashTextContainer.setAlpha(0f);

        splashTextContainer.setTranslationY(
                Helper.dpToPx(this, 16)
        );

        splashTextContainer.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(
                        Constants.SPLASH_TEXT_ANIMATION_DELAY
                )
                .setDuration(
                        Constants.SPLASH_TEXT_ANIMATION_DURATION
                )
                .setInterpolator(
                        new DecelerateInterpolator()
                )
                .start();
    }

    private void openHomeScreen() {

        if (navigationStarted
                || isFinishing()
                || isDestroyed()) {

            return;
        }

        navigationStarted = true;

        // First launch: offer login/registration (or "Continue as Guest")
        if (SessionManager.getInstance(this).hasChosenPlayMode()) {

            Helper.goTo(
                    this,
                    MainActivity.class,
                    true
            );

        } else {

            Helper.goTo(
                    this,
                    AuthActivity.class,
                    Constants.EXTRA_OPENED_FROM_SPLASH,
                    true
            );

            finish();
        }
    }

    @Override
    protected void onResume() {

        super.onResume();

        handler.removeCallbacks(navigationRunnable);

        if (!navigationStarted) {

            handler.postDelayed(
                    navigationRunnable,
                    Constants.SPLASH_DURATION
            );
        }
    }

    @Override
    protected void onPause() {

        handler.removeCallbacks(navigationRunnable);

        super.onPause();
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        if (ivSplashLogo != null) {

            ivSplashLogo.animate().cancel();
        }

        if (splashTextContainer != null) {

            splashTextContainer.animate().cancel();
        }

        super.onDestroy();
    }
}