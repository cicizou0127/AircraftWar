package edu.hitsz.prop;

import edu.hitsz.aircraft.HeroAircraft;

/**
 * 火力道具
 * 功能：提升英雄机子弹数量与伤害
 * @author hitsz
 */
public class FireProp extends BaseProp {

    public FireProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void takeEffect(HeroAircraft hero) {
        hero.activateFireProp();
        System.out.println("FireSupply active!");
    }
}
