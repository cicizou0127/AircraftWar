package edu.hitsz.factory;

import edu.hitsz.prop.*;

//简单工厂-道具
public class PropFactory {
    public static BaseProp createProp(String type, int x, int y, int speedX, int speedY) {
        switch (type) {
            case "blood":
                return new BloodProp(x, y, speedX, speedY);
            case "fire":
                return new FireProp(x, y, speedX, speedY);
            case "firePlus":
                return new FirePlusProp(x, y, speedX, speedY);
            case "bomb":
                return new BombProp(x, y, speedX, speedY);
            case "freeze":
                return new FreezeProp(x, y, speedX, speedY);
            default:
                throw new IllegalArgumentException("Unknown product type!");
        }
    }
}
