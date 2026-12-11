package com.pawflip.memorymatch;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.pawflip.memorymatch.network.GameSyncManager;
import com.pawflip.memorymatch.utils.SharedPref;
import com.pawflip.memorymatch.utils.SoundManager;

public class PawFlipApplication extends Application
        implements DefaultLifecycleObserver {

    private SoundManager soundManager;

    @Override
    public void onCreate() {

        super.onCreate();

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
        );

        SharedPref.getInstance(this);

        soundManager = SoundManager.getInstance(this);

        ProcessLifecycleOwner.get()
                .getLifecycle()
                .addObserver(this);

        // Upload games that could not be sent last time (no-op for guests)
        GameSyncManager.getInstance(this).syncPending(null);
    }

    @Override
    public void onStart(@NonNull LifecycleOwner owner) {

        soundManager.startMusic();
    }

    @Override
    public void onStop(@NonNull LifecycleOwner owner) {

        soundManager.pauseMusic();
    }
}