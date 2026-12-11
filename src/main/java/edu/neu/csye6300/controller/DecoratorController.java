package edu.neu.csye6300.controller;

import edu.neu.csye6300.decorator.BrightnessDecorator;
import edu.neu.csye6300.decorator.EnergyMonitorDecorator;
import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.hub.SmartHomeHub;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/decorators")
public class DecoratorController {

    private final SmartHomeHub hub = SmartHomeHub.getInstance();
    private final Map<String, EnergyMonitorDecorator> energyDecorators = new ConcurrentHashMap<>();
    private final Map<String, BrightnessDecorator> brightnessDecorators = new ConcurrentHashMap<>();

    @PostMapping("/energy/{deviceId}")
    public ResponseEntity<?> wrapEnergy(@PathVariable String deviceId) {
        SmartDevice device = hub.getDevice(deviceId);
        if (device == null) return ResponseEntity.notFound().build();
        if (energyDecorators.containsKey(deviceId)) {
            return ResponseEntity.badRequest().body(Map.of("error", "already wrapped with EnergyMonitor"));
        }
        EnergyMonitorDecorator dec = new EnergyMonitorDecorator(device);
        energyDecorators.put(deviceId, dec);
        hub.addDevice(dec);
        return ResponseEntity.ok(Map.of("deviceId", deviceId, "decorator", "EnergyMonitor", "applied", true));
    }

    @GetMapping("/energy/{deviceId}")
    public ResponseEntity<?> getEnergy(@PathVariable String deviceId) {
        EnergyMonitorDecorator dec = energyDecorators.get(deviceId);
        if (dec == null) return ResponseEntity.notFound().build();
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("deviceId", deviceId);
        resp.put("state", dec.getState());
        resp.put("totalEnergyKwh", String.format("%.6f", dec.getTotalEnergyKwh()));
        return ResponseEntity.ok(resp);
    }

    @DeleteMapping("/energy/{deviceId}")
    public ResponseEntity<?> resetEnergy(@PathVariable String deviceId) {
        EnergyMonitorDecorator dec = energyDecorators.get(deviceId);
        if (dec == null) return ResponseEntity.notFound().build();
        dec.resetEnergy();
        return ResponseEntity.ok(Map.of("deviceId", deviceId, "energyReset", true));
    }

    @PostMapping("/brightness/{deviceId}")
    public ResponseEntity<?> wrapBrightness(@PathVariable String deviceId) {
        SmartDevice device = hub.getDevice(deviceId);
        if (device == null) return ResponseEntity.notFound().build();
        if (!"LIGHT".equals(device.getType())) {
            return ResponseEntity.badRequest().body(Map.of("error", "BrightnessDecorator only applies to LIGHT devices"));
        }
        if (brightnessDecorators.containsKey(deviceId)) {
            return ResponseEntity.badRequest().body(Map.of("error", "already wrapped with Brightness"));
        }
        BrightnessDecorator dec = new BrightnessDecorator(device);
        brightnessDecorators.put(deviceId, dec);
        hub.addDevice(dec);
        return ResponseEntity.ok(Map.of("deviceId", deviceId, "decorator", "Brightness", "applied", true));
    }

    @GetMapping("/brightness/{deviceId}")
    public ResponseEntity<?> getBrightness(@PathVariable String deviceId) {
        BrightnessDecorator dec = brightnessDecorators.get(deviceId);
        if (dec == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Map.of("deviceId", deviceId, "brightness", dec.getBrightness(), "state", dec.getState()));
    }

    @PutMapping("/brightness/{deviceId}")
    public ResponseEntity<?> setBrightness(@PathVariable String deviceId, @RequestBody Map<String, Integer> body) {
        BrightnessDecorator dec = brightnessDecorators.get(deviceId);
        if (dec == null) return ResponseEntity.notFound().build();
        Integer level = body.get("level");
        if (level == null) return ResponseEntity.badRequest().body(Map.of("error", "missing 'level' field"));
        try {
            dec.setBrightness(level);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
        return ResponseEntity.ok(Map.of("deviceId", deviceId, "brightness", dec.getBrightness(), "state", dec.getState()));
    }
}
