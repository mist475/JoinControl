package mist475.join_control;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;

import org.apache.commons.lang3.EnumUtils;

import cpw.mods.fml.common.versioning.InvalidVersionSpecificationException;
import mist475.join_control.config.JoinControlManager;

/**
 * Command to change the various mod options in-game
 */
public class CommandJoinControl extends CommandBase {

    /**
     * All subcommands that change a config setting
     */
    private enum UpdateCommandModes {
        ADD_ALLOWED,
        ADD_DISALLOWED,
        REMOVE_ALLOWED,
        REMOVE_DISALLOWED,
        CHANGE_MODE,
    }

    /**
     * All command options
     * Stream.toList() does not exist in J8, hence the SuppressWarnings
     */
    @SuppressWarnings("SimplifyStreamApiCallChains")
    private static final List<String> commandModes = Stream.concat(
        Arrays.stream(UpdateCommandModes.values())
            .map(UpdateCommandModes::name),
        Stream.of("LIST", "MATCH", "RELOAD"))
        .collect(Collectors.toList());

    @Override
    public String getCommandName() {
        return "join_control";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return getConfig().getCommandOpLevel();
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return String.format("""
            /join_control ADD_ALLOWED/ADD_DISALLOWED mod/mod@versionConstraint
            /join_control REMOVE_ALLOWED/REMOVE_DISALLOWED mod
            /join_control CHANGE_MODE %s
            /join_control LIST %s
            /join_control MATCH version (e.g. '0.1.10') range (e.g. '[0.0.20,)')
            /join_control reload
            """, Arrays.toString(JoinControlManager.ControlMode.values()), Arrays.toString(ListOptions.values()));
    }

    /**
     * Central command logic, calls the sub handlers
     */
    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (sender.getEntityWorld().isRemote) {
            return;
        }
        String response;
        if (args.length == 0 || !commandModes.contains(args[0])) {
            response = String.format("Invalid argument, allowed are %s", commandModes);
        } else if (args.length == 1 && args[0].equals("RELOAD")) {
            response = getConfig().reloadConfig() ? "Successfully reloaded config" : "Failed to reload config";
        } else if (args.length == 3 && args[0].equals("MATCH")) {
            response = match(args[1], args[2]);
        } else if (args.length != 2) {
            response = "Invalid arguments, need 2";
        } else {
            var commandMode = args[0];
            if (EnumUtils.isValidEnum(UpdateCommandModes.class, commandMode)) {
                response = processUpdateCommand(commandMode, args);
            } else {
                // other cases ruled out due to first check
                response = list(args[1]);
            }
        }
        sender.addChatMessage(new ChatComponentText(response));
    }

    private String processUpdateCommand(String commandMode, String[] args) {
        var entry = args[1];
        var config = getConfig();
        var success = switch (UpdateCommandModes.valueOf(commandMode)) {
            case CHANGE_MODE -> config.setMode(entry);
            case ADD_ALLOWED -> config.addToAllowed(entry);
            case ADD_DISALLOWED -> config.addToDisallowed(entry);
            case REMOVE_ALLOWED -> config.removeFromAllowed(entry);
            case REMOVE_DISALLOWED -> config.removeFromDisallowed(entry);
        };
        return success ? "Successfully updated value, effective immediately" : "Failed to update value";
    }

    private JoinControlManager getConfig() {
        return JoinControl.INSTANCE.getConfig();
    }

    private enum ListOptions {
        ALLOWED,
        DISALLOWED
    }

    private String list(String argument) {
        if (EnumUtils.isValidEnum(ListOptions.class, argument)) {
            var config = getConfig();
            return String.format("%s", switch (ListOptions.valueOf(argument)) {
                case ALLOWED -> config.getAllAllowedMods();
                case DISALLOWED -> config.getAllDisallowedMods();
            });
        } else {
            return String.format("Invalid options, allowed are %s", Arrays.toString(ListOptions.values()));
        }
    }

    /**
     * Print if the mod version provided is part of the range specified.
     */
    private String match(String modVersion, String modRange) {
        try {
            return String.format(
                "range %s %s contain %s",
                modRange,
                new VersionRangeWrapper(modRange).containsVersion(modVersion) ? "does" : "doesn't",
                modVersion);
        } catch (InvalidVersionSpecificationException e) {
            return "Invalid version ranges";
        }
    }
}
