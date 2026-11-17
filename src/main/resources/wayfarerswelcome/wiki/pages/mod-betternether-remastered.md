---
title: BetterNether Remastered
slug: mod-betternether-remastered
section: Mods
summary: The mod that rebuilds the Nether. 22 biomes, 10 structures, 6 creatures, 9 wood types, Cincinnasite and ruby gear, with every setting and the value Nytheria uses.
---
BetterNether Remastered turns the Nether from one big cave into a place with forests, swamps, deserts, ruined cities and a full toolset of its own. It adds 22 biomes, 6 creatures, 9 kinds of wood, two ores that start new gear ladders (Cincinnasite and Nether Ruby), and gear from three new material tiers. Navrelis remastered it for Minecraft 1.21.1 Fabric. This is the long guide. The short entry is on the [mod list](wiki:mods/betternether-remastered), and the dimension is on [The Nether](wiki:dimension-nether).

:::note Quick facts
|  |  |
|---|---|
| Mod id | `betternether` |
| Version in Nytheria | 30.5.7 |
| Needs | [BCLib: Remastered](wiki:mods/bclib-remastered) and [WorldWeaver: Remastered](wiki:mods/worldweaver-remastered), both 30.5.7 or newer |
| Side | Both. Put it on the server and on every client |
| Remastered by | Navrelis |
| Original authors | paulevs (code and art), Bulldog83 (code) |
| Used by | The Nether (new worlds use the BetterX world type for it) |
:::

## What it is, and why Nytheria has it {#what-it-is-and-why-nytheria-has-it}

The Nether is where the pack's second chapter takes place, and it needs more than vanilla's five biomes. BetterNether gives it terrain and plants with a real identity, ores for a new gear ladder, and cities to explore. It sits next to [Incendium](wiki:mods/incendium) and [Eternal Nether](wiki:mods/eternal-nether). Together the Nether has 35 biomes: 5 from vanilla, 22 from BetterNether and 8 from Incendium. See [World Generation](wiki:world-generation) for the totals.

## What the Remastered version changes {#what-the-remastered-version-changes}

The original was written by paulevs and Bulldog83. The Remastered version keeps the content and the mod id, and Navrelis maintains it for 1.21.1 Fabric. Nytheria runs 30.5.7. These are the changes that matter to a player. There are no new blocks, items or biomes compared with the original content.

| Version | What changed |
|---|---|
| 30.4.0 | New world generation rate controls (see [Config](wiki:mod-betternether-remastered#config-and-the-value-nytheria-uses)). `/bn place structure` really places the structure. The Nether city "destruction" piece works. Dev items no longer appear by default. |
| 30.5.0 | Fixes a world-load crash seen next to Charms. Nagas count as Nether mobs. The statue respawner has the right hitbox. Caves, paths and terrain smoothing generate properly again. |
| 30.5.2 | Cities are laid out one at a time, so parallel chunk generation (C2ME) cannot mix them up. Cincinnasite ingots are no longer in `c:ingots/iron`. See the warning below. |
| 30.5.5 | A big bug-fix pass. Stray netherite, amethyst and copper blocks are gone from structures. Stalactites survive generation. The pig statue respawn works. The Cincinnasite anvil no longer vanishes. Plants no longer share block settings. Flying pigs eat one item at a time. |
| 30.5.6 | Willow vines are 1 to 4 blocks long. City palette lights are fixed. Blue obsidian counts as a portal frame again and BetterNether obsidian is immovable by pistons. |
| 30.5.7 | Wood set blocks such as chairs, taburets and bar stools are in the creative tabs again. All 603 items are listed. |

:::warning Cincinnasite is not iron
Since 30.5.2, Cincinnasite ingots can no longer stand in for iron ingots in recipes that accept the tag `#c:ingots/iron`. That affects BetterNether's own bucket, hopper, piston, cauldron, shield, minecart, rail, compass, smithing table and stonecutter recipes. Use iron ingots for those. The change keeps recipe unifiers such as [Almost Unified](wiki:mods/almost-unified) from turning Cincinnasite gear into iron gear.
:::

:::warning Fixes apply to new chunks only
Chunks you already explored never change. Old structures keep any stray blocks until the area is regenerated.
:::

## Biomes {#biomes}

BetterNether adds **22 biomes**. All 22 have a generation chance of 1.0 in Nytheria. They fall into four groups.

| Group | Biomes |
|---|---|
| Forests (10) | Crimson Glowing Woods, Crimson Pinewood, Wart Forest, Wart Forest Edge, Nether Mushroom Forest, Nether Mushroom Forest Edge, Old Fungiwoods, Old Warped Woods, Upside Down Forest, Dead Upside Down Forest |
| Swamps and water (4) | Nether Swampland, Nether Swampland Terraces, Old Swampland, Flooded Deltas |
| Open land (5) | Nether Grasslands, Poor Nether Grasslands, Gravel Desert, Magma Land, Soul Plain |
| Special (3) | Nether Jungle, Bone Reef, Sulfuric Bone Reef |

Some creatures and structures belong to only a few biomes:

- **Flying Pigs** live in Crimson Glowing Woods, Crimson Pinewood, Wart Forest and Wart Forest Edge. Hoglins also spawn in the two crimson forests.
- **Jungle Skeletons** live in the Nether Jungle only, and so do the Jungle Temples.
- **Nagas** spawn in 18 of the 22 biomes and most often in the Gravel Desert.
- **Fireflies, Hydrogen Jellyfish and Skulls** can spawn in all 22 biomes.
- **Striders** spawn in 21 biomes, and the swamps have extra Magma Cubes.

An operator can run `/bn tpnext` to jump to the next biome (see [Commands](wiki:mod-betternether-remastered#commands)).

## Structures {#structures}

BetterNether places **10 structures**. Spacing and separation are in chunks.

| Structure | Where | Spacing, separation |
|---|---|:---:|
| Nether City | 20 biomes: 19 BetterNether biomes and vanilla Nether Wastes | 64, 32 |
| Ghast Hive | 19 biomes | 80, 32 |
| Gardens | 19 biomes | 50, 16 |
| Altars | 19 biomes | 40, 16 |
| Portals | 19 biomes | 40, 15 |
| Spawn Altar Ladder | 19 biomes | 40, 20 |
| Respawn Points | 19 biomes | 32, 24 |
| Pyramid | 19 biomes | 32, 8 |
| Jungle Temples | Nether Jungle | 32, 8 |
| Pillars | 19 biomes | 20, 8 |

The Pyramid and the Jungle Temples share one placement. Every structure rate is 1.0 in Nytheria. Structures from [Incendium](wiki:mods/incendium), [MNS - Moog's Nether Structures](wiki:mods/mns-moog-s-nether-structures) and other mods sit on top of these. See [Structures](wiki:structures) and [The Nether](wiki:dimension-nether).

### Nether Cities {#nether-cities}

Nether Cities are the big find. They are long abandoned and hold chests with ruby, Cincinnasite, obsidian variants and smithing templates. The chests use the loot tables `city`, `city_common`, `city_surprise`, `library` and `wither_tower`.

| Chest | Notable loot |
|---|---|
| City | Obsidian and weeping and crying variants, Cincinnasite ingots or Nether Rubies, Bowl, Cincinnasite-Diamond or Netherite upgrade templates |
| Library | Enchanted Fireruby, Nether Ruby, netherite and diamond pickaxes, 2 or 3 of the four upgrade templates, lapis blocks, books, and sometimes a Nether Brewing Stand or a lectern |
| Wither tower | Diamonds, Nether Rubies, Netherite Scrap, ruby and Cincinnasite armor and tools, Fireruby templates |
| Wither tower bonus | Fireruby sword and armor, Nether Ruby armor, gold and netherite blocks, sculk catalysts |
| Ghast Hive | Diamonds, skulls, ghast tears, golden apples, black apples |

The config key `world.city_in_overworld` is `false` in Nytheria, so Nether Cities stay in the Nether.

## Creatures {#creatures}

BetterNether adds **6 creatures**, each with a spawn egg.

| Creature | HP | Spawns in | Notes |
|---|:---:|---|---|
| Naga | 10 | 18 biomes | Ranged attacker (3 damage, 2 armor). Loot includes coal, bones and a wither skull |
| Skull | 4 | All 22 | A flying skull (1 damage). Loot includes coal, bones and a wither skull |
| Firefly | 1 | All 22 | Drops glowstone dust. A group of 1 to 3, a bit more common in Nether Grasslands |
| Flying Pig | 6 | Crimson Glowing Woods, Crimson Pinewood, Wart Forest, Wart Forest Edge | Drops porkchop. Eats one item at a time from a stack and settles on roosts |
| Hydrogen Jellyfish | 0.5 | All 22 | A floating jellyfish in groups of 2 to 6 |
| Jungle Skeleton | like a skeleton | Nether Jungle | Drops arrows and bones |

## Materials, tools and armor {#materials-tools-and-armor}

BetterNether adds two ores and three gear tiers. Everything uses the Nether Reed stem as the handle.

### Where each material comes from {#where-each-material-comes-from}

| Material | How you get it |
|---|---|
| Cincinnasite | Mine Cincinnasite ore (it drops Cincinnasite) and smelt or blast it into an ingot. Four ingots make 1 Forged Cincinnasite block, and 1 forged block makes 4 ingots again |
| Nether Ruby | Mine Nether Ruby ore. It generates in four variants, including a large and a rare one and one in soul sand |
| Fireruby | Smith Nether Ruby gear with a Fireruby Upgrade template and a Sculk Catalyst |
| Nether Lapis and Nether Redstone | Two more ores that generate in the Nether |

### Tools {#tools}

All three sets have the usual pickaxe, axe, shovel, hoe and sword. Cincinnasite also has shears.

| Material | Mining tier | Durability | Mining speed | Attack bonus | Enchantability |
|---|:---:|:---:|:---:|:---:|:---:|
| Cincinnasite | 2 | 512 | 6.2 | 2.5 | 16 |
| Cincinnasite-Diamond | 3 | 2,061 | 8.2 | 3.7 | 14 |
| Nether Ruby | 3 | 2,561 | 7.1 | 3.1 | 18 |
| Fireruby | 4 | 2,861 | 10.4 | 6.0 | 32 |

For comparison, vanilla iron has 250 durability, diamond has 1,561 and netherite has 2,031.

### Armor {#armor}

| Set | Helmet | Chest | Legs | Boots | Toughness | Knockback resist. | Enchantability |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|
| Cincinnasite | 3 | 6 | 5 | 3 | 1.0 | 0.05 | 20 |
| Nether Ruby | 3 | 7 | 5 | 3 | 1.4 | 0.2 | 25 |
| Fireruby | 3 | 8 | 6 | 3 | 2.6 | 0.3 | 30 |

Piglins treat BetterNether armor like gold and do not attack you while you wear it (`piglin.ignore_nether_armor`). Piglins can also wear and drop it (`piglin.wear_nether_armor`). Both are on. Config `thin_armor` uses a thinner armor model.

### Key recipes {#key-recipes}

| Item | Recipe |
|---|---|
| Cincinnasite Pickaxe | `###`, `I`, `I` with Cincinnasite ingots and Nether Reed stems |
| Cincinnasite Sword | `#`, `#`, `I` |
| Cincinnasite Helmet, Chestplate, Leggings, Boots | The vanilla shapes, with Cincinnasite ingots |
| Nether Ruby tools and armor | The same shapes with Nether Rubies |
| Cincinnasite-Diamond tool | Smithing: Cincinnasite-Diamond Upgrade template, a Cincinnasite tool, a Diamond |
| Fireruby tool or armor | Smithing: Fireruby Upgrade template, the Nether Ruby piece, a Sculk Catalyst |
| Netherite Fire Bowl | Smithing: Bowl Upgrade template, a Cincinnasite Fire Bowl, a Netherite Ingot |
| Cincinnasite Forge | `B#B`, `# #`, `B#B` with Nether Bricks (B) and Forged Cincinnasite (#) |
| Nether Brewing Stand | `I`, `S`, `###` with a Cincinnasite ingot, a Blaze Rod and Nether Bricks |
| Chest of Drawers | `C#C`, `# #`, `C#C` with Forged Cincinnasite (C) and Nether Reed planks (#) |
| Copies of a template | The template in the middle, a Cincinnasite block or Nether Ruby below it, and diamonds around (`#S#`, `#C#`, `###`) give 2 templates |

The jar's Hammers and Excavators (Cincinnasite, Cincinnasite-Diamond and Nether Ruby) have recipes only inside optional extension packs for Vanilla Hammers and Vanilla Excavators. Nytheria does not include those mods, so do not look for a recipe for them.

### Useful blocks and machines {#useful-blocks-and-machines}

- **Cincinnasite Forge.** A furnace that cooks twice as fast. Fuel burns half as long, so the forge uses the same fuel per item but finishes sooner. It also triggers the advancement "Forgified".
- **Nether Brewing Stand.** A brewing stand made with Nether Bricks and a Cincinnasite ingot. Soul Embers from Biome Makeover fuel it like Blaze Powder.
- **Chest of Drawers.** A storage block that opens and closes with a sound.
- **Respawner Statue.** Click it holding Glowstone to set your spawn there. If you die, you come back beside the statue. Click it without the item and it tells you what it needs.
- **Obsidian family.** Blue Obsidian forms where lava turns to obsidian above Soul Sand. Weeping and Crying variants, tiles, bricks and glass come from it. BetterNether obsidian is immovable by pistons, and blue and other variants count as Nether portal frames.
- **Fire bowls.** Cincinnasite and brick fire bowls, with soul versions.
- **Foods and medicine.** Wart Soup, Mushroom Stew and Bowl with Black Apple (in Stalagnate bowls), Cooked Hook Mushroom, Agave Medicine and Herbal Medicine.

### Enchantments {#enchantments}

| Enchantment | Effect |
|---|---|
| Obsidian Breaker | Increases the breaking speed of obsidian |
| Rubys' Fire | Auto-smelts ores (pickaxe). Adds Flame and Knockback (armor and sword) |

## Wood and building {#wood-and-building}

The jar has **584 block state files**, **640 recipes** and **603 items** across three creative tabs: BetterNether: Blocks, BetterNether: Items and BetterNether: Nature.

- **9 wood types:** Anchor Tree, Mushroom Fir, Nether Mushroom, Nether Reed, Nether Sakura, Rubeus, Stalagnate, Wart and Willow. They have planks, stairs, slabs, doors, fences, chests, barrels, bookshelves, crafting tables, chairs, taburets, bar stools, signs, hanging signs and boats with chest versions. The advancement "Into the Woods" asks you to gather them all.
- **Stone and decoration sets:** quartz (68 block names), bone, basalt, blackstone and roof pieces.
- **Plants:** Nether Cactus, Eye Vine, Lumabus Vine, Golden Vine, Willow, Soul Lily, Black Apple, Agave, Egg Plant, jellyfish mushrooms and more.
- **Crimson and warped boats** are added for the vanilla wood types too.
- **Advancements:** 20 in the BetterNether tab, starting with "Time for a Sweat".

Cincinnasite also makes bars, chains, lanterns, bricks, pillars, frames, plates, pedestals and an anvil.

:::note The guide book needs Patchouli
BetterNether carries a Patchouli book, but Nytheria does not ship Patchouli. Use [EMI Remastered](wiki:mods/emi-remastered) for recipes. BetterNether adds a `betternether:forge` category to EMI.
:::

## Config and the value Nytheria uses {#config-and-the-value-nytheria-uses}

Files are in `config/betternether/`. Edit them while the game is closed, or use the in-game screen with [Mod Menu](wiki:mods/mod-menu). Nytheria uses the defaults everywhere.

| File and key | Default | Nytheria | What it does |
|---|:---:|:---:|---|
| `client.json` `performance.lavafall_particles` | `true` | `true` | Particles for lavafalls |
| `client.json` `performance.weeping_obsidian_particles` | `true` | `true` | Particles for weeping obsidian |
| `client.json` `cosmetic.fog_density` | `0.75` | `0.75` | Nether fog density (0 to 1) |
| `client.json` `cosmetic.thin_armor` | `true` | `true` | Thin armor model |
| `client.json` `rendering.blend_biome_music` | `true` | `true` | Blends music between biomes |
| `default_game_rules.json` `egg_plant.mob_damage` | `true` | `true` | Egg Plants hurt mobs |
| `default_game_rules.json` `egg_plant.player_damage` | `true` | `true` | Egg Plants hurt players |
| `default_game_rules.json` `piglin.ignore_nether_armor` | `true` | `true` | Piglins ignore Nether armor |
| `default_game_rules.json` `piglin.wear_nether_armor` | `true` | `true` | Piglins may wear and drop Nether armor |
| `world.json` `structure.city_in_overworld` | `false` | `false` | Spawn Nether Cities in the Overworld |
| `main.json` `debug.enable_dev_items` | `false` | `false` | Developer items. Leave it off |
| `worldgen_rates.json` | 1.0 each | 1.0 each | 22 biomes, 9 structure sets, 113 features and 378 mob spawns. 0 turns one off, 0.5 is half, 2 is double |

Rate changes only affect chunks that are generated afterwards. Delete `worldgen_rates.json` to reset it.

## Commands {#commands}

All BetterNether commands need permission level 4 (the server owner).

| Command | What it does |
|---|---|
| `/bn tpnext` | Teleports you to the next biome it finds. It says so if none is found |
| `/bn place structure <structure>` | Places a structure (or a structure tag) at your position |
| `/bn find_surface`, `/bn test_place`, `/bn place_all`, `/bn place_matching <type>` | Developer helpers for testing blocks and structures |

Vanilla `/locate structure betternether:nether_city` also works.

## Compatibility and performance {#compatibility-and-performance}

- **Needs** [BCLib: Remastered](wiki:mods/bclib-remastered) and [WorldWeaver: Remastered](wiki:mods/worldweaver-remastered) at 30.5.7 or newer.
- **Chunk generation mods.** [C2ME](wiki:mods/concurrent-chunk-management-engine) is in the pack. Since 30.5.2 the Nether city generator, its palette and the caves no longer share state between worker threads.
- **Recipe unifiers.** [Almost Unified](wiki:mods/almost-unified) no longer rewrites Cincinnasite gear, since 30.5.2.
- **Other Nether mods.** Incendium and Eternal Nether add their own biomes and structures. They use the BetterNether biome source through the `minecraft:is_nether` tag. See [The Nether](wiki:dimension-nether).
- **Size.** The jar is about 23 MB, with 936 textures and 1,882 models.

## Credit {#credit}

BetterNether Remastered stands on the work of **paulevs** (code and art) and **Bulldog83** (code), who made BetterNether, and on the **BetterX team**, whose libraries it runs on. Remastered by **Navrelis**. The code is under the MIT licence, and some assets are under CC BY-NC-SA 4.0. See [Credits](wiki:credits).

## FAQ {#faq}

### How do I get Cincinnasite and rubies? {#how-do-i-get-cincinnasite-and-rubies}

Mine Cincinnasite ore and Nether Ruby ore in the Nether, and open the chests in Nether Cities.

### Why do my Cincinnasite ingots no longer work in iron recipes? {#why-do-my-cincinnasite-ingots-no-longer-work-in-iron-recipes}

That is on purpose since 30.5.2. Use iron ingots in those recipes.

### Can I get the Fireruby upgrade? {#can-i-get-the-fireruby-upgrade}

Yes. Fireruby templates come from Nether City chests, especially the wither tower. Smith Nether Ruby gear with a template and a Sculk Catalyst.

### Are hammers and excavators craftable? {#are-hammers-and-excavators-craftable}

Not in Nytheria. Their recipes need the Vanilla Hammers or Vanilla Excavators mods, which the pack does not include.

### Do piglins attack me in Nether armor? {#do-piglins-attack-me-in-nether-armor}

No, not while you wear BetterNether armor, because `piglin.ignore_nether_armor` is on.

### Where do I report problems? {#where-do-i-report-problems}

Ask in the Nytheria Discord at [Discord](https://discord.gg/kSp9d7YS2a).
