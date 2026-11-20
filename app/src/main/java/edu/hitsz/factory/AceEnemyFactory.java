package edu.hitsz.factory;

import edu.hitsz.aircraft.AceEnemy;
import edu.hitsz.aircraft.EnemyProduct;

public class AceEnemyFactory implements EnemyFactory {
    @Override
    public EnemyProduct createEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        return new AceEnemy(locationX, locationY, speedX, speedY, hp);
    }
}
