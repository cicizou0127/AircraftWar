package edu.hitsz.application;

import android.content.Context;
import android.util.Log;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.BossEnemy;
import edu.hitsz.aircraft.EnemyProduct;
import edu.hitsz.factory.*;

/**
 * 普通难度游戏类
 */
public class NormalGame extends BaseGame {

    private static final String TAG = "NormalGame";

    public NormalGame(Context context) {
        super(context);
    }

    /**
     * 实现抽象方法：初始化游戏参数
     */
    @Override
    protected void initGame() {
        // 1. 屏幕中出现的敌机最大数量
        enemyMaxNumber = 7;

        // 2. 敌机产生周期
        enemySpawnCycle = 40;

        // 3. 英雄机的射击周期
        heroShootCycle = 15;

        // 4. 敌机的射击周期
        enemyShootCycle = 70;

        // 5. Boss敌机产生的阈值
        bossThreshold = 180;

        backgroundImage = ImageManager.BACKGROUND_NORMAL;
        Log.d(TAG, "普通难度初始化完成");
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

            // 先停止旧 BGM，再启动新 BGM
            playBossBGM();
        }

        double random = Math.random();
        EnemyFactory factory = null;

        if (random <= 0.35) {   //35%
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
        } else if (random <= 0.65) {     //30%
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
        } else if (random <= 0.85) {    //20%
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
        } else {                        //15%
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
     * 普通难度：敌机产生周期、敌机速度和敌机血量
     */
    @Override
    protected void updateDifficultyAction() {
        // 普通难度：每200帧（约8秒）提升一次难度
        if (difficultyTimeCounter % 200 == 0) {
            int enemySpeedY = 0;
            int enemyHp = 0;

            //敌机产生周期变短
            if (enemySpawnCycle > 20) {
                enemySpawnCycle -= 0.5;
            }
            //提升现有敌机的速度和血量
            for (AbstractAircraft enemy : enemyAircrafts) {
                if (enemy instanceof BossEnemy) continue;
                // 提升速度
                if (enemy.getSpeedY() < 8) {
                    enemy.setSpeedY(enemy.getSpeedY() + 1);
                    enemySpeedY = enemy.getSpeedY() + 1;
                }
                // 提升血量
                if (enemy.getHp() < 70) {
                    enemy.setHp(enemy.getHp() + 5);
                    enemyHp = enemy.getHp() + 5;
                }
            }

            Log.d(TAG, "敌机产生周期缩短为: " + enemySpawnCycle);
            Log.d(TAG, "敌机速度提升为: " + enemySpeedY);
            Log.d(TAG, "敌机血量提升为: " + enemyHp);
        }
    }
}