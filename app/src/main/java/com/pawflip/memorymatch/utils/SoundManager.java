package com.pawflip.memorymatch.utils;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import com.pawflip.memorymatch.R;
public final class SoundManager {

    public enum SoundEffect {

        CLICK("sound_click"),
        FLIP("sound_flip"),
        MATCH("sound_match"),
        MISMATCH("sound_mismatch"),
        WIN("sound_win");

        private final String resourceName;

        SoundEffect(String resourceName) {
            this.resourceName = resourceName;
        }

        public String getResourceName() {
            return resourceName;
        }
    }

    private static SoundManager instance;

    private final Context context;

    private final SharedPref sharedPref;

    private SoundPool soundPool;

    private MediaPlayer musicPlayer;

    private final Map<SoundEffect, Integer> soundIds =
            new HashMap<>();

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
                        .setUsage(
                                AudioAttributes.USAGE_GAME
                        )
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
                    }
                }
        );

        for (SoundEffect effect : SoundEffect.values()) {

            int resourceId = findRawResource(
                    effect.getResourceName()
            );

            if (resourceId != 0) {

                int soundId = soundPool.load(
                        context,
                        resourceId,
                        1
                );

                if (soundId != 0) {

                    soundIds.put(effect, soundId);
                }
            }
        }
    }

    private int findRawResource(String resourceName) {

        return context.getResources().getIdentifier(
                resourceName,
                "raw",
                context.getPackageName()
        );
    }

    public boolean hasMusicAsset() {

        return findRawResource(
                "background_music"
        ) != 0;
    }

    public boolean hasSoundAssets() {

        return !soundIds.isEmpty();
    }

    public void playSound(SoundEffect effect) {

        if (!sharedPref.isSoundEnabled()
                || soundPool == null) {
            return;
        }

        Integer soundId = soundIds.get(effect);

        if (soundId == null
                || !loadedSounds.contains(soundId)) {
            return;
        }

        soundPool.play(
                soundId,
                Constants.SOUND_EFFECT_VOLUME,
                Constants.SOUND_EFFECT_VOLUME,
                1,
                0,
                1.0f
        );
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