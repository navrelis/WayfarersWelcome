---
title: The End Portal & the Ender Dragon
slug: ender-dragon
section: Story & quests
summary: Open the End portal with 12 of the 16 End Remastered eyes, then face a dragon with 600 HP. Where each eye comes from, how to summon the dragon, its phases, the Boss Ultimatum heal, and exactly what it drops.
---
The way to [The End](wiki:dimension-the-end) in Nytheria does not open with Vanilla Eyes of Ender. The pack uses [End Remastered](wiki:mods/end-remastered-neoforge-fabric), which replaces them with 16 different eye types, and the portal frame in a stronghold has 12 sockets. On the other side waits the Ender Dragon, the only boss in Nytheria that several mods rebuild at once. The pack sets its health to 600, three times the vanilla 200, and layers a rebuilt fight, crystals that come back and a death penalty on top. This page belongs to [Bosses](wiki:bosses) and goes from the first eye to the dragon's drops.

Numbers on this page come from the pack's own files: the data pack `nytheria_dragon_tuning`, the config files `dragonfight.json` and `bossultimatum.json5`, and the jars of the mods named below (loot tables, recipes, tags and compiled code). Nobody has fought the dragon in play for this page, so the tactics are advice drawn from those numbers.

![The Ender Dragon flies sideways past two obsidian crystal pillars under a purple sky with a pink aurora, with its boss bar at the top of the screen](img/shots/fight_ender_dragon_aurora_side.png =640x360 "The Ender Dragon circling the pillars of the main island under the End's aurora.")

## How the portal works {#how-the-portal-works}

The short version: you need 12 eyes, they can be any 12 of the 16 types, and none of them is a Vanilla Eye of Ender. The frame is a ring of 12 frame blocks, three on each side of a square, with the four corners empty. The mod only checks that each of the 12 frame blocks holds an eye. It does not care which type, so you do not need one of every eye, and you can place the same type more than once.

The 16 in the pack's trailer is the number of eye types. The number of sockets is 12, the same as the 12 `end_portal_frame` blocks in the portal room of the pack's stronghold ([YUNG's Better Strongholds](wiki:mods/yung-s-better-strongholds-fabric)).

### Rules the pack sets {#rules-the-pack-sets}

| Setting | Value | What it means for you |
|---|---|---|
| Vanilla Eye of Ender: use on a portal frame | off | You cannot place a Vanilla eye in a frame |
| Vanilla Eye of Ender: throw | off | You cannot throw a Vanilla eye to find the stronghold |
| Frames start with an eye | never | Stronghold frames are always empty, so you fill all 12 |
| Chance a thrown eye breaks | 10 % | Carry a spare when you follow an eye to the stronghold |
| Cryptic Eye obtainable | yes | It comes from enchanting (see below) |
| Evil Eye obtainable | yes | It comes from trades (see below) |
| Placed eyes can be removed | yes | You can take an eye back out of a frame |
| Pre-filled frames in strongholds | 0 % | `filledPortalFrameChance` is 0.0 in the stronghold mod |

A Vanilla Eye of Ender still appears as an ingredient in two recipes (Exotic Eye and Witch Eye, below). The "use" switch only blocks portal frames, so a Vanilla eye also still works elsewhere. The Obsidilith's altar in the End takes one (see [Bosses of Mass Destruction](wiki:bosses-mass-destruction)).

## Eyes found in chests {#eyes-found-in-chests}

Eight eyes are loot. You find them by exploring the structures listed here and opening their chests. Chests are per-player in Nytheria, so every player in a group can find the eye in the same chest. See [Per-Player Loot](wiki:lootr-and-loot).

| Eye | Rarity | Where it comes from | Chance per chest | Quest |
|---|---|---|---:|---|
| Old Eye | common | Desert temple chests | 15 % | The Old Eye |
| Rogue Eye | rare | Jungle temple chests | 40 % | The Rogue Eye |
| Nether Eye | rare | Nether fortress chests | 30 % | The Nether Eye |
| Cold Eye | rare | Igloo cellar chest | 70 % | The Cold Eye |
| Black Eye | common | Buried treasure chest | 30 % | The Black Eye |
| Lost Eye | common | Abandoned mineshaft chests, including the biome mineshafts of Repurposed Structures | 20 % | The Lost Eye |
| Cursed Eye | common | Bastion treasure room | 70 % | The Cursed Eye |
| Corrupted Eye | common | Pillager outpost chests, including the Dungeons and Taverns outposts | 30 % | The Corrupted Eye |

The igloo and bastion entries are the highest at 70 %. The Old Eye is the lowest at 15 %, so expect to open several desert temples.

Three of the loot tables in the End Remastered jar add a small extra chance: Old Eye 2.5 % and Lost Eye 2.5 % in simple dungeon chests, and Black Eye 5 % in shipwreck treasure. Treat these as a bonus, not a plan. The pack replaces several structures with YUNG's versions, and nobody checked whether those versions use the same loot tables.

## Eyes from mobs and bosses {#eyes-from-mobs-and-bosses}

Three eyes drop from a creature. Two of them need a fight you may not want early.

| Eye | Rarity | Where it comes from | Chance | Quest |
|---|---|---|---|---|
| Magical Eye | rare | Evoker drop; woodland mansion chests | 5 % from the Evoker; 10 % per mansion chest | The Magical Eye |
| Wither Eye | epic | Killing the Wither | 2 rolls at 90 % each | The Wither Eye |
| Guardian Eye | rare | Elder Guardian drop | 35 % | The Guardian Eye |

The Wither is a summoned boss with 300 HP and the Elder Guardian is a mini-boss in ocean monuments, so these two eyes ask for real preparation. The Wither Eye is the most generous of the three: two rolls at 90 % means you almost always get at least one. See [Other Bosses & Mini-Bosses](wiki:bosses-other) for both fights. The Evoker drop is 5 %, so a woodland mansion chest at 10 % gives twice the odds per chest.

## Eyes you craft, trade for or enchant {#eyes-you-craft-trade-for-or-enchant}

The last five eyes have no chest. Each has its own route.

| Eye | Rarity | How you get it | Details | Quest |
|---|---|---|---|---|
| Exotic Eye | rare | Shaped crafting, 3 x 3 | Bubble, fire, horn and tube coral, 2 conduits, 2 glow ink sacs and an Eye of Ender | The Exotic Eye |
| Evil Eye | rare | Trade | A master-level cleric (profession level 5) or a wandering trader; you pay a rabbit's foot and 6 to 9 emeralds | The Evil Eye |
| Undead Eye | epic | Crafting | An Undead Soul with bone, rotten flesh, ghast tear and phantom membrane. The Soul drops from a skeleton horse with 25 % | The Undead Eye |
| Cryptic Eye | epic | Enchanting | Each enchant has about a 1 in 120 chance to give you one | The Cryptic Eye |
| Witch Eye | common | Shapeless crafting | A Witch Pupil with an Eye of Ender. The Pupil drops from a witch with 10 % | The Witch Eye |

The Cryptic Eye is the slow one. The quest for it asks for 24 enchants, which at 1 in 120 per enchant is a matter of luck. See [Combat & Gear](wiki:combat-and-gear) for how enchanting works in the pack. The Undead and Witch Eyes both go through an intermediate item. Neither the Undead Soul nor the Witch Pupil is an eye, so they do not fit in a frame.

## Following an eye to the stronghold {#following-an-eye-to-the-stronghold}

The quest *The Stair in the Floor* tells you to throw an eye and follow it to the stronghold. Throw it, walk where it flies, and repeat. A thrown eye breaks 10 % of the time, so bring spares. The stronghold has the portal room with the 12 empty frames.

## The Ender Dragon {#the-ender-dragon}

### At a glance {#at-a-glance}

| Stat | Value |
|---|---|
| Where | The central island of The End |
| HP | 600 (vanilla is 200) |
| Class | Tier A boss (see [Bosses](wiki:bosses)) |
| Scaled by Player Difficulty | No |
| Phases | At 66.6 %, 33.3 % and 10 % health |
| Death penalty | Heals 120 HP per player it kills, from its 2nd player kill |
| Drops | 3 to 5 Dragon Scales when you are alone, a Dragon Egg, XP |
| Quest chapter | The Island and the Dragon, in *The Far Shore* |

### The 600 HP {#the-600-hp}

The 600 comes from the pack's own data pack, `nytheria_dragon_tuning`. It overrides the True Ending function that loads at world start and sets the dragon's health setting to 600. It also removes True Ending's load chat message. The Dragonfight Mod's own health scaling is set to 0, so it adds nothing on top. True Ending's default for the same setting would be 300.

[Player Difficulty](wiki:mods/player-difficulty) does not scale the dragon. The mod's `unscaled` entity tag lists the Ender Dragon, so the dragon has the same health whether you wear leather or full Dragon armor. It pays bonus XP, though. See [Difficulty and player scaling](wiki:difficulty-scaling).

At 600 HP, True Ending's extra health bar is not used (it only appears above 1,024). True Ending also has a player settings menu that can set the dragon's health from 1 to 4096, so an admin using that menu changes the 600.

### Where and how to start the fight {#where-and-how-to-start-the-fight}

The fight takes place on the central island of the End. [YUNG's Better End Island](wiki:mods/yung-s-better-end-island-fabric) rebuilds that island with a central bell tower, and the dragon is not waiting for you when you arrive. The mod runs the same summoning sequence for the first dragon that Vanilla runs for a second one: the end pillars are summoned and then the dragon. The mod's description says the first summon happens when a player approaches the bell tower.

To fight it again, place 4 End Crystals on the bedrock blocks inside the bell tower. The usual Vanilla portal positions also still work. The mod builds the central tower at the first visit and again when you resummon. It plays a bell sound and does not use the Vanilla spawn platform.

[Better End Remastered](wiki:mods/betterend-remastered) keeps the dragon fight, the central island and the obsidian platform switched on. [TickMender](wiki:mods/tickmender) waits for the arena chunks to load at the first fight, so the first arrival can take a moment.

The quest book walks you through the start. *Bell Tower Seen* asks you to look at the bell, and the optional *A Second Dragon* asks you to defeat a second dragon.

### Phases and attacks {#phases-and-attacks}

The True Ending data pack drives the fight from the dragon's health, measured in per mille of its maximum. The values below come from the pack's data-pack code. The mod page for True Ending says the dive starts below 75 %. The code uses 66.6 %, and this page uses the code.

| Health left | What the data pack does |
|---|---|
| 100 % | The dragon starts with a Totem of Undying in its main hand and a knockback resistance of 300. Phantom guards stand on 10 spots on the crystal towers |
| Any time | A dive: about 6 % chance per second when the dragon is not in another attack. A dive ends with a shockwave where it hits |
| 66.6 % | A triple dive that spawns decoy dragons. Ultra fireballs: only while a non-creative player is within 128 blocks and the dragon is not perched, 20 % chance per minute. The dragon freezes for about a second, then fires 10 ultra fireballs |
| 33.3 % | A laser beam: 20 % chance per second to start. The dragon rises high above the island and sweeps the beam across the arena |
| 10 % | Final phase: after 30 seconds the dragon is forced to perch, and it is invulnerable except while perched |

The action bar shows how many End Crystals are left. How the Totem of Undying plays out was not decoded. See the notes at the end.

### Crystals and the rest of the arena {#crystals-and-the-rest-of-the-arena}

The Dragonfight Mod adds a second layer of settings that you can feel from the first crystal:

| Setting | Value | What it means for you |
|---|---|---|
| Dragon difficulty | 4 | The mod default is 2; it scales mob spawns, dragon damage and crystal respawn |
| Dragon damage modifier | 1.25 | The dragon hits harder |
| Crystal respawn time modifier | 0.85 | Crystals come back sooner |
| Crystals respawn | on | Destroyed crystals return |
| Crystal killed in melee | dragon loses 10 % of its current health | Close kills hurt the dragon |
| Lingering potion | appears when a crystal dies | Stay out of the cloud |
| Anti-flight and explosion immunity | on | Both are switched on in the config |
| Mob spawn modifier | 1.0 | No extra spawns |
| Natural mob spawns on the island | none | Only the events below add mobs |

Mobs come from events only: blazes appear when a crystal respawns, phantoms appear after a crystal is killed from range, and endermen appear while the dragon is landed.

### Boss Ultimatum {#boss-ultimatum}

[Boss Ultimatum](wiki:mods/boss-ultimatum-modpack-utils-series) is a death penalty for boss fights, not a boss rush. It covers the Ender Dragon and 14 other bosses. Only players the boss kills directly count, not deaths from other causes. The Ender Dragon heals a flat 120 HP for each player it kills directly, starting with its 2nd player kill. The other covered bosses are instead restored to half of their max health from their 3rd player kill.

So a death caused directly by the dragon costs you more than the loss of your items. See [Difficulty, Death & Graves](wiki:difficulty-scaling) for how to get your gear back. The quest *Ultimatum Read* asks you to warn your party.

### How to fight it {#how-to-fight-it}

This is advice from the numbers above, not from tested play.

- **Before you go.** The chapter's quests list what to bring: a bow and 128 arrows, 8 golden apples, Slow Falling and armor with Blast Protection. Another quest asks you to build a 9 by 9 obsidian platform.
- **Do not count on beds.** Neither a bed nor a respawn anchor works in the End. The quest book has you build a camp without a bed. See [The End](wiki:dimension-the-end).
- **Alone.** Each death the dragon causes directly, from the second on, heals it by 120 HP, a fifth of its health, so a careful fight beats a fast one. Deal with the crystals first. A bow is the safe way, but a ranged kill makes phantoms appear. A melee kill costs the dragon 10 % of its current health but puts you next to the crystal.
- **In a group.** The count is the dragon's, not yours: deaths of different players add up, so a party that keeps dying feeds it. Share the crystal work, and tell the party about the rule before the fight.
- **At 10 %.** Wait for the perch. The dragon cannot be hurt in the air, so save your strongest attacks for the 30-second window.

### Drops {#drops}

| Drop | Amount | Source |
|---|---|---|
| Dragon Scale | 3 guaranteed, plus extras (see below) | [DragonLoot](wiki:mods/dragonloot) |
| Dragon Egg | 1 on every kill, including a resummoned dragon | Better End Island |
| XP | Every kill | The dragon |
| A unique weapon | Chance | [Simply Swords](wiki:mods/simply-swords-fabric-forge) loot table entry |

You always get 3 Dragon Scales. Every player within 128 blocks of the dragon, you included, adds 2 extra slots, and each extra slot gives a scale with an 80 % chance. Alone you have 2 extra slots, so you get 3 to 5 scales. Two players share 4 extra slots, so 3 to 7.

The egg drops on every kill. Better End Island's `resummonedDragonDropsEgg` setting is on. The AdventureZ egg flag has no effect.

Simply Swords adds the dragon's loot table to its list of tables that can drop one of its unique weapons, with a weight of 5.0. The odds of a drop are not worked out here.

### What the drops unlock {#what-the-drops-unlock}

Dragon Scales turn netherite gear into dragon gear at a smithing table. Each piece uses the upgrade template, a Dragon Scale and the matching netherite item:

| Result | Made from |
|---|---|
| Dragon helmet, chestplate, leggings, boots | The matching netherite armor piece |
| Dragon sword, pickaxe, axe, shovel, hoe | The matching netherite tool |
| Dragon Anvil | An anvil |

The armor gives 6, 10, 8 and 5 armor points (helmet, chestplate, leggings, boots) with 3 toughness and 0.8 knockback resistance. The tools have 1,961 durability. See [Armor & Accessories](wiki:armor-and-accessories).

### After the dragon {#after-the-dragon}

The chapter *The Far Shore* continues with the Better End eternal portal, the Mystical End structures (ship, castle, spire, archway), the gateway, dragon egg and breath, an End city, shulkers and finally elytra with 10,000 blocks flown. The next chapter, *Past the Last Island*, covers the outer End. You can read about it on [The End](wiki:dimension-the-end). With Dragon Mounts, the egg can also become a pet dragon. See [Animals & Taming](wiki:animals-and-taming).

## In the quest book {#in-the-quest-book}

**The Far Shore** has 4 chapters and 159 quests: *Sixteen Eyes for a Frame*, *The Island and the Dragon*, *The Outer Isles* and *Rites at the Edge*. The [chapter map](wiki:quest-book#chapter-map) shows the whole book.

Quests about the fight sit in *The Island and the Dragon*: *Crystals Broken*, *Crystal Rules*, *Pillars Counted*, *A Dive Survived*, *A Perched Dragon*, *Ultimatum Read*, *The Ender Dragon*, then *Dragon Scales Taken*, *Dragon Scale Armor*, *A Dragon Egg* and *Exit Portal Used*. *A Second Dragon* and *Second Crystals* are optional. The capstone *Dragon Counted* only needs the dragon kill advancement.

## Notes {#notes}

- **The 17 eyes.** The sources agree that the portal has 12 sockets and the mod has 16 eye types. The quest summary says the capstone "needs all 17", but the capstone's own tasks are only the End-entry advancement, so this page does not repeat that figure.
- **Corrupted Eye.** The Corrupted Eye config file was edited on 2026-10-01 to add the Dungeons and Taverns pillager outposts. The jar alone only lists the vanilla outposts.
- **Eye chances.** Chances on this page are loot-table weights read from the mod's jar. They have not been measured in play.
- **Totem phase.** The dragon holds a Totem of Undying. How the totem changes the fight was not decoded, so it is not described here.
- **Load order.** Nobody has tested in play whether the pack's data-pack function wins over the mod's own copy when the world loads. The 600 is read from the pack's file.

## See also {#see-also}

- [Bosses](wiki:bosses) - all bosses and mini-bosses of the pack
- [The End](wiki:dimension-the-end) - the dimension, its islands, biomes, structures and the way home
- [Other Bosses & Mini-Bosses](wiki:bosses-other) - the Wither and the Elder Guardian
- [Bosses of Mass Destruction](wiki:bosses-mass-destruction) - the Obsidilith, the other End boss
- [Per-Player Loot](wiki:lootr-and-loot) - why chests give every player their own loot
- [Difficulty, Death & Graves](wiki:difficulty-scaling) - why the dragon is not scaled, and what happens when you die in a boss fight
- [Armor & Accessories](wiki:armor-and-accessories) - where Dragon gear sits in the armor ladder
