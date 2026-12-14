---
title: Made for Nytheria
slug: made-for-nytheria
section: Mods
summary: The 32 mods Navrelis made for Nytheria, in seven groups, and what each does for you, plus the resource and data packs and the work they build on.
---
Most of Nytheria is other people's work, chosen and tuned for the pack. Navrelis, who made the pack, also wrote **32 mods** for it: the quest book and its story, forks and remasters of older mods, and a layer that runs four NeoForge mods on Fabric. The forks and remasters build on the work of the original authors, who are named at the end of this page and on [Credits](wiki:credits). The [mod list](wiki:mods) has a "Made for Nytheria" filter.

## Story and quests {#story-and-quests}

| Mod | Side | What it does for you | In Nytheria |
|---|---|---|---|
| [Nytheria Quests](wiki:mods/nytheria-quests) | both; required on every client | The quest book of 1,725 quests, the Wayfarer story with voice lines, the journal, the keeper and the Atlas export | Journal on [[L]]; needs [Ember's Questing](wiki:mods/ember-s-questing) and GeckoLib 4.9.3 or newer |
| [Wayfarer's Journal](wiki:mods/wayfarer-s-journal) | resource pack | The leather-and-brass look of the quest book and the journal | A global resource pack, so it applies without setup |
| Wayfarer's Welcome | client | A welcome guide with the Wayfarer as mascot that replaces the boot loading screen and can be reopened in game | A button on the title screen and in the pause menu, the `/wayfarer` command and the [[U]] wheel |

Nytheria Quests connects the quest book to what you do in the world and carries the Wayfarer story, including the journal you open with [[L]]. See [The Quest Book](wiki:quest-book) and [The Story](wiki:the-story).

## Friends and servers {#friends-and-servers}

| Mod | Side | What it does for you | In Nytheria |
|---|---|---|---|
| [Open Parties and Claims: Team Claims](wiki:mods/open-parties-and-claims-team-claims) | both | Land claims and parties by Xaero96's mod, plus a Team Claims layer with its own budget, a party screen and a sync with FTB Teams | A team of one has no team claims |
| [Unified Xaero Worldmap](wiki:mods/unified-xaero-worldmap) | both | Shares Xaero's World Map between all players on a server | Live sync and catch-up when you join |
| [Nytheria Shield](wiki:mods/nytheria-shield) | client | The client part of Nytheria Shield: it answers the server's login query with your mod list. Co-authored with DerZocker42 | Does nothing on servers that do not run Nytheria Shield |

See [Claims & Parties](wiki:multiplayer#claims-and-parties), [Play with Friends](wiki:multiplayer) and [Exploration & Travel](wiki:exploration-and-travel#maps).

## Worlds and sky {#worlds-and-sky}

| Mod | Side | What it does for you | In Nytheria |
|---|---|---|---|
| [BetterEnd Remastered](wiki:mods/betterend-remastered) | both | New End biomes, woods, tools, armour and mechanics. Remaster of BetterEnd | The End uses it |
| [BetterNether Remastered](wiki:mods/betternether-remastered) | both | New Nether biomes, plants, mobs and materials. Remaster of BetterNether | The Nether uses it |
| [WorldWeaver Remastered](wiki:mods/worldweaver-remastered) | both | World-generation library; also provides the BetterX world type | New worlds use the BetterX world type |
| [BCLib Remastered](wiki:mods/bclib-remastered) | both | Library for the BetterX mods | - |
| [StellarView Remastered](wiki:mods/stellar-view-remastered) | both (visual only) | A better night sky that keeps the vanilla feeling: Milky Way, shooting stars, planets, a vanilla-like moon cycle, plus soft clouds from its own cloud renderer. Fork of Stellar View by Povstalec | Replaces the sky in the Overworld, Nether, End, Twilight Forest and Aether (End stars are always visible). It hands the sky to shader packs and takes it back when they are off |
| [Obscura's Dynamic Lighting](wiki:mods/obscura-s-dynamic-lighting) | client | Held and dropped items, burning entities and many mobs light their surroundings, and the light moves with them | Mode fancy, range short; torch 14, lava bucket 15, blaze 10 |
| Obscura's Panoramica | client | Takes cubic panorama screenshots, like the one on the title screen | Settings in `config/obscuraspanoramica-client.properties` |

The Nether and End use the BetterX mods. The Overworld does not. See [Atmosphere & Visuals](wiki:atmosphere-and-visuals) and [World Generation](wiki:world-generation).

## Adventure and gear {#adventure-and-gear}

| Mod | Side | What it does for you | In Nytheria |
|---|---|---|---|
| [Player Difficulty](wiki:mods/player-difficulty) | both | Every player has their own difficulty multiplier, starting at 1.00 times and growing with your progress through bosses and dimensions, gear, kills and active play time | Cap 2.50 times; the Ender Dragon is not scaled; `/scaling` shows yours |
| [Lootr Remastered](wiki:mods/lootr-remastered) | both | Per-player loot in chests and barrels, with the structure loot integration built in, a banned-item filter and a command that checks all loot tables | Replaces Lootr and its add-on jars |
| [Artifacts Remastered](wiki:mods/artifacts-remastered) | both | Optimised and extended fork of Artifacts by ochotonida; replaces the original | Ability toggles share the [[H]] key |
| [Dragon Mounts Fabric](wiki:mods/dragon-mounts-fabric-unofficial-port) | both | Unofficial Fabric port of Dragon Mounts: Legacy. Hatch dragon eggs, raise, tame and ride dragons | - |
| [Mob Grindworks](wiki:mods/mob-grindworks) | both | Compact automatic mob farms: Mob Masher (its kills count as player kills), Mob Fan, conveyor, Absorption Hopper, Iron Spikes, liquid XP with tanks and taps | The Masher takes up to 10 upgrades |
| [Glintsmith](wiki:mods/glintsmith) | client | Customise enchantment glints and item outlines for every item from every mod, and fix the gaps in item models | - |
| [Enchanter's Toolkit](wiki:mods/enchanter-s-toolkit) | both | Enchanting quality of life: identical enchanted books stack, the anvil and grindstone use one book of a stack at a time, toggleable enchantments, grouped tooltips | Stack size 16 |
| [Obscura's Anvil Disenchanting](wiki:mods/obscura-s-anvil-disenchanting) | both | Moves enchantments from an item onto a book at an anvil | - |

Player Difficulty ships enabled with the mod's defaults. Bosses get half of the scaling effects. See [Difficulty, Death & Graves](wiki:difficulty-scaling), [Per-Player Loot](wiki:lootr-and-loot), [Armor & Accessories](wiki:armor-and-accessories) and [Enchanting & Anvils](wiki:combat-and-gear#enchanting-and-anvils). Mob Grindworks partly brings Mob Grinding Utils to Fabric.

## Building and storage {#building-and-storage}

| Mod | Side | What it does for you | In Nytheria |
|---|---|---|---|
| [Effortless Building Expanded](wiki:mods/effortless-building-expanded) | both | Build modes, mirror and array modifiers, shape-based placement, cost preview, undo and redo. Enhanced fork of Effortless Building by Requioss | Radial menu on [[Left Alt]] |
| [FramedBlocks Fabric](wiki:mods/framedblocks-fabric) | both | Unofficial Fabric port of FramedBlocks by XFactHD: building blocks in many shapes that take on the look of any block | - |
| [Simple Storage Remastered](wiki:mods/simple-storage-remastered-tom-s-simple-storage-fork) | both | Connects chests, barrels and other inventories into one searchable storage network, opened from a Storage Terminal. Cables, connectors, interfaces and filters. Fork of Tom's Simple Storage by tom5454 | Scan range 16, wireless terminal 32, advanced wireless 128; terminal key [[B]], highlight key [[B]] |
| [Obscura's Omni Hopper](wiki:mods/obscura-s-omni-hopper) | both | A hopper that pulls from any side and pushes to any other side | 30 input and output combinations, 1.6 times as fast as vanilla |

The storage network has a Shulker Dock, a one-click Tidy button, Frame Labels, a Network Doctor and Ejector, Disposal, Exporter and Extractor filter blocks. A Workshop Terminal combines the crafting grid with anvil, smithing, stonecutter, grindstone, enchanting and ender chest modes, and a Fluid Connector brings fluid tanks and XP into the network. The wireless terminal reaches the network from further away with a beacon: level 1 in the same dimension, level 3 across dimensions. One connector holds up to 2,048 cables. The full guide is on [Storage Networks](wiki:storage-and-logistics#storage-networks). For building see [Building & Decoration](wiki:building-and-decoration).

## Interface and maps {#interface-and-maps}

| Mod | Side | What it does for you | In Nytheria |
|---|---|---|---|
| [EMI Remastered](wiki:mods/emi-remastered) | both | The recipe viewer: EMI 1.1.24 and seven EMI add-ons (Loot, Ores, Effects, Enchanting, Professions, Let's Do, Distraction Free) merged into one mod, plus Item Info pages and search by source | The only recipe viewer; [[R]] for recipes, [[U]] for uses |
| [Keybind Overrides](wiki:mods/keybind-overrides) | client | When several mods use one key, it fires them all or opens a radial wheel to pick one. Keeps the pack's default options and keys | Hold a shared key to open the wheel; a tap repeats the last pick |
| [Xaero Icon Fix](wiki:mods/xaero-icon-fix) | client | Xaero's radar and map icons: players as the vanilla head and hat with their own skin, built-in icons for modded mobs that were dots, fallback icons from the mob's renderer | `/xaeroiconfix audit` |
| Xaero's Missing Icons | built into Xaero Icon Fix 2.0.0 | Radar and map icon definitions for 611 kinds of living mob that Xaero's Minimap would otherwise show as a dot: Tide fish, Eternal Starlight, Clutter, Wilder Nature, Aether, GeckoLib and Fresh Animations mobs | Not a separate download: it ships inside Xaero Icon Fix and needs that mod |

Keybind Overrides is why [[H]] opens a wheel instead of one action. The pack ships its defaults through Keybind Overrides, so later pack updates reach settings you have not touched, and changes you made stay. Hold the key for 180 milliseconds to see the wheel. See [Controls](wiki:controls).

## Under the hood {#under-the-hood}

| Mod | Side | What it does for you | In Nytheria |
|---|---|---|---|
| [TickMender](wiki:mods/tickmender) | both | Invisible fixes for lag spikes, memory leaks, load-time stalls and broken log noise in the game and in other mods. Every fix has its own switch | 40 switches, 39 on; log filter with 58 patterns |
| [HungerDial](wiki:mods/hungerdial) | both | One multiplier for all hunger drain | 0.65, so 35 % less hunger; `/hungerdial get`, `set`, `reload` |
| [Nytheria Plushies](wiki:mods/nytheria-plushies) | both | Plushies you craft, unlock and place or wear on your head | - |
| [Wayfarer's Compat](wiki:mods/wayfarer-s-compat) | both | A compatibility layer based on Kilt that runs four NeoForge mods on Fabric | See below |

TickMender replaced the older Twilight Flask Fix. It shows a title-screen hint with the recommended Java arguments, and adds that the pack runs best with 10 GB of memory when your heap is under 10,000 MB and the PC has 16,000 MB or more. It limits other mods' camera shake (strength 0.5, at most 6 degrees per frame). See [Performance & Shaders](wiki:performance-and-shaders).

### Wayfarer's Compat {#wayfarers-compat}

[Wayfarer's Compat](wiki:mods/wayfarer-s-compat) lets the pack run NeoForge mods on Fabric, and only four of them. It is not a general NeoForge loader and ignores every other NeoForge mod. It stands on the work of KiltMC (BluSpring, AlphaMode and contributors).

Four jars run through it:

| Jar | Version | Author | What it is |
|---|---|---|---|
| L_Ender's Cataclysm | 3.33 | L_Ender | Boss and structure mod |
| Astral Dimension | 3.0 | Mr.Sculk | Two extra dimensions |
| Curios API | 9.5.1 | C4 (TheIllusiveC4) | The accessory API that Cataclysm needs |
| Lionfish API | 3.1 | L_Ender | Library for Cataclysm |

The Twilight Forest does not run through it. It is a native Fabric port. See [L_Ender's Cataclysm Bosses](wiki:bosses-cataclysm) and [Astral Dimension & Setback](wiki:dimension-astral-and-setback).

:::note Report problems to the Nytheria Discord
Do not report problems to the authors of mods that run through Wayfarer's Compat. Cataclysm and Astral Dimension are not supported by their authors on Fabric. Ask on the Nytheria Discord at [Discord](https://discord.gg/kSp9d7YS2a) instead.
:::

## Other packs made for Nytheria {#other-packs-made-for-nytheria}

Besides the mods, the pack carries a few resource and data packs of its own.

| Pack | Type | What it does |
|---|---|---|
| Mandala's GUI x Nytheria | Resource pack | Mandala's GUI, merged and recoloured. Off by default |
| Nytheria EMI FD Defaults Fix | Resource pack (global) | Corrects the EMI default recipes for Farmer's Delight |
| Nytheria Resource Fixes | Resource pack (global) | Fixes an animation typo on the Dusty Decorations nautilus wind chime |
| `nytheria_dragon_tuning` | Data pack | Sets the Ender Dragon's health to 600 through True Ending |
| `nytheria_worldgen_fixes` | Data pack | Biome-tag fixes for Medieval Buildings and Towns and Towers, an End castle portal template pool, Just Enough Breeding recipes for boar, deer and red wolf |
| `dungeons_arise_fixes.zip` | Data pack | Fixes Dungeons Arise advancement icons and potion stacking in loot tables |
| `diagonal_fixes` | Data pack | Removes false incompatibility warnings of Diagonal Fences, Walls and Windows |
| `nytheria_kleeslabs_vinery_fix` | Data pack | KleeSlabs list without the Vinery slab that no longer exists |

## Who the originals come from {#who-the-originals-come-from}

Nytheria's forks, remasters and ports build on this work: BetterNether and BetterEnd (paulevs, Bulldog83, Edos, Yuki, Seaward, Firel and the BetterX team), Tom's Simple Storage (tom5454), Effortless Building (Requioss), FramedBlocks (XFactHD), EMI (Emi), Artifacts (ochotonida and Florens), Dragon Mounts: Legacy, Open Parties and Claims (Xaero96 and contributors, LGPL-3.0), Lootr (Noobanidus, ZestyBlaze, embeddedt), Stellar View (Povstalec with Noobly Walker, tehgreatdoge, Erdragh and tristankechlo), Mob Grinding Utils, and Kilt (KiltMC, BluSpring, AlphaMode).

## See also {#see-also}

- [Credits](wiki:credits) - every author and the standard notices
- [Play with Friends](wiki:multiplayer) - Team Claims, the shared map and voice chat in use
- [Controls](wiki:controls) - the shared keys H and L
- [Performance & Shaders](wiki:performance-and-shaders) - TickMender and memory
- [Installation](wiki:installation) - installing the pack
- [The Quest Book](wiki:quest-book) - what Nytheria Quests connects to
