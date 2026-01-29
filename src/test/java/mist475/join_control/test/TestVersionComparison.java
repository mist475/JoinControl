package mist475.join_control.test;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import cpw.mods.fml.common.versioning.InvalidVersionSpecificationException;
import mist475.join_control.VersionRangeWrapper;

/**
 * Test the version comparison tool shipped with fml
 */
public class TestVersionComparison {

    @Test
    void test() throws InvalidVersionSpecificationException {
        var v010 = new VersionRangeWrapper("0.1.0");

        // test if we accept the exact version
        Assertions.assertTrue(v010.containsVersion("0.1.0"));
        // test if we accept a version older than this version
        Assertions.assertFalse(v010.containsVersion("0.0.0"));
        // test if we accept a version newer than this version
        Assertions.assertFalse(v010.containsVersion("0.1.1"));
        // test null reject
        Assertions.assertFalse(v010.containsVersion(null));
        // test null string reject
        Assertions.assertFalse(v010.containsVersion("null"));
        // tested version string reject
        Assertions.assertFalse(v010.containsVersion("not-a-version"));
        // test some char rejects
        Assertions.assertFalse(v010.containsVersion("a"));
        Assertions.assertFalse(v010.containsVersion("z"));
        // test digit rejects
        Assertions.assertFalse(v010.containsVersion("0"));
        Assertions.assertFalse(v010.containsVersion("1"));
        Assertions.assertFalse(v010.containsVersion("2"));
        Assertions.assertFalse(v010.containsVersion("-2"));

        Assertions.assertThrows(InvalidVersionSpecificationException.class, () -> new VersionRangeWrapper("[0.1.0"));
        Assertions.assertThrows(InvalidVersionSpecificationException.class, () -> new VersionRangeWrapper("0.1.0]"));
        Assertions.assertThrows(InvalidVersionSpecificationException.class, () -> new VersionRangeWrapper("(0.1.0"));
        Assertions.assertThrows(InvalidVersionSpecificationException.class, () -> new VersionRangeWrapper("0.1.0)"));

        // versions with only a major version spec behave slightly differently
        var v0 = new VersionRangeWrapper("0");

        // test if we accept a version more specific than the range
        Assertions.assertTrue(v0.containsVersion("0.0.0"));
        // test if we accept a newer version
        Assertions.assertFalse(v0.containsVersion("0.1.0"));
        // test null reject
        Assertions.assertFalse(v0.containsVersion(null));
        // test null string reject
        Assertions.assertFalse(v0.containsVersion("null"));
        // tested version string reject
        Assertions.assertFalse(v0.containsVersion("not-a-version"));
        // test some char rejects
        Assertions.assertFalse(v0.containsVersion("a"));
        Assertions.assertFalse(v0.containsVersion("z"));
        // test digit rejects
        Assertions.assertFalse(v0.containsVersion("-1"));
        Assertions.assertFalse(v0.containsVersion("1"));
        Assertions.assertFalse(v0.containsVersion("2"));

        // test a range with an exclusive left bound and an inclusive right bound
        var v1 = new VersionRangeWrapper("(15.0.2,25.2]");

        Assertions.assertTrue(v1.containsVersion("15.0.3"));
        Assertions.assertTrue(v1.containsVersion("15.1.0"));
        Assertions.assertTrue(v1.containsVersion("15.1"));

        Assertions.assertTrue(v1.containsVersion("25.2"));
        Assertions.assertTrue(v1.containsVersion("25.2.0"));

        Assertions.assertTrue(v1.containsVersion("24"));
        Assertions.assertTrue(v1.containsVersion("17.0.85"));

        // test exclusive left bound
        Assertions.assertFalse(v1.containsVersion("15.0.2"));

        // test versions outside the range

        // test null reject
        Assertions.assertFalse(v1.containsVersion(null));
        // test null string reject
        Assertions.assertFalse(v1.containsVersion("null"));
        // tested version string reject
        Assertions.assertFalse(v1.containsVersion("not-a-version"));
        // test some char rejects
        Assertions.assertFalse(v1.containsVersion("a"));
        Assertions.assertFalse(v1.containsVersion("z"));
        // test digit rejects
        Assertions.assertFalse(v1.containsVersion("0"));
        Assertions.assertFalse(v1.containsVersion("1"));
        Assertions.assertFalse(v1.containsVersion("2"));
        Assertions.assertFalse(v1.containsVersion("-2"));
        Assertions.assertFalse(v1.containsVersion("27"));

        // test a range with an inclusive left bound and an exclusive right bound
        var v2 = new VersionRangeWrapper("[15.0.2,25.2)");

        Assertions.assertTrue(v2.containsVersion("15.0.3"));
        Assertions.assertTrue(v2.containsVersion("15.1.0"));
        Assertions.assertTrue(v2.containsVersion("15.1"));

        Assertions.assertFalse(v2.containsVersion("25.2"));
        Assertions.assertFalse(v2.containsVersion("25.2.0"));

        Assertions.assertTrue(v2.containsVersion("24"));
        Assertions.assertTrue(v2.containsVersion("17.0.85"));

        // test inclusive left bound
        Assertions.assertTrue(v2.containsVersion("15.0.2"));

        // test versions outside the range

        // test null reject
        Assertions.assertFalse(v2.containsVersion(null));
        // test null string reject
        Assertions.assertFalse(v2.containsVersion("null"));
        // tested version string reject
        Assertions.assertFalse(v2.containsVersion("not-a-version"));
        // test some char rejects
        Assertions.assertFalse(v2.containsVersion("a"));
        Assertions.assertFalse(v2.containsVersion("z"));
        // test digit rejects
        Assertions.assertFalse(v2.containsVersion("0"));
        Assertions.assertFalse(v2.containsVersion("1"));
        Assertions.assertFalse(v2.containsVersion("2"));
        Assertions.assertFalse(v2.containsVersion("-2"));
        Assertions.assertFalse(v2.containsVersion("27"));

        // test a range with a minimum version (exclusive), but not maximum version
        var v3 = new VersionRangeWrapper("(10.4.5,)");

        Assertions.assertFalse(v3.containsVersion("10.4.5"));
        Assertions.assertFalse(v3.containsVersion("10.3.0"));
        Assertions.assertTrue(v3.containsVersion("10.5"));

        // test null reject
        Assertions.assertFalse(v3.containsVersion(null));
        // test null string reject
        Assertions.assertFalse(v3.containsVersion("null"));
        // tested version string reject
        Assertions.assertFalse(v3.containsVersion("not-a-version"));
        // test some char rejects
        Assertions.assertFalse(v3.containsVersion("a"));
        Assertions.assertFalse(v3.containsVersion("z"));

        // test a range with a minimum version (inclusive), but no maximum version
        var v4 = new VersionRangeWrapper("[10.4.5,)");

        Assertions.assertTrue(v4.containsVersion("10.4.5"));
        Assertions.assertFalse(v4.containsVersion("10.3.0"));
        Assertions.assertTrue(v4.containsVersion("10.5"));

        // test null reject
        Assertions.assertFalse(v4.containsVersion(null));
        // test null string reject
        Assertions.assertFalse(v4.containsVersion("null"));
        // tested version string reject
        Assertions.assertFalse(v4.containsVersion("not-a-version"));
        // test some char rejects
        Assertions.assertFalse(v4.containsVersion("a"));
        Assertions.assertFalse(v4.containsVersion("z"));

        // test a range with a maximum version (exclusive), but no minimum version
        var v5 = new VersionRangeWrapper("(,10.4.5)");

        Assertions.assertFalse(v5.containsVersion("10.4.5"));
        Assertions.assertTrue(v5.containsVersion("10.3.0"));
        Assertions.assertFalse(v5.containsVersion("10.5"));

        // test null reject
        Assertions.assertFalse(v5.containsVersion(null));

        // text based versions count as "old" versions in the comparison tool
        Assertions.assertTrue(v5.containsVersion("null"));
        Assertions.assertTrue(v5.containsVersion("not-a-version"));
        Assertions.assertTrue(v5.containsVersion("a"));
        Assertions.assertTrue(v5.containsVersion("z"));

        // test a range with a minimum version (inclusive), but not maximum version
        var v6 = new VersionRangeWrapper("(,10.4.5]");

        Assertions.assertTrue(v6.containsVersion("10.4.5"));
        Assertions.assertTrue(v6.containsVersion("10.3.0"));
        Assertions.assertFalse(v6.containsVersion("10.5"));

        // test null reject
        Assertions.assertFalse(v6.containsVersion(null));

        // allow anything older than 1.0 and anything older than 1.2, but nothing in between
        var v7 = new VersionRangeWrapper("(,1.0],[1.2,)");

        Assertions.assertFalse(v7.containsVersion("1.1"));

        // test null reject
        Assertions.assertFalse(v7.containsVersion(null));
        // test null string reject
        Assertions.assertTrue(v7.containsVersion("null"));
        // tested version string reject
        Assertions.assertTrue(v7.containsVersion("not-a-version"));
        // test some char rejects
        Assertions.assertTrue(v7.containsVersion("a"));
        Assertions.assertTrue(v7.containsVersion("z"));
        // test digit rejects
        Assertions.assertTrue(v7.containsVersion("0"));
        Assertions.assertTrue(v7.containsVersion("2"));
        Assertions.assertTrue(v7.containsVersion("-2"));
        Assertions.assertTrue(v7.containsVersion("27"));

        var v8 = new VersionRangeWrapper("[1.0,2.0]");

        Assertions.assertTrue(v8.containsVersion("1.5"));
        Assertions.assertFalse(v8.containsVersion("0.5"));
        Assertions.assertFalse(v8.containsVersion("2.5"));

    }
}
