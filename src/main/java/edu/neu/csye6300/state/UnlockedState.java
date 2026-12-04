package edu.neu.csye6300.state;

import edu.neu.csye6300.device.SmartDevice;

public class UnlockedState extends AbstractDeviceState {
    @Override
    public void lock(SmartDevice device) {
        device.setState("LOCKED");
        device.setCurrentState(new LockedState());
        System.out.println("[State] " + device.getName() + " → LOCKED");
    }

    @Override
    public void triggerAlarm(SmartDevice device) {
        device.setState("ALARM");
        device.setCurrentState(new AlarmState());
        System.out.println("[State] " + device.getName() + " → ALARM ⚠");
    }

    @Override public String getStateName() { return "UNLOCKED"; }
}
