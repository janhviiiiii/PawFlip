package com.pawflip.memorymatch.utils;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.util.Log;

import androidx.annotation.RawRes;

import com.pawflip.memorymatch.R;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class SoundManager {

    private static final String TAG = "PawFlip_Audio";

    public enum SoundEffect {

        CLICK(R.raw.sound_click),
        FLIP(R.raw.sound_flip),
        MATCH(R.raw.sound_match),
        MISMATCH(R.raw.sound_mismatch),
        WIN(R.raw.sound_win);

        private final int resourceId;

        SoundEffect(@RawRes int resourceId) {
            this.resourceId = resourceId;
        }

        @RawRes
        public int getResourceId() {
            return resourceId;
        }
    }

    private static SoundManager instance;

    private final Context context;
    private final SharedPref sharedPref;

    private SoundPool soundPool;
    private MediaPlayer musicPlayer;

    private final Map<SoundEffect, Integer> soundIds =
            new EnumMap<>(SoundEffect.class);

    private final Set<Integer> loadedSounds =
            new HashSet<>();

    private SoundManager(Context context) {

        this.context = context.getApplicationContext();

        sharedPref = SharedPref.getInstance(this.context);

        initializeSoundPool();
    }

    public static synchronized SoundManager getInstance(
            Context context
    ) {

        if (instance == null) {
            instance = new SoundManager(context);
        }

        return instance;
    }

    private void initializeSoundPool() {

        AudioAttributes attributes =
                new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(
                                AudioAttributes.CONTENT_TYPE_SONIFICATION
                        )
                        .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attributes)
                .build();

        soundPool.setOnLoadCompleteListener(
                (pool, sampleId, status) -> {

                    if (status == 0) {

                        loadedSounds.add(sampleId);

                        Log.d(
                                TAG,
                                "Sound loaded: " + sampleId
                        );

                    } else {

                        Log.e(
                                TAG,
                                "Sound loading failed. ID: "
                                        + sampleId
                                        + ", Status: "
                                        + status
                        );
                    }
                }
        );

        for (SoundEffect effect : SoundEffect.values()) {

            try {

                int soundId = soundPool.load(
                        context,
                        effect.getResourceId(),
                        1
                );

                if (soundId != 0) {

                    soundIds.put(effect, soundId);

                    Log.d(
                            TAG,
                            "Loading " + effect.name()
                                    + ", ID: " + soundId
                    );

                } else {

                    Log.e(
                            TAG,
                            "Unable to load " + effect.name()
                    );
                }

            } catch (Exception e) {

                Log.e(
                        TAG,
                        "Error loading " + effect.name(),
                        e
                );
            }
        }
    }

    public boolean hasMusicAsset() {
        return R.raw.background_music != 0;
    }

    public boolean hasSoundAssets() {
        return !soundIds.isEmpty();
    }

    public boolean areSoundsReady() {

        return loadedSounds.size()
                == SoundEffect.values().length;
    }

    public void playSound(SoundEffect effect) {

        if (!sharedPref.isSoundEnabled()) {

            Log.d(TAG, "Sound effects disabled");
            return;
        }

        if (soundPool == null) {

            Log.e(TAG, "SoundPool is not initialized");
            return;
        }

        Integer soundId = soundIds.get(effect);

        if (soundId == null) {

            Log.e(
                    TAG,
                    "Sound ID missing: " + effect.name()
            );

            return;
        }

        if (!loadedSounds.contains(soundId)) {

            Log.w(
                    TAG,
                    "Sound not loaded: " + effect.name()
            );

            return;
        }

        float volume = Constants.SOUND_EFFECT_VOLUME;

        int streamId = soundPool.play(
                soundId,
                volume,
                volume,
                1,
                0,
                1.0f
        );

        if (streamId == 0) {

            Log.e(
                    TAG,
                    "Playback failed: " + effect.name()
            );

        } else {

            Log.d(
                    TAG,
                    "Playing " + effect.name()
                            + ", Stream ID: " + streamId
                            + ", Volume: " + volume
            );
        }
    }

    public void startMusic() {

        if (!sharedPref.isMusicEnabled()) {
            return;
        }

        if (musicPlayer == null) {

            musicPlayer = MediaPlayer.create(
                    context,
                    R.raw.background_music
            );

            if (musicPlayer == null) {

                Log.e(TAG, "Background music creation failed");
                return;
            }

            musicPlayer.setLooping(true);

            musicPlayer.setVolume(
                    Constants.BACKGROUND_MUSIC_VOLUME,
                    Constants.BACKGROUND_MUSIC_VOLUME
            );
        }

        if (!musicPlayer.isPlaying()) {
            musicPlayer.start();
        }
    }

    public void pauseMusic() {

        if (musicPlayer != null
                && musicPlayer.isPlaying()) {

            musicPlayer.pause();
        }
    }

    public void stopMusic() {

        if (musicPlayer != null) {

            musicPlayer.release();
            musicPlayer = null;
        }
    }

    public void updateMusicPreference() {

        if (sharedPref.isMusicEnabled()) {

            startMusic();

        } else {

            pauseMusic();
        }
    }

    public void playClick() {
        playSound(SoundEffect.CLICK);
    }

    public void playFlip() {
        playSound(SoundEffect.FLIP);
    }

    public void playMatch() {
        playSound(SoundEffect.MATCH);
    }

    public void playMismatch() {
        playSound(SoundEffect.MISMATCH);
    }

    public void playWin() {
        playSound(SoundEffect.WIN);
    }
}