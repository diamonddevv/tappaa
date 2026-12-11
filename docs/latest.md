---
title: tappaa / latest
layout: default
---

# Commands

## `group`
groups are the foundation of tappaa's social features. they are used to group players together, and can help with repeated duels against a group of people. groups can be disabled using the config.

| Command                  | Usage                                                                                                                  | Requirements                                                                         |
|--------------------------|------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------|
| `group create`           | Creates a new, empty group.                                                                                            | Must not be in a group                                                               |
| `group disband`          | Deletes your group, and kicks all players.                                                                             | Must be the owner of the group, as well as not be in a duel                          |
| `group invite <players>` | Invites `players` to your group. `players` can be one or more players.                                                 | Must be the owner of the group, as well as not be in a duel                          |
| `group kick <player>`    | Forcefully removes `player` from your group.                                                                           | Must be the owner of the group, as well as not be in a duel                          |
| `group leave`            | Leave your current group.                                                                                              | Must NOT be the owner of the group, as well as not be in a duel                      |
| `group accept <uuid>`    | Accept a group invite. Not really intended to be used normally, but is used automatically by the mod when receiving a group invite.  | Must have an invite to the group referenced by `uuid`, and not be already in a group |
| `group decline <uuid>`   | Decline a group invite. Not really intended to be used normally, but is used automatically by the mod when receiving a group invite. | Must have an invite to the group referenced by `uuid`                                |
| `group list`             | Prints some info regarding the current members of the group.                                                           | Must be in a group.                                                                  |
| `group team <player> <team>`             | Adds a player to a team.                                                           | Must be the owner of the group, as well as not be in a duel. `player` must also be in the group.                                                                 |
| `group team <player>`             | Removes a player from whatever team they were in.                                                           | Must be the owner of the group, as well as not be in a duel. `player` must also be in the group.                                                              |

## `kit`
kits dictate what players receive during a duel, as well as certain rules of a duel. if `allow-non-ops-to-make-kits` is disabled in the server config, you must be an operator to use this command.

| Command                                                                                              | Usage                                                                                                                                                                                                                                              | Requirements                                                                                                                        |
|------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------|
| `kit create <id> [<template>]`                                                                       | Creates a new, empty kit with the given id. Optionally uses the kit `template` as, well, a template.                                                                                                                                               | `kit` must not already exist. If `template` is specified, it must exist.                                                            |
| `kit delete <id>`                                                                                    | Deletes the kit.                                                                                                                                                                                                                                   | `kit` must exist, you must be the creator of it, and be mutable.                                                                    |
| `kit additem <kit> <slot> [<item>]`                                                                  | Adds an item to the kit in a given inventory slot. If `item` is not given, the slot is cleared.                                                                                                                                                    | `kit` must exist, you must be the creator of it, and be mutable.                                                                    |
| `kit fromheld <kit> <slot> <from>`                                                                   | Adds an item to the kit in a given inventory slot, copying an item that player `from` is currently holding in their mainhand.                                                                                                                      | `kit` must exist, you must be the creator of it, and be mutable.                                                                    |
| `kit frominventory <kit> <player>`                                                                   | Populates the entire kit with the contents of `player`'s inventory.                                                                                                                                                                                | `kit` must exist, you must be the creator of it, and be mutable.                                                                    |
| `kit removeitem <kit> <slot>`                                                                        | Clears the slot in the kit.                                                                                                                                                                                                                        | `kit` must exist, you must be the creator of it, and be mutable.                                                                    |
| `kit option <kit> adventure (true│false)`                                                            | Sets whether the kit should put players in adventure mode. If `false`, players are set into survival.                                                                                                                                              | `kit` must exist, you must be the creator of it, and be mutable.                                                                    |
| `kit option <kit> lives <lives>`                                                                     | Sets the number of lives given to each player in the kit.                                                                                                                                                                                          | `kit` must exist, you must be the creator of it, and be mutable.                                                                    |
| `kit option <kit> ownitems (true│false)`                                                             | Sets whether the kit should give players items. If `false`, players duel with their own items, which are restored after the duel completes.                                                                                                        | `kit` must exist, you must be the creator of it, and be mutable.                                                                    |
| `kit option <kit> respawn <respawnTicks>`                                                            | Sets the number of game ticks a player waits before respawing in a duel.                                                                                                                                                                           | `kit` must exist, you must be the creator of it, and be mutable.                                                                    |
| `kit option <kit> spread <radius>`                                                                   | Sets the radius around the duel origin (where the owner was when the duel started) that players are randomly distributed within. If `0`, players start the duel from the position they were when the duel started and are not teleported anywhere. | `kit` must exist, you must be the creator of it, and be mutable.                                                                    |
| `kit option <kit> title <component>`                                                                 | Sets the display name of a kit.                                                                                                                                                                                                                    | `kit` must exist, you must be the creator of it, and be mutable.                                                                    |
| `kit option <kit> effects add <id> <effect> <potency> (<duration>│infinite) [<ambient>] [<visible>]` | Adds a status effect to the kit.                                                                                                                                                                                                                   | `kit` must exist, you must be the creator of it, and be mutable. `id` must not already reference an effect on this kit.             |
| `kit option <kit> effects remove <id>`                                                               | Removes a status effect from the kit.                                                                                                                                                                                                              | `kit` must exist, you must be the creator of it, and be mutable. `id` must reference an effect on this kit.                         |
| `kit option <kit> effects clear`                                                                     | Clears all status effects from the kit.                                                                                                                                                                                                            | `kit` must exist, you must be the creator of it, and be mutable.                                                                    |
| `kit option <kit> attributes add <id> <attribute> <value> (add│multiply_total│multiply_base)`        | Adds an attribute modifier to the kit.                                                                                                                                                                                                             | `kit` must exist, you must be the creator of it, and be mutable. `id` must not already reference an attribute modifier on this kit. |
| `kit option <kit> attributes remove <id>`                                                            | Removes an attribute modifier from the kit.                                                                                                                                                                                                        | `kit` must exist, you must be the creator of it, and be mutable. `id` must reference an attribute modifier on this kit.             |
| `kit option <kit> attributes clear`                                                                  | Clears all attribute modifiers from the kit.                                                                                                                                                                                                       | `kit` must exist, you must be the creator of it, and be mutable.                                                                    |
| `kit info <kit>`                                                                                     | Prints some info regarding the given kit.                                                                                                                                                                                                          | `kit` must exist.                                                                                                                   |

<!-- for seperating arguments, i have to use │ instead of | because otherwise it makes a new table column. evil markdown :( -->

## `duel`
duels are the main feature of tappaa! relatively self-explanatory, but they control starting and ending duels between players

| Command                        | Usage                                                                                                                                    | Requirements                                                    |
|--------------------------------|------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------|
| `duel group <kit>`             | Starts a duel with your group using the kit.                                                                                             | Must be the owner of the group, as well as not be in a duel.    |
| `duel request <players> <kit>` | Sends a request to `players` to duel using kit. (Internally, this creates a group and automatically disbands it when the duel completes) | Must not be in a group, as well as not be in a duel.            |
| `duel end`                     | Ends a duel early.                                                                                                                       | Must be the owner of the group as well as be in an active duel. |

## `tappaa`
everything else. commands under the `dev` branch are only available to operators, or everyone in a development environment. consider those commands unsupported, so this list does not include them!

| Command          | Usage                                                                                                                                                                                                                                           | Requirements                                                                  |
|------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------|
| `tappaa`         | Print what version of the mod the server is currently running. (also appends `-dev` to the end of the mod version, if currently running in a development environment, however _you should know if you are in a development environment anyway_) |                                                                               |
| `tappaa help`    | Provides the player with a clickable link to [this documentation.](https://diamonddevv.github.io/tappaa/)                                                                                                                                       |                                                                               |
| `tappaa dev ...` | Branches to various other commands. These are not supported features, and are mostly used for development.                                                                                                                                      | Have operator status, or be using the mod inside of a devlopment environment. |


# Server Config
_(located at `config/tappaa/server.conf`)_

### `pretend-its-a-dev-environment`
- Default: `false`
- If true, the mod will load as if it were in a development environment. 
  - This will enable certain devlopment features FOR ALL PLAYERS, which is not reccommended. like, at all.

### `allow-non-ops-to-make-kits`
- Default: `true`
- If true, players without operator status can't create or modify kits.

## `groups`

### `enabled`
- Default: `true`
- If false, /group will not exist.

### `non-ops-can-create-groups`
- Default: `true`
- If false, players can only create groups if they have operator status.

### `allow-teams`
- Default: `true`
- Enable/disable teams.

### `team-friendly-fire`
- Default: `false`
- Allow friendly fire in teams.

# `tappaa_team` data resource
- Teams are data-driven and new ones can be added with a datapack
- Placed in a datapack in json format at `data/<namespace>/tappaa_team`
- Format:
  - `title`: Text Component
  - `text_color`: Text Color
    - Can be one of vanilla's default text colors, or a hex code
  - `icon`: Text Component
    - Intended to be a single object component, but it can be whatever you want, i guess
- See this [example](https://github.com/diamonddevv/tappaa/blob/26.3/src/main/resources/data/tappaa/tappaa_team/red.json) of one of the mods built-in teams