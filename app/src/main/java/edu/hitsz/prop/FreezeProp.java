package edu.hitsz.prop;

import edu.hitsz.prop.observer.EnemyObserver;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.prop.observer.PropSubject;

/**
 * 冰冻道具
 * 功能：冻结敌机移动与射击
 * @author hitsz
 */
public class FreezeProp extends BaseProp {

    private class FreezeSubject extends PropSubject {
        @Override
        public void notifyObservers() {
            for (EnemyObserver o : observers) {
                o.onFreezeProp();
            }
        }

        @Override
        public void trigger() {
            System.out.println("==== 冰冻道具触发 ====");
            notifyObservers();
        }
    }

    public FreezeProp(int x, int y, int speedX, int speedY) {
        super(x, y, speedX, speedY);
        this.propSubject = new FreezeSubject();
    }

    @Override
    public void takeEffect(HeroAircraft heroAircraft) {
        System.out.println("FreezeSupply active!");
        propSubject.trigger();
    }
}
