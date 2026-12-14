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
        return "ON".equals(getState()) ? brightness : 0;
    }

    public void setBrightness(int level) {
        if (level < 0 || level > 100) {
            throw new IllegalArgumentException("Brightness must be 0-100");
        }
        // 0 just turns the light off; the last real level is kept for when it comes back on
        if (level > 0) this.brightness = level;
        if (level == 0 && "ON".equals(getState())) {
            getCurrentState().turnOff(this);
        } else if (level > 0 && "OFF".equals(getState())) {
            getCurrentState().turnOn(this);
        }
    }
}
