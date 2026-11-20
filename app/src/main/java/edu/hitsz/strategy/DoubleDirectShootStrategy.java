package edu.hitsz.strategy;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import java.util.LinkedList;
import java.util.List;

public class DoubleDirectShootStrategy  implements ShootStrategy{

    private int direction = 1;
    private int power = 10;
    private int shootNum = 2;

    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> res = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + direction*2;
        int speedX = 0;
        int speedY = aircraft.getSpeedY() + direction*5;

        BaseBullet bullet;
        for(int i = 0; i < shootNum; i++){
            bullet = new EnemyBullet(
                    x + (i*2 - shootNum + 1)*10,
                    y, speedX, speedY, power);
            res.add(bullet);
        }
        return res;
    }
}
