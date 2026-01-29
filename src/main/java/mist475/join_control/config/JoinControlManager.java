package mist475.join_control.config;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;

import org.apache.commons.lang3.EnumUtils;

import mist475.join_control.VersionRangeWrapper;

/**
 * Implementation details of the mod
 */
public class JoinControlManager {

    public enum ControlMode {

        EXACT(JoinControlManager::exact),
        MINIMUM(JoinControlManager::minimum),
        MAXIMUM(JoinControlManager::maximum),
        FILTER(JoinControlManager::filter);

        private final BiPredicate<JoinControlManager, Map<String, String>> predicate;

        ControlMode(BiPredicate<JoinControlManager, Map<String, String>> filter) {
            this.predicate = filter;
        }

        public BiPredicate<JoinControlManager, Map<String, String>> getPredicate() {
            return predicate;
        }
    }

    private final JoinControlConfig joinControlConfig;
    private final Map<String, VersionRangeWrapper> allowedModsVersionConstrained;
    private final Set<String> disallowedMods;
    private final Map<String, VersionRangeWrapper> disallowedModsVersionConstrained;
    private final Set<String> allowedNames;
    private ControlMode mode;

    /**
     * Create instance based on config, creating mutable copies of the fields copied as-is
     */
    public JoinControlManager(JoinControlConfig joinControlConfig) {
        this.allowedModsVersionConstrained = joinControlConfig.getAllowedModsVersionConstrainedParsed();
        this.disallowedMods = new HashSet<>(joinControlConfig.getDisallowedMods());
        this.disallowedModsVersionConstrained = joinControlConfig.getDisallowedModsVersionConstrainedParsed();
        this.allowedNames = new HashSet<>(joinControlConfig.getAllowedMods());
        allowedNames.addAll(allowedModsVersionConstrained.keySet());
        this.mode = joinControlConfig.getControlMode();
        this.joinControlConfig = joinControlConfig;
    }

    /**
     * Try to add the mod to the allowed mods section
     *
     * @return true if success
     */
    public boolean addToAllowed(String modEntry) {
        if (modEntry.contains("@")) {
            return JoinControlConfig.toEntry(modEntry)
                .map(entry -> {
                    allowedModsVersionConstrained.put(entry.getKey(), entry.getValue());
                    allowedNames.add(entry.getKey());
                    joinControlConfig.addAllowedModVersionConstrained(modEntry);
                    return true;
                })
                .orElse(false);
        } else {
            allowedNames.add(modEntry);
            joinControlConfig.addAllowedMod(modEntry);
            return true;
        }
    }

    /**
     * Try to add the mod to the disallowed mods section
     *
     * @return true if success
     */
    public boolean addToDisallowed(String modEntry) {
        if (modEntry.contains("@")) {
            return JoinControlConfig.toEntry(modEntry)
                .map(entry -> {
                    disallowedModsVersionConstrained.put(entry.getKey(), entry.getValue());
                    joinControlConfig.addDisallowedModVersionConstrained(modEntry);
                    return true;
                })
                .orElse(false);
        } else {
            disallowedMods.add(modEntry);
            joinControlConfig.addDisallowedMod(modEntry);
            return true;
        }
    }

    /**
     * Try to remove the mod from the allowed mods section
     *
     * @return true if success (mod was present)
     */
    public boolean removeFromAllowed(String mod) {
        var res1 = allowedModsVersionConstrained.remove(mod) == null;
        var res2 = allowedNames.remove(mod);
        joinControlConfig.removeAllowedMod(mod);
        return res1 || res2;
    }

    /**
     * Try to remove the mod from the allowed mods section
     *
     * @return true if success (mod was present)
     */
    public boolean removeFromDisallowed(String mod) {
        var res1 = disallowedModsVersionConstrained.remove(mod) == null;
        var res2 = disallowedMods.remove(mod);
        joinControlConfig.removeDisallowedMod(mod);
        return res1 || res2;
    }

    public boolean setMode(String mode) {
        if (EnumUtils.isValidEnum(JoinControlManager.ControlMode.class, mode)) {
            this.mode = JoinControlManager.ControlMode.valueOf(mode);
            this.joinControlConfig.setControlMode(this.mode);
            return true;
        }
        return false;
    }

    public boolean matches(Map<String, String> client) {
        return mode.getPredicate()
            .test(this, client);
    }

    public int getCommandOpLevel() {
        return joinControlConfig.getCommandOpLevel();
    }

    public List<String> getAllAllowedMods() {
        return joinControlConfig.getAllAllowed();
    }

    public List<String> getAllDisallowedMods() {
        return joinControlConfig.getAllDisallowed();
    }

    public boolean reloadConfig() {
        return joinControlConfig.reloadConfig();
    }

    /**
     * Allow the client if they have exactly the same mods/versions as defined in the allowed mods section
     */
    private boolean exact(Map<String, String> client) {
        // check size
        if (client.size() != allowedNames.size()) {
            return false;
        }

        // check if all the mods are present (regardless of version)
        if (!allowedNames.containsAll(client.keySet())) {
            return false;
        }

        var copy = new HashMap<>(client);
        // only keep mods with a version constraint
        copy.keySet()
            .retainAll(allowedModsVersionConstrained.keySet());

        // loop over those left and check the version
        for (var clientEntry : copy.entrySet()) {
            if (!allowedModsVersionConstrained.get(clientEntry.getKey())
                .containsVersion(clientEntry.getValue())) {
                return false;
            }
        }

        return true;
    }

    /**
     * Allow the client if they have all the mods/versions as defined in the allowed mods section and none of the mods
     * in the disallowed section
     */
    private boolean minimum(Map<String, String> client) {

        // check if the client has any mods not present
        if (!client.keySet()
            .containsAll(allowedNames)) {
            return false;
        }

        for (var clientMod : client.entrySet()) {
            // reject if it's in disallowedMods || disallowedModsVersionConstrained w/version or
            // allowedModsVersionConstrained without the proper version
            if (disallowedMods.contains(clientMod.getKey())
                || (disallowedModsVersionConstrained.containsKey(clientMod.getKey())
                    && disallowedModsVersionConstrained.get(clientMod.getKey())
                        .containsVersion(clientMod.getValue()))
                || (allowedModsVersionConstrained.containsKey(clientMod.getKey())
                    && !allowedModsVersionConstrained.get(clientMod.getKey())
                        .containsVersion(clientMod.getValue()))) {
                return false;
            }
        }

        return true;
    }

    /**
     * allow the client if they only have mods/versions from the allowed mods section
     */
    private boolean maximum(Map<String, String> client) {
        for (var clientMod : client.entrySet()) {
            if (!allowedNames.contains(clientMod.getKey())
                || (allowedModsVersionConstrained.containsKey(clientMod.getKey())
                    && !allowedModsVersionConstrained.get(clientMod.getKey())
                        .containsVersion(clientMod.getValue()))) {
                return false;
            }
        }

        return true;
    }

    /**
     * allow the client if they have none of the mods/versions from the disallowed mods section
     */
    private boolean filter(Map<String, String> client) {
        for (var clientMod : client.entrySet()) {
            if (disallowedMods.contains(clientMod.getKey())
                || (disallowedModsVersionConstrained.containsKey(clientMod.getKey())
                    && disallowedModsVersionConstrained.get(clientMod.getKey())
                        .containsVersion(clientMod.getValue()))) {
                return false;
            }
        }

        return true;
    }
}
