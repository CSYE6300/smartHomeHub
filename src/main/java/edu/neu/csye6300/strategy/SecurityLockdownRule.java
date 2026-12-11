package edu.neu.csye6300.strategy;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.hub.SmartHomeHub;

public class SecurityLockdownRule implements AutomationRule {

    @Override
    public String getName() { return "securityLockdown"; }

    @Override
    public String getDescription() { return "Lock all doors and trigger alarms on all locks"; }

    @Override
    public void apply(SmartHomeHub hub) {
        System.out.println("[Strategy] securityLockdown: locking all doors and triggering alarms");
        for (SmartDevice d : hub.getAllDevices()) {
            if ("LOCK".equals(d.getType())) {
                d.getCurrentState().lock(d);
                d.getCurrentState().triggerAlarm(d);
            }
        }
    }
}
