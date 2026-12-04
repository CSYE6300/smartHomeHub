package edu.neu.csye6300.device;

public interface SmartDevice {
    String getId();
    String getName();
    String getType();
    String getState();
    void setState(String state);
}
