package edu.hitsz.aircraft;

import edu.hitsz.application.GameConfig;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.strategy.DirectShootStrategy;
import edu.hitsz.prop.observer.EnemyObserver;

import java.util.LinkedList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * 精英敌机
 * 可射击、掉落道具
 * @author hitsz
 */
public class EliteEnemy extends AbstractAircraft implements EnemyProduct, EnemyObserver{

    private int originalSpeedX;
    private int originalSpeedY;

    public EliteEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp, new DirectShootStrategy());
        this.originalSpeedX = speedX;
        this.originalSpeedY = speedY;
    }

    @Override
    public void onBombProp() {
        this.vanish();
    }

    @Override
    public void onFreezeProp() {
        // 冰冻 4 秒
        this.speedX = 0;
        this.speedY = 0;
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                speedX = originalSpeedX;
                speedY = originalSpeedY;
            }
        }, 4000);
    }

    @Override
    public void forward() {
        super.forward();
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
