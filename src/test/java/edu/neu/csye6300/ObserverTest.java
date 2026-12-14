package edu.neu.csye6300;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.hub.SmartHomeHub;
import edu.neu.csye6300.observer.LightAutomationObserver;
import edu.neu.csye6300.observer.MotionSensor;
import edu.neu.csye6300.observer.SecurityAutomationObserver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ObserverTest {
    @Test
    void motionNotifiesEveryObserver() {
        SmartDevice light = TestData.device("LIGHT");
        SmartDevice lock = TestData.device("LOCK");
        MotionSensor sensor = new MotionSensor(TestData.id("sensor"), "Hall");
        sensor.addObserver(new LightAutomationObserver(light));
        sensor.addObserver(new SecurityAutomationObserver(lock));

        sensor.detectMotion();

        assertEquals("ON", TestData.state(light));
        assertEquals("ALARM", TestData.state(lock));
    }

    @Test
    void removedObserverIsNotNotified() {
        SmartDevice light = TestData.device("LIGHT");
        MotionSensor sensor = new MotionSensor(TestData.id("sensor"), "Porch");
        LightAutomationObserver observer = new LightAutomationObserver(light);
        sensor.addObserver(observer);
        sensor.removeObserver(observer);

        sensor.detectMotion();

        assertEquals("OFF", TestData.state(light));
    }

    @Test
    void motionRunsTheActiveAutomationRule() {
        SmartHomeHub hub = SmartHomeHub.getInstance();
        SmartDevice light = TestData.device("LIGHT");
        MotionSensor sensor = new MotionSensor(TestData.id("sensor"), "Garage");
        sensor.addObserver(hub.getAutomationEngine());
        sensor.addObserver(hub.getAutomationEngine()); // second subscribe is ignored

        hub.getAutomationEngine().setRule("motionLight");
        sensor.detectMotion();
        assertEquals("ON", TestData.state(light));

        hub.getAutomationEngine().setRule("energySaving");
        sensor.detectMotion();
        assertEquals("OFF", TestData.state(light));
    }
}
