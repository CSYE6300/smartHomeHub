package edu.neu.csye6300.composite;

public interface DeviceComponent {
    String getId();
    String getName();
    void turnOn();
    void turnOff();
    void lock();
    void unlock();
}
