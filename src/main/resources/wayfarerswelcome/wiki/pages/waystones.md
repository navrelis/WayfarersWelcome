---
title: Waystones
slug: waystones
section: Guides
summary: Every Waystones recipe, what a trip costs in experience points, what scrolls, plates and sharestones do, who can edit or break a waystone, and where wild waystones generate.
---
Waystones are stone shrines you activate once and then travel between. This page is a child of [Exploration & Travel](wiki:exploration-and-travel) and covers the [Waystones](wiki:mods/waystones) mod (version 21.1.46) exactly as Nytheria ships it: the recipes, what each trip costs, and what the pack changes.

The pack changes none of the mod's recipes and adds no data pack for it. Everything below comes from the mod's own files and from `config/waystones-common.toml`.

## How it works {#how-it-works}

A waystone is a block you find in the world or craft yourself. Right-click it once to activate it ("Activated Waystone: ..."), and from then on it is on your list. Right-click an activated waystone, or use a Warp Stone or a Warp Scroll, and the menu "Select your destination" opens. It lists every waystone you have activated, and shows the experience cost of each trip before you click.

Each player activates waystones for themselves. A friend who has never touched your waystone does not see it on their list, unless you make it visible to a team, to matching sharestones or to everyone (see [Sharing places](wiki:waystones#sharing-places)).

The menu can sort by name, by distance or by your own order, and it has groups (Favorites, Overworld, Villages, Players and more), a "Manage Waystones" screen to hide or reorder entries, and a personal settings screen where you can give any waystone an alias of your own.

Activated waystones and sharestones also appear on the Xaero minimaps as waypoints without any setup: the pack's default minimap profile switches on both "Discovered Waystone Waypoints" and "Other Waystone Waypoints" (the second one includes sharestones). See [Exploration & Travel](wiki:exploration-and-travel#maps) for the map side.

### Blocks and items {#blocks-and-items}

| Family | What it is |
|---|---|
| Waystone, 10 styles | the normal shrine: Waystone, Mossy, Sandy, Black, Deepslate, Ender, Nether, Purpur, Prismarine and Muddy Waystone. All work the same, only the look differs. |
| Sharestone, 15 colours | one per dye except white. Teleports you to any other sharestone of the same colour. |
| Portstone, 16 colours | one per dye, white is plain "Portstone". You can leave from one, but you cannot teleport to it. |
| Warp Plate | a pressure plate that sends you to a linked plate. |
| Warp Portal | a portal made by a Portal Scroll. |
| Fleeting Memorial | a marker for a place of death (see the Epitaph below). |

## Recipes {#recipes}

All of these are the mod's own recipes, unchanged in Nytheria. Almost everything needs a Warp Stone, so make that first. Rows are written as the crafting grid, top to bottom.

### Warp Stone and waystones {#warp-stone-and-waystones}

| Item | Grid | Result |
|---|---|---|
| Warp Stone | Amethyst Shard, Ender Pearl, Amethyst Shard / Ender Pearl, Emerald, Ender Pearl / Amethyst Shard, Ender Pearl, Amethyst Shard | 1 (4 amethyst shards, 4 ender pearls, 1 emerald) |
| Waystone | empty, Stone Bricks, empty / Stone Bricks, Warp Stone, Stone Bricks / Obsidian x3 | 1 (3 stone bricks, 3 obsidian, 1 Warp Stone) |
| Mossy Waystone | same pattern with Mossy Stone Bricks | 1 |
| Sandy Waystone | same pattern with Chiseled Sandstone | 1 |
| Black Waystone | same pattern with Blackstone | 1 |
| Deepslate Waystone | same pattern with Deepslate | 1 |
| Ender Waystone | same pattern with End Stone Bricks | 1 |
| Nether Waystone | same pattern with Red Nether Bricks | 1 |
| Purpur Waystone | same pattern with Purpur Block | 1 |
| Prismarine Waystone | same pattern with Prismarine | 1 |
| Muddy Waystone | same pattern with Mud Bricks | 1 |
| Mossy Waystone (shortcut) | shapeless: a Waystone and 3 Moss Blocks, or a Waystone and 3 Vines | 1 |

### Sharestones and portstones {#sharestones-and-portstones}

| Item | Grid | Result |
|---|---|---|
| Sharestone (any of the 15 colours) | Stone Bricks x3 / Dye, Warp Stone, Dye / Obsidian x3 | 1 |
| Portstone (any of the 16 colours) | Dye, Stone Bricks, Dye / Stone Bricks, Warp Stone, Stone Bricks / Polished Andesite x3 | 1 |

The dye decides the colour. There is no recipe for a white sharestone.

### Warp plates, dust and shards {#warp-plates-dust-and-shards}

| Item | Grid | Result |
|---|---|---|
| Warp Dust | shapeless: Ender Pearl, Amethyst Shard | 4 |
| Dormant Shard | shapeless: 2 Warp Dust, Flint | 1 |
| Deepslate Shard | shapeless: Deepslate, Flint | 1 |
| Warp Plate | Stone Bricks, Warp Dust, Stone Bricks / Warp Dust, Dormant Shard, Warp Dust / Stone Bricks, Warp Dust, Stone Bricks | 1 (4 stone bricks, 4 warp dust, 1 dormant shard) |

### Scrolls and other items {#scrolls-and-other-items}

| Item | Grid | Result |
|---|---|---|
| Blank Scroll | Gold Nugget, Feather, Gold Nugget / Paper x3 | 3 |
| Return Scroll | Gold Nugget, Ink Sac, Gold Nugget / Paper x3 | 3 |
| Warp Scroll | Gold Nugget, Ink Sac, Gold Nugget / Gold Nugget, Ender Pearl, Gold Nugget / Paper x3 | 3 |
| Portal Scroll | Amethyst Shard, Ink Sac, Amethyst Shard / Amethyst Shard, Ender Pearl, Amethyst Shard / Paper x3 | 3 |
| Twinbound Feather | shapeless: Feather, Amethyst Shard, Gold Nugget, Ink Sac | 1 |
| Epitaph | Gold Nugget x3 / Amethyst Shard, Deepslate, Amethyst Shard / Gold Nugget x3 | 1 |
| Bound Scroll | not crafted: use a Blank Scroll on a waystone |  |

## What each item does {#what-each-item-does}

| Item | What it does | Cost and wear |
|---|---|---|
| Warp Stone | Hold right-click for 1.6 seconds, then pick any activated waystone. | Pays the experience cost. Loses 1 durability per trip, 128 in total, and takes durability enchantments. |
| Warp Scroll | Hold right-click for 1.6 seconds, then pick any activated waystone. | Free of experience. The scroll is used up. |
| Bound Scroll | Takes you straight to the waystone it is bound to. Make it by using a Blank Scroll on a waystone. | Free of experience. Used up. |
| Return Scroll | Takes you to your return portal if you have one, otherwise to the nearest waystone. | Free of experience. Used up. |
| Portal Scroll | Pick a waystone and a Warp Portal opens beside you that leads there. It needs free space ("There is no space to open a Warp Portal here"). | Free of experience. Used up. |
| Warp Plate | Stand on it for 0.75 seconds and you are sent to the plate it is linked to. | Free of experience. |
| Sharestone | Opens a list of the other sharestones of its colour. | Pays the experience cost. |
| Portstone | You can leave from it, nobody can teleport to it. | Pays the experience cost. |
| Twinbound Feather | Two players use their feathers on each other to link them (the mod calls it twinning). | See the settings table. |
| Epitaph | Carried when you die, it makes a Fleeting Memorial at your death place. | Trips to a memorial are free. |

Warp Plates are linked with shards. A Dormant Shard attunes a plate when you put it in. An Attuned Shard is carried to a second plate and put in there, which makes that plate lead to the first one. A Deepslate Shard locks a plate. A Crumbling Attuned Shard works once and is then used up. A plate without a shard tells you "This warp plate is not bound to another warp plate yet."

## Numbers and settings in Nytheria {#numbers-and-settings-in-nytheria}

A trip is paid in experience **points**, not levels. These are the pack's values from `config/waystones-common.toml`.

| Setting | Value | What it means for you |
|---|---|---|
| Cost in the same dimension | 0.01 point per block | about 1 point per 100 blocks |
| Cost between dimensions | 27 points, flat | the price does not depend on distance |
| Maximum cost | 27 points | the same-dimension price stops growing at 2,700 blocks |
| Minimum cost | 0 |  |
| Free when the source is | a scroll (Warp, Bound, Return, Portal) or a Warp Plate | no experience, also across dimensions |
| Free when the target is | a global waystone or a Fleeting Memorial | no experience |
| Paid sources | Warp Stone, waystone, sharestone, portstone |  |
| Cooldowns | none for Warp Stone, scrolls and waystones | the pack's only cooldown rule applies to the inventory button, which is switched off |
| Inventory button | off | `inventoryButton` is empty, so there is no button in the inventory |
| Warp Stone and scroll use time | 32 ticks (1.6 seconds) | keep holding right-click |
| Warp Plate standing time | 15 ticks (0.75 seconds) |  |
| Warp Plate cooldown | 20 ticks (1 second) | time off the target plate before it can send you again |
| Pets and leashed animals | travel with you, also between dimensions |  |
| Blocked from travelling | the Wither | it is on the entity deny list |
| Warp modifiers | on | see below |

Examples: a trip of 1,000 blocks costs 10 points. A trip of 5,000 blocks costs 27 points. A trip between the Overworld and the Nether costs 27 points. A Warp Scroll costs no points whatever the distance. 27 points are 3 levels if you start at level 0, but only a fraction of one level once you are past level 15.

The mod also has a "warp modifiers" feature (switched on here). A waystone's owner can slot items from a fixed list (blaze powder, poisonous potato, ink sac, milk bucket, honey block, diamond, feather, magma cream, wither rose, quartz, spider eye, redstone torch) into the "Manage Modifiers" screen to apply status effects to travellers. I did not check what each item does.

### Dimension rules {#dimension-rules}

The pack sets no rule that refuses a trip, so you can travel between any two dimensions as long as you have activated a waystone in the target one. The only price is the flat 27 points, and scrolls and plates skip it. The mod's own message "You cannot warp between these worlds" only appears when a rule refuses a trip, and this config has none. See [Dimensions](wiki:dimensions) for how to reach each realm for the first time.

## Sharing places {#sharing-places}

| Visibility setting | Who sees the waystone |
|---|---|
| Visible upon Activation (default) | each player who has activated it |
| Visible to Team | your team |
| Visible to matching Sharestones | any sharestone of that colour, so a coloured sharestone lists it |
| Teleports via Attuned Shard | reached through an Attuned Shard instead of the menu |
| Visible to Everyone (global) | every player, and trips to it are free |

Global waystones are for operators. `allowEveryoneToManageGlobalWaystones` is false, so only players in Creative mode (the mod's edit-all right) can make a waystone global or edit one that is not theirs. Operators in Survival do not get it automatically.

## Who can edit and break a waystone {#who-can-edit-and-break-a-waystone}

- **Edit:** `restrictedWaystones` is `["PLAYER"]`, so a waystone a player placed can only be edited by its owner ("Only the owner may edit this waystone").
- **Break:** the mod can refuse breaking generated waystones, but that rule needs the separate Unbreakables mod, which is not in this pack. Nothing in the pack's waystone files stops a player from breaking a waystone. Use a claim (below).
- **Pick up:** a waystone breaks into an item with a pickaxe. With a Silk Touch tool the item keeps its data (the name and settings). Carry On cannot lift waystones, because `waystones:*` is on its blacklist.
- **Commands:** every `/waystones` command (activate, forget, count, place, list, gui, cooldown, twinbound) needs operator level 2.

## Where wild waystones generate {#where-wild-waystones-generate}

| Setting | Value |
|---|---|
| Spacing | about 25 chunks apart (`chunksBetweenWildWaystones`) |
| Dimensions | Overworld, Nether and End only (`wildWaystonesDimensionAllowList`) |
| Style | follows the biome (`wildWaystoneStyle = BIOME`) |
| Names | the mod's own random name generator, `{MrPork}` template |
| Villages | `spawnInVillages = REGULAR`: waystones appear in some villages, not in every one |

The style comes from the biome tags in the mod. The lists contain only vanilla biome ids, and no other jar in the pack adds to them, so modded biomes get no wild waystones.

| Style | Generates in |
|---|---|
| Waystone (plain) | plains, forests, taiga, savanna, badlands, windswept and meadow biomes, mountain peaks and slopes, rivers, beaches, oceans, dripstone caves and lush caves |
| Mossy | swamp, mangrove swamp, mushroom fields, jungle, sparse jungle, bamboo jungle |
| Sandy | desert |
| Black | the Nether biomes: nether wastes, soul sand valley, crimson forest, warped forest, basalt deltas |
| Deepslate | deep dark |
| Ender | the End and its highlands, midlands, barrens and small islands |
| Nether, Purpur, Prismarine, Muddy | never generate, craft only |

The mod also has a mode that adds a guaranteed waystone to every desert, plains, savanna, snowy and taiga village. It needs `spawnInVillages = FREQUENT`, and the pack uses `REGULAR`, so that mode is off.

The Aether, Twilight Forest, Otherside, Eternal Starlight, Astral Dimension and Setback get no wild waystones. Bring your own and activate it there.

## Looks: the Fresh Waystones Texture {#looks-the-fresh-waystones-texture}

The pack includes a resource pack, [Fresh Waystones Texture](wiki:mods/fresh-waystones-texture) (`waystones_1.21.1.zip`). It restyles the waystone, sharestone and portstone textures and the active-glow overlays, and it is in the pack's default resource pack list. It changes looks only.

## How to {#how-to}

### Activate and link waystones {#activate-and-link-waystones}

1. **Find a first waystone.** Look in villages and in the biomes above, or craft one (see the recipes). The quest chapter *The Marked Road* gives you a Warp Stone when you craft your first Waystone.
2. **Activate it.** Right-click it. The chat says "Activated Waystone: name". It now sits on your list.
3. **Place your own.** A crafted waystone sits two blocks tall, so leave room above it. The edit screen opens when you place it, so you can name it and set who sees it.
4. **Name it for what is there.** Names help when your list grows. The personal settings screen lets you add an alias and a favourite star.
5. **Travel.** Hold right-click with a Warp Stone or a Warp Scroll, or right-click any activated waystone, and pick a destination. Stay near the waystone and keep holding the item until the trip starts, or you get "You moved too far away" or "You stopped holding the item".
6. **Link far-off bases without the menu.** Craft two Warp Plates and a Dormant Shard, attune the first plate, carry the Attuned Shard to the second plate, and each plate now leads to the other.

### Make a shared network with sharestones {#make-a-shared-network-with-sharestones}

1. Pick a colour. Craft one Sharestone of that colour per place you want connected: stone bricks x3, a dye each side of a Warp Stone, obsidian x3.
2. Place one at home and one at each base or outpost, all of the same colour.
3. Right-click a sharestone to open its list. It shows only the other sharestones of that colour ("There are no matching Sharestones to teleport to" if you have none yet).
4. Anyone can use them, so a whole group shares the network. Each trip is paid in experience points like any other waystone trip.
5. To make a normal waystone appear on the list of a sharestone colour, open its edit screen and set the visibility to "Visible to matching Sharestones" (or to one named colour). This works only for waystones you may edit.
6. Use different colours for different groups, for example one for the family base and one for a shared mine.

### Travel between dimensions {#travel-between-dimensions}

1. Reach the other dimension the normal way first (a portal, see [Dimensions](wiki:dimensions)). A waystone cannot take you somewhere you have no waystone.
2. Place a waystone there, right-click it to activate it, and stay safe. Only the Overworld, Nether and End have wild waystones.
3. Collect experience. A trip through a Warp Stone, waystone or sharestone costs a flat 27 points, whatever the distance. Check the cost in the menu before you click.
4. Choose the destination in the other dimension from your list. Pets and leashed animals come along, but the Wither does not.
5. If you are short of experience, use a scroll: Warp, Bound, Return and Portal Scrolls and Warp Plates charge nothing, also between dimensions.

### Protect your waystone {#protect-your-waystone}

1. **Keep ownership.** Only you can edit a waystone you placed, so nobody else can rename it or change who sees it.
2. **Claim the land.** Inside a claim, other players cannot break or use blocks, and the claim config has no waystone exception, so the waystone is covered too. See [Claims and parties](wiki:multiplayer#claims-and-parties).
3. **Mind the break rule.** The pack has no waystone-only break protection (the Unbreakables mod is missing), so a waystone outside a claim can be broken by anyone who reaches it.
4. **Use Silk Touch to move it.** A Silk Touch pickaxe keeps the waystone's data. Without it you get a plain waystone item back.
5. **Use a sharestone for the group.** Do not make a waystone global: that needs an operator.

## Tips {#tips}

- Keep a stack of Warp Scrolls. They cost no experience and are the cheapest way home when you are low.
- Set a waystone at every base and every portal. The Return Scroll takes you to the nearest one.
- Plan the 27 points before a dimension trip, and keep scrolls for the way back.
- Put a Portstone at a place you want to leave from but never arrive at.
- The Epitaph makes trips to your death place free: carry one on risky trips. See [Difficulty, Death & Graves](wiki:difficulty-scaling) for graves.
- The quest chapter *The Marked Road* in the [Quest Book](wiki:quest-book) walks you through your first lamps and waystones, and its loot crates add Warp Scrolls.

## See also {#see-also}

- [Exploration & Travel](wiki:exploration-and-travel) - maps, compasses and the rest of the travel tools
- [Dimensions](wiki:dimensions) - how to reach each realm for the first trip
- [Commands](wiki:commands) - the teleport commands players can use
- [Difficulty, Death & Graves](wiki:difficulty-scaling) - what happens when you die
- [Play with Friends](wiki:multiplayer#claims-and-parties) - claims and parties
