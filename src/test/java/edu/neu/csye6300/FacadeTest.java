package edu.neu.csye6300;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.facade.SmartHomeFacade;
import edu.neu.csye6300.factory.UserFactory;
import edu.neu.csye6300.hub.SmartHomeHub;
import edu.neu.csye6300.user.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FacadeTest {
    private final SmartHomeHub hub = SmartHomeHub.getInstance();
    private final SmartHomeFacade facade = new SmartHomeFacade(hub);
    private final User admin = UserFactory.createAdmin("Admin");

    @Test
    void arriveHomeTurnsLightsOnAndUnlocks() {
        SmartDevice light = TestData.device("LIGHT");
        SmartDevice lock = TestData.device("LOCK");

        assertTrue(facade.runScene("arriveHome", admin));

        assertEquals("ON", TestData.state(light));
        assertEquals("UNLOCKED", TestData.state(lock));
    }

    @Test
    void oneUndoRevertsTheWholeScene() {
        SmartDevice light = TestData.device("LIGHT");
        SmartDevice lock = TestData.device("LOCK");
        SmartDevice thermostat = TestData.device("THERMOSTAT");
        light.getCurrentState().turnOn(light);
        lock.getCurrentState().unlock(lock);
        thermostat.getCurrentState().heat(thermostat);

        facade.runScene("nightMode", admin);
        assertEquals("OFF", TestData.state(light));
        assertEquals("LOCKED", TestData.state(lock));
        assertEquals("IDLE", TestData.state(thermostat));

        assertEquals("Scene(nightMode)", hub.getCommandInvoker().undoLast(admin));
        assertEquals("ON", TestData.state(light));
        assertEquals("UNLOCKED", TestData.state(lock));
        assertEquals("HEATING", TestData.state(thermostat));

        // the restored state object works too: the light can be turned off again
        light.getCurrentState().turnOff(light);
        assertEquals("OFF", TestData.state(light));
    }

    @Test
    void guestCannotRunScene() {
        SmartDevice light = TestData.device("LIGHT");
        facade.runScene("arriveHome", UserFactory.createGuest("Guest"));
        assertEquals("OFF", TestData.state(light));
    }

    @Test
    void unknownSceneIsRejected() {
        assertFalse(facade.runScene("partyMode", admin));
    }
}
