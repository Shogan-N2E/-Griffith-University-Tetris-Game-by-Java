package logic;

import java.util.ArrayList;
import java.util.List;

/**
 * Placeholder GameSubject.
 * TODO: Subject in Observer pattern; manages observers for game state changes.
 */
public class GameSubject {
    private final List<GameObserver> observers = new ArrayList<>();

    public void attach(GameObserver observer) {
        observers.add(observer);
    }

    public void detach(GameObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers() {
        for (GameObserver observer : observers) {
            observer.update();
        }
    }
}
