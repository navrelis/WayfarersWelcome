---
title: Astral Dimension & Setback
slug: dimension-astral-and-setback
section: World
summary: Two dimensions from one mod, run through Wayfarer's Compat, each with its own portal frame and key item: 18 biomes, 35 structures, 82 mob types and six bosses with a boss bar.
---
The Astral Dimension and Setback are two dimensions from the Astral Dimension mod, which the pack runs on Fabric through Wayfarer's Compat. They count as two of the pack's 9 dimensions but as one realm, and the quest book has a group for them. This page covers both and belongs to the [Dimensions](wiki:dimensions) overview. For the long road to the mod's best sword, see [How to Get the Astral Sword](wiki:astral-sword).

[Astral Dimension](wiki:mods/astral-dimension) 3.0 was made by Mr.Sculk for NeoForge. It runs on Fabric through [Wayfarer's Compat](wiki:mods/wayfarer-s-compat), Navrelis's compatibility layer based on Kilt. Wayfarer's Compat is experimental by its own README, and the first start remaps the NeoForge jars once, which adds up to about half a minute. The mod's NeoForge biome modifiers are applied, so its ores, plants and mob spawns generate as the mod intends.

:::note Support for mods that run through Wayfarer's Compat
The authors of mods that run through Wayfarer's Compat do not support them on Fabric. Report problems to the [Nytheria Discord](https://discord.gg/kSp9d7YS2a) first, not to the Astral Dimension author.
:::

## How the two dimensions fit together {#how-the-two-dimensions-fit-together}

Most of the mod's road runs in this order: the Astral Dimension first, then the Setback, then back and forth between the two. The Void Titan in the Astral Dimension drops the Gloomy Obsidian for the Setback portal. The Setback holds the Tower of Malice, the Lucid materials and the last two bosses.

Both portals always lead back to the **Overworld**, never from one dimension straight into the other.

## Astral Dimension {#astral-dimension}

### Quick facts {#quick-facts}

| Fact | Value |
|---|---|
| Dimension id | `astral_dimension:astral_dimension` |
| Added by | Astral Dimension 3.0, through Wayfarer's Compat |
| How to get in | Build a Glowing Obsidian frame and light it with Glint and Steel |
| Frame block | Glowing Obsidian |
| Activation | Glint and Steel (right-click the frame) |
| Way back | The portal leads back to the Overworld |
| Beds work | No |
| Respawn anchors work | Yes |
| Fixed time | None |
| Height (min Y / height) | -64 / 384 |
| Biomes | 10 |
| Quest chapters | *The Glowing Door* and *Titans and the Void* (Astral) |

:::tip Anchors work here, beds do not
The Astral Dimension is one of three dimensions where respawn anchors work, with the Nether and Eternal Starlight. Beds do not work. Carry an anchor if you plan a long trip.
:::

### Getting there {#getting-there}

The portal is a frame of Glowing Obsidian, from 2 to 21 blocks wide and 3 to 21 blocks tall inside. The smallest frame takes 10 blocks, as corners are not needed. You light it by right-clicking the inside face of the frame with Glint and Steel, which has 64 uses. Both items are crafted:

- **Glowing Obsidian:** four glowstone dust in a plus shape around one obsidian. It makes one block.
- **Glint and Steel:** one glowstone dust and one iron ingot, shapeless.

### Biomes {#biomes}

The ten biomes are the Amethyst Meadow, Astral Badlands, Dead Coral Reef, Electric Swamp, Faded Electric Swamp, Fiery Birch Forest, Fiery Forest, Lunar Spikes, Pyrite Lunar Fields and Sludgy Wasteland. The quest book calls the Lunar Spikes the "Lunar Canyon", after the biome's id.

### Ores and materials {#ores-and-materials}

| Ore or block | Where | Drops |
|---|---|---|
| Void Ore | Every Astral biome, Y -40 to -12, 5 tries per chunk, veins up to 9 | 1 to 4 Void Gems, more with Fortune |
| Postrum | Underground in seven biomes | Right-click with a Void Eater: Ectoplasm 70 % of the time |
| Corrupted Astral Stone | Large underground patches in every Astral biome, Y -43 to -10 | Itself with Silk Touch, Astral Stone without. A Void Eater cures it |
| Void Mycelium | Large underground patches in every Astral biome, Y -42 to -12 | Itself |
| Burning Orb | Huge fiery mushrooms in the Fiery Forest and Fiery Birch Forest | 1 to 7 Burning Shards without Silk Touch |

The mod's ores also include astral coal, astral gold, astranite and harsh diamond. Wild waystones do not generate here.

### Structures {#structures}

The Astral Dimension holds 26 of the mod's 35 structures. The ones that matter most:

| Structure | Biomes | Why you go there |
|---|---|---|
| Void Egg | Astral Badlands, Amethyst Meadow, Lunar Spikes | Its Void Portal block is where you summon the Void Titan |
| Amethyst Sanctuary (Hallways, Library) | Amethyst Meadow; Dead Coral Reef and Lunar Spikes | Postrum Cells, which release mob waves and then the Jailor |
| Tormented Mansion | Sludgy Wasteland | The Locked Visage, which becomes the Void Visage |
| Faded Fortress | Faded Electric Swamp | Nantas and Slurkers for the Setback key |
| Astral Hotel | Pyrite Lunar Fields | Helioos, the mod's guide, who explains items for Astral Eyes |
| Faded Temple | Faded Electric Swamp | Outer Debris Blocks and Void Magma Blocks |
| Pyrite Crypt | Astral Badlands, Sludgy Wasteland, Pyrite Lunar Fields, Dead Coral Reef | Keepers |
| Astral Marble Dungeon, Oog Dungeon | Every Astral biome | Astral Eyes in marble dungeons, Bouncy Boots in Oog Dungeons |

The others are arboretums (fiery, puffball, soggy, wisteria), five Faded Fossils, six Lunar Base Ruins and the Electric Swamp Hut. One more structure, the Ambushed Gateway, generates in the Overworld, in plains, forests, savannas, swamps and the cherry grove.

### Advancements {#advancements}

The mod ships 38 advancements, including `astral` for entering the dimension and `hero_of_the_astral`.

## Setback {#setback}

![A pink sky over a purple and red landscape of coral-like trees, with mushroom-shaped trees and floating platforms on the horizon](img/shots/dim_setback_pink_wastes.png =640x360 "Setback: a pink sky over purple ground and red coral trees.")

### Quick facts {#quick-facts-2}

| Fact | Value |
|---|---|
| Dimension id | `astral_dimension:setback` |
| Added by | Astral Dimension 3.0, through Wayfarer's Compat |
| How to get in | Build a Gloomy Obsidian frame and light it with a Nanta Star |
| Frame block | Gloomy Obsidian |
| Activation | Nanta Star (64 uses) |
| Way back | The portal block points back to the Overworld |
| Beds work | No |
| Respawn anchors work | No |
| Fixed time | None |
| Height (min Y / height) | 32 / 384 (logical height 320) |
| Biomes | 8 |
| Quest chapters | *Setback and the Gloomy Door* and *Titans and the Void* (Astral) |

:::warning No bed and no anchor
Neither beds nor respawn anchors work in Setback. Set your spawn before you go through.
:::

### Getting there {#getting-there-2}

The Setback portal is a Gloomy Obsidian frame lit with a Nanta Star, with the same sizes as the Astral portal. You can build it in any dimension, but its other side is always the Overworld, so most players build it at home.

- **Gloomy Obsidian:** four obsidian around one Void Shards makes four blocks. The easier source is the Void Titan's present, which holds 12 to 16 blocks, enough for a frame.
- **Nanta Star:** four Nanta Pearls around one Faded Star. It has a durability of 64.
- **Nanta Pearls:** Nantas live in the upper part of a Faded Fortress in the Faded Electric Swamp. A Nanta drops a pearl half the time when it dies, and a Twisted Coral fed to one gives a 30 % chance.
- **Faded Star:** every Slurker drops one, and so does every Dissolved.

Entering Setback grants the advancement `realm_of_malice`.

:::warning The fortress generator bites
A Faded Fortress builds its upper part 32 blocks up the moment something touches its generator block, and gives whoever touched it Wither IV for 5 seconds.
:::

### What you find {#what-you-find}

Setback has no skylight. Its dimension type is not natural, is flagged ultrawarm and is flagged piglin safe. Its eight biomes are the Coral Spines, Dark Hive, Frozen Harsh Barrens, Frozen Postrum Reef, Sick Woods, Soul Fiery Forest, Synapse and Void Postrum Reef.

It holds eight of the mod's 35 structures:

| Structure | Biomes | What is inside |
|---|---|---|
| Postrum Temple | Frozen Harsh Barrens, Frozen Postrum Reef, Sick Woods, Void Postrum Reef, Synapse | The Void Crystal Trap that frees the Tower of Malice, Temple Keepers, Lucid Rock in chests |
| Crystal Pool | Frozen Harsh Barrens, Frozen Postrum Reef, Sick Woods, Void Postrum Reef, Coral Spines, Synapse | The Final Crystal for the Void Giant, and a generator that builds the final fortress with the Golden Portal for the Anomal |
| Postrum Moon | Every Setback biome | One Dissolved, which always drops Lucid Rock and a Faded Star |
| Pyrite Grotto | Every Setback biome but the Soul Fiery Forest and Coral Spines | Pyrathis (600 HP), whose heart holds 8 to 14 Lucid Rock |
| Harsh Ice Keep | Frozen Harsh Barrens, Frozen Postrum Reef | Temple Keepers, chests with Lucid Rock and Lucid templates |
| Harsh Iceberg | Frozen Harsh Barrens, Frozen Postrum Reef | Harsh Ice |
| Long and Short Faded Sewer | Every Setback biome | The most common Setback structure; chests with a 1 in 2 chance of a Lucid template |

The mobs of the Setback include the Bovelin (130 HP), the Dissolved (145 HP) and the Oogcram (75 HP) of the Synapse. Lucid Rock, the Setback's strongest material, does not generate as an ore. It comes from chests, the Dissolved, Pyrathis and the Anomal.

## Creatures {#creatures}

The mod registers 82 mob types, counted without six technical entities. Examples are the Pigail, Bovelin, Nost, Nanta, Ghospuff, Manikin, Solar Bear, Fiery Cow, Void Worm, Void Centipede and Smash Beetle. Most are hostile: 59 of the 82 are Monster classes. Two are tameable, the Nihlin and the Baby Amethyst Crawler. Thirty of the mod's own mob types are set in biome spawners, such as the amethyst meadow, fiery forest, frozen harsh barrens, electric swamp, synapse, dead coral reef and lunar canyon.

## The bosses {#the-bosses}

Six bosses show a boss bar. Their HP is the code default. Boss Ultimatum does not cover them, but your personal [Nytheria Scaling](wiki:difficulty-scaling) multiplier does, at half strength for bosses.

| Boss | HP | Where | How it starts | What it leaves |
|---|---:|---|---|---|
| Void Titan | 250 | Void Egg, Astral Dimension | Place a Void Pillar on the Void Portal block and an Astral Altar on the pillar | Void Titan Present: Void Helmet, 12 to 16 Gloomy Obsidian, 16 to 24 Obsidian, 10 Void Gems |
| Jailor | 640 | Postrum Cell, no natural structure found | Empty a Postrum Cell, then use an Apocalyptic Bowl on it | Astranite Cage: 16 to 18 Postrum Orbs, 7 to 12 Astranite Ingots |
| Void Visage | 450 | Tormented Mansion, Astral Dimension | Kill the Locked Visage (100 HP), which needs *Titan Slayer* | A Void Titan Defeat to kill: 48 to 56 Void Shards, 34 to 42 Void Gems, 26 to 34 Gloomy Obsidian, an Astral Amulet |
| Tower of Malice | 250 | Postrum Temple, Setback | Start to break the Void Crystal Trap | Tower of Malice Present: Void Crystal, Void Eater template, 5 to 15 Pyrite Coins |
| Anomal | 600 | Altar stack you build, Setback | Supreme Altar on a Sun Pillar on the Golden Portal summons the Angel. Hit the Angel | Anomal Present: sword upgrade template, 14 to 18 Lucid Rock, Incomplete Velka, 5 Enchanted Golden Apples |
| Void Giant | 750 | Crystal Pool, Setback | Use Velka on the Final Crystal | Astral Reward: Astral Trophy, Pure Velka, Titan Helmet upgrade template |

The Angel (600 HP) cannot be fought: one hit makes it vanish and wake the Anomal. Velka is the Incomplete Velka from the Anomal fed with eight Ectoplasm, so the Void Giant comes last. The [Astral Sword guide](wiki:astral-sword) walks through the first five fights step by step.

:::tip Titan Slayer for everyone
Only players with the advancement *Titan Slayer* can hurt the Locked Visage. Whoever kills the Void Titan gets it, and so does anyone who picks up the Titan Helmet. In a group, pass the helmet around.
:::

The Astral Dimension also has mini-bosses without a boss bar, such as the Amethyst Knight of the Amethyst Sanctuary and Pyrathis of the Pyrite Grotto.

## Dangers and what to bring {#dangers-and-what-to-bring}

The advancements and the quest book are your guide. Beds do not work in either dimension, and anchors only in the Astral Dimension, so bring a respawn anchor and glowstone. If you die, a grave stores your items and XP and is never placed below Y 3. Expect tough mobs that have no boss bar.

## In the quest book {#in-the-quest-book}

**Astral** has 3 chapters and 99 quests: *The Glowing Door*, *Setback and the Gloomy Door* and *Titans and the Void*, with 33 quests each. The group is optional. The first chapter takes you through the portal and to every Astral biome, the second through the Nanta Star into the Setback, and the third through the bosses to *Hero of the Astral*. The [chapter map](wiki:quest-book#chapter-map) shows the whole book.

#### Astral {#quests-astral}

*3 chapters, 99 quests*

| No. | Chapter | Quests |
|--:|---|--:|
| 49 | **The Glowing Door** | 33 |
| 50 | **Setback and the Gloomy Door** | 33 |
| 51 | **Titans and the Void** | 33 |

## See also {#see-also}

- [How to Get the Astral Sword](wiki:astral-sword) - the full route through both dimensions
- [Dimensions](wiki:dimensions) - all nine dimensions, beds and anchors
- [Bosses](wiki:bosses) - every boss by realm and tier
- [Made for Nytheria](wiki:made-for-nytheria) - Wayfarer's Compat
- [Difficulty, Death & Graves](wiki:difficulty-scaling) - beds, anchors and graves
- [Credits](wiki:credits) - Mr.Sculk, Navrelis
