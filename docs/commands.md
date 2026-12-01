---
title: tappaa / commands
layout: default
---

# Commands


## `group`
groups are the foundation of tappaa's social features. they are used to group players together, and can help with repeated duels against a group of people.

| Command                  | Usage                                                                                                                  | Requirements                                                                         |
|--------------------------|------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------|
| `group create`           | Creates a new, empty group.                                                                                            | Must not be in a group                                                               |
| `group disband`          | Deletes your group, and kicks all players.                                                                             | Must be the owner of the group, as well as not be in a duel                          |
| `group invite <players>` | Invites `players` to your group. `players` can be one or more players.                                                 | Must be the owner of the group, as well as not be in a duel                          |
| `group kick <player>`    | Forcefully removes `player` from your group.                                                                           | Must be the owner of the group, as well as not be in a duel                          |
| `group leave`            | Leave your current group.                                                                                              | Must NOT be the owner of the group, as well as not be in a duel                      |
| `group accept <uuid>`    | Accept a group invite. Not really intended to be used normally, but is used by the mod when receiving a group invite.  | Must have an invite to the group referenced by `uuid`, and not be already in a group |
| `group decline <uuid>`   | Decline a group invite. Not really intended to be used normally, but is used by the mod when receiving a group invite. | Must have an invite to the group referenced by `uuid`                                |
| `group list`             | Prints some info regarding the current members of the group.                                                           | Must be in a group.                                                                  |

## `kit`
kits dictate what players receive during a duel, as well as certain rules of a duel.

| Command                                    | Usage                                                                                                                                                                                                                                              | Requirements                                                             |
|--------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------|
| `kit create <id> [<template>]`             | Creates a new, empty kit with the given id. Optionally uses the kit `template` as, well, a template.                                                                                                                                               | `kit` must not already exist. If `template` is specified, it must exist. |
| `kit delete <id>`                          | Deletes the kit.                                                                                                                                                                                                                                   | `kit` must exist, and be mutable.                                        |
| `kit additem <kit> <slot> [<item>]`        | Adds an item to the kit in a given inventory slot. If `item` is not given, the slot is cleared.                                                                                                                                                    | `kit` must exist, and be mutable.                                        |
| `kit fromheld <kit> <slot> <from>`         | Adds an item to the kit in a given inventory slot, copying an item that player `from` is currently holding in their mainhand.                                                                                                                      | `kit` must exist, and be mutable.                                        |
| `kit frominventory <kit> <player>`         | Populates the entire kit with the contents of `player`'s inventory.                                                                                                                                                                                | `kit` must exist, and be mutable.                                        |
| `kit removeitem <kit> <slot>`              | Clears the slot in the kit.                                                                                                                                                                                                                        | `kit` must exist, and be mutable.                                        |
| `kit option <kit> adventure (true\|false)` | Sets whether the kit should put players in adventure mode. If `false`, players are set into survival.                                                                                                                                              | `kit` must exist, and be mutable.                                        |
| `kit option <kit> lives <lives>`           | Sets the number of lives given to each player in the kit.                                                                                                                                                                                          | `kit` must exist, and be mutable.                                        |
| `kit option <kit> ownitems (true\|false)`  | Sets whether the kit should give players items. If `false`, players duel with their own items, which are restored after the duel completes.                                                                                                        | `kit` must exist, and be mutable.                                        |
| `kit option <kit> respawn <respawnTicks>`  | Sets the number of game ticks a player waits before respawing in a duel.                                                                                                                                                                           | `kit` must exist, and be mutable.                                        |
| `kit option <kit> spread <radius>`         | Sets the radius around the duel origin (where the owner was when the duel started) that players are randomly distributed within. If `0`, players start the duel from the position they were when the duel started and are not teleported anywhere. | `kit` must exist, and be mutable.                                        |
| `kit info <kit>`                           | Prints some info regarding the given kit.                                                                                                                                                                                                          | `kit` must exist.                                                        |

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
| `tappaa help`    | Prints a link to [this documentation.](https://diamonddevv.github.io/tappaa/)                                                                                                                                                                   |                                                                               |
| `tappaa dev ...` | Branches to various other commands. These are not supported features, and are mostly used for development.                                                                                                                                      | Have operator status, or be using the mod inside of a devlopment environment. |
