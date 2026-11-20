package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.strategy.ShootStrategy;

import java.util.List;

/**
 * 所有种类飞机的抽象父类
 * @author hitsz
 */
public abstract class AbstractAircraft extends AbstractFlyingObject {

    protected ShootStrategy shootStrategy;
    //最大生命值
    protected int maxHp;
    protected int hp;

    public AbstractAircraft(int locationX, int locationY, int speedX, int speedY, int hp, ShootStrategy shootStrategy) {
        super(locationX, locationY, speedX, speedY);
        this.hp = hp;
        this.maxHp = hp;
        this.shootStrategy = shootStrategy;
    }

    public void decreaseHp(int decrease){
        hp -= decrease;
        if(hp <= 0){
            hp=0;
            vanish();
        }
    }

    public int getHp() {
        return hp;
    }

    // 设置血量
    public void setHp(int hp) {
        this.hp = hp;
    }

    // 获取 Y 轴速度
    public int getSpeedY() {
        return this.speedY;
    }

    // 设置 Y 轴速度（让难度提升时能加速）
    public void setSpeedY(int speedY) {
        this.speedY = speedY;
    }

    // 获取 X 轴速度（备用）
    public int getSpeedX() {
        return this.speedX;
    }


    /**
     * 飞机射击方法
     * @return
     *  可射击对象需实现，返回子弹列表
     *  非可射击对象空实现，返回空列表
     */
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(this);
    }

    // 动态切换弹道（给道具使用）
    public void setShootStrategy(ShootStrategy shootStrategy) {
        this.shootStrategy = shootStrategy;
    }
}


