# Autoclicker

A client-side Fabric mod for Minecraft Java 1.21.1 that swings your weapon at a set number of game ticks (20 ticks = 1 second).

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for 1.21.1.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.1 and the autoclicker `.jar` in your `mods` folder.

## Keys

| Key | Action |
| --- | --- |
| `R` | Turn on/off |
| `[` | One fewer tick between swings |
| `]` | One more tick between swings |

You can change them in Options > Controls > Key Binds. It starts at 13 ticks, which gives full-strength sword hits. It never swings while you aim at a block, so it won't break anything.

## Build

`./gradlew build` puts the `.jar` in `build/libs`.
