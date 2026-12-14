package edu.neu.csye6300.decorator;

import edu.neu.csye6300.device.SmartDevice;

// Adds voice control: a spoken phrase becomes a device action.
public class VoiceControlDecorator extends DeviceDecorator {

    public VoiceControlDecorator(SmartDevice wrapped) {
        super(wrapped);
    }

    // Returns the action that was run, or null if the phrase was not understood.
    public String handle(String phrase) {
        String p = phrase.toLowerCase();
        System.out.println("[Voice] " + getName() + " heard: \"" + phrase + "\"");
        if (p.contains("clear alarm") || p.contains("stop alarm")) {
            getCurrentState().clearAlarm(this);
            return "clearAlarm";
        }
        if (p.contains("alarm")) {
            getCurrentState().triggerAlarm(this);
            return "triggerAlarm";
        }
        if (p.contains("unlock")) {
            getCurrentState().unlock(this);
            return "unlock";
        }
        if (p.contains("lock")) {
            getCurrentState().lock(this);
            return "lock";
        }
        if (p.contains("turn on") || p.contains("switch on")) {
            getCurrentState().turnOn(this);
            return "turnOn";
        }
        if (p.contains("turn off") || p.contains("switch off")) {
            getCurrentState().turnOff(this);
            return "turnOff";
        }
        if (p.contains("heat") || p.contains("warm")) {
            getCurrentState().heat(this);
            return "heat";
        }
        if (p.contains("cool")) {
            getCurrentState().cool(this);
            return "cool";
        }
        if (p.contains("idle")) {
            getCurrentState().idle(this);
            return "idle";
        }
        return null;
    }
}
