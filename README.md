# 🧟‍♂️ ZombieRool

<div align="center">

![Minecraft Version](https://img.shields.io/badge/Minecraft-1.20.1-brightgreen?style=for-the-badge&logo=minecraft)
![Modloader](https://img.shields.io/badge/Modloader-Forge%2047.1.3-orange?style=for-the-badge)
[![License](https://img.shields.io/badge/License-MIT-red?style=for-the-badge)](https://opensource.org/licenses/MIT)
[![Discord](https://img.shields.io/badge/Discord-Join_Us!-5865F2?style=for-the-badge&logo=discord&logoColor=white)](https://discord.gg/HGv2r44hXM)
[![Ko-fi](https://img.shields.io/badge/Ko--fi-Support_me!-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/cryyoons)

**ZombieRool** turns a Minecraft world into a round-based zombies match. Survive the waves, earn points, buy weapons off the walls, open the map, turn on the power, and Pack-a-Punch before the rounds outscale you.

Play a map, or build one. Map makers get a creative tab, an in-game config menu, JSON weapons, Lua, and assets that sync to anyone who joins the world. No command blocks required.

**ZombieRool 26.7.1**

</div>

---

## 📖 Table of Contents

- [What's new](#whats-new)
- [Tools for map makers](#tools-for-map-makers)
- [English setup guides](docs/guides/INDEX.md)
- [Requirements](#-requirements)
- [How to Play](#-how-to-play)
- [Perks](#-perks)
- [Gore](#-gore)
- [TacZ](#tacz)
- [Map Creation](#️-map-creation)
- [Lua Scripting](#-lua-scripting)
- [Data-Driven Customization](#-data-driven-customization)
- [Support](#-support)
- [Links](#-links)

---

The current source version is **26.7.1**. Get published builds from [GitHub Releases](https://github.com/Cryo60/ZombieRool/releases). Report problems on Discord.

## What's new

### Performance, multiplayer and match flow

Lower-allocation enemy animations, shared custom model/profile caches, fixes for oversized multiplayer entity data and persistent corpse poses. Clearer pause/resume notifications, a compact vanilla pause-menu button, immediate downed-state reset at match end, and more reliable map script startup. These targeted optimizations do not guarantee that all client freezes are resolved.

[Full patch notes](CHANGELOG.md) · [Notes en français](CHANGELOG.fr.md)

### Map-owned enemies and encounters

Create enemy profiles in **Map Entity Workshop**, then configure Enemy Spawners with triggers, patrols, aggro radius, pursuit leash, health scaling, knife resistance and wave quota. Factions can fight each other, and a profile can choose persistent appearance variants. [Workshop guide](docs/guides/16-Map-Entity-Workshop.md).

**Music Volumes** switch each player's playlist on entry and restore the previous selection on the next entry. Their Lua hooks can start hidden encounters using loaded, reachable path-block positions out of sight. Creative traversal previews music without starting gameplay encounters. [Music and encounter guide](docs/guides/17-Music-Volumes-and-Hidden-Encounters.md).

### Map arsenals and armor

Map weapon packs bundle balance, 3D models, animation, textures and sounds with the save. Maps can supply their own bows, crossbows, powder firearms, melee weapons and wands. Melee uses repairable durability, combos and heavy attacks; Sword and Shield occupies one weapon slot. Gambeson, chainmail and plate stations sell and repair map-configured armor. [Weapon pack guide](docs/guides/18-Map-Weapon-Packs-and-Armor.md).

### World files and large maps

Authoring files now use `zombierool/config/`, `gameplay/`, `assets/`, `scripts/` and `docs/`. Legacy files remain readable; migration makes hash-verified backups before removing old copies. [Folder and sharing guide](docs/guides/19-Map-Files-and-Migration.md).

Spawner appearances and patrols share fair budgets, and corpse, blood and gore cleanup fades old visuals under load. Nuke kills tracked wave enemies while leaving map residents, hidden encounters and bosses alive; every player still receives 400 points. Necropolis flying scenery and a decorative Dwarven Bombard extend the scenery catalogue.

### Browse maps and share feedback

The catalogue opens on **Official**, with thumbnail cards, search, filters and automatic featured selections. Map details group descriptions, versions, dependencies and reviews in framed panels. Outdated maps are identified before you follow **Get a link** to copy their download address.

In-game reviews use a verified Minecraft account, with one editable rating and an optional comment per map. Posting requires a compatible community service; an update-required message means reading remains available but submission is unavailable. Map publication continues through Discord on the community website. [Catalogue and account guide](docs/guides/14-Map-Catalogue-and-Reviews.md).

### Combat, sound and smoother hordes

Ray Gun and Mark II firing have revised recoil, projectile and impact effects. The TaCZ Wunderwaffe chains electricity and stuns enemies instead of producing explosions. Whisper's final shot releases crows. [Wonder weapon guide](docs/guides/15-Wonder-Weapons-and-Combat.md).

Ordinary crawlers can damage Defense Walls and use stairs. Horde navigation shares its work across enemies to reduce movement stalls. Gore pieces settle and recover from blocked positions. Whisper and Wunderfizz sounds are positional, power-up loops are quieter, and `zombie_ambient` can continue in the pause menu. The Resprune camo has been removed from the selection.

English, French, German, Spanish, Brazilian Portuguese and Russian include all current menu and message keys. Map Lua scripts use the supported game API in a restricted runtime; direct Java, operating-system and arbitrary file access are unavailable. [Scripting guide](docs/guides/12-Lua-and-Addons.md).

### Build, deploy and defend

Collect parts and assemble custom recipes on workbenches. The preset library includes **Zombie Shield**, **Turbine**, **Sentry Turret** and **Pack-a-Punch**; map makers choose which recipes to add.

The shield protects your back or can be held in front. Turbines temporarily power compatible nearby devices. Sentry turrets can be placed and recovered, take enemy damage and use fixed damage. Environmental suits have their own slot, so a suit and portable equipment can be carried together.

**Warden Locks** secure doors until the team finds a shared key. Map makers choose which bosses drop it; Brutus has it enabled by default.

### More enemies

Face Panzer, Brutus, George Romero, the Astronaut, the Pentagon Thief and the Abomination, with distinct attacks and encounter rules.

Scourge hordes mix Ghouls, Zombies and Skeletons with multiple skins. Nova Crawlers and Geist can use ground/gas or leaping behavior independently of their appearance. Map makers choose Hellhounds or the Pentagon Thief for special rounds.

### Machines that arrive during a match

**Landing Sites** support a floating perk roulette triggered by a door channel, or a randomly selected perk/Pack-a-Punch machine descending from the sky at configured round intervals. Match reset restores the original sites.

### Create your map's atmosphere

Import skies and ambient sounds, adjust colors, fog and screen effects, and save custom presets. Positional sounds support range, fades, random intervals and thunder flashes.

Included presets: **Nuketown Zombies, Moon, Nacht der Untoten, Die Rise, Origins, Revelations, The Giant, Shangri-La, Blizzard and Zenith**. Depending on the preset, sky scenes include the nuclear cloud, a cubic Earth, aerial combat, an eclipse, floating rocks and meteors. Teleporters can change each traveller’s fog independently of atmosphere, or keep the map’s sky. An atmosphere can also use no custom skybox.

Astronaut, diving and hazmat appearances share environmental protection mechanics. Configure vacuum, gravity, underwater routes and local atmosphere zones separately from the visual sky.

### Build richer scenery

Use decorative anti-aircraft guns, aircraft, airships and tornado generators. Add furniture for homes, offices, factories, hospitals, restaurants, bunkers and military areas. Cars, buses, trucks, armored vehicles, aircraft and helicopters include damaged/burnt/burning variants where supported.

Static vehicles have physical collision. Flying ambient aircraft and sky objects are decorative. Furniture and vehicle models can also dress Buyable Obstacle groups.

## Tools for map makers

Open **Map Config** in Creative with the configuration key. All editable settings export to `zombierool/config/settings.json`; [world-file guidance](docs/guides/19-Map-Files-and-Migration.md) explains editing and migration. Configure waves, loadouts, bosses and loot, power, environments, atmosphere and scripts. Creative categories group spawners, navigation, logic, machines, buildables, components, equipment and decorations.


Teleporters support direct travel, infinite or timed linking, temporary rooms, conditions, spawner-channel changes and arrival presets. Their optional ornament has adjustable size/rotation, solid walls and a power-controlled shutter; Der Riese links lower it progressively. [Teleporter setup](docs/guides/09-Teleporters-and-Traversal.md). Navigation links provide jumps, wall traversal and ziplines. Outnumbered adds a continuous survival phase before or between normal rounds.

Create linked traps, stationary turrets, Soul Chests and Cerberus objectives. Add workbench presets through datapacks. Connect systems through guided rules, the Lua code editor, live console and integrated API help.

[Read the English setup guides](docs/guides/INDEX.md). These provide step-by-step setup for buildables, portable equipment, sky/sound presets, suits, enemies, deliveries, scenery, transport, Outnumbered, traps, objectives, Lua, map-owned enemies, music triggers, weapon packs, armor and map migration.

---

## 📦 Requirements

| | |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.1.3 |
| Java | 17 |
| Required mod | [Player Animator](https://www.curseforge.com/minecraft/mc-mods/playeranimator) |
| Optional | [Timeless and Classics Zero (TacZ)](https://www.curseforge.com/minecraft/mc-mods/timeless-and-classics-zero) |
| Languages | English, French, German, Spanish, Brazilian Portuguese, Russian |

ZombieRool has its own guns. TacZ is not required. If TacZ is installed, its guns can be balanced, Pack-a-Punched, and rolled from the Mystery Box.

Lua scripting and Discord Rich Presence are included in the mod; neither needs an additional mod.

### Network features

On entering a world, the client automatically checks the latest public GitHub release in the background. It displays a notice only when a newer stable version is available and never installs the update automatically.

The first-launch network preference controls other optional online features such as the map/pack downloader and redeem-code requests. That preference does not currently disable the automatic release check. Downloads require a user action. See each map's dependencies before installing it.

The easiest way to launch a community map is the [ZombieRool launcher](https://github.com/Cryo60/ZR-Launcher). **Play** builds a separate Forge instance for that map, so its mods do not replace your normal `mods` folder. **Install** only copies the world into the folder shown at the bottom of the launcher. In the launcher, **TaCZ and gun packs** is off unless you turn it on. Downloads are HTTPS only, and only from Modrinth, CurseForge, this GitHub account, or the official Minecraft and Forge servers.

---

## 🎮 How to Play

### A round

| | |
|---|---|
| **Start** | Wave 1, a pistol, and 500 points. Kills pay points. Headshots and knife kills pay more. |
| **Guns** | You carry 2 weapons. Mule Kick raises that to 3. |
| **Buy** | Wall weapons, the Mystery Box, perks, debris, and Pack-a-Punch (5,000 points once the power is on). |
| **Perks** | Juggernog, Speed Cola, Quick Revive, Double Tap, PhD Flopper, Mule Kick, Electric Cherry, Vulture Aid, Blood Rage, and Royal Beer. The Wunderfizz rolls one at random. What each one does is in [Perks](#-perks). |
| **Power** | Perk machines, the Wunderfizz, and Pack-a-Punch need the power switch. Machines placed before the switch still wake up when the power comes on. |
| **Last Stand** | At 0 health you go down. You can crawl and fire a pistol while someone revives you. |
| **Death mid-round** | If you actually die during a round, you spectate until the next wave. You are not sent back to your spawner yet. |
| **End of the game** | When the match ends, you return to your player spawner with full health and a fresh loadout. Creative players who are building the map are left where they are. |
| **Leave and come back** | Rejoin a match that is still running and you come back as a spectator with an empty inventory. Rejoin after the match is over and your inventory, effects, and points are reset to 500. |
| **Dropped guns** | A gun you throw stays on the ground, and only you can pick it up. It disappears when the inventory slot it came from is filled by a new weapon. Hoppers can collect dropped items; weapon ownership rules still apply to players. |
| **Prone** | You can go prone and crawl through low gaps. |

### Sharing a roll

Knife the weapon sitting in a Mystery Box, or the drink showing on a Wunderfizz, to offer it to someone else.

- You cannot take it back after you share it.
- The first other player who takes it gets it. The machine closes. Nobody else can take that roll.
- The offer lasts 45 seconds.

### During a match

Levers, buttons, pressure plates, tripwire, repeaters, comparators, and daylight detectors still work.

Vanilla containers, doors, trapdoors, fence gates, item frames and hoppers are usable during matches. Redstone controls continue to work.

Bullets and blood pass through invisible map-maker blocks such as Restrict. Players are still stopped by Restrict.

### Fog

The map fog uses Minecraft's fog, so a shader pack can draw it. In the map config, **fog outdoors only** is optional and off by default. When it is on, indoor fragments stay clear.

---

## 🥤 Perks

You can hold **4 perks** at once. Going down removes every perk you have. The prices below are the default machine prices. A map can set a different price.

| Perk | Id | Default price |
|---|---|---|
| Juggernog | `juggernog` | 2,500 |
| Speed Cola | `speed_cola` | 3,000 |
| Double Tap | `double_tap` | 2,000 |
| Quick Revive | `quick_revive` | 1,500 |
| Mule Kick | `mule_kick` | 4,000 |
| Vulture Aid | `vulture` | 3,000 |
| PhD Flopper | `phd_flopper` | 2,000 |
| Electric Cherry | `cherry` | 2,000 |
| Blood Rage | `blood_rage` | 2,500 |
| Royal Beer | `royal_beer` | 2,500 |

### Juggernog

Health goes from 3 hearts to 5, and buying it fills you to full.

### Speed Cola

Reload, repairs, and a little movement.

- Reload time is cut in half, including shell-by-shell reloads.
- Barricades and defense walls repair twice as fast.
- Movement speed is 5% higher.

### Double Tap

Fire rate and a second shot, together.

- Built-in guns fire 2 bullets per trigger pull and only spend the ammo of 1. The delay between shots is 25% shorter.
- TacZ guns deal double damage, fire about 50% faster, and cycle pump and bolt actions faster.

### Quick Revive

- In co-op, reviving a teammate takes 3 seconds instead of 6. There is no buy limit.
- In solo, a fatal hit puts you down and you stand back up after 10 seconds. The perk is used up. You can buy it 3 times per game.
- The down still removes every other perk you were holding.

### Mule Kick

You can carry a third gun.

### Vulture Aid

- Each time you gain points, there is a 30% chance to gain 10 more.
- Throwing an item on the ground pays 100 to 300 points.
- When a power-up drops, Zombie Blood, On the House, and Gold Rush are 3 times more likely to be the one that rolls.

### PhD Flopper

Explosions, falls, and fire.

- Explosions do not hurt you, including your own grenades and wonder weapons. Fire, lava, magma, and falling blocks do not either.
- A fall of more than 3 blocks deals no fall damage and creates a small explosion where you land. That blast does not break blocks and does not hurt players.
- A crawler bite does not slow you. Crawler gas does not affect you. Flamethrower ground fire does not hurt you.

### Electric Cherry

Reloading releases a shock about 3 blocks around you. Monsters in it take a small hit and Slowness V for 4 seconds. This works on built-in guns and on TacZ.

### Blood Rage

Dealing damage can heal you. The chance rises as your health falls, and it cannot happen more than once a second.

| Health | Chance |
|---|---|
| Full | about 5% |
| Half | about 10% |
| A quarter | about 20% |
| Almost empty | nearly certain |

A proc heals 15% of the damage you just dealt. Healing past full becomes absorption, up to 5 hearts. You also get Strength I for 5 seconds.

### Royal Beer

A White Knight follows you and fights zombies, crawlers, and hellhounds.

- He has 15 hearts, heavy armor, a sword, and a shield. Player damage does not hurt him.
- Every 3 seconds he sweeps up to 6 zombies.
- You gain 10 points for each hit he lands, and 50 more if that hit kills.
- If he dies, he comes back while you still have the perk. He disappears if you lose it.
- You can buy this perk 5 times per game. A golden apple heals him.

---

## 🩸 Gore

Full gore is the default. Change it in **Options → ZombieRool Options**, not in the map config menu.

- Bullets and headshots tear off arms and heads. The pieces stay in the world. A lost limb sometimes sprays blood, and the spray follows the body.
- A knife cut still kills, and it still pays the melee bonus, but it is not a headshot and it does not tear anything off.
- The flamethrower, fire, and lava char the body. A charred corpse does not burst into blood and meat. A bullet that finishes a zombie who is already on fire still uses normal gore.
- Bodies fall and stay for about three minutes. The pose is not the same every time. A gas crawler still bursts instead of leaving a corpse.
- Blood sticks to floors, walls, and ceilings. Puddles on the same block blend instead of flickering. A puddle fades after about two minutes, and every puddle is cleared when the match ends.
- Corpses are not stuck red, and a dead zombie does not leave a shadow blob on the ground.

---

## TacZ

TacZ is optional. With it installed, ZombieRool can balance TacZ guns, Pack-a-Punch them, and offer them from the Mystery Box. Without it, the built-in arsenal still works. Player Animator stays required either way.

---

## 🛠️ Map Creation

Open the config GUI with the config key (see Controls) or `/zombierool menu` (OP).

- **General:** day/night, starting weapon, death rules, music preset, fog color, and outdoors-only fog.
- **Waves:** health scaling, crawler gas, super sprinters, Hellhound rounds.
- **Weapons and drops:** which guns can come out of the box, and which power-ups can drop.

Creative blocks are in the **ZombieRool Creator Tools** tab.

| Block | What it does |
|---|---|
| **Player spawner** | Where that player stands at the end of a match. |
| **Universal spawner** | Shift+right click. Mob type (zombie, hellhound, crawler), zone, and channels. |
| **Obstacle door / debris** | Blocks a path. Set the price and the channel. Buying it opens everything on that channel. The price, the text, and the look survive the end-of-match reset. |
| **Defense door / defense wall** | Barricade the players repair. A dead zombie does not break them. |
| **Wall weapon** | Put a weapon in the slot and set the price. The **Chalk** item draws the gun on the wall. |
| **Barricade** | Windows. Zombies tear them down. Hold interact to repair them for points. |
| **Perk, Mystery Box, Wunderfizz, Pack-a-Punch, power switch** | Place them in any order. Turning the power on wakes the machines that were already placed. |
| **Meteorite** | Hidden song easter egg. |
| **Restrict** | Solid for players. Bullets and blood pass through. |
| **Zombie Pass, Path, Limit** | Invisible logic blocks. Particles and bullets do not treat them as solid. |

The hidden 100-point crawl under a perk machine is forgotten when the match ends, so the next game can find it again. Blocks that changed during the match are put back.

### Files that travel with the map

Map-owned authoring content lives in the save. The server executes Lua and synchronizes the required presentation assets to joining clients.

```text
saves/<YourWorld>/zombierool/
  config/settings.json
  gameplay/entities/
  gameplay/weapons/
  gameplay/weapon_packs/<id>/
  assets/audio/                 music/, voices/, sfx/, custom/
  assets/textures/              entity skins, chalks/, skyboxes/
  assets/blocks/
  assets/particles/
  scripts/                     main.lua and other Lua files
  docs/
  placements/                  optional addon machine placement files
```

Audio must be `.ogg` and under 15 MB. Skins, chalks, and custom-block textures must be `.png` and under 2 MB.

Each custom-block texture can use a vanilla sound (stone, wood, metal, glass, and the other presets in the texture kit). The kit is in the decoration tab of the creative menu. The folder travels with the map, so someone who downloads the world sees your textures.

See the [map files guide](docs/guides/19-Map-Files-and-Migration.md) for migration, backups and sharing.

### Additional world resources in 26.7

Imported skies use `zombierool/assets/textures/skyboxes/`, imported sounds use `zombierool/assets/audio/custom/`, and Lua uses `zombierool/scripts/`. Legacy `zr_scripts/` remains readable; a matching canonical filename takes precedence. Include the whole `zombierool/` folder and required datapacks when sharing a world.

Use the in-game import buttons for supported PNG sky layouts and Ogg Vorbis audio. Imported resources become available dynamically; an embedded `resources.zip` is not needed for these imports. See the [atmosphere guide](docs/guides/04-Skies-Sounds-and-Presets.md) for formats, limits and placement.

### Addon placements

An addon can drop machines into a map from a text file, without opening the world. ZombieRool does not ship extra machine types. A line whose type no addon has registered is skipped.

Read from any of these:

- `config/zombierool/placements/*.txt`
- `saves/<YourWorld>/zombierool/placements/*.txt`
- `data/<modid>/zombierool_placements/*.txt` inside a mod or datapack

```
# Type x y z [facing] [on|off] key=value
# facing: north south east west up down
# map=WorldFolder limits the line to that world folder name
MyMachine 12 65 -8 north on price=500 channel=1 map=Dark Origin
```

The addon registers the type in Java with `AddonPlacements.register`. A line that already ran is not applied again.

---

## 📜 Lua Scripting

Scripts live in `saves/<YourWorld>/zombierool/scripts/`. Run the world once, edit `main.lua`, then `/zombierool reload`.

UUIDs are strings. Coordinates are numbers. Tick delays are 20 ticks per second.

### Events

```lua
-- Round
function OnGameStart() end
function OnWaveStart(wave) end
function OnWaveEnd(wave) end
function OnAllZombiesDead() end
function OnPowerActivated() end

-- Combat
function OnZombieKill(playerUUID, mobType, isHeadshot) end
function OnEntityKilled(playerUUID, entityUUID, isHeadshot) end
function OnBlockShot(playerUUID, x, y, z) end
function OnProjectileHit(playerUUID, x, y, z) end
function OnMeleeStrike(playerUUID, x, y, z) end
function OnExplosion(playerUUID, x, y, z, radius) end

-- Players
function OnPlayerDown(playerUUID) end
function OnPlayerRevive(reviverUUID, revivedUUID) end
function OnPlayerDeath(playerUUID) end
function OnPlayerRespawn(playerUUID) end
function OnBlockInteract(playerUUID, x, y, z) end
function OnActionKeyPressed(playerUUID) end          -- interact key, not aimed at a machine
function OnCustomInteract(playerUUID, interactableId) end
function OnItemUsed(playerUUID, itemId) end

-- Buys
function OnPerkBought(playerUUID, perkId) end
function OnMysteryBoxUsed(playerUUID, weaponId) end
function OnBonusCollected(playerUUID, bonusId) end
function OnLookTriggerActivated(playerUUID, triggerId) end

-- Barriers. kind is "death" or "damage".
function OnBarrierSpotted(playerUUID, kind, x, y, z) end  -- countdown starts
function OnBarrierExecute(playerUUID, kind, x, y, z) end  -- timer hits zero
function OnBarrierMiss(playerUUID, kind, x, y, z) end     -- left during the last half-second, no hit
```

### ZombieroolAPI

<details>
<summary><b>Waves</b></summary>

| Function | |
|---|---|
| `setWave(wave)` | Jump to a wave |
| `pauseWave()` / `resumeWave()` | Hold the round |
| `setMaxZombiesAlive(count)` | Cap how many are up at once |
| `getCurrentWave()` | |
| `endGame(message)` | End the match |
| `killAllZombies()` | |
| `setSpecialWavesEnabled(enabled)` | Hellhound-style rounds |
| `setSpawnIntensity(intensity)` | Spawn pressure |
| `isPowerActivated()` | |

</details>

<details>
<summary><b>Players, points, items</b></summary>

| Function | |
|---|---|
| `getActivePlayers()` | Table of UUID strings |
| `getNearbyPlayers(x, y, z, radius)` | |
| `getPlayerName(uuid)` | |
| `addPoints(uuid, amount)` / `removePoints(uuid, amount)` / `getScore(uuid)` | |
| `getPlayerHealth(uuid)` / `getPlayerMaxHealth(uuid)` | |
| `healPlayer(uuid, amount)` / `damagePlayer(uuid, amount)` | |
| `isPlayerDown(uuid)` / `isPlayerCrawling(uuid)` | |
| `getPlayerYaw(uuid)` / `getPlayerPitch(uuid)` | |
| `setPlayerGameMode(uuid, mode)` | `SURVIVAL`, `CREATIVE`, `ADVENTURE`, `SPECTATOR` |
| `teleportPlayer(uuid, x, y, z)` / `teleportAllPlayers(x, y, z)` | |
| `isPlayerInRadius(uuid, x, y, z, radius)` | |
| `giveItem(uuid, itemId, count)` / `removeItem(...)` / `hasItem(...)` | |
| `getInventory(uuid)` | |
| `giveWeapon(uuid, weaponId)` | |
| `giveRandomWeapon(uuid, tier)` | `WONDER`, `PAP`, `ASSAULT_RIFLE`, or a JSON tag |
| `packAPunchWeapon(uuid)` | Upgrade the held gun |
| `refillAmmo(uuid)` | |
| `givePerk(uuid, perkId)` / `hasPerk(uuid, perkId)` | |
| `resetPlayerPerkPurchases(uuid, perkId)` | |
| `giveBowieKnife(uuid)` / `hasBowieKnife(uuid)` | |
| `performMeleeAttack(uuid)` | |
| `triggerAmmoCrate(uuid)` | |
| `applyEffect(uuid, effectId, durationTicks, amplifier)` | |
| `setGlowing(uuid, glowing)` | |

</details>

<details>
<summary><b>Text, sound, fog</b></summary>

| Function | |
|---|---|
| `showTitle(uuid, title, subtitle, fadeIn, stay, fadeOut)` | |
| `showActionBar(uuid, message)` | |
| `setObjective(uuid, text)` | Boss bar. Empty text removes it |
| `sendMessageToPlayer(uuid, message)` / `broadcastMessage(message)` | |
| `playSound(x, y, z, soundId, volume, pitch)` | |
| `playGlobalSound(soundId, volume, pitch)` | |
| `playSoundForPlayer(uuid, soundId, volume, pitch)` | |
| `playDynamicSoundForPlayer(uuid, soundId, volume, pitch)` | A sound shipped in the map folder |
| `setMusicPreset(preset)` | |
| `setFog(preset)` / `setCustomFog(r, g, b, near, far)` | |
| `triggerScopeScreamer(uuid)` | |
| `triggerElderGuardianOverlay(uuid)` | |
| `spawnParticle(particleId, x, y, z)` | |
| `spawnParticleAdv(particleId, x, y, z, count, dx, dy, dz, speed)` | |
| `setWeather(type)` | |
| `printConsole(message)` | Server log |

</details>

<details>
<summary><b>Map, doors, machines</b></summary>

| Function | |
|---|---|
| `getBlock(x, y, z)` / `getBlockState(x, y, z)` | |
| `setBlock(x, y, z, blockId)` / `fillBlocks(x1, y1, z1, x2, y2, z2, blockId)` | |
| `destroyBlock(x, y, z, dropItems)` | |
| `openObstacle(channel)` | Open every door on that channel |
| `unlockChannel(channel)` / `lockChannel(channel)` | |
| `clearUnlockedChannels()` / `clearUnlockedZones()` | |
| `registerInteractable(id, x, y, z, radius, langKey)` | Fires `OnCustomInteract` |
| `removeInteractable(id)` | |
| `placePerkMachine(x, y, z, facing, perkId)` | `facing`: `north` `south` `east` `west` |
| `placeMysteryBox(x, y, z, facing, active)` | |
| `placeWunderfizz(x, y, z, facing)` | |
| `placePowerSwitch(x, y, z, facing, powered)` | |
| `placeMeteorite(x, y, z, active)` | |
| `placeAmmoCrate(x, y, z, facing)` | |
| `setAmmoCratePrice(price)` | |
| `forceMysteryBox(x, y, z, locked)` / `excludeMysteryBox(x, y, z, exclude)` | |
| `forceWunderfizz(x, y, z)` / `excludeWunderfizz(x, y, z, exclude)` | |
| `getPackAPunchState(x, y, z)` | `0` idle, `1` upgrading, `2` ready |
| `insertPackAPunchWeapon(uuid, x, y, z, free)` | |
| `collectPackAPunchWeapon(uuid, x, y, z)` | |

</details>

<details>
<summary><b>Mobs and timers</b></summary>

| Function | |
|---|---|
| `spawnMob(x, y, z, mobType)` | `"zombie"`, `"hellhound"`, … |
| `spawnBoss(x, y, z, mobType)` | |
| `spawnCustomBoss(x, y, z, mobType, hp, speed, scale)` | |
| `spawnCrawler(x, y, z)` / `makeZombieCrawler(uuid)` | |
| `getEntityCount(entityType)` / `getZombiesInRadius(x, y, z, radius)` | |
| `killNearbyEntities(x, y, z, radius, entityType)` | |
| `spawnThrowable(ownerUuid, type, x, y, z, vx, vy, vz, fuseTicks)` | `grenade`, `molotov`, `stielhandgranate`, `monkey_bomb` |
| `spawnBonus(bonusId, x, y, z)` / `spawnBonusAtPlayer(uuid, bonusId)` | |
| `strikeLightning(x, y, z)` | |
| `createExplosion(x, y, z, radius, damage)` | |
| `registerTimer(id, delayTicks, function() end)` | |
| `cancelTimer(id)` | |
| `registerLookTrigger(id, x, y, z, radius, seconds, requireScope)` | Fires `OnLookTriggerActivated` |
| `removeLookTrigger(id)` | |
| `setData(key, value)` / `getData(key)` | Strings kept for the session |
| `getRandomInt(min, max)` | |
| `setConfigFlag(key, value)` / `setConfigString(key, value)` | |

</details>

### Example

```lua
function OnBlockShot(playerUUID, x, y, z)
    if x == 10 and y == 5 and z == -20 then
        ZombieroolAPI:playGlobalSound("minecraft:entity.ghast.scream", 1.0, 0.5)
        ZombieroolAPI:triggerScopeScreamer(playerUUID)
        ZombieroolAPI:destroyBlock(x, y, z, false)

        ZombieroolAPI:registerTimer("scare_reward", 40, function()
            ZombieroolAPI:addPoints(playerUUID, 1000)
            ZombieroolAPI:showActionBar(playerUUID, "You found a secret!")
        end)
    end
end
```

---

### Additional API systems in 26.7

The API reference above remains available. New systems add buildable events, portable equipment, environmental suits, encounter configuration, machine delivery, atmosphere presets, sky objects and decorative scenery. The in-game **Map Config → Scripting → API help** documents signatures and examples for the installed build.

- [Lua and addon guide](docs/guides/12-Lua-and-Addons.md): script location, examples and datapack recipes.
- [Teleporter guide](docs/guides/09-Teleporters-and-Traversal.md): arrival atmospheres, channels and traversal.
- [Objectives guide](docs/guides/11-Traps-and-Soul-Objectives.md): completion events and scripted rewards.

---

## 📂 Data-Driven Customization

Weapons, perks, and power-ups are JSON.

| Where | What it does |
|---|---|
| Inside the mod, `data/zombierool/gameplay/weapons/` | The built-in guns |
| `.minecraft/data/zombierool/gameplay/weapons/` | Extra definitions for that whole instance |
| `saves/<YourWorld>/zombierool/gameplay/weapons/` | Overrides a gun that already exists, for that map only. The file name is the weapon id. An unknown id is skipped. |

Perks and bonuses follow the same idea under `data/zombierool/gameplay/perks/` and `data/zombierool/gameplay/bonuses/`.

A map override can change damage, fire rate, ammo, Pack-a-Punch behavior, and sounds without shipping a new mod. A TacZ gun can be pointed at from JSON when TacZ is installed.

---

## ☕ Support

ZombieRool is free and made in my spare time. If you enjoy it and want to help keep it going, you can buy me a coffee on Ko-fi. It is never required, and every bit is appreciated.

[![Ko-fi](https://img.shields.io/badge/Ko--fi-Buy_me_a_coffee-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/cryyoons)

---

## 🔗 Links

| | |
|---|---|
| Discord | [Join the community](https://discord.gg/HGv2r44hXM) |
| Ko-fi | [Support the project](https://ko-fi.com/cryyoons) |
| CurseForge | [ZombieRool](https://www.curseforge.com/minecraft/mc-mods/zombierool) |
| Modrinth | [ZombieRool](https://modrinth.com/mod/zombierool) |
| Launcher | [ZR-Launcher](https://github.com/Cryo60/ZR-Launcher) |
| Bugs and ideas | The **Issues** tab on this repository |
