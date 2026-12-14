package edu.neu.csye6300;

import edu.neu.csye6300.command.CommandInvoker;
import edu.neu.csye6300.command.LockCommand;
import edu.neu.csye6300.command.TurnOffCommand;
import edu.neu.csye6300.command.TurnOnCommand;
import edu.neu.csye6300.command.UnlockCommand;
import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.factory.DeviceFactory;
import edu.neu.csye6300.factory.UserFactory;
import edu.neu.csye6300.user.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandTest {
    private final CommandInvoker invoker = new CommandInvoker();
    private final User admin = UserFactory.createAdmin("Admin");
    private final User guest = UserFactory.createGuest("Guest");

    @Test
    void executeThenUndoThenRedo() {
        SmartDevice light = DeviceFactory.create("LIGHT", "c-1", "Light");

        invoker.execute(new TurnOnCommand(light), admin);
        assertEquals("ON", light.getState());

        assertEquals("TurnOn(Light)", invoker.undoLast(admin));
        assertEquals("OFF", light.getState());

        assertEquals("TurnOn(Light)", invoker.redoLast(admin));
        assertEquals("ON", light.getState());
    }

    @Test
    void newCommandClearsRedo() {
        SmartDevice lock = DeviceFactory.create("LOCK", "c-2", "Lock");
        invoker.execute(new UnlockCommand(lock), admin);
        invoker.undoLast(admin);
        invoker.execute(new LockCommand(lock), admin);

        assertNull(invoker.redoLast(admin));
    }

    @Test
    void undoAndRedoWithEmptyHistoryDoNothing() {
        assertNull(invoker.undoLast(admin));
        assertNull(invoker.redoLast(admin));
    }

    @Test
    void guestIsDenied() {
        SmartDevice light = DeviceFactory.create("LIGHT", "c-3", "Light");
        invoker.execute(new TurnOnCommand(light), guest);
        assertEquals("OFF", light.getState());
        assertTrue(invoker.getHistory().isEmpty());

        invoker.execute(new TurnOnCommand(light), admin);
        assertNull(invoker.undoLast(guest));
        assertEquals("ON", light.getState());
    }

    @Test
    void historyKeepsNewestFirst() {
        SmartDevice light = DeviceFactory.create("LIGHT", "c-4", "Lamp");
        invoker.execute(new TurnOnCommand(light), admin);
        invoker.execute(new TurnOffCommand(light), admin);
        assertEquals(java.util.List.of("TurnOff(Lamp)", "TurnOn(Lamp)"), invoker.getHistory());
    }
}
