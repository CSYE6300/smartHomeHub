package edu.neu.csye6300.command;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.state.DeviceState;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Macro command: runs a whole scene, and undo puts every device back the way it was.
public class SceneCommand implements Command {
    private final String sceneName;
    private final Runnable scene;
    private final Collection<SmartDevice> devices;
    private final List<SmartDevice> touched = new ArrayList<>();
    private final Map<SmartDevice, String> savedState = new HashMap<>();
    private final Map<SmartDevice, DeviceState> savedStateObject = new HashMap<>();

    public SceneCommand(String sceneName, Runnable scene, Collection<SmartDevice> devices) {
        this.sceneName = sceneName;
        this.scene = scene;
        this.devices = devices;
    }

    @Override
    public void execute() {
        touched.clear();
        savedState.clear();
        savedStateObject.clear();
        for (SmartDevice d : devices) {
            touched.add(d);
            savedState.put(d, d.getState());
            savedStateObject.put(d, d.getCurrentState());
        }
        scene.run();
    }

    @Override
    public void undo() {
        for (SmartDevice d : touched) {
            d.setCurrentState(savedStateObject.get(d));
            d.setState(savedState.get(d));
        }
        System.out.println("[Scene] " + sceneName + " undone, " + touched.size() + " devices restored");
    }

    @Override
    public String getDescription() { return "Scene(" + sceneName + ")"; }
}
