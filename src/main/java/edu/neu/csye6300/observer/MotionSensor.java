package edu.neu.csye6300.observer;

import java.util.ArrayList;
import java.util.List;

public class MotionSensor {
    private final String id;
    private final String location;
    private final List<DeviceObserver> observers = new ArrayList<>();

    public MotionSensor(String id, String location) {
        this.id = id;
        this.location = location;
    }

    public void addObserver(DeviceObserver observer) {
        if (!observers.contains(observer)) observers.add(observer);
    }

    public void removeObserver(DeviceObserver observer) {
        observers.remove(observer);
    }

    public void detectMotion() {
        System.out.println("[MotionSensor] Motion detected at: " + location);
        for (DeviceObserver observer : observers) {
            observer.onMotionDetected(id, location);
        }
    }

    public String getId() { return id; }
    public String getLocation() { return location; }
}
