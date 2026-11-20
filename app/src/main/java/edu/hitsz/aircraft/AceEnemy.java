package edu.hitsz.aircraft;

import edu.hitsz.application.GameConfig;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.strategy.ScatterShootStrategy;
import edu.hitsz.prop.observer.EnemyObserver;

import java.util.LinkedList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * 王牌敌机
 * 扇形射击、掉落5种道具，可左右移动，可被冰冻减速
 * @author hitsz
 */
public class AceEnemy extends AbstractAircraft implements EnemyProduct , EnemyObserver{

    public AceEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp, new ScatterShootStrategy());
    }

    @Override
    public void onBombProp() {
        // 炸弹只掉血
        this.decreaseHp(500);
    }

    @Override
    public void onFreezeProp() {
        // 减速 5 秒
        this.speedX /= 2;
        this.speedY /= 2;
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                speedX *= 2;
                speedY *= 2;
            }
        }, 5000);
    }

    @Override
    public void forward() {
        //向下
        locationY += speedY;
        //随机左右
        if (Math.random() < 0.02) {
            speedX = -speedX;
        }
        locationX += speedX;
        //左右边界反弹
        if (locationX <= 0 || locationX >= GameConfig.WINDOW_WIDTH) {
            speedX = -speedX;
        }
        //可左右移动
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

