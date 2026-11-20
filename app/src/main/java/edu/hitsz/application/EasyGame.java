package edu.hitsz.application;

import android.content.Context;
import android.util.Log;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.EnemyProduct;
import edu.hitsz.factory.*;

/**
 * 简单难度游戏类
 */
public class EasyGame extends BaseGame {

    private static final String TAG = "EasyGame";

    public EasyGame(Context context) {
        super(context);
    }

    /**
     * 实现抽象方法：初始化游戏参数
     */
    @Override
    protected void initGame() {
        //屏幕中出现的敌机最大数量
        enemyMaxNumber = 5;

        //敌机产生周期
        enemySpawnCycle = 50;

        //英雄机的射击周期
        heroShootCycle = 20;

        //敌机的射击周期
        enemyShootCycle = 80;

        //Boss敌机产生的阈值
        bossThreshold = Integer.MAX_VALUE; // 简单难度不生成Boss

        backgroundImage = ImageManager.BACKGROUND_EASY;
        Log.d(TAG, "简单难度初始化完成");
    }

    /**
     * 实现抽象方法：生成敌机
     * 控制不同类型敌机的出现概率
     */
    @Override
    protected void spawnEnemyAction() {
        enemySpawnCounter++;
        if (enemySpawnCounter < enemySpawnCycle || enemyAircrafts.size() >= enemyMaxNumber) {
            return;
        }

        enemySpawnCounter = 0;

        double random = Math.random();
        EnemyFactory factory = null;

        // 控制不同类型敌机的出现概率
        if (random <= 0.45) {   //45%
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
        } else if (random <= 0.75) {     //30%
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
        } else if (random <= 0.9) {    //15%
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
        } else {                        //10%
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

    @Override
    protected void updateDifficultyAction() {
        // 简单难度不提升难度，空实现
    }
}