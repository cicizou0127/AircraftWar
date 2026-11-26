package edu.hitsz;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Toast;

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
    private Handler gameHandler;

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

        initGameHandler();
        game.setGameHandler(gameHandler);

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

    private void initGameHandler() {
        gameHandler = new Handler(
                Looper.getMainLooper(),
                this::handleGameMessage
        );
    }

    private boolean handleGameMessage(Message message) {
        if (message.what != BaseGame.MSG_GAME_OVER) {
            return false;
        }

        int finalScore = message.arg1;

        Log.d(TAG, "收到游戏结束消息，难度：" + difficulty
                + "，最终得分：" + finalScore);

        Toast.makeText(
                this,
                "游戏结束，得分：" + finalScore,
                Toast.LENGTH_LONG
        ).show();

        // 下一任务在这里保存成绩并跳转到排行榜页面。
        return true;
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
            game.setGameHandler(null);
            game.releaseAudio();
            game = null;
        }

        if (gameHandler != null) {
            gameHandler.removeCallbacksAndMessages(null);
            gameHandler = null;
        }

        super.onDestroy();
    }
}
