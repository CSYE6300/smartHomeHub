package edu.neu.csye6300.observer;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.hub.SmartHomeHub;

public class SecurityAutomationObserver implements DeviceObserver {
    private final String lockId;

    public SecurityAutomationObserver(SmartDevice lock) {
        this.lockId = lock.getId();
    }

    @Override
    public void onMotionDetected(String sensorId, String location) {
        // Look the lock up now, so a decorator added after subscribing is used.
        SmartDevice lock = SmartHomeHub.getInstance().getDevice(lockId);
        System.out.println("[SecurityAutomation] Motion at " + location + " → triggering alarm on " + lock.getName());
        lock.getCurrentState().triggerAlarm(lock);
    }
}
