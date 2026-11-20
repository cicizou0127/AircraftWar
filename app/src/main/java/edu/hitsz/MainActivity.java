package edu.hitsz;

import android.os.Bundle;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;

import edu.hitsz.application.EasyGame;

/**
 * 程序入口：Android 版不再使用 XML 布局，
 * 直接把 EasyGame（继承自 SurfaceView 的游戏视图）设为内容视图。
 */
public class MainActivity extends AppCompatActivity {

    private EasyGame game;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 全屏 + 常亮：游戏中不显示状态栏，也不会因为无操作而锁屏
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        // 默认使用简单模式（难度选择页面留给实验三）
        game = new EasyGame(this);
        setContentView(game);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 从后台回到前台时，SurfaceView 会重新 surfaceCreated，游戏线程自动重启
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        game = null;
    }
}
