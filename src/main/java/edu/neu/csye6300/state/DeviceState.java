package edu.neu.csye6300.state;

import edu.neu.csye6300.device.SmartDevice;

public interface DeviceState {
    void turnOn(SmartDevice device);
    void turnOff(SmartDevice device);
    void lock(SmartDevice device);
    void unlock(SmartDevice device);
    void triggerAlarm(SmartDevice device);
    void clearAlarm(SmartDevice device);
    void heat(SmartDevice device);
    void cool(SmartDevice device);
    void idle(SmartDevice device);
    String getStateName();
}
