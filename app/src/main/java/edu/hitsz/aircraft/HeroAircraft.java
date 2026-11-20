package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.HeroBullet;
import edu.hitsz.strategy.DirectShootStrategy;
import edu.hitsz.strategy.ShootStrategy;
import edu.hitsz.strategy.ScatterShootStrategy;
import edu.hitsz.strategy.CircleShootStrategy;
import java.util.LinkedList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * 英雄飞机，游戏玩家操控
 * @author hitsz
 */
public class HeroAircraft extends AbstractAircraft {

    //单例模式
    private volatile static HeroAircraft singleton;
    //策略模式
    private ShootStrategy shootStrategy;

    //每次射击发射子弹数量
    private int shootNum = 1;
    //子弹威力
    private int power = 30;
    //子弹射击方向 (向上发射：-1，向下发射：1)
    private int direction = -1;

    private HeroAircraft(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp, new DirectShootStrategy());
        this.shootStrategy = new DirectShootStrategy();
    }

    public static HeroAircraft getSingleton() {
        if(singleton == null){
            synchronized (HeroAircraft.class) {
                if(singleton == null){
                    singleton = new HeroAircraft(
                            250,600,
                            0,0,
                            5000
                    );
                }
            }
        }
        return singleton;
    }

    @Override
    public void forward() {
        // 英雄机由鼠标控制，不通过forward函数移动
    }

    @Override
    /*
     * 通过射击产生子弹
     * @return 射击出的子弹List
     */
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(this);
    }

    /**
     * 复位到初始状态，供 BaseGame.resetGameState() 调用。
     * 单例在 Activity 重建后仍是上一局的对象，不复位会带着血量为 0 的状态。
     */
    public void reset() {
        this.locationX = 250;
        this.locationY = 600;
        this.hp = maxHp;
        this.isValid = true;
        this.setShootStrategy(new DirectShootStrategy());
        this.shootNum = 1;
        this.power = 30;
    }

    //道具
    public int getShootNum() {
        return shootNum;
    }

    public void setShootNum(int shootNum) {
        this.shootNum = shootNum;
    }

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public void setHp(int hp) {
        this.hp = hp;
        if (this.hp > maxHp) {
            this.hp = maxHp;
        }
    }

    //切换弹道
    public void setShootStrategy(ShootStrategy shootStrategy) {
        this.shootStrategy = shootStrategy;
    }

    public void activateFireProp() {
        // 切换散射弹道
        this.setShootStrategy(new ScatterShootStrategy());
        this.setShootNum(3);
        Runnable r = () -> {
            try {
                // 持续5秒
                Thread.sleep(5000);
                // 恢复直射
                this.setShootStrategy(new DirectShootStrategy());
                this.setShootNum(1);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        };
        // 启动线程
        new Thread(r, "FireProp-Thread").start();
    }

    public void activateFirePlusProp() {
        // 切换环形弹道
        this.setShootStrategy(new CircleShootStrategy());
        this.setShootNum(8);
        Runnable r = () -> {
            try {
                // 持续5秒
                Thread.sleep(5000);
                // 恢复直射
                this.setShootStrategy(new DirectShootStrategy());
                this.setShootNum(1);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        };
        // 启动线程
        new Thread(r, "FirePlusProp-Thread").start();
    }

    public void activateBombProp() {
    }

    public void activateFreezeProp() {
    }



}
