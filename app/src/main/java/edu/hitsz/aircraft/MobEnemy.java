package edu.hitsz.aircraft;

import edu.hitsz.application.Game;
import edu.hitsz.application.Main;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.strategy.NoShootStrategy;
import edu.hitsz.prop.observer.EnemyObserver;

import java.util.LinkedList;
import java.util.List;

/**
 * 普通敌机
 * 不可射击、不掉落道具
 * @author hitsz
 */
public class MobEnemy extends AbstractAircraft implements EnemyProduct, EnemyObserver{
    // 记录原始速度（用于冰冻恢复）
    private int originalSpeedX;
    private int originalSpeedY;

    public MobEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp, new NoShootStrategy());
        this.originalSpeedX = speedX;
        this.originalSpeedY = speedY;
    }

    @Override
    public void forward() {
        super.forward();
        // 判定 y 轴向下飞行出界
        if (locationY >= Main.WINDOW_HEIGHT ) {
            vanish();
        }
    }

    @Override
    public void onBombProp() {
        // 炸弹触发：直接销毁
        this.vanish();
    }

    @Override
    public void onFreezeProp() {
        // 普通敌机永久静止
        this.speedX = 0;
        this.speedY = 0;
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
