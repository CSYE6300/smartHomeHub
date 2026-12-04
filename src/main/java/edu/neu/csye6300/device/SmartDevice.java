package edu.neu.csye6300.device;

import edu.neu.csye6300.state.DeviceState;

public interface SmartDevice {
    String getId();
    String getName();
    String getType();
    String getState();
    void setState(String state);
    DeviceState getCurrentState();
    void setCurrentState(DeviceState state);
}
