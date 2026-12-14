package edu.neu.csye6300;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.factory.DeviceFactory;
import edu.neu.csye6300.factory.UserFactory;
import edu.neu.csye6300.user.User;
import edu.neu.csye6300.user.UserRole;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FactoryTest {
    @Test
    void createsEachDeviceTypeWithStartingState() {
        SmartDevice light = DeviceFactory.create("light", "f-1", "Light");
        SmartDevice lock = DeviceFactory.create("LOCK", "f-2", "Lock");
        SmartDevice thermostat = DeviceFactory.create("Thermostat", "f-3", "Thermostat");

        assertEquals("LIGHT", light.getType());
        assertEquals("OFF", light.getState());
        assertEquals("LOCK", lock.getType());
        assertEquals("LOCKED", lock.getState());
        assertEquals("THERMOSTAT", thermostat.getType());
        assertEquals("IDLE", thermostat.getState());
    }

    @Test
    void rejectsUnknownDeviceType() {
        assertThrows(IllegalArgumentException.class, () -> DeviceFactory.create("TOASTER", "f-4", "Toaster"));
    }

    @Test
    void createsUsersWithRoles() {
        User admin = UserFactory.createAdmin("Ann");
        User guest = UserFactory.create("Gus", "guest");

        assertEquals(UserRole.ADMIN, admin.getRole());
        assertTrue(admin.isAdmin());
        assertEquals(UserRole.GUEST, guest.getRole());
        assertFalse(guest.isAdmin());
        assertNotEquals(admin.getId(), guest.getId());
    }

    @Test
    void rejectsUnknownRole() {
        assertThrows(IllegalArgumentException.class, () -> UserFactory.create("Bob", "OWNER"));
    }
}
