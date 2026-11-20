package edu.hitsz.strategy;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;
import edu.hitsz.aircraft.HeroAircraft;

import java.util.LinkedList;
import java.util.List;

public class DirectShootStrategy implements ShootStrategy{

    private int power = 10;
    private int shootNum = 1;

    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> res = new LinkedList<>();
        int direction = (aircraft instanceof HeroAircraft) ? -1 : 1;
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + direction*2;
        int speedX = 0;
        int speedY = aircraft.getSpeedY() + direction*5;

        BaseBullet bullet;
        for(int i=0; i<shootNum; i++){
            if (aircraft instanceof HeroAircraft) {
                bullet = new HeroBullet(
                        x + (i*2 - shootNum + 1)*10,
                        y, speedX, speedY, power);
            }else{
                bullet = new EnemyBullet(
                        x + (i*2 - shootNum + 1)*10,
                        y, speedX, speedY, power);
            }
            // 子弹发射位置相对飞机位置向前偏移
            // 多个子弹横向分散
            res.add(bullet);
        }

        return res;
    }
}
