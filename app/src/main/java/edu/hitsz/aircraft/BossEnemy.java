package edu.hitsz.aircraft;

import edu.hitsz.application.GameConfig;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.strategy.CircleShootStrategy;
import edu.hitsz.prop.observer.EnemyObserver;

import java.util.LinkedList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Boss敌机
 * 高血量、高伤害、全屏射击、冰冻无效、分数达标后生成
 * @author hitsz
 */
public class BossEnemy extends AbstractAircraft implements EnemyProduct, EnemyObserver {

    public BossEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp, new CircleShootStrategy());
    }

    @Override
    public void onBombProp() {
        // BOSS 不受炸弹影响
    }

    @Override
    public void onFreezeProp() {
        // BOSS 不受冰冻影响
    }

    @Override
    public void forward() {
        // Boss只左右移动，不向下
        locationX += speedX;
        if (locationX <= 50 || locationX >= GameConfig.WINDOW_WIDTH - 50) {
            speedX = -speedX;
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
