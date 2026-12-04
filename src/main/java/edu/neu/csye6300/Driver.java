package edu.neu.csye6300;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.factory.DeviceFactory;
import edu.neu.csye6300.factory.UserFactory;
import edu.neu.csye6300.hub.SmartHomeHub;
import edu.neu.csye6300.user.User;

public class Driver {
    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("   SmartHomeHub - Group 9 - CSYE 6300");
        System.out.println("============================================\n");

        SmartHomeHub hub = SmartHomeHub.getInstance();

        // --- Part 1: Device + User Registration (Singleton + Factory) ---
        System.out.println("--- Part 1: Device & User Registration ---");

        SmartDevice light1 = DeviceFactory.create("LIGHT",      "light-001",  "Living Room Light");
        SmartDevice light2 = DeviceFactory.create("LIGHT",      "light-002",  "Bedroom Light");
        SmartDevice thermo = DeviceFactory.create("THERMOSTAT", "thermo-001", "Main Thermostat");
        SmartDevice lock   = DeviceFactory.create("LOCK",        "lock-001",   "Front Door Lock");

        hub.addDevice(light1);
        hub.addDevice(light2);
        hub.addDevice(thermo);
        hub.addDevice(lock);

        User admin = UserFactory.createAdmin("Siddharth");
        User guest = UserFactory.createGuest("Guest User");

        hub.addUser(admin);
        hub.addUser(guest);

        hub.printStatus();

        // --- Part 2: Device Control (State Pattern) ---
        System.out.println("--- Part 2: Device Control (State Pattern) ---");

        // Light: OFF → ON → OFF
        System.out.println("\n[Light Control]");
        light1.getCurrentState().turnOn(light1);
        light1.getCurrentState().turnOff(light1);
        light1.getCurrentState().turnOff(light1);   // invalid — already OFF

        // Thermostat: IDLE → HEATING → IDLE → COOLING → IDLE
        System.out.println("\n[Thermostat Control]");
        thermo.getCurrentState().heat(thermo);
        thermo.getCurrentState().idle(thermo);
        thermo.getCurrentState().cool(thermo);
        thermo.getCurrentState().idle(thermo);
        thermo.getCurrentState().heat(thermo);       // valid
        thermo.getCurrentState().cool(thermo);       // invalid — currently HEATING

        // Lock: LOCKED → UNLOCKED → ALARM → LOCKED
        System.out.println("\n[Lock Control]");
        lock.getCurrentState().unlock(lock);
        lock.getCurrentState().triggerAlarm(lock);
        lock.getCurrentState().clearAlarm(lock);
        lock.getCurrentState().lock(lock);           // invalid — already LOCKED

        hub.printStatus();
    }
}
