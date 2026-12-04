package edu.neu.csye6300.device;

public class SmartLock implements SmartDevice {
    private final String id;
    private final String name;
    private String state;

    public SmartLock(String id, String name) {
        this.id = id;
        this.name = name;
        this.state = "LOCKED";
    }

    @Override public String getId()   { return id; }
    @Override public String getName() { return name; }
    @Override public String getType() { return "LOCK"; }
    @Override public String getState() { return state; }
    @Override public void setState(String state) { this.state = state; }

    @Override
    public String toString() {
        return String.format("[SmartLock]   %-20s id=%-10s state=%s", name, id, state);
    }
}
