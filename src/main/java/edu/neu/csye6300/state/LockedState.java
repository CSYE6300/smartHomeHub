package edu.neu.csye6300.state;

import edu.neu.csye6300.device.SmartDevice;

public class LockedState extends AbstractDeviceState {
    @Override
    public void unlock(SmartDevice device) {
        device.setState("UNLOCKED");
        device.setCurrentState(new UnlockedState());
        System.out.println("[State] " + device.getName() + " → UNLOCKED");
    }

    @Override public String getStateName() { return "LOCKED"; }
}
