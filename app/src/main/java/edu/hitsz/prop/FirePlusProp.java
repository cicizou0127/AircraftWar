package edu.hitsz.prop;

import edu.hitsz.aircraft.HeroAircraft;

/**
 * 超级火力道具
 * 功能：大幅提升子弹数量与伤害
 * @author hitsz
 */
public class FirePlusProp extends BaseProp {

    public FirePlusProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void takeEffect(HeroAircraft hero) {
        hero.activateFirePlusProp();
        System.out.println("FirePlusSupply active!");
    }
}
