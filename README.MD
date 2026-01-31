# IMPORTANT LICENSE NOTICE

By using this project in any form, you hereby give your "express assent" for the terms of the license of this
project (see [License](#license)), and acknowledge that I (the author of this project) have fulfilled my obligation
under the license to "make a reasonable effort under the circumstances to obtain the express assent of recipients to
the terms of this License".

# JoinControl

Minecraft 1.7.10 Forge mod to have some control over what mods your users are allowed to join your server with.


In 1.7.10, mods are able to decide themselves what versions of a mod are compatible with each-other on multiplayer.
This is done using the [maven version range specification](https://maven.apache.org/enforcer/enforcer-rules/versionRanges.html).
This mod allows server staff to add their own extra checks using this information, by comparing the mods a user is trying to join with against a predefined set.

As with any software program that runs partially outside your control (in this case on the client side), the code outside your control should not be trusted.
This mod is only meant for ensuring users don't accidentally install mods that don't work well with the mod(s) running serverside.
Server staff should not rely on this mod for catching users trying to use cheats and such.

# Options

There are 6 fields in the options file:
- controlMode: what checks should be performed (determines which of the other fields get used)
- allowedMods: mods the user should be able to use regardless of version
- allowedModsVersionConstrained: mods the user should be able to use if it matches the specified version range. Written as {modid}@{version}.
- disallowedMods: mods the user should not be able to use, regardless of version
- disallowedModsVersionConstrained: mods the user should not be able to use if it matches the specified version range. Written as {modid}@{version}
- op level: the above fields can be changed using the /join_control command. This field changes the op level required to use this command (default is 4)

# Control modes

The mod has four different control modes:

- Exact: users can join if they run exactly the same mods as defined in the allowedMods and allowedModsVersionConstrained lists
- Minimum: users are only allowed to join if they run the same mods as defined in the allowedMods and allowedModsVersionConstrained lists AND any mods not in the disallowed mods section.
- Maximum: users can only join if the mods they are listed in the allowedMods and allowedModsVersionConstrained lists. So they don't need all the mods (or any)
- Filter: users are able to join if they don't have any mods listed in the disallowed mods section

# /join_control

The mod adds the /join_control command, which allows changing the settings without having to reboot.
Options:
- /join_control ADD_ALLOWED/ADD_DISALLOWED mod/mod@versionConstraint: adds a mod to the section
- /join_control REMOVE_ALLOWED/REMOVE_DISALLOWED mod: removes a mod from the section
- /join_control CHANGE_MODE <EXACT/MINIMUM/MAXIMUM/FILTER>: changes to the defined control mode
- /join_control LIST <ALLOWED/DISALLOWED>: prints all mods/version ranges in the defined section
- /join_control MATCH version (e.g. '0.1.10') range (e.g. '[0.0.20,)'): prints if a defined version is within a defined range, useful for testing
- /join_control reload: reload the config

## License

This project is licensed under OSL-3.0. For more information, see [LICENSE](LICENSE).
