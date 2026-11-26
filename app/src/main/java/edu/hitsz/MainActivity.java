package edu.hitsz;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private static final String PREFS_NAME = "game_settings";
    private static final String KEY_MUSIC_ENABLED = "music_enabled";

    private SharedPreferences preferences;
    private SwitchCompat switchMusic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        switchMusic = findViewById(R.id.switchMusic);

        // 默认开启音乐；之后读取用户保存的开关状态
        boolean musicEnabled = preferences.getBoolean(KEY_MUSIC_ENABLED, true);
        switchMusic.setChecked(musicEnabled);

        // 用户切换开关时保存状态
        switchMusic.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit()
                    .putBoolean(KEY_MUSIC_ENABLED, isChecked)
                    .apply();

            Log.d(TAG, "音乐开关：" + isChecked);
        });

        findViewById(R.id.btnEasy).setOnClickListener(v -> {
            onDifficultySelected("easy", "简单模式");
        });

        findViewById(R.id.btnNormal).setOnClickListener(v -> {
            onDifficultySelected("normal", "普通模式");
        });

        findViewById(R.id.btnHard).setOnClickListener(v -> {
            onDifficultySelected("hard", "困难模式");
        });
    }

    private void onDifficultySelected(String difficulty, String difficultyName) {
        boolean musicEnabled = switchMusic.isChecked();

        Log.d(TAG, "选择难度：" + difficulty
                + "，音乐开关：" + musicEnabled);

        Toast.makeText(
                this,
                "已选择" + difficultyName
                        + "，音乐" + (musicEnabled ? "开启" : "关闭"),
                Toast.LENGTH_SHORT
        ).show();

        // 下一任务在这里创建 Intent，跳转到 GameActivity。
        // 当前任务只验证难度按钮和音乐开关。
    }
}
