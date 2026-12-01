---
title: Storage & Logistics
slug: storage-and-logistics
section: Guides
summary: Keep the base tidy: chests and backpacks that upgrade in place, a searchable storage network with wireless terminals, hoppers, Kibe tools and mob farms, with the exact recipes, limits and step-by-step setups.
---
Storage in Nytheria has three layers that work together: containers that grow in place, a network that joins ordinary chests into one searchable list, and blocks that move items for you. This page explains the layers, covers Sophisticated Storage and Sophisticated Backpacks, then shows how to build and grow a Simple Storage network, and ends with the blocks that move items around. Three how-tos are marked in the contents: building a network, auto-sorting, and choosing a backpack.

## Overview {#overview}

The three layers do not get in each other's way:

1. **Containers that grow in place.** Sophisticated Storage chests, barrels and shulker boxes take tier upgrades and upgrade slots. Sophisticated Backpacks do the same on your back.
2. **A network with a search bar.** [Obscura's Simple Storage](wiki:mods/obscura-s-simple-storage) ([Simple Storage](wiki:mod-simple-storage), the pack author's fork of Tom's Simple Storage) joins existing chests, barrels and other mods' inventories into one list. It needs no power and no channels, and it has no autocrafting.
3. **Item movement.** [Omni Hopper](wiki:mod-omni-hopper), Hopper Gadgetry, Kibe conveyors and the Vacuum Hopper, and Mob Grindworks for mob farms.

You can start small. Craft a Sophisticated chest (8 planks around a redstone torch), a backpack (4 string, 4 leather and a wooden chest) and an Inventory Connector. Put chests next to the connector and place a Storage Terminal. Upgrade chests with tier upgrades as you find iron, gold and diamonds.

The quest book teaches the first steps in the chapter **Rooms, Shelves and Backpacks** of The Hearth (26 quests). See [The Quest Book](wiki:quest-book).

## The mods behind it {#the-mods-behind-it}

| Mod | What it adds | In Nytheria |
|---|---|---|
| [Obscura's Simple Storage](wiki:mods/obscura-s-simple-storage) | terminals, cables, filters, wireless terminals | version 5.1.1, config `obscuras_storage.json`; see [Storage networks](wiki:storage-and-logistics#storage-networks) |
| [Sophisticated Storage (Unofficial Fabric port)](wiki:mods/sophisticated-storage-unofficial-fabric-port) | wood-to-netherite chests, barrels, shulker boxes | version 1.3.7.9.139, tiers and upgrades below |
| [Sophisticated Backpacks (Unofficial Fabric port)](wiki:mods/sophisticated-backpacks-unofficial-fabric-port) | leather-to-netherite backpacks with upgrade tabs | version 3.23.4.3.106, see [Sophisticated Backpacks](wiki:storage-and-logistics#sophisticated-backpacks) |
| [Sophisticated Core (Unofficial Fabric port)](wiki:mods/sophisticated-core-unofficial-fabric-port) | shared library for both | all 180 listed items are enabled |
| [Obscura's Omni Hopper](wiki:mods/obscura-s-omni-hopper) | hopper with any input and output face | version 3.0.1, the author's own mod |
| [Hopper Gadgetry](wiki:mods/hopper-gadgetry) | grated hopper, chute, duct, two minecarts | version 21.1.2, no config file |
| [Kibe Utilities](wiki:mods/kibe-utilities) | entangled chest, bag and tank, Vacuum Hopper, conveyors, Magnet | Chunk Loader removed |
| [Mob Grindworks](wiki:mods/mob-grindworks) | Mob Masher, Mob Fan, Absorption Hopper, tanks | the author's port of Mob Grinding Utils |
| [Carry On](wiki:mods/carry-on) | carry block entities and mobs | see [Carry On](wiki:storage-and-logistics#carry-on) |
| [Supplementaries](wiki:mods/supplementaries) | Jar, Sack, Safe, Quiver, Lunch Basket | see [Building & Decoration](wiki:building-and-decoration) |

## Sophisticated Storage {#sophisticated-storage}

Sophisticated Storage chests, barrels and shulker boxes share one tier table. The same tiers apply to all three.

| Tier | Inventory slots | Upgrade slots |
|---|---:|---:|
| Wood (basic) | 27 | 1 |
| Copper | 45 | 1 |
| Iron | 54 | 2 |
| Gold | 81 | 3 |
| Diamond | 108 | 4 |
| Netherite | 132 | 5 |

### Crafting and tier upgrades {#crafting-and-tier-upgrades}

A chest is 8 planks around a redstone torch. A barrel is 4 planks and 4 wooden slabs around a redstone torch. A vanilla chest and a redstone torch also make a Sophisticated chest (shapeless). A **Basic Tier Upgrade** (4 sticks around a redstone torch) turns a vanilla inventory into a Sophisticated one.

You raise the tier in one of two ways, and both keep the contents:

- Put the container in the middle of a crafting grid with 8 ingots (copper, iron, gold, diamond) around it. Iron can also go around a copper container, with only 4 ingots in a cross.
- Craft a tier upgrade item and use it on the placed container. These are the single steps:

| Upgrade | Recipe |
|---|---|
| Basic to Copper | 8 copper ingots around a redstone torch |
| Copper to Iron | 4 iron ingots in a cross, redstone torch in the middle |
| Iron to Gold | 8 gold ingots around a redstone torch |
| Gold to Diamond | 8 diamonds around a redstone torch |
| Diamond to Netherite | redstone torch and a netherite ingot (shapeless) |

There are also direct jump upgrades such as Basic to Iron, Basic to Gold, Basic to Diamond and Basic to Netherite. Each one is the previous jump upgrade with 8 more ingots (or a netherite ingot for Netherite).

### Limited barrels {#limited-barrels}

Limited barrels (I to IV) trade slots for larger stacks. The tooltip of each one shows its slot count and its stack multiplier. The config sets this base stack-size multiplier per material:

| Limited barrel | Wood | Copper | Iron | Gold | Diamond | Netherite |
|---|---:|---:|---:|---:|---:|---:|
| I | 32 | 53 | 64 | 96 | 128 | 160 |
| II | 16 | 27 | 32 | 48 | 64 | 80 |
| III | 10 | 17 | 20 | 30 | 40 | 50 |
| IV | 8 | 13 | 16 | 24 | 32 | 40 |

### Stack upgrades and caps {#stack-upgrades-and-caps}

Stack upgrades multiply how many items fit in a slot. They are crafted from an **Upgrade Base** (5 planks and 4 iron ingots) and then built up tier by tier:

| Stack upgrade | Multiplier | Recipe |
|---|---:|---|
| Tier 1 | x2 | 8 logs around an Upgrade Base |
| Tier 1 Plus | x3 | Tier 1, 6 copper ingots, 2 copper blocks |
| Tier 2 | x4 | Tier 1, 6 iron ingots, 2 iron blocks |
| Tier 3 | x8 | Tier 2, 6 gold ingots, 2 gold blocks |
| Tier 4 | x16 | Tier 3, 6 diamonds, 2 diamond blocks |
| Tier 5 | x32 | Tier 4, 6 netherite ingots, 2 netherite blocks |
| Omega | limit raised to 2,147,483,647 | 9 Tier 5 upgrades |

Stack Downgrade Tiers 1 to 3 (flint and sticks around an Upgrade Base) go the other way. Shulker boxes and bundles are never stacked further. The pack allows at most 2 stack upgrades in a chest, barrel or shulker box, and 1 jukebox upgrade and 1 furnace-type upgrade each.

### Linking and moving {#linking-and-moving}

A **Storage Controller** (stone, comparators and planks around a basic Sophisticated storage) links all storages that touch it. It lets pipes and hoppers reach the whole multiblock. **Storage Links** (crafted from the Controller and an ender pearl, 3 at a time) connect storages that are further away. Right-click them with the **Storage Tool** to link them to a controller. **Storage Input**, **Output** and **I/O** blocks connect pipes and hoppers to a multiblock. The Storage Tool also locks, hides counts, tiers and upgrades. The **Paintbrush** and **Decoration Table** change the look.

Carry On cannot pick up `sophisticatedstorage:*` blocks. Use **Packing Tape** instead (slime ball and paper, with limited uses) to move a filled chest or barrel. Breaking a full container does not pack it for you. If it would drop more than 200 item entities, breaking is cancelled unless you sneak, with a message about the tape.

### Shared upgrades {#shared-upgrades}

Storage and backpacks share most upgrades. The Magnet pulls items from 3 blocks away (Advanced Magnet: 5). Other shared upgrades are Pickup, Filter, Feeding, Compacting, Void, Smelting, Smoking, Blasting, their Auto versions, Crafting, Stonecutter and Jukebox. Storage also gets the Hopper and Compression upgrades and one upgrade for each Chipped workbench (see [Building & Decoration](wiki:building-and-decoration#chipped)). An Advanced upgrade has 16 filter slots instead of 9. You can turn a backpack upgrade into the storage version and back in a crafting grid (the upgrade, planks and strings or leather).

| Upgrade | What it does | Recipe |
|---|---|---|
| Pickup | picks up items into the container | sticky piston, 2 string, Upgrade Base, 3 redstone (backpack) |
| Magnet | pulls items from range (3 blocks, Advanced 5) | Pickup Upgrade, 3 iron, 2 ender pearls, redstone, lapis |
| Filter | filters what pipes put in and out | 4 redstone, 4 string, Upgrade Base |
| Hopper (storage only) | pulls from the block above and pushes to the block below | hopper, 2 iron, 3 redstone, Upgrade Base |
| Compacting | compacts items into blocks (2x2 recipes; Advanced also 3x3) | 2 iron, 4 pistons, 2 redstone, Upgrade Base |

:::tip Void upgrade
The pack lets the Void upgrade void any item (`voidAnythingEnabled = true`), not only overflow. Check the filter before you place it next to your valuables.
:::

## Sophisticated Backpacks {#sophisticated-backpacks}

A backpack is worn on your back and opens with [[B]] (a wheel shared with the storage terminal, see [Controls](wiki:controls)). Its tiers and upgrade slots are set by the pack:

| Backpack | Inventory slots | Upgrade slots | Recipe |
|---|---:|---:|---|
| Leather (Backpack) | 27 | 1 | 4 string, 4 leather, a wooden chest |
| Copper | 45 | 1 | 8 copper ingots around a Backpack |
| Iron | 54 | 2 | 8 iron ingots around a Backpack, or 4 iron ingots around a Copper Backpack |
| Gold | 81 | 3 | 8 gold ingots around an Iron Backpack |
| Diamond | 108 | 5 | 8 diamonds around a Gold Backpack |
| Netherite | 120 | 7 | Diamond Backpack, netherite ingot and a netherite upgrade template at a smithing table |

A backpack can hold at most 3 stack upgrades, 1 jukebox upgrade and 1 furnace-type upgrade. The backpack Stack Upgrades are made from storage blocks instead of ingots:

| Backpack stack upgrade | Multiplier | Recipe |
|---|---:|---|
| Starter | x1.5 | 8 copper blocks around an Upgrade Base |
| Tier 1 | x2 | 8 iron blocks around an Upgrade Base |
| Tier 2 | x4 | Tier 1 surrounded by 8 gold blocks |
| Tier 3 | x8 | Tier 2 surrounded by 8 diamond blocks |
| Tier 4 | x16 | Tier 3 surrounded by 8 netherite blocks |
| Omega | limit raised to 2,147,483,647 | 9 Tier 4 upgrades |

The backpack **Upgrade Base** is 4 string, 4 iron ingots and 1 leather. Some upgrades only exist for backpacks: Feeding (eats for you), Restock and Deposit (sneak-right-click a chest), Refill, Tool Swapper, Tank, Pump and Experience Pump, Battery, Anvil, Smithing, Inception (backpacks inside backpacks) and Everlasting.

Backpacks are also found in loot chests (`chestLootEnabled = true`), and some mobs with loot-table gear (zombies, skeletons, pillagers and others) can wear one with a 1% chance. Other players can open a backpack you wear (`allowOpeningOtherPlayerBackpacks = true`).

### Choose a backpack and upgrade it {#choose-a-backpack-and-upgrade-it}

1. **Craft the first backpack.** Start with the plain Backpack: 4 string, 4 leather and a wooden chest. It has 27 slots and 1 upgrade slot.
2. **Pick your first upgrade by your day.** For mining and exploring, put in the **Pickup** upgrade (with a filter so it only takes ores and food) or the **Magnet** upgrade, which pulls drops from 3 blocks away. If you hate hunger, the **Feeding** upgrade eats food from the backpack for you.
3. **Upgrade the tier when you have the metal.** Surround the backpack in a crafting grid with 8 copper, then iron, gold and diamond in order. Contents and installed upgrades are kept. Iron gives you a second upgrade slot, gold a third.
4. **Add storage-side tools at iron.** The **Crafting** and **Stonecutter** upgrades turn the backpack into a mobile workbench. The **Restock** and **Deposit** upgrades move items to and from a chest you sneak-right-click. The 6 Chipped workbench upgrades are covered in [Building & Decoration](wiki:building-and-decoration#chipped).
5. **Go bigger late.** Diamond gives 108 slots and 5 upgrade slots. Netherite needs a smithing table, a netherite ingot and a template and gives 120 slots and 7 upgrade slots. Stack upgrades (up to 3) multiply the stack size of every slot.
6. **Protect it.** The **Everlasting** upgrade (4 end crystals and 4 nether stars around an Upgrade Base) makes the backpack indestructible and stops it despawning or falling into the void. Use it once the backpack holds things you cannot replace.

## Storage networks {#storage-networks}

[Obscura's Simple Storage](wiki:mods/obscura-s-simple-storage) (see [Simple Storage](wiki:mod-simple-storage)) joins your existing chests, barrels and other inventories into one searchable list. It is worth building as soon as you have more than a few chests. It is the pack author's fork of Tom's Simple Storage (mod id `obscuras_storage`, version 5.1.1) and needs the same jar on server and client. There is no power, no channels and no autocrafting. It works with Sophisticated Storage blocks, which show up as ordinary inventories.

### Connecting inventories {#connecting-inventories}

Place an **Inventory Connector**. Every inventory that touches it, or touches an inventory that is already connected, joins the network. The connector only looks within 16 blocks of itself. **Inventory Trim** (a thin bar, made 2 at a time) bridges gaps between chests. To reach other rooms, use **Inventory Cables** with **Inventory Cable Connectors** (up to 2,048 cables). The cable network needs one Inventory Connector. The terminal, hoppers, filter blocks and Level Emitter plug into cables like cable pieces do.

Framed cables, connectors, proxies and trims can be painted with a **Paint Kit** (100 uses): sneak and right-click a full block to copy its look. A water bucket cleans painted blocks.

### Blocks that shape a network {#blocks-that-shape-a-network}

| Block | What it does |
|---|---|
| Inventory Interface | lets hoppers and pipes insert into and extract from the whole network |
| Inventory Proxy | extends the face of the block it points at |
| Open Crate | turns the space in front of it into an inventory of dropped items (27 virtual slots; makes item entities) |
| Filing Cabinet | 512 single-item slots for unstackable items; refuses shulker boxes, bundles and containers |
| Shulker Dock | holds one vanilla shulker box; the network, hoppers and comparators see its 27 slots |
| Basic Inventory Hopper | Normal, Pulse or Keep Stock mode (for example, keep 16 coal in a furnace) |
| Level Emitter | redstone signal when the stored amount is above or below a number; analog mode 0 to 15 |

The Shulker Dock accepts the 17 vanilla shulker boxes, not Sophisticated shulker boxes. Comparator output works for the Inventory Connector, Inventory Interface, Filing Cabinet, Open Crate and Shulker Dock.

### Terminals {#terminals}

The **Storage Terminal** shows all items in a searchable list. You can sort by amount, name, mod, rarity, registry id, durability or item group. The **Crafting Terminal** adds a 3x3 grid and recipe book and takes missing ingredients from the network. It supports EMI recipe transfer and the [Polymorph](wiki:mods/polymorph) recipe choice. A button switches the control scheme between vanilla-like, AE-like and Refined Storage-like clicks.

Search accepts plain text (name or tooltip), a space for AND, `|` for OR, `@modid` for a mod, `#tag` for a tag and `$text` for component text. An example is `@minecraft #logs | @create`.

| Terminal click | Result |
|---|---|
| Left-click | take a stack |
| Shift-click | move to inventory |
| Right-click | take half |
| Ctrl + right-click | take a quarter |
| Click in the list | deposit the carried stack |
| Hold Space and click outside the list | deposit your whole main inventory (the hotbar stays) |
| Alt + click | Item Locator: marks where the item is (cyan, nearest 64 inventories, 10 s) |
| Right-click the search bar | clear it |
| Middle-click a block you do not carry | pick block from storage (needs a bound wireless terminal in your inventory) |

### Filters {#filters}

An **Item Filter** (4 redstone, 4 sticks and a wool in the middle) is an allow or deny list. Three more filters are crafted from it, each with a comparator:

| Filter | Recipe | What it does |
|---|---|---|
| Tag Item Filter | Item Filter, comparator, name tag | filters by item tag |
| Polymorphic Item Filter | Item Filter, comparator, diamond | only lets in what is already inside |
| Condition Filter | Item Filter, comparator, lapis | damaged, enchanted, renamed, stackable, food, fuel, smeltable, block, has contents; each Ignore, Required or Excluded |

An Inventory Cable Connector applies its own filter and that of its target. The **Inventory Configurator** (an Inventory Trim and a stick) sets a filter slot, priority, side, Skip and Keep last item on an inventory. Right-click a connector with it to list the connected blocks.

### Ejector, Disposal and Exporter {#ejector-disposal-and-exporter}

Version 5.1.0 added three filter blocks. Each has a 3x3 ghost filter, plugs into a cable, connector, interface or single inventory at its back, and uses the front as output. They work once per 8 ticks.

| Block | What it does | Redstone |
|---|---|---|
| Ejector | drops matching items from the network in front of it, like a dropper; Continuous or Pulse mode; 1 item or 1 stack | needed |
| Disposal | destroys matching items for good, up to one stack per operation; starts paused | stops a running one |
| Exporter | moves matching items into the inventory in front of it; nothing is lost if the target is full; 1 stack by default | stops it |

:::warning Disposal destroys items
A Disposal removes items permanently. A new one starts paused. Check its filter before you release it.
:::

### Tidy and Frame Labels {#tidy-and-frame-labels}

The **Tidy** button (a broom, below the terminal's side buttons) merges partial stacks and moves strays to a "home" chest. It picks the home in this order: a chest labelled with a glow item frame for that item, a chest whose Configurator filter accepts it, then the chest holding most of the item. It makes 8 stack moves per tick, runs for up to 30 seconds and then has a 30-second cooldown. Click again to stop. It skips furnaces, brewing stands, hoppers, droppers, dispensers, lecterns and similar blocks, Filing Cabinets, Open Crates and anything set to Skip. Docked shulker boxes are left alone.

**Frame Labels** work like this: put a glow item frame (only glow) with an item on a chest. That chest then takes only that item from the network and is filled first. Several frames mean several items. A frame on either half of a double chest works, and a filter item in the frame acts as that filter.

### Wireless terminals {#wireless-terminals}

A **Wireless Terminal** opens a terminal within 32 blocks in the same dimension. Bind it with sneak + right-click on a terminal. The **Advanced Wireless Terminal** reaches 128 blocks, is fire resistant, can sit in the belt slot of Trinkets and opens from the [[B]] wheel (Open Terminal) or with a right-click. The terminal's chunk must be loaded.

A beacon within 8 blocks of the bound terminal (not of you) extends the Advanced terminal: level 1 or higher gives anywhere in the same dimension, level 3 or higher gives any dimension. The basic Wireless Terminal is never extended by beacons.

### Inventory Link {#inventory-link}

Right-click an Inventory Cable Connector with an empty hand and create or pick a public or private channel. Two ends on the same channel reach each other within 4,096 blocks in the same dimension, with no beacon. If both ends face a beacon, the higher of the two beacon levels decides: level 1 or higher removes the range limit within the dimension, level 3 or higher works across dimensions. Both ends must be loaded.

### Network keys {#network-keys}

In the pack, [[B]] is a shared key. Backpack, tool swap, inventory interaction, terminal, highlight, restock and the equipped ender chest all sit on it, and the Polybind wheel opens when you hold it. See [Controls](wiki:controls).

| Action on [[B]] | What it does |
|---|---|
| Open Terminal | opens the bound Advanced Wireless Terminal |
| Highlight Connected Inventories | outlines every inventory of the network in green through walls for 10 seconds (the nearest 256) |
| Toggle Restock | keeps the held block stack topped up from storage when it falls below 16 (Advanced Wireless Terminal) |
| Open Backpack | Sophisticated Backpacks |
| Swap Tool | Sophisticated Backpacks: takes the right tool for the block or mob you look at from your backpack |
| Run Inventory Interaction Upgrades | Sophisticated Backpacks |
| Open Equipped Ender Chest | [Accessorify](wiki:mods/accessorify) |

The Highlight button is also below Tidy in every terminal.

## Network settings and recipes {#network-settings}

The pack leaves every Obscura setting at its default. They are in `config/obscuras_storage.json`.

| Setting | Value | What it means for you |
|---|---:|---|
| Connector scan range | 16 blocks | how far a connector looks for inventories |
| Maximum cables | 2,048 | cable limit of a network |
| Wireless Terminal range | 32 blocks | same dimension only |
| Advanced Wireless Terminal range | 128 blocks | same dimension only |
| Beacon level for wider range | 1 (same dimension), 3 (any dimension) | beacon within 8 blocks of the bound terminal |
| Inventory Link range | 4,096 blocks | same dimension, no beacon needed |
| Basic Inventory Hopper cooldown | 8 ticks | same speed as a vanilla hopper in Normal mode |
| Ejector, Disposal, Exporter cooldown | 8 ticks | one operation per cooldown |
| Tidy | 8 moves per tick, 30 s run, 30 s cooldown | per network |
| Filing Cabinet | 512 slots | one item per slot |
| Blocked blocks | `create:belt` | never joins a network |

### Network recipes {#network-recipes}

| Item | Recipe |
|---|---|
| Inventory Connector | 4 planks, 2 chests, comparator, diamond, ender pearl |
| Storage Terminal | 4 planks, 2 comparators, chest, glowstone dust, colourless glass |
| Crafting Terminal | Storage Terminal, 4 diamonds, 4 crafting tables |
| Wireless Terminal | 4 planks, comparator, spyglass, glowstone dust, glass, ender pearl |
| Advanced Wireless Terminal | netherite upgrade template, Wireless Terminal, netherite ingot (smithing) |
| Inventory Cable (makes 6) | 4 sticks, 2 planks, 2 trapdoors, chest |
| Inventory Cable Connector | quartz, 2 planks, Inventory Cable, chest, ender pearl, diamond |
| Inventory Trim (makes 2) | 4 planks, 4 sticks, chest |
| Inventory Interface | 4 planks, 3 trapdoors, chest, ender pearl |
| Inventory Proxy | 5 planks, 3 trapdoors, chest |
| Open Crate | 6 planks, stick, trapdoor, chest |
| Basic Inventory Hopper | 2 planks, Inventory Cable, hopper |
| Level Emitter | redstone torch, 2 planks, Inventory Cable, comparator |
| Filing Cabinet | 4 smooth stone, 3 chests, 2 iron ingots |
| Shulker Dock | barrel, Inventory Cable, 2 iron ingots (shapeless) |
| Item Filter | 4 redstone dust, wool, 4 sticks |
| Inventory Configurator | any Inventory Trim, stick |
| Paint Kit | red, green, blue and black dye, bucket, water bucket, wool, stick |
| Ejector | 2 planks, Inventory Cable, 2 redstone, dropper |
| Exporter | 2 planks, Inventory Cable, 2 redstone, hopper |
| Disposal | 2 planks, Inventory Cable, 2 cactus, cauldron |

The Framed Inventory Cable, Framed Cable Connector, Proxy and Trim also have a plain recipe (4 sticks around the piece) and a "clean" recipe (the piece and a water bucket). Chests and planks may be any wooden chest or planks.

### Build a Simple Storage network {#build-a-simple-storage-network}

1. **Gather the first set.** Craft an Inventory Connector (4 planks, 2 chests, a comparator, a diamond and an ender pearl) and a Storage Terminal (4 planks, 2 comparators, a chest, glowstone dust and colourless glass). Use any planks and chests.
2. **Put your chests close together** in one room. Any chest, barrel or Sophisticated storage counts, and so do furnaces and inventories from other mods.
3. **Place the Inventory Connector** so it touches one chest. Every chest that touches it, or touches a chest already connected, joins the network. The connector only looks 16 blocks around itself.
4. **Bridge gaps.** If two chests do not touch, place an Inventory Trim between them. Trims carry the network through a wall of air without being an inventory.
5. **Place a Storage Terminal** touching the connector, or on a connected chest, and right-click it. You see every item in one list. Use the search bar, and click in the list to deposit what you carry.
6. **Hold [[B]] for the wheel** and pick Highlight Connected Inventories. Green outlines through walls show every chest that is part of the network. A chest without an outline is not connected.
7. **Reach another room.** Run Inventory Cables from the connector, end them at an Inventory Cable Connector placed against a chest, and continue. Remember the limit of 2,048 cables for one network.
8. **Add hoppers and pipes.** Place an Inventory Interface against the network so that hoppers, pipes and mob farms can feed the whole network, or use an Exporter to move items out.
9. **Tidy it.** Press the Tidy button once the network has grown. Put a glow item frame with an item on a chest to give that item a fixed home.
10. **Go wireless.** Craft a Wireless Terminal and sneak-right-click a terminal to bind it (32 blocks). Upgrade to the Advanced Wireless Terminal for 128 blocks, then add a beacon within 8 blocks of the terminal for dimension-wide range.

:::note Datapacks and scripts
The mod id changed from `toms_storage` to `obscuras_storage` in version 5.0.0, and its config moved to `config/obscuras_storage.json`. Datapacks and scripts must use `obscuras_storage:`.
:::

## Moving items {#moving-items}

### Omni Hopper {#omni-hopper}

[Obscura's Omni Hopper](wiki:mods/obscura-s-omni-hopper) ([Omni Hopper](wiki:mod-omni-hopper)) pulls from any one face and pushes to any other face, which gives 30 input and output combinations. It has 5 slots like a vanilla hopper, but its transfer cooldown is 5 ticks against 8 for the vanilla hopper, so it is 1.6 times faster. It moves one item per transfer, picks up dropped items on its input side, shows a comparator signal and is switched off by redstone. The recipe is 3 iron ingots, 2 diamonds and a chest.

The wide bowl is the **input** and the thin spout is the **output**. When you place it, the spout points into the block you click, and the bowl faces back toward you. If it points the wrong way, break it and place it again from another angle.

### Hopper Gadgetry {#hopper-gadgetry}

[Hopper Gadgetry](wiki:mods/hopper-gadgetry) adds three blocks and two minecart items:

| Block or item | What it does | Recipe |
|---|---|---|
| Grated Hopper | a hopper with filter slots: it only takes the item types you set | 5 iron ingots, iron bars and a chest; or iron bars on top of a hopper |
| Chute | passes items straight down into the container below it; has no storage of its own | 5 planks and a log |
| Duct | pushes items into connected containers in any direction, including up, and chains with other ducts; does not pull | 2 planks and an iron ingot in a row |
| Grated Hopper Minecart, Chute Minecart | the same ideas on rails | the block and a minecart |

### Set up auto-sorting with hoppers and the Omni Hopper {#set-up-auto-sorting-with-hoppers-and-the-omni-hopper}

Hoppers move items one by one, so they are best for single jobs. For the whole base use a [network](wiki:storage-and-logistics#build-a-simple-storage-network). Here is a farm line that sorts its own output:

1. **Collect the output.** Put a chest where the farm drops its items. Mob Grindworks' Absorption Hopper or a Kibe Vacuum Hopper can gather items and XP into a chest for you.
2. **Pull with an Omni Hopper.** Place an Omni Hopper so its bowl faces the chest and its spout points toward the next block. It also picks up loose items, and it works at 5 ticks per item.
3. **Filter with a Grated Hopper.** Put a Grated Hopper where the spout points and set its filter slots to the one item you want, for example rotten flesh. Anything else is refused, so keep a second chest in the line for the leftovers, or only use filters for what you really want.
4. **Store it.** Put a chest (Sophisticated chests work) under the Grated Hopper. Place a comparator on it if you want a redstone signal when it fills.
5. **Cut long lines.** A Chute drops items straight down into a container below. A Duct carries them sideways into the next container.
6. **Stop it.** A redstone signal switches off the Omni Hopper and vanilla-style hoppers. Use a lever to pause the line when you take items away.
7. **For a larger base,** stop sorting by hand. Add an Inventory Connector next to the collection chest, set a glow item frame on each target chest, and let the Tidy button do the rest. An Exporter with a filter feeds a furnace or a crafter. A Basic Inventory Hopper in Keep Stock mode keeps a set number of items in its target.

### Kibe {#kibe}

[Kibe Utilities](wiki:mods/kibe-utilities) is a toolbox. For storage it adds the Entangled Chest, Entangled Bag and Entangled Tank (linked storage you can reach from several places), the Trash Can, the Pocket Trash Can, the Pocket Crafting Table, the Magnet (pulls dropped items within 8 blocks while active) and three conveyor belts (Regular, Fast, Express). The Vacuum Hopper (4 obsidian, 2 iron bars, a chest, an ender eye and a bucket) pulls nearby dropped items and XP orbs into its inventory.

The pack removes the Kibe Chunk Loader and the Clutter Coin Pouch through Item Obliterator. Use claims instead of chunk loaders (see [Claims and parties](wiki:multiplayer#claims-and-parties)). Only one Kibe ring can be active at a time. The pack also changes the recipe for the Kibe Angel Ring, which is covered on [Exploration & Travel](wiki:exploration-and-travel).

### Mob Grindworks {#mob-grindworks}

[Mob Grindworks](wiki:mods/mob-grindworks) is the author's port of the core of Mob Grinding Utils for mob farms. It has 9 blocks and 10 upgrades. The Mob Masher needs a redstone signal and kills with a fake player, so drops, XP and Looting count as player kills; each of its six upgrade slots takes up to 10 of the same upgrade (`masherMaxUpgrades` in `config/obscuras_mob_grinder-server.json`). The Mob Fan pushes mobs; its upgrades add Distance (max 10), Width (max 3) and Height (max 3). The Absorption Hopper vacuums items and XP orbs in a 7x7x7 area, up to 19x19x19 with 6 Radius Upgrades, and pushes them into adjacent inventories, including an Obscura Inventory Interface.

| Tank | Capacity (buckets) |
|---|---:|
| Singularity Tank | 32 |
| XP Drain Singularity Tank | 32 |
| Jumbo Tank | 1,024 |

Fluid XP flows through pipes. A glass bottle on a tank with at least 200 mB of Fluid XP gives a Bottle o' Enchanting, and an XP Tap turns Fluid XP back into orbs.

### Carry On {#carry-on}

[Carry On](wiki:mods/carry-on) lets you pick up blocks with inventories (chests, furnaces and more) and small creatures with empty hands. The reach is 2.5 blocks, hostile mobs cannot be picked up (players can), and you cannot hit things while carrying. Blocks of Sophisticated Storage, Chipped, FramedBlocks, Waystones, Farmer's Delight and many other mods are on the forbidden list. The default key is [[Left Shift]], shared with sneak. Use Packing Tape for Sophisticated chests and barrels.

## Inventory comfort and clean-up {#inventory-comfort-and-clean-up}

On the player side, [Client Sort](wiki:mods/client-sort) adds Sort, Stack-fill, Match-transfer and Transfer buttons to inventories. [Inventory Essentials](wiki:mods/inventory-essentials) handles bulk transfer, bulk drop, shift-drag and refilling. [Mouse Tweaks](wiki:mods/mouse-tweaks) adds drag and wheel moving. [Shulker Box Tooltip \[Fabric/Forge/NeoForge\]](wiki:mods/shulker-box-tooltip-fabric-forge-neoforge) shows shulker contents in the tooltip, and [Get It Together, Drops!](wiki:mods/get-it-together-drops) merges nearby dropped items within 3.5 blocks. [Pick Up Notifier](wiki:mods/pick-up-notifier) logs picked-up items on screen and [Item Highlighter \[Fabric\]](wiki:mods/item-highlighter-fabric) highlights new items in the inventory.

On the network side, Obscura's [Tidy button and Frame Labels](wiki:storage-and-logistics#tidy-and-frame-labels) sort the chests for you.

The `/trashcan` command from [FTB Essentials (Forge & Fabric)](wiki:mods/ftb-essentials-forge-fabric) is also a sidebar button. `/crafting`, `/anvil`, `/smithing` and `/stonecutter` are switched on, and `/enderchest` is switched off.

## From first chest to late game {#from-first-chest-to-late-game}

- **Early:** wooden Sophisticated chests and barrels, a first backpack (4 string, 4 leather, a wooden chest) and Packing Tape.
- **Middle:** an Inventory Connector and Storage Terminal in your base, copper, iron and gold tier upgrades, a Basic Inventory Hopper or Exporter for automation, and the Kibe Magnet and Trash Can for clean-up.
- **Late:** diamond and netherite tiers, stack upgrades, the Advanced Wireless Terminal with a beacon next to its terminal for dimension-wide range, the Everlasting backpack upgrade and Mob Grindworks farms that feed a network.

The Absorption Hopper, Omni Hopper and Hopper Gadgetry blocks can feed any inventory.

## Tips {#tips}

- Open the highlight (Highlight Connected Inventories on the [[B]] wheel, or the button under Tidy) to see which inventories are part of the network. It is the quickest way to find a chest that is not connected.
- Use an Inventory Interface when you want hoppers, a mob farm or an Absorption Hopper to feed the whole network.
- Check the Disposal filter twice. Items are destroyed, not stored.
- Use Packing Tape before you break a full Sophisticated chest, or breaking may be cancelled with a message.
- On a server, operators can run `/obscuras_storage doctor top [count]` to find the heaviest networks. It needs permission level 2.
- Painted trims and cables work with Sodium, which the pack uses.

## See also {#see-also}

- [Building & Decoration](wiki:building-and-decoration) - Building Upgrades and furniture storage
- [Caves, Ores & Mining](wiki:caves-and-ores) - Carry On and other everyday tools
- [Exploration & Travel](wiki:exploration-and-travel) - the Kibe Angel Ring
- [Play with Friends](wiki:multiplayer) - claims and per-player Lootr chests
- [Controls](wiki:controls) - the Polybind wheel and the shared [[B]] key
- [Get a Server](wiki:running-a-server) - the server needs the same Obscura jar as the client
- [The Quest Book](wiki:quest-book) - the Hearth chapter "Rooms, Shelves and Backpacks"
