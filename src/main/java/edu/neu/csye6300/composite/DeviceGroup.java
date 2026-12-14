package edu.neu.csye6300.composite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DeviceGroup implements DeviceComponent {
    private final String id;
    private final String name;
    private final List<DeviceComponent> children = new ArrayList<>();

    public DeviceGroup(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public void add(DeviceComponent component) {
        children.add(component);
        System.out.println("[DeviceGroup] " + name + " added: " + component.getName());
    }

    public void remove(DeviceComponent component) {
        children.remove(component);
    }

    public List<DeviceComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override public String getId()   { return id; }
    @Override public String getName() { return name; }

    @Override
    public void turnOn() {
        System.out.println("[DeviceGroup] Turning ON all devices in group: " + name);
        children.forEach(DeviceComponent::turnOn);
    }

    @Override
    public void turnOff() {
        System.out.println("[DeviceGroup] Turning OFF all devices in group: " + name);
        children.forEach(DeviceComponent::turnOff);
    }

    @Override
    public void lock() {
        System.out.println("[DeviceGroup] Locking all devices in group: " + name);
        children.forEach(DeviceComponent::lock);
    }

    @Override
    public void unlock() {
        System.out.println("[DeviceGroup] Unlocking all devices in group: " + name);
        children.forEach(DeviceComponent::unlock);
    }

    // True if the component (same kind, same id) is anywhere inside this group, at any depth.
    public boolean contains(DeviceComponent component) {
        for (DeviceComponent child : children) {
            if (child.getClass() == component.getClass() && child.getId().equals(component.getId())) return true;
            if (child instanceof DeviceGroup g && g.contains(component)) return true;
        }
        return false;
    }
}
