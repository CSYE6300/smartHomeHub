package edu.neu.csye6300.strategy;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.hub.SmartHomeHub;

public class MotionLightRule implements AutomationRule {

    @Override
    public String getName() { return "motionLight"; }

    @Override
    public String getDescription() { return "Turn on all lights when motion is detected"; }

    @Override
    public void apply(SmartHomeHub hub) {
        System.out.println("[Strategy] motionLight: turning on all lights");
        for (SmartDevice d : hub.getAllDevices()) {
            if ("LIGHT".equals(d.getType())) {
                d.getCurrentState().turnOn(d);
            }
        }
    }
}
