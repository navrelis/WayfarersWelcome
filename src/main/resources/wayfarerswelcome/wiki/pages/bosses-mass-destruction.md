---
title: Bosses of Mass Destruction
slug: bosses-mass-destruction
section: Story & quests
summary: Night Lich, Void Blossom, Nether Gauntlet and Obsidilith. How to find and start each fight, HP, armor, attacks, solo and group tactics, exact drops, recipes and quests.
---
[Bosses of Mass Destruction](wiki:mods/bosses-of-mass-destruction) adds four bosses with a boss bar: one tower boss in the cold Overworld, one cave boss under the Overworld, one arena boss in the Nether and one arena boss in the End. It is a native Fabric mod and does not use Wayfarer's Compat. This page belongs to the [Bosses](wiki:bosses) hub and covers all four fights from the first step to the last drop.

All numbers on this page come from three places: the mod's source code (the remaster), the files inside the pack's jar (loot tables, recipes, structures, tags) and the pack's own config `bosses_of_mass_destruction.json5`. The pack's config is the mod's default config, so nothing was changed by the pack. Nobody tested the fights in play for this page; the tactics are advice drawn from the attack code.

## At a glance {#at-a-glance}

| Boss | Where | HP | Armor | Attack | How the fight starts | Quest chapter |
|---|---|---:|---:|---:|---|---|
| Night Lich | Lich Tower, cold Overworld biomes | 300 | none | 9 (missiles) | Put a Soul Star on each of the four altars | The Lich and the Blossom |
| Void Blossom | Cave under many Overworld biomes | 350 | 4 | 12 | Walk within 40 blocks of its spawner | The Lich and the Blossom |
| Nether Gauntlet | Sealed blackstone arena, any Nether biome | 250 | 8 | 16 | Break an Ancient Carved Blackstone block | Rituals and Summons |
| Obsidilith | Arena on the outer End islands | 300 | 14 | 16 | Put an Eye of Ender in the Obsidian Altar | Rites at the Edge |

The Night Lich has no armor value at all. The Void Blossom and the Gauntlet show a higher armor value (20 and 24) while they have no target, so hits from far away before the fight starts do very little. All four heal while they have nobody to fight (0.2 HP per tick for the Lich, 0.5 for the others), so retreating to rest does not work. Each also drops 1,000 XP, except the Lich at 1,500.

## Before you go in {#before-you-go-in}

- All four are covered by Boss Ultimatum. After a boss has killed three players, every further death heals it back to half of its maximum health. Only players the boss kills itself count. See [Boss Ultimatum](wiki:bosses#boss-ultimatum).
- [Player Difficulty](wiki:mods/player-difficulty) makes bosses tougher with your gear, at half strength: at most 1.75 times as tough and 1.5 times the damage taken. See [Difficulty and player scaling](wiki:difficulty-scaling).
- A Totem of Undying works from an accessory slot with [Charm of Undying (Fabric/Forge/Quilt)](wiki:mods/charm-of-undying-fabric-forge-quilt).
- [Armor Damage Limit](wiki:mods/armor-damage-limit) stops one hit from taking more than 20 % of an armor piece's durability.
- Wither and poison do nothing to the Gauntlet and the Obsidilith, so skip those arrows and potions.
- Dying is not the end. Your things wait in a grave. See [Difficulty, Death & Graves](wiki:difficulty-scaling).

## Night Lich {#night-lich}

The Night Lich is a floating necromancer with a blue boss bar. While it lives, the world around it is held at midnight. It keeps 15 to 30 blocks away from you, so this is a ranged fight.

### Where to find it {#where-to-find-it}

The Lich Tower is an ice-and-stone tower that stands on the surface of cold biomes: snowy taiga, snowy plains, snowy slopes, ice spikes, frozen peaks, snowy beach and frozen ocean. Towers are rare. They are placed on a grid with a spacing of 100 chunks and a separation of 50. A tower is about 30 blocks wide and is built from two pieces, a base and a top. It holds five chests with the tower loot table and two skeleton spawners.

The quest book sends you to the frozen peaks, the snowy taiga and the ice spikes first, and then asks you to find the tower.

### How to summon it {#how-to-summon-it}

You need four Soul Stars. A Soul Star has no crafting recipe. It drops from a mob you kill:

1. Kill undead mobs. These count: zombie, skeleton, drowned, giant, husk, phantom, skeleton horse, stray, wither, wither skeleton, zoglin, zombie horse, zombie villager and zombified piglin.
2. Every time your total number of kills of these mobs reaches a multiple of 50, the mob you just killed drops a Soul Star. The count is your lifetime statistic, so kills you made earlier count too.
3. Hold the Soul Star and right-click in the air. It flies toward the nearest Lich Tower like an Eye of Ender, and it is used up. Follow it.
4. Inside the tower there are four Chiseled Stone Altars. Right-click each altar with a Soul Star. The altar lights with blue fire.
5. When the fourth altar is lit, all four altars break after one second and the Night Lich appears 15 to 30 blocks away.

That is 200 counted kills in total. The pack does not change the number (50 per star). Killing 50 undead is also an optional quest, *Fifty Undead*.

### Health and attacks {#health-and-attacks}

| Stat | Value | Source |
|---|---|---|
| HP | 300 | pack config `lichConfig.health` |
| Armor | none | code (no armor attribute is set) |
| Missile damage | 9, plus Slowness III for 5 seconds | config `missile` |
| Comet explosion | strength 4 | config `comet` |
| Healing with no target | 0.2 HP per tick, up to the top of its current quarter | config `idleHealingPerTick` |
| XP | 1,500 | config |

Its attacks:

- **Comet.** A big fireball that takes 3 seconds to throw and explodes where it lands.
- **Missile volley.** Five magic missiles from a fan. Each one slows you.
- **Minions.** It calls one phantom with 14 HP next to you. It never calls minions twice in a row.
- **Teleport.** It teleports to a new spot 20 to 35 blocks from you. It does this more often when you are within 6 blocks, when it cannot see you, or when it has not moved much. If you hit it from a place it cannot see, it teleports to get a clear line to you.

Its three rage moves start every time its health crosses 75 %, 50 % and 25 %. It then does all three in turn: a ring of six comets that comes in one by one, four waves of missiles (a line, a crossing line, a cross and an X) and nine phantoms in quick order.

When it dies, every phantom within 100 blocks dies too.

### How to fight it {#how-to-fight-it}

- **Alone.** Bring a bow or crossbow and a lot of arrows. Strafe when a comet winds up, because it is slow and you can see it coming. Slowness from missiles is the main danger, so move first and shoot second. Kill the phantoms with a sword when they come near. Do not go away to heal: it heals 4 HP per second while it has no target, up to the top of its current quarter.
- **In a group.** It aims at one player and switches to whoever hurt it recently, so spread out and take turns drawing its fire. Give one player the job of killing phantoms. Do not hide behind a wall and shoot, because it teleports to a clear line.
- After each rage, expect a short pause. Use it to shoot and to eat.

### Drops {#drops}

| Item | Chance | Amount |
|---|---|---|
| Ancient Anima | always | 2 |
| Bone | always | 3 to 6 |
| Diamond | always | 5 to 7 |
| Enchanted Book (random enchantment at level 30, treasure allowed) | always, 5 rolls | 5 |
| XP | always | 1,500 |

The five books are separate rolls, so each is a different random book. Nothing in this table is random apart from the enchantments.

The tower chests are a separate loot table (`chests/lich_tower`). They give 1 to 3 rolls from saddle, golden apple, diamond, enchanted golden apple, music discs 13 and wait, name tag, horse armor and a random enchanted book, plus smaller rolls of lapis, iron, gold, redstone, coal, ice, phantom membrane and other basics.

### What the drops unlock {#what-the-drops-unlock}

- **Ancient Anima** is the key part for three crafted blocks and items: the Staff of Suppression, the Table of Elevation and the Charged Ender Pearl. See [Crafting with boss drops](wiki:bosses-mass-destruction#crafting-with-boss-drops).
- The diamonds and the five books are plain wealth.

### Quest in the book {#quest-in-the-book}

In the group **The Deep**, chapter **The Lich and the Blossom**: *A Tower on the Horizon* (find the tower), *Soul Star* (optional), *The Night Lich* (kill it), *Night Vanquisher* (the mod's own advancement), *Five Books* and *Ancient Anima*. *A Second Fight* is optional. The capstone chapter has *Night Lich Counted*.

## Void Blossom {#void-blossom}

The Void Blossom is a huge flower in a cave. It does not move. Its boss bar is green with twelve notches.

### Where to find it {#where-to-find-it-2}

Its cave is an underground structure that can sit under most Overworld biomes: ocean, river, beach, mountain, hill, taiga, jungle and forest types, plains, sunflower plains, savanna types, desert, swamp, mangrove swamp, mushroom fields, ice spikes, snowy plains, stony shore, dripstone caves and lush caves. Caves are placed on a grid of 64 chunks with a separation of 24, so they are closer together than Lich Towers.

You can craft a **Void Lily** to point the way. Place the lily, and its pollen drifts toward the nearest cave within 50 chunks. The recipe is a lily of the valley and an amethyst shard (shapeless).

### How to summon it {#how-to-summon-it-2}

You do not summon it. A hidden spawner block in the cave checks once a second for a player within 40 blocks. When one is there, the Void Blossom appears and the block is gone. Walk in and it begins.

### Health and attacks {#health-and-attacks-2}

| Stat | Value | Source |
|---|---|---|
| HP | 350 | pack config |
| Armor | 4 (20 while it has no target) | pack config, code |
| Attack | 12 | pack config |
| Knockback resistance | 10 | code |
| Healing with no target | 0.5 HP per tick, up to the top of its current quarter | config |
| XP | 1,000 | config |

Its attacks:

- **Spikes.** Three bursts of void spikes in a small circle where it expects you to be. A marker shows the spot 20 ticks before they come up.
- **Spike wave.** Rings of spikes that spread across the floor in three bursts. It only does this when you are within 21 blocks.
- **Spore ball (below 75 % health).** A slow ball that damages and poisons you. It only uses it when you are within 21 blocks.
- **Petal blades (below 50 % health).** Three rows of eleven blades that cross the arena. You can see the row line up first.
- **Blossoms (at 75 %, 50 % and 25 %).** It plants eight Void Blossom plants on moss, 15 blocks away from it. Each plant heals the boss 10 HP every 3.2 seconds, up to the top of its current quarter. Below 50 % health three of the plants are walled in with Bramble Walls. Below 25 % six of them are.

**Thorns.** The stem and the neck hurt anyone who hits them with a melee weapon: you take 12 damage back. Arrows, tridents and other projectiles are safe, and so is the flower head.

### How to fight it {#how-to-fight-it-2}

- **Alone.** Bring a bow and plenty of food. Shoot the plants first when they appear, so the boss cannot heal. Keep moving: spike markers tell you where to step away from. Healing potions are better than golden apples for the spore poison.
- **In a group.** Have two players break the plants while the others keep it busy. One player should always stay outside 21 blocks, so it never gets the chance to use its close attacks on everyone.
- Do not trade sword blows with the stem. Hit the flower or shoot.

### Drops {#drops-2}

| Item | Chance | Amount |
|---|---|---|
| Void Thorn | always | 2 |
| Crystal Fruit | always | 2 to 3 |
| XP | always | 1,000 |

### What the drops unlock {#what-the-drops-unlock-2}

- **Void Thorn** is needed for the Earthdive Spear and the Charged Ender Pearl.
- **Crystal Fruit** is food that restores 4 hunger, always edible, and gives Regeneration II for 15 seconds, Instant Health and Resistance for 30 seconds.

### Quest in the book {#quest-in-the-book-2}

**The Deep**, chapter **The Lich and the Blossom**: *Void Blossom Cave*, *The Void Blossom*, *Extreme Weeding* (the mod's advancement), *Void Thorn*, *Crystal Fruit*, *Thorn Crafted* (craft the Void Lily) and *A Thorned Weapon* (the Earthdive Spear). *Both Down* finishes the pair. The capstone has *Void Blossom Counted*.

## Nether Gauntlet {#nether-gauntlet}

The Nether Gauntlet is a giant stone fist. It floats, spins and punches. Its boss bar is red with six notches. It is immune to Wither and poison.

### Where to find it {#where-to-find-it-3}

The Gauntlet Arena is a black bowl sunk into the Nether rock. It can generate in any Nether biome (it follows `#minecraft:is_nether`), at about Y 15, on a grid of 32 chunks with a separation of 16. It measures 47 by 26 by 47 blocks. The walls are polished blackstone bricks and the middle holds a sealed core.

The quest *Gauntlet Arena* gives you a locator for it.

### How to start the fight {#how-to-start-the-fight}

1. Dig into the arena. The quest text says the way in "was not made kind", so be ready to mine through the wall.
2. In the middle there is a sealed cube of Sealed Blackstone Bricks. This block behaves like bedrock. Inside it sits a plus-shaped group of five **Ancient Carved Blackstone** blocks. The tips of the plus are open to the arena room.
3. Mine one of the carved blocks with a pickaxe. It is slow (hardness 50) and needs a tool.
4. The Gauntlet wakes where the plus meets, and the stone around it breaks away over a few seconds.

### Health and attacks {#health-and-attacks-3}

| Stat | Value | Source |
|---|---|---|
| HP | 250 | pack config |
| Armor | 8 (24 while it has no target) | pack config, code |
| Attack | 16 | pack config |
| Punch explosion | speed times 1.5 normally, size 4.5 when energized | pack config |
| Knockback resistance | 10 | code |
| Healing with no target | 0.5 HP per tick | config |
| XP | 1,000 | config |

**Hit boxes.** In the mod's normal rules the Gauntlet only takes hits on its eye. Other hits clink off. **Nytheria has [Better Combat \[Fabric & Forge\]](wiki:mods/better-combat-fabric-forge), and the mod switches this rule off when Better Combat is loaded**, so every hit counts. This was read from the pack's jar: the Gauntlet's hit box class checks for Better Combat and then lets all damage through.

Its attacks arrive in order as its health drops:

- **Punch.** From the start. It flies its fist at you and explodes on impact.
- **Laser eye (below 85 % health).** It fires beams along the floor. Its damage is cut to 75 % during the beam.
- **Swirl punch (below 70 %).** A spinning punch.
- **Blindness (below 50 %).** It casts a spell that blinds you. It never does it twice within four moves.

### How to fight it {#how-to-fight-it-3}

- **Alone.** Bring fire resistance and strength potions (the quest *Sealed Blackstone* gives you one of each) and spare armor. Keep moving, and when you see the beam, step sideways. Sword hits count in this pack, so a strong melee weapon works.
- **In a group.** Keep the group small. The more players it kills, the more it heals back. Stay spread so one punch cannot catch two people.

### Drops {#drops-3}

| Item | Chance | Where |
|---|---|---|
| Blazing Eye | always | the chest it leaves behind |
| Ancient Debris | always | five lines of netherrack end in a block of ancient debris |
| XP | always | 1,000 |

When the Gauntlet dies, it explodes (strength 4). It then lays five lines of netherrack up to 8 blocks long, each ending in ancient debris, and puts a chest above where it stood. The chest holds one Blazing Eye (`chests/gauntlet`). The pack's per-player loot rules might apply to this chest, which has not been tested. See [Per-Player Loot](wiki:lootr-and-loot).

### What the drops unlock {#what-the-drops-unlock-3}

- **Blazing Eye** is needed for the Table of Elevation and the Blast Amplifier.
- **Ancient debris** smelts into netherite scrap.

### Quest in the book {#quest-in-the-book-3}

In **The Burning Road**, chapter **Rituals and Summons**: *Gauntlet Arena*, *Sealed Blackstone*, *The Nether Gauntlet*, *Through the Gauntlet* (the mod's advancement) and *The Blazing Eye*. The capstone has *Gauntlet Counted*.

## Obsidilith {#obsidilith}

The Obsidilith is a living obsidian monster in a purple-and-white arena. Its boss bar is purple with twelve notches. It is immune to Wither and poison.

### Where to find it {#where-to-find-it-4}

The Obsidilith Arena stands on the surface of the outer End islands. It is made of end stone bricks, purpur and obsidian, 33 by 47 by 33 blocks, with nine end rods. The mod lists these biomes: End highlands, End midlands, small End islands and End barrens (and some Oh The Biomes You'll Go End biomes that are not in the pack). Arenas are placed on a grid of 64 chunks with a separation of 32, at about Y 90.

### How to summon it {#how-to-summon-it-3}

1. Climb to the top of the arena. There is one **Obsidian Altar** there.
2. Use a vanilla **Eye of Ender** on the altar. The pack's End Remastered mod only blocks Eyes of Ender on the End portal frame, so this works. The quest *Altar Eye Placed* asks for exactly this.
3. After five seconds the altar breaks and the Obsidilith rises from it.

An Eye of Ender is an ender pearl and blaze powder, as in vanilla. It is not one of the 16 End Remastered eyes.

### Health and attacks {#health-and-attacks-4}

| Stat | Value | Source |
|---|---|---|
| HP | 300 | pack config |
| Armor | 14 | pack config |
| Attack | 16 | pack config |
| Anvil explosion | strength 4 | pack config |
| Knockback resistance | 10 | code |
| Healing with no target | 0.5 HP per tick | config |
| XP | 1,000 | config |

Its attacks:

- **Burst.** A ring of rifts around it. It uses it when you are within 6 blocks.
- **Wave.** A shockwave along the floor. At any range, less often when you are close.
- **Spike.** Obsidian rifts under where it thinks you will be. Only when you are 6 or more blocks away.
- **Anvil.** Falling anvil with an explosion. Only when you are 6 or more blocks away, and never twice in a row.
- **Pillar shield (at 75 %, 50 % and 25 % health).** It builds four obsidian pillars 13 blocks from it, each two blocks high with an **Obsidian Rune** on top. While any rune stands, it takes no damage. Break the runes to bring the shield down.

### How to fight it {#how-to-fight-it-4}

- **Alone.** Armor 14 makes weak weapons useless, so bring your strongest sword or a power-enchanted bow. When the pillars rise, break the runes first, then go back to the boss. Keep moving to avoid rifts.
- **In a group.** One player can keep it busy while others run to the runes. Spread out so a burst does not catch everyone.

### Drops {#drops-4}

| Item | Chance | Where |
|---|---|---|
| Obsidian Heart | always | shulker box on top of the death pillar |
| End city treasure roll | always, 1 roll | same box |
| Purpur Block | always | 64 |
| Obsidian | always | 64 |
| XP | always | 1,000 |

When it dies, a 16-block tower of obsidian rises where it stood, and a Shulker Box with the loot (`chests/obsidilith`) appears on the top. The box holds the Obsidian Heart, one roll of the vanilla End city treasure table, 64 purpur blocks and 64 obsidian. The pack's per-player loot rules might apply to this box, which has not been tested.

### What the drops unlock {#what-the-drops-unlock-4}

- **Obsidian Heart** is needed for the Earthdive Spear, the Staff of Suppression and the Blast Amplifier.

### Quest in the book {#quest-in-the-book-4}

In **The Far Shore**, chapter **Rites at the Edge**: *Obsidilith Arena*, *Obsidilith Approach*, *Altar Eye Placed*, *The Obsidilith* (the mod's advancement) and *Obsidian Heart*. The capstone has *Obsidilith Counted*. *The Far Shore Charted* needs the dragon, the Obsidilith and an End city.

## Crafting with boss drops {#crafting-with-boss-drops}

All recipes below are in the pack's jar. The boss drops are the only special parts.

| Result | Recipe | What it does |
|---|---|---|
| Earthdive Spear | Obsidian Heart on top, Void Thorn in the middle, Stick below (one column) | A spear with 250 durability that teleports you a short way through solid blocks |
| Staff of Suppression | Ancient Anima on top, Obsidian Heart in the middle, Obsidian below (one column) | Placed, it stops mob spawns in a 64-block range in every direction |
| Table of Elevation | Row 1: Ancient Anima. Row 2: Gold Ingot, Blazing Eye, Gold Ingot. Row 3: three Obsidian | Placed, it gives creative flight in a 7 by 7 column |
| Blast Amplifier | Row 1: three Obsidian. Row 2: Obsidian, Blazing Eye, Obsidian. Row 3: Obsidian, Obsidian Heart, Obsidian | Placed, it raises explosion power by 30 % in a 64-block range. It does not stack |
| Charged Ender Pearl | Void Thorn, Ender Pearl and Ancient Anima (shapeless) | Reusable pearl that gives brief resistance after the teleport |
| Void Lily | Lily of the Valley and Amethyst Shard (shapeless) | Placed, its pollen leads to the nearest Void Blossom cave |
| Brimstone Nectar | Netherite Scrap, Dragon's Breath and Ghast Tear (shapeless) | Resets nearby boss structures (tooltip) |

The Soul Star has no recipe. It only drops. The Brimstone Nectar is the item to remember if a fight went wrong. Its tooltip says it resets nearby boss structures, and the mod has a repair routine for all four arenas.

## Notes {#notes}

- **Not tested in play.** The tactics are advice from the attack code, not from a fight.
- **Per-player loot.** The Gauntlet's chest and the Obsidilith's box are made by the boss when it dies. Whether the pack's Lootr rules turn them into per-player loot has not been checked.
- **Source version.** The source on disk is the mod's 1.10.1 code. The pack runs jar 1.10.2. The loot tables, recipes, structures and tags on this page were read from the jar. The attack numbers come from the source.

## See also {#see-also}

- [Bosses](wiki:bosses) - all bosses and mini-bosses in a table.
- [The End](wiki:dimension-the-end) - where the Obsidilith lives.
- [The Nether](wiki:dimension-nether) - where the Gauntlet's arena generates.
- [Structures and dungeons](wiki:structures) - finding towers, caves and arenas.
- [The End Portal & the Ender Dragon](wiki:ender-dragon) - the other End boss.
- [Other bosses and mini-bosses](wiki:bosses-other) - Wither, Warden and the AdventureZ bosses.
