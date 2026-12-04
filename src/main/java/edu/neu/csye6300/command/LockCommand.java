package edu.neu.csye6300.command;

import edu.neu.csye6300.device.SmartDevice;

public class LockCommand implements Command {
    private final SmartDevice device;

    public LockCommand(SmartDevice device) {
        this.device = device;
    }

    @Override public void execute() { device.getCurrentState().lock(device); }
    @Override public void undo()    { device.getCurrentState().unlock(device); }
    @Override public String getDescription() { return "Lock(" + device.getName() + ")"; }
}
