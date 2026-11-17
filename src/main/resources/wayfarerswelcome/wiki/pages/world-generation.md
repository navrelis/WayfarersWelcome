---
title: World Generation
slug: world-generation
section: World
summary: How a Nytheria world is built and what grows in it: 353 biomes and 952 structures, the mods behind them, and how to find the biome you want.
---
Nytheria builds every new world from many worldgen mods at once. The Overworld gets new terrain and a huge biome list, the Nether and the End get their own generators, and six more dimensions bring biome sets of their own. This page explains who does what, lists the biomes by dimension and by mod, gives the structure numbers with their counting rules, and shows how to find a place you want.

## Overview {#overview}

Nytheria has over 350 biomes. The exact figure is 353 biomes that can generate in a fresh world of this pack: 63 vanilla and 290 from mods. The counting rule is "biomes that can generate in a fresh world", across the Overworld, the Nether, the End and the six extra dimensions. The pack also has over 900 structures. The exact figure is 952 structures a world can place, with variants counted separately. The biome lists are below; the structures are on [Structures & Dungeons](wiki:structures).

New worlds use the BetterX world type. The pack forces it as the default (`force_default_world_preset` is `true`), so you do not have to pick it on the world screen. BetterX comes from [WorldWeaver: Remastered](wiki:mods/worldweaver-remastered) and [BCLib: Remastered](wiki:mods/bclib-remastered), both made for Nytheria. It hosts the Nether and End generators, but it does not generate the Overworld.

Each layer of the world is built by different mods:

| Layer | What happens | Main mods |
|---|---|---|
| Overworld | Vanilla noise generator; the biome source is a Lithostitched injector that adds Terralith's biomes to the vanilla list | Terralith, Oh The Biomes We've Gone, Lithostitched, TerraBlender |
| Nether | BetterX generator with Better Nether biomes; Incendium biomes join them | Better Nether Remastered, Incendium, Eternal Nether (structures) |
| End | BetterX generator with Better End biomes; Nullscape biomes and the vanilla outer biomes join them | Better End Remastered, Nullscape, YUNG's Better End Island |
| Six extra dimensions | Each uses its own noise generator | Aether, Deeper and Darker, Eternal Starlight, Twilight Forest, Astral Dimension (Astral Dimension and Setback) |
| Structures | Data-driven structure sets from dozens of mods | See [Structures & Dungeons](wiki:structures) |

## The mods behind it {#the-mods-behind-it}

The pack separates the work in four groups. Engines and libraries do not add landscape themselves; they make the other mods work together.

| Group | Mods | What they do in Nytheria |
|---|---|---|
| Engines | [WorldWeaver: Remastered](wiki:mods/worldweaver-remastered), [BCLib: Remastered](wiki:mods/bclib-remastered) | The BetterX world type, and the Nether and End biome sources |
| Biome libraries | [TerraBlender (Fabric)](wiki:mods/terrablender-fabric), [Lithostitched](wiki:mods/lithostitched) | Add modded biomes to the vanilla Overworld; Lithostitched injects Terralith's list |
| Structure tools | [Cristel Lib](wiki:mods/cristel-lib), [Sparse Structures](wiki:mods/sparse-structures), [Structure Essentials](wiki:mods/structure-essentials) | Per-mod structure toggles and spacing; global spreading; minimum distance |
| Data loading | [Paxi (Fabric)](wiki:mods/paxi-fabric) | Loads the pack's own data packs, such as the worldgen fixes |

Version numbers are not listed here; the [mod list](wiki:mods) has the current ones. Speed-only mods such as Noisium and C2ME make worldgen faster but do not change what generates.

## The Overworld {#the-overworld}

The Overworld is not a BetterX world. It runs on the vanilla noise generator, and Terralith's biomes are injected through Lithostitched and TerraBlender. [Terralith](wiki:mods/terralith) also changes the terrain itself: it modifies the vanilla noise settings (the vertical noise size drops from 2 to 1 and a new noise router is used), and it lowers the canyon carver probability from 0.01 to 0.003.

The Overworld mixes three layers of biomes: vanilla biomes, [Terralith](wiki:mods/terralith) and [Oh The Biomes We've Gone](wiki:mods/oh-the-biomes-we-ve-gone). Smaller mods add rivers, caves and a few special biomes.

| Mod | Biomes | Examples and notes |
|---|---:|---|
| Vanilla | 53 | The complete vanilla Overworld list |
| Terralith | 95 | Includes 11 cave biomes and 4 sky-island biomes (Skylands) |
| Oh The Biomes We've Gone | 54 | 55 are registered; one is switched off |
| Climate Rivers | 3 | Cold, lukewarm and warm river variants |
| Galosphere | 3 | Crystal canyons, lichen caves, pink salt caves |
| YUNG's Cave Biomes | 2 | Frosted caves, lost caves |
| Clutter | 2 | Giant redwood forest, lupine fields |
| Vanilla Backport | 2 | Pale Garden, sulfur caves |

**Terralith** supplies by far the biggest set. Its list of 95 biomes (plus 53 vanilla ids) is injected into the vanilla Overworld preset through [Lithostitched](wiki:mods/lithostitched). All Terralith modules are on in Nytheria: Skylands (so four sky-island biomes can appear), custom structures (including mage towers and fortified villages) and terrain slabs. One side effect matters for miners: the pack turns off Terralith's `vanilla_stone_gen` option, so there are no granite, diorite or andesite blobs underground. More in [Caves, Ores & Mining](wiki:caves-and-ores).

**Oh The Biomes We've Gone** registers 55 biomes through three [TerraBlender (Fabric)](wiki:mods/terrablender-fabric) regions of equal weight (3, 3 and 3). The pack turns off exactly one of them, `eroded_borealis` (in `config/biomeswevegone/world_generation.json`), so 54 can generate. The same config keeps palm trees on beaches and four flower patch packs switched on.

The smaller sets:

- [Climate Rivers](wiki:mods/climate-rivers) makes rivers depend on the climate, with three variants.
- [Galosphere](wiki:mods/galosphere) and [YUNG's Cave Biomes (Fabric)](wiki:mods/yung-s-cave-biomes-fabric) add five underground biomes between them. YUNG's frosted caves form where it is cold and its lost caves where it is hot (its config sets a temperature window of -1.0 to -0.7 for Frosted and 0.55 to 1.0 for Lost).
- [Clutter](wiki:mods/clutter) adds two surface biomes and its own ores and geodes; all its generation switches are on.
- [Vanilla Backport](wiki:mods/vanilla-backport) adds the Pale Garden and sulfur caves; both switches are on.
- [Geophilic](wiki:mods/geophilic-vanilla-biome-overhauls) gives 29 vanilla biomes a gentler overhaul (their look and features) without adding any, so it adds nothing to the count.

## The Nether {#the-nether}

The Nether is a BetterX world with 35 biomes: 5 vanilla and 30 modded. [BetterNether: Remastered](wiki:mods/betternether-remastered) brings 22 and [Incendium](wiki:mods/incendium) brings 8. All 22 Better Nether biomes have rate 1.0 in its config, so none is rarer than the mod intends. Incendium's biomes join through the `minecraft:is_nether` tag, which the Better Nether biome source reads. [Eternal Nether](wiki:mods/eternal-nether) adds three structures but no biomes. Details are on [The Nether](wiki:dimension-nether). A Nytheria data file gives Nether Wastes and the Crimson Forest a BetterX chance of 2.0, so those two appear about twice as often as the other Vanilla Nether biomes.

| Mod | Biomes | Notes |
|---|---:|---|
| Vanilla | 5 | Nether wastes, crimson forest, warped forest, soul sand valley, basalt deltas |
| Better Nether Remastered | 22 | Includes edge and "cleared" variants and a terraced swampland |
| Incendium | 8 | Datapack-only; no config file |

## The End {#the-end}

The End uses the BetterX generator and has 33 biomes. [BetterEnd: Remastered](wiki:mods/betterend-remastered) adds 25: 19 surface biomes and 6 End cave biomes. [Nullscape](wiki:mods/nullscape) adds 3 more, and the five vanilla End biomes stay. All 25 Better End biomes have rate 1.0. [YUNG's Better End Island (Fabric)](wiki:mods/yung-s-better-end-island-fabric) rebuilds the main island and its central tower. The main island still holds the Ender Dragon. See [The End](wiki:dimension-the-end) and [The End Portal & the Ender Dragon](wiki:ender-dragon).

| Mod | Biomes | Notes |
|---|---:|---|
| Vanilla | 5 | The End, highlands, midlands, small End islands, barrens |
| Better End Remastered | 25 | 19 surface and 6 cave biomes |
| Nullscape | 3 | Taken in through the `minecraft:is_end` tag |

## The six extra dimensions {#the-six-extra-dimensions}

Five mods add the other six dimensions, and each has its own world generator and biome source. They add 71 biomes between them. The Otherside's four biomes are Deeplands, Echoing Forest, Blooming Caverns and Overcast Columns.

| Dimension | Mod | Biomes |
|---|---|---:|
| Eternal Starlight | [Eternal Starlight](wiki:mods/eternal-starlight) | 23 |
| The Twilight Forest | [The Twilight Forest](wiki:mods/the-twilight-forest) | 22 |
| Astral Dimension (10) and Setback (8) | [Astral Dimension](wiki:mods/astral-dimension), via [Nytheria Compat](wiki:mods/nytheria-compat) | 18 |
| The Aether | [The Aether](wiki:mods/the-aether) | 4 |
| The Otherside | [Deeper and Darker](wiki:mods/deeper-and-darker) | 4 |

The Astral Dimension is a NeoForge mod that runs through Nytheria Compat (Navrelis's compatibility layer based on Kilt). The Twilight Forest is a native Fabric port and does not use Nytheria Compat. See [Dimensions](wiki:dimensions) for all nine and how to enter them, and [The Twilight Forest](wiki:dimension-twilight-forest) and [Eternal Starlight](wiki:dimension-eternal-starlight) for those two.

## Biome and structure totals {#biome-totals}

The table counts biomes that can generate in a fresh world of this pack and structures a world can place (variants counted separately). Dimensions are in the order of the dimension list; the structure column counts a structure once per dimension its biomes belong to, so six structures are counted twice and the column adds up to slightly more than 952.

| Dimension | Vanilla biomes | Modded biomes | Total biomes | Placeable structures |
|---|---:|---:|---:|---:|
| Overworld | 53 | 161 | 214 | 668 |
| Nether | 5 | 30 | 35 | 150 |
| End | 5 | 28 | 33 | 74 |
| The Aether | 0 | 4 | 4 | 5 |
| The Otherside | 0 | 4 | 4 | 3 |
| Eternal Starlight | 0 | 23 | 23 | 3 |
| The Twilight Forest | 0 | 22 | 22 | 20 |
| Astral Dimension (10) and Setback (8) | 0 | 18 | 18 | 35 |
| **Total** | **63** | **290** | **353** | **952** |

Of the 952 placeable structures, 926 come from mods and 26 are vanilla. The pack ships 993 structure definitions in all; 41 of them never generate (31 switched off by config, 5 that no structure set uses and 5 whose biomes are not in the pack). That is why the pack says "over 900" and not "almost 1,000".

### Which number to use {#which-number-to-use}

The count depends on what you include. These are the numbers that hold, each with its rule:

| What you count | Number |
|---|---:|
| Biomes that can generate in a fresh world (vanilla and modded, all dimensions) | 353 |
| Modded biomes only | 290 |
| Biomes in the Overworld | 214 |
| Biomes in the six extra dimensions (4 + 4 + 23 + 22 + 18) | 71 |
| Biome files the pack registers, vanilla included | 356 |

The pack registers 356 biomes in all; the other three are the vanilla `the_void`, a technical TerraBlender placeholder and the one biome the pack turns off. "About 290 biomes" was correct as a count of modded biomes, and it still is. Older pages used it as a total, which it never was; the total is 353.

### The ten biggest biome sets {#the-ten-biggest-biome-sets}

Counted by effective biomes per mod:

| # | Mod | Biomes | Dimension |
|---:|---|---:|---|
| 1 | Terralith | 95 | Overworld |
| 2 | Oh The Biomes We've Gone | 54 | Overworld |
| 3 | Better End Remastered | 25 | End |
| 4 | Eternal Starlight | 23 | Eternal Starlight |
| 5 | The Twilight Forest | 22 | Twilight Forest |
| 6 | Better Nether Remastered | 22 | Nether |
| 7 | Astral Dimension | 18 | Astral Dimension and Setback |
| 8 | Incendium | 8 | Nether |
| 9 | The Aether | 4 | The Aether |
| 10 | Deeper and Darker | 4 | The Otherside |

### Cave biomes {#cave-biomes}

22 of the 353 biomes are cave biomes: 11 from Terralith, 6 from Better End, 3 from Galosphere and 2 from YUNG's Cave Biomes. If you want only surface landscapes, these are the ones to subtract. Cave mods and the underground are covered on [Caves, Ores & Mining](wiki:caves-and-ores).

## How each set gets into the world {#how-each-set-gets-into-the-world}

You never need this to play, but it explains why some mods add biomes while others only change them.

| Set | How it generates |
|---|---|
| Terralith | Lithostitched injects Terralith's list into the vanilla Overworld preset; Terralith's own dimension file is skipped because Lithostitched is installed |
| Oh The Biomes We've Gone | Three TerraBlender regions |
| YUNG's Cave Biomes, Clutter, Vanilla Backport | One TerraBlender region each |
| Climate Rivers, Galosphere | Tagged as Overworld biomes |
| Better Nether and Incendium | The BetterX Nether biome source reads the `minecraft:is_nether` tag and the Better Nether tag |
| Better End and Nullscape | The BetterX End biome source; Nullscape joins through the `minecraft:is_end` tag |
| Aether, Deeper and Darker, Eternal Starlight, Twilight Forest, Astral Dimension | Each dimension's own biome source |

## Snow, rivers and weather {#snow-rivers-and-weather}

Snowy biomes get extra care. [Winter Overhaul](wiki:mods/winter-overhaul) adds winter features to them through code, and [Snow! Real Magic! (Fabric)](wiki:mods/snow-real-magic-fabric) lets snow pile up in layers (up to 6) during snowstorms only; it melts naturally. [Simple Snowy Fix (Forge / Fabric)](wiki:mods/simple-snowy-fix-forge-fabric) stops snow from generating on leaves. Rivers follow the climate through Climate Rivers. Colours blend smoothly between neighbouring biomes thanks to [Better Biome Reblend](wiki:mods/better-biome-reblend), a client mod. The sky and weather mods are covered on [Atmosphere & Visuals](wiki:atmosphere-and-visuals).

## Settings that shape the world {#settings-that-shape-the-world}

These are the pack's own values, from the config files. You do not need to change any of them.

| Setting | Value | What it means for you |
|---|---|---|
| World type | BetterX, forced as default | New worlds use it without you choosing it |
| Overworld generator | Vanilla noise, biomes through a Lithostitched injector | Terralith biomes mix into the vanilla list |
| TerraBlender region size | Overworld 3, Nether 2 | The scale of the regions in which a mod's biomes appear |
| Vanilla region weight | 10 (Overworld and Nether) | How much space vanilla biomes keep |
| Oh The Biomes We've Gone regions | Three regions, weight 3 each | Its biomes share the world with vanilla and Terralith |
| Terralith modules | Skylands on, custom structures on, terrain slabs on, `vanilla_stone_gen` off | Sky islands exist; no granite, diorite or andesite blobs underground |
| Oh The Biomes We've Gone `eroded_borealis` | off | The only biome the pack turns off; it is not counted in the 353 |
| Lithostitched | `breaks_seed_parity` on | Custom shipwreck wood types and Jigsaw optimisations are on, so a seed does not give the vanilla layout |
| Better Nether and Better End rates | Every value 1.0 | Nothing is rarer or more common than the mods intended |
| Nether Wastes and Crimson Forest | BetterX chance 2.0 (the other three Vanilla Nether biomes stay at 1.0) | These two show up about twice as often |
| Boss structure spacing | Changed for 8 sets by a Nytheria data pack | See "Structure spacing and rarity" below |

A data pack inside the Nytheria Quests mod is always on and holds the pack's own worldgen changes: the boss-structure spacing, the extra biomes for the Cataclysm landmarks and the two Nether biome chances above. Two global data packs add more: *Nytheria Structure Tuning* (one Moog's Voyager tower) and *Nytheria Worldgen Fixes* (biome lists for villages and a few structure repairs). None of them changes how the Overworld terrain is built.

## Counting rules {#counting-rules}

A biome counts when it exists in the pack, is wired into the biome source of a dimension that exists in a fresh world, and is not disabled. Sub-biomes such as edge, terrace, river and cave variants count, because each has its own id and a biome source places it. Three things do not count: the vanilla `the_void` biome, a technical TerraBlender placeholder, and the switched-off `eroded_borealis`. Biomes that mods only redefine under vanilla names (35 by Terralith, 29 by Geophilic, 5 by Incendium, 5 by Nullscape) add nothing to the count. Vanilla Backport adds two biomes under the `minecraft:` name, Pale Garden and sulfur caves; these are counted as modded. If you leave them out, the modded count is 288 instead of 290. The pack's public wording keeps them in: "about 290 new biomes".

A structure counts as placeable when a structure set (or a confirmed code path) places it, the pack has not switched it off, and at least one biome it can spawn in exists. The 51 mod namespaces behind the 926 modded structures live in 54 jars, which is why the pack says "dozens of structure mods".

The counts come from static reads of the pack's data files, configs and bytecode. The game was not launched for them. Nullscape's 3 End biomes and Better End's 25 are counted from configs, tags and code. Biomes of the Overworld, the Nether and Eternal Starlight were also confirmed in generated chunks; no End world was available for that check.

## Structure spacing and rarity {#structure-spacing-and-rarity}

Most structures sit at their mod's own spacing, and the vanilla settings equal vanilla 1.21.1. The pack changes a short list on purpose, mostly boss structures. Three global settings also shape how often you meet structures:

- [Sparse Structures](wiki:mods/sparse-structures) has a global spread factor of 1.0, which means no change. Only woodland mansions are spread twice as far apart.
- [Structure Essentials](wiki:mods/structure-essentials) keeps structures at least 32 blocks apart, with a spacing modifier of 1.0.
- Moog's structure mods use a frequency multiplier of 1.0 with no structure turned off.

### How to read spacing {#how-to-read-spacing}

A structure set places at most one structure per square of *spacing* chunks, at a random spot in the square. *Separation* is the minimum gap in chunks between two of the same set. One chunk is 16 blocks, so a spacing of 160 means one landmark about every 2,560 blocks. This page always writes it as spacing / separation.

### What the pack changes {#what-the-pack-changes}

| Structure | Mod default | In Nytheria | Where it is set |
|---|---|---|---|
| Nether Gauntlet arena | 32 / 16 | **160 / 40** | Nytheria Quests data pack |
| Void Blossom cave | 64 / 24 | **160 / 40** | Nytheria Quests data pack |
| Obsidilith arena | 64 / 32 | **96 / 40** | Nytheria Quests data pack |
| Acropolis, Burning Arena, Cursed Pyramid, Frosted Prison | 80 / 50 | **56 / 35**, and never within 1,000 blocks of the world centre | Nytheria Quests data pack |
| Giant skull (Moog's Nether) | 54 / 46 | **46 / 39** | Nytheria Quests data pack |
| Large warped tower (Moog's Voyager) | 51 / 28, frequency 1.0 | frequency **0.25**, the 150-block start distance stays | Nytheria Structure Tuning |
| Towns and Towers villages | 48 / 24 | **51 / 12** | Towns and Towers config |
| Towns and Towers pillager outposts | 48 / 24 | frequency 0.2 | Towns and Towers config |
| Woodland mansions | 80 / 20 | spread twice as far apart | Sparse Structures |

The Cataclysm landmarks became more common than in the mod, but they can no longer sit near spawn. The pack also gives them more biomes. The Cursed Pyramid takes 28 desert, badlands and savanna biomes, the Frosted Prison 14 snowy ones and the Acropolis six ocean ones. The Soul Forge takes four more Nether biomes, and the Burning Arena two. Those lists are on [The Overworld](wiki:dimension-overworld) and [The Nether](wiki:dimension-nether).

All other Cristel Lib placement files in the pack match each mod's own jar values. Only the salts differ in a few. No other pack setting makes structures more or less common.

### Very rare landmarks {#very-rare-landmarks}

A handful of sets are very rare. The table gives spacing and separation in chunks:

| Structure set | Spacing / separation (chunks) |
|---|---|
| Dungeons and Taverns shrine tower | 600 / 312 |
| Repurposed Structures ancient cities (Nether) | 400 / 250 |
| Repurposed Structures Nether monuments | 320 / 140 |
| Repurposed Structures mansions (Overworld) | 225 / 110 |
| Dungeons and Taverns illager hideout | 200 / 12 |
| Dungeons and Taverns trident trial monument | 200 / 190 |

The pack does switch some structures off. 31 structure definitions are off by config: eight vanilla ones that YUNG's mods replace, and 23 more from two mods (Repurposed Structures and Dungeons and Taverns). The list and the reasons are on [Structures & Dungeons](wiki:structures).

## Finding what you want {#finding-a-biome}

Two compasses do the searching. Both cost no XP in Nytheria, and both break after 10 successful searches. You repair one by putting it and an ordinary compass together in the crafting grid.

| Compass | Finds | Recipe | Range and limits |
|---|---|---|---|
| [Nature's Compass](wiki:mods/nature-s-compass) | Biomes | Saplings, logs and a compass, `SLS / LCL / SLS` | Up to 25 "next" searches per biome; coordinates shown; no biome is blocked |
| [Explorer's Compass](wiki:mods/explorer-s-compass) | Structures | Cobweb, cracked stone bricks and a compass, `WSW / SCS / WSW` | Searches up to 10,000 blocks; up to 100 "next" searches; coordinates shown; no structure is blocked |

Pick a biome or structure in the compass screen, and it points to the nearest one. Teleporting with a compass only works for creative or operator players.

More helpers:

- **The quest book.** Many exploration quests carry a locate tracker with a compass and coordinates, for biomes and structures alike.
- **Structure Essentials.** The `/locate` command searches 110 chunks (Vanilla 100), and explorer maps search 40 (Vanilla 50).
- **Maps.** The minimap and world map show where you have been; see [Exploration & Travel](wiki:exploration-and-travel).
- **Waystones.** Wild waystones generate about every 25 chunks, but only in the Overworld, the Nether and the End; see [Waystones](wiki:waystones).

:::tip Pregenerating a world
[Fabric Chunk Pregenerator](wiki:mods/fabric-chunk-pregenerator) is installed. It is a command tool for server owners who want to generate chunks ahead of time. See [Running a Server](wiki:running-a-server).
:::

## See also {#see-also}

- [Caves, Ores & Mining](wiki:caves-and-ores) - cave mods, cave biomes, the ore changes and the tools for digging.
- [Structures & Dungeons](wiki:structures) - 952 placeable structures and how they are spaced.
- [Dimensions](wiki:dimensions) - all nine dimensions and how to enter them.
- [The Overworld](wiki:dimension-overworld) - the home dimension in detail.
- [Atmosphere & Visuals](wiki:atmosphere-and-visuals) - the look of the sky, weather and light.
- [Exploration & Travel](wiki:exploration-and-travel) - waystones, maps and getting around.
- [Quest Book](wiki:quest-book) - how the chapters send you into the world.
