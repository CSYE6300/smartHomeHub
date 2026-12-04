package edu.neu.csye6300.device;

public class Thermostat implements SmartDevice {
    private final String id;
    private final String name;
    private String state;
    private int temperature;

    public Thermostat(String id, String name) {
        this.id = id;
        this.name = name;
        this.state = "IDLE";
        this.temperature = 70;
    }

    @Override public String getId()   { return id; }
    @Override public String getName() { return name; }
    @Override public String getType() { return "THERMOSTAT"; }
    @Override public String getState() { return state; }
    @Override public void setState(String state) { this.state = state; }

    public int getTemperature() { return temperature; }
    public void setTemperature(int temperature) { this.temperature = temperature; }

    @Override
    public String toString() {
        return String.format("[Thermostat]  %-20s id=%-10s state=%-8s temp=%d°F", name, id, state, temperature);
    }
}
