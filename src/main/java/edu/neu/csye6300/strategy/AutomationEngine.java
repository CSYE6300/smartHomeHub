package edu.neu.csye6300.strategy;

import edu.neu.csye6300.hub.SmartHomeHub;

import java.util.LinkedHashMap;
import java.util.Map;

public class AutomationEngine {

    private final Map<String, AutomationRule> rules = new LinkedHashMap<>();
    private AutomationRule activeRule;

    public AutomationEngine() {
        register(new MotionLightRule());
        register(new SecurityLockdownRule());
        register(new EnergySavingRule());
    }

    private void register(AutomationRule rule) {
        rules.put(rule.getName(), rule);
    }

    public boolean setRule(String name) {
        AutomationRule rule = rules.get(name);
        if (rule == null) return false;
        activeRule = rule;
        System.out.println("[AutomationEngine] Active rule set to: " + name);
        return true;
    }

    public void execute(SmartHomeHub hub) {
        if (activeRule == null) {
            System.out.println("[AutomationEngine] No active rule set");
            return;
        }
        System.out.println("[AutomationEngine] Executing rule: " + activeRule.getName());
        activeRule.apply(hub);
    }

    public AutomationRule getActiveRule() { return activeRule; }
    public Map<String, AutomationRule> getAllRules() { return rules; }
}
