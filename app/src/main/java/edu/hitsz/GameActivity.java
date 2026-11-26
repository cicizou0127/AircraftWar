package edu.hitsz;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;

import edu.hitsz.application.BaseGame;
import edu.hitsz.application.EasyGame;
import edu.hitsz.application.HardGame;
import edu.hitsz.application.NormalGame;

/**
 * 游戏页面：接收主页面传递的难度和音乐开关，
 * 创建对应的游戏 SurfaceView。
 */
public class GameActivity extends AppCompatActivity {

    private static final String TAG = "GameActivity";

    private BaseGame game;
    private String difficulty;
    private boolean musicEnabled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 游戏页面保持全屏和屏幕常亮
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );

        receiveParameters();
        createGame();

        game.initMediaPlayer(musicEnabled);
        game.initSoundPool(musicEnabled);

        setContentView(game);

        Log.d(TAG, "进入游戏，难度：" + difficulty
                + "，音乐开关：" + musicEnabled);
    }

    /**
     * 接收 MainActivity 通过 Intent 传递的数据。
     */
    private void receiveParameters() {
        Intent intent = getIntent();

        difficulty = intent.getStringExtra(
                MainActivity.EXTRA_DIFFICULTY
        );

        // 没有传递难度时，默认使用简单模式
        if (difficulty == null) {
            difficulty = "easy";
        }

        // 没有传递开关状态时，默认开启音乐
        musicEnabled = intent.getBooleanExtra(
                MainActivity.EXTRA_MUSIC_ENABLED,
                true
        );
    }

    /**
     * 根据难度创建对应的游戏对象。
     */
    private void createGame() {
        switch (difficulty) {
            case "normal":
                game = new NormalGame(this);
                break;

            case "hard":
                game = new HardGame(this);
                break;

            case "easy":
            default:
                game = new EasyGame(this);
                break;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (game != null) {
            game.pauseAudio();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (game != null) {
            game.resumeAudio();
        }
    }

    @Override
    protected void onDestroy() {
        if (game != null) {
            game.releaseAudio();
            game = null;
        }

        super.onDestroy();
    }
}
