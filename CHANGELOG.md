# ZombieRool 26.7.1
Minecraft 1.20.1 · Forge · Java 17

This release brings together the changes developed across **26.7 Betas 1–6**, plus the final 26.7.1 additions. These notes describe the upgrade from **1.6.6-hotfix1**, grouped by what changes for players and map makers.

[Français](CHANGELOG.fr.md) · [Setup guides](docs/guides/INDEX.md) · [Detailed beta archive](docs/releases/archive/26.7-betas/INDEX.md)

## Combat and weapons

- Fixed EliteX Mustang & Sally after Pack-a-Punch: compatible firing mode and ammunition consumption are restored, including weapons already in inventories.

- Reworked melee combat with first- and third-person animations, three-hit light combos and charged heavy attacks. Swings respect walls, can strike groups, and consume durability per successful swing rather than per enemy. Hand placement also supports left-handed play.
- Increased Old Sword and Energy Sword damage and durability. Maps can supply their own melee weapons, bows, crossbows, powder firearms and wands through world-owned weapon packs.
- Doubled finite ammunition reserves for native weapons and TaCZ weapons managed by ZombieRool, keeping magazine sizes unchanged.
- Revised Ray Gun and Mark II recoil, projectiles and impact effects. Mark II keeps its three-shot burst; compatible TaCZ variants support penetrating shots without explosive or incendiary impacts.
- Compatible TaCZ Wunderwaffe weapons chain electricity between enemies and apply a one-second stun instead of explosive impacts. Electrical effects remain visible with minimal particles, ammunition is consumed correctly, and enemies resume pursuit after the stun.
- Nuke clears tracked wave enemies while preserving bosses, map residents and hidden encounters. Every player still receives 400 points.
- Updated weapon feedback and spatial audio, including crows on the Whisper's final shot, positional Wunderfizz sound and quieter power-up loops.

## Buildables, equipment and survival

- Workbenches assemble recipes from collected components. Presets include Zombie Shield, Turbine, Sentry Turret and Pack-a-Punch; map authors choose which recipes to enable.
- The Zombie Shield protects your back while stowed or your front while held. Turbines temporarily power compatible devices, and sentry turrets can be deployed, recovered and damaged by enemies. Equipment keeps its wear when retrieved.
- Environmental suits use a separate slot from portable equipment. Astronaut, diving and hazmat appearances support configurable vacuum, gravity and underwater routes.
- Warden Locks require a team-shared key dropped by map-selected bosses. Unlocking a Buyable Door does not pay its purchase price, and the shared key survives individual player deaths.
- Landing Sites support door-channel perk roulettes and periodic sky deliveries of perks or Pack-a-Punch machines.
- Outnumbered adds a continuous survival phase before normal rounds or while a round is suspended, with teleporter integration.

## Map-owned enemies and encounters

- Map Entity Workshop creates and imports enemy profiles belonging to the world. Forms handle common settings; advanced JSON defines models, textures and animation, and Lua can provide custom behavior.
- Enemy Spawners support game-start, wave-start and interval triggers, population limits, spawn batches, fixed or round-scaled health, knife resistance and optional wave quota. Patrol, aggro radius and pursuit leash can be configured independently. Live behavior edits update existing enemies.
- Hostile factions can fight each other as well as players. Profiles can choose a persistent appearance from several variants.
- Expanded boss and enemy encounter settings, including Panzer, Brutus, George Romero, Astronaut, Pentagon Thief and Abomination. Scourge variants and Crawler/Geist appearances can be selected independently of their behavior.
- Music Volumes switch a player's playlist on entry and restore the previous selection on the next entry. They support priority, fades and Lua hooks; Creative traversal previews the music without starting gameplay encounters.
- Hidden-spawn APIs find loaded, supported and reachable path-block positions outside the player's view, allowing map scripts to connect music, objectives and encounters.
- World-owned weapon packs bundle balance, models, animation, textures and sounds. Gambeson, chainmail and plate stations sell and repair map-configured armor. Weapon-pack assets synchronize to clients and are discarded when leaving the world.

## Atmosphere and scenery

- Atmosphere can retain its sounds and effects without a custom skybox. The environmental suit uses the Moon breathing sound.
- Teleporters support infinite linking with `-1`, start/confirmation link sounds, per-traveller arrival fog independent of atmosphere presets, and an optional return countdown.
- The ornament has independent size/rotation controls, solid walls, a hollow entrance and grounded feet. Its shutter closes without power and lowers in stages with Der Riese links, including unloaded sources. Occupants can leave without allowing entry from outside a locked shutter.

- Expanded atmosphere editing with imported skies and Ogg ambience, custom presets, color grading, particles and positional audio with range, fades and random intervals.
- Fog supports adjustable opacity, spherical or cylindrical distance, height limits, gradual fades and pulsing. Custom skies and sky objects can coexist with fog or be displayed over Minecraft's sky.
- Sky objects include customizable moons, the Sun and Destroyed Earth. An alternate main-menu scene uses Destroyed Earth and a different soundtrack.
- Expanded scenery includes aircraft, airships, tornadoes, anti-aircraft guns, flying or hovering Necropolis scenery and a Dwarven Bombard, alongside additional furniture and static vehicles.
- Flags and wall standards add 17 patterns across 34 props. Furniture and vehicle models can also dress Buyable Obstacle groups.
- Playlists shuffle through all tracks before repeating. Ambient loops remain independent, and easter egg music takes playback priority.

## Interface and multiplayer

- Added pause and resume requests through the pause menu. Multiplayer uses a majority vote; one participant can pause directly. Notifications show requests, votes and the paused/resumed state.
- Added buttons to switch between ZombieRool and vanilla menus, with custom-menu compatibility when Essential is installed.
- The map catalogue opens on Official and provides thumbnails, search, filters, version/dependency information and reviews. Get a link exposes a selectable download address and a copy action.
- In-game reviews use a verified Minecraft account, with one editable review per account and map. Map publication uses Discord on the community website; review submission requires a compatible community service.
- Map Config search and reorganized Creative categories make authoring tools easier to find. Tab shows career challenge progress; heat and durability weapons have appropriate HUD bars. The health panel can be enabled in client settings while injury feedback remains active.
- Updated interface text in all six supported languages.

## Creator workflow and world files

- All editable Map Config settings export to `zombierool/config/settings.json`, alongside atmosphere definitions. Legacy partial files are imported and backed up; saving from the menu updates the JSON.
- `OnTeleporterUsed` also runs after secret-room arrivals and return transfers. Scripts can show standalone screen electricity or synchronize it with faded audio, without a tunnel or input lock.

- Added an integrated Lua editor, guided rules, searchable API help and a live console. Supported APIs cover map actors, armor, music, hidden spawning and match state.
- Lua uses a restricted runtime without direct Java, operating-system or arbitrary file access. Player-context timers retain gameplay eligibility, including chained timers; gameplay spawning respects active and paused match states.
- World content uses the canonical `zombierool/` layout for configuration, gameplay data, assets, scripts and documentation. Migration verifies backups before moving legacy content. Canonical scripts take precedence over matching legacy `zr_scripts/` filenames.
- Texture Kit supports animated PNG sprite sheets with `.png.mcmeta`, custom flowing water, item textures and adjustable opacity, including multiplayer synchronization.
- Buyable Obstacles accept several unlock channels for a single purchase. Map-owned explosive barrels support configurable hit thresholds, ignition, cover-aware explosions and restoration on match reset.
- Other map tools include an invisible, collision-free light block with a Creative brightness menu from 0 to 15. Its setting is saved with the world.
- Map buildable component placeholders and legacy companion parts no longer appear as global Creative items. Map-owned recipes and existing saved stacks keep their identifiers and model metadata.

## Performance and reliability

- Starting a match puts participants in Adventure and clears god mode, noclip and builder flight. `noclip off` also repairs stale flight permissions.
- Defenses become transparent after two seconds nearby while looking toward them. Looking away restores opacity and restarts the delay.
- Ornament rendering remains visible at close range. Collisions follow rotation and size, and removing the teleporter leaves no collision blocks behind. Fixed JSON replacement on world load under Windows.

- Hordes share navigation work and spawners share appearance/placement budgets. Patrols and hidden spawning have bounded work allowances, reducing interruptions in large encounters.
- Reduced repeated animation calculations and allocations for blocky enemies. Compatible custom models, animation data and decoded profiles are shared rather than rebuilt for every instance.
- Large custom-enemy setups use smaller network profile payloads. Corpse poses persist when players return to an area instead of replaying death animations.
- Simple opaque fog uses native rendering when additional compositing is unnecessary, and transparent fog skips its full-screen pass. Candy and overlapping electric effects also perform less rendering work.
- Improved enemy recovery after impacts and stuns, close-range pursuit, stairs and patrols. Ordinary crawlers can damage Defense Walls; Abomination pulls release players when terrain prevents completion.
- Corpse, blood and gore cleanup is staggered and fades visuals under load. Gore pieces settle when blocked instead of spinning indefinitely.
- Improved custom-profile import and Lua startup/timer diagnostics. Additional fixes cover objective HUD restoration after reconnecting, large catalogue thumbnails, injury overlays, custom boss health, map armor stations and EliteX camouflage flicker.

These changes reduce specific measured costs; they do not establish that every client freeze is resolved.

## Updating

Back up worlds first. Close Minecraft completely and replace the previous main ZombieRool JAR with `zombierool-26.7.1.jar`, keeping one main ZombieRool JAR in `mods`. Keep Player Animator on clients and any addons or gun packs required by the map; TaCZ itself remains optional.

The host/server and every client must use the same build. Rejoining a world does not update its loaded mod. Check migrated map files, scripts and dependencies on a copy before continuing a long-running save.

The [beta archive](docs/releases/archive/26.7-betas/INDEX.md) preserves the testing history, including intermediate fixes that are not listed as separate new features here.
