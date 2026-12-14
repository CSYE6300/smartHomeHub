package edu.neu.csye6300.hub;

import edu.neu.csye6300.composite.DeviceGroup;
import edu.neu.csye6300.db.DatabaseManager;
import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.user.User;
import edu.neu.csye6300.command.CommandInvoker;
import java.sql.*;
import java.util.*;
import edu.neu.csye6300.observer.MotionSensor;
import edu.neu.csye6300.strategy.AutomationEngine;

public class SmartHomeHub {
    private static SmartHomeHub instance;
    private final Map<String, SmartDevice> devices = new LinkedHashMap<>();
    private final Map<String, User> users = new LinkedHashMap<>();
    private final Map<String, MotionSensor> sensors = new LinkedHashMap<>();
    private final Map<String, DeviceGroup> groups = new LinkedHashMap<>();
    private final CommandInvoker commandInvoker = new CommandInvoker();
    private final AutomationEngine automationEngine = new AutomationEngine();
    private final DatabaseManager db;

    private SmartHomeHub() {
        db = DatabaseManager.getInstance();
    }

    public static SmartHomeHub getInstance() {
        if (instance == null) {
            instance = new SmartHomeHub();
        }
        return instance;
    }

    public void addDevice(SmartDevice device) {
        devices.put(device.getId(), device);
        persistDevice(device);
        System.out.println("[Hub] Registered: " + device);
    }

    public void addUser(User user) {
        users.put(user.getId(), user);
        persistUser(user);
        System.out.println("[Hub] Registered: " + user);
    }

    public SmartDevice getDevice(String id)  { return devices.get(id); }
    public User getUser(String id)           { return users.get(id); }
    public Collection<SmartDevice> getAllDevices() { return devices.values(); }
    public Collection<User> getAllUsers()          { return users.values(); }
    public CommandInvoker getCommandInvoker() { return commandInvoker; }
    public AutomationEngine getAutomationEngine() { return automationEngine; }

    public void addSensor(MotionSensor sensor) {
        sensors.put(sensor.getId(), sensor);
        System.out.println("[Hub] Registered sensor: " + sensor.getId() + " @ " + sensor.getLocation());
    }
    public MotionSensor getSensor(String id)        { return sensors.get(id); }
    public Collection<MotionSensor> getAllSensors() { return sensors.values(); }

    public void addGroup(DeviceGroup group) {
        groups.put(group.getId(), group);
        System.out.println("[Hub] Registered group: " + group.getName());
    }
    public DeviceGroup getGroup(String id)        { return groups.get(id); }
    public Collection<DeviceGroup> getAllGroups() { return groups.values(); }

    public void printStatus() {
        System.out.println("\n========== SmartHomeHub Status ==========");
        System.out.println("DEVICES:");
        devices.values().forEach(d -> System.out.println("  " + d));
        System.out.println("USERS:");
        users.values().forEach(u -> System.out.println("  " + u));
        System.out.println("=========================================\n");
    }

    private void persistDevice(SmartDevice d) {
        if (db.getConnection() == null) return;
        String sql = """
            INSERT INTO devices (id, name, type, state) VALUES (?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET state = EXCLUDED.state
            """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, d.getId());
            ps.setString(2, d.getName());
            ps.setString(3, d.getType());
            ps.setString(4, d.getState());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB] persist device failed: " + e.getMessage());
        }
    }

    private void persistUser(User u) {
        if (db.getConnection() == null) return;
        String sql = "INSERT INTO users (id, name, role) VALUES (?, ?, ?) ON CONFLICT (id) DO NOTHING";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, u.getId());
            ps.setString(2, u.getName());
            ps.setString(3, u.getRole().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB] persist user failed: " + e.getMessage());
        }
    }
}
