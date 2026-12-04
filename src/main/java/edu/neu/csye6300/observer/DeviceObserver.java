package edu.neu.csye6300.observer;

public interface DeviceObserver {
    void onMotionDetected(String sensorId, String location);
}
