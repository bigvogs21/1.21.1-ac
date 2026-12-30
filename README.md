# Autoclicker

A client-side Fabric mod for Minecraft Java 1.21.1 that swings your weapon for you, with choppy or full sweep timing set in game ticks (20 ticks = 1 second).

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for 1.21.1.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.1 and the autoclicker `.jar` in your `mods` folder.

3. Optional: add [Mod Menu](https://modrinth.com/mod/modmenu) to open the settings from the mods list.

## Settings

Open Mods, pick Autoclicker and press the settings button at the top right.

- **Choppy** swings every set number of ticks (1 to 40), even if the weapon hasn't recharged, so fast swings hit weaker.
- **Full Sweep** waits for a full recharge, plus any extra delay you set (0 to 40 ticks). It adapts to the weapon you hold. Sweeps need a sword, and you must be on the ground and not sprinting.

Each style keeps its own delay. Settings are saved in `config/autoclicker.json`.

## Keys

| Key | Action |
| --- | --- |
| `R` | Turn on/off |
| `[` | Shorter delay |
| `]` | Longer delay |

It never swings while you aim at a block, so it won't break anything.

## Build

`./gradlew build` puts the `.jar` in `build/libs`. `./gradlew runSmoke` tests the mod in a real game window.
