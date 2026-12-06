package com.pawflip.memorymatch.utils;

import android.Manifest;
import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

import androidx.annotation.RequiresPermission;

public final class VibrationManager {

    private VibrationManager() {
    }

    @SuppressWarnings("deprecation")
    private static Vibrator getVibrator(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            VibratorManager manager =
                    (VibratorManager) context.getSystemService(
                            Context.VIBRATOR_MANAGER_SERVICE
                    );

            return manager != null
                    ? manager.getDefaultVibrator()
                    : null;
        }

        return (Vibrator) context.getSystemService(
                Context.VIBRATOR_SERVICE
        );
    }

    @SuppressWarnings("deprecation")
    @RequiresPermission(Manifest.permission.VIBRATE)
    public static void vibrate(Context context, long duration) {

        if (duration <= 0) {
            return;
        }

        if (!SharedPref.getInstance(context).isVibrationEnabled()) {
            return;
        }

        Vibrator vibrator = getVibrator(context);

        if (vibrator == null || !vibrator.hasVibrator()) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            vibrator.vibrate(
                    VibrationEffect.createOneShot(
                            duration,
                            VibrationEffect.DEFAULT_AMPLITUDE
                    )
            );

        } else {

            vibrator.vibrate(duration);
        }
    }

    @SuppressWarnings("deprecation")
    @RequiresPermission(Manifest.permission.VIBRATE)
    public static void vibratePattern(Context context, long[] pattern) {

        if (!SharedPref.getInstance(context).isVibrationEnabled()) {
            return;
        }

        if (pattern == null || pattern.length < 2) {
            return;
        }

        boolean hasVibration = false;

        for (int i = 0; i < pattern.length; i++) {

            if (pattern[i] < 0) {
                return;
            }

            if (i % 2 != 0 && pattern[i] > 0) {
                hasVibration = true;
            }
        }

        if (!hasVibration) {
            return;
        }

        Vibrator vibrator = getVibrator(context);

        if (vibrator == null || !vibrator.hasVibrator()) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            vibrator.vibrate(
                    VibrationEffect.createWaveform(pattern, -1)
            );

        } else {

            vibrator.vibrate(pattern, -1);
        }
    }

    @RequiresPermission(Manifest.permission.VIBRATE)
    public static void cardFlip(Context context) {

        vibrate(context, Constants.VIBRATION_FLIP);
    }

    @RequiresPermission(Manifest.permission.VIBRATE)
    public static void match(Context context) {

        vibrate(context, Constants.VIBRATION_MATCH);
    }

    @RequiresPermission(Manifest.permission.VIBRATE)
    public static void mismatch(Context context) {

        vibrate(context, Constants.VIBRATION_MISMATCH);
    }

    @RequiresPermission(Manifest.permission.VIBRATE)
    public static void gameCompleted(Context context) {

        vibratePattern(
                context,
                new long[]{0, 70, 60, 70, 60, 150}
        );
    }

    @RequiresPermission(Manifest.permission.VIBRATE)
    public static void cancel(Context context) {

        Vibrator vibrator = getVibrator(context);

        if (vibrator != null) {
            vibrator.cancel();
        }
    }
}