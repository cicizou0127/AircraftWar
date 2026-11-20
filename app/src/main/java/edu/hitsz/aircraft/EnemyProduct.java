package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import java.util.List;

public interface EnemyProduct {
    void forward();
    void decreaseHp(int decrease);
    List<BaseBullet> shoot();
    boolean notValid();
    int getLocationX();
    int getLocationY();
    int getHp();
}
