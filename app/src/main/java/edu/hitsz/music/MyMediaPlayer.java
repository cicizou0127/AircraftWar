package edu.hitsz.music;

import android.content.Context;
import android.media.MediaPlayer;

import edu.hitsz.R;

/**
 * 背景音乐管理类：
 * 1. MediaPlayer 只负责较长的 BGM；
 * 2. 普通 BGM 与 Boss BGM 不会同时播放；
 * 3. 统一处理暂停、恢复和释放。
 */
public class MyMediaPlayer {

    private final Context appContext;

    private MediaPlayer normalPlayer;
    private MediaPlayer bossPlayer;

    private boolean musicEnabled;
    private boolean bossMode = false;

    public MyMediaPlayer(Context context, boolean musicEnabled) {
        this.appContext = context.getApplicationContext();
        this.musicEnabled = musicEnabled;
    }

    /**
     * 开始或恢复普通背景音乐。
     */
    public synchronized void startBgm() {
        if (!musicEnabled || bossMode) {
            return;
        }

        if (normalPlayer == null) {
            normalPlayer = createLoopingPlayer(R.raw.bgm);
        }

        startPlayer(normalPlayer);
    }

    /**
     * Boss 出现：暂停普通 BGM，播放 Boss BGM。
     */
    public synchronized void playBossBgm() {
        bossMode = true;

        pausePlayer(normalPlayer);

        if (!musicEnabled) {
            return;
        }

        if (bossPlayer == null) {
            bossPlayer = createLoopingPlayer(R.raw.bgm_boss);
        }

        startPlayer(bossPlayer);
    }

    /**
     * Boss 被击毁或重新开始游戏：释放 Boss BGM，恢复普通 BGM。
     */
    public synchronized void restartBgm() {
        bossMode = false;

        releasePlayer(bossPlayer);
        bossPlayer = null;

        startBgm();
    }

    /**
     * Activity 进入后台时暂停当前 BGM。
     */
    public synchronized void pauseBgm() {
        if (bossMode) {
            pausePlayer(bossPlayer);
        } else {
            pausePlayer(normalPlayer);
        }
    }

    /**
     * Activity 返回前台时，根据当前状态恢复 BGM。
     */
    public synchronized void resumeBgm() {
        if (!musicEnabled) {
            return;
        }

        if (bossMode) {
            if (bossPlayer == null) {
                bossPlayer = createLoopingPlayer(R.raw.bgm_boss);
            }
            startPlayer(bossPlayer);
        } else {
            startBgm();
        }
    }

    /**
     * 游戏结束或关闭音乐时，停止并释放两个播放器。
     * 保留 bossMode，方便重新开启音乐后恢复到正确状态。
     */
    public synchronized void stopAll() {
        releasePlayer(normalPlayer);
        releasePlayer(bossPlayer);

        normalPlayer = null;
        bossPlayer = null;
    }

    public synchronized void setMusicEnabled(boolean musicEnabled) {
        if (this.musicEnabled == musicEnabled) {
            return;
        }

        this.musicEnabled = musicEnabled;

        if (musicEnabled) {
            resumeBgm();
        } else {
            stopAll();
        }
    }

    /**
     * 游戏页面彻底销毁时调用。
     */
    public synchronized void release() {
        stopAll();
        bossMode = false;
    }

    private MediaPlayer createLoopingPlayer(int resourceId) {
        MediaPlayer player = MediaPlayer.create(appContext, resourceId);

        if (player != null) {
            player.setLooping(true);
        }

        return player;
    }

    private void startPlayer(MediaPlayer player) {
        if (player != null && !player.isPlaying()) {
            player.start();
        }
    }

    private void pausePlayer(MediaPlayer player) {
        if (player != null && player.isPlaying()) {
            player.pause();
        }
    }

    private void releasePlayer(MediaPlayer player) {
        if (player == null) {
            return;
        }

        try {
            player.stop();
        } catch (IllegalStateException ignored) {
            // 已经停止或状态异常时，仍然继续释放资源
        }

        player.release();
    }
}
