package edu.neu.csye6300.state;

import edu.neu.csye6300.device.SmartDevice;

public class HeatingState extends AbstractDeviceState {
    @Override
    public void idle(SmartDevice device) {
        device.setState("IDLE");
        device.setCurrentState(new IdleState());
        System.out.println("[State] " + device.getName() + " → IDLE");
    }

    @Override public String getStateName() { return "HEATING"; }
}
