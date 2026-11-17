---
title: Twilight Forest Bosses
slug: bosses-twilight-forest
section: Story & quests
summary: The eight Twilight Forest bosses in unlock order, from the Naga to the Snow Queen. How to start each fight, HP, attacks, solo and group tactics, exact drops, recipes and quests.
---
[The Twilight Forest](wiki:mods/the-twilight-forest) adds eight bosses with a boss bar and no mini-bosses. Each one guards a landmark structure, and the structures open one after another through advancements called locks. It is a native Fabric port and does not use Nytheria Compat. This page belongs to the [Bosses](wiki:bosses) hub and covers all eight fights from the first step to the last drop. For the dimension itself, the portal, the biomes and the full lock chain, see [The Twilight Forest](wiki:dimension-twilight-forest).

All numbers on this page come from the pack's jar (`twilightforest-fabric-1.21.1-4.8.796`: loot tables, recipes, structures, tags and advancements), from the mod's compiled code, from the pack's own config and from the mod's public source for the attack patterns. The pack does not change the mod's boss values. Nobody tested the fights in play for this page; the tactics are advice drawn from the attack code.

## At a glance {#at-a-glance}

| Boss | Structure and biome | HP | How the fight starts | Opens | Quest chapter |
|---|---|---:|---|---|---|
| Naga | Naga Courtyard, forest biomes | 120 (200 Normal, 250 Hard) | Come within 50 blocks of the spawner | Lich Tower | The Pool and the Dusk |
| Twilight Lich | Lich Tower, forest biomes | 100 | Climb to the top room | Labyrinth, Yeti Cave, trophy pedestal | The Pool and the Dusk |
| Minoshroom | Labyrinth, swamp | 120 | Reach the boss room | Fire Swamp (after eating its stew) | Marsh, Maze and Fire |
| Hydra | Hydra Lair, fire swamp | 360 | Come within 50 blocks of the spawner | Highlands (with two more) | Marsh, Maze and Fire |
| Knight Phantoms | Knight Stronghold, dark forest | 6 x 35 | Reach the boss room (after the pedestal) | Dark Tower | The Dark Wood |
| Ur-Ghast | Dark Tower, dark forest centre | 250 | Reach the top room | Highlands (with two more) | The Dark Wood |
| Alpha Yeti | Yeti Cave, snowy forest | 200 | Reach the cave's boss chamber | Aurora Palace | Glacier and Aurora |
| Snow Queen | Aurora Palace, glacier | 200 | Reach the top wing | Highlands (with two more) | Glacier and Aurora |

HP is the mod's built-in value. The Naga is the only boss that gets more health from the game difficulty. No boss spawns on Peaceful, and a boss that is alive when you switch to Peaceful despawns.

## Before you go in {#before-you-go-in}

- **No Boss Ultimatum.** None of the eight is on the list in `bossultimatum.json5`, so repeated deaths do not heal them. See [Boss Ultimatum](wiki:bosses#boss-ultimatum) for the bosses it does cover.
- **No group health.** The pack sets `multiplayerFightAdjuster` to `NONE`. The mod's option that adds health per extra player and the one that adds extra loot rolls are both off, so a boss has the same HP and the same drops alone or with four friends.
- **Player Difficulty.** [Player Difficulty](wiki:mods/player-difficulty) scales these bosses at half strength (a 50 % share of damage taken and toughness, no bonus loot). See [Difficulty and player scaling](wiki:difficulty-scaling).
- **Peaceful.** Bosses do not spawn on Peaceful. The spawner block waits for you.
- **The drop chest.** With `bossesSpawnDropChests` on, a boss puts its loot into a chest where it stood: Twilight Oak or Canopy for the Naga and the Lich, Mangrove for Minoshroom and the Hydra, Dark for the Knights and the Ur-Ghast, Canopy for the Yeti and Twilight Oak for the Snow Queen. Loot only appears while the gamerule `doMobLoot` is on. The chests are not Lootr loot.
- **Locked structures.** If you walk into a structure you have not unlocked, you cannot break or place blocks and you cannot hurt hostile mobs inside. A Kobold with a hint book turns up (at most once a minute). The locked biomes hurt you too: Hunger in the swamp, fire in the fire swamp, Darkness in the dark forest, Frost in the snowy forest and glacier. The portal itself is never locked. The gamerule `tfEnforcedProgression` turns this off; the pack does not change it, but an old world could have it off.
- **Totem.** A Totem of Undying works from an accessory slot with [Charm of Undying (Fabric/Forge/Quilt)](wiki:mods/charm-of-undying-fabric-forge-quilt).
- **Ability key.** The Twilight Forest has four key actions in the default pack, and all four sit on [[H]], the shared ability key: Zoom With Goggles, See Red Thread with Goggles, Swap Hotbar and Cycle Item Display's Stored Maps. Hold [[H]] to open the Polybind wheel and pick one. See [Controls](wiki:controls).
- **Spawn point.** Beds work here, so sleep before a long trip. Dying is not the end: your things wait in a grave. See [Difficulty, Death & Graves](wiki:difficulty-scaling).
- **Finding the structures.** The eight boss structures sit on the mod's landmark grid, roughly 600 blocks apart. `/locate structure twilightforest:naga_courtyard` (and the other ids, such as `lich_tower`, `labyrinth`, `hydra_lair`, `knight_stronghold`, `dark_tower`, `yeti_cave`, `aurora_palace`) works. A Magic Map shows structures: first craft a Magic Map Focus (raven feather, torchberries and glowstone dust, shapeless), then put it in the middle of eight paper.

## The order of the fights {#the-order-of-the-fights}

Each structure checks one advancement. The advancement does not always mean "you killed the boss before":

1. **Naga.** Needs nothing.
2. **Twilight Lich.** Needs the Naga's lock (`progress_naga`).
3. **Minoshroom.** The Labyrinth needs the Lich's lock.
4. **Alpha Yeti.** The Yeti Cave also needs only the Lich's lock.
5. **Hydra.** The Hydra Lair needs the Labyrinth lock, and that lock is granted by **eating a Meef Stroganoff**, the stew Minoshroom drops. Killing Minoshroom alone does nothing. The quest book's text for The Third Lock says "defeat the Minoshroom", but the advancement itself is the stew.
6. **Knight Phantoms.** The Knight Stronghold needs the Trophy Pedestal advancement. Put **any boss trophy** on the pedestal in the stronghold's entrance chamber. Everyone within 16 blocks must already have the Lich's lock, or nothing happens. The pedestal only checks the trophy, so it is not used up.
7. **Ur-Ghast.** The Dark Tower needs the Knights' lock.
8. **Snow Queen.** The Aurora Palace needs the Yeti's lock.

Each lock has two ways in. You get it by killing the boss, by holding its trophy or a key drop, or by having been in the fight when it died. You also need the lock before it. So a friend can hand you a Naga trophy and you skip the first fight. The locks belong to each player, not to the world.

After the Lich the path splits into three branches: the swamp (Minoshroom, then the Hydra), the dark forest (pedestal, Knights, then the Ur-Ghast) and the snow (Yeti, then the Snow Queen). Do them in any order. For the lock chain as a table and the biome locks, see [The Twilight Forest](wiki:dimension-twilight-forest#progression-the-boss-chain).

## Naga {#naga}

The Naga is a giant serpent made of a head and up to twelve body segments. It fights in a courtyard in the open forest.

### Where to find it {#where-to-find-it}

The Naga Courtyard generates in eight biomes: clearing, dense forest, dense mushroom forest, firefly forest, forest, mushroom forest, oak savannah and spooky forest. It needs no advancement. The Lich Tower uses the same eight biomes.

### How to summon it {#how-to-summon-it}

You do not summon it. A hidden spawner checks for a player within 50 blocks and the Naga appears. It stays tied to the courtyard (a leash of about 46 blocks), and damage from things outside its home area is ignored. So do not shoot from far outside.

### Health and attacks {#health-and-attacks}

| Stat | Value |
|---|---:|
| HP, Easy | 120 |
| HP, Normal | 200 (+80) |
| HP, Hard | 250 (+130) |
| Melee damage | 5, plus knockback |
| Speed | 0.5 |
| Armor | none |
| XP | 217 |

The pack's world difficulty is not set anywhere in the files, so the HP you meet depends on your world. The Naga loses a body segment for every 12 HP it drops below the top, and it gets faster with every lost segment. It heals 1 HP per second after 30 seconds without damage.

Its moves loop in this order: intimidate, charge, circle, intimidate again.

- **Intimidate.** It stands and rattles for about one second.
- **Charge.** It runs at a point 5 blocks past you and tears through leaves and, while charging, other blocks too.
- **Stunned.** A normal charge into a hard block dazes it for 3 to 5 seconds. It cannot attack while dazed, and it ends the daze early if you deal more than 15 damage during it. The mod's own tip says it: "The Naga can be stunned by making it ram something hard."
- **Stunless charge.** The lower its HP and the higher the difficulty, the more often a charge does not stun it (up to half of them). Blocking this one with a shield costs 10 durability, disables the shield for 10 seconds and still hurts you for 4.
- **Circle.** It circles you at 12 to 16 blocks, then goes back to rattling.
- **Crumble.** If you stand on a block above its head, it smashes the blocks under you instead of charging.

### How to fight it {#how-to-fight-it}

- **Alone.** Fight in the open courtyard with a wall behind you, so charges end in the wall and stun it. Hit the head, move sideways during the rattle and never stand on blocks above it. Use a shield only against a normal charge (it costs 5 durability and dazes the Naga, and you take nothing). When a charge does not stun, the next one is the stunless kind. Ranged attacks work from inside the courtyard.
- **In a group.** Let one player bait the charges into walls and the others hit it while it is dazed. HP does not grow with the party.

### Drops {#drops}

| Item | Chance | Amount |
|---|---|---|
| Naga Scale | always | 6 to 11 (Looting adds 0 to 1 per level) |
| Naga Trophy | always | 1 |

### What the drops unlock {#what-the-drops-unlock}

- The Naga's lock opens the Lich Tower. You also get the lock by holding a Naga Scale or the trophy.
- **Naga Chestplate** (8 scales: `# #` / `###` / `###`) and **Naga Leggings** (7 scales: `###` / `# #` / `# #`). The chestplate comes with Fire Protection III and the leggings with Protection III.
- The trophy works on the Trophy Pedestal and makes a banner pattern with paper.

### Quest in the book {#quest-in-the-book}

In the chapter **The Pool and the Dusk**: *Naga Courtyard* (find it), *A Courtyard Cleared* (kill 4 hostile mobs), *The Naga* (kill it, 100 XP), *The First Lock* (100 XP and 32 torches), *Naga Trophy*, *Naga Scale* (hold 6) and *Two Trophies* (Naga and Lich). *Scale Armor* is optional.

## Twilight Lich {#twilight-lich}

The Twilight Lich is a ghostly mage in a tall tower. It is not the Night Lich of [Bosses of Mass Destruction](wiki:bosses-mass-destruction). The fight has three phases, and the first one cannot be won by plain hits.

### Where to find it {#where-to-find-it-2}

The Lich Tower stands in the same eight biomes as the Naga Courtyard and needs the Naga's lock. Its floors hold zombies, skeletons, creepers, endermen, death tomes and witches. Without the lock, the tower is protected and a Kobold hands you a book called "Notes on a Pointy Tower", which hints that a Naga scale breaks the curse.

### How to summon it {#how-to-summon-it-2}

Climb to the boss room at the top. The spawner there fires when you walk in (range 9 blocks).

### Health and attacks {#health-and-attacks-2}

| Stat | Value |
|---|---:|
| HP | 100 |
| Melee damage | 3 |
| Lich Bolt, direct hit | 6 |
| Shield layers | 6 |
| Shadow clones | up to 2 |
| Minions | 9 in total, at most 3 alive |
| Armor | none |
| XP | 217 |

- **Phase 1, shield.** Six shield layers block normal damage. A Twilight Scepter is in its hand. Every five seconds it fires a Lich Bolt (two thirds of the time) or a Lich Bomb, from itself and from each clone. It teleports around you and is invisible for a second after each teleport, when your hits do nothing. The clones cannot be hurt and have no loot. They vanish with the real Lich.
- **Breaking a layer.** One hit of more than 2 damage from a Lich Bolt, the Scepter of Twilight, magic damage (Harming potion) or a sonic boom removes one layer. Swinging at a bolt sends it back at the Lich for 6 and breaks a layer too. Bolts that clones or the Lich reflect do not hurt it in this phase.
- **Phase 2, minions.** With no shield left it holds a Zombie Scepter and calls Lich Minions (one each time its attack is ready, at most three at once). It now deflects bolts, so the Scepter of Twilight no longer works.
- **Phase 3, melee.** When no minions are left it picks up a Golden Sword and walks at you at 3 damage per hit. If it cannot reach you, it teleports into sight.

The mod's tip: hitting a minion with its own bolt makes it stronger.

### How to fight it {#how-to-fight-it-2}

- **Alone.** Bring a way to break six layers: stand near a wall and swing at its bolts, or throw splash and lingering Potions of Harming. The quest book says "Strike the real one, not the shadows." In phase 2, kill the minions fast, because they are weak. Phase 3 is a duel with a weak melee mob that teleports. Use a shield and burst it down.
- **In a group.** One player reflects bolts or throws potions to drop the shield, the others kill minions. HP is the same as solo.

### Drops {#drops-2}

| Item | Chance | Amount |
|---|---|---|
| One scepter: Twilight, Lifedrain, Zombie or Fortification | always one, 25 % each | 1 |
| Golden sword, helmet, chestplate, leggings or boots, each enchanted at level 10 to 40 | always, random pieces | 2 to 4 rolls (duplicates possible) |
| Ender Pearl | always | 1 to 4 |
| Bone | always | 5 to 9 |
| Exanimate Essence | always | 1 to 3 |
| Twilight Lich Trophy | always | 1 |

You get exactly one scepter, not all four. Looting adds 0 to 1 to the pearls, bones and essence per level.

### What the drops unlock {#what-the-drops-unlock-2}

- The Lich's lock is the big one. It opens the Labyrinth, the Yeti Cave and the pedestal step, and it ends the Hunger, Darkness and Frost effects of the swamp, dark forest and snowy forest. You also get it by holding the trophy or any scepter.
- **Scepters.** The Scepter of Twilight (99 uses) fires bolts with no cooldown. Life Draining (99) channels 1 damage every quarter second to a target within 20 blocks and heals you. The Zombie Scepter (9) calls a tame zombie with Strength II. Fortification (9) gives you 5 shield charges. A scepter at 0 uses just stops working. Craft it with an **Exanimate Essence** to recharge it fully, or use the Renewal enchantment.
- The trophy works on the pedestal and makes a banner pattern.

### Quest in the book {#quest-in-the-book-2}

In **The Pool and the Dusk**: *Lich Tower* (find it), *Three Floors* (kill 9 hostile mobs), *The Twilight Lich* (100 XP), *The Second Lock* (100 XP), *A Scepter Held*, *Lich Trophy* and *Two Trophies*.

## Minoshroom {#minoshroom}

Minoshroom is a big minotaur with a mushroom coat. It holds a Diamond Minotaur Axe and fights in the middle of a maze.

### Where to find it {#where-to-find-it-3}

The Labyrinth is an underground maze in the **swamp** only, and it needs the Lich's lock. The maze holds minotaurs, cave spiders, creepers, maze slimes, endermen and beetles, and a vault with a secret room. Without the lock, the swamp gives you Hunger and the Kobold's book is called "Notes on a Swampy Labyrinth".

### How to summon it {#how-to-summon-it-3}

Reach the boss room. The spawner there fires at 9 blocks.

### Health and attacks {#health-and-attacks-3}

| Stat | Value |
|---|---:|
| HP | 120 |
| Knockback resistance | 0.5 |
| Armor | none |
| XP | 100 |

Melee damage is not verified (the base is 2, plus the axe). It has no health phases.

- **Melee.** Plain hits at normal speed.
- **Charge.** From 5 to about 8 blocks away on the ground it winds up for one to two seconds (it sprints in place and looks at you), then runs at a point just past you and strikes once. It breaks blocks on the way. The axe has the tooltip "Extra damage while charging."
- **Ground slam.** If you stay within 3 blocks it winds up for 1.5 to 3 seconds, then everything standing on the ground within 7.5 blocks takes half its attack damage and is thrown up a little. It waits 10 to 20 seconds between slams. The mod's tip: "The Minoshroom will perform a slam attack if a player lingers too close to it." A jump at the moment of impact should avoid it.

### How to fight it {#how-to-fight-it-3}

- **Alone.** Keep 6 to 8 blocks away and sidestep when the charge wind-up ends, because charges run in a straight line. Never stay within 3 blocks. The fences in the boss room give cover. Clear the maze slimes and minotaurs first and use a bow between charges. The labyrinth is dark, so bring night vision if you have it.
- **In a group.** One player pulls the charge and the slam, the others hit from the sides.

### Drops {#drops-3}

| Item | Chance | Amount |
|---|---|---|
| Meef Stroganoff | always | 2 to 5 |
| Diamond Minotaur Axe | always | 1 |
| Minoshroom Trophy | always | 1 |

### What the drops unlock {#what-the-drops-unlock-3}

- **Eat a Meef Stroganoff.** That is what grants the Labyrinth lock, which opens the Hydra Lair and the Fire Swamp ("acclimatize your body to the dangerous heat"). So do not craft or save all the stew away. The stew is also plain food.
- The **Diamond Minotaur Axe** is a strong axe with extra damage while you charge. No recipe uses it.
- The trophy works on the pedestal and makes a banner pattern.

### Quest in the book {#quest-in-the-book-3}

In **Marsh, Maze and Fire**: *Labyrinth* (find it), *Maze Cleared* (kill 12 hostile mobs), *The Minoshroom* (100 XP), *The Third Lock* (100 XP and a Fire Resistance potion), *Diamond Minotaur Axe*, *Three Trophies*, *A Trophy Shelf* (Minoshroom and Hydra trophies) and *Marsh Behind You*. *Minotaur Tracks* (kill 5 minotaurs) is a side quest.

## Hydra {#hydra}

The Hydra is a huge multi-headed beast in the fire swamp, with seven head slots and five neck segments each. It is the longest fight of the eight.

### Where to find it {#where-to-find-it-4}

The Hydra Lair stands on the surface in the **fire swamp** only and needs the Labyrinth lock. Without it the fire swamp sets you on fire every three seconds, and the Kobold's book is "Notes on the Fire Swamp".

### How to summon it {#how-to-summon-it-4}

Come within 50 blocks of the spawner in the lair.

### Health and attacks {#health-and-attacks-4}

| Stat | Value |
|---|---:|
| HP | 360 |
| Armor | none, but see below |
| Bite damage | 48 |
| Flame breath | 19 per hit, plus fire for 3 seconds |
| Mortar | damage not verified |
| XP | 511 |

- **Closed mouths take 1/8 damage.** Your hits are divided by 8 unless a head's mouth is open (more than half open). Hits on an open head count in full against the boss and against that head. The body, legs and tail always take the divided damage.
- **Heads.** It starts with 3 active heads and can have up to 7. A head dies after 120 damage. For each head you kill, two grow back (one after 7 seconds, the other from a random dead head), so killing heads is not a lasting answer. The mod's tip says "For each head slain, the Hydra will regrow two in its place!"
- **Bite (the first three heads only).** A head picks you from 4 to 10 blocks, winds up for several seconds (about 6 in the code), then bites for 48 and knocks you back. A shield takes 112 durability and is disabled for 10 seconds. Dodge it.
- **Flame breath (any head).** A beam of up to 30 blocks for 5 seconds. The target point follows you slowly.
- **Mortar (any head).** Three mortar shots from 8 to 32 blocks. You can deflect them (a mod tip).
- Flame and mortar are fire damage, so a Fire Resistance potion stops both. Knockback does not work on it.
- It terrain-smashes blocks under and around it. After 50 seconds without damage it heals 1 HP every quarter second.

### How to fight it {#how-to-fight-it-4}

- **Alone.** Drink a Fire Resistance potion first (the Third Lock quest gives you one). Stay close to the body: the heads have to bend down to bite you, and flame and mortar need range. Circle sideways and hit a head only while its mouth is open (it opens before a bite, a flame or a mortar). Bring food. The fight is long.
- **In a group.** Spread around the body so each player faces a different head. The side attacks only fire at players on that head's side. HP does not grow with the party, and everyone within 50 blocks takes part.

### Drops {#drops-4}

| Item | Chance | Amount |
|---|---|---|
| Hydra Chop | always | 5 to 35 (Looting adds 0 to 1 per level) |
| Fiery Blood | always | 7 to 10 (Looting adds 0 to 2 per level) |
| Hydra Trophy | always | 1 |

### What the drops unlock {#what-the-drops-unlock-4}

- The Hydra's lock is one of three needed for the Highlands, together with the Ur-Ghast and the Snow Queen. See [The Twilight Forest](wiki:dimension-twilight-forest).
- **Hydra Chop** is food that fills the hunger bar completely when eaten. Three chops, a bundle and a Traveller's Vest craft the Efficient Eater modifier.
- **Fiery Blood** is a fiery vial (like Fiery Tears). See [Crafting with boss drops](wiki:bosses-twilight-forest#crafting-with-boss-drops).
- The trophy works on the pedestal and makes a banner pattern.

### Quest in the book {#quest-in-the-book-4}

In **Marsh, Maze and Fire**: *Fire Swamp* (reach the biome), *Hydra Lair* (find it), *The Hydra* (100 XP), *The Fourth Lock* (100 XP), *Hydra Chop*, *Fiery Blood*, *Fiery Tools*, *Fire Resistance*, *Three Trophies* and *A Trophy Shelf*. *Three Heads Counted* and *Fire-Proof Ground* are optional.

## Knight Phantoms {#knight-phantoms}

This is one fight against six ghost knights that share a single boss bar. They are invisible and tough while they float, and become solid when they dive at you.

### Where to find it {#where-to-find-it-5}

The Knight Stronghold lies underground in the **dark forest** and needs the Trophy Pedestal advancement. Inside you meet goblin knights, blockchain goblins, helmet crabs, slime beetles, redcap sappers, kobolds, creepers and slimes. The dark forest itself needs the Lich's lock, or you get Darkness.

### How to summon it {#how-to-summon-it-5}

1. Have the Lich defeated.
2. Go to the pedestal in the access chamber and put **any boss trophy** on it, for example the Naga trophy. Everyone within 16 blocks needs the Lich's lock. This gives the Trophy Pedestal advancement and opens the main part of the stronghold.
3. Go through the vanishing doors to the boss room. The spawner there (range 9) spawns **six** Knight Phantoms in a ring of 4 blocks.

On Hard the sixth phantom gets a Knightmetal Shield.

### Health and attacks {#health-and-attacks-5}

| Stat | Value |
|---|---:|
| HP | 35 each, 210 in total |
| Damage while charging | 8 (a haunt hit) |
| Armor | 5 times the normal value while it floats |
| XP | 93 each |

The phantoms fly through walls and take no fall damage. When one dies, its drops go into another phantom's inventory, and the last one to die puts everything into the Dark Chest. Phantoms cycle through formations: hover, large and small circles in both directions, and four straight charge lines. Each phantom takes a turn to attack you. Only then is it visible, bigger and solid, with the armor bonus off. The mod's tip: "Knight Phantoms take a lot less damage if they're invisible. Try to target the visible one when fighting them!"

### How to fight it {#how-to-fight-it-5}

- **Alone.** Stand in the middle with your back to a wall. Wait for a knight to dive at you and hit that one with your best burst. A bow or crossbow helps while they hover. A shield blocks charges. Expect 8 damage a hit, so wear armor.
- **In a group.** Each player takes one knight. On Hard, the shield knight is the last one to kill: use a flank or an axe.

### Drops {#drops-5}

Each of the six phantoms rolls the weapon and armor pools once, and the last one adds the trophy.

| Item | Chance per phantom | Notes |
|---|---|---|
| Knightmetal sword, pickaxe or axe | 4 rolls at 17 % each, so 52 % for at least one | enchanted at level 20 |
| Phantom Helmet or Chestplate | 2 rolls at 17 % each, so 31 % for at least one | enchanted at level 20 |
| Phantom Helmet or Chestplate (rare pool) | 1 roll at 17 % | enchanted at level 30 |
| Knight Phantom Trophy | always, from the last one | 1 |

Over all six, expect about 4 tools, 2 armor pieces and 1 rare piece. Only the trophy is guaranteed. Looting adds rolls (by how much is not verified).

### What the drops unlock {#what-the-drops-unlock-5}

- The Knights' lock opens the Dark Tower, takes the Darkness off the dark forest centre, and "the devices of the tower obey you". You also get it by holding the trophy.
- **Knightmetal tools** drop directly. Armor shards come from goblin knights, helmet crabs and blockchain goblins. Nine shards make an Armor Shard Cluster, which smelts (or blasts) into a Knightmetal Ingot. See [Crafting with boss drops](wiki:bosses-twilight-forest#crafting-with-boss-drops).
- **Phantom armor** is never lost on death.

### Quest in the book {#quest-in-the-book-5}

In **The Dark Wood**: *Pedestal Found*, *The Trophy Pedestal* (100 XP), *Knight Stronghold* (find it), *Skeletal Guards* (kill 10 hostile mobs), *Knight Phantoms* (the quest wants three kills, 100 XP), *The Fifth Lock* (100 XP and a Night Vision potion) and *Knightmetal Tools*. *Phantom Helmet*, *Phantom Chestplate* and *Knightmetal Armor* are optional.

## Ur-Ghast {#ur-ghast}

The Ur-Ghast is a huge ghast that floats near the roof of the Dark Tower. You have to pull it down before you can hurt it for real.

### Where to find it {#where-to-find-it-6}

The Dark Tower stands on the surface in the **centre of the dark forest** and needs the Knights' lock. Its wings are full of carminite golems, ghastlings, ghastguards, broodlings, pinch beetles, skeletons and witches, and some doors need a Tower Key. The tower is protected until you have the lock (the Kobold's book is "Notes on a Wooden Tower"). Standing at its wall and trying to break a block shows you the red protection box.

### How to summon it {#how-to-summon-it-6}

Reach the top boss room. The spawner there fires at 9 blocks. The Ur-Ghast flies high, out of reach. The mod's tip: it "can be pulled down from the sky using Ghast Traps". Kill Carminite Ghastlings next to a Ghast Trap block to charge it, and power the trap with redstone. A guide says three ghastlings charge it; the trap block itself was not read.

### Health and attacks {#health-and-attacks-6}

| Stat | Value |
|---|---:|
| HP | 250 |
| Fireball, direct hit | 16 (does not break blocks) |
| Armor | none |
| Knockback | none (resistance 1.0) |
| XP | 317 |

It is immune to fire and falls, and it flies through walls.

- **Normal phase.** A volley of three fireballs: one aimed at you and two scattered up to 8 blocks around you. A warning shows half a second before it fires, and a cycle takes about 3 seconds. It only fires if you are within 64 blocks and in sight.
- **Tantrum.** After it has lost 10 HP, it enters a tantrum. In the tantrum all damage to it is divided by 10, it has no target and cries, and everyone standing under open sky within 16 blocks below it takes 3 damage every half second. It spawns Carminite Ghastlings at up to two trap spots and eats touching ghastlings to heal 2 HP each. How long the tantrum lasts is not verified (the code suggests it ends after it has lost 18 HP at one tenth strength).
- **Reflection.** A fireball you hit back ignores its protection and does full damage.

### How to fight it {#how-to-fight-it-6}

- **Alone.** Hit its fireballs back with a swing and add ranged damage while it fires. Do not waste burst in the tantrum, because only a tenth of it counts. Take cover under a roof, because the tear damage needs open sky. Kill the ghastlings, and use the Ghast Trap to pull it into sword range.
- **In a group.** One player runs the trap and the ghastlings, the others shoot or reflect fireballs. HP is the same as solo.

### Drops {#drops-6}

| Item | Chance | Amount |
|---|---|---|
| Carminite | always | 4 to 12 (4 rolls of 1 to 3) |
| Fiery Tears | always | 2 to 10 (2 rolls of 1 to 5) |
| Ur-Ghast Trophy | always | 1 |

### What the drops unlock {#what-the-drops-unlock-6}

- The Ur-Ghast's lock is the second of the three for the Highlands.
- **Carminite** makes the Carminite Builder and Carminite Reactor and the Carminite Block. **Fiery Tears** are fiery vials, exactly like Fiery Blood. See [Crafting with boss drops](wiki:bosses-twilight-forest#crafting-with-boss-drops).
- The trophy makes a banner pattern with paper.

### Quest in the book {#quest-in-the-book-6}

In **The Dark Wood**: *Dark Tower* (find it), *Tower Floors* (kill 16 hostile mobs), *The Ur-Ghast* (100 XP), *The Sixth Lock* (250 XP), *Dark Wood Done* (hold the trophy, 250 XP), *Fiery Tears*, *Carminite Glow*, *Carminite Used*, *Tears Crafted*, *Fiery Set* and *The Protection Box*. *A Ghast Trap* is the book's own build quest (a stone box with a hatch), not the mod's trap block.

## Alpha Yeti {#alpha-yeti}

The Alpha Yeti is the boss of the snowy forest. It does not rush you. It throws ice bombs from a distance, and it ignores your arrows until it has been hurt another way.

### Where to find it {#where-to-find-it-7}

The Yeti Cave is carved into the ground in the **snowy forest** only. It needs only the **Lich's lock**, so you can come here before the Labyrinth. Without the lock you get Frost and the book "Notes on an Icy Cave". The cave holds 1 to 2 normal yetis.

### How to summon it {#how-to-summon-it-7}

Go to the boss chamber at the back. The spawner there fires at 9 blocks.

### Health and attacks {#health-and-attacks-7}

| Stat | Value |
|---|---:|
| HP | 200 |
| Melee damage | 1 |
| Ice Bomb, direct hit | 2 (10 on frost-vulnerable mobs), plus Frosty |
| Landing smash | 5 to everything within 5 blocks |
| Knockback resistance | 0.5 |
| XP | 317 |

- **Ranged phase.** From 4 or more blocks away it throws an ice bomb every two seconds. It ignores projectile damage until something else has hurt it. The bombs are more accurate on higher difficulty.
- **Rampage.** Once hurt, it hops on the spot for 9 seconds and roars. Ice falls from the ceiling at random spots within 30 blocks, and every second ice also falls above you. It throws extra bombs. The mod's tip: "The Alpha Yeti's rampage causes blocks to become dislodged from the ceiling. Watch out for falling icicles!"
- **Tired.** After the rampage it is tired for 5 seconds: it cannot move or jump, and projectiles hurt it again. Then it needs another hit before the next rampage.
- It grabs and throws what it holds, and you can be flung and take landing damage.

### How to fight it {#how-to-fight-it-7}

- **Alone.** Open with a melee hit. Arrows do nothing at first. Back out toward the middle of the cave, away from walls and the ceiling, until the rampage ends. Then burst it during the five tired seconds. Bring a Resistance potion or warm food against the Frost.
- **In a group.** One player hits it to start the rampage, the others stay under cover, and everyone attacks in the tired window.

### Drops {#drops-7}

| Item | Chance | Amount |
|---|---|---|
| Alpha Yeti Fur | always | 6 (Looting adds 0 to 1 per level) |
| Ice Bomb | always | 6 (Looting adds 0 to 1 per level) |
| Alpha Yeti Trophy | always | 1 |

### What the drops unlock {#what-the-drops-unlock-7}

- The Yeti's lock opens the glacier (no more Frost there) and the Aurora Palace. You also get it by holding the fur or the trophy.
- **Yeti armor** from Alpha Yeti Fur, see [Crafting with boss drops](wiki:bosses-twilight-forest#crafting-with-boss-drops).
- **Ice Bombs** are throwable: water becomes ice, lava becomes obsidian, snow forms, and plain yetis turn to packed ice.

### Quest in the book {#quest-in-the-book-7}

In **Glacier and Aurora**: *Yeti Cave* (find it), *Five Yetis* (kill 5 yetis) and *Cave Torches* (place 20 torches), *The Alpha Yeti* (100 XP), *The Seventh Lock* (100 XP and a bow), *Alpha Yeti Fur* (hold 2), *An Ice Bomb*, *An Ice Bomb Thrown* and *A Yeti Fur Set*. *Yeti Hunt* (50 yetis) and *Arctic Armor* are optional.

## Snow Queen {#snow-queen}

The Snow Queen is the last of the eight. She floats in the Aurora Palace behind a ring of ice shields.

### Where to find it {#where-to-find-it-8}

The Aurora Palace stands on the surface in the **glacier** only and needs the Yeti's lock. Without it the glacier gives you Frost, and the Kobold's book is "Notes on Auroral Fortification". The palace holds snow guardians and ice cores.

### How to summon it {#how-to-summon-it-8}

Reach the top wing. The spawner there fires at 9 blocks.

### Health and attacks {#health-and-attacks-8}

| Stat | Value |
|---|---:|
| HP | 200 |
| Melee damage | 7 |
| Ice beam | 4 per hit, plus Frost |
| Knockback resistance | 0.75 |
| Armor | none |
| XP | 317 |

She flies. Seven ice shield parts orbit her (six around her and one below). They cannot be hurt and block melee and ordinary hits, and only piercing arrows pass through. How exactly damage reaches the Queen herself through them is not verified. She loops through three steps:

- **Summon.** She summons up to six Ice Crystals, each aimed at you. This step lasts until her summons are used up and none of hers is alive nearby.
- **Drop.** She hovers over you and crushes down. She needs 2 to 4 successful drops. Warning particles show it. The crush damage is not verified.
- **Beam.** She breathes an ice beam. This step ends after she has taken 25 damage in it, and then she summons again.

### How to fight it {#how-to-fight-it-8}

- **Alone.** Kill the Ice Crystals fast, because she does not move on without that. Step sideways when she hovers over you. Keep hitting her during the beam step. It is the only step that ends by damage, so save your burst for it. Use piercing arrows or a swing in the gaps between the shields. The book says: "Break them from a distance." Bring Resistance potions or warm food against the Frost.
- **In a group.** Split the work between crystal killers and damage dealers. The beam step ends sooner with more damage.

### Drops {#drops-8}

| Item | Chance | Amount |
|---|---|---|
| Triple Bow or Seeker Bow | always one, 50 % each | 1 |
| Packed Ice | always | 7 to 28 (1 to 4 rolls of 7) |
| Snowball | always | 32 to 80 (2 to 5 rolls of 16) |
| Snow Queen Trophy | always | 1 |

You get one bow, not both. Looting adds 0 to 1 roll to the ice.

### What the drops unlock {#what-the-drops-unlock-8}

- The Snow Queen's lock is the eighth lock and the last of the three for the Highlands.
- The **Triple Bow** fires three arrows and the **Seeker Bow** fires homing arrows. No recipe uses either.
- The trophy makes a banner pattern with paper.

### Quest in the book {#quest-in-the-book-8}

In **Glacier and Aurora**: *Aurora Palace* (find it), *Ice Guards* (kill 10 guards), *The Frozen Gate*, *The Snow Queen* (100 XP), *Snow Queen Trophy*, *A Trophy Hall* (Yeti and Snow Queen trophies), *Trophies of Eight* (all eight trophies, 250 XP) and *The Eighth Lock*. The last one needs all eight advancements and pays 15 levels plus one random cache item (diamonds, emeralds, XP bottles, ironwood or steeleaf ingots, knightmetal ingots, a Mending book, warp scrolls, even a dragon egg). *Seeker Bow* and *Triple Bow* are optional. *The Final Plateau* and *A Castle Seen* are walking quests.

## Crafting with boss drops {#crafting-with-boss-drops}

All recipes below are in the pack's jar. The boss drops are the special parts.

| Result | Recipe | What it does |
|---|---|---|
| Naga Chestplate | 8 Naga Scale, `# #` / `###` / `###` | Armor with Fire Protection III |
| Naga Leggings | 7 Naga Scale, `###` / `# #` / `# #` | Armor with Protection III |
| Fiery Ingot | Fiery Blood or Fiery Tears (a fiery vial) and an iron ingot, shapeless | Ingredient for fiery tools and armor |
| Fiery Sword | Iron Sword, 2 fiery vials and a Blaze Rod | Upgrade of the iron sword, no ingot needed |
| Fiery Pickaxe | Iron Pickaxe, 3 fiery vials and 2 Blaze Rods | Smelts the blocks it breaks |
| Fiery Helmet | Iron Helmet and 5 fiery vials | Armor (the other pieces work the same way) |
| Armor Shard Cluster | 9 armor shards, shapeless | Smelt it (200 ticks) or blast it (100 ticks) into 1 Knightmetal Ingot |
| Knightmetal tools and armor | Knightmetal ingots in the usual tool and armor patterns | Strong tools and armor |
| Carminite Builder | 4 Carminite on the sides, a Dispenser in the middle, 4 encased towerwood in the corners | A tower device |
| Carminite Reactor | Same, with redstone ore in the middle | A tower device |
| Carminite Block | 8 Carminite around 1 Carminite | Storage block |
| Alpha Yeti Helmet | 5 Alpha Yeti Fur, `###` / `# #` | Armor with Protection II |
| Alpha Yeti Chestplate | 8 Alpha Yeti Fur, `# #` / `###` / `###` | Armor with Protection II |
| Alpha Yeti Leggings | 7 Alpha Yeti Fur, `###` / `# #` / `# #` | Armor with Protection II |
| Alpha Yeti Boots | 4 Alpha Yeti Fur, `# #` / `# #` | Armor with Protection II and Feather Falling IV |

Each trophy plus one paper makes the banner pattern for that boss. Trophies are not used for anything else in crafting.

## Notes {#notes}

- **Not tested in play.** The tactics are advice from the attack code, not from a fight.
- **World difficulty.** The pack's files do not set it. The Naga's HP (120, 200 or 250), the sixth Knight's shield and the accuracy of the Yeti's bombs depend on it.
- **Version.** The pack jar is 4.8.796. Attack numbers, XP and the AI details come from the mod's public 1.21.1 source and were not re-checked against every constant of that jar. Attributes, loot tables, structures, advancements and the difficulty modifiers were read in the jar.
- **Not verified.** Minoshroom's melee, charge and slam damage, the Hydra's mortar damage, the Lich Bomb damage, the Snow Queen's crush damage and beam rate, the Ur-Ghast's tantrum length, how the Looting enchantment changes the Knight Phantom rolls, and how the Knights schedule their formations.
- **The unfinished boss.** The mod's boss list also holds `twilightforest:plateau_boss`, linked to the Final Castle on the plateau. It has no name, no spawn egg and an empty loot table. The castle needs the Troll Cave's Lamp of Cinders, and the mod itself says progression ends there. This site does not count it as a ninth boss.

## In the quest book {#in-the-quest-book}

**The Twilight Forest** has 4 chapters and 160 quests: *The Pool and the Dusk*, *Marsh, Maze and Fire*, *The Dark Wood* and *Glacier and Aurora*. Each boss has a kill quest, a lock quest and trophy quests. The [chapter map](wiki:quest-book#chapter-map) shows the whole book. The quest book calls the eight bosses locks and counts them in a different order from the mod: Naga, Lich, Minoshroom, Hydra, Knights, Ur-Ghast, Yeti, Snow Queen.

## See also {#see-also}

- [Bosses](wiki:bosses) - all bosses and mini-bosses with HP and location.
- [The Twilight Forest](wiki:dimension-twilight-forest) - the dimension, its portal, biomes and the lock chain.
- [Bosses of Mass Destruction](wiki:bosses-mass-destruction) - the Night Lich is a different boss from the Twilight Lich.
- [L_Ender's Cataclysm bosses](wiki:bosses-cataclysm) - the other group that Boss Ultimatum does not cover.
- [Controls](wiki:controls) - the shared H ability key.
- [Difficulty, Death & Graves](wiki:difficulty-scaling) - what happens when a fight goes wrong.
- [Structures and dungeons](wiki:structures) - finding landmarks.
