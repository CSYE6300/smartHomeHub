package edu.neu.csye6300.command;

import edu.neu.csye6300.device.SmartDevice;

public class UnlockCommand implements Command {
    private final SmartDevice device;

    public UnlockCommand(SmartDevice device) {
        this.device = device;
    }

    @Override public void execute() { device.getCurrentState().unlock(device); }
    @Override public void undo()    { device.getCurrentState().lock(device); }
    @Override public String getDescription() { return "Unlock(" + device.getName() + ")"; }
}
