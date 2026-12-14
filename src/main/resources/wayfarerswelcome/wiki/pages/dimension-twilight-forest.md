---
title: The Twilight Forest
slug: dimension-twilight-forest
section: World
summary: Throw a diamond into a pool of water to get in. 22 biomes, a locked boss chain from the Naga to the Snow Queen, 160 quests and a world that runs at 1:8 scale.
---
The Twilight Forest is a dusk dimension where the sky never changes. You open it with a small pool of water, a ring of plants and one diamond. It comes from [The Twilight Forest](wiki:mods/the-twilight-forest) 4.8.796, a native Fabric port, so it does not use Wayfarer's Compat. The quest book has a whole group for it, *The Twilight Forest*, with 4 chapters and 160 quests.

The dimension is built as a ladder. Eight bosses each hold a lock, and the next biome stays sealed until you open it. This page shows how to get in, what order to walk, what every lock needs and what you can bring home. It belongs to the [Dimensions](wiki:dimensions) overview.

## Quick facts {#quick-facts}

| Fact | Value |
|---|---|
| Dimension id | `twilightforest:twilight_forest` |
| Added by | [The Twilight Forest](wiki:mods/the-twilight-forest) 4.8.796 |
| How to get in | A pool of water with plants around it, then a thrown diamond |
| Frame block | None |
| Way back | Step into the pool you arrived in. The pack keeps the return portal usable |
| Beds work | Yes |
| Respawn anchors work | No |
| Fixed time | 13000, a permanent dusk |
| Height (min Y / height) | -32 / 288 |
| Coordinate scale | 1 to 8: one block here is eight blocks in the Overworld |
| Quest group | *The Twilight Forest*: *The Pool and the Dusk*, *Marsh, Maze and Fire*, *The Dark Wood*, *Glacier and Aurora* |

The 1:8 scale is a real shortcut. A short walk in the Forest covers a long way at home, which makes it a good way to travel between far apart bases. It also means your Overworld coordinates and your Forest coordinates do not match, so write down both when you build a portal.

## How to get there {#how-to-get-there}

You can build the portal anywhere in the Overworld. There is no frame to craft.

1. **Dig a pool.** Make a pool of water at least 2 by 2. The quest book builds a 3 by 3 pool. Water has to be real water, not a block of something else.
2. **Ring it with soil.** The edge of the pool must be made of dirt-type blocks (grass blocks, dirt, coarse dirt, podzol, mud and similar), farmland or dirt paths.
3. **Add plants.** Put plants on the edge: flowers, short grass, ferns, saplings, leaves, mushrooms, sweet berry bushes and many more all count. The quest book uses flowers at the corners.
4. **Throw a diamond into the water.** Stand at the edge and drop a diamond in. Lightning strikes the pool, and the portal glows.
5. **Walk in.** You arrive in a pool in the Forest. Step back into that pool to come home.

:::tip Small pool, big result
A 3 by 3 pool with grass around it and a few flowers is plenty. Pools can be as big as 64 water blocks, but you gain nothing from that.
:::

The lightning that opens the portal can set things on fire around the pool (`destructivePortalLightning` is on), so build away from your wooden house.

### What the pack changes about the portal {#what-the-pack-changes-about-the-portal}

| Setting | Pack value | What it means for you |
|---|---|---|
| `portalUnlockedByAdvancement` | empty | No advancement is needed to open the portal |
| `disablePortalCreation` | `false` | Anyone can make a portal |
| `portalCreationPermission` | `0` | No special permission level is needed |
| `maxPortalSize` | `64` | The largest pool the mod will check |
| `checkPortalPlacement` | `true` | The mod looks for a safe place before it forms the portal |
| `destructivePortalLightning` | `true` | The lightning can start fires |
| `shouldReturnPortalBeUsable` | `true` | The return pool works without an item |
| `allowPortalsInOtherDimensions` | `false` | You can only build the portal in the Overworld |
| `newPlayersSpawnInTF` | `false` | New players start in the Overworld |

## What to bring on your first trip {#what-to-bring-on-your-first-trip}

The first area, the clearing and its forests, is gentle. Pack for a long stay anyway, because the pool is your only quick way home. Wild waystones do not generate here, so build your own if you want a fast trip back. See [Waystones](wiki:waystones).

- A bed, torches or lanterns, and a stack of food. The sky never changes, so night is a state of mind.
- A bucket of water and plenty of cobblestone for the Fire Swamp later.
- A map. Craft it inside the Forest and it records the Forest, not your Overworld.
- Armor and a good weapon for the first fight, the Naga.

## How the Forest is laid out {#how-the-forest-is-laid-out}

The dimension has 22 biomes, all from the mod. They sit on a grid with the safe ones near the pool and the dangerous ones further out. The mod's own hints say progression biomes come in clusters of four mini-boss areas around one main boss, and that clusters sit roughly 600 blocks apart, so the next boss is never far.

| Area | Biomes | What is there |
|---|---|---|
| Start | Clearing, Forest, Dense Forest, Firefly Forest, Oak Savannah, Mushroom Forest, Dense Mushroom Forest, Spooky Forest, Enchanted Forest, Lake, Stream | Naga Courtyard, Lich Tower, Hedge Maze, hollow hills, camps |
| Swamps | Swamp, Fire Swamp | Labyrinth (Swamp), Hydra Lair (Fire Swamp) |
| Dark side | Dark Forest, Dark Forest Center | Knight Stronghold (Dark Forest), Dark Tower (Dark Forest Center) |
| Cold | Snowy Forest, Glacier | Yeti Cave (Snowy Forest), Aurora Palace (Glacier) |
| Late | Highlands, Highlands Underground, Thornlands, Final Plateau | Giant House and Troll Cave (Highlands), Final Castle (Final Plateau) |
| Below | Underground | Cave layer |

### Locked biomes {#locked-biomes}

Each boss structure and its biome is locked until you earn an advancement. Walk into a locked area and the game shows **Biome Locked!** and **Check your advancements**. At the Dark Tower the quest book describes the lock as a pale protection box that closes around you when you try to break a block.

The locks come from the gamerule `tfEnforcedProgression`. The pack does not set it, so it keeps the mod's default, which is on. Server owners can switch it off, but then the whole ladder falls apart, so most friends keep it on.

## Progression: the boss chain {#progression-the-boss-chain}

The mod's advancements decide what opens next. They are per player, not per world, so each of you walks the ladder yourself. The order is not a straight line: after the Lich it splits into three branches.

| # | Boss | Where | Needs first | What defeating it opens |
|---:|---|---|---|---|
| 1 | Naga | Naga Courtyard (Clearing and forest biomes) | Nothing | Lich Tower |
| 2 | Twilight Lich | Lich Tower (same biomes) | Naga | Labyrinth, Yeti Cave, the trophy pedestal |
| 3a | Minoshroom | Labyrinth (Swamp) | Lich | Fire Swamp, but only after you eat the **Meef Stroganoff** it drops |
| 4a | Hydra | Hydra Lair (Fire Swamp) | Labyrinth, Meef Stroganoff | Counts toward the Highlands |
| 3b | Alpha Yeti | Yeti Cave (Snowy Forest) | Lich | Aurora Palace |
| 4b | Snow Queen | Aurora Palace (Glacier) | Alpha Yeti | Counts toward the Highlands |
| 3c | Knight Phantoms | Knight Stronghold (Dark Forest) | Lich, plus any boss trophy placed on the **trophy pedestal** in the Dark Forest ruins | Dark Tower |
| 4c | Ur-Ghast | Dark Tower (Dark Forest Center) | Knight Phantoms | Counts toward the Highlands |

After the Hydra, the Snow Queen and the Ur-Ghast are all down, the Highlands open: the **Giant House** and the **Troll Cave** unlock. Find the **Lamp of Cinders** in the Troll Cave and you can burn away the thorn barriers around the Final Plateau. The Final Castle there is unfinished in this version of the mod, so the plateau is the end of the road, and walking on it gives the advancement *End of Progression*.

The quest book walks you through the eight bosses in a single line (it calls them locks): Naga, Lich, Minoshroom, Hydra, Knight Phantoms, Ur-Ghast, Alpha Yeti, Snow Queen. That order is a fine plan, but the mod itself lets you do the three branches in any order once the Lich is down.

:::tip Two small rules that catch people
The Labyrinth lock only opens after you **eat** the Meef Stroganoff, so do not craft it into something else. The Dark Forest lock only opens after you place any boss trophy on the pedestal at the Knight Stronghold, and everyone within 16 blocks must already have the Lich lock.
:::

For the fights themselves, see [Twilight Forest Bosses](wiki:bosses-twilight-forest).

### Structures without a boss {#structures-without-a-boss}

| Structure | Biomes | Notes |
|---|---|---|
| Hedge Maze | Clearing, forests, Spooky Forest, Oak Savannah | Thorn walls, hedge spiders and a Lootr chest inside |
| Small, Medium and Large Hollow Hill | Same forest biomes | Mounds with rooms and chests; bigger means deeper treasure |
| Hollow Tree, Fallen Trunk | Forest biomes (Fire Swamp for some hollow trees) | Climb inside for a small room |
| Swamp Hollow Tree | Swamp | A trunk standing in the wet with a dry room inside |
| Camp | Clearing, Forest, Firefly Forest, Mushroom Forest, Oak Savannah | An empty tent, drying rack and cooking pot |
| Quest Grove | Enchanted Forest | The Questing Ram, which you feed wool of different colours |
| Giant House | Highlands | A house for a giant, locked until the Highlands open |

The mod also defines a mushroom tower, but nothing places it, so you will not find one. The pack counts 20 structures in the Forest.

## Gear and loot worth fighting for {#gear-and-loot-worth-fighting-for}

| Item | Where it comes from |
|---|---|
| Naga scales (armor is crafted from them) | Naga |
| Twilight, lifedrain, zombie and fortification scepters, golden armor pieces, ender pearl | Twilight Lich (the quest book says one of the four scepters per fight) |
| Diamond Minotaur Axe, Meef Stroganoff | Minoshroom |
| Fiery blood, Hydra chop | Hydra |
| Knightmetal axe, pickaxe and sword, phantom helmet and chestplate | Knight Phantoms |
| Carminite, fiery tears | Ur-Ghast |
| Alpha Yeti fur, ice bombs | Alpha Yeti |
| Seeker Bow or Triple Bow | Snow Queen (one of the two) |
| Trophies | Every boss |

Fiery gear is crafted from iron plus fiery blood or fiery tears. Yeti and arctic gear needs yeti fur, which also protects you from the Glacier's cold. Knightmetal needs ingots, and the stronghold chests hold shards.

:::note Boss loot goes into a chest
The pack has `bossesSpawnDropChests` on, so most Twilight Forest bosses put their loot in a chest where you fought them, instead of on the floor. The Knight Phantoms work differently. The multiplayer fight adjuster is `NONE`, so extra players do not add boss health or extra drops.
:::

Chests inside the Hedge Maze and the Aurora Palace are Lootr chests, so every player gets their own loot. See [Per-Player Loot](wiki:lootr-and-loot).

## Creatures {#creatures}

The mod registers 58 mob types by the pack's own count: 41 hostile, 9 passive and 8 bosses.

- **Passive:** Bighorn Sheep, Boar, Deer, Dwarf Rabbit, Penguin, Raven, Squirrel, Tiny Bird and the Questing Ram.
- **Hostile (common):** Redcap, Kobold, Wraith, Skeleton Druid, Swarm Spider, Hedge Spider, Fire Beetle, Slime Beetle, Pinch Beetle, Mist Wolf, Winter Wolf, Hostile Wolf, Maze Slime, Minotaur, Troll, Yeti, Snow Guardian and Mosquito Swarm.
- **Dungeon mobs:** Carminite Golem, Broodling, Ghastling and Ghastguard in the Dark Tower, Goblin Knights, Giant Miners and Armored Giants, Death Tomes, and Harbinger and Roving Cubes.

Vanilla mobs such as zombies, skeletons, spiders, creepers and endermen are mixed into the spawn lists. The dimension is not piglin safe, and monsters spawn in light level 7 or lower, so a few torches keep a camp quiet.

See [Mobs & Creatures](wiki:mobs-and-creatures) for the numbers and [Animals, Pets & Mounts](wiki:animals-and-taming) for the animals you can breed.

## Dangers and tips for groups {#dangers-and-tips-for-groups}

- **Each player has their own locks.** Advancements belong to the player. For the Naga, Lich, Hydra, Ur-Ghast, Alpha Yeti and Snow Queen, hitting the boss during the fight is enough to earn the lock, so everyone can join the same fight. The Minoshroom lock is different: every player has to eat their own Meef Stroganoff. The Knight Phantom lock opens when the phantoms are down or you hold their trophy.
- **Heat, cold and rain.** The Fire Swamp burns without fire resistance or the Meef Stroganoff. The Glacier is bitterly cold without yeti or arctic gear. The Highlands have acid rain until you have beaten the Hydra, Ur-Ghast and Snow Queen.
- **Death.** The mod has a Keepsake Casket that places itself when you die, and in the pack anyone can open it (`casketUUIDLocking` is off). Beds work, respawn anchors do not.
- **Getting lost.** The Forest is 1:8 scale, so use torches or lanterns along your route and keep your pool marked.
- **Luring the right mobs.** The Ur-Ghast fires from far away. The quest book suggests a small closed box with a roof hatch as shelter, called a ghast trap.

## In the quest book {#in-the-quest-book}

**The Twilight Forest** has 4 chapters and 160 quests: *The Pool and the Dusk* (portal, Naga and Lich), *Marsh, Maze and Fire* (Labyrinth, Hydra and the Highlands entrance), *The Dark Wood* (Knight Phantoms and the Dark Tower) and *Glacier and Aurora* (Yeti, Snow Queen and the Final Plateau). The [chapter map](wiki:quest-book#chapter-map) shows the whole book.

## See also {#see-also}

- [Dimensions](wiki:dimensions) - all nine dimensions and their portals
- [Twilight Forest Bosses](wiki:bosses-twilight-forest) - the eight fights in full
- [Bosses](wiki:bosses) - every boss by realm and tier
- [Animals, Pets & Mounts](wiki:animals-and-taming) - breeding foods for Forest animals
- [World Generation](wiki:world-generation) - the 349 biomes that can generate
- [Difficulty, Death & Graves](wiki:difficulty-scaling) - beds, anchors and graves
