package edu.hitsz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    public static final String EXTRA_DIFFICULTY =
            "edu.hitsz.extra.DIFFICULTY";
    public static final String EXTRA_MUSIC_ENABLED =
            "edu.hitsz.extra.MUSIC_ENABLED";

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
            onDifficultySelected("easy");
        });

        findViewById(R.id.btnNormal).setOnClickListener(v -> {
            onDifficultySelected("normal");
        });

        findViewById(R.id.btnHard).setOnClickListener(v -> {
            onDifficultySelected("hard");
        });
    }

    private void onDifficultySelected(String difficulty) {
        boolean musicEnabled = switchMusic.isChecked();

        Log.d(TAG, "选择难度：" + difficulty
                + "，音乐开关：" + musicEnabled);

        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(EXTRA_DIFFICULTY, difficulty);
        intent.putExtra(EXTRA_MUSIC_ENABLED, musicEnabled);
        startActivity(intent);
    }
}
