# ZombieRool

Turn a Minecraft world into a round-based zombie survival map. Play solo or with friends: survive waves, earn points, buy wall weapons, open rooms, restore power and upgrade weapons with Pack-a-Punch.

## Play a map

- Built-in weapons, the Mystery Box, perks, power-ups, downed-player revival and optional TaCZ integration.
- Custom maps, configurable enemies and bosses, environmental hazards and shared objectives.
- Career progression and cosmetic unlocks outside a match.
- English, French, German, Spanish, Brazilian Portuguese and Russian.

## Build your own

Creative map tools provide spawners, navigation, doors, power channels, traps, buildables, teleporters and scenery. Configure your map in game, create custom enemies in Map Entity Workshop, add local Music Volumes, and bundle themed weapons and armor with the world.

Lua scripts live in `<world>/zombierool/scripts/`. The supported game API runs in a restricted environment. Map assets and configuration use the world's `zombierool/` folder; clients receive the resources needed to play.

Teleporters can change fog independently for each traveller, with configurable linking and physical shutters. Atmosphere works with imported skies or without a custom skybox. All editable Map Config settings export as JSON inside the world.

## Requirements

- Minecraft **1.20.1**, **Forge**, Java **17**. The documented development/test baseline is Forge **47.1.3**.
- **Player Animator** is required on clients.
- **Timeless and Classics Zero (TaCZ)** is optional unless a map requires it and specific gun packs.
- The host/server and all players need the same ZombieRool build, plus the selected map's dependencies.

## Downloads and guides

[Published mod releases](https://github.com/Cryo60/ZombieRool/releases) · [Map launcher](https://github.com/Cryo60/ZR-Launcher/releases) · [Setup guides](https://github.com/Cryo60/ZombieRool/blob/main/docs/guides/INDEX.md) · [Discord](https://discord.gg/HGv2r44hXM)

The launcher prepares a separate Forge instance for each map. **Play** prepares and launches it; **Install** only copies the world to the selected saves folder. Publish community maps through the website using Discord.

## Online features

Entering a world automatically checks GitHub for the latest public stable mod release. A newer version produces a chat notice; the mod does not automatically install it. This check currently operates independently of the first-launch network preference.

Other optional online features include map and gun-pack downloads and redeem-code requests. Downloads require a user action. In-game map reviews use Minecraft-account verification; website map publication uses Discord.

Back up worlds before upgrading. Close Minecraft and replace the previous main ZombieRool JAR, keeping one main JAR and the required dependencies in `mods`.
