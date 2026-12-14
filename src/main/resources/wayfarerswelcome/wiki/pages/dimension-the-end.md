---
title: The End
slug: dimension-the-end
section: World
summary: Open it with 12 End Remastered eyes in a stronghold portal. 33 biomes, 74 structures, the Ender Dragon and outer islands from Better End and Nullscape.
---
The End is reached through a stronghold portal that you fill with End Remastered eyes, because Vanilla Eyes of Ender cannot be used. The dimension itself is a BetterX End with a rebuilt main island, a 600 HP dragon and outer islands from Better End Remastered and Nullscape. It belongs to the [Dimensions](wiki:dimensions) overview, and four quest chapters cover it.

![A floating End island with tall dark spires under a purple aurora and stars](img/shots/end_island_aurora.png =640x360 "An End island under the aurora.")

## Quick facts {#quick-facts}

| Fact | Value |
|---|---|
| Dimension id | `minecraft:the_end` |
| Added by | Vanilla portal. Terrain and biomes from Better End Remastered and Nullscape on the BetterX generator; main island rebuilt by YUNG's Better End Island |
| How to get in | Fill the Ancient Portal Frames in a stronghold with End Remastered eyes |
| Frame block | Ancient Portal Frame (End Remastered), 12 sockets |
| Activation | 12 End Remastered eyes, any mix of the 16 kinds; the Vanilla Eye of Ender is refused |
| Way back | The exit portal on the main island; from the outer End, the Better End eternal portal (Eternal Crystal) |
| Beds work | No |
| Respawn anchors work | No |
| Fixed time | 18000 (Nullscape replaces the Vanilla End dimension type, so it is always night) |
| Height (min Y / height) | 0 / 384 (Nullscape's End type; Vanilla is 256) |
| Quest chapters | *Sixteen Eyes for a Frame*, *The Island and the Dragon*, *The Outer Isles* and *Rites at the Edge* (The Far Shore) |

## Getting there {#getting-there}

You need a stronghold, 12 eyes and a way to find them. The steps are:

1. **Collect eyes.** End Remastered has 16 eye types, and the portal accepts any 12 of them. Some come from chests, some from mobs, some from crafting, trading or enchanting. The table below lists every source.
2. **Find a stronghold.** [YUNG's Better Strongholds (Fabric)](wiki:mods/yung-s-better-strongholds-fabric) replaces the Vanilla stronghold. Open the quest *Stronghold Found*: it carries a locate tracker with a compass and coordinates. The quest also says that a thrown eye flies toward the nearest stronghold and usually drops back to you.
3. **Find the portal room.** Look at the frame block for five seconds to complete *Portal Room Found*.
4. **Fill the frame.** The portal room holds 12 Ancient Portal Frame blocks. They never spawn pre-filled, so you place every eye yourself. You can also take a placed eye back out.
5. **Step in.** The portal opens when all 12 frames hold an eye. The kind of eye does not matter, and each frame takes exactly one. The game checks only that every frame is filled.

:::warning Eyes are not Eyes of Ender
Old guides say the portal needs 16 eyes. The pack has 16 eye types, but the frame has 12 sockets, so any 12 eyes fill it. If you try a Vanilla Eye of Ender on an Ancient Portal Frame, the game answers "The eye doesn't want to be used".
:::

### Where the eyes come from {#where-the-eyes-come-from}

End Remastered adds loot chances to Vanilla loot tables, so the places below are Vanilla structures or mobs. The pack replaces some Vanilla structures with YUNG's versions, which keep the same loot tables, so those sources still work. [The End Portal & the Ender Dragon](wiki:ender-dragon) has the longer write-up.

| Eye | Source | Chance |
|---|---|---|
| Old Eye | Desert temple chests | 15 % (2.5 % in dungeon chests) |
| Rogue Eye | Jungle temple chests | 40 % |
| Nether Eye | Nether fortress chests (only those on the Vanilla loot table) | 30 % |
| Cold Eye | Igloo cellar chests | 70 % |
| Black Eye | Buried treasure chests | 30 % (5 % in shipwreck treasure) |
| Lost Eye | Abandoned mineshaft chests | 20 % (2.5 % in dungeon chests) |
| Cursed Eye | Bastion treasure room chests | 70 % |
| Corrupted Eye | Pillager outpost chests | 30 % |
| Magical Eye | Woodland mansion chests; Evoker kills | 10 % chest, 5 % Evoker |
| Guardian Eye | Elder Guardian kills | 35 % |
| Wither Eye | Wither kills | Two rolls at 90 % |
| Exotic Eye | Crafting | See below |
| Undead Eye | Crafting, from an Undead Soul | Skeleton horses drop the soul, 25 % |
| Witch Eye | Crafting, from a Witch Pupil | Witches drop the pupil, 10 % |
| Evil Eye | Trading with a master-level cleric or a wandering trader | Rabbit's foot and 6 to 9 emeralds |
| Cryptic Eye | Enchanting | About 1 in 120 per enchant |

Three eyes are crafted:

| Eye | Pattern | Ingredients |
|---|---|---|
| Exotic Eye | `B C F` / `G E G` / `H C T` | Bubble, fire, horn and tube coral, 2 conduits, 2 glow ink sacs, 1 Eye of Ender |
| Undead Eye | `. M .` / `B S R` / `. G .` | Phantom membrane, bone, Undead Soul, rotten flesh, ghast tear |
| Witch Eye | Shapeless | Witch Pupil and an Eye of Ender |

The Vanilla Eye of Ender is only an ingredient here. Craft one from an ender pearl and blaze powder.

### Way back {#way-back}

The main island has an exit portal. It opens once the dragon is down. Better End also builds an "eternal portal" in the outer End, which leads back to the Overworld when you charge it with an Eternal Crystal. To make the crystal, put an End Crystal on an Infusion Pedestal with four Crystal Shards on the sides and four Ender Shards on the corners. The infusion takes 250 ticks (12.5 seconds). The quests *The Portal That Waits* and *Eternal Light* in *Past the Last Island* cover it.

## How the End is built {#how-the-end-is-built}

The End uses the BetterX generator from [BetterEnd: Remastered](wiki:mods/betterend-remastered). It keeps a central island, an obsidian platform, the pillars and the portal, and it keeps the dragon fight on. Its `replace_portal` and `replace_pillars` switches are off, so it does not swap the Vanilla exit portal and pillars for its own. The outer End has three island layers. Big islands use a distance of 300, a scale of 200 and a coverage of 0.5, medium islands use 150 and 100, and small islands use 60 and 50.

[Nullscape](wiki:mods/nullscape) adds its own terrain, a few biomes, rifts and a dragon skeleton, and it moves End cities to a spacing of 26 and a separation of 18 (Vanilla uses 20 and 11). [YUNG's Better End Island (Fabric)](wiki:mods/yung-s-better-end-island-fabric) rebuilds the main island with a central bell tower, and the pack leaves its central tower on at the start and on every respawn of the dragon.

### From the main island to the outer End {#from-the-main-island-to-the-outer-end}

1. Defeat the Ender Dragon. See [The Ender Dragon](wiki:ender-dragon).
2. Small columns of light, the end gateways, open around the main island.
3. Throw an ender pearl into a gateway beam. The quest *A Gateway Stepped* teaches it, and gives 64 fireworks as the reward.
4. You land on an outer island. Everything else in this page starts there.

Moog's End structures start 1,000 blocks from the world centre, so the outer End holds the ruins and ships.

:::note About the dragon's boss bar
In this pack's End the Ender Dragon shows no boss bar on the island unless it has been respawned. Do not worry if your screen stays quiet when you arrive. The dragon is still there. For its health, phases and loot, see [The Ender Dragon](wiki:ender-dragon).
:::

## What you find {#what-you-find}

### Biomes {#biomes}

The End has 33 biomes that can generate: 5 from Vanilla and 28 from mods. Better End Remastered supplies 25, of which 19 are surface biomes and 6 are cave biomes, and Nullscape supplies 3. A scan of the jars confirms the counts.

| Source | Biomes |
|---|---|
| Better End Remastered, surface (19) | Amber Land, Blossoming Spires, Chorus Forest, Crystal Mountains, Dragon Graveyards, Dry Shrubland, Dust Wastelands, Foggy Mushroomland, Glowing Grasslands, Ice Starfield, Lantern Woods, Megalake, Megalake Grove, Neon Oasis, Painted Mountains, Shadow Forest, Sulfur Springs, Umbra Valley, Umbrella Jungle |
| Better End Remastered, caves (6) | Empty Aurora Cave, Empty End Cave, Empty Smaragdant Cave, Jade Cave, Lush Aurora Cave, Lush Smaragdant Cave |
| Nullscape | Crystal Peaks, Shadowlands, Void Barrens |
| Vanilla | The End, End Highlands, End Midlands, Small End Islands, End Barrens |

### Structures {#structures}

A world can place 74 structures in the End. The largest groups are [MES - Moog's End Structures](wiki:mods/mes-moog-s-end-structures) (25), [AdoraBuild: Structures](wiki:mods/adorabuild-structures) (16), [Repurposed Structures (Fabric)](wiki:mods/repurposed-structures-fabric) (6), [Medieval Buildings \[End Edition\]](wiki:mods/medieval-buildings-end-edition) (5) and Better End (8). The [Dungeons and Taverns](wiki:mods/dungeons-and-taverns) End castle also appears. The pack's data removes the End castle's pre-filled portal variant, so only the empty portal remains. The Repurposed Structures End stronghold is switched off.

Landmarks that matter for players:

| Landmark | Mod | Grid (chunks) | Why you want it |
|---|---|---|---|
| End city | Nullscape spacing, Vanilla design | 26 / 18 | Shulkers, elytra, ships |
| Eternal portal | Better End Remastered | 40 / 12 | The way home from the outer End |
| End village | Better End Remastered | 34 / 8 | A small settlement |
| Giant ice star, giant mossy glowshroom | Better End Remastered | 16 / 8 each | Sights and materials |
| Megalake, mountains | Better End Remastered | 4 / 1 and 3 / 2 | Large terrain features |
| Dragon skeleton, rift | Nullscape | 22 / 12 and 20 / 12 | Sights with loot |
| Ender spire, mystical archway, manuscript shrine | Moog's End Structures | 46 / 38, 44 / 32, 41 / 27 | The quest book asks for them |
| Mega ships (eight kinds) | Moog's End Structures | 72 to 88 spacing | Very large wrecks; far apart |
| Ruined citadel (Ender Guardian) | L_Ender's Cataclysm | 50 / 25 | Ender Guardian, Ender Golem; End highlands and midlands only |
| Obsidilith arena | Bosses of Mass Destruction | **96 / 40** (mod default 64 / 32) | The Obsidilith |
| End castle, lighthouses, ships | Dungeons and Taverns | rings; 40 / 22; 40 / 10 | Trial-spawner mini-bosses |

### Materials {#materials}

Better End adds Thallasium, amber, ender ore and dragon bone ore. All four generate from 8 blocks above the bottom to 8 blocks below the top of the End, in veins of 4 to 8 blocks, in these counts per chunk: amber 60, Thallasium 24, dragon bone 24 and ender ore 12. The outer End quests also ask for Terminite and Aeternium, with their anvils, and a hammer.

## Creatures and bosses {#creatures-and-bosses}

Better End adds six creatures: Cubozoa, Dragonfly, End Fish, End Slime, Shadow Walker and Silk Moth. Endermen spawn in every Better End biome that has a spawner list, which is 18 of the 25. Cataclysm adds the Ender Golem and Endermaptera, AdventureZ the Ender Whale and Enderwarthog, Clutter the Echofin on the End highlands and Tide End fish.

| Boss | Tier | Where or how | HP | Main drops |
|---|---|---|---:|---|
| Ender Dragon | Boss bar | Main island | 600 (pack data) | Dragon Scales, Dragon Egg |
| Obsidilith | Boss bar | Arena in the outer End; placing an eye in its altar starts it | 300 (config) | Obsidian Heart |
| Ender Guardian | Boss bar | Ruined Citadel; the Altar of Void spawns it | 333 | Gauntlet of Guard |
| The Eye | Boss bar | Ritual around a dragon egg | 800 | Prime Eye |
| Phantom boss | Mini-boss | End Castle trial spawner | 200 | Spawner loot |
| Shulker boss | Mini-boss | End Castle trial spawner | 90 | End castle key |
| Ender Golem | Mini-boss | Ruined Citadel | 150 | Void Core |

The Obsidilith comes from [Bosses of Mass Destruction](wiki:mods/bosses-of-mass-destruction). The Ender Guardian and Ender Golem come from [L_Ender's Cataclysm](wiki:mods/l-ender-s-cataclysm), which runs through [Wayfarer's Compat](wiki:mods/wayfarer-s-compat). [AdventureZ](wiki:mods/adventurez) supplies The Eye, and Dungeons and Taverns the End Castle bosses. The Obsidilith, the Ender Dragon and The Eye are covered by Boss Ultimatum. Full fights are on [The Ender Dragon](wiki:ender-dragon), [Bosses of Mass Destruction](wiki:bosses-mass-destruction), [L_Ender's Cataclysm Bosses](wiki:bosses-cataclysm) and [Other Bosses & Mini-Bosses](wiki:bosses-other).

The Ender Dragon's health is set to 600 by the pack's data, three times the Vanilla 200. Every kill drops a Dragon Egg and Dragon Scales, with 3 guaranteed scales, and every player within 128 blocks, a solo player included, adds 2 more chances at 80 % each. Boss Ultimatum makes the dragon heal a flat 120 HP for each further player it kills, from its second player kill on, and Player Difficulty does not scale it.

## Dangers and what to bring {#dangers-and-what-to-bring}

Neither beds nor respawn anchors work in the End, so a death sends you back to a spawn point in another dimension. The quest reward *What to Carry Out* offers a choice of 16 ender pearls, 64 scaffolding or eight smoked hams when you enter. A grave still forms if you fall into the void. It sits on an end stone block and is never placed below Y 3. Wild waystones generate in the End, so you can bring one home.

The End Castle has three trial-spawner bosses, and Cataclysm's Ender Guardian and Ender Golem guard the Ruined Citadel. The Obsidilith waits in the outer End. Plan for flying: the chapter *The Far Shore* ends with *Wings*, which asks for elytra and 10,000 blocks flown.

Pack these for the first trip:

- Two stacks of blocks (the pillars of the main island are tall), a water bucket or slow falling, and 16 ender pearls.
- A bow, arrows and healing potions for the dragon. Its damage is 25 % higher than in Vanilla and its difficulty setting is 4 in the pack's Dragon Fight config.
- Food and an extra set of armour. Endermen are common on the main island while the dragon is landed.
- An elytra for the outer End, or a lot of scaffolding.

### Tips for groups {#tips-for-groups}

- **Share the eye work.** You need 12 eyes in the frame, not 12 per player. Divide the 16 kinds among you, then bring them to one portal room.
- **Hunt in parallel.** One player takes the desert, jungle and igloo chests, another the Nether and the sea, and a third the mobs and the crafted eyes. Each eye is your own find, so only the 12 that go into the frame are shared.
- **Break the pillars with a plan.** Assign who handles the crystals, who watches the dragon and who keeps the others healed. See [The Ender Dragon](wiki:ender-dragon) for the full order.
- **Pearl in together.** Each gateway beam needs a pearl per player. Stock extra.
- **Pick the return spot first.** Light the eternal portal near your first base on the outer islands, so everyone can get home without elytra.

## In the quest book {#in-the-quest-book}

**The Far Shore** has 4 chapters and 159 quests: *Sixteen Eyes for a Frame*, *The Island and the Dragon*, *The Outer Isles* and *Rites at the Edge*. The [chapter map](wiki:quest-book#chapter-map) shows the whole book.

## See also {#see-also}

- [Dimensions](wiki:dimensions) - all nine dimensions, beds and anchors
- [The End Portal & the Ender Dragon](wiki:ender-dragon) - every eye and where it comes from, then the fight and what changes it
- [Bosses](wiki:bosses) - every boss by realm and tier
- [Structures & Dungeons](wiki:structures) - how rare each landmark is
- [Difficulty, Death & Graves](wiki:difficulty-scaling) - graves in the void
