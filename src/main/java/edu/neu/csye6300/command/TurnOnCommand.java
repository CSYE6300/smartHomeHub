package edu.neu.csye6300.command;

import edu.neu.csye6300.device.SmartDevice;

public class TurnOnCommand implements Command {
    private final SmartDevice device;

    public TurnOnCommand(SmartDevice device) {
        this.device = device;
    }

    @Override public void execute() { device.getCurrentState().turnOn(device); }
    @Override public void undo()    { device.getCurrentState().turnOff(device); }
    @Override public String getDescription() { return "TurnOn(" + device.getName() + ")"; }
}
