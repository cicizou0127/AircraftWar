package edu.hitsz;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.WindowManager;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import edu.hitsz.application.BaseGame;
import edu.hitsz.application.EasyGame;
import edu.hitsz.application.HardGame;
import edu.hitsz.application.NormalGame;
import edu.hitsz.dao.DaoFactory;
import edu.hitsz.dao.ScoreRecord;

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

        showSaveScoreDialog(finalScore);
        return true;
    }

    /** 游戏结束：弹窗输入昵称，保存成绩后跳到排行榜 */
    private void showSaveScoreDialog(int finalScore) {
        EditText input = new EditText(this);
        input.setHint("请输入昵称");
        input.setSingleLine(true);

        //这是建造者模式（Builder）+ 链式调用
        // 每个 setXxx 都返回 Builder 自己，所以能一路点下去，最后 show() 才真正弹出来。
        // 两个按钮的回调也是 Lambda。setCancelable(false) 防止用户点外面把弹窗关掉、导致“既没保存也没跳转”的状态。
        new AlertDialog.Builder(this)
                .setTitle("游戏结束，得分 " + finalScore)
                .setMessage("留个昵称，把成绩记到排行榜：")
                .setView(input)
                .setCancelable(false)
                .setPositiveButton("保存并看排行榜", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        name = "匿名玩家";
                    }
                    saveScore(name, finalScore);
                    goToRank();
                })
                .setNegativeButton("不保存", (dialog, which) -> goToRank())
                .show();
    }

    /** 组装一条成绩记录并写入数据源 */
    private void saveScore(String name, int finalScore) {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());   // 当前时间，格式化成字符串

        ScoreRecord record = new ScoreRecord(name, finalScore, time, difficulty);
        DaoFactory.getScoreDao(this).addRecord(record);
    }

    private void goToRank() {
        // 带上本局难度，排行榜页面据此只显示该模式的成绩
        Intent intent = new Intent(this, RankActivity.class);
        intent.putExtra(RankActivity.EXTRA_DIFFICULTY, difficulty);
        startActivity(intent);
        finish();  // 从游戏页跳到排行榜后，把游戏页从返回栈里去掉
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
