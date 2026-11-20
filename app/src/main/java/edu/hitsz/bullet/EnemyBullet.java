package edu.hitsz.bullet;

import edu.hitsz.prop.observer.EnemyObserver;
import java.util.Timer;
import java.util.TimerTask;

/**
 * 敌机子弹
 * @Author hitsz
 */
public class EnemyBullet extends BaseBullet implements EnemyObserver{

    public EnemyBullet(int locationX, int locationY, int speedX, int speedY, int power) {
        super(locationX, locationY, speedX, speedY, power);
    }

    @Override
    public void onBombProp() {
        this.vanish();
    }

    @Override
    public void onFreezeProp() {
        // 冰冻 5 秒
        this.speedX = 0;
        this.speedY = 0;
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                vanish();
            }
        }, 5000);
    }

}
