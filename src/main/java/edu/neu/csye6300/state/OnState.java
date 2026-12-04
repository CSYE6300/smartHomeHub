package edu.neu.csye6300.state;

import edu.neu.csye6300.device.SmartDevice;

public class OnState extends AbstractDeviceState {
    @Override
    public void turnOff(SmartDevice device) {
        device.setState("OFF");
        device.setCurrentState(new OffState());
        System.out.println("[State] " + device.getName() + " → OFF");
    }

    @Override public String getStateName() { return "ON"; }
}
