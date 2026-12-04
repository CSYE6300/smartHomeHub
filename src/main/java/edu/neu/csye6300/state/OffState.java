package edu.neu.csye6300.state;

import edu.neu.csye6300.device.SmartDevice;

public class OffState extends AbstractDeviceState {
    @Override
    public void turnOn(SmartDevice device) {
        device.setState("ON");
        device.setCurrentState(new OnState());
        System.out.println("[State] " + device.getName() + " → ON");
    }

    @Override public String getStateName() { return "OFF"; }
}
