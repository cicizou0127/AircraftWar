package edu.hitsz.prop.observer;

import java.util.ArrayList;
import java.util.List;
import edu.hitsz.prop.observer.EnemyObserver;

public abstract class PropSubject {
    // protected 子类可直接访问
    protected List<EnemyObserver> observers = new ArrayList<>();

    public void addObserver(EnemyObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(EnemyObserver observer) {
        observers.remove(observer);
    }

    public abstract void notifyObservers();
    public abstract void trigger();
}
