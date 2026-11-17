---
title: BetterEnd Remastered
slug: mod-betterend-remastered
section: Mods
summary: The mod that rebuilds the End. 25 biomes, 6 creatures, new metals, armor, elytra, an infusion ritual and an eternal portal home, with every setting and the value Nytheria uses.
---
BetterEnd Remastered is the reason the outer End of Nytheria is worth a trip. It fills the space between the End's islands with 25 biomes, new plants and trees, six creatures, three metals with Crystalite armor on top, and two rituals: one that infuses items, and one that opens a portal back to the Overworld. Navrelis remastered it for Minecraft 1.21.1 Fabric. This page is the long guide. The short entry is on the [mod list](wiki:mods/betterend-remastered), and the dimension itself is on [The End](wiki:dimension-the-end).

:::note Quick facts
|  |  |
|---|---|
| Mod id | `betterend` |
| Version in Nytheria | 30.5.7 |
| Needs | [BCLib: Remastered](wiki:mods/bclib-remastered) and [WorldWeaver: Remastered](wiki:mods/worldweaver-remastered), both 30.5.7 or newer |
| Side | Both. Put it on the server and on every client |
| Remastered by | Navrelis |
| Original authors | paulevs, Bulldog83, Edos, Yuki, Seaward and Firel |
| Used by | The End (new worlds use the BetterX world type for it) |
:::

## What it is, and why Nytheria has it {#what-it-is-and-why-nytheria-has-it}

The vanilla End is a flat yellow island with a dragon and a lot of void. BetterEnd turns the outer End into a place with weather, forests, lakes and ruins. Nytheria wants a long adventure in every dimension, so the pack uses BetterEnd for the End's terrain, biomes and its own mining, smithing and ritual loop. Vanilla's five End biomes still exist, and [Nullscape](wiki:mods/nullscape) adds three more, so the End has 33 biomes in total. See [World Generation](wiki:world-generation) for the totals.

The main island and the dragon fight are handled by other mods. [YUNG's Better End Island (Fabric)](wiki:mods/yung-s-better-end-island-fabric) rebuilds the main island, and the dragon has 600 HP through the pack's own tuning. BetterEnd keeps the central island, the obsidian platform and the dragon fight switched on. See [The End Portal & the Ender Dragon](wiki:ender-dragon) for the fight itself.

## What the Remastered version changes {#what-the-remastered-version-changes}

The original BetterEnd was written by paulevs and Bulldog83 and carried on by the BetterX team. The Remastered version keeps the content and the mod id, and Navrelis maintains it for 1.21.1 Fabric. Almost every change is a fix or a safety measure. There are no new blocks, items or biomes compared to the original content. The pack runs 30.5.7. These are the changes that matter to a player.

| Version | What changed |
|---|---|
| 30.4.0 | New world generation rate controls (see [Config](wiki:mod-betterend-remastered#config-and-the-value-nytheria-uses)). Terminite and Thallasium bars render the right way round. Dev items no longer appear by default. |
| 30.5.0 | Pickaxes drop cobblestone again. The End layout is stable between restarts, so the same seed gives the same End. Small islands and the Ice Starfield no longer fail to generate. The `/locate structure betterend:giant_ice_star` lockup is fixed. Elytra draw once, not twice. |
| 30.5.1 | Faster start and less memory: flower pot models are built once per pot (about 18 s and 190 MB saved in a large pack). End biome lookups run in parallel. |
| 30.5.2 | Fixes the End mountain and lake crash with chunk generation mods such as C2ME. The suite no longer causes "fluid scheduled tick access in a far chunk" warnings. |
| 30.5.3 | End city chests now carry BetterEnd's loot, and fishing in the End gives BetterEnd fish, junk and treasure. |
| 30.5.4 | No more "Tried to load invalid item" log spam from empty pedestals. |
| 30.5.5 | A big bug-fix pass. Thallasium and Terminite armor can be enchanted and trimmed. Crystalite armor gets the right values for each piece. Bonemeal works on End mosses. Mature sulphur crystals drop crystalline sulphur. Music discs show their song names. Many plants are rarer, as designed. |
| 30.5.6 | End caves and lakes generate again (a 30.5.5 bug). Crystalite armor crafted earlier is repaired when it is in your inventory. End music blends on dedicated servers. |
| 30.5.7 | Chairs, taburets, bar stools and other wood and stone set blocks are in the creative tabs again. |

:::warning Fixes apply to new chunks only
Chunks you already explored never change. If a fix alters worldgen, only newly generated parts of the End look different, and you can see a seam where old and new chunks meet.
:::

## Biomes {#biomes}

BetterEnd adds **25 biomes**: 19 on the surface and 6 inside caves. All 25 have a generation chance of 1.0 in Nytheria, so none is rarer than the mod intends.

| Biome | What it is like | Notable thing there |
|---|---|---|
| Amber Land | Amber-coloured ground | Amber ore (drops Raw Amber); End Slimes |
| Blossoming Spires | Tall spires with blossoming trees | Small ruins and a house; Silk Moths |
| Chorus Forest | Chorus trees and ruins | Fallen trees and ruins; End Slimes |
| Crystal Mountains | Tall crystal peaks | Crystal Mountain structure |
| Dragon Graveyards | Bones of old dragons | Dragon bone blocks, obsidian boulders |
| Dry Shrubland | Dry, bushy plains | Eternal portal ruins can appear |
| Dust Wastelands | Open dusty ground | End villages; Eternal portal ruins |
| Foggy Mushroomland | Giant mushrooms in fog | Library and tree house ruins; Giant Mossy Glowshroom; End lakes; Dragonflies, Cubozoa |
| Glowing Grasslands | Grass that glows | End villages |
| Ice Starfield | Floating ice | Giant Ice Stars and small ice stars |
| Lantern Woods | Woods lit by lanterns | Cabin and ruins |
| Megalake | A huge lake | End Fish, Cubozoa, Dragonflies, Menger sponges |
| Megalake Grove | The shore of a megalake | Small megalake |
| Neon Oasis | An oasis with desert lakes | Neon cactus |
| Painted Mountains | Coloured peaks | Painted Mountain structure |
| Shadow Forest | A dark forest | Shadow Walkers, ruins, a small mansion |
| Sulfur Springs | Sulphur lakes and caves | Surface vents, geysers |
| Umbra Valley | A valley of Umbralith stone | Umbralith arches |
| Umbrella Jungle | Umbrella trees and jellyshrooms | Houses, ruins and End lakes |

Six cave biomes sit under the islands: **Empty Aurora Cave**, **Empty End Cave**, **Empty Smaragdant Cave**, **Jade Cave**, **Lush Aurora Cave** and **Lush Smaragdant Cave**. The "Empty" caves are plain, and the "Lush" caves carry plants and glow.

:::note Where the biome list ends
The English language file also names Eterial Grove, Nightshade Redwoods and Old Bulbis Gardens. The jar carries no biome data for them, so this page does not count them. The 25 above all have biome files.
:::

To find a biome fast, an operator can run `/be tpnext` (see [Commands](wiki:mod-betterend-remastered#commands)). Every biome carries Thallasium ore, Ender ore and crashed End ships.

## Structures and ruins {#structures-and-ruins}

BetterEnd places **8 structures** and a lot of smaller ruins.

| Structure | Found in | Placement (in chunks) |
|---|---|---|
| Eternal Portal | 13 biomes, including Chorus Forest, Dust Wastelands, Foggy Mushroomland, Shadow Forest and the vanilla End highlands, midlands and barrens | Spacing 40, separation 12 |
| End Village | Dust Wastelands and Glowing Grasslands | Spacing 34, separation 8 |
| Giant Ice Star | Ice Starfield | Spacing 16, separation 8 |
| Giant Mossy Glowshroom | Foggy Mushroomland | Spacing 16, separation 8 |
| Mountain | Crystal Mountains | Spacing 3, separation 2 |
| Painted Mountain | Painted Mountains | Spacing 3, separation 2 |
| Megalake and small Megalake | Megalake and Megalake Grove | Spacing 4, separation 1 |

Six biomes also spawn small buildings from structure templates: Blossoming Spires, Chorus Forest, Foggy Mushroomland, Lantern Woods, Shadow Forest and Umbrella Jungle. Expect ruins, stumps, fallen trees, cabins and a few buildings such as the Foggy Mushroomland library and the Shadow Forest small mansion. The End village has 17 small house designs, an animal pen, fountains, a stable and street pieces. Features such as the crashed End ship and the End lakes are placed as worldgen features, not as structures.

Every structure rate is 1.0 in Nytheria. For [MES - Moog's End Structures](wiki:mods/mes-moog-s-end-structures) and other End structure packs, see [Structures](wiki:structures).

## Creatures {#creatures}

BetterEnd adds **6 creatures**. Each one has a spawn egg.

| Creature | Type | Where it spawns | Notes |
|---|---|---|---|
| Dragonfly | Ambient | Foggy Mushroomland, Megalake, Megalake Grove | 8 HP, flies |
| End Fish | Water ambient | Foggy Mushroomland, Megalake, Megalake Grove, Sulfur Springs | 2 HP, can be caught in a bucket and cooked |
| Cubozoa | Water ambient | Foggy Mushroomland, Megalake, Megalake Grove, Sulfur Springs | 2 HP, can be caught in a bucket |
| End Slime | Monster | Amber Land, Chorus Forest, Foggy Mushroomland, Megalake, Megalake Grove | 1 HP, 1 damage |
| Shadow Walker | Monster | Shadow Forest | 4.5 damage, 2 armor, follows from 35 blocks |
| Silk Moth | Ambient | Blossoming Spires | 2 HP, makes Silk Moth hives and nests |

The Shadow Forest also adds a rare Phantom spawn. Endermen spawn in 18 of the biomes, with a weight of 10 to 50.

## Metals, tools and armor {#metals-tools-and-armor}

BetterEnd gives the End a metal ladder: **Thallasium**, then **Terminite**, then **Aeternium**, with **Crystalite** armor on top. Everything is made by a clear chain of steps.

### Where each metal comes from {#where-each-metal-comes-from}

| Metal | How you get it |
|---|---|
| Thallasium | Mine Thallasium ore and smelt the raw ore or the ore itself. In an End Stone Smelter, two ores or raw pieces give 3 ingots |
| Terminite | Alloy an iron ingot or a Thallasium ingot with Ender Dust in an End Stone Smelter (450 ticks) |
| Aeternium | Alloy a Terminite ingot with a Netherite ingot in an End Stone Smelter (850 ticks) |
| Ender Dust | Hit an Ender Pearl or an Ender Shard with an iron or better hammer at an anvil of level 2. Ender ore drops Ender Shards |
| Crystalite | Infuse Terminite armor in the Infusion Ritual (see below) |

The **End Stone Smelter** is made like this: `T#T` over `V V` over `T#T`, where T is a Thallasium ingot, # is End stone bricks and V is any furnace. It is a furnace that also runs the alloying recipes.

### Tools {#tools}

Tools are built in steps. You forge a **head** on an anvil, then join the head to a handle with a smithing template. The template for each step is found in End city chests, End village chests and some ruins (see [Loot](wiki:mod-betterend-remastered#loot-and-where-to-find-things)).

1. Make the metal ingot.
2. Hit the ingot with a hammer at an anvil of the right level to forge a head, blade or plate.
3. Join the head and a handle at a smithing table.
  - Thallasium and Terminite heads: a Handle Attachment template and a stick.
  - Aeternium heads: a Leather Handle Attachment template and a Leather Wrapped Stick.
  - Swords: a Tool Assembly template with a blade and a sword handle.

| Metal | Anvil level | Hammer needed | Durability | Mining speed | Attack bonus | Enchantability |
|---|:---:|---|:---:|:---:|:---:|:---:|
| Thallasium | 2 | Golden, Iron or Thallasium, or better | 320 | 7.0 | 1.5 | 12 |
| Terminite | 3 | Diamond or Terminite, or better | 1,230 | 8.5 | 3.0 | 14 |
| Aeternium | 5 | Netherite or Aeternium (Diamond tier for the sword blade) | 2,196 | 10.0 | 4.5 | 18 |

For comparison, vanilla diamond has 1,561 durability, speed 8 and attack bonus 3. For Thallasium and Terminite, a pickaxe head and an axe head take 3 ingots, a hoe head takes 2, and a shovel head or sword blade takes 1. Aeternium parts take 1 ingot each.

Hammers are their own item. The Iron Smith Hammer is `I I`, `I#I`, `#` with iron ingots and a stick. The Golden and Diamond hammers use the same shape with gold ingots or diamonds. Add a Netherite Hammer Upgrade template and a Netherite ingot to turn the diamond hammer into a Netherite Smith Hammer. Thallasium, Terminite and Aeternium also make hammers.

### Armor {#armor}

| Set | Helmet | Chest | Legs | Boots | Toughness | Knockback resist. | Enchantability |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| Thallasium | 2 | 5 | 4 | 1 | 0 | 0 | 17 |
| Terminite | 3 | 7 | 6 | 3 | 1.0 | 0.05 | 26 |
| Aeternium | 4 | 9 | 7 | 4 | 3.5 | 0.2 | 40 |
| Crystalite | 3 | 8 | 6 | 3 | 1.2 | 0.1 | 30 |

- Thallasium and Terminite armor is crafted from **forged plates** (helmet `###` over `# #`, chestplate `# #`, `###`, `###`).
- Aeternium armor is Terminite armor plus an Aeternium Forged Plate at a smithing table with the Aeternium Plating template.
- Crystalite pieces carry extra bonuses: the helmet adds Blindness Resistance, the leggings add 4 max health, the boots give Swiftness I, the chestplate gives Dig Speed I, and the full set gives Regeneration I.

Thallasium and Terminite armor can be enchanted and trimmed since 30.5.5. Crystalite armor made before 30.5.5 is fixed automatically while it is in your inventory on the server.

### Elytra {#elytra}

| Item | How you get it |
|---|---|
| Armored Elytra | Smithing: an Elytra, an Aeternium Ingot and the Aeternium Upgrade template |
| Crystalite Elytra | Infuse an Elytra in the Infusion Ritual (6 armor, 25 seconds) |

Both fly like a vanilla elytra and wear a chestplate slot. The advancement "Airshow" asks you to own every elytra variant. With [Elytra Slot](wiki:mods/elytra-slot) or [Accessorify](wiki:mods/accessorify) installed, BetterEnd lets those mods draw and fly elytras in their own slot, so you do not see two.

## Rituals {#rituals}

### The Infusion Ritual {#the-infusion-ritual}

The Infusion Ritual makes the End's special items. It needs an **Infusion Pedestal** and 8 more pedestals of any kind.

1. Craft an Infusion Pedestal: an Eye of Ender on top, an Ender Pearl on each side, and obsidian below (`Y`, `O#O`, `#`).
2. Place it in the middle. Place 8 other pedestals around it, one in each compass direction and corner.
3. Put the catalyst items on the outer pedestals as the recipe shows.
4. Put the item to infuse on the middle pedestal last, or right-click the Infusion Pedestal. The ritual starts.
5. Wait. It finishes by itself. Then take the result.

The recipes are in EMI. The time is counted in ticks, with 20 ticks to a second, so 300 ticks is 15 seconds.

| Result | Input | Catalysts | Time |
|---|---|---|:---:|
| Crystalite Helmet | Terminite Helmet | Amber Gem north, Aurora Crystal Shards east and west | 150 |
| Crystalite Chestplate | Terminite Chestplate | Amber Gem north, Shards at the four corners | 300 |
| Crystalite Leggings | Terminite Leggings | Amber Gem north, Shards east, south and west | 225 |
| Crystalite Boots | Terminite Boots | Amber Gem north, Shards east and west | 150 |
| Crystalite Elytra | Elytra | Amber Gem north, Shards at the four corners, Enchanted Membrane east, south and west | 500 |
| Enchanted Membrane | Phantom Membrane | Shards on all four sides | 75 |
| Enchanted Petal | Hydralux Petal | Shards on all four sides | 75 |
| Eternal Crystal | End Crystal | Shards on four sides, Ender Shards at the four corners | 250 |
| Runed Flavolite | Polished Flavolite | Shards on all four sides | 100 |

Infusion also makes **37 enchanted books**. Most use an Enchanted Petal and four Lapis Lazuli. Mending takes 375 ticks with two Experience Bottles and an Anvil. Sharpness takes 300 ticks with a Netherite Scrap. Unbreaking takes 300 ticks with three Diamonds.

### The Eternal Portal {#the-eternal-portal}

Eternal portals are the way home from the outer End. They are ruins with a frame of **Runed Flavolite** and six pedestals around it.

1. Find a ruin. `/be locate_portal` (operators) shows the nearest one.
2. If the frame is broken, rebuild it with Runed Flavolite from the Infusion Ritual.
3. Infuse **6 Eternal Crystals**.
4. Put one Eternal Crystal on each of the 6 pedestals. The portal opens when the last one is placed.

In Nytheria the portal leads to the Overworld, and its colour is white (the pack's `portals.json`). The quests "The Portal That Waits" and "Eternal Light" use it. The advancements "On Eternal Paths", "Eternal Light" and "Eternal Ways" follow the same steps.

## Plants, wood and building blocks {#plants-wood-and-building-blocks}

The jar has **689 block state files** and **834 recipes**, and the creative tabs list **795 items** across three tabs: BetterEnd: Blocks, BetterEnd: Items and BetterEnd: Nature. The most important groups:

- **At least 10 wood sets:** Dragon Tree, End Lotus, Helix Tree, Jellyshroom, Lacugrove, Lucernia, Mossy Glowshroom, Pythadendron, Tenanea and Umbrella Tree. Wood sets include planks, stairs, slabs, chairs, taburets, bar stools, signs and hanging signs.
- **Stones:** Flavolite, Azure Jadestone, Sandy Jadestone, Virid Jadestone, Sulphuric Rock, Umbralith, Violecite and cracked and weathered End stone bricks, with slabs, stairs and stonecutter recipes. Seven of them (Azure, Sandy and Virid Jadestone, Flavolite, Sulphuric Rock, Umbralith and Violecite) also make their own furnace.
- **Plants and foods:** Bolux Mushroom, Chorus Mushroom, Shadow Berry, Blossom Berry, Hydralux, Charnia, Neon Cactus, Lumecorn, Umbrella Cluster Juice, End Fish and more. Cooked foods smelt in a furnace, a smoker or a campfire.
- **Enchantment:** **End Veil** lets you look at Endermen without angering them. There is also an End Veil effect.
- **Music:** four discs by Firel: Endseeker, Eo Dracona, Grasping at Stars and Strange and Alien.
- **Advancements:** 29 in the BetterEnd tab, starting with "Face the Void".

:::note The guide book needs Patchouli
BetterEnd has a guide item called "The End for Dummies". It only registers when Patchouli is installed, and Nytheria does not ship Patchouli. Use [EMI Remastered](wiki:mods/emi-remastered) for recipes instead.
:::

## Loot and where to find things {#loot-and-where-to-find-things}

- **End city chests** carry BetterEnd's loot since 30.5.3: a chance of a ghast tear, up to three BetterEnd music discs and the smithing templates (Netherite, Thallasium, Terminite and Aeternium upgrades, Handle Attachment, Leather Handle Attachment and Tool Assembly).
- **End village chests** carry Leather Wrapped Sticks, Ender Pearls, Shadow Berry, Blossom Berry Jelly, Thallasium shovel heads, an Ender Chest and the Plating template. Bonus chests can hold Aeternium ingots, Eternal Crystals, Shulker Shells, and sometimes an Elytra with fireworks.
- **Ruin chests** in the six ruin biomes carry music discs, Thallasium and Terminite, Aurora Crystal, Ender Shards, Runed Flavolite, Aeternium ingots, Amber Gems, End Crystals, ghast tears, and a biome-themed set of planks, saplings and seeds.
- **End fishing** gives End Fish, and treasure includes Terminite sword blades, Terminite plates and a Menger Sponge. Fishing elsewhere is vanilla.
- [Lootr Remastered](wiki:mods/lootr-remastered) turns loot chests into per-player chests. Since 30.5.0, crashed End ship loot is no longer lost when nearby blocks erode, including with loot-management mods.

## Config and the value Nytheria uses {#config-and-the-value-nytheria-uses}

Files are in `config/betterend/`. Edit them while the game is closed, or use the in-game config screen with [Mod Menu](wiki:mods/mod-menu).

| File and key | Default | Nytheria | What it does |
|---|:---:|:---:|---|
| `client.json` `rendering.custom_sky` | `true` | `true` | Draws the BetterEnd nebula and stars in the End |
| `client.json` `rendering.sulfur_water_color` | `true` | `true` | Tints Sulfur Springs water |
| `client.json` `rendering.blend_biome_music` | `true` | `true` | Blends music between biomes |
| `generator.json` `structure.generate_central_island` | `true` | `true` | Keeps the central island |
| `generator.json` `structure.generate_obsidian_platform` | `true` | `true` | Keeps the obsidian platform |
| `generator.json` `structure.has_portal` | `true` | `true` | Builds the exit portal |
| `generator.json` `structure.replace_portal` | `true` | **`false`** | Use the BetterEnd-style portal. The pack keeps the vanilla one |
| `generator.json` `structure.has_pillars` | `true` | `true` | Builds the obsidian pillars |
| `generator.json` `structure.replace_pillars` | `true` | **`false`** | Use BetterEnd-style pillars. The pack keeps the vanilla ones |
| `generator.json` `structure.biome_size_caves` | `32` | `32` | Size of cave biomes (1 to 8192) |
| `generator.json` `structure.end_city_fail_chance` | `5` | `5` | End City Fail Chance (1 to 50) |
| `generator.json` `generator.use_new_generator` | `true` | `true` | Uses the BetterEnd terrain generator |
| `generator.json` `generator.layers` (big, medium, small) | 300/200, 150/100, 60/50 | same | Distance and scale of the three island layers; coverage 0.5 each |
| `generator.json` `entity.has_dragon_fights` | `true` | `true` | Keeps the dragon fight |
| `generator.json` `entity.spawn.has_spawn` | `false` | `false` | Override the default spawn with a fixed point (20, 65, 0) |
| `generator.json` `cosmetic.change_chorus_plant` | `true` | `true` | Change Chorus Plant |
| `main.json` `debug.enable_dev_items` | `false` | `false` | Shows developer items. Leave it off |
| `worldgen_rates.json` | 1.0 each | 1.0 each | 25 biomes, 6 structures, 140 features and 44 mob spawns. 0 turns one off, 0.5 is half, 2 is double |

Rate changes only affect chunks that are generated afterwards. Delete `worldgen_rates.json` to reset it. A portal list is in `portals.json`, which holds one entry: the Overworld with the Eternal Crystal.

## Commands {#commands}

All BetterEnd commands need permission level 4 (the server owner).

| Command | What it does |
|---|---|
| `/be tpnext` | Teleports you to the next biome it finds |
| `/be locate_portal` | Finds the nearest eternal portal ruin |
| `/be locate_portal_frame` | Finds the nearest portal frame |

You can also use vanilla `/locate structure betterend:eternal_portal` and the other structure ids.

## Compatibility and performance {#compatibility-and-performance}

- **Needs** [BCLib: Remastered](wiki:mods/bclib-remastered) and [WorldWeaver: Remastered](wiki:mods/worldweaver-remastered) at 30.5.7 or newer. Old versions of either make BetterEnd refuse to load.
- **Chunk generation mods.** [C2ME](wiki:mods/concurrent-chunk-management-engine) is in the pack. Since 30.5.2 the End mountain and lake crash is fixed, and several worldgen threads no longer share state.
- **Elytra mods.** [Trinkets (Fabric)](wiki:mods/trinkets-fabric), [Elytra Slot](wiki:mods/elytra-slot) and [Accessorify](wiki:mods/accessorify) work with it. Nytheria has all three, and the doubled elytra bug was fixed in 30.5.5.
- **Recipe unifiers.** [Almost Unified](wiki:mods/almost-unified) no longer treats Thallasium as iron, since 30.5.5.
- **Sky.** `custom_sky` switches the BetterEnd nebula and stars off. The vanilla End sky shows then (fixed in 30.5.5). For shader packs see [Performance & Shaders](wiki:performance-and-shaders).
- **Size.** The jar is about 93 MB, with 1,445 textures and 2,354 models.

## Credit {#credit}

BetterEnd Remastered stands on the work of the people who made BetterEnd:

- **paulevs** and **Bulldog83**: code and art.
- **Edos**: building.
- **Yuki** and **Seaward**: art.
- **Firel**: the music discs.
- The **BetterX team**: the BCLib, WorldWeaver and WunderLib libraries it runs on.

Remastered by **Navrelis**. The code is under the MIT licence, and some assets are under CC BY-NC-SA 4.0. See [Credits](wiki:credits) for the full list.

## FAQ {#faq}

### Why did my End look different after I updated? {#why-did-my-end-look-different-after-i-updated}

Fixes affect new chunks only, so the End you already explored stays as it was. New areas get the new generation.

### Can I turn off one biome or one structure? {#can-i-turn-off-one-biome-or-one-structure}

Yes. Set its value in `config/betterend/worldgen_rates.json` to `0`. It only applies to chunks that are not generated yet.

### How do I get to the outer End and back? {#how-do-i-get-to-the-outer-end-and-back}

Use the stronghold portal and the 12 End Remastered eyes to enter. To return from the outer End, find an eternal portal ruin and light it with six Eternal Crystals. See [The End](wiki:dimension-the-end).

### Why can I not craft the Crystalite armor? {#why-can-i-not-craft-the-crystalite-armor}

You do not craft it. You infuse Terminite armor in the Infusion Ritual. You need Aurora Crystal Shards and Amber Gems.

### Is there a guide book? {#is-there-a-guide-book}

There is one, called "The End for Dummies", but it needs Patchouli. Nytheria does not include Patchouli, so use EMI.

### Does BetterEnd change the dragon? {#does-betterend-change-the-dragon}

No. The dragon fight stays on, and the pack tunes it elsewhere. See [The End Portal & the Ender Dragon](wiki:ender-dragon).

### Where do I report problems? {#where-do-i-report-problems}

Ask in the Nytheria Discord at [Discord](https://discord.gg/kSp9d7YS2a).
