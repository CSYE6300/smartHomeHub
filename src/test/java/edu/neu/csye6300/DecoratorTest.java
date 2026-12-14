package edu.neu.csye6300;

import edu.neu.csye6300.composite.DeviceGroup;
import edu.neu.csye6300.composite.DeviceLeaf;
import edu.neu.csye6300.decorator.BrightnessDecorator;
import edu.neu.csye6300.decorator.EnergyMonitorDecorator;
import edu.neu.csye6300.decorator.VoiceControlDecorator;
import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.factory.DeviceFactory;
import edu.neu.csye6300.hub.SmartHomeHub;
import edu.neu.csye6300.observer.LightAutomationObserver;
import edu.neu.csye6300.observer.MotionSensor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DecoratorTest {
    private final SmartHomeHub hub = SmartHomeHub.getInstance();

    @Test
    void energyMonitorCountsTimeSpentOn() throws InterruptedException {
        EnergyMonitorDecorator light = new EnergyMonitorDecorator(DeviceFactory.create("LIGHT", "d-1", "Light"));
        assertEquals(0.0, light.getTotalEnergyKwh());

        light.getCurrentState().turnOn(light);
        Thread.sleep(20);
        light.getCurrentState().turnOff(light);
        double used = light.getTotalEnergyKwh();
        assertTrue(used > 0);

        Thread.sleep(20);
        assertEquals(used, light.getTotalEnergyKwh()); // nothing added while off

        light.resetEnergy();
        assertEquals(0.0, light.getTotalEnergyKwh());
    }

    @Test
    void brightnessZeroTurnsLightOff() {
        BrightnessDecorator light = new BrightnessDecorator(DeviceFactory.create("LIGHT", "d-2", "Light"));
        light.setBrightness(60);
        assertEquals("ON", light.getState());
        assertEquals(60, light.getBrightness());

        light.setBrightness(0);
        assertEquals("OFF", light.getState());
        assertEquals(0, light.getBrightness());

        assertThrows(IllegalArgumentException.class, () -> light.setBrightness(101));
    }

    @Test
    void brightnessComesBackAtLastLevel() {
        BrightnessDecorator light = new BrightnessDecorator(DeviceFactory.create("LIGHT", "d-8", "Light"));
        light.setBrightness(40);
        light.setBrightness(0);
        light.getCurrentState().turnOn(light); // turned back on by a sensor, group or scene
        assertEquals(40, light.getBrightness());
    }

    @Test
    void brightnessOnlyForLights() {
        assertThrows(IllegalArgumentException.class,
            () -> new BrightnessDecorator(DeviceFactory.create("LOCK", "d-3", "Lock")));
    }

    @Test
    void voicePhrasesBecomeActions() {
        VoiceControlDecorator light = new VoiceControlDecorator(DeviceFactory.create("LIGHT", "d-4", "Light"));
        assertEquals("turnOn", light.handle("Turn on the light"));
        assertEquals("ON", light.getState());
        assertEquals("turnOff", light.handle("please turn off the light"));
        assertEquals("OFF", light.getState());
        assertNull(light.handle("make me a sandwich"));

        VoiceControlDecorator lock = new VoiceControlDecorator(DeviceFactory.create("LOCK", "d-5", "Door"));
        assertEquals("unlock", lock.handle("unlock the door"));
        assertEquals("UNLOCKED", lock.getState());
        assertEquals("lock", lock.handle("lock the door"));
        assertEquals("LOCKED", lock.getState());

        VoiceControlDecorator thermostat = new VoiceControlDecorator(DeviceFactory.create("THERMOSTAT", "d-6", "Heat"));
        assertEquals("heat", thermostat.handle("heat the room"));
        assertEquals("HEATING", thermostat.getState());
    }

    @Test
    void decoratorsStack() {
        SmartDevice base = DeviceFactory.create("LIGHT", "d-7", "Light");
        EnergyMonitorDecorator energy = new EnergyMonitorDecorator(base);
        VoiceControlDecorator voice = new VoiceControlDecorator(energy);

        voice.handle("turn on");
        assertEquals("ON", base.getState());
        assertEquals("ON", energy.getState());
    }

    @Test
    void groupUsesDecoratorAddedAfterDeviceJoined() throws InterruptedException {
        SmartDevice light = TestData.device("LIGHT");
        DeviceGroup room = new DeviceGroup(TestData.id("room"), "Room");
        room.add(new DeviceLeaf(light));

        EnergyMonitorDecorator energy = new EnergyMonitorDecorator(light);
        hub.addDevice(energy); // decorator replaces the device in the hub

        room.turnOn();
        Thread.sleep(20);
        room.turnOff();

        assertTrue(energy.getTotalEnergyKwh() > 0);
    }

    @Test
    void observerUsesDecoratorAddedAfterSubscribing() throws InterruptedException {
        SmartDevice light = TestData.device("LIGHT");
        MotionSensor sensor = new MotionSensor(TestData.id("sensor"), "Hall");
        sensor.addObserver(new LightAutomationObserver(light));

        EnergyMonitorDecorator energy = new EnergyMonitorDecorator(light);
        hub.addDevice(energy);

        sensor.detectMotion();
        Thread.sleep(20);

        assertEquals("ON", energy.getState());
        assertTrue(energy.getTotalEnergyKwh() > 0); // only true if the motion went through the decorator
    }
}
