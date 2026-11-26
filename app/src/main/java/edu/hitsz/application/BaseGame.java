package edu.hitsz.application;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.util.LinkedList;
import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.AceEnemy;
import edu.hitsz.aircraft.AdvancedEnemy;
import edu.hitsz.aircraft.BossEnemy;
import edu.hitsz.aircraft.EliteEnemy;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.factory.PropFactory;
import edu.hitsz.prop.BaseProp;
import edu.hitsz.prop.BombProp;
import edu.hitsz.prop.observer.EnemyObserver;
import edu.hitsz.prop.observer.PropSubject;
import edu.hitsz.music.MyMediaPlayer;
import edu.hitsz.music.MySoundPool;

/**
 * 游戏基类：SurfaceView + 子线程游戏循环。
 * 由 Windows 版的 AbstractGame（模板方法骨架）与 Game（paint 绘制）合并而来，
 * 只替换「画出来」和「收输入」这两层，游戏逻辑本身原样保留。
 */
public abstract class BaseGame extends SurfaceView implements SurfaceHolder.Callback, Runnable {

    private static final String TAG = "BaseGame";
    public static final int MSG_GAME_OVER = 1;

    // ---------------- 线程与画布 ----------------
    private final SurfaceHolder holder;
    private Thread gameThread;
    /** 绘制标志位：surfaceDestroyed 置 false，线程才会退出 */
    private volatile boolean running = false;

    // ---------------- 坐标系 ----------------
    /** 屏幕像素 / 逻辑像素 的缩放比，等比缩放 */
    private float scaleX = 0f;
    private float scaleY = 0f;
    private int backGroundTop = 0;
    protected Bitmap backgroundImage;

    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // ---------------- 游戏对象 ----------------
    protected final HeroAircraft heroAircraft;
    protected final List<AbstractAircraft> enemyAircrafts = new LinkedList<>();
    protected final List<BaseBullet> heroBullets = new LinkedList<>();
    protected final List<BaseBullet> enemyBullets = new LinkedList<>();
    protected final List<BaseProp> props = new LinkedList<>();

    // ---------------- 游戏状态 ----------------
    protected boolean gameOverFlag = false;
    protected int score = 0;
    /** 每帧间隔(ms)，约 25 FPS，与 Windows 版的 40ms 对齐 */
    protected final int timeInterval = 40;

    // ---------------- 模板模式的参数 ----------------
    protected int enemyMaxNumber;
    protected double enemySpawnCycle;
    protected double heroShootCycle;
    protected double enemyShootCycle;
    protected int bossThreshold;

    protected int enemySpawnCounter = 0;
    protected int shootCounter = 0;
    protected int difficultyTimeCounter = 0;
    protected int bossHp = 100;

    private MyMediaPlayer mediaPlayer;
    private MySoundPool soundPool;
    private volatile Handler gameHandler;

    public BaseGame(Context context) {
        super(context);
        this.holder = getHolder();
        this.holder.addCallback(this);
        setFocusable(true);
        this.heroAircraft = HeroAircraft.getSingleton();
    }

    // ================= 生命周期：对应 Windows 版的 action() =================

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        // 图片只解码一次
        ImageManager.init(getContext().getApplicationContext());
        resetGameState();
        initGame();

        if (mediaPlayer != null) {
            mediaPlayer.startBgm();
        }

        running = true;
        gameThread = new Thread(this, "GameThread");
        gameThread.start();
        Log.d(TAG, "surfaceCreated, game thread started");
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        updateScreenMetrics(width, height);
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        // 先置标志位，再 join，确保线程真的结束（PPT 第 24 页「绘制线程没停」的坑）
        running = false;
        boolean retry = true;
        while (retry) {
            try {
                gameThread.join();
                retry = false;
            } catch (InterruptedException e) {
                // 继续等待
            }
        }
        Log.d(TAG, "surfaceDestroyed, game thread stopped");
    }

    /**
     * 取真实宽高，按宽度等比换算：逻辑宽恒为 512，逻辑高随屏幕比例变化。
     * 绝不让 scaleX / scaleY 分别缩放，否则图片会被拉扁。
     */
    private void updateScreenMetrics(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        scaleX = (float) width / GameConfig.DESIGN_WIDTH;
        scaleY = scaleX;
        GameConfig.WINDOW_WIDTH = GameConfig.DESIGN_WIDTH;
        GameConfig.WINDOW_HEIGHT = (int) (height / scaleY);
        Log.d(TAG, "screen=" + width + "x" + height
                + " scale=" + scaleX
                + " logical=" + GameConfig.WINDOW_WIDTH + "x" + GameConfig.WINDOW_HEIGHT);
    }

    // ================= 游戏循环 =================

    @Override
    public void run() {
        while (running) {
            long begin = System.currentTimeMillis();

            if (scaleX <= 0) {
                // 还没收到 surfaceChanged，先让出 CPU，别空转
                try {
                    Thread.sleep(timeInterval);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
                continue;
            }

            if (!gameOverFlag) {
                updateOneFrame();   // 算
            }
            drawFrame();            // 画

            long rest = timeInterval - (System.currentTimeMillis() - begin);
            if (rest > 0) {
                try {
                    Thread.sleep(rest);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    /** 原来 TimerTask.run() 里的一串动作，顺序不变 */
    private void updateOneFrame() {
        difficultyTimeCounter++;

        spawnEnemyAction();          // 抽象方法，子类实现
        updateDifficultyAction();    // 钩子方法，子类可选实现
        shootAction();
        bulletsMoveAction();
        aircraftsMoveAction();
        crashCheckAction();
        postProcessAction();
        checkResultAction();
    }

    // ================= 绘制：对应 Windows 版的 Game.paint() =================

    private void drawFrame() {
        if (scaleX <= 0) {
            return;
        }
        Canvas canvas = null;
        try {
            canvas = holder.lockCanvas();
            if (canvas == null) {
                return;
            }
            synchronized (holder) {
                canvas.save();
                canvas.scale(scaleX, scaleY);   // 之后全部按 512 宽的逻辑坐标绘制

                drawBackground(canvas);

                // 先画子弹，后画飞机，子弹显示在飞机下层（与 Windows 版一致）
                paintImageWithPositionRevised(canvas, enemyBullets);
                paintImageWithPositionRevised(canvas, heroBullets);
                paintImageWithPositionRevised(canvas, enemyAircrafts);
                paintImageWithPositionRevised(canvas, props);

                Bitmap heroBmp = ImageManager.HERO_IMAGE;
                if (heroBmp != null) {
                    canvas.drawBitmap(heroBmp,
                            heroAircraft.getLocationX() - heroBmp.getWidth() / 2f,
                            heroAircraft.getLocationY() - heroBmp.getHeight() / 2f,
                            null);
                }

                paintScoreAndLife(canvas);
                if (gameOverFlag) {
                    paintGameOver(canvas);
                }

                canvas.restore();
            }
        } catch (Exception e) {
            Log.e(TAG, "drawFrame error", e);
        } finally {
            if (canvas != null) {
                holder.unlockCanvasAndPost(canvas);   // 漏了这句就是黑屏
            }
        }
    }

    private void drawBackground(Canvas canvas) {
        if (backgroundImage == null) {
            return;
        }
        // 逻辑高可能大于图片高（长屏手机），按图片高度平铺，避免露黑边
        int bgH = backgroundImage.getHeight();
        for (int y = backGroundTop - bgH; y < GameConfig.WINDOW_HEIGHT; y += bgH) {
            canvas.drawBitmap(backgroundImage, 0, y, null);
        }
        backGroundTop += 1;
        if (backGroundTop >= bgH) {
            backGroundTop = 0;
        }
    }

    private void paintImageWithPositionRevised(Canvas canvas, List<? extends AbstractFlyingObject> objects) {
        for (AbstractFlyingObject object : objects) {
            Bitmap image = object.getImage();
            if (image == null) {
                continue;
            }
            canvas.drawBitmap(image,
                    object.getLocationX() - image.getWidth() / 2f,
                    object.getLocationY() - image.getHeight() / 2f,
                    null);
        }
    }

    private void paintScoreAndLife(Canvas canvas) {
        textPaint.setColor(Color.RED);
        textPaint.setTextSize(22);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        canvas.drawText("SCORE: " + score, 10, 25, textPaint);
        canvas.drawText("LIFE: " + heroAircraft.getHp(), 10, 45, textPaint);
    }

    private void paintGameOver(Canvas canvas) {
        textPaint.setColor(Color.WHITE);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setTextSize(40);
        canvas.drawText("GAME OVER", 140, 400, textPaint);
        textPaint.setTextSize(22);
        canvas.drawText("SCORE: " + score, 190, 440, textPaint);
        canvas.drawText("点击屏幕重新开始", 160, 480, textPaint);
    }

    // ================= 触屏：对应 Windows 版的 HeroController =================

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (scaleX <= 0) {
            return true;
        }
        // 屏幕坐标 → 逻辑坐标（等比缩放，x/y 用同一个 scale）
        float x = event.getX() / scaleX;
        float y = event.getY() / scaleX;

        if (gameOverFlag) {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                restart();
            }
            return true;
        }

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                if (x < 0 || x > GameConfig.WINDOW_WIDTH || y < 0 || y > GameConfig.WINDOW_HEIGHT) {
                    return true;   // 防止超出边界，与 Windows 版一致
                }
                heroAircraft.setLocation(x, y);
                break;
            default:
                break;
        }
        return true;
    }

    private void restart() {
        resetGameState();
        initGame();
        gameOverFlag = false;

        if (mediaPlayer != null) {
            mediaPlayer.restartBgm();
        }

        Log.d(TAG, "restart");
    }

    /** 清空列表 + 复位英雄机（单例，不复位会带着上一局的血量为 0） */
    private void resetGameState() {
        score = 0;
        gameOverFlag = false;
        enemySpawnCounter = 0;
        shootCounter = 0;
        difficultyTimeCounter = 0;
        backGroundTop = 0;
        enemyAircrafts.clear();
        heroBullets.clear();
        enemyBullets.clear();
        props.clear();
        heroAircraft.reset();
    }

    // ================= 以下逻辑从 Windows 版 AbstractGame 原样搬过来 =================

    private void shootAction() {
        shootCounter++;
        if (shootCounter >= heroShootCycle) {
            shootCounter = 0;
            heroBullets.addAll(heroAircraft.shoot());
            for (AbstractAircraft enemy : enemyAircrafts) {
                // 只有 精英/精锐/Ace/Boss 可以射击
                if (enemy instanceof EliteEnemy || enemy instanceof AdvancedEnemy
                        || enemy instanceof AceEnemy || enemy instanceof BossEnemy) {
                    enemyBullets.addAll(enemy.shoot());
                }
            }
        }
    }

    private void bulletsMoveAction() {
        for (BaseBullet bullet : heroBullets) {
            bullet.forward();
        }
        for (BaseBullet bullet : enemyBullets) {
            bullet.forward();
        }
    }

    private void aircraftsMoveAction() {
        for (AbstractAircraft enemyAircraft : enemyAircrafts) {
            enemyAircraft.forward();
        }
        for (BaseProp prop : props) {
            prop.forward();
        }
    }

    /**
     * 碰撞检测：
     * 1. 敌机子弹攻击英雄
     * 2. 英雄子弹攻击 / 撞击敌机，命中计分并掉落道具
     * 3. 英雄获得补给
     * 逻辑与原 Windows 版一致，只把 gameView.xxx() 改成直接调用，并去掉 bossBgmThread。
     */
    private void crashCheckAction() {
        // 敌机子弹攻击英雄机
        for (BaseBullet bullet : enemyBullets) {
            if (bullet.notValid()) {
                continue;
            }
            if (heroAircraft.crash(bullet)) {
                heroAircraft.decreaseHp(bullet.getPower());
                bullet.vanish();
                playHitSound();
            }
        }

        // 英雄子弹攻击敌机
        for (BaseBullet bullet : heroBullets) {
            if (bullet.notValid()) {
                continue;
            }
            for (AbstractAircraft enemyAircraft : enemyAircrafts) {
                if (enemyAircraft.notValid()) {
                    // 已被其他子弹击毁的敌机，不再检测，避免重复计分
                    continue;
                }

                if (enemyAircraft.crash(bullet)) {
                    enemyAircraft.decreaseHp(bullet.getPower());
                    playHitSound();
                    bullet.vanish();

                    if (enemyAircraft.notValid()) {
                        score += 10;
                        int x = enemyAircraft.getLocationX();
                        int y = enemyAircraft.getLocationY();

                        // Boss 随机掉落 3 个道具
                        if (enemyAircraft instanceof BossEnemy) {
                            score += 40;
                            restartBGM();   // 恢复普通 BGM（本实验为空实现）

                            for (int i = 0; i < 3; i++) {
                                double rand = Math.random();
                                String propType = null;
                                if (rand < 0.2) {
                                    propType = "blood";
                                } else if (rand < 0.4) {
                                    propType = "fire";
                                } else if (rand < 0.6) {
                                    propType = "firePlus";
                                } else if (rand < 0.8) {
                                    propType = "bomb";
                                } else {
                                    propType = "freeze";
                                }

                                int rawX = x + (i - 1) * 100;
                                int propHalfWidth = 50;
                                int minX = propHalfWidth;
                                int maxX = GameConfig.WINDOW_WIDTH - propHalfWidth;
                                int finalX = Math.max(minX, Math.min(rawX, maxX));

                                BaseProp prop = PropFactory.createProp(propType, finalX, y, 0, 3);
                                props.add(prop);
                            }
                            continue;
                        }

                        double rand = Math.random();
                        String propType = null;

                        if (enemyAircraft instanceof AceEnemy) {
                            if (rand < 0.2) {
                                propType = "blood";
                            } else if (rand < 0.4) {
                                propType = "fire";
                            } else if (rand < 0.6) {
                                propType = "firePlus";
                            } else if (rand < 0.8) {
                                propType = "bomb";
                            } else {
                                propType = "freeze";
                            }
                        }
                        if (enemyAircraft instanceof AdvancedEnemy) {
                            if (rand < 0.22) {
                                propType = "blood";
                            } else if (rand < 0.5) {
                                propType = "fire";
                            } else if (rand < 0.75) {
                                propType = "firePlus";
                            } else {
                                propType = "bomb";
                            }
                        }
                        if (enemyAircraft instanceof EliteEnemy) {
                            if (rand < 0.33) {
                                propType = "blood";
                            } else if (rand < 0.66) {
                                propType = "fire";
                            } else {
                                propType = "firePlus";
                            }
                        }

                        // 简单工厂创建道具
                        if (propType != null) {
                            BaseProp prop = PropFactory.createProp(propType, x, y, 0, 3);
                            props.add(prop);
                        }
                    }
                }

                // 英雄机与敌机相撞，均损毁
                if (enemyAircraft.crash(heroAircraft) || heroAircraft.crash(enemyAircraft)) {
                    enemyAircraft.vanish();
                    heroAircraft.decreaseHp(Integer.MAX_VALUE);
                }
            }
        }

        // 我方获得道具，道具生效
        for (BaseProp prop : props) {
            if (prop.notValid()) {
                continue;
            }
            if (heroAircraft.crash(prop)) {
                prop.vanish();

                if (prop.getPropSubject() != null) {
                    PropSubject subject = prop.getPropSubject();
                    for (AbstractAircraft enemy : enemyAircrafts) {
                        subject.addObserver((EnemyObserver) enemy);
                    }
                    for (BaseBullet bullet : enemyBullets) {
                        subject.addObserver((EnemyObserver) bullet);
                    }
                }

                prop.takeEffect(heroAircraft);

                // 炸弹道具：英雄机获得所有已销毁敌机的分数
                if (prop instanceof BombProp) {
                    for (AbstractAircraft enemy : enemyAircrafts) {
                        if (enemy.notValid() && !(enemy instanceof BossEnemy)) {
                            score += 10;
                        }
                    }
                }

                if (prop instanceof BombProp) {
                    playBombSound();
                } else {
                    playPropSound();
                }
            }
        }
    }

    /**
     * 后处理：删除无效的子弹 / 敌机 / 道具
     */
    private void postProcessAction() {
        enemyBullets.removeIf(AbstractFlyingObject::notValid);
        heroBullets.removeIf(AbstractFlyingObject::notValid);
        enemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        props.removeIf(AbstractFlyingObject::notValid);
    }

    public void setGameHandler(Handler gameHandler) {
        this.gameHandler = gameHandler;
    }

    /**
     * 将游戏结束事件发送到 GameActivity 所在的主线程。
     * 分数通过 Message.arg1 传递。
     */
    private void sendGameOverMessage() {
        Handler handler = gameHandler;

        if (handler == null) {
            return;
        }

        Message message = Message.obtain();
        message.what = MSG_GAME_OVER;
        message.arg1 = score;
        handler.sendMessage(message);
    }

    /**
     * 检查游戏是否结束。只置标志位，不碰 UI（子线程不能操作 UI）。
     */
    private void checkResultAction() {
        if (heroAircraft.getHp() <= 0 && !gameOverFlag) {
            gameOverFlag = true;

            if (mediaPlayer != null) {
                mediaPlayer.stopAll();
            }

            playGameOverSound();
            saveScore(score);
            sendGameOverMessage();

            Log.d(TAG, "game over, score=" + score);
        }
    }

    // ================= 音效与存档 =================

    public void playHitSound() {
        if (soundPool != null) {
            soundPool.playHit();
        }
    }

    public void playPropSound() {
        if (soundPool != null) {
            soundPool.playSupply();
        }
    }

    public void playBombSound() {
        if (soundPool != null) {
            soundPool.playBomb();
        }
    }

    public void playGameOverSound() {
        if (soundPool != null) {
            soundPool.playGameOver();
        }
    }

    public void initMediaPlayer(boolean musicEnabled) {
        if (mediaPlayer == null) {
            mediaPlayer = new MyMediaPlayer(getContext(), musicEnabled);
        } else {
            mediaPlayer.setMusicEnabled(musicEnabled);
        }
    }

    public void initSoundPool(boolean musicEnabled) {
        if (soundPool == null) {
            soundPool = new MySoundPool(getContext(), musicEnabled);
        } else {
            soundPool.setMusicEnabled(musicEnabled);
        }
    }

    public void restartBGM() {
        if (mediaPlayer != null) {
            mediaPlayer.restartBgm();
        }
    }

    public void playBossBGM() {
        if (mediaPlayer != null) {
            mediaPlayer.playBossBgm();
        }
    }

    public void pauseAudio() {
        if (mediaPlayer != null) {
            mediaPlayer.pauseBgm();
        }

        if (soundPool != null) {
            soundPool.pauseAll();
        }
    }

    public void resumeAudio() {
        if (gameOverFlag) {
            return;
        }

        if (mediaPlayer != null) {
            mediaPlayer.resumeBgm();
        }

        if (soundPool != null) {
            soundPool.resumeAll();
        }
    }

    public void releaseAudio() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
    }

    public void saveScore(int score) {
    }

    // ================= 子类必须实现 / 可选实现 =================

    /** 初始化本难度的参数，并给 backgroundImage 赋值 */
    protected abstract void initGame();

    /** 生成敌机，各难度概率不同 */
    protected abstract void spawnEnemyAction();

    /** 难度提升钩子，默认空实现 */
    protected void updateDifficultyAction() {
    }

    // ================= getter =================

    public List<AbstractAircraft> getEnemyAircrafts() {
        return enemyAircrafts;
    }

    public List<BaseBullet> getHeroBullets() {
        return heroBullets;
    }

    public List<BaseBullet> getEnemyBullets() {
        return enemyBullets;
    }

    public List<BaseProp> getProps() {
        return props;
    }

    public boolean isGameOver() {
        return gameOverFlag;
    }

    public int getScore() {
        return score;
    }

    public HeroAircraft getHeroAircraft() {
        return heroAircraft;
    }

    public void setGameOverFlag(boolean flag) {
        this.gameOverFlag = flag;
    }
}
