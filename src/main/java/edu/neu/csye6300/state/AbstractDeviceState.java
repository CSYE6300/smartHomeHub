package edu.neu.csye6300.state;

import edu.neu.csye6300.device.SmartDevice;

public abstract class AbstractDeviceState implements DeviceState {
    private void invalid(String action) {
        System.out.println("[State] Cannot '" + action + "' — current state: " + getStateName());
    }

    @Override public void turnOn(SmartDevice d)       { invalid("turnOn"); }
    @Override public void turnOff(SmartDevice d)      { invalid("turnOff"); }
    @Override public void lock(SmartDevice d)         { invalid("lock"); }
    @Override public void unlock(SmartDevice d)       { invalid("unlock"); }
    @Override public void triggerAlarm(SmartDevice d) { invalid("triggerAlarm"); }
    @Override public void clearAlarm(SmartDevice d)   { invalid("clearAlarm"); }
    @Override public void heat(SmartDevice d)         { invalid("heat"); }
    @Override public void cool(SmartDevice d)         { invalid("cool"); }
    @Override public void idle(SmartDevice d)         { invalid("idle"); }
}
