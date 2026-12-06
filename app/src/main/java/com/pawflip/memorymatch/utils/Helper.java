package com.pawflip.memorymatch.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.Serializable;
import java.util.Locale;
import java.text.DateFormat;
import java.util.Date;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import androidx.appcompat.app.AlertDialog;
import com.pawflip.memorymatch.R;
public final class Helper {

    // Prevent unnecessary object creation
    private Helper() {
    }

    // ACTIVITY NAVIGATION

    // Basic navigation
    public static void goTo(
            Activity activity,
            Class<? extends Activity> destination
    ) {
        goTo(activity, destination, null, 0, false);
    }

    // Navigation with finish current activity
    public static void goTo(
            Activity activity,
            Class<? extends Activity> destination,
            boolean finishCurrent
    ) {
        goTo(activity, destination, null, 0, finishCurrent);
    }

    // Navigation with Intent flags
    public static void goTo(
            Activity activity,
            Class<? extends Activity> destination,
            int flags
    ) {
        goTo(activity, destination, null, flags, false);
    }

    // Navigation with flags and finish
    public static void goTo(
            Activity activity,
            Class<? extends Activity> destination,
            int flags,
            boolean finishCurrent
    ) {
        goTo(activity, destination, null, flags, finishCurrent);
    }

    // Navigation with String parameter
    public static void goTo(
            Activity activity,
            Class<? extends Activity> destination,
            String tag,
            String value
    ) {
        Bundle bundle = new Bundle();
        bundle.putString(tag, value);

        goTo(activity, destination, bundle, 0, false);
    }

    // Navigation with integer parameter
    public static void goTo(
            Activity activity,
            Class<? extends Activity> destination,
            String tag,
            int value
    ) {
        Bundle bundle = new Bundle();
        bundle.putInt(tag, value);

        goTo(activity, destination, bundle, 0, false);
    }

    // Navigation with boolean parameter
    public static void goTo(
            Activity activity,
            Class<? extends Activity> destination,
            String tag,
            boolean value
    ) {
        Bundle bundle = new Bundle();
        bundle.putBoolean(tag, value);

        goTo(activity, destination, bundle, 0, false);
    }

    // Navigation with Serializable object
    public static void goTo(
            Activity activity,
            Class<? extends Activity> destination,
            String tag,
            Serializable value
    ) {
        Bundle bundle = new Bundle();
        bundle.putSerializable(tag, value);

        goTo(activity, destination, bundle, 0, false);
    }

    // Serializable object with flags and finish
    public static void goTo(
            Activity activity,
            Class<? extends Activity> destination,
            String tag,
            Serializable value,
            int flags,
            boolean finishCurrent
    ) {
        Bundle bundle = new Bundle();
        bundle.putSerializable(tag, value);

        goTo(
                activity,
                destination,
                bundle,
                flags,
                finishCurrent
        );
    }

    // Navigation with multiple parameters
    public static void goTo(
            Activity activity,
            Class<? extends Activity> destination,
            Bundle bundle
    ) {
        goTo(activity, destination, bundle, 0, false);
    }

    // Navigation with Bundle and finish
    public static void goTo(
            Activity activity,
            Class<? extends Activity> destination,
            Bundle bundle,
            boolean finishCurrent
    ) {
        goTo(activity, destination, bundle, 0, finishCurrent);
    }

    // Main reusable navigation method
    public static void goTo(
            Activity activity,
            Class<? extends Activity> destination,
            Bundle bundle,
            int flags,
            boolean finishCurrent
    ) {
        Intent intent = new Intent(activity, destination);

        if (bundle != null) {
            intent.putExtras(bundle);
        }

        if (flags != 0) {
            intent.addFlags(flags);
        }

        activity.startActivity(intent);

        if (finishCurrent) {
            activity.finish();
        }
    }

    // Clear previous activities and open destination
    public static void goToAndClearTask(
            Activity activity,
            Class<? extends Activity> destination
    ) {
        goTo(
                activity,
                destination,
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK,
                true
        );
    }

    // Close current activity
    public static void goBack(Activity activity) {
        activity.finish();
    }

    // RECEIVE INTENT DATA

    public static String getStringExtra(
            Activity activity,
            String tag,
            String defaultValue
    ) {
        String value = activity.getIntent().getStringExtra(tag);

        return value != null ? value : defaultValue;
    }

    public static int getIntExtra(
            Activity activity,
            String tag,
            int defaultValue
    ) {
        return activity.getIntent()
                .getIntExtra(tag, defaultValue);
    }

    public static boolean getBooleanExtra(
            Activity activity,
            String tag,
            boolean defaultValue
    ) {
        return activity.getIntent()
                .getBooleanExtra(tag, defaultValue);
    }

    // API 24+ compatible Serializable retrieval
    @SuppressWarnings("deprecation")
    public static <T extends Serializable> T getSerializableExtra(
            Activity activity,
            String tag,
            Class<T> type
    ) {
        Intent intent = activity.getIntent();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return intent.getSerializableExtra(tag, type);
        }

        Serializable value = intent.getSerializableExtra(tag);

        if (type.isInstance(value)) {
            return type.cast(value);
        }

        return null;
    }

    // Serializable retrieval with default value
    public static <T extends Serializable> T getSerializableExtra(
            Activity activity,
            String tag,
            Class<T> type,
            T defaultValue
    ) {
        T value = getSerializableExtra(activity, tag, type);

        return value != null ? value : defaultValue;
    }

    // TOAST MESSAGES

    public static void showToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    public static void showToast(Context context, @StringRes int messageRes) {
        showToast(context, context.getString(messageRes));
    }

    public static void showLongToast(
            Context context,
            String message
    ) {
        Toast.makeText(
                context,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    // WINDOW INSETS

    public static void setupWindowInsets(
            Activity activity,
            int rootViewId
    ) {
        View root = activity.findViewById(rootViewId);

        if (root == null) {
            throw new IllegalArgumentException(
                    "Root view not found: " + rootViewId
            );
        }

        setupWindowInsets(root);
    }

    public static void setupWindowInsets(View root) {

        // Preserve existing XML padding
        final int initialLeft = root.getPaddingLeft();
        final int initialTop = root.getPaddingTop();
        final int initialRight = root.getPaddingRight();
        final int initialBottom = root.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (view, windowInsets) -> {

                    Insets insets = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                    );

                    view.setPadding(
                            initialLeft + insets.left,
                            initialTop + insets.top,
                            initialRight + insets.right,
                            initialBottom + insets.bottom
                    );

                    return windowInsets;
                }
        );

        ViewCompat.requestApplyInsets(root);
    }

    // VIEW VISIBILITY
    public static void show(View... views) {
        for (View view : views) {
            view.setVisibility(View.VISIBLE);
        }
    }

    public static void hide(View... views) {
        for (View view : views) {
            view.setVisibility(View.GONE);
        }
    }

    public static void invisible(View... views) {
        for (View view : views) {
            view.setVisibility(View.INVISIBLE);
        }
    }

    public static void setEnabled(boolean enabled, View... views) {
        for (View view : views) {
            view.setEnabled(enabled);
        }
    }

    // DIMENSION CONVERSION
    public static int dpToPx(Context context, float dp) {
        float density = context.getResources()
                .getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    public static float pxToDp(Context context, float px) {
        float density = context.getResources().getDisplayMetrics().density;
        return px / density;
    }

    // TIME FORMATTING
    public static String formatTime(long totalSeconds) {

        totalSeconds = Math.max(0, totalSeconds);

        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        if (hours > 0) {
            return String.format(
                    Locale.getDefault(), "%02d:%02d:%02d",
                    hours, minutes, seconds);
        }

        return String.format(
                Locale.getDefault(),
                "%02d:%02d",
                minutes,
                seconds
        );
    }
    // STRING VALIDATION

    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static String formatDate(long timestamp) {

        DateFormat dateFormat = DateFormat.getDateInstance(
                DateFormat.MEDIUM
        );

        return dateFormat.format(new Date(timestamp));
    }

    public static String formatStars(int stars) {

        int rating = Math.max(0, Math.min(3, stars));

        StringBuilder result = new StringBuilder();

        for (int i = 1; i <= 3; i++) {

            result.append(
                    i <= rating ? "★" : "☆"
            );
        }

        return result.toString();
    }

    public static void hideKeyboard(Activity activity) {

        View focusedView = activity.getCurrentFocus();

        if (focusedView == null) {
            return;
        }

        InputMethodManager inputMethodManager =
                (InputMethodManager) activity.getSystemService(
                        Context.INPUT_METHOD_SERVICE
                );

        if (inputMethodManager != null) {

            inputMethodManager.hideSoftInputFromWindow(
                    focusedView.getWindowToken(),
                    0
            );
        }

        focusedView.clearFocus();
    }

    public static String getAppVersion(Context context) {

        try {

            PackageInfo packageInfo =
                    context.getPackageManager()
                            .getPackageInfo(
                                    context.getPackageName(),
                                    0
                            );

            return packageInfo.versionName != null
                    ? packageInfo.versionName
                    : "Unknown";

        } catch (PackageManager.NameNotFoundException e) {

            return "Unknown";
        }
    }

    public static void closeApp(Activity activity) {

        activity.finishAndRemoveTask();
    }

    public static void showExitDialog(Activity activity) {

        new AlertDialog.Builder(activity)
                .setTitle(R.string.exit_app_title)
                .setMessage(R.string.exit_app_message)
                .setIcon(R.drawable.ic_paw)
                .setPositiveButton(
                        R.string.exit_app,
                        (dialog, which) -> closeApp(activity)
                )
                .setNegativeButton(
                        R.string.cancel,
                        (dialog, which) -> dialog.dismiss()
                )
                .show();
    }

}