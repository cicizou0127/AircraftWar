package edu.hitsz.strategy;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;
import edu.hitsz.aircraft.HeroAircraft;
import java.util.LinkedList;
import java.util.List;

public class CircleShootStrategy implements ShootStrategy{

    private int power = 10;
    private int shootNum = 20;

    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> res = new LinkedList<>();
        int direction = (aircraft instanceof HeroAircraft) ? -1 : 1;
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + direction * 2;

        BaseBullet bullet;
        for (int i = 0; i < shootNum; i++){
            double angle;
            if (aircraft instanceof HeroAircraft) {
                angle = Math.PI * 2 * i / shootNum;  //英雄机360环绕
            }else {
                double downAngle = -Math.PI;   //boss向下180射击
                double upAngle = -Math.PI*2;
                double step = (upAngle - downAngle) / (shootNum - 1);
                angle = downAngle + step * i;
            }

            int speed = 8;
            int speedX = (int) (speed * Math.cos(angle));
            int speedY = (int) (speed * Math.sin(angle));

            if (aircraft instanceof HeroAircraft) {
                bullet = new HeroBullet(x, y, speedX, speedY, power);
                res.add(bullet);
            }else {
                bullet = new EnemyBullet(x, y, speedX, speedY, power);
                res.add(bullet);
            }
        }
        return res;



    }
}

    /*
    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> res = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + direction*2;
        int speed = 10;

        // 环形发射 8 颗子弹
        double[] angles = {0, Math.PI/4, Math.PI/2, 3*Math.PI/4, Math.PI, 5*Math.PI/4, 3*Math.PI/2, 7*Math.PI/4};
        for (double angle : angles) {
            int speedX = (int) (Math.cos(angle) * speed);
            int speedY = (int) (Math.sin(angle) * speed);

            if (aircraft instanceof HeroAircraft) {
                speedY = -Math.abs(speedY);
                res.add(new HeroBullet(x, y, speedX, speedY, power));
            } else {
                res.add(new EnemyBullet(x, y, speedX, speedY, power));
            }
        }
        return res;
    }*/
