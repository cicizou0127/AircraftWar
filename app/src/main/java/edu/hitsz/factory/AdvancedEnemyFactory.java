package edu.hitsz.factory;

import edu.hitsz.aircraft.AdvancedEnemy;
import edu.hitsz.aircraft.EnemyProduct;

public class AdvancedEnemyFactory implements EnemyFactory{
    @Override
    public EnemyProduct createEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        return new AdvancedEnemy(locationX, locationY, speedX, speedY, hp);
    }
}
