package edu.neu.csye6300.strategy;

import edu.neu.csye6300.hub.SmartHomeHub;

public interface AutomationRule {
    String getName();
    String getDescription();
    void apply(SmartHomeHub hub);
}
