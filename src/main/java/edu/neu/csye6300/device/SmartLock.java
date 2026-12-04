package edu.neu.csye6300.device;

import edu.neu.csye6300.state.DeviceState;
import edu.neu.csye6300.state.LockedState;

public class SmartLock implements SmartDevice {
    private final String id;
    private final String name;
    private String state;
    private DeviceState currentState;

    public SmartLock(String id, String name) {
        this.id = id;
        this.name = name;
        this.state = "LOCKED";
        this.currentState = new LockedState();
    }

    @Override public String getId()   { return id; }
    @Override public String getName() { return name; }
    @Override public String getType() { return "LOCK"; }
    @Override public String getState() { return state; }
    @Override public void setState(String state) { this.state = state; }
    @Override public DeviceState getCurrentState() { return currentState; }
    @Override public void setCurrentState(DeviceState state) { this.currentState = state; }

    @Override
    public String toString() {
        return String.format("[SmartLock]   %-20s id=%-10s state=%s", name, id, state);
    }
}
