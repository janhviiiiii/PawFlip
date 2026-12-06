package com.pawflip.memorymatch.activities;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.models.Difficulty;
import com.pawflip.memorymatch.utils.Constants;
import com.pawflip.memorymatch.utils.Helper;

public class AboutActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private Button btnPlayNow;

    private TextView tvAppVersion;

    private TextView tvEasyDetails;
    private TextView tvMediumDetails;
    private TextView tvHardDetails;

    private TextView tvCorrectMatch;
    private TextView tvIncorrectMatch;

    private TextView tvThreeStars;
    private TextView tvTwoStars;
    private TextView tvOneStar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_about);

        Helper.setupWindowInsets(this, R.id.aboutRoot);

        initializeViews();

        setupClickListeners();

        displayAppInformation();
    }

    private void initializeViews() {

        btnBack = findViewById(R.id.btn_back);
        btnPlayNow = findViewById(R.id.btn_play_now);

        tvAppVersion = findViewById(R.id.tv_app_version);

        tvEasyDetails = findViewById(R.id.tv_easy_details);
        tvMediumDetails = findViewById(R.id.tv_medium_details);
        tvHardDetails = findViewById(R.id.tv_hard_details);

        tvCorrectMatch = findViewById(R.id.tv_correct_match);
        tvIncorrectMatch = findViewById(R.id.tv_incorrect_match);

        tvThreeStars = findViewById(R.id.tv_three_stars);
        tvTwoStars = findViewById(R.id.tv_two_stars);
        tvOneStar = findViewById(R.id.tv_one_star);
    }

    private void setupClickListeners() {

        btnBack.setOnClickListener(
                view -> Helper.goBack(this)
        );

        btnPlayNow.setOnClickListener(
                view -> Helper.goTo(
                        this,
                        LevelSelectionActivity.class,
                        true
                )
        );
    }

    private void displayAppInformation() {

        displayAppVersion();

        displayDifficultyDetails();

        displayScoringRules();

        displayStarRatings();
    }

    private void displayAppVersion() {

        try {

            PackageInfo packageInfo =
                    getPackageManager().getPackageInfo(
                            getPackageName(),
                            0
                    );

            if (packageInfo.versionName != null) {

                tvAppVersion.setText(
                        getString(
                                R.string.about_version,
                                packageInfo.versionName
                        )
                );

            } else {

                Helper.hide(tvAppVersion);
            }

        } catch (PackageManager.NameNotFoundException e) {

            Helper.hide(tvAppVersion);
        }
    }

    private void displayDifficultyDetails() {

        displayLevelDetails(
                tvEasyDetails,
                Difficulty.EASY
        );

        displayLevelDetails(
                tvMediumDetails,
                Difficulty.MEDIUM
        );

        displayLevelDetails(
                tvHardDetails,
                Difficulty.HARD
        );
    }

    private void displayLevelDetails(
            TextView textView,
            Difficulty difficulty
    ) {

        textView.setText(
                getString(
                        R.string.about_level_details,
                        difficulty.getColumns(),
                        difficulty.getRows(),
                        difficulty.getTotalCards(),
                        difficulty.getTotalPairs()
                )
        );
    }

    private void displayScoringRules() {

        tvCorrectMatch.setText(
                getString(
                        R.string.about_correct_match,
                        Constants.POINTS_PER_MATCH
                )
        );

        tvIncorrectMatch.setText(
                getString(
                        R.string.about_incorrect_match,
                        Constants.MISMATCH_PENALTY
                )
        );
    }

    private void displayStarRatings() {

        tvThreeStars.setText(
                getString(R.string.about_three_stars)
                        .replace("%%", "%")
        );

        tvTwoStars.setText(
                getString(R.string.about_two_stars)
                        .replace("%%", "%")
        );

        tvOneStar.setText(
                getString(R.string.about_one_star)
                        .replace("%%", "%")
        );
    }
}