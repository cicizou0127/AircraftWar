package edu.hitsz.prop;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.prop.observer.PropSubject;

/**
 * 所有道具的父类
 * 本次迭代：仅定义抽象方法
 */
public abstract class BaseProp extends AbstractFlyingObject implements Prop {
    protected PropSubject propSubject;

    public BaseProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    public PropSubject getPropSubject() {
        return propSubject;
    }
    /**
     * 道具生效方法（由子类实现）
     */
    public abstract void takeEffect(HeroAircraft hero);
}