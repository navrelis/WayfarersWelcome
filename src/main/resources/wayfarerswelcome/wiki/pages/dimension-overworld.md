---
title: The Overworld
slug: dimension-overworld
section: World
summary: Where you and your friends start. Terralith and Oh The Biomes We've Gone supply 149 of its 214 biomes, and it holds the way into every other dimension.
---
The Overworld is the dimension you start in, and it is the hub of the pack: strongholds, Ancient Cities, Portal Ruins and ordinary pools of water lead to the other eight dimensions. Its terrain is not plain Vanilla and it is not BetterX either. Terralith and Oh The Biomes We've Gone supply most of the new biomes. This page belongs to the [Dimensions](wiki:dimensions) hub.

![A cliff edge covered in pink blossom trees, with autumn forest below and a floating island in the haze](img/shots/overworld_sakura_cliffs_golden.png =640x360 "Blossom trees and autumn forest on a cliff at golden hour.")

## Quick facts {#quick-facts}

| Fact | Value |
|---|---|
| Dimension id | `minecraft:overworld` |
| Added by | Vanilla. Biomes from Terralith and Oh The Biomes We've Gone through TerraBlender and Lithostitched |
| How to get in | You start here |
| Frame block | - |
| Activation | - |
| Way back | - (the starting dimension) |
| Beds work | Yes |
| Respawn anchors work | No |
| Fixed time | None |
| Height (min Y / height) | -64 / 384 |
| Quest chapters | *The Blank Map*, *The Biome Atlas*, *Ruins by the Roadside*, *Villages and Raids*, *Layers of Stone*, *The Lich and the Blossom* and *The Quiet City* (First Roads and The Deep) |

:::warning Respawn anchors do not work here
A respawn anchor does nothing in the Overworld. Beds do. Anchors work only in the Nether, Eternal Starlight and the Astral Dimension.
:::

## Getting there and getting out {#getting-there-and-getting-out}

You spawn in the Overworld, so there is no portal to build. You return here through the portal of the dimension you are in. The Overworld is also where you find the ingredients for every other portal. This table is the short version; each dimension page has the full steps.

| To reach | Build | Light it with | Where the key part comes from |
|---|---|---|---|
| [The Nether](wiki:dimension-nether) | Obsidian frame | Flint and steel | Obsidian from lava and water, or from the quest *Obsidian and Nerve* |
| [The End](wiki:dimension-the-end) | Ancient Portal Frame ring in a stronghold | 12 End Remastered eyes | Eyes from chests, mobs, crafting, trading and enchanting |
| [The Aether](wiki:dimension-aether) | Glowstone frame | Water poured into it | Glowstone from the Nether |
| [The Otherside](wiki:dimension-otherside) | Reinforced Deepslate frame | Heart of the Deep | Reinforced Deepslate from Ancient Cities, the Heart from the Warden |
| [Eternal Starlight](wiki:dimension-eternal-starlight) | Chiseled Voidstone frame at Portal Ruins | Orb of Prophecy | The five Portal Ruins types in the Overworld |
| [The Twilight Forest](wiki:dimension-twilight-forest) | A pool of water with plants around it | A diamond | Any suitable pool |
| [Astral Dimension and Setback](wiki:dimension-astral-and-setback) | Their own frame blocks | Glint and Steel (Astral) or a Nanta Star (Setback) | See that page |

The Nether and the Aether are the easy ones. Strongholds, Ancient Cities and Portal Ruins are structures, so see [Structures & Dungeons](wiki:structures) for how rare they are and how to find them.

## How the world is built {#how-the-world-is-built}

The Overworld uses the Vanilla noise generator with a biome source from Lithostitched. That source injects Terralith's biomes into the Vanilla biome list. The pack does not use the BetterX generator here. BetterX is forced as the world type for the Nether and End, and for the world-type screen, but `betterx_overworld` is off.

Terralith also changes the terrain itself. It lowers the vertical noise size from 2 to 1, adds a new noise router and makes canyon carving rarer (probability 0.01 down to 0.003). It adjusts 35 Vanilla biomes as well. [TerraBlender (Fabric)](wiki:mods/terrablender-fabric) sets the Overworld region size to 3, and Vanilla keeps a region weight of 10.

## What you find {#what-you-find}

### Biomes {#biomes}

The Overworld has 214 biomes that can generate in a fresh world: 53 from Vanilla and 161 from mods. The count follows the rule "biomes that can generate in a fresh world of this pack". A scan of every mod jar confirms the mod totals: Terralith 95, Oh The Biomes We've Gone 55 files with one switched off, Climate Rivers 3, Galosphere 3, YUNG's Cave Biomes 2, Clutter 2.

| Source | Biomes | What it adds |
|---|---:|---|
| [Terralith](wiki:mods/terralith) | 95 | New land biomes, 11 cave biomes and 4 seasonal sky-island biomes |
| [Oh The Biomes We've Gone](wiki:mods/oh-the-biomes-we-ve-gone) | 54 | A second biome set; one of its 55 biomes, Eroded Borealis, is switched off |
| [Climate Rivers](wiki:mods/climate-rivers) | 3 | Cold, lukewarm and warm river variants |
| [Galosphere](wiki:mods/galosphere) | 3 | Crystal canyons, lichen caves, pink salt caves |
| [YUNG's Cave Biomes (Fabric)](wiki:mods/yung-s-cave-biomes-fabric) | 2 | Frosted caves, lost caves |
| [Clutter](wiki:mods/clutter) | 2 | Giant redwood forest, lupine fields |
| [Vanilla Backport](wiki:mods/vanilla-backport) | 2 | Pale Garden, sulfur caves |

[Geophilic](wiki:mods/geophilic-vanilla-biome-overhauls) overhauls 29 Vanilla biomes with rocks and features, but adds no new biome ids. The rest of the numbers, and the Nether and End, are on the [World Generation](wiki:world-generation) page.

#### Biomes worth a trip {#biomes-worth-a-trip}

With this many biomes, the fun is knowing what to look for. These names come straight from the mod files. To find one, craft [Nature's Compass](wiki:mods/nature-s-compass) (see [World Generation](wiki:world-generation#finding-a-biome)).

| If you want | Look for |
|---|---|
| Blossoms and pretty valleys | Sakura Valley, Sakura Grove, Lavender Valley, Lavender Forest, Blooming Valley (Terralith); Sakura Grove, Jacaranda Jungle, Rose Fields, Orchard (Oh The Biomes We've Gone) |
| Floating islands | The four Skylands biomes (Autumn, Spring, Summer, Winter) and Alpha Islands, all from Terralith |
| Snow and ice | Alpine Grove, Frozen Cliffs, Glacial Chasm, Ice Marsh, Siberian Taiga, Snowy Cherry Grove (Terralith); Frosted Taiga, Frosted Coniferous Forest, Shattered Glacier, Howling Peaks (Oh The Biomes We've Gone) |
| Desert and canyon | Desert Canyon, Desert Oasis, Desert Spires, Red Oasis, Bryce Canyon, Gravel Desert (Terralith); Mojave Desert, Windswept Desert, Atacama Outback, Red Rock Valley (Oh The Biomes We've Gone) |
| Fire and rock | Volcanic Crater, Volcanic Peaks, Caldera, Basalt Cliffs, Yellowstone (Terralith); Basalt Barrera, Dacite Ridges (Oh The Biomes We've Gone) |
| Wet and spooky | Orchid Swamp, Moonlight Grove, Moonlight Valley (Terralith); Cypress Wetlands, Bayou, Pale Bog, White Mangrove Marshes, Weeping Witch Forest (Oh The Biomes We've Gone); the Pale Garden (Vanilla Backport) |
| Big trees | Redwood Thicket, Ironwood Gour, Tropical Rainforest (Oh The Biomes We've Gone); Giant Redwood Forest (Clutter) |

### Underground {#underground}

Underground, [YUNG's Better Caves (Fabric)](wiki:mods/yung-s-better-caves-fabric) replaces the cave carvers. Terralith's setting `vanilla_stone_gen` is off, so granite, diorite and andesite blobs no longer appear underground. Extra ores come from several mods: Terralith adds extra coal in fungal caves, Let's Do Meadow adds limestone and salt, Clutter adds silver and sulphur, Galosphere adds palladium and Dusty Decorations adds marine fossils. [Artifacts Remastered](wiki:mods/artifacts-remastered) also places underground campsites, 40 attempts per chunk between Y -60 and Y 40, with a mimic chance of 0.3. Ore heights, cave biomes and mining tips are on [Caves, Ores & the Underground](wiki:caves-and-ores).

### Structures {#structures}

A world of this pack can place 668 structures in the Overworld. Dozens of structure mods contribute, and Terralith adds mage towers and fortified villages of its own. Most come from a few big ones: [MVS - Moog's Voyager Structures](wiki:mods/mvs-moog-s-voyager-structures) (127 here), [Dungeons and Taverns](wiki:mods/dungeons-and-taverns) (76), [Repurposed Structures (Fabric)](wiki:mods/repurposed-structures-fabric) (56), [Towns and Towers](wiki:mods/towns-and-towers) (55) and [AdoraBuild: Structures](wiki:mods/adorabuild-structures) (74).

The pack turns off Vanilla mineshafts, desert temples, jungle temples, witch huts, ocean monuments and dungeon monster rooms in favour of YUNG's versions. It also switches off Repurposed Structures' 11 Overworld outposts and 7 of its 11 Overworld villages, plus three Dungeons and Taverns villages. Vanilla villages stay, along with pillager outposts, Ancient Cities, trial chambers, trail ruins, igloos, shipwrecks and ruined portals, several of them re-skinned by Towns and Towers or Dungeons and Taverns. Stronghold End portal frames never come pre-filled, which fits the End Remastered eye rule. The full list is on [Structures & Dungeons](wiki:structures).

#### Landmarks and how far apart they are {#landmarks-and-how-far-apart-they-are}

Spacing is the size of the placement grid in chunks (1 chunk is 16 blocks). One structure of a kind can appear per grid square, so a bigger number means a longer walk. Most structures sit at their mod's normal spacing. The pack changes a few boss structures, marked below.

| Landmark | Mod | Grid (chunks) | Where | What for |
|---|---|---|---|---|
| Stronghold | YUNG's Better Strongholds | 85 / 50 (its own placement type) | Underground | The End portal; eyes never come pre-filled |
| Ancient City | Dungeons and Taverns overhaul | 24 / 8 | Deep underground | The Warden, Reinforced Deepslate |
| Pillager outpost | Dungeons and Taverns overhaul | 32 / 8, one in five attempts | Surface | Corrupted Eye chests |
| Woodland mansion | Dungeons and Taverns | 80 / 20, doubled by Sparse Structures | Dark forests | Magical Eye chests |
| Village | Towns and Towers | 51 / 12 | Surface, a style per biome | Trading, beds, shelter |
| Lich Tower | Bosses of Mass Destruction | 100 / 50 | Cold biomes | Night Lich |
| Void Blossom cave | Bosses of Mass Destruction | **160 / 40** (mod default 64 / 24) | Underground in many biomes | Void Blossom |
| Cursed Pyramid | L_Ender's Cataclysm | **56 / 35** (mod default 80 / 50) | Deserts, badlands, savannas | Ancient Remnant |
| Frosted Prison | L_Ender's Cataclysm | **56 / 35** (mod default 80 / 50) | Snowy plains, ice spikes, snowy taiga, groves | Maledictus |
| Acropolis | L_Ender's Cataclysm | **56 / 35** (mod default 80 / 50) | Warm and lukewarm oceans, plain oceans | Scylla |
| Sunken City | L_Ender's Cataclysm | 100 / 70 | Deep oceans | The Leviathan |
| Ancient Factory | L_Ender's Cataclysm | 112 / 70 | Underground | The Harbinger |

The Cataclysm landmarks in bold never generate within 1,000 blocks of the world's centre, because the pack sets `min_distance_from_world_origin` to 1000. The pack also widens where they can generate. The Cursed Pyramid accepts 28 desert, badlands and savanna biomes, the Frosted Prison 14 snowy ones and the Acropolis six ocean ones. Walk outward before you hunt for them.

:::tip Let the quest book point the way
Many structure quests in the book carry a locate tracker with a compass and coordinates, for example *Stronghold Found* for the stronghold. Open the quest and follow the arrow instead of guessing.
:::

## Creatures and bosses {#creatures-and-bosses}

The Overworld is where most of the pack's regular creatures live. Notable groups are [Creeper Overhaul](wiki:mods/creeper-overhaul)'s 16 biome-specific creepers, whose explosions do break blocks, [\[Let's Do\] WilderNature](wiki:mods/let-s-do-wildernature)'s 16 animals, Clutter's 14, [Tide 2](wiki:mods/tide-2)'s 102 fish and the 11 illagers of [Illager Invasion](wiki:mods/illager-invasion). Both [Goblin Traders](wiki:mods/goblin-traders) spawn here, the Goblin Trader between Y -64 and Y 50 and the Vein Goblin Trader between Y 0 and Y 128. Vanilla Backport adds Creakings in the Pale Garden. More detail is on [Mobs & Creatures](wiki:mobs-and-creatures).

Bosses of the Overworld, all meant for the surface or just below it:

| Boss | Where | HP |
|---|---|---:|
| Night Lich | Lich tower in cold biomes | 300 (config) |
| Void Blossom | Cave structure under many biomes | 350 (config) |
| The Harbinger | Ancient Factory, underground | 390 |
| The Leviathan | Sunken City, deep oceans | 400 |
| Ancient Remnant | Cursed Pyramid, desert | 450 |
| Maledictus | Frosted Prison, snowy plains | 420 |
| Scylla | Acropolis, warm ocean | 390 |
| Invoker | No natural spawn found; its mansion marker is replaced by the pack | 250 |

The Night Lich and Void Blossom come from [Bosses of Mass Destruction](wiki:mods/bosses-of-mass-destruction). The Harbinger, the Leviathan, the Ancient Remnant, Maledictus and Scylla come from [L_Ender's Cataclysm](wiki:mods/l-ender-s-cataclysm), which runs through [Nytheria Compat](wiki:mods/nytheria-compat). The HP of the Cataclysm bosses and the Invoker is the code default, because every Cataclysm health multiplier in the pack is 1.0. The Wither can be summoned anywhere and the Warden waits in Ancient Cities. [Bosses](wiki:bosses) has the full tables.

## Dangers and what to bring {#dangers-and-what-to-bring}

Plan for the deep first. A Warden has 500 HP and lives in Ancient Cities, and the Void Blossom's cave sits under ordinary-looking terrain. Creeper Overhaul creepers do break blocks, so keep your base away from where a night walk ends. Bring a bed, because beds work here, and do not rely on an anchor. If you die, a grave stores your items and XP. In the Overworld the grave sits on a cobblestone block, and a grave is never placed below Y -60. Wild waystones appear about every 25 chunks, so a waystone is rarely far away.

### Tips for groups {#tips-for-groups}

- **Open every chest.** Chests in structures give each player their own loot roll, so nobody has to race. See [Per-Player Loot](wiki:lootr-and-loot).
- **Set a shared bed or waystone first.** The Overworld is large, and the boss structures sit far from spawn.
- **Split the roles.** One of you carries food and Ultimine tools for mining, another scouts with Nature's Compass.
- **Expect long walks.** The Void Blossom cave has a 160-chunk grid (2,560 blocks), the Lich Tower 100 chunks (1,600 blocks). Travel with a waystone or a mount.

## In the quest book {#in-the-quest-book}

**First Roads** has 4 chapters and 144 quests: *The Blank Map*, *The Biome Atlas*, *Ruins by the Roadside* and *Villages and Raids*. **The Hearth** has 4 chapters and 112 quests: *Pots, Pans and Plates*, *Crops, Coops and Cattle*, *Rod, Line and Shore* and *Rooms, Shelves and Backpacks*. **The Deep** has 3 chapters and 103 quests: *Layers of Stone*, *The Lich and the Blossom* and *The Quiet City*. The [chapter map](wiki:quest-book#chapter-map) shows the whole book.

## See also {#see-also}

- [Dimensions](wiki:dimensions) - all nine dimensions and their portals
- [World Generation](wiki:world-generation) - how Terralith, BetterX and the structure mods fit together, and the 353 biomes by mod
- [Structures & Dungeons](wiki:structures) - the 952 placeable structures
- [Caves, Ores & Mining](wiki:caves-and-ores) - ore depths and cave biomes
- [Difficulty, Death & Graves](wiki:difficulty-scaling) - beds, anchors and graves
