package com.example.util;

import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;

public class CenterEventManager {
    private static final CenterEventManager instance = new CenterEventManager();

    // Using a standard ArrayList. (If you plan to add/remove observers dynamically
    // from multiple background threads, consider CopyOnWriteArrayList in the future).
    private final List<CenterEventObserver> observers = new ArrayList<>();

    private CenterEventManager() {}

    public static CenterEventManager getInstance() {
        return instance;
    }

    public void addObserver(CenterEventObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(CenterEventObserver observer) {
        observers.remove(observer);
    }


    public void notifyObservers(CenterEvent event) {
        // Enqueue the UI update safely onto the main JavaFX thread
        Platform.runLater(() -> {
            for (CenterEventObserver obs : observers) {
                obs.onCenterUpdated(event);
            }
        });
    }
}