package mist475.join_control.test;

import java.util.Arrays;
import java.util.HashSet;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import mist475.join_control.CommandJoinControl;
import mist475.join_control.JoinControl;
import mist475.join_control.config.JoinControlManager;
import mist475.join_control.test.mocks.MockConfig;
import mist475.join_control.test.mocks.MockSender;

/**
 * Test the command options
 */
public class TestCommandJoinControl {

    @Test
    void test() {
        var joinControl = new JoinControl();
        var config = new MockConfig(
            JoinControlManager.ControlMode.MAXIMUM.name(),
            new HashSet<>(Arrays.asList("mod_a", "mod_b", "mod_c")),
            new HashSet<>(Arrays.asList("mod_d@[2.5,5.0]", "mod_e@(,56.9)", "mod_f@[5.2,)")),
            new HashSet<>(Arrays.asList("mod_g", "mod_h", "mod_i")),
            new HashSet<>(Arrays.asList("mod_j@[2.5,5.0]", "mod_k@(,56.9)", "mod_l@[5.2,)")),
            4);
        joinControl.setConfig(new JoinControlManager(config));
        JoinControl.INSTANCE = joinControl;

        var command = new CommandJoinControl();

        Assertions.assertNotNull(joinControl);
        Assertions.assertNotNull(command);
        Assertions.assertNotNull(joinControl.getConfig());

        Assertions.assertEquals("join_control", command.getCommandName());
        Assertions.assertEquals(4, command.getRequiredPermissionLevel());

        var sender = new MockSender();

        Assertions.assertTrue(
            command.getCommandUsage(sender)
                .contains("/join_control"));

        // test command with no arguments
        command.processCommand(sender, new String[] {});
        Assertions.assertTrue(sender.latestResponse.startsWith("Invalid argument"));

        // test invalid first argument
        command.processCommand(sender, new String[] { "" });
        Assertions.assertTrue(sender.latestResponse.startsWith("Invalid argument"));

        // test with too many arguments
        command.processCommand(sender, new String[] { "CHANGE_MODE", "", "", "" });
        Assertions.assertEquals("Invalid arguments, need 2", sender.latestResponse);

        // mock reload test
        command.processCommand(sender, new String[] { "RELOAD" });
        Assertions.assertEquals("Successfully reloaded config", sender.latestResponse);

        // test invalid match
        command.processCommand(sender, new String[] { "MATCH", "0", "]" });
        Assertions.assertEquals("Invalid version ranges", sender.latestResponse);

        // test of the ranges happen in TestVersionComparison

        // test range
        command.processCommand(sender, new String[] { "MATCH", "0", "[1,5]" });
        Assertions.assertTrue(sender.latestResponse.contains("doesn't contain"));

        // test range
        command.processCommand(sender, new String[] { "MATCH", "4", "[1,5]" });
        Assertions.assertTrue(sender.latestResponse.contains("does contain"));

        // invalid list
        command.processCommand(sender, new String[] { "LIST", "" });
        Assertions.assertTrue(sender.latestResponse.startsWith("Invalid options"));

        // test invalid command
        command.processCommand(sender, new String[] { "FAKE", "" });
        Assertions.assertTrue(sender.latestResponse.startsWith("Invalid argument, allowed are"));

        // test allowed
        command.processCommand(sender, new String[] { "LIST", "ALLOWED" });
        Assertions
            .assertEquals("[mod_c, mod_b, mod_a, mod_f@[5.2,), mod_e@(,56.9), mod_d@[2.5,5.0]]", sender.latestResponse);

        // test disallowed
        command.processCommand(sender, new String[] { "LIST", "DISALLOWED" });
        Assertions
            .assertEquals("[mod_h, mod_g, mod_i, mod_j@[2.5,5.0], mod_l@[5.2,), mod_k@(,56.9)]", sender.latestResponse);

        command.processCommand(sender, new String[] { "CHANGE_MODE", "EXACT" });
        Assertions.assertEquals("Successfully updated value, effective immediately", sender.latestResponse);
        Assertions.assertEquals(JoinControlManager.ControlMode.EXACT, config.getControlMode());

        // test adding invalid mod ranges
        command.processCommand(sender, new String[] { "ADD_ALLOWED", "mod_z@a]" });
        Assertions.assertEquals("Failed to update value", sender.latestResponse);
        Assertions.assertEquals(JoinControlManager.ControlMode.EXACT, config.getControlMode());

        command.processCommand(sender, new String[] { "ADD_DISALLOWED", "mod_z@a]" });
        Assertions.assertEquals("Failed to update value", sender.latestResponse);
        Assertions.assertEquals(JoinControlManager.ControlMode.EXACT, config.getControlMode());

        // test adding an allowed mod without a version range

        command.processCommand(sender, new String[] { "ADD_ALLOWED", "mod_z" });
        Assertions.assertEquals("Successfully updated value, effective immediately", sender.latestResponse);
        command.processCommand(sender, new String[] { "LIST", "ALLOWED" });
        Assertions.assertTrue(sender.latestResponse.contains("mod_z"));

        // test adding an allowed mod with a version range
        command.processCommand(sender, new String[] { "ADD_ALLOWED", "mod_z@[0,5]" });
        Assertions.assertEquals("Successfully updated value, effective immediately", sender.latestResponse);
        command.processCommand(sender, new String[] { "LIST", "ALLOWED" });
        Assertions.assertTrue(sender.latestResponse.contains("mod_z@[0,5]"));

        // test adding a disallowed mod without a version range

        command.processCommand(sender, new String[] { "ADD_DISALLOWED", "mod_z" });
        Assertions.assertEquals("Successfully updated value, effective immediately", sender.latestResponse);
        command.processCommand(sender, new String[] { "LIST", "DISALLOWED" });
        Assertions.assertTrue(sender.latestResponse.contains("mod_z"));

        // test adding a disallowed mod with a version range
        command.processCommand(sender, new String[] { "ADD_DISALLOWED", "mod_z@[0,5]" });
        Assertions.assertEquals("Successfully updated value, effective immediately", sender.latestResponse);
        command.processCommand(sender, new String[] { "LIST", "DISALLOWED" });
        Assertions.assertTrue(sender.latestResponse.contains("mod_z@[0,5]"));

        // test removing a mod from the allowed mods
        command.processCommand(sender, new String[] { "REMOVE_ALLOWED", "mod_z" });
        Assertions.assertEquals("Successfully updated value, effective immediately", sender.latestResponse);
        command.processCommand(sender, new String[] { "LIST", "ALLOWED" });
        Assertions.assertFalse(sender.latestResponse.contains("mod_z"));

        // test removing a mod from the disallowed mods
        command.processCommand(sender, new String[] { "REMOVE_DISALLOWED", "mod_z" });
        Assertions.assertEquals("Successfully updated value, effective immediately", sender.latestResponse);
        command.processCommand(sender, new String[] { "LIST", "DISALLOWED" });
        Assertions.assertFalse(sender.latestResponse.contains("mod_z"));
    }
}
