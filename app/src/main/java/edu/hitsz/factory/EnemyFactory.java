package edu.hitsz.factory;

import edu.hitsz.aircraft.EnemyProduct;

public interface EnemyFactory {
    EnemyProduct createEnemy(int locationX, int locationY, int speedX, int speedY, int hp);
}
