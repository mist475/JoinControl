package mist475.join_control.test;

import java.util.Arrays;
import java.util.HashSet;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.google.common.collect.ImmutableMap;

import mist475.join_control.config.JoinControlConfig;
import mist475.join_control.config.JoinControlManager;
import mist475.join_control.test.mocks.MockConfig;

/**
 * Test the matcher and the op level
 */
public class TestJoinControl {

    @Test
    void test() {
        // create a config with some mods in every config, so we can test everything with one config
        var manager = new JoinControlManager(
            new MockConfig(
                JoinControlManager.ControlMode.MAXIMUM.name(),
                new HashSet<>(Arrays.asList("mod_a", "mod_b", "mod_c")),
                new HashSet<>(Arrays.asList("mod_d@[2.5,5.0]", "mod_e@(,56.9)", "mod_f@[5.2,)")),
                new HashSet<>(Arrays.asList("mod_g", "mod_h", "mod_i")),
                new HashSet<>(Arrays.asList("mod_j@[2.5,5.0]", "mod_k@(,56.9)", "mod_l@[5.2,)")),
                4));

        Assertions.assertNotNull(manager);
        Assertions.assertEquals(4, manager.getCommandOpLevel());

        // test empty modList and test changing modes

        var emptyModList = ImmutableMap.<String, String>of();

        Assertions.assertTrue(manager.matches(emptyModList));

        manager.setMode(JoinControlManager.ControlMode.EXACT.name());

        Assertions.assertFalse(manager.matches(emptyModList));

        manager.setMode(JoinControlManager.ControlMode.FILTER.name());

        Assertions.assertTrue(manager.matches(emptyModList));

        manager.setMode(JoinControlManager.ControlMode.MINIMUM.name());

        Assertions.assertFalse(manager.matches(emptyModList));

        // test cases for every scenario
        var fullAllowed = ImmutableMap.<String, String>builder()
            .put("mod_a", "0")
            .put("mod_b", "0")
            .put("mod_c", "0")
            .put("mod_d", "3")
            .put("mod_e", "56.8")
            .put("mod_f", "5.2")
            .build();

        // no mods in disallowed mods at all, one mod with no constraints
        var allowedOneExtra = ImmutableMap.<String, String>builder()
            .put("mod_a", "0")
            .put("mod_b", "0")
            .put("mod_c", "0")
            .put("mod_d", "3")
            .put("mod_e", "56.8")
            .put("mod_f", "5.2")
            // not in definitions
            .put("mod_m", "0")
            .build();

        // version with some mods in the disallowed list where the constraint is not met
        var allowedIncludingDisallowedRange = ImmutableMap.<String, String>builder()
            .putAll(fullAllowed)
            .put("mod_j", "2.4")
            .put("mod_k", "56.9")
            .put("mod_l", "5.1")
            .build();

        // test case where mod with no version constraint is missing
        var missingRegular = ImmutableMap.<String, String>builder()
            .put("mod_a", "0")
            .put("mod_b", "0")
            // missing c
            .put("mod_d", "3")
            .put("mod_e", "56.8")
            .put("mod_f", "5.2")
            .build();

        // test where mod with version constraint is present, but wrong version
        var wrongVersion = ImmutableMap.<String, String>builder()
            .put("mod_a", "0")
            .put("mod_b", "0")
            .put("mod_c", "0")
            // too new
            .put("mod_d", "6")
            .put("mod_e", "56.8")
            .put("mod_f", "5.2")
            .build();

        // test where mod with version constraint is missing
        var missingWithConstraint = ImmutableMap.<String, String>builder()
            .put("mod_a", "0")
            .put("mod_b", "0")
            .put("mod_c", "0")
            // missing d
            .put("mod_e", "56.8")
            .put("mod_f", "5.2")
            .build();

        // test where mod is disallowed mods list is present
        var disallowed = ImmutableMap.<String, String>builder()
            .put("mod_a", "0")
            .put("mod_b", "0")
            .put("mod_c", "0")
            .put("mod_d", "3")
            .put("mod_e", "56.8")
            .put("mod_f", "5.2")
            // in disallowed list
            .put("mod_g", "0")
            .build();

        // test where mod in disallowed mods with version constraint is present with a disallowed version
        var disallowedConstraint = ImmutableMap.<String, String>builder()
            .put("mod_a", "0")
            .put("mod_b", "0")
            .put("mod_c", "0")
            .put("mod_d", "3")
            .put("mod_e", "56.8")
            .put("mod_f", "5.2")
            // in disallowed list with constraint
            .put("mod_j", "2.6")
            .build();

        // test where we are missing a mod and have an extra mod
        var missingModExtraMod = ImmutableMap.<String, String>builder()
            .put("mod_a", "0")
            .put("mod_b", "0")
            // missing c
            .put("mod_d", "3")
            .put("mod_e", "56.8")
            .put("mod_f", "5.2")
            // g not defined
            .put("mod_m", "0")
            .build();

        // test MINIMUM
        Assertions.assertTrue(manager.matches(fullAllowed));
        Assertions.assertTrue(manager.matches(allowedOneExtra));
        Assertions.assertTrue(manager.matches(allowedIncludingDisallowedRange));

        Assertions.assertFalse(manager.matches(missingRegular));
        Assertions.assertFalse(manager.matches(wrongVersion));
        Assertions.assertFalse(manager.matches(missingWithConstraint));
        Assertions.assertFalse(manager.matches(disallowed));
        Assertions.assertFalse(manager.matches(disallowedConstraint));
        Assertions.assertFalse(manager.matches(missingModExtraMod));

        // test FILTER
        manager.setMode(JoinControlManager.ControlMode.FILTER.name());
        // not checked with filter
        Assertions.assertTrue(manager.matches(fullAllowed));
        Assertions.assertTrue(manager.matches(allowedOneExtra));
        Assertions.assertTrue(manager.matches(allowedIncludingDisallowedRange));
        Assertions.assertTrue(manager.matches(missingRegular));
        Assertions.assertTrue(manager.matches(wrongVersion));
        Assertions.assertTrue(manager.matches(missingWithConstraint));
        Assertions.assertTrue(manager.matches(missingModExtraMod));
        // only the disallowed lists are checked in filter
        Assertions.assertFalse(manager.matches(disallowed));
        Assertions.assertFalse(manager.matches(disallowedConstraint));

        // test MAXIMUM
        manager.setMode(JoinControlManager.ControlMode.MAXIMUM.name());
        Assertions.assertTrue(manager.matches(fullAllowed));
        Assertions.assertTrue(manager.matches(missingRegular));
        Assertions.assertTrue(manager.matches(missingWithConstraint));

        Assertions.assertFalse(manager.matches(allowedOneExtra));
        Assertions.assertFalse(manager.matches(allowedIncludingDisallowedRange));
        Assertions.assertFalse(manager.matches(wrongVersion));
        Assertions.assertFalse(manager.matches(disallowed));
        Assertions.assertFalse(manager.matches(disallowedConstraint));
        Assertions.assertFalse(manager.matches(missingModExtraMod));

        // test EXACT
        manager.setMode(JoinControlManager.ControlMode.EXACT.name());
        Assertions.assertTrue(manager.matches(fullAllowed));

        Assertions.assertFalse(manager.matches(allowedOneExtra));
        Assertions.assertFalse(manager.matches(allowedIncludingDisallowedRange));
        Assertions.assertFalse(manager.matches(missingRegular));
        Assertions.assertFalse(manager.matches(wrongVersion));
        Assertions.assertFalse(manager.matches(missingWithConstraint));
        Assertions.assertFalse(manager.matches(disallowed));
        Assertions.assertFalse(manager.matches(disallowedConstraint));
        Assertions.assertFalse(manager.matches(missingModExtraMod));

        Assertions.assertFalse(
            JoinControlConfig.toEntry("")
                .isPresent());
        Assertions.assertFalse(
            JoinControlConfig.toEntry("a@b@c")
                .isPresent());
    }
}
