package edu.neu.csye6300.device;

import edu.neu.csye6300.state.DeviceState;
import edu.neu.csye6300.state.OffState;

public class SmartLight implements SmartDevice {
    private final String id;
    private final String name;
    private String state;
    private DeviceState currentState;

    public SmartLight(String id, String name) {
        this.id = id;
        this.name = name;
        this.state = "OFF";
        this.currentState = new OffState();
    }

    @Override public String getId()   { return id; }
    @Override public String getName() { return name; }
    @Override public String getType() { return "LIGHT"; }
    @Override public String getState() { return state; }
    @Override public void setState(String state) { this.state = state; }
    @Override public DeviceState getCurrentState() { return currentState; }
    @Override public void setCurrentState(DeviceState state) { this.currentState = state; }

    @Override
    public String toString() {
        return String.format("[SmartLight]  %-20s id=%-10s state=%s", name, id, state);
    }
}
