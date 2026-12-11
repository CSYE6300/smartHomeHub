package edu.neu.csye6300.strategy;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.hub.SmartHomeHub;

public class EnergySavingRule implements AutomationRule {

    @Override
    public String getName() { return "energySaving"; }

    @Override
    public String getDescription() { return "Turn off all lights and set all thermostats to idle"; }

    @Override
    public void apply(SmartHomeHub hub) {
        System.out.println("[Strategy] energySaving: turning off lights, idling thermostats");
        for (SmartDevice d : hub.getAllDevices()) {
            switch (d.getType()) {
                case "LIGHT"      -> d.getCurrentState().turnOff(d);
                case "THERMOSTAT" -> d.getCurrentState().idle(d);
            }
        }
    }
}
