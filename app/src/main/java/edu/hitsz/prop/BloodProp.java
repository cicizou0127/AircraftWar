package edu.hitsz.prop;

import edu.hitsz.aircraft.HeroAircraft;
/**
 * 加血道具
 * 功能：恢复英雄机血量，不超过最大血量
 * @author hitsz
 */
public class BloodProp extends BaseProp {
    public BloodProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    /**
     * 道具生效方法（由子类实现）
     * 恢复一定血量，但不超过初始最大血量
     */
    @Override
    public void takeEffect(HeroAircraft hero){
        int recoverHp = 30;
        int newHp = hero.getHp() + recoverHp;

        if (newHp > hero.getMaxHp()) {
            newHp = hero.getMaxHp();
        }

        hero.setHp(newHp);
    };
}
