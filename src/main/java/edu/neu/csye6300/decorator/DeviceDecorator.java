package edu.neu.csye6300.decorator;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.state.DeviceState;

public abstract class DeviceDecorator implements SmartDevice {

    protected final SmartDevice wrapped;

    protected DeviceDecorator(SmartDevice wrapped) {
        this.wrapped = wrapped;
    }

    @Override public String getId()    { return wrapped.getId(); }
    @Override public String getName()  { return wrapped.getName(); }
    @Override public String getType()  { return wrapped.getType(); }
    @Override public String getState() { return wrapped.getState(); }
    @Override public void setState(String state)          { wrapped.setState(state); }
    @Override public DeviceState getCurrentState()        { return wrapped.getCurrentState(); }
    @Override public void setCurrentState(DeviceState s)  { wrapped.setCurrentState(s); }
}
