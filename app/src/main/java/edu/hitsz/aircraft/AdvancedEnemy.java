package edu.hitsz.aircraft;

import edu.hitsz.application.GameConfig;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.strategy.DoubleDirectShootStrategy;
import edu.hitsz.prop.observer.EnemyObserver;

import java.util.LinkedList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * 精锐敌机
 * 双排直射、掉落4种道具（无冰冻），可左右移动
 * @author hitsz
 */
public class AdvancedEnemy extends AbstractAircraft implements EnemyProduct, EnemyObserver {
    private int originalSpeedX;
    private int originalSpeedY;

    public AdvancedEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp, new DoubleDirectShootStrategy());
        this.originalSpeedX = speedX;
        this.originalSpeedY = speedY;
    }

    @Override
    public void onBombProp() {
        this.vanish();
    }

    @Override
    public void onFreezeProp() {
        // 冰冻 3 秒
        this.speedX = 0;
        this.speedY = 0;
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                speedX = originalSpeedX;
                speedY = originalSpeedY;
            }
        }, 3000);
    }

    @Override
    public void forward() {
        //向下
        locationY += speedY;
        //随机左右
        if (Math.random() < 0.03) {
            speedX = -speedX;
        }
        locationX += speedX;
        //左右边界反弹
        if (locationX <= 0 || locationX >= GameConfig.WINDOW_WIDTH) {
            speedX = -speedX;
        }
        // 判定 y 轴向下飞行出界
        if (locationY >= GameConfig.WINDOW_HEIGHT ) {
            vanish();
        }
    }

    @Override
    public void decreaseHp(int decrease) {
        super.decreaseHp(decrease);
    }

    @Override
    public boolean notValid() {
        return super.notValid();
    }

    @Override
    public int getLocationX() {
        return super.getLocationX();
    }

    @Override
    public int getLocationY() {
        return super.getLocationY();
    }
}
