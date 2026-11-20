package edu.hitsz.strategy;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.bullet.HeroBullet;
import java.util.LinkedList;
import java.util.List;

public class ScatterShootStrategy  implements ShootStrategy{

    private int power = 10;
    private int shootNum = 3;

    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> res = new LinkedList<>();
        int direction = (aircraft instanceof HeroAircraft) ? -1 : 1;
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + direction*2;
        int speedY = aircraft.getSpeedY() + direction*5;

        BaseBullet bullet;
        for (int i = 0; i < shootNum; i++) {
            if (aircraft instanceof HeroAircraft) {
                bullet = new HeroBullet(
                        x + (i * 2 - shootNum + 1) * 10,// 横向偏移：让子弹左右散开
                        y,
                        (i * 2 - shootNum + 1) * 2,     // 横向速度：真正让子弹“飞散开”
                        speedY,
                        power
                );
                res.add(bullet);
            } else {
                bullet = new EnemyBullet(
                        x + (i * 2 - shootNum + 1) * 10,// 横向偏移：让子弹左右散开
                        y,
                        (i * 2 - shootNum + 1) * 2,     // 横向速度：真正让子弹“飞散开”
                        speedY,
                        power
                );
                res.add(bullet);
            }
        }
        return res;
    }
}
