package edu.neu.csye6300.state;

import edu.neu.csye6300.device.SmartDevice;

public class LockedState extends AbstractDeviceState {
    @Override
    public void unlock(SmartDevice device) {
        device.setState("UNLOCKED");
        device.setCurrentState(new UnlockedState());
        System.out.println("[State] " + device.getName() + " → UNLOCKED");
    }

    @Override
    public void triggerAlarm(SmartDevice device) {
        device.setState("ALARM");
        device.setCurrentState(new AlarmState());
        System.out.println("[State] " + device.getName() + " → ALARM ⚠");
    }

    @Override public String getStateName() { return "LOCKED"; }
}
