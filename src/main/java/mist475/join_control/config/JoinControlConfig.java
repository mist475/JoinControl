package mist475.join_control.config;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.AbstractMap;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.minecraft.launchwrapper.Launch;
import net.minecraft.util.MathHelper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import cpw.mods.fml.common.versioning.InvalidVersionSpecificationException;
import mist475.join_control.JoinControl;
import mist475.join_control.VersionRangeWrapper;

/**
 * IO handling for the stored data
 * Uses concrete types (HashSet) rather than interfaces to ensure data is serialized into mutable data
 */
public class JoinControlConfig {

    private static final Gson gson = new GsonBuilder().setPrettyPrinting()
        .create();
    private static final Type joinControlConfigType = new TypeToken<JoinControlConfig>() {}.getType();

    private String controlMode;
    @SuppressWarnings("unused")
    public final String controlModeComment = "Type of comparison. Allowed are "
        + Arrays.toString(JoinControlManager.ControlMode.values());
    private final HashSet<String> allowedMods;
    @SuppressWarnings("unused")
    public final String allowedModsComment = "list of allowed mods without a version constraint";
    private final HashSet<String> allowedModsVersionConstrained;
    @SuppressWarnings("unused")
    public final String allowedModsVersionConstrainedComment = "List of mods only allowed if it matches the defined version. This is checked using the maven range specification. Written as {modid}@{version}. So unimixins@[0.0.20,) means unimixins version 0.0.20 and later";
    private final HashSet<String> disallowedMods;
    @SuppressWarnings("unused")
    public final String disallowedModsComment = "List of disallowed mods without a version constraint";
    private final HashSet<String> disallowedModsVersionConstrained;
    @SuppressWarnings("unused")
    public final String disallowedModsVersionConstrainedComment = "List of mods only disallowed if it matches the defined version. This is checked using the maven range specification. Written as {modid}@{version}. So unimixins@[0.0.20,) means unimixins version 0.0.20 and later";
    private final int commandOpLevel;
    @SuppressWarnings("unused")
    public final String commandOpLevelComment = "Op level required to use the join_control commands, can only be changed by modifying the config file, not by editing config via commands. Range 0-4, default 4";

    public JoinControlConfig(String controlMode, HashSet<String> allowedMods,
        HashSet<String> allowedModsVersionConstrained, HashSet<String> disallowedMods,
        HashSet<String> disallowedModsVersionConstrained, int commandOpLevel) {
        this.controlMode = controlMode;
        this.allowedMods = allowedMods;
        this.allowedModsVersionConstrained = allowedModsVersionConstrained;
        this.disallowedMods = disallowedMods;
        this.disallowedModsVersionConstrained = disallowedModsVersionConstrained;
        this.commandOpLevel = MathHelper.clamp_int(commandOpLevel, 0, 4);
    }

    /**
     * Separate function so the reload function can be mocked in tests
     */
    public static void initializeConfig() {
        loadConfig();
    }

    /**
     * Load the config fields, ignoring any current changes
     */
    public boolean reloadConfig() {
        return loadConfig();
    }

    private static boolean loadConfig() {
        var configFile = new File(Launch.minecraftHome, "config/join_control.json");
        if (configFile.exists() && configFile.canRead() && configFile.canWrite()) {
            try (var reader = Files.newBufferedReader(configFile.toPath(), StandardCharsets.UTF_8)) {
                JoinControl.INSTANCE.setConfig(new JoinControlManager(gson.fromJson(reader, joinControlConfigType)));
                return true;
            } catch (Exception e1) {
                JoinControl.LOGGER.error("Failed to convert json file to JoinControlConfig");
                return false;
            }
        } else if (!configFile.exists()) {
            var config = defaultFields();
            JoinControl.INSTANCE.setConfig(new JoinControlManager(config));
            return config.saveConfig();
        } else {
            throw new RuntimeException("unable to read/write to config file, fix your filesystem permissions");
        }
    }

    public boolean saveConfig() {
        var configFile = new File(Launch.minecraftHome, "config/join_control.json");
        try (var writer = new OutputStreamWriter(
            new FileOutputStream(configFile.getAbsoluteFile()),
            StandardCharsets.UTF_8)) {
            gson.toJson(this, joinControlConfigType, writer);
            writer.flush();
            JoinControl.LOGGER.info("Successfully written to config file");
            return true;
        } catch (IOException e) {
            JoinControl.LOGGER.info("Failed to write to config file");
            return false;
        }
    }

    private static JoinControlConfig defaultFields() {
        return new JoinControlConfig(
            JoinControlManager.ControlMode.FILTER.name(),
            new HashSet<>(),
            new HashSet<>(),
            new HashSet<>(),
            new HashSet<>(),
            4);
    }

    public Map<String, VersionRangeWrapper> getAllowedModsVersionConstrainedParsed() {
        return readConstraints(allowedModsVersionConstrained);
    }

    public Map<String, VersionRangeWrapper> getDisallowedModsVersionConstrainedParsed() {
        return readConstraints(disallowedModsVersionConstrained);
    }

    public Set<String> getAllowedMods() {
        return allowedMods;
    }

    public Set<String> getDisallowedMods() {
        return disallowedMods;
    }

    public JoinControlManager.ControlMode getControlMode() {
        return JoinControlManager.ControlMode.valueOf(controlMode);
    }

    public int getCommandOpLevel() {
        return commandOpLevel;
    }

    public List<String> getAllAllowed() {
        return Stream.concat(allowedMods.stream(), allowedModsVersionConstrained.stream())
            .collect(Collectors.toList());
    }

    public List<String> getAllDisallowed() {
        return Stream.concat(disallowedMods.stream(), disallowedModsVersionConstrained.stream())
            .collect(Collectors.toList());
    }

    public void addAllowedMod(String mod) {
        allowedMods.add(mod);
        saveConfig();
    }

    public void addAllowedModVersionConstrained(String modEntry) {
        allowedModsVersionConstrained.add(modEntry);
        saveConfig();
    }

    public void addDisallowedMod(String mod) {
        disallowedMods.add(mod);
        saveConfig();
    }

    public void addDisallowedModVersionConstrained(String modEntry) {
        disallowedModsVersionConstrained.add(modEntry);
        saveConfig();
    }

    public void removeAllowedMod(String mod) {
        allowedMods.remove(mod);
        allowedModsVersionConstrained.removeIf(s -> s.startsWith(mod));
        saveConfig();
    }

    public void removeDisallowedMod(String mod) {
        disallowedMods.remove(mod);
        disallowedModsVersionConstrained.removeIf(s -> s.startsWith(mod));
        saveConfig();
    }

    public void setControlMode(JoinControlManager.ControlMode controlMode) {
        this.controlMode = controlMode.name();
        saveConfig();
    }

    public static Optional<Map.Entry<String, VersionRangeWrapper>> toEntry(String entry) {
        var split = entry.split("@");
        if (split.length != 2) {
            return Optional.empty();
        }
        try {
            return Optional.of(new AbstractMap.SimpleEntry<>(split[0], new VersionRangeWrapper(split[1])));
        } catch (InvalidVersionSpecificationException e) {
            return Optional.empty();
        }
    }

    private static Map<String, VersionRangeWrapper> readConstraints(Set<String> versions) {
        try {
            return new HashMap<>(
                versions.stream()
                    .map(JoinControlConfig::toEntry)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
