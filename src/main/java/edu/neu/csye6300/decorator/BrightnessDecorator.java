package edu.neu.csye6300.decorator;

import edu.neu.csye6300.device.SmartDevice;

public class BrightnessDecorator extends DeviceDecorator {

    private int brightness = 100;

    public BrightnessDecorator(SmartDevice wrapped) {
        super(wrapped);
        if (!"LIGHT".equals(wrapped.getType())) {
            throw new IllegalArgumentException("BrightnessDecorator only applies to LIGHT devices");
        }
    }

    public int getBrightness() {
        return "ON".equals(wrapped.getState()) ? brightness : 0;
    }

    public void setBrightness(int level) {
        if (level < 0 || level > 100) {
            throw new IllegalArgumentException("Brightness must be 0-100");
        }
        this.brightness = level;
        if (level == 0) {
            wrapped.setState("OFF");
        } else if ("OFF".equals(wrapped.getState())) {
            wrapped.setState("ON");
        }
    }
}
