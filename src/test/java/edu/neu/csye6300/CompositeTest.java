package edu.neu.csye6300;

import edu.neu.csye6300.composite.DeviceGroup;
import edu.neu.csye6300.composite.DeviceLeaf;
import edu.neu.csye6300.device.SmartDevice;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CompositeTest {
    @Test
    void groupTurnsOnEveryDevice() {
        SmartDevice a = TestData.device("LIGHT");
        SmartDevice b = TestData.device("LIGHT");
        DeviceGroup room = new DeviceGroup(TestData.id("room"), "Room");
        room.add(new DeviceLeaf(a));
        room.add(new DeviceLeaf(b));

        room.turnOn();

        assertEquals("ON", TestData.state(a));
        assertEquals("ON", TestData.state(b));
    }

    @Test
    void nestedGroupsReachEveryLevel() {
        SmartDevice kitchenLight = TestData.device("LIGHT");
        SmartDevice bedroomLight = TestData.device("LIGHT");
        SmartDevice frontDoor = TestData.device("LOCK");

        DeviceGroup kitchen = new DeviceGroup(TestData.id("kitchen"), "Kitchen");
        kitchen.add(new DeviceLeaf(kitchenLight));
        DeviceGroup bedroom = new DeviceGroup(TestData.id("bedroom"), "Bedroom");
        bedroom.add(new DeviceLeaf(bedroomLight));
        DeviceGroup floor = new DeviceGroup(TestData.id("floor"), "Ground Floor");
        floor.add(kitchen);
        floor.add(bedroom);
        floor.add(new DeviceLeaf(frontDoor));

        floor.turnOn();
        floor.unlock();

        assertEquals("ON", TestData.state(kitchenLight));
        assertEquals("ON", TestData.state(bedroomLight));
        assertEquals("UNLOCKED", TestData.state(frontDoor));

        floor.lock();
        assertEquals("LOCKED", TestData.state(frontDoor));
        assertEquals("ON", TestData.state(kitchenLight)); // lights ignore lock
    }

    @Test
    void containsSearchesNestedGroups() {
        DeviceGroup house = new DeviceGroup(TestData.id("house"), "House");
        DeviceGroup floor = new DeviceGroup(TestData.id("floor"), "Floor");
        DeviceGroup room = new DeviceGroup(TestData.id("room"), "Room");
        house.add(floor);
        floor.add(room);

        assertTrue(house.contains(room));
        assertFalse(room.contains(house)); // so adding house into room would be a cycle
    }

    @Test
    void containsFindsSameDeviceInANewLeaf() {
        SmartDevice light = TestData.device("LIGHT");
        DeviceGroup room = new DeviceGroup(TestData.id("room"), "Room");
        room.add(new DeviceLeaf(light));
        assertTrue(room.contains(new DeviceLeaf(light)));
    }
}
