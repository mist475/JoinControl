package mist475.join_control;

import javax.annotation.Nullable;

import cpw.mods.fml.common.versioning.DefaultArtifactVersion;
import cpw.mods.fml.common.versioning.InvalidVersionSpecificationException;
import cpw.mods.fml.common.versioning.VersionRange;

/**
 * Wrapper for {@link cpw.mods.fml.common.versioning.VersionRange} to deal with some of its oddities
 */
public class VersionRangeWrapper {

    private final VersionRange versionRange;

    public VersionRangeWrapper(String spec) throws InvalidVersionSpecificationException {
        // the checker does not work with single version constraints (not triggered in fml)
        if (!spec.startsWith("[") && !spec.startsWith("(")) {
            spec = "[" + spec + "]";
        }
        this.versionRange = VersionRange.createFromVersionSpec(spec);
    }

    public boolean containsVersion(@Nullable String clientVersion) {
        if (clientVersion == null) return false;
        return versionRange.containsVersion(new DefaultArtifactVersion(clientVersion));
    }
}
