---
title: Caves, Ores & Mining
slug: caves-and-ores
section: World
summary: What waits underground and how to dig it out fast: cave mods and cave biomes, the ores in every dimension, FTB Ultimine, FallingTree and Carry On.
---
Underground, Nytheria changes three things: the shape of the caves, the biomes inside them and the ores you dig up. It also adds tools that turn slow chores into one click: felling a tree, clearing a vein of ore, carrying a chest or cutting wood parts. This page covers the cave mods and cave biomes, the ores in every dimension, the underground structures that matter to miners, and the gathering tools with the numbers the pack uses, including why your hunger bar drops so fast.

## Overview {#overview}

Several mods share the underground. [YUNG's Better Caves (Fabric)](wiki:mods/yung-s-better-caves-fabric) replaces the vanilla cave carvers. [Terralith](wiki:mods/terralith), [Galosphere](wiki:mods/galosphere) and [YUNG's Cave Biomes (Fabric)](wiki:mods/yung-s-cave-biomes-fabric) add cave biomes. Many other mods add ores, and the dimension mods bring their own ore sets. The pack makes no config change that disables an ore; the only ore switches that exist are those of Clutter and Ecologics, and both are on.

Two mods do most of the gathering. [FallingTree](wiki:mods/fallingtree) fells a whole tree when you break one log. [FTB Ultimine (Fabric)](wiki:mods/ftb-ultimine-fabric) mines a group of connected blocks at once while you hold a key. FallingTree needs no enchantment, and the pack tunes both mods. [Leaves Be Gone](wiki:mods/leaves-be-gone) clears leaves quickly, [Carry On](wiki:mods/carry-on) lets you carry block entities and some mobs, and [KleeSlabs](wiki:mods/kleeslabs) and [Sawmill](wiki:mods/sawmill) help with building materials.

## Cave generation {#cave-generation}

[YUNG's Better Caves (Fabric)](wiki:mods/yung-s-better-caves-fabric) replaces the cave carvers with its own two configured carvers, so Overworld caves look different from vanilla. It also sets up liquid regions near the bottom of the world. Its pack config values are:

| Setting | Value |
|---|---|
| Liquid region size (Overworld) | 0.001 |
| Water region spawn chance | 40.0 |
| Liquid altitude | Y -55 |

Terralith also touches caves. It lowers the canyon carver probability from 0.01 to 0.003, so ravines and canyons are rarer than in vanilla. Its cave biome set adds 11 cave biomes, and Terralith's fungal caves carry an extra coal ore feature (`ore_coal_extra`).

## Cave biomes {#cave-biomes}

22 of the 353 biomes are cave biomes. The full biome counts are on [World Generation](wiki:world-generation#biome-totals).

| Mod | Biomes | What you find |
|---|---:|---|
| Terralith | 11 | A set of cave biomes (part of its 95) |
| Galosphere | 3 | Crystal canyons, lichen caves, pink salt caves |
| YUNG's Cave Biomes | 2 | Frosted caves and lost caves |
| Better End Remastered | 6 | End caves (End only) |

**Galosphere** also adds palladium ore (large and small veins).

**YUNG's Cave Biomes** adds the frosted and lost caves, and it modifies the vanilla dripstone caves. The frosted caves need cold areas (temperature -1.0 to -0.7) and the lost caves hot ones (0.55 to 1.0). Sandstorms belong to the lost caves: they are on (`enableSandstorms true`), a storm lasts 120 to 600 ticks (6 to 30 seconds), and 1,200 to 2,400 ticks (1 to 2 minutes) pass between storms.

:::tip Dark caves
[Obscura's Dynamic Lighting](wiki:mods/obscura-s-dynamic-lighting), listed in the pack as Dynamic Lighting and made for Nytheria, lights up your surroundings while you hold a torch or another light source, so a held light helps in deep caves. Details are on [Atmosphere & Visuals](wiki:atmosphere-and-visuals).
:::

## Where to dig in the Overworld {#where-to-dig-in-the-overworld}

The Overworld goes from Y -64 at the bottom to Y 320 at the top. The vanilla ore heights are unchanged in Nytheria: no pack file edits them, and the one mod that rewrites ore files (Incendium, for the Nether) uses the same numbers as vanilla. Terralith switches its granite, diorite and andesite blobs off but leaves every ore alone. Heights below come from the Minecraft 1.21.1 data and the mods' own files.

| Ore | Y range | Where it is thickest | Notes |
|---|---|---|---|
| Coal | 0 to 192, and 136 to 320 | Y 96 | Common everywhere; Terralith's fungal caves add extra coal |
| Copper | -16 to 112 | Y 48 | Large veins in dripstone caves |
| Iron | -24 to 56, 80 to 384, and single veins -64 to 72 | Y 16 and Y 232 | Dig at Y 16 for fast iron |
| Gold | -64 to 32 | Y -16 | Badlands add a second layer from Y 32 to 256 |
| Lapis | -32 to 32 | Y 0 | Buried lapis also from -64 to 64 |
| Redstone | -64 to 15, and a second layer from -64 to -32 | Near the bottom | Stay low |
| Diamond | -64 to 16 | Near Y -64 | Also larger, rarer veins in the same range |
| Emerald | -16 to 480 | High up | Only in mountain biomes |

:::tip Mining tips
- **Diamonds:** the range is Y -64 to 16 and the veins are thickest at the very bottom, so tunnel low. Carry a water bucket for lava.
- **Iron:** Y 16 is the best level, or the high mountain layer around Y 232.
- **Everything at once:** a long strip tunnel around Y -16 passes through gold, lapis and iron levels in one go.
- **Light up first.** YUNG's Better Caves makes wide, dark caves, so place torches or hold a light source.
:::

The underground liquids matter here. YUNG's Better Caves places water and lava regions near the bottom of the world. Its config for the Overworld sets a liquid altitude of Y -55, a region size of 0.001 and a water region spawn chance of 40.0, so expect pools at the very bottom.

### Ores added by mods {#ores-added-by-mods}

| Ore | Mod | Y range | Veins per chunk |
|---|---|---|---:|
| Palladium, large | Galosphere | -16 to 112 | 16 |
| Palladium, small | Galosphere | -64 to 48 | 10 |
| Silver | Clutter | -32 to 32 | 4 |
| Silver in redwood forests | Clutter | 48 to 128 | 2 |
| Limestone | Let's Do Meadow | 16 to 256 | 10 |
| Salt (buried) | Let's Do Meadow | 0 to 192 | 32 |
| Salt (upper) | Let's Do Meadow | 136 up to the world top | 22 |
| Marine fossil | Dusty Decorations | -32 to 32 | 2 |
| Buried marine fossil | Dusty Decorations | -64 to 64 | 4 |

These heights are the placement ranges. A mod may also limit an ore to certain biomes, so you will not find every ore everywhere.

## Ores in the Overworld and Nether {#ores-in-the-overworld-and-nether}

The pack changes vanilla ores in a few places.

| Source | Change | Where |
|---|---|---|
| Terralith | No granite, diorite or andesite blobs (its `vanilla_stone_gen` option is off) | Overworld |
| Let's Do Meadow | Vanilla coal, emerald, gold, iron and lapis ore also generate as alpine variants in limestone; adds limestone and salt ores | Overworld |
| Clutter | Silver ore (surface and in redwood forests); basalt and blackstone sulphur ores | Overworld; Nether |
| Galosphere | Palladium ore, large and small | Overworld |
| Dusty Decorations | Marine fossil ores, buried and normal | Overworld |
| Ecologics | A nether gold ore vein | Nether |
| Incendium | Overrides the vanilla Nether ore features (gold, quartz, ancient debris small and large, magma, gravel, soul sand, blackstone) | Nether |
| Better Nether Remastered | Cincinnasite, nether lapis, nether redstone and nether ruby (four variants) | Nether |

The Terralith change matters for builders who like granite, diorite or andesite: you find these blocks only in structures, in other mods' worldgen or by crafting. The pack does not restore them. (Terralith's `enable.vanilla_stone_gen` folder would restore them; the pack does not use it.)

## Ores in the End and the other dimensions {#ores-in-the-end-and-the-other-dimensions}

| Dimension | Mod | New ores | Where |
|---|---|---|---|
| The End | Better End Remastered | Thallasium, amber, ender ore, dragon bone ore | 8 above the bottom to 8 below the top; per chunk: amber 60, Thallasium 24, dragon bone 24, ender ore 12 |
| The Aether | The Aether | Ambrosium, zanite, gravitite, icestone | Ambrosium and icestone Y 0 to 128, zanite Y 0 to 75, gravitite Y 0 to 74 |
| The Otherside | Deeper and Darker | Gloomslate and sculk ore sets | See [The Otherside](wiki:dimension-otherside) |
| Eternal Starlight | Eternal Starlight | Starlit diamond, deepsilver, malarite, saltpeter, dimslag, starcore and more | An upper layer from Y 0 to the top and a lower layer from the bottom (Y -64) to Y 0 |
| The Twilight Forest | The Twilight Forest | Legacy vanilla-style ores and oreberry bushes | From the bottom (Y -32): coal to 127, iron to 63, copper to 96, gold to 31, lapis to 30, redstone and diamond to 15 |
| Astral Dimension | Astral Dimension | Astral coal, astral gold, astranite, harsh diamond, harsh void ore, void ore | Coal -8 to 80, gold 18 to 72, astranite -44 to 10, harsh diamond 40 to 52, harsh void 36 to 44, void ore -40 to -12 |

The Nether's ores and their heights are on [The Nether](wiki:dimension-nether#ores-and-materials). The Aether, End and Eternal Starlight pages have their own materials too.

If you want to see where a given ore generates, [EMI Remastered](wiki:mods/emi-remastered) adds ore generation information to the EMI recipe viewer, according to the mod's description.

## How deep each dimension goes {#how-deep-each-dimension-goes}

Each dimension has its own height range, which matters when you dig for ores. "Height" is the total number of blocks from the lowest level up.

| Dimension | Lowest Y | Height (blocks) |
|---|---:|---:|
| Overworld | -64 | 384 |
| Nether | 0 | 256 |
| The End (Nullscape type) | 0 | 384 |
| The Aether | 0 | 256 |
| The Otherside | 0 | 128 |
| Eternal Starlight | -64 | 384 |
| The Twilight Forest | -32 | 288 |
| Astral Dimension | -64 | 384 |
| Setback | 32 | 384 |

The End row follows the dimension type that Nullscape ships at the Vanilla path `data/minecraft/dimension_type/the_end.json`. It is the only jar in the pack that does, and it sets the height and logical height to 384 and the fixed time to 18000. Vanilla uses 256 and 6000.

## Underground structures {#underground-structures}

Some structures matter more to miners than to explorers.

- **Artifacts campsites.** [Artifacts Remastered](wiki:mods/artifacts-remastered) generates underground campsites with 40 attempts per chunk between Y -60 and Y 40. Their chests can be mimics (`mimicChance 0.3`). The pack uses modded chests in them and does not use the minimalist campsite option.
- **Mineshafts.** [YUNG's Better Mineshafts (Fabric)](wiki:mods/yung-s-better-mineshafts-fabric) replaces the vanilla mineshafts. They generate between Y -55 and Y 30 and carry ore props, with values cobble 50, coal 20, iron 9, redstone 7, gold 7, lapis 3, emerald 3 and diamond 1.
- **Dungeons.** [YUNG's Better Dungeons (Fabric)](wiki:mods/yung-s-better-dungeons-fabric) removes the vanilla monster rooms and puts its own small dungeons in their place; its ore props are on.
- **Strongholds.** [YUNG's Better Strongholds (Fabric)](wiki:mods/yung-s-better-strongholds-fabric) adds ore props to its rooms. Its End portal frames never come pre-filled (`filledPortalFrameChance 0.0`); you must use the End Remastered eyes, which are explained on [The End Portal & the Ender Dragon](wiki:ender-dragon#how-the-portal-works).

More on all of these is on [Structures & Dungeons](wiki:structures).

## Dangers underground {#dangers-underground}

- **Wardens.** Ancient Cities (grid 24 / 8 chunks) are home to the Warden, which has 500 HP. Sneak, do not run.
- **Void Blossom caves.** A boss sits in a cave under many ordinary biomes. See [Structures & Dungeons](wiki:structures#boss-lairs).
- **Mimics.** The Artifacts campsites have a 0.3 chance of a mimic instead of a chest.
- **Lava and water at the bottom.** YUNG's Better Caves puts liquid regions at Y -55 and below.
- **Dark and wide caves.** Carry light and a way back. A held torch lights your surroundings with the Dynamic Lighting mod.

## FTB Ultimine {#ftb-ultimine}

[FTB Ultimine (Fabric)](wiki:mods/ftb-ultimine-fabric) breaks a group of connected blocks, such as a vein of ore or a pile of stone, while you hold the Ultimine key and mine one block. The pack uses stricter limits than the mod defaults:

| Setting | Nytheria | Mod default | What it means for you |
|---|---:|---:|---|
| Maximum blocks | 32 | 64 | blocks mined per use |
| Exhaustion per block | 14.4 | 20.0 | hunger cost for every block |
| Cooldown | 10 ticks (0.5 s) | 0 | wait between uses |
| Tool required | yes | no | you need a tool in hand |
| Stop before breaking | 2 durability left | 0 | the tool is not destroyed |
| XP per block | 0 | - | no extra experience |

Ultimine is very hungry: each block costs 14.4 exhaustion, so eat before a big vein. Stone and ores merge into one group, so one use can follow a vein through the surrounding stone. Right-click features (stripping logs with an axe, tilling with a hoe, digging with a shovel and harvesting crops) are enabled too.

### Shapes {#shapes}

The mod has six shapes: Shapeless, Small Tunnel, Large Tunnel (3x3), Small Square (3x3), Mining Tunnel and Escape Tunnel. Hold the Ultimine key and sneak to open the shape menu. The outline preview shows up to 256 blocks.

### The Ultimine key {#the-ultimine-key}

The pack sets the Ultimine key to the "world 2" key. On a German keyboard that is the extra key left of Y (the `<` `>` `|` key). A US keyboard does not have this key, so US players must bind Ultimine themselves in Options, Controls. The mod's own default is the grave accent (the backtick key). See [Controls](wiki:controls) for all keys.

## FallingTree {#fallingtree}

When you break one log of a tree, the whole tree falls at once. Your tool takes normal durability damage. These are the pack settings:

| Setting | Value | What it means for you |
|---|---|---|
| Break mode | instantaneous | the tree comes down in one go |
| Detection | whole tree | the whole tree is detected |
| Maximum size | 150 logs | trees with more logs are not felled at all |
| Break order | furthest first | logs are broken from the far end |
| Leaves | break with the tree, up to 15 blocks from a log | at least 1 leaf around the tree is required |
| Mixed logs | not allowed | one tree, one wood type |
| Nether wart blocks, mangrove roots | broken too | they count as part of the tree |
| Sneaking | disables it | sneak to break a single log |
| Creative mode | does not fell |  |
| Notification | action bar |  |

:::tip Sneak for building
Because sneaking turns FallingTree off, hold sneak when you only want one log, for example when you take wood from a build. A very large tree (more than 150 logs) is simply not felled; break it in parts.
:::

### Leaves Be Gone and Cut Through {#leaves-be-gone-and-cut-through}

[Leaves Be Gone](wiki:mods/leaves-be-gone) speeds up leaf decay: leaves vanish after 3 to 15 ticks. [Cut Through](wiki:mods/cut-through) lets you hit mobs through tall grass and similar blocks, and it targets only living mobs.

## Carry On {#carry-on}

[Carry On](wiki:mods/carry-on) lets you pick up a block entity (a chest, furnace, barrel) with an empty hand and carry it, or pick up a mob. The Carry key is [[Left Shift]], the same key as Sneak, so both fire.

| Setting | Value |
|---|---|
| Reach | 2.5 blocks |
| Largest mob | 1.5 wide, 2.5 high |
| Pick up any block | no; block entities only |
| Hostile mobs | not allowed |
| Baby animals | not allowed |
| Players | allowed |
| Stacked mobs | up to 10 |
| Slowness while carrying | normal speed multiplier (1.0) for blocks and mobs |
| Heavy blocks and heavy mobs | yes |

The pack blacklists blocks that would cause trouble. You cannot carry any block of Sophisticated Storage (use Packing Tape instead, see [Storage & Logistics](wiki:storage-and-logistics)), Chipped benches, Farmer's Delight blocks, Waystones, beds, doors, snow layers from Snow! Real Magic, tall plants, cake or portals. Entities that cannot be picked up include the Ender Dragon, ghast, shulker, end crystals, armor stands, item frames, paintings and TNT.

Vanilla chests, barrels, furnaces and the blocks of Obscura's Simple Storage and Kibe are not on the blacklist. Whether carrying a connected network block is wise is not decided.

:::warning Carrying other players
Survival players can pick up other players with Carry On. On a server, agree on whether you want this.
:::

## Wood and stone for building {#wood-and-stone-for-building}

- **Universal Sawmill:** the Saw block cuts wood into parts without a crafting grid. Its recipe is 3 sticks on top, fence, iron ingot, fence in the middle and 3 wooden slabs below (listed as `--- / |E| / ###`). It also gives villagers a Carpenter job.
- **KleeSlabs:** in the pack's "always" mode, you break only the half of a double slab you look at.
- **Visual Workbench:** crafting tables keep and show their items. Vanilla crafting tables are replaced.
- **Chipped:** the benches turn one block into one variant at no extra cost. See [Building & Decoration](wiki:building-and-decoration).

## How it fits together {#how-it-fits-together}

Wood comes from FallingTree with Leaves Be Gone cleaning up. Stone and ore come from FTB Ultimine, which costs hunger, so carry food (see [Farming & Cooking](wiki:farming-and-cooking)). Cheaper wood parts come from the Universal Sawmill, and slabs from KleeSlabs. Use Carry On for small moves and Packing Tape for Sophisticated Storage.

## Tips {#tips}

- Bring a light source and a way back. Sandstorms roll through the lost caves, which are the hot cave biome of YUNG's Cave Biomes.
- Eat before a big Ultimine vein: 32 blocks at 14.4 exhaustion each empties your hunger bar fast.
- Sneak when you want a single log instead of the whole tree.
- Check for mimics in underground campsites before you open the loot chest.
- Do not count on granite, diorite or andesite from mining.
- The Otherside portal needs a Heart of the Deep, which Wardens always drop in this pack (`addWardenDrops true`); see [The Otherside](wiki:dimension-otherside).

## See also {#see-also}

- [World Generation](wiki:world-generation) - how the world is built, with all biome counts, including the 22 cave biomes.
- [Structures & Dungeons](wiki:structures) - mineshafts, dungeons and everything else you can find.
- [Building & Decoration](wiki:building-and-decoration) - what you do with the gathered blocks.
- [Storage & Logistics](wiki:storage-and-logistics) - Packing Tape and the storage layers.
- [Controls](wiki:controls) - the Ultimine key and other defaults.
- [The Otherside](wiki:dimension-otherside) - the dark dimension below the Deep Dark.
