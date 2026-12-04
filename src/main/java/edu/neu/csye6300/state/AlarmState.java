package edu.neu.csye6300.state;

import edu.neu.csye6300.device.SmartDevice;

public class AlarmState extends AbstractDeviceState {
    @Override
    public void clearAlarm(SmartDevice device) {
        device.setState("LOCKED");
        device.setCurrentState(new LockedState());
        System.out.println("[State] " + device.getName() + " → ALARM CLEARED → LOCKED");
    }

    @Override public String getStateName() { return "ALARM"; }
}
