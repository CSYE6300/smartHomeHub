package edu.neu.csye6300;

import edu.neu.csye6300.db.DatabaseManager;
import edu.neu.csye6300.hub.SmartHomeHub;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SingletonTest {
    @Test
    void hubIsSingleInstance() {
        assertSame(SmartHomeHub.getInstance(), SmartHomeHub.getInstance());
    }

    @Test
    void databaseManagerIsSingleInstance() {
        assertSame(DatabaseManager.getInstance(), DatabaseManager.getInstance());
    }

    @Test
    void deviceAddedOnceIsSeenEverywhere() {
        var light = TestData.device("LIGHT");
        assertSame(light, SmartHomeHub.getInstance().getDevice(light.getId()));
    }
}
