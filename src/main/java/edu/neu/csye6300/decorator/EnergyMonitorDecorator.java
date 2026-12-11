package edu.neu.csye6300.decorator;

import edu.neu.csye6300.device.SmartDevice;

public class EnergyMonitorDecorator extends DeviceDecorator {

    private double totalEnergyKwh = 0.0;
    private long onSinceMs = -1;
    private static final double WATTS = 60.0;

    public EnergyMonitorDecorator(SmartDevice wrapped) {
        super(wrapped);
        if ("ON".equals(wrapped.getState())) {
            onSinceMs = System.currentTimeMillis();
        }
    }

    @Override
    public void setState(String state) {
        String prev = wrapped.getState();
        wrapped.setState(state);

        if ("OFF".equals(prev) && "ON".equals(state)) {
            onSinceMs = System.currentTimeMillis();
        } else if ("ON".equals(prev) && !"ON".equals(state) && onSinceMs >= 0) {
            long ms = System.currentTimeMillis() - onSinceMs;
            totalEnergyKwh += (WATTS / 1000.0) * (ms / 3_600_000.0);
            onSinceMs = -1;
        }
    }

    public double getTotalEnergyKwh() {
        if ("ON".equals(wrapped.getState()) && onSinceMs >= 0) {
            long ms = System.currentTimeMillis() - onSinceMs;
            return totalEnergyKwh + (WATTS / 1000.0) * (ms / 3_600_000.0);
        }
        return totalEnergyKwh;
    }

    public void resetEnergy() {
        totalEnergyKwh = 0.0;
        if ("ON".equals(wrapped.getState())) {
            onSinceMs = System.currentTimeMillis();
        } else {
            onSinceMs = -1;
        }
    }
}
