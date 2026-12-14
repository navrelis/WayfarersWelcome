---
title: Simple Storage Remastered
slug: mod-simple-storage
section: Mods
summary: Every block, item, key, recipe and setting of the storage network mod made for Nytheria, with step-by-step guides for terminals, cables, filters, wireless terminals, the Workshop Terminal, fluids and the Tidy button.
---
Simple Storage Remastered joins the chests, barrels and other inventories you already have into one network and lets you reach all of it from one terminal. There is no power, no channel setup and no autocrafting. It is Navrelis' fork of Tom's Simple Storage, and Nytheria ships version **7.0.0** (mod id `simple_storage_remastered`).

This page is the full reference. If you only want the short version of how to get started in the pack, read [Storage Networks](wiki:storage-and-logistics#storage-networks) first and come back here for the details.

:::note Server and clients need the same version
Everyone on a server must run the same 7.0.0 jar. The server's settings are sent to each player when they join, so a setting changed on the server applies to everybody.
:::

## Why Nytheria has it {#why-nytheria-has-it}

A big modpack means a lot of loot. Instead of walking between twenty chests, you put a terminal in your base and search for what you need. The mod is also built to stay cheap on busy servers: idle terminals and connectors cost almost nothing, and only changed items are sent to your screen. The pack uses the mod with its default settings, so everything below is also what you get in Nytheria.

|  |  |
|---|---|
| Version in the pack | v7.0.0 |
| Mod id | `simple_storage_remastered` |
| Author | Navrelis (fork of Tom's Simple Storage by tom5454) |
| Side | both; same version on server and client |
| Config file | `config/simple_storage_remastered.json` |
| Command | `/simple_storage_remastered doctor ...` (operators only) |
| Licence | MIT |
| Extras it works with in the pack | [EMI Remastered](wiki:mods/emi-remastered) (recipe transfer into the Crafting Terminal), [Jade](wiki:mods/jade) (block info), [Polymorph](wiki:mods/polymorph) (recipe choice), [Trinkets](wiki:mods/accessories-remastered) (belt slot), [Mod Menu](wiki:mods/mod-menu) |

## Build your first network {#build-your-first-network}

You need a few chests, an Inventory Connector and a Storage Terminal.

1. Craft an **Inventory Connector** (recipe below). It is the heart of a network, and every network needs one.
2. Place it on the ground near your chests. Put your chests, barrels or other containers right next to it, or next to a chest that already touches it. They join on their own.
3. Craft a **Storage Terminal** and put it against the connector, against a connected chest or against a trim. Right-click it. You now see every item of every connected chest in one list.
4. Click an item to take it. Put items back by clicking with an item on the cursor or by shift-clicking from your own inventory. The control mode button changes the clicks (see below).
5. Chests too far away? The connector scans **16 blocks** around itself. Close a gap with an **Inventory Trim** (see below), or run **Inventory Cables** to a far room.

You do not have to rebuild anything. Place a new chest next to the network later and it joins by itself.

:::tip Start small
Connector, one terminal and the chests you already own is a full network. Add cables, filters and wireless access when you want them.
:::

## Everything you can place {#everything-you-can-place}

Most blocks are made of wood and mined fastest with an axe. The Filing Cabinet is the exception and needs a pickaxe. Every block drops itself when you break it.

| Block | What it does |
|---|---|
| Inventory Connector | Connects all touching inventories into one network. A comparator next to it reads how full the whole network is |
| Inventory Trim | A slim frame that carries the connector's scan along, so a row of chests can be joined across gaps. Holds no items |
| Painted Inventory Trim | A trim painted with the look of another block (Paint Kit) |
| Inventory Cable | Joins inventories over long distances. Needs Inventory Cable Connectors at the ends and one Inventory Connector somewhere in the network |
| Framed Inventory Cable | A cable you can paint with the Paint Kit |
| Inventory Cable Connector | Attaches an inventory to a cable. Can filter (Inventory Configurator) and opens the Inventory Link screen with an empty hand |
| Inventory Cable Connector (Framed) | The paintable version |
| Inventory Interface | Lets hoppers and pipes put items into and take items from the whole network. A comparator reads the network behind it |
| Inventory Proxy | Extends the face of the block it points at, so a block with an inventory on one side can be reached through the proxy |
| Storage Terminal | The searchable list of everything in the network |
| Crafting Terminal | A Storage Terminal with a 3x3 crafting grid that takes missing ingredients from the network |
| Workshop Terminal | A Crafting Terminal with room for an anvil, smithing table, stonecutter, grindstone, enchanting table and ender chest (see below) |
| Fluid Connector | Joins all touching fluid tanks into one and adds a Fluids tab to the terminals |
| Compressed Bookshelf | Counts as one bookshelf in the Workshop Terminal's enchanting slot. A decorative block otherwise |
| Open Crate | Turns the space in front of it into an inventory of dropped items. A comparator reads the dropped items like a chest (27 stacks is 15). It creates item entities, so use it with care |
| Filing Cabinet | 512 slots that each hold one unstackable item. Refuses shulker boxes and bundles |
| Shulker Dock | Holds one vanilla shulker box and shows its 27 slots to the network, hoppers and comparators |
| Basic Inventory Hopper | Moves items in or out of the network. Can no longer be crafted; placed hoppers keep working |
| Level Emitter | Gives a redstone signal that follows how much of an item is in the network |
| Ejector | Drops matching items from the network into the world, like a dropper. Needs redstone |
| Disposal | Destroys matching items from the network for good. Starts paused |
| Exporter | Moves matching items from the network into the chest, barrel or other inventory in front of it |
| Extractor | Pulls matching items from the inventory or machine in front of it into the network |

| Item | What it does |
|---|---|
| Wireless Terminal | Opens a bound terminal from up to 32 blocks away |
| Advanced Wireless Terminal | 128 blocks, and unlimited range with a beacon. Fits the Trinkets belt slot, can restock your hand |
| Inventory Configurator | Sets priority, side, filter and skip on any inventory. Left-click a connector to see its stats |
| Paint Kit | Paints trims, framed cables, framed connectors and proxies with the look of another block. 100 uses |
| Item Filter | Filters by up to nine items |
| Tag Item Filter | Filters by item tag |
| Polymorphic Item Filter | Only lets in items that already exist in that inventory |
| Condition Filter | Filters by traits such as damaged, enchanted or food |

## Recipes {#recipes}

Many recipes take a tag, so any item of that kind works: "planks" is any planks, "chest" is any chest, "stick" is a wooden rod, "glass" is plain glass. A dash means an empty slot. All names are as the game shows them. The recipes are read from the mod's data in the pack.

### Network blocks {#network-blocks}

| Block | Makes | Grid, top to bottom |
|---|---:|---|
| Inventory Connector | 1 | planks, comparator, planks; chest, diamond, chest; planks, ender pearl, planks |
| Inventory Trim | 2 | planks, stick, planks; stick, chest, stick; planks, stick, planks |
| Inventory Cable | 6 | stick, planks, stick; trapdoor, chest, trapdoor; stick, planks, stick |
| Inventory Cable Connector | 1 | -, nether quartz, planks; inventory cable, chest, ender pearl; -, diamond, planks |
| Framed Inventory Cable | 1 | stick, -, stick; -, inventory cable, -; stick, -, stick |
| Inventory Cable Connector (Framed) | 1 | stick, -, stick; -, inventory cable connector, -; stick, -, stick |
| Inventory Interface | 1 | planks, trapdoor, planks; trapdoor, chest, trapdoor; planks, ender pearl, planks |
| Inventory Proxy | 1 | planks, planks, planks; trapdoor, chest, trapdoor; planks, trapdoor, planks |
| Open Crate | 1 | planks, stick, planks; planks, chest, planks; planks, trapdoor, planks |

To take paint off, craft the painted block with a **water bucket** (shapeless). This works for the Framed Inventory Cable, the Framed Cable Connector, the Inventory Proxy and the Painted Trim.

### Terminals and wireless {#terminals-and-wireless}

| Item | Recipe |
|---|---|
| Storage Terminal | planks, comparator, planks; chest, glowstone dust, glass; planks, comparator, planks |
| Crafting Terminal | crafting table, diamond, crafting table; diamond, Storage Terminal, diamond; crafting table, diamond, crafting table |
| Workshop Terminal | -, diamond, -; iron ingot, Crafting Terminal, iron ingot |
| Wireless Terminal | planks, comparator, planks; spyglass, glowstone dust, glass; planks, ender pearl, planks |
| Advanced Wireless Terminal | Smithing table: netherite upgrade smithing template, Wireless Terminal, netherite ingot |

### Storage and automation blocks {#storage-and-automation-blocks}

| Block | Recipe |
|---|---|
| Filing Cabinet | smooth stone, chest, smooth stone; iron ingot, chest, iron ingot; smooth stone, chest, smooth stone |
| Shulker Dock | barrel, inventory cable and two iron ingots (shapeless) |
| Level Emitter | -, redstone torch, -; planks, inventory cable, planks; -, comparator, - |
| Ejector | planks, inventory cable, planks; redstone, dropper, redstone |
| Exporter | planks, inventory cable, planks; redstone, hopper, redstone |
| Disposal | planks, inventory cable, planks; cactus, cauldron, cactus |
| Extractor | redstone dust, hopper, redstone dust; planks, inventory cable, planks |
| Fluid Connector | planks, comparator, planks; bucket, diamond, bucket; planks, ender pearl, planks |
| Compressed Bookshelf | four bookshelves in a 2x2 square |

### Tools and filters {#tools-and-filters}

| Item | Recipe |
|---|---|
| Inventory Configurator | -, trim; stick, - (two rows of two) |
| Paint Kit | red dye, green dye, blue dye; black dye, bucket, wool; water bucket, stick, - |
| Item Filter | redstone dust, stick, redstone dust; stick, wool, stick; redstone dust, stick, redstone dust |
| Tag Item Filter | Item Filter, comparator, name tag (shapeless) |
| Polymorphic Item Filter | Item Filter, comparator, diamond (shapeless) |
| Condition Filter | Item Filter, comparator, lapis lazuli (shapeless) |

## How a network connects {#how-a-network-connects}

- **Scan.** The Inventory Connector looks at every block around it up to **16 blocks** away. An inventory joins if it touches the connector, touches an inventory that is already connected, or touches a trim that carries the scan. The option `invConnectorScanRange` sets the distance.
- **Trims.** A trim holds no items. It only carries the connector's scan, so inventories on its far side join. Use trims to bridge a gap between two chests or to run along a wall.
- **Cables.** A cable network reaches any distance inside loaded chunks. Put an **Inventory Cable Connector** on each inventory you want, join them with **Inventory Cables**, and make sure one Inventory Connector is part of the network. One network follows up to **2,048** cables.
- **Which blocks join.** Anything that exposes an item inventory: chests, double chests (counted once), barrels, the Shulker Dock, Filing Cabinet, other mods' containers. The connector itself, the filter blocks and the terminals do not count as storage. Neither do machines: furnaces, smokers, blast furnaces, brewing stands, hoppers and the Omni Hopper (block tag `simple_storage_remastered:not_storage`) are never connected by the Inventory Connector. To use one, put an Inventory Cable Connector or an Exporter on it.
- **One chest, two halves.** Both halves of a double chest become one inventory.

### Why is my machine not showing up? {#why-is-my-machine-not-showing-up}

Look at the block and run `/simple_storage_remastered doctor block at <position>` (operators). It tells you if the block can join and why not, for example "not an inventory", "machine, not storage", "blacklisted" or "excluded by the Inventory Configurator". The default block blacklist contains `create:belt`.

## Using a terminal {#using-a-terminal}

Place a Storage Terminal or Crafting Terminal on the network and right-click it. Pick Open Terminal on the [[B]] wheel to open a bound terminal from further away (see the wireless section).

### The buttons {#the-buttons}

The buttons sit beside the window. Hover any of them to see its tooltip.

| Button | What it does |
|---|---|
| Sort type | Amount, Name, Mod, Rarity, Registry ID, Durability or Item Group |
| Reverse | Flips the sort order |
| Control mode | Vanilla, AE like or Refined Storage like (see below) |
| Ghost mode | Keeps the list in its current order while you hold [[Shift]], so entries do not jump while you shift-click |
| Terminal size | Default or Auto (a taller window) |
| Search options | Auto select the search box, keep your search, sync the search with the recipe viewer, smart search features |
| Tidy | Merges partial stacks and moves stray items to where they belong (see below) |
| Highlight Connected Inventories | Outlines every inventory of the network through walls |

The Crafting Terminal adds a recipe book button, a clear-grid button and a toggle that pulls missing items from your own inventory as well.

### Control modes {#control-modes}

| Mode | Pull one item | Transfer one item |
|---|---|---|
| Vanilla like | right click | shift + right click |
| AE like | shift + right click | ctrl + shift + right click |
| Refined Storage like | middle click | shift + middle click |

### Searching {#searching}

Type in the search box. A space means AND, `|` means OR.

| You type | It finds |
|---|---|
| `iron` | Items whose name or tooltip contains "iron" |
| `@minecraft` | Items from one mod |
| `#logs` | Items with an item tag |
| `$text` | Items whose component text contains "text" |

You can mix them. The search `@minecraft #logs | @create` finds Minecraft logs, or anything from Create.

### Find where an item is {#find-where-an-item-is}

Hold [[Alt]] and click an item. The terminal closes and every inventory that holds the item is outlined through walls for 10 seconds, nearest 64 first. A message in the action bar tells you how many were found, and how many are in other dimensions or have no known place. The **Highlight** button, or its key, outlines the whole network instead (nearest 256 in the current dimension), also tanks that hold fluids or XP.

### Crafting from the network {#crafting-from-the-network}

1. Open a Crafting Terminal.
2. Fill the grid by hand, with the recipe book, or with [EMI](wiki:mods/emi-remastered) by pressing the plus sign on a recipe. It takes missing ingredients from the network. It only fills 3x3 crafting recipes.
3. Take the result.
4. If you want it to use your inventory as well, switch on "Pull missing items from the player's inventory".

If a recipe has alternatives, [Polymorph](wiki:mods/polymorph) lets you choose which result you get. In [EMI](wiki:mods/emi-remastered)'s recipe view, the slots of items you do not have are marked; items stored in the network count.

## Workshop Terminal {#workshop-terminal}

The Workshop Terminal is a Crafting Terminal with six upgrade slots. Put the vanilla block into its slot and a tab for that mode appears. The Crafting tab is always there.

| Upgrade | Mode |
|---|---|
| Any anvil, also chipped or damaged | Rename field and level cost, "Too Expensive!" as in vanilla |
| Smithing Table | Template, base and addition with a preview of the result |
| Stonecutter | Recipe list |
| Grindstone | The XP goes to you |
| Enchanting Table | Three offers as in vanilla, with its own bookshelf slot |
| Ender Chest | Your own ender chest; shift-click moves items between it and the network |

- **Enchanting.** Only the shelves in the bookshelf slot count, up to **15** (level 30). Bookshelves and Compressed Bookshelves go in, and a Compressed Bookshelf counts as **one** bookshelf. When XP is stored in the network, an enchantment uses it first and only takes your own for the rest.
- Items left in a work area go back to you or into the network when you switch modes or close the terminal.
- The upgrades are saved with the block and drop when you break it. A Wireless Terminal can be bound to it.

## Fluids and XP {#fluids-and-xp}

Place a **Fluid Connector** on the network. It joins every fluid tank that touches it, or touches a connected tank, into one big tank; trims bridge gaps with the same range as the Inventory Connector. Minecraft itself has no fluid tanks, so you need a mod that adds them. Machines can pump fluids and liquid XP in and out. Right-click the connector with an empty hand to see how many tanks it found.

- Terminals on that network get an **Items** and a **Fluids** tab. The Fluids tab lists every fluid with its amount. Click a fluid with an empty bucket to fill it, or with a full one to empty it into the network.
- Two buttons in the Fluids tab move XP: **Deposit** and **Withdraw**. Click for 1 level, right-click for 10 levels, shift-click for all.
- The network holds XP as a liquid: any fluid in the tag `c:experience`, at **20 mB per XP point**. You need a mod that adds such a fluid and a tank for it.

## Wireless terminals {#wireless-terminals}

1. Craft a **Wireless Terminal**.
2. Sneak and right-click a Storage, Crafting or Workshop Terminal to bind it. [Open Parties and Claims](wiki:mods/open-parties-and-claims-team-claims) claims are respected when you bind. The tooltip then shows the coordinates and dimension.
3. Right-click the item in the air, or pick Open Terminal on the [[B]] wheel, to open that terminal from up to **32 blocks** away in the same dimension. A basic Wireless Terminal is not helped by beacons.
4. For more reach, smith an **Advanced Wireless Terminal**. It reaches **128 blocks**, and with a beacon near the *terminal* it reaches further.

| Beacon within 8 blocks of the terminal | Advanced Wireless Terminal range |
|---|---|
| None | 128 blocks, same dimension |
| Level 1 | anywhere in the same dimension |
| Level 3 | anywhere, across dimensions |

The terminal's chunk has to be loaded. The Advanced Wireless Terminal is fire resistant, because it is a netherite item, and it fits the belt slot of [Trinkets](wiki:mods/accessories-remastered).

### Pick block from storage and Restock {#pick-block-from-storage-and-restock}

- **Pick Block.** Middle-click a block you do not carry. If a bound terminal is in range, a stack of it is pulled from the network. You get messages such as "No wireless terminal in range" or "Inventory full".
- **Restock.** With an Advanced Wireless Terminal in your inventory, toggle Restock with its key. While it is on, a block stack in your main hand that drops below 16 items is topped up from storage.

Both can be switched off by the server (`buildersReachEnabled`, `restockEnabled`).

## Filters and the Inventory Configurator {#filters-and-the-inventory-configurator}

Right-click any inventory of the network with the **Inventory Configurator** to open its settings:

- **Priority** from Lowest to Highest. Items go into higher priority inventories first.
- **Side.** Which face of the inventory the network uses.
- **Filter.** Put a filter item in the slot to allow or deny items.
- **Keep last item.** Never empties the slot completely.
- **Skip.** Exclude the inventory from the network.

Holding the Configurator highlights painted blocks. Left-click an Inventory Connector with it to get one chat line with the number of inventories, slots, how full the network is and the number of terminals.

| Filter | Use |
|---|---|
| Item Filter | Nine ghost slots for items, with a toggle to match components or not |
| Tag Item Filter | Put an item in the slot, then pick which of its tags to filter by |
| Polymorphic Item Filter | Only lets in items that already exist in that inventory |
| Condition Filter | Set each trait to Ignore, Required or Excluded: Damaged, Enchanted, Renamed, Stackable, Food, Fuel, Smeltable, Block, Has contents |

Filters have an allow mode and a deny mode. An empty allow list blocks everything (the screen warns you), and a Condition Filter with nothing set matches nothing.

### Frame Labels {#frame-labels}

Stick a **glow item frame** on any face of a connected chest and put an item in it. That chest then takes only that item from the network, and gets filled first. Everything already in the chest stays visible. Several frames label a chest with several items, and either half of a double chest labels the whole. A filter item in the frame works as that filter. A filter set with the Configurator on the same chest wins over the label. Only glow item frames count. Holding the Configurator outlines labelled chests within 16 blocks.

## Move items in and out {#move-items-in-and-out}

### Basic Inventory Hopper {#basic-inventory-hopper}

It can no longer be crafted and is gone from the creative tab and EMI. Use the Extractor to pull items in and the Exporter to push them out. Hoppers already placed in a world keep working: in Normal mode a redstone signal switches it off, and with the Inventory Configurator you can change its mode (Normal, Pulse, Keep Stock) and, sneaking, its amount.

### Extractor {#extractor}

The Extractor is a reverse Exporter: its **front** faces the inventory or machine to empty, its **back** plugs into a cable, connector, interface or a single inventory. It sees the machine from the side it touches, so under a furnace it takes only the output. It has the Exporter's nine filter slots, the **Exact** toggle and an amount of one stack or one item. An empty filter moves nothing, and a redstone signal stops it. It never inserts into a machine on its own network.

### Exporter, Ejector and Disposal {#exporter-ejector-and-disposal}

These three wooden blocks share one screen with a 3x3 filter of ghost slots. Nothing is consumed from you. Their **back** plugs into the network (a cable, a connector, an interface, or a single inventory). Their **front** is the output.

1. Place the block against a cable or connector and the back plugs in. Place it against a chest and the front faces the chest. Otherwise the front faces you, like a dropper.
2. Right-click it and drag items or filter items into the nine slots. An empty filter does nothing.
3. Check the status line: Running, Paused, Stopped by redstone, Needs redstone, No source, No target or Filter is empty.

| Block | What it does | Redstone |
|---|---|---|
| Exporter | Moves matching items into the inventory in front. Stack per operation, one item, or **Keep N**: fills the target up to N matching items (1 to 9999, default 64), then waits | A signal stops it |
| Ejector | Drops matching items in front. Modes Continuous (one batch each cooldown while powered) and Pulse (one batch per pulse). Amount: one item or one stack | Only works while powered |
| Disposal | Destroys matching items. Counts what it destroyed, up to 256 different items. Hold Shift and click to reset the counter | Starts paused. A signal stops it |

An Exporter never pulls from the inventory it fills, and nothing is lost when the target is full. The **Exact** toggle makes a plain filter entry match only the same item with the same data. The pace is one operation every **8 ticks**.

:::warning The Disposal destroys items forever
It has a red warning in its screen for a reason. The counter is lost when the block is broken.
:::

## Level Emitter and comparators {#level-emitter-and-comparators}

Place a Level Emitter on the network, set the item in its filter and a number. Switch between "more than" and "less than", and between On/Off and Analog output.

| Mode | Signal |
|---|---|
| On/Off | 15 while the condition is met |
| Analog, more than | 0 when none is stored, rises with the amount, 15 at the number or more |
| Analog, less than | 15 when none is stored, falls as the amount rises, 0 at the number or more |

Vanilla comparators can read the fill level of the Inventory Connector (the whole network), the Inventory Interface, Filing Cabinet, Open Crate and Shulker Dock.

## Shulker Dock, Filing Cabinet, Open Crate {#shulker-dock-filing-cabinet-open-crate}

### Shulker Dock {#shulker-dock}

1. Right-click the dock with a shulker box to dock it. If a box is docked, the two swap.
2. Right-click with an empty hand to take the box out.
3. The box's 27 slots join the network like a chest. The window on the front shows the box's colour.

Sneak and right-click with a box in your hand to place it as a normal block. Breaking the dock drops the dock and the box with its contents. Only the 17 vanilla shulker boxes fit (item tag `simple_storage_remastered:dockable`). A box with an unopened loot table is refused, so it cannot reroll its loot.

### Filing Cabinet {#filing-cabinet}

512 slots for unstackable items, one per slot, for example tools, armour or potions. It refuses shulker boxes, bundles and other containers. It shows as a normal inventory in the network.

### Open Crate {#open-crate}

It turns the space in front of it into an inventory of dropped items. It makes item entities, so keep it where drops are safe.

## Paint Kit {#paint-kit}

Craft the kit, then sneak and right-click a full block to copy its look. Then right-click a trim, framed cable, framed connector or proxy to paint it. The kit has 100 uses. A water bucket cleans a painted block in the crafting grid.

## Tidy storage {#tidy-storage}

Press the broom button in a terminal. For each item the mod picks a "home": a chest labelled with a glow frame for that item, else a chest whose filter allows the item (highest priority, then the one holding most), else the chest that already holds the most. Partial stacks merge and stray items move home.

- Up to **8** stack moves per tick, up to **30 seconds** per run, **30 seconds** cooldown before the same network can be tidied again.
- It never empties an inventory set to keep last item, and nothing is dropped or voided. A run that is stopped keeps the moves already made.
- It leaves alone Filing Cabinets, Open Crates, Proxies, Interfaces, furnaces, brewing stands, hoppers, droppers, dispensers, jukeboxes, lecterns, chiseled bookshelves, decorated pots, crafters and anything marked Skip. Docked shulker boxes are not touched unless `tidyIncludeDocks` is on.
- Everyone who has the terminal open sees the same progress. Click the button again to stop.

## Inventory Link {#inventory-link}

An Inventory Cable Connector can link to other connectors far away, even in another dimension.

1. Right-click a connector with an **empty hand**.
2. Type a channel name, click the plus button to create it, and pick it in the list. The visibility button cycles **Private**, **Party** (your [Open Parties and Claims](wiki:mods/open-parties-and-claims-team-claims) party) and **Public**; shift-click goes back. The game checks access when you pick a channel, and hovering a channel shows its owner.
3. Do the same at the other end and select the same channel. Both ends join the same network.

| Condition | Result |
|---|---|
| No beacon, same dimension | Works within **4,096** blocks of each other |
| A beacon at both ends, the stronger one level 1 | Unlimited range in the same dimension |
| A beacon at both ends, the stronger one level 3 | Across dimensions |

Both ends' chunks must be loaded. The tooltip of the connector shows these rules in game. Each player can create up to 20 channels (from the mod's changelog).

## Keys {#keys}

| Key (setting) | Pack default | What it does |
|---|---|---|
| Open Terminal | [[B]] | Opens the bound terminal of a carried wireless terminal |
| Toggle Restock | [[B]] | Turns Restock on or off |
| Highlight Connected Inventories | [[B]] | Outlines the network (see below) |

The mod's own defaults are Open Terminal on B, Toggle Restock unbound, Highlight on H. Nytheria's [Keybind Overrides](wiki:mod-keybind-overrides) defaults put all three on B, so one key carries several actions with the backpack keys and the equipped ender chest. B opens a wheel: hold it, move the mouse to the action and release. A quick tap repeats your last pick. See [Controls](wiki:controls#keybind-wheels). Rebind any of them in Controls under Gameplay.

The highlight key works in the world too: look at a terminal, cable, connector, cable connector, Ejector, Disposal or Exporter within 8 blocks, or hold a bound wireless terminal. In an open terminal it works while no text box has focus. Each player can make one request per second.

## Settings {#settings}

Edit `config/simple_storage_remastered.json` while the game is closed (or the server's copy). Out-of-range values are clamped. Nytheria uses the default for every option.

| Option | Default | Nytheria | Range | What it does |
|---|---|---|---|---|
| `onlyTrims` | false | false |  | If on, inventories do not pass the scan on; they must touch the connector or a trim |
| `runMultithreaded` | true | true |  | Scan on extra threads |
| `invConnectorScanRange` | 16 | 16 | 1 to 64 | Connector scan distance |
| `invConnectorMaxCables` | 2048 | 2048 | 1 to 16384 | Cables one cable connector follows |
| `wirelessRange` | 32 | 32 | 4 to 256 | Wireless Terminal reach |
| `advWirelessRange` | 128 | 128 | 16 to 1024 | Advanced Wireless Terminal range |
| `wirelessTermBeaconLvl` | 1 | 1 | -1 to 4 | Beacon level for unlimited range in the same dimension. -1 disables |
| `wirelessTermBeaconLvlCrossDim` | 3 | 3 | -1 to 4 | Beacon level for cross-dimension access |
| `invLinkBeaconLvl` | 0 | 0 | -1 to 4 | -1 switches Inventory Link off, any other value changes nothing |
| `invLinkBeaconRange` | 4096 | 4096 | 1 to 65536 | Link range without beacons |
| `invLinkBeaconLvlSameDim` | 1 | 1 | -1 to 4 | Beacon level for unlimited same-dimension links |
| `invLinkBeaconLvlCrossDim` | 3 | 3 | -1 to 4 | Beacon level for cross-dimension links |
| `basicHopperCooldown` | 8 | 8 | 1 to 200 | Ticks between Basic Inventory Hopper moves |
| `filterBlockCooldown` | 8 | 8 | 1 to 200 | Ticks between Ejector, Disposal and Exporter operations |
| `blockedBlocks` | `create:belt` | `create:belt` |  | Block ids the connector ignores |
| `blockedMods` | empty | empty |  | Mod ids whose blocks the connector ignores |
| `notStorageBlocks` | empty | empty |  | Extra block ids the connector never treats as storage, on top of the `not_storage` tag |
| `classicGui` | false | false |  | Client option: the old grey screens instead of the oak ones. Applies after a game restart |
| `buildersReachEnabled` | true | true |  | Pick Block from storage |
| `restockEnabled` | true | true |  | Restock toggle |
| `itemLocatorEnabled` | true | true |  | Alt-click locate and Highlight |
| `frameLabelsEnabled` | true | true |  | Frame Labels |
| `tidyEnabled` | true | true |  | The Tidy button |
| `tidyOpsOnly` | false | false |  | Only operators can use Tidy |
| `tidyMovesPerTick` | 8 | 8 | 1 to 64 | Stack moves per tick |
| `tidyMaxSeconds` | 30 | 30 | 5 to 600 | Longest run |
| `tidyCooldownSeconds` | 30 | 30 | 0 to 3600 | Wait between runs |
| `tidyIncludeDocks` | false | false |  | Tidy also rearranges docked shulker boxes |
| `doctorMaxInventories` | 0 | 0 | 0 to 1000000 | Network Doctor cap per network. 0 is no cap |
| `doctorWarnMs` | 5.0 | 5.0 | 0 to 1000 | Log a warning above this many ms per tick. 0 is off |
| `doctorWarnInventories` | 0 | 0 | 0 to 1000000 | Log a warning above this many inventories. 0 is off |

## For server owners: Network Doctor {#for-server-owners-network-doctor}

The command needs permission level 2 or the console.

| Command | Result |
|---|---|
| `/simple_storage_remastered doctor top [count]` | The heaviest networks by average time per tick |
| `/simple_storage_remastered doctor at [pos] [dimension]` | One network in detail: inventories, slots, cables, terminals, hoppers, skipped blocks with the reason, timing and a hint for the likely cause |
| `/simple_storage_remastered doctor block [id]` and `doctor block at <pos>` | Whether a block can join a network and why |
| `/simple_storage_remastered doctor config` | The effective server settings, changed ones marked, and the block tags that decide connectivity |
| `/simple_storage_remastered doctor reset` | Clears the timing windows |
| `/simple_storage_remastered doctor export` | Writes a JSON and a CSV file to `<world>/simple_storage_remastered/doctor/` |

Timing is always on and costs almost nothing. A warning goes to the log, at most once per network every 10 minutes, when a network is slow. Packs can extend the tag `simple_storage_remastered:dockable` (which shulker boxes fit the dock) and the block tags `simple_storage_remastered:tidy_skip` and `simple_storage_remastered:not_storage`.

## Credits and licence {#credits-and-licence}

- **Navrelis**: development, performance work and every new feature of this fork.
- **tom5454**: author of Tom's Simple Storage, the base of this mod. The original is MIT licensed, copyright 2020. This fork keeps his notice next to Navrelis' own.
- **Luna**: the vanilla-style textures, used with her permission.

The mod is released under the MIT licence, and the licence ships inside the jar. More names are on [Credits](wiki:credits).

## FAQ {#faq}

**Do I need power or channels?** No. Connect inventories and open a terminal.

**I had Obscura's Simple Storage. Is my storage lost?** No. The mod was renamed in 6.0.0, and blocks, items, filters and link channels are converted when the world loads. Datapacks that use the old ids are not. Back up your world first.

**Can it craft for me?** It does not autocraft. The Crafting Terminal takes the ingredients from the network for crafting you start yourself.

**Why does B open a wheel?** In Nytheria the storage keys share B with the backpack key. Hold B and pick, or rebind one action. See [Controls](wiki:controls).

**Is there a limit on chests?** There is no fixed limit. A very large network costs more time per tick. Fewer, larger inventories are cheaper than many small ones.

**What happens when I break the connector?** The terminal shows nothing until a connector joins the network again. Nothing is lost.

**Does it work with Sophisticated Storage and other mods' chests?** Yes, if the block exposes an item inventory. Use `doctor block` to check a block.

**Can I use a terminal on a mob farm?** Yes. Pair a Disposal or an Exporter with a Level Emitter to handle the output.

**Is Disposal safe?** It destroys what it matches, on purpose. It starts paused so you can set the filter first.

## See also {#see-also}

- [Storage Networks](wiki:storage-and-logistics#storage-networks): the short guide in the pack
- [Controls](wiki:controls): the shared keys and Keybind Overrides wheels
- [Obscura's Omni Hopper](wiki:mod-omni-hopper): a hopper that works on any side
- [Keybind Overrides](wiki:mod-keybind-overrides): why one key can open a wheel
- [The mod's catalog entry](wiki:mods/simple-storage-remastered-tom-s-simple-storage-fork)
