package edu.hitsz.application;

import android.content.Context;
import android.util.Log;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.BossEnemy;
import edu.hitsz.aircraft.EnemyProduct;
import edu.hitsz.factory.*;

/**
 * 困难难度游戏类
 */
public class HardGame extends BaseGame {

    private static final String TAG = "HardGame";

    public HardGame(Context context) {
        super(context);
    }

    /**
     * 实现抽象方法：初始化游戏参数
     */
    @Override
    protected void initGame() {
        // 1. 屏幕中出现的敌机最大数量
        enemyMaxNumber = 8;

        // 2. 敌机产生周期
        enemySpawnCycle = 25;

        // 3. 英雄机的射击周期
        heroShootCycle = 10;

        // 4. 敌机的射击周期
        enemyShootCycle = 60;

        // 5. Boss敌机产生的阈值
        bossThreshold = 150;

        // Boss初始血量更高
        bossHp = 130;

        backgroundImage = ImageManager.BACKGROUND_HARD;
        Log.d(TAG, "困难难度初始化完成");
    }

    /**
     * 实现抽象方法：生成敌机
     */
    @Override
    protected void spawnEnemyAction() {
        enemySpawnCounter++;
        if (enemySpawnCounter < enemySpawnCycle || enemyAircrafts.size() >= enemyMaxNumber) {
            return;
        }

        enemySpawnCounter = 0;

        // boss
        boolean hasBoss = false;
        for (AbstractAircraft e : enemyAircrafts) {
            if (e instanceof BossEnemy) {
                hasBoss = true;
                break;
            }
        }

        if (!hasBoss && score >= bossThreshold) {
            EnemyFactory factory = new BossEnemyFactory();
            EnemyProduct boss = factory.createEnemy(
                    (GameConfig.WINDOW_WIDTH - ImageManager.BOSS_ENEMY_IMAGE.getWidth()) / 2,
                    50,
                    1,
                    0,
                    bossHp
            );
            enemyAircrafts.add((AbstractAircraft) boss);
            Log.d(TAG, "产生BOSS敌机");

            // 每次召唤后提升Boss血量
            bossHp += 20;
            Log.d(TAG, "Boss血量提升为: " + bossHp);

            // 先停止旧 BGM，再启动新 BGM
            playBossBGM();
        }

        double random = Math.random();
        EnemyFactory factory = null;

        //随机生成
        if (random <= 0.25) {
            // 普通敌机
            factory = new MobEnemyFactory();
            EnemyProduct enemy = factory.createEnemy(
                    (int) (Math.random() * (GameConfig.WINDOW_WIDTH - ImageManager.MOB_ENEMY_IMAGE.getWidth())),
                    (int) (Math.random() * GameConfig.WINDOW_HEIGHT * 0.05),
                    0,
                    5,
                    30
            );
            enemyAircrafts.add((AbstractAircraft) enemy);
        } else if (random <= 0.50) {
            // 精英敌机
            factory = new EliteEnemyFactory();
            EnemyProduct enemy = factory.createEnemy(
                    (int) (Math.random() * (GameConfig.WINDOW_WIDTH - ImageManager.ELITE_ENEMY_IMAGE.getWidth())),
                    (int) (Math.random() * GameConfig.WINDOW_HEIGHT * 0.05),
                    0,
                    5,
                    40
            );
            enemyAircrafts.add((AbstractAircraft) enemy);
        } else if (random <= 0.75) {
            // 精锐敌机
            factory = new AdvancedEnemyFactory();
            EnemyProduct enemy = factory.createEnemy(
                    (int) (Math.random() * (GameConfig.WINDOW_WIDTH - ImageManager.ADVANCED_ENEMY_IMAGE.getWidth())),
                    (int) (Math.random() * GameConfig.WINDOW_HEIGHT * 0.05),
                    1,
                    5,
                    40
            );
            enemyAircrafts.add((AbstractAircraft) enemy);
        } else {
            // 王牌敌机
            factory = new AceEnemyFactory();
            EnemyProduct enemy = factory.createEnemy(
                    (int) (Math.random() * (GameConfig.WINDOW_WIDTH - ImageManager.ACE_ENEMY_IMAGE.getWidth())),
                    (int) (Math.random() * GameConfig.WINDOW_HEIGHT * 0.05),
                    1,
                    5,
                    40
            );
            enemyAircrafts.add((AbstractAircraft) enemy);
        }
    }

    /**
     * 困难难度：敌机产生周期、敌机速度、敌机血量、英雄机射击周期、敌机射击周期
     */
    @Override
    protected void updateDifficultyAction() {
        // 困难难度：每150帧提升一次难度
        if (difficultyTimeCounter % 150 == 0) {
            int enemySpeedY = 0;
            int enemyHp = 0;

            //敌机产生周期变短
            if (enemySpawnCycle > 10) {
                enemySpawnCycle -= 0.3;
            }
            //英雄机射击周期变短
            if (heroShootCycle > 5) {
                heroShootCycle -= 0.1;
            }
            //敌机射击周期变短
            if (enemyShootCycle > 30) {
                enemyShootCycle -= 0.2;
            }
            //提升现有敌机的速度和血量
            for (AbstractAircraft enemy : enemyAircrafts) {
                if (enemy instanceof BossEnemy) continue;

                // 提升速度（最大8）
                if (enemy.getSpeedY() < 10) {
                    enemy.setSpeedY(enemy.getSpeedY() + 1);
                    enemySpeedY = enemy.getSpeedY() + 1;
                }

                // 提升血量
                if (enemy.getHp() < 80) {
                    enemy.setHp(enemy.getHp() + 3);
                    enemyHp = enemy.getHp() + 3;
                }
            }

            Log.d(TAG, "敌机产生周期缩短为: " + enemySpawnCycle);
            Log.d(TAG, "英雄机射击周期缩短为: " + heroShootCycle);
            Log.d(TAG, "敌机射击周期缩短为: " + enemyShootCycle);
            Log.d(TAG, "敌机速度提升为: " + enemySpeedY);
            Log.d(TAG, "敌机血量提升为: " + enemyHp);

        }
    }
}