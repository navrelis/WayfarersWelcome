---
title: Mob Grindworks
slug: mod-mob-grindworks
section: Mods
summary: Compact automatic mob farms. The Mob Masher whose kills count as player kills, the Mob Fan, conveyor, Absorption Hopper, Iron Spikes, liquid XP, tanks and the XP Tap, with every recipe, rate and setting.
---
[Mob Grindworks](wiki:mods/mob-grindworks) is a small kit for building a mob farm that runs by itself. A fan or a conveyor moves mobs, the **Mob Masher** kills them, a hopper collects the drops and the experience, and tanks store the experience as liquid. This page covers every block, upgrade and number. For other ways to move and store items see [Storage & Logistics](wiki:storage-and-logistics).

:::note Version in the pack
Nytheria ships **Mob Grindworks 2.0.1** with its default settings, unchanged. The mod id is `obscuras_mob_grinder` (it was called Obscura's Mob Grinder before), so the config file is `config/obscuras_mob_grinder-server.json`.
:::

## What it is and why Nytheria has it {#what-it-is-and-why-nytheria-has-it}

Many mob drops and the experience from a kill only come when a **player** gets the kill. That makes farms awkward in a pack with this many mods. Mob Grindworks solves it with one block: the Mob Masher swings a sword through a fake player, so the game treats every kill as yours.

Navrelis wrote it for Nytheria as a **Fabric port of the core of Mob Grinding Utils** by vadis365 and flanks255. Only the grinder chain was taken: move the mobs, kill them, collect the drops, store the XP. Everything else of the original was left out on purpose. All textures were redrawn as 32x pixel art, and many small bugs of the original were fixed.

What this version takes and changes:

|  | Mob Grinding Utils | Mob Grindworks |
|---|---|---|
| Loader | NeoForge | Fabric 1.21.1, with Fabric API |
| Blocks | Many | 9 (below) |
| Upgrades | Many | 10 (6 for the Masher, 3 for the Fan, 1 for the Hopper) |
| Left out |  | Entity Spawner, Ender Inhibitor, Dragon Muffler, Wither Muffler, Tinted Glass, Solid XP Block, XP Solidifier, Delightful and Dreadful Dirt, the chicken feeds, Golden and Rotten Egg, Mob Swab, Monocle, Sorting Hopper and XP Mould filters, Solid XP Baby |
| Added |  | Recipes that reset a tank to an empty copy of itself (not in the original's source map) |

## The short version {#the-short-version}

- **Mob Masher**: powered by redstone, swings every 0.5 seconds at everything alive in its block. Kills count as player kills. Takes up to **10** of each of 6 upgrades.
- **Mob Fan**: pushes mobs along. 5 blocks of reach, up to 15 with upgrades.
- **Absorption Hopper**: vacuums items and XP orbs in a 7x7x7 area (up to 19x19x19) and pushes them into chests and tanks.
- **Entity Conveyor**: moves mobs and items along a line.
- **Iron Spikes**: hurt anything that walks on them and drop the mob's XP, but do **not** count as player kills.
- **Tanks and Fluid XP**: XP as a liquid. A Singularity Tank holds **32 buckets**, a Jumbo Tank **1,024**. 20 mB is 1 XP.
- **XP Tap**: turns Fluid XP back into orbs. A glass bottle on a tank gives a Bottle o' Enchanting for 200 mB.

## All recipes {#all-recipes}

All of these are crafted at a crafting table. Letters follow the key in each row. You can also find every recipe with [[R]] in [EMI Remastered](wiki:mods/emi-remastered).

### Blocks {#blocks}

| Block | Makes | Pattern, top to bottom | Key |
|---|---|---|---|
| Iron Spikes | 1 | `_S_` / `SIS` | S iron sword, I iron block |
| Mob Masher | 1 | `SDS` / `VRV` / `DID` | S iron sword, D diamond, V Iron Spikes, R redstone block, I iron block |
| Mob Fan | 1 | `SIS` / `IRI` / `SIS` | S stone slab, I iron ingot, R redstone block |
| Absorption Hopper | 1 | `_E_` / `_O_` / `OHO` | E eye of ender, O obsidian, H hopper |
| Entity Conveyor | 6 | `_S_` / `IRI` / `ISI` | S slime ball, I iron ingot, R redstone dust |
| Singularity Tank | 1 | `IGI` / `GGG` / `IGI` | I iron ingot, G glass |
| XP Drain Singularity Tank | 1 | `_I_` / `EHE` / `_T_` | I iron bars, E eye of ender, H hopper, T Singularity Tank |
| Jumbo Tank | 1 | `ITI` / `T_T` / `ITI` | I iron ingot, T Singularity Tank |
| XP Tap | 1 | `O_` / `II` / `I_` | O obsidian, I iron ingot |

An underscore is an empty slot. Total for the Masher: 2 iron swords, 3 diamonds, 2 Iron Spikes, 1 redstone block, 1 iron block.

### Mob Masher upgrades {#mob-masher-upgrades}

All six use gold nuggets (G) in the four corners and redstone dust (R) in the middle.

| Upgrade | Pattern | The other ingredient |
|---|---|---|
| Sharpness | `GSG` / `SRS` / `GSG` | S iron sword |
| Looting | `GLG` / `LRL` / `GLG` | L blue dye |
| Fire | `GFG` / `FRF` / `GFG` | F flint and steel |
| Smite | `GFG` / `FRF` / `GFG` | F rotten flesh |
| Arthropods | `GSG` / `SRS` / `GSG` | S spider eye |
| Beheading | `GHG` / `IRI` / `GHG` | H golden helmet, I iron helmet |

### Fan and Hopper upgrades {#fan-and-hopper-upgrades}

| Upgrade | Pattern | Key |
|---|---|---|
| Mob Fan Distance Upgrade | `FIF` / `IRI` / `FIF` | F feather, I iron ingot, R redstone dust |
| Mob Fan Width Upgrade | `I_I` / `FFF` / `I_I` | I iron ingot, F feather |
| Mob Fan Height Upgrade | `IFI` / `_F_` / `IFI` | I iron ingot, F feather |
| Absorption Radius Upgrade | `_E_` / `ERE` / `OHO` | E ender pearl, R redstone dust, O obsidian, H hopper |

### Resetting a tank {#resetting-a-tank}

Put a tank into the crafting grid on its own. You get a fresh, **empty** copy of the same tank back. This works for the Singularity Tank, the XP Drain Singularity Tank and the Jumbo Tank. Use it to throw away a fluid you do not want.

### No recipe {#no-recipe}

The **Fluid XP Bucket** has no crafting recipe. You get it by filling an empty bucket from a tank that holds Fluid XP, or from the creative tab "Mob Grindworks".

## Mob Masher {#mob-masher}

The Masher is the heart of the farm. It looks like a spinning saw, and its blade only turns while it works.

How it works:

1. Give it a redstone signal. Without one it does nothing. When the signal stops it keeps going for 4 more ticks, like a dispenser.
2. Every **10 ticks (half a second)** it swings once at **every living thing** in its own block space. In practice that means mobs pushed up against it.
3. The swing comes from a **fake player** named `Mob Masher` that has the UUID of the player who placed the block. The sword it holds is an invisible internal item with 3 attack damage on top of the 1 of a bare hand.
4. Because a "player" hit the mob, **drops, XP and Looting behave exactly as if you had killed it yourself**.
5. Every swing is a full-strength hit. Hitting a zombie does **not** call zombie reinforcements.

:::warning It hits everything alive
The Masher does not choose its victims. Tamed pets, villagers, iron golems and players that stand in it are hit too. Keep your animals out of the box.
:::

Right-click the Masher to open its screen. It has **6 upgrade slots**, one per upgrade type. Each slot takes up to `grindwheelMaxUpgrades` of the same item, which is 10 in Nytheria.

### Masher upgrades {#masher-upgrades}

The upgrades turn into enchantments on the invisible sword. The number of items in the slot sets the level:

| Upgrade | Items in slot | Effect on the sword | At 10 items |
|---|---|---|---|
| Sharpness | 1 to 10 | Sharpness level = items x 10 | Sharpness 100 |
| Looting | 1 to 10 | Looting level = items | Looting 10 |
| Fire | 1 to 10 | Fire Aspect level = items | Fire Aspect 10 |
| Smite | 1 to 10 | Smite level = items x 10 | Smite 100 |
| Arthropods | 1 to 10 | Bane of Arthropods level = items x 10 | Bane of Arthropods 100 |
| Beheading | 1 to 10 | Chance of a head on each kill = items x 10 % | 100 % |

A bare Masher does 4 damage per swing, which is 8 damage per second. By the usual Minecraft rule Sharpness 100 adds 50.5 damage on top. That figure is a calculation and ignores armor and boss rules.

### Beheading {#beheading}

A mob must die **in the swing itself** to drop a head. Mobs that die later from Fire Aspect burning do not. Baby mobs give none. The head table has 10 entries:

| Mob | Head |
|---|---|
| Zombie, Husk, Drowned | Zombie head |
| Skeleton | Skeleton skull |
| Wither Skeleton | Wither skeleton skull |
| Creeper | Creeper head |
| Piglin, Piglin Brute, Zombified Piglin | Piglin head |
| Ender Dragon | Dragon head |

The head drop respects the `doMobLoot` game rule.

## Mob Fan {#mob-fan}

The Fan pushes living things in the direction it faces. It also pushes you.

- It works only while it has a **redstone signal**.
- It pushes every **2 ticks**. Sideways, each push adds 0.5 to a mob's speed. Facing **up** it lifts mobs and cancels their fall damage. Facing **down** it presses them down at 0.2.
- Reach: **5 blocks** in front of the fan. A solid block in front of it stops the push there. Plants, flowers, grass and the like do not stop it.
- Right-click the fan for 3 upgrade slots, and a button that shows the area of effect.

| Upgrade | Slot holds up to | Effect per item |
|---|---|---|
| Distance | 10 | +1 block of reach (up to 15) |
| Width | 3 | +1 block on each side (up to 7 blocks wide) |
| Height | 3 | +1 block up and down (up to 7 blocks tall) |

The setting `fanStrongerBlades` changes what stops the push. Off (the default and Nytheria's value), anything solid stops it, but small plants do not. On, only full, solid blocks stop it, so glass, fences and the like let the push through.

## Entity Conveyor {#entity-conveyor}

A flat belt that carries mobs and items along a horizontal line. It faces the way you place it.

- It pushes at 0.2 per tick.
- Mobs that touch it become **persistent** (they do not despawn). Dropped items get a longer life.
- Anything that **sneaks** is not moved.
- The in-game tooltip says mobs can spawn on it.

## Iron Spikes {#iron-spikes}

Place spikes where mobs walk. Each hit does **5 damage (2.5 hearts)** and ignores armor.

- A kill by spikes is **not** a player kill. That means no Looting and none of the drops that need a player.
- To make up for it, the spikes drop the mob's normal XP when they kill something nobody hit recently.
- Spikes also hurt you and your animals.
- The death message is "was impaled on spikes".

Spikes are the cheap way to kill. They are also the ingredient of the Mob Masher, two per Masher.

## Absorption Hopper {#absorption-hopper}

The Hopper vacuums up loose items and XP orbs and moves them on.

| Part | Value |
|---|---|
| Area | 7x7x7 around the block (radius 3.5) |
| Radius upgrade | +1 block radius each, up to **6**, which is **19x19x19** |
| Scan | Every 3 ticks, and it collects everything it finds until the buffer is full |
| Item buffer | 16 slots |
| XP storage | 16 buckets of Fluid XP inside, which is 800 XP |
| Item output | Up to 1 item from each slot every 8 ticks, per side set to Item |
| Fluid output | 100 mB per tick, per side set to Fluid |

In its screen you can:

1. Click a side to change it. It cycles **off**, **Item** and **Fluid**. Item sides push items into the inventory next to them (chest, barrel and so on). Fluid sides push Fluid XP into the tank next to them.
2. Move the area with the offset buttons (down/up, north/south, west/east), by about 4 blocks plus one per upgrade.
3. Toggle **Show Area** to see the box.

A redstone signal **switches the pickup off**. The output keeps running, so you can stop a hopper that has collected enough and still empty it.

Orbs become Fluid XP at **20 mB per XP**. Items that do not fit in the buffer stay where they are.

## Tanks and Fluid XP {#tanks-and-fluid-xp}

### Fluid XP {#fluid-xp}

Fluid XP is a liquid form of experience. It has its own bucket, flows a little like water (it never makes new source blocks), and can be piped like any other fluid on Fabric. It is tagged `c:experience` and `c:xpjuice`.

- **20 mB equals 1 XP**.
- **Swimming in it** drains 1 hunger point every second and gives you 1 XP orb for each.
- A **glass bottle** used on a tank that holds at least 200 mB gives a **Bottle o' Enchanting**.

### The three tanks {#the-three-tanks}

| Tank | Holds | In XP | Notes |
|---|---|---|---|
| Singularity Tank | 32 buckets | 1,600 XP | Keeps its fluid when you break it and pick it up |
| XP Drain Singularity Tank | 32 buckets | 1,600 XP | Stand on it and it drains **your** XP into the tank, 1 point per tick (20 XP per second). Keeps its fluid when picked up |
| Jumbo Tank | 1,024 buckets | 51,200 XP | Keeps its fluid when you break it and pick it up |

Tanks can hold any one fluid, not only XP. They give their fluid to pipes. Right-click a tank with a bucket to fill or empty it. Click it with an empty hand to see its content.

### XP Tap {#xp-tap}

The XP Tap turns Fluid XP back into orbs.

1. Place it on the **side** of a tank. The tap only sits on the side of a block that stores fluid.
2. Right-click the tap to turn it on. Right-click again to turn it off. It is not a redstone block.
3. Stand under it. Every 3 ticks it drops one orb of up to 17 XP. By my calculation that is about 113 XP per second when the tank is full enough.

## Build your first farm {#build-your-first-farm}

This is a simple layout to start from. Any layout that brings mobs to the Masher works.

1. Make a dark room or use a spawner or a trap. Mobs need to come to you.
2. Make a channel that leads to the Masher. A fan or an Entity Conveyor carries them there.
3. Place the **Mob Masher** at the end and give it a redstone signal (a lever is fine).
4. Put upgrades in it. Start with **Sharpness** and **Looting**. Add Beheading if you want heads.
5. Put an **Absorption Hopper** next to the Masher. Set one side to **Item** and put a chest on that side. Set another to **Fluid** and put a Singularity Tank there.
6. Put an **XP Tap** on the tank. Turn it on when you want the experience.

:::tip Keep drops from running away
Put the hopper where the drops land. The Masher's kill spills them onto the floor, and the hopper picks them up within 3 ticks. A radius upgrade or two helps a lot.
:::

## Settings {#settings}

The one file is `config/obscuras_mob_grinder-server.json`. The server's values are sent to your game when you join, so a multiplayer server decides.

| Setting | Default | Nytheria | Range | What it does |
|---|---|---|---|---|
| `grindwheelMaxUpgrades` | `10` | `10` | 1 to 64 | How many of one upgrade a Masher slot takes. The effect scales with it |
| `fanStrongerBlades` | `false` | `false` | true or false | Fewer blocks stop the fan's push (see Mob Fan) |

## Good to know {#good-to-know}

- All 9 blocks have their own loot tables. Break them with a **pickaxe**.
- All blocks and Fluid XP are **immune to the Wither and the Ender Dragon**.
- The creative tab is called "Mob Grindworks".
- Languages: English, Japanese and Simplified Chinese.
- The Masher is a machine for [Player Difficulty](wiki:mods/player-difficulty). Its kills are not scaled and give its placer no credit, so a Masher does not raise your multiplier. See [Difficulty, Death & Graves](wiki:difficulty-scaling).

## Credits {#credits}

- **Mob Grinding Utils** by **vadis365** and **flanks255** is the original this is based on.
- **Mob Grindworks** by **Navrelis**: the Fabric port, the new pixel art and the fixes.
- The mod is all rights reserved by Navrelis. Please report problems on the Nytheria Discord at [Discord](https://discord.gg/kSp9d7YS2a). See also [Credits](wiki:credits).

## FAQ {#faq}

**Do Masher kills really count as player kills?** Yes. The fake player makes the game treat every kill as a player kill, so Looting, player-only drops and XP all work. The Masher's tooltip says the same.

**Do Iron Spikes count as player kills?** No. The spikes tooltip says so. They only give the mob's XP.

**Can I use the Masher with a spawner?** Yes, if the mobs reach it. Nothing in the mod restricts which mobs.

**Why is nothing happening?** Check the redstone. The Masher and the Fan only work with a signal. The Hopper does the opposite: a signal switches its pickup **off**.

**Will the Masher kill my pets?** Yes, if they stand in its block space. It swings at everything alive.

**Does it work with the storage network?** The Hopper pushes into any block with an inventory. See [Storage & Logistics](wiki:storage-and-logistics) for how that fits with the network mods.

**How do I empty a tank I do not want?** Craft the tank on its own. It comes back empty.

**Is there a bucket recipe?** No. Fill a bucket from a tank, or use the creative tab.

**Does it spawn zombie reinforcements on hard?** No. The Masher is stopped from calling them.

## See also {#see-also}

- [Storage & Logistics](wiki:storage-and-logistics): other ways to move items, including the mod list for farms
- [Mobs & Creatures](wiki:mobs-and-creatures): what you will find to farm
- [Tips & Tricks](wiki:tips-and-tricks)
- [Animals, Pets & Mounts](wiki:animals-and-taming): keep your pets away from the Masher
- [Made for Nytheria](wiki:made-for-nytheria): the other mods Navrelis made
