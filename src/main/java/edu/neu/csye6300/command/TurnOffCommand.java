package edu.neu.csye6300.command;

import edu.neu.csye6300.device.SmartDevice;

public class TurnOffCommand implements Command {
    private final SmartDevice device;

    public TurnOffCommand(SmartDevice device) {
        this.device = device;
    }

    @Override public void execute() { device.getCurrentState().turnOff(device); }
    @Override public void undo()    { device.getCurrentState().turnOn(device); }
    @Override public String getDescription() { return "TurnOff(" + device.getName() + ")"; }
}
