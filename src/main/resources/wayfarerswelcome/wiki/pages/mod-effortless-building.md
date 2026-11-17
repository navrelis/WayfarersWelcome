---
title: Effortless Building: Sophisticated
slug: mod-effortless-building
section: Mods
summary: How to use the pack's building tool: 15 build modes, mirror and array, undo, Reach Upgrades, randomizer bags, backpack supply, recipes and every setting.
---
**Effortless Building: Sophisticated** (the mod calls itself *Sophisticated Building*, mod id `sophisticatedbuilding`) lets you build and break big shapes with a few clicks. You pick a build mode, click two or three points, and a whole line, wall, floor, sphere or roof appears. A mirror and an array can copy what you build. Every placement has a preview, a cost list and an undo.

It is a hard fork of *Effortless Building* by Requioss. Navrelis kept it alive for Minecraft 1.21.1 on Fabric and added survival rules, Reach Upgrades, randomizer bags and a link to Sophisticated Backpacks. In this pack it is version **5.1.2**, built for Minecraft 1.21 and 1.21.1 on Fabric, and it needs the same version on the client and on the server.

:::note Where this page fits
This page is the deep dive for one mod. For the whole building toolbox of the pack (Chipped, Macaw's, furniture) read [Building & Decoration](wiki:building-and-decoration). For every key of the pack read [Controls](wiki:controls).
:::

## Why Nytheria has it {#why-nytheria-has-it}

Nytheria has one of the largest block palettes in Minecraft, and big builds eat time. This mod keeps survival honest: you start with a small reach and small limits and earn more with Reach Upgrades, and every block placed costs a real block from your inventory or your backpack. In creative it is a full world-edit style tool. Friends who like to build get a way to finish a castle wall in one go, and nobody can skip mining, because the blocks still have to come from somewhere.

The mod list has its [catalog entry](wiki:mods/effortless-building-sophisticated-enhanced-fork).

## Your first build in five steps {#your-first-build-in-five-steps}

1. **Hold a block** in your main hand, for example cobblestone.
2. **Hold [[Left Alt]].** A ring of build modes opens. Move the mouse to **Line** and let go of the key (or click it).
3. **Right-click** a block face. This is the start of the line. A preview follows your crosshair.
4. **Right-click again** where the line should end. The whole line appears, and the blocks come out of your inventory.
5. Not happy? Press the Undo key (see [Keys](wiki:mod-effortless-building#keys)) to take it back. Press [[Left Alt]] and pick **Disable** to go back to normal Minecraft building.

:::tip While you place
A hint under the crosshair says "Left-click to cancel, Right-click to place". Left-click while you are still choosing points throws the selection away.
:::

## Keys {#keys}

All keys are in the Key Binds screen under the category **Sophisticated Building**.

| Action | Default key | Notes |
|---|---|---|
| Radial Menu (Build Modes) | [[Left Alt]] | Hold it, point at a mode, let go or click. |
| Modifier Menu | [[Num Plus]] | The key on the number pad. Opens the Mirror and Array screen. |
| Undo | [[Ctrl]] with a key | The mod's own default is [[Ctrl]]+[[Z]]. Nytheria puts Undo and Redo on one key, see below. |
| Redo | [[Ctrl]] with a key | The mod's own default is [[Ctrl]]+[[Y]]. |
| Activate Previous Build Mode | unbound | Jumps back to the mode you used before. |
| Toggle Disabled and Previous Build Mode | unbound | One key to switch the tool off and on again. |
| Open Player Settings | unbound | Opens the preview and performance screen. |

The mod only reacts to Undo and Redo while [[Ctrl]] is held.

:::warning Undo and Redo share a key in Nytheria
The pack's own key defaults (the Polybind defaults file) put both **Undo** and **Redo** on the same key, the right bracket key [[]]], instead of [[Z]] and [[Y]]. Keep [[Ctrl]] held, as the mod requires. Because two actions share the key, [Polybind](wiki:mods/polybind) treats it as a shared key and shows a wheel to pick one (see [Polybind](wiki:mod-polybind)). If you would rather have two plain keys, open Key Binds and move one of them. Keys you change yourself are never overwritten by a pack update.
:::

## The radial menu {#the-radial-menu}

Hold [[Left Alt]] (or whatever you bound). The ring has the 15 build modes, grouped by colour, and buttons for the options of the current mode. Move the mouse to a button and release the key, or click it.

The ring also holds these actions:

| Button | What it does |
|---|---|
| Undo, Redo | Takes back or repeats your last build. |
| Open Modifier Settings | The Mirror and Array screen. |
| Open Player Settings | The preview and performance screen. |
| Replace Only Air | Blocks only go where there is air. Plants such as grass still count as replaceable. This is the normal mode. |
| Replace Blocks And Air | Replaces blocks and air. |
| Replace Only Blocks | Replaces blocks and never fills air. |
| Filter By Offhand | Only replaces blocks that match the block in your offhand. Without an offhand block it replaces air only. With a randomizer bag in the offhand it only replaces blocks that are in the bag. |
| Protect Tile Entities | When on (the default), chests, furnaces, hoppers and other blocks with stored data are not replaced. |
| Mini Block Preview | Shows or hides the small transparent block inside each preview, so you can read rotation. |

:::note Replacing in survival is off in Nytheria
The server setting `SurvivalReplace.enabled` is `false` here. Survival players always build in the "Replace Only Air" way. Creative players can use every replace mode.
:::

## Build modes {#build-modes}

There are 15 modes in five colour groups. In every mode you right-click to set the points and the last click builds. You can only aim at blocks within your reach, and the build can never be bigger than your power level allows (see [Reach Upgrades and power levels](wiki:mod-effortless-building#power-levels)).

| Mode | Group | Clicks | What it builds | Options in the ring |
|---|---|---|---|---|
| Disable | Basic | none | Turns the tool off. Vanilla placement rules. | none |
| Single | Basic | 1 | Like vanilla, but with the longer reach and a preview. | Build Speed: Normal or Fast (Fast places quicker while you hold right-click) |
| Line | Basic | 2 | A straight line between two blocks. | Line Thickness: 1, 3 or 5 blocks |
| Wall | Basic | 2 | A flat wall between two corners. | Filling: Filled or Hollow |
| Floor | Basic | 2 | A flat floor between two corners, on one height. | Filling: Filled or Hollow |
| Cube | Basic | 3 | A box. The first two clicks set the base, the third sets the height. | Filling: Filled, Hollow or Skeleton |
| Diagonal Line | Diagonal | 3 | A line at an angle. | Line Thickness: 1, 3 or 5 |
| Diagonal Wall | Diagonal | 3 | A wall at an angle. | Filling: Filled or Hollow |
| Slope Floor | Diagonal | 3 | A sloped floor between three points. | Raised Edge: Short Edge or Long Edge |
| Circle | Circular | 2 | A flat circle. | Start Point: Corner or Middle; Filling |
| Cylinder | Circular | 3 | A tube or pillar with a round base. | Start Point; Filling |
| Sphere | Circular | 3 | A ball. The three clicks can differ in each direction, so it can also be an egg shape. | Start Point; Filling |
| Pyramid | Roof | 3 | A pyramid with a rectangular base. Click one corner, drag to the opposite corner, then set the height. | Filling |
| Cone | Roof | 3 | A cone with a round base. Click the centre or corner, drag the radius, then set the height. | Start Point; Filling |
| Terrain Mound | Terrain | 3 | Natural looking terrain. Click the centre, drag the radius, then set the maximum height. | Start Point; Filling; Natural Variation (Smooth or Natural); Terrain Shape (Mound, Slope, Flat, Mountain or Wall) |

The click counts come from the mod's code, and the descriptions of Single, Pyramid, Cone and Terrain Mound are the mod's own in-game texts. "Start Point: Middle" means the first click is the centre; "Corner" means it is a corner of the bounding box. The default fill is Filled and the default start point is Corner.

### How to build a round tower {#how-to-build-a-round-tower}

1. Hold the block you want, open the ring and pick **Cylinder**. Set **Filling** to **Hollow**.
2. Right-click the ground where the tower starts. Drag outwards and right-click again to set the radius.
3. Look up and right-click a third time to set the height.
4. Check the preview and the cost list. Right-click confirms the last point, left-click cancels.
5. Add a roof: pick **Cone**, set the base at the top ring, and place the tip.

### How to break a lot at once {#how-to-break-a-lot-at-once}

Left-click starts a break selection, the same way right-click starts a placement. The HUD shows "Left-click to break, Right-click to cancel". The last left-click breaks everything inside the shape.

In survival you need a tool that fits the blocks. The mod looks for one in your hotbar and inventory, and in your backpacks when they have a Tool Swapper. It never breaks your tool on purpose: with `stopBeforeToolBreaks` on, a tool with one use left is skipped. Breaking is not instant. A countdown such as "Breaking 120 blocks in 2.5 s" shows on screen, and the wait is capped at 40 ticks.

:::tip Mixing is not allowed
You cannot place and break in one operation. The mod answers "Cannot mix breaking and placing blocks."
:::

## Mirror, Array and Radial Mirror {#modifiers}

Modifiers copy everything you build. Open the **Modifier Settings** screen with [[Num Plus]] or from the ring. You can stack several modifiers and move them up or down in the list.

| Modifier | What it does | Settings |
|---|---|---|
| Mirror | Copies your build across one to three planes (X, Y, Z). X is on by default. | Position, radius, show mirror lines, show mirror areas, "Set to player position", centre of block (odd sizes) or corner of block (even sizes) |
| Array | Repeats your build again and again with a fixed offset. The default count is 5. | X, Y and Z offset, count |
| Radial Mirror | Copies the build around a centre like the slices of a pie. | Position, slices, radius, "alternate" (flips every other slice) |

Every entry can be disabled, moved or removed, and the screen shows the area on the ground. Your power level limits the mirror radius and the array length (see the table below). While any modifier is active, the cost list counts every copy.

### How to build a symmetrical tower {#how-to-build-a-symmetrical-tower}

1. Stand where the middle of the tower should be and open Modifier Settings.
2. Add a **Mirror**. Turn on **X** and **Z**, then press "Set to player position".
3. Pick the **Wall** mode and place one corner of the wall. The preview shows all four copies.
4. Switch the tool off with **Disable** when you are done, or switch the modifier off in the same screen.

## Reach Upgrades and power levels {#power-levels}

In survival you begin at **power level 0**. Each Reach Upgrade you use raises your level by one, forever. Use them in order. A level also raises your limits.

| Level | How you get it | Reach | Blocks at once | Blocks per axis | Mirror radius |
|---|---|---|---|---|---|
| 0 | Start | vanilla reach | 128 | 8 | 16 |
| 1 | Use Reach Upgrade 1 | 8 | 256 | 16 | 32 |
| 2 | Use Reach Upgrade 2 | 16 | 512 | 24 | 48 |
| 3 | Use Reach Upgrade 3 | 32 | 2048 | 32 | 64 |
| Creative | game mode | 200 | 10000 | 1000 | 200 |

Reach and block limits come from `sophisticatedbuilding-common.json`. The server sends its own numbers to every client when you join, so a server's values always win over your local file. Level 0 reach is configured as 0, which the screen shows as "vanilla". Level and upgrades are saved with your character and stay through death, relogging and restarts.

To use an upgrade, hold it and right-click. It is used up. The messages "Use Reach Upgrade 1 first" and "Already used this upgrade! Current power level is 2." tell you if you used one out of order or twice. An operator can set a level with `/powerlevel set <player> <0-3>` and read it with `/powerlevel query [player]` (permission level 2).

## Items and recipes {#items-and-recipes}

All recipes come from the mod's jar in the pack.

### Reach Upgrades {#reach-upgrades}

| Item | Recipe |
|---|---|
| Reach Upgrade 1 | Ender Pearl in the middle, 4 Slime Balls above, below, left and right |
| Reach Upgrade 2 | Ender Pearl in the middle, 4 Blaze Powder above, below, left and right |
| Reach Upgrade 3 | End Crystal in the middle, 4 Chorus Fruit above, below, left and right, 4 Ghast Tears in the corners |

### Randomizer Bags {#randomizer-bags}

A randomizer bag places a random block from the blocks inside it. Right-click to place one random block, sneak and right-click to open the bag. Put the blocks you want in the slots as templates, and the blocks themselves come out of your inventory. Pick it as the "offhand filter" for replace, too.

| Bag | Slots | Recipe |
|---|---|---|
| Sophisticated Leather Randomizer Bag | 5 | Planks in the middle, 4 Leather above, below, left and right |
| Sophisticated Golden Randomizer Bag | 9 | Leather in the middle, 4 Gold Ingots above, below, left and right, 4 Quartz in the corners |
| Sophisticated Diamond Randomizer Bag | 27 | Leather in the middle, 4 Diamonds above, below, left and right, 4 Amethyst Shards in the corners |
| Omega Randomizer Bag | 54 | Leather in the middle, 4 Netherite Ingots above, below, left and right, 4 Amethyst Shards in the corners |

The Omega bag lets you give each slot a **weight** from 1 to 90 with the scroll wheel (or the arrow keys and plus and minus), so some blocks are more likely than others. The screen shows each weight and its chance in percent, and has a Reset button.

### Compressed blocks {#compressed-blocks}

Four compressed blocks are the ingredients of the Building Upgrades. Each is nine of a block in a 3 by 3 square, and one compressed block turns back into nine.

| Compressed block | Recipe |
|---|---|
| Compressed Dirt | 9 Dirt |
| Compressed Cobblestone | 9 Cobblestone |
| Compressed Sand | 9 Sand |
| Compressed Cobbled Deepslate | 9 Cobbled Deepslate |

### Building Upgrades (backpack link) {#building-upgrades-backpack-link}

If Sophisticated Backpacks is installed, which it is in Nytheria ([Sophisticated Backpacks (Unofficial Fabric port)](wiki:mods/sophisticated-backpacks-unofficial-fabric-port)), the mod adds five upgrades for backpacks. A backpack with an **enabled** Building Upgrade feeds your builds from its contents. You can carry the backpack on your back or in your inventory. If you carry several backpacks, the highest tier you carry counts. A backpack takes only one Building Upgrade.

| Upgrade | Blocks it can supply per build | Recipe (around 1 centre item) |
|---|---|---|
| Building Upgrade Tier 1 | 32 | 8 Compressed Dirt around an Upgrade Base from Sophisticated Backpacks |
| Building Upgrade Tier 2 | 64 | 8 Compressed Cobblestone around Tier 1 |
| Building Upgrade Tier 3 | 128 | 8 Compressed Sand around Tier 2 |
| Building Upgrade Tier 4 | 256 | 8 Compressed Cobbled Deepslate around Tier 3 |
| Omega Building Upgrade | 2048 | Tier 4 in the middle, surrounded by 7 Blocks of Netherite, with 1 Nether Star in the bottom middle |

The tab in the backpack screen has an **Enabled** switch and says "Tier 3 - up to 128 blocks". Only an enabled upgrade supplies blocks.

## Player Settings (your own screen) {#player-settings}

Open it from the ring or with the Open Player Settings key. These settings are only for you and are saved in `config/sophisticatedbuilding-client.json`. "Reset to Defaults" restores all of them.

| Setting | Default | What it does |
|---|---|---|
| Block Previews | on | Shows ghost blocks while you place. Turn off on weak computers. |
| Previews Only When Building | on | Shows previews only while a build mode is active. |
| Mini Block Preview | on | A small block inside each ghost so you can read the rotation. |
| Max Block Previews | 4096 | Above this many blocks only the outline is drawn. |
| Appear Animation | 5 ticks | How long a placed block takes to appear. 0 turns it off. |
| Break Animation | 10 ticks | The same for breaking. |
| Preview Scale | 0.25 | Size of the ghost blocks. 1.0 is full size. |
| Preview Distance | 64 blocks | Previews beyond this are not drawn. |
| Update Throttling | on | Skips work while you stand still. Turn off if previews lag behind. |
| Max Mini Previews | 4096 | 0 means no limit. |
| Balanced Breaking | off | See below. Only for singleplayer and LAN worlds you host. |

Nytheria uses every one of these defaults.

## Settings for server owners {#settings-for-server-owners}

The mod has a common file, a server file and a client file in `config/`. Nytheria runs all of them at their defaults.

### Server file `sophisticatedbuilding-server.json` {#server-file-sophisticatedbuilding-server-json}

| Section and setting | Default | Nytheria | What it does |
|---|---|---|---|
| Validation.allowInSurvival | true | true | Survival players may use the tool. |
| Validation.useWhitelist | false | false | Limit the tool to the names in `whitelist`. |
| Validation.maxBlocksPlacedAtOnce | 10000 | 10000 | Last safety limit per build. |
| Memory.undoStackSize | 50 | 50 | How many builds each player can undo. |
| SurvivalBreaking.enabled | true | true | Survival players may mass-break. |
| SurvivalBreaking.stopBeforeToolBreaks | true | true | Never uses the last use of a tool. |
| SurvivalBreaking.maxDelayTicks | 40 | 40 | Longest wait for one break operation. |
| SurvivalBreaking.exhaustionPerBlock | 0.005 | 0.005 | Hunger per broken block. |
| SurvivalReplace.enabled | false | false | Lets survival players use the replace modes. |
| BalancedBreaking.enabled | false | false | Forces balanced breaking for everyone on the server. |

### Balanced Breaking {#balanced-breaking}

An optional rule that makes mass breaking cost more, so it is no shortcut past mining. It does not touch single blocks, creative players or placing. It is **off** in Nytheria. If a server owner switches it on, or a solo player ticks "Balanced Breaking" in Player Settings, these defaults apply:

| Setting | Default | Meaning |
|---|---|---|
| durabilityMultiplier | 5 | Each block costs the tool 5 uses (Unbreaking helps as usual). |
| exhaustionPerBlock | 0.075 | Hunger per block instead of 0.005. |
| minFoodLevel | 7 | You cannot start while food is below 7. |
| cooldownBaseSeconds | 15 | Wait after each operation, in real seconds. |
| cooldownWindowMinutes | 30 | The window in which operations are counted. |
| cooldownFreeUses | 10 | Operations that only get the base cooldown. |
| cooldownStepSeconds | 5 | Added for each operation beyond that. |
| cooldownMaxSeconds | 120 | The longest cooldown. |

The cooldown runs in real time, also while you are offline.

### Common file `sophisticatedbuilding-common.json` {#common-file-sophisticatedbuilding-common-json}

These are the numbers from the [power level table](wiki:mod-effortless-building#power-levels): `reachCreative` 200, `reachLevel0` to `reachLevel3` 0, 8, 16, 32; `maxBlocksPlacedAtOnce` Creative 10000 and Level 0 to 3 as 128, 256, 512, 2048; `maxBlocksPerAxis` Creative 1000 and Level 0 to 3 as 8, 16, 24, 32; `maxMirrorRadius` Creative 200 and Level 0 to 3 as 16, 32, 48, 64. Setting Level 0 blocks at once to 0 switches the whole tool off until a player has used a Reach Upgrade. Nytheria runs all of them at their defaults.

## Messages and what they mean {#messages-and-what-they-mean}

| Message | Meaning and fix |
|---|---|
| Out of reach for your power level | You aimed too far. Move closer or use the next Reach Upgrade. |
| Too large: at most N blocks per axis at your power level | Your shape is longer than your axis limit. Make it smaller. |
| Only N blocks at once at your power level | The build was cut to your limit. |
| Too many blocks to place. Max: N | The server limit was hit. |
| No suitable tool for the selected blocks | Hold or carry a tool that fits, or switch to Disable for vanilla mining. |
| Missing blocks in inventory for randomizer bag! | The bag has templates you do not carry. |
| Nothing could be undone | The blocks to take back are missing or cannot be mined. |
| You are not allowed to build | Whitelist or server rules. |

## FAQ {#faq}

**Is this the same as Effortless Building?** It is a fork with its own mod id, `sophisticatedbuilding`. Do not install the original next to it. Settings and worlds from the original are not read.

**Do I need Sophisticated Backpacks?** No. Without it the Building Upgrade recipes do not load. In Nytheria it is installed, so the upgrades work.

**Why does a big build stop halfway?** You ran out of blocks, hit your power level limits, or the server cut the build at its limit. The message on the action bar says which.

**Can I mass-break ores like a miner?** You can break a shape, such as a wall or a cube, in survival with a fitting tool. Ultimine from the pack ([FTB Ultimine (Fabric)](wiki:mods/ftb-ultimine-fabric)) is better for veins and trees.

**Does undo give blocks back?** Yes, the mod handles the items for you. If the blocks cannot be taken back, for example because they are missing or cannot be mined, you get "Nothing could be undone". The mod keeps the last 50 builds per player.

**My friend sees different limits.** Every player has their own power level, so limits differ. The server's config sets the numbers for all.

## Credits {#credits}

- **Requioss**, the author of the original *Effortless Building*, whose concept and code the mod is built on.
- **Navrelis** for this fork, Sophisticated Building, licensed LGPL-3.0-only.
- The ghost block previews and outlines use code from the Create team (Catnip), MIT licence, and the radial menu is based on the one from Chisels and Bits by AlgorithmX2.
- Sophisticated Backpacks is by P3pp3rF1y; the Fabric port used in Nytheria is an unofficial port.

## See also {#see-also}

- [Building & Decoration](wiki:building-and-decoration) - the block sets, furniture and the rest of the building toolbox
- [Controls](wiki:controls) - every key of the pack
- [Polybind](wiki:mod-polybind) - why one key can hold two actions
- [FramedBlocks Fabric](wiki:mod-framedblocks-fabric) - shapes that take on any block
- [Storage & Logistics](wiki:storage-and-logistics) - backpacks and the storage network that feed your builds
