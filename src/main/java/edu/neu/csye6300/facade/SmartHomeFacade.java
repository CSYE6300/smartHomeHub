package edu.neu.csye6300.facade;

import edu.neu.csye6300.command.SceneCommand;
import edu.neu.csye6300.hub.SmartHomeHub;
import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.user.User;

public class SmartHomeFacade {

    private final SmartHomeHub hub;

    public SmartHomeFacade(SmartHomeHub hub) {
        this.hub = hub;
    }

    // Runs a scene as one command, so a single undo reverts the whole scene.
    public boolean runScene(String scene, User user) {
        Runnable action = switch (scene) {
            case "leaveHome"  -> this::leaveHome;
            case "arriveHome" -> this::arriveHome;
            case "nightMode"  -> this::nightMode;
            case "movieMode"  -> this::movieMode;
            default           -> null;
        };
        if (action == null) return false;
        hub.getCommandInvoker().execute(new SceneCommand(scene, action, hub.getAllDevices()), user);
        return true;
    }

    public void leaveHome() {
        System.out.println("[Scene] leaveHome: turning off all lights, locking all locks");
        for (SmartDevice d : hub.getAllDevices()) {
            switch (d.getType()) {
                case "LIGHT" -> d.getCurrentState().turnOff(d);
                case "LOCK"  -> d.getCurrentState().lock(d);
            }
        }
    }

    public void arriveHome() {
        System.out.println("[Scene] arriveHome: turning on lights, unlocking locks");
        for (SmartDevice d : hub.getAllDevices()) {
            switch (d.getType()) {
                case "LIGHT" -> d.getCurrentState().turnOn(d);
                case "LOCK"  -> d.getCurrentState().unlock(d);
            }
        }
    }

    public void nightMode() {
        System.out.println("[Scene] nightMode: turning off lights, locking all locks, setting thermostats to idle");
        for (SmartDevice d : hub.getAllDevices()) {
            switch (d.getType()) {
                case "LIGHT"      -> d.getCurrentState().turnOff(d);
                case "LOCK"       -> d.getCurrentState().lock(d);
                case "THERMOSTAT" -> d.getCurrentState().idle(d);
            }
        }
    }

    public void movieMode() {
        System.out.println("[Scene] movieMode: dimming lights (off), setting thermostat to cool");
        for (SmartDevice d : hub.getAllDevices()) {
            switch (d.getType()) {
                case "LIGHT"      -> d.getCurrentState().turnOff(d);
                case "THERMOSTAT" -> d.getCurrentState().cool(d);
            }
        }
    }
}
