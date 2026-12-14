package edu.neu.csye6300;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.hub.SmartHomeHub;
import edu.neu.csye6300.strategy.AutomationEngine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StrategyTest {
    private final SmartHomeHub hub = SmartHomeHub.getInstance();
    private final AutomationEngine engine = new AutomationEngine();

    @Test
    void hasThreeRulesAndRejectsUnknown() {
        assertEquals(3, engine.getAllRules().size());
        assertFalse(engine.setRule("doesNotExist"));
        assertNull(engine.getActiveRule());
    }

    @Test
    void motionLightTurnsLightsOn() {
        SmartDevice light = TestData.device("LIGHT");
        engine.setRule("motionLight");
        engine.execute(hub);
        assertEquals("ON", TestData.state(light));
    }

    @Test
    void securityLockdownAlarmsLocks() {
        SmartDevice lock = TestData.device("LOCK");
        lock.getCurrentState().unlock(lock);
        engine.setRule("securityLockdown");
        engine.execute(hub);
        assertEquals("ALARM", TestData.state(lock));
    }

    @Test
    void energySavingTurnsLightsOffAndIdlesThermostats() {
        SmartDevice light = TestData.device("LIGHT");
        SmartDevice thermostat = TestData.device("THERMOSTAT");
        light.getCurrentState().turnOn(light);
        thermostat.getCurrentState().cool(thermostat);

        engine.setRule("energySaving");
        engine.execute(hub);

        assertEquals("OFF", TestData.state(light));
        assertEquals("IDLE", TestData.state(thermostat));
    }

    @Test
    void swappingRuleChangesBehavior() {
        engine.setRule("motionLight");
        assertEquals("motionLight", engine.getActiveRule().getName());
        engine.setRule("energySaving");
        assertEquals("energySaving", engine.getActiveRule().getName());
    }
}
