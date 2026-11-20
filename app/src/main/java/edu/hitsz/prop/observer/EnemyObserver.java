package edu.hitsz.prop.observer;

public interface EnemyObserver {
    // 炸弹道具触发后的反应
    void onBombProp();
    // 冰冻道具触发后的反应
    void onFreezeProp();
}
