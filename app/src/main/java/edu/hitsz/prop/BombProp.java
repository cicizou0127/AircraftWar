package edu.hitsz.prop;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.prop.observer.EnemyObserver;
import edu.hitsz.prop.observer.PropSubject;

/**
 * 炸弹道具
 * 功能：触发清屏效果，清除敌机与子弹
 * @author hitsz
 */
public class BombProp extends BaseProp {

    // 内部类：实现 PropSubject
    private class BombSubject extends PropSubject {
        @Override
        public void notifyObservers() {
            for (EnemyObserver o : observers) {
                o.onBombProp();
            }
        }

        @Override
        public void trigger() {
            System.out.println("炸弹道具触发");
            notifyObservers();
        }
    }

    // 构造方法：调用父类BaseProp，初始化subject
    public BombProp(int x, int y, int speedX, int speedY) {
        super(x, y, speedX, speedY);
        this.propSubject = new BombSubject(); // 组合
    }

    @Override
    public void takeEffect(HeroAircraft heroAircraft) {
        System.out.println("BombSupply active!");
        // 触发观察者
        propSubject.trigger();
    }

}
