package edu.neu.csye6300.state;

import edu.neu.csye6300.device.SmartDevice;

public class IdleState extends AbstractDeviceState {
    @Override
    public void heat(SmartDevice device) {
        device.setState("HEATING");
        device.setCurrentState(new HeatingState());
        System.out.println("[State] " + device.getName() + " → HEATING");
    }

    @Override
    public void cool(SmartDevice device) {
        device.setState("COOLING");
        device.setCurrentState(new CoolingState());
        System.out.println("[State] " + device.getName() + " → COOLING");
    }

    @Override public String getStateName() { return "IDLE"; }
}
