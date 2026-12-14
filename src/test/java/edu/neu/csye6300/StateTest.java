package edu.neu.csye6300;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.factory.DeviceFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StateTest {
    @Test
    void lightSwitchesOnAndOff() {
        SmartDevice light = DeviceFactory.create("LIGHT", "s-1", "Light");
        light.getCurrentState().turnOn(light);
        assertEquals("ON", light.getState());
        assertEquals("ON", light.getCurrentState().getStateName());
        light.getCurrentState().turnOff(light);
        assertEquals("OFF", light.getState());
    }

    @Test
    void lockGoesThroughAlarmAndBack() {
        SmartDevice lock = DeviceFactory.create("LOCK", "s-2", "Lock");
        lock.getCurrentState().unlock(lock);
        assertEquals("UNLOCKED", lock.getState());
        lock.getCurrentState().triggerAlarm(lock);
        assertEquals("ALARM", lock.getState());
        lock.getCurrentState().clearAlarm(lock);
        assertEquals("LOCKED", lock.getState());
    }

    @Test
    void thermostatHeatsCoolsAndIdles() {
        SmartDevice t = DeviceFactory.create("THERMOSTAT", "s-3", "Thermostat");
        t.getCurrentState().heat(t);
        assertEquals("HEATING", t.getState());
        t.getCurrentState().idle(t);
        t.getCurrentState().cool(t);
        assertEquals("COOLING", t.getState());
    }

    @Test
    void invalidTransitionChangesNothing() {
        SmartDevice light = DeviceFactory.create("LIGHT", "s-4", "Light");
        light.getCurrentState().lock(light);
        light.getCurrentState().turnOff(light);
        assertEquals("OFF", light.getState());

        SmartDevice lock = DeviceFactory.create("LOCK", "s-5", "Lock");
        lock.getCurrentState().turnOn(lock);
        assertEquals("LOCKED", lock.getState());
    }
}
