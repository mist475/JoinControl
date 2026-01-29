package mist475.join_control.test.mocks;

import java.util.HashSet;

import mist475.join_control.config.JoinControlConfig;

/**
 * Subclass with no-ops for config file reads/writes for unit tests
 */
public class MockConfig extends JoinControlConfig {

    public MockConfig(String controlMode, HashSet<String> allowedMods, HashSet<String> allowedModsVersionConstrained,
        HashSet<String> disallowedMods, HashSet<String> disallowedModsVersionConstrained, int commandOpLevel) {
        super(
            controlMode,
            allowedMods,
            allowedModsVersionConstrained,
            disallowedMods,
            disallowedModsVersionConstrained,
            commandOpLevel);
    }

    // No-ops as we don't want to save/store in our tests

    @Override
    public boolean saveConfig() {
        return true;
    }

    @Override
    public boolean reloadConfig() {
        return true;
    }
}
