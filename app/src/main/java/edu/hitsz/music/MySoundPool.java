package edu.hitsz.music;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.util.Log;

import java.util.HashMap;
import java.util.Map;

import edu.hitsz.R;

/**
 * 游戏短音效管理类。
 * SoundPool 只负责加载和播放短音效，不处理背景音乐。
 */
public class MySoundPool {

    private static final String TAG = "MySoundPool";

    private final Context appContext;
    private final Map<Integer, Boolean> loadedSounds = new HashMap<>();

    private SoundPool soundPool;
    private boolean musicEnabled;

    private int bulletHitSoundId;
    private int supplySoundId;
    private int bombSoundId;
    private int gameOverSoundId;

    public MySoundPool(Context context, boolean musicEnabled) {
        this.appContext = context.getApplicationContext();
        this.musicEnabled = musicEnabled;

        createSoundPool();
        loadSounds();
    }

    private void createSoundPool() {
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(6)
                .setAudioAttributes(audioAttributes)
                .build();

        soundPool.setOnLoadCompleteListener(
                (pool, sampleId, status) -> {
                    if (status == 0) {
                        loadedSounds.put(sampleId, true);
                        Log.d(TAG, "音效加载完成，soundId=" + sampleId);
                    } else {
                        Log.w(TAG, "音效加载失败，soundId=" + sampleId
                                + "，status=" + status);
                    }
                }
        );
    }

    private void loadSounds() {
        bulletHitSoundId = loadSound(R.raw.bullet_hit);
        supplySoundId = loadSound(R.raw.get_supply);
        bombSoundId = loadSound(R.raw.bomb_explosion);
        gameOverSoundId = loadSound(R.raw.game_over);
    }

    private int loadSound(int resourceId) {
        int soundId = soundPool.load(appContext, resourceId, 1);
        loadedSounds.put(soundId, false);
        return soundId;
    }

    public void playHit() {
        playSound(bulletHitSoundId);
    }

    public void playSupply() {
        playSound(supplySoundId);
    }

    public void playBomb() {
        playSound(bombSoundId);
    }

    public void playGameOver() {
        playSound(gameOverSoundId);
    }

    private synchronized void playSound(int soundId) {
        if (!musicEnabled || soundPool == null) {
            return;
        }

        Boolean loaded = loadedSounds.get(soundId);
        if (loaded == null || !loaded) {
            Log.d(TAG, "音效尚未加载完成，soundId=" + soundId);
            return;
        }

        soundPool.play(
                soundId,
                1.0f,
                1.0f,
                1,
                0,
                1.0f
        );
    }

    public synchronized void setMusicEnabled(boolean musicEnabled) {
        this.musicEnabled = musicEnabled;

        if (soundPool == null) {
            return;
        }

        if (musicEnabled) {
            soundPool.autoResume();
        } else {
            soundPool.autoPause();
        }
    }

    public synchronized void pauseAll() {
        if (soundPool != null) {
            soundPool.autoPause();
        }
    }

    public synchronized void resumeAll() {
        if (soundPool != null && musicEnabled) {
            soundPool.autoResume();
        }
    }

    public synchronized void release() {
        if (soundPool != null) {
            soundPool.setOnLoadCompleteListener(null);
            soundPool.release();
            soundPool = null;
        }

        loadedSounds.clear();
    }
}
