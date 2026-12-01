---
title: Enchanter's Toolkit
slug: mod-enchanter-s-toolkit
section: Mods
summary: How Enchanter's Toolkit works in Nytheria. Stackable enchanted books, item groups that put Sharpness on every sword, levels up to 32767, toggling single enchantments with K, tooltips with descriptions and views on H, every setting with the pack's value.
---
[Enchanter's Toolkit](wiki:mods/enchanter-s-toolkit) is five small enchanting mods in one jar, written to work together. Identical enchanted books stack. An enchantment fits every item of its kind, including modded ones. Levels have no cap in practice. You can switch single enchantments of an item off and on. Tooltips group enchantments under headers and describe them. This page is the full guide. For the table and anvil of the pack, see [Enchanting & Anvils](wiki:combat-and-gear#enchanting-and-anvils).

:::note Version in the pack
Nytheria ships **Enchanter's Toolkit 1.1.0** for Minecraft 1.21.1 on Fabric, with its default settings. It is needed on the server and on every client. It is the pack's only mod for these jobs, because it replaces five older ones (see [What it replaced](wiki:mod-enchanter-s-toolkit#what-it-replaced)).
:::

## What it is and why Nytheria has it {#what-it-is-and-why-nytheria-has-it}

Nytheria has hundreds of weapons, tools and pieces of armor from many mods, and hundreds of enchantments. In vanilla, a Sharpness book fits swords but not a mod's spear, and Fortune and Silk Touch cannot share a pickaxe. Navrelis wanted the pack's gear to be enchantable in a way that matches how it plays. The tooltips also had to stay readable when one item carries ten enchantments.

Before the Toolkit, the pack used five separate mods for this (Stackable Enchanted Books, Merge Enchantments, No Enchantment Cap Level, Toggle Enchantments and Enchantment Descriptions). Their jobs overlapped and some of them fought over the same code, so Navrelis wrote one mod that does all five. It is an original implementation, not a fork. See [Credits](wiki:mod-enchanter-s-toolkit#credits).

## The short version {#the-short-version}

| Feature | What you get in Nytheria |
|---|---|
| Stackable books | Identical enchanted books stack to **16**. The anvil and the grindstone use one book at a time |
| Item groups | Sharpness, Smite, Looting and the like fit every sword. Any two different enchantments can share an item |
| No level cap | Levels from 1 to 32767. Levels 11 to 20 show as Roman numerals, higher ones as numbers |
| Toggle | Toggle Enchantments on the [[H]] wheel opens a screen to switch single enchantments off and on, for free |
| Descriptions | Headers per item group, a short description under each enchantment, three views on [[H]], scrolling tooltips |

## Stackable enchanted books {#stackable-enchanted-books}

Enchanted books are normally one per slot. In Nytheria they stack to 16.

- Books stack only when the game sees them as identical: same enchantments, same levels, same anvil work penalty, same name and same other data.
- Only enchanted books are affected. Plain books and everything else stack as before.
- A server and its clients must use the same stack size.

### At the anvil {#at-the-anvil}

| Where the stack is | What happens |
|---|---|
| Right slot | Exactly **one** book is used per operation, not the whole stack |
| Left slot, something in the right slot | The result is made from one book at the normal single-book cost. Taking it removes one book. A shift click takes one result |
| Left slot, right slot empty (renaming) | As in vanilla: the whole stack is renamed |

### At the grindstone {#at-the-grindstone}

A stack of identical books alone in the grindstone is ground one book per take. You get the experience of one book. The rest stay in the slot.

The Toolkit blocks a result from being calculated between taking one and the end of that click. That stops a shift click from handing out free extra results. It also works with [Easy Anvils](wiki:mods/easy-anvils) and [Puzzles Lib](wiki:mods/puzzles-lib).

## Item groups {#item-groups}

Vanilla ties each enchantment to a list of items and forbids many pairs. The Toolkit changes both rules.

**Where an enchantment can go.** An enchantment fits an item if it is one of its own supported items (the vanilla rule) or if the item belongs to the enchantment's group. The result is never stricter than vanilla.

| Group | Examples of its enchantments |
|---|---|
| Swords | Sharpness, Smite, Bane of Arthropods, Fire Aspect, Looting, Knockback |
| Mining Tools | Efficiency, Fortune, Silk Touch (pickaxes, axes, shovels, hoes, shears and other digging tools) |
| Armor | Protection, Thorns and the other armor enchantments |
| Durable Items | Unbreaking, Mending (anything with durability) |

All the groups: Swords, Axes, Pickaxes, Shovels, Hoes, Mining Tools, Bows, Crossbows, Tridents, Spears, Maces, Fishing Rods, Shears, Shields, Brushes, Elytra, Armor, Helmets, Chestplates, Leggings, Boots, Wearables and Durable Items.

An enchantment from another mod that is made for one narrow kind of item gets a group of its own that holds only its own items. It becomes compatible with other enchantments, but it does not spread to other kinds of item.

Group membership comes from item classes and item tags, so modded swords, spears and armor are usually found, whether the mod tags them or uses a normal sword class. Items without durability, such as many hats and cosmetic wearables, are kept out of the armor, elytra and wearable groups.

**Compatibility.** Any two different enchantments can be on one item, for example Sharpness with Smite, Silk Touch with Fortune, or Infinity with Mending. The same enchantment can never be on an item twice. Nytheria keeps no pair blocked.

**Enchanting table.** By default group items also count as primary items. The table, `enchant_with_levels` loot and mob or villager gear use the group rule. The pack's enchanting table is [Easy Magic](wiki:mods/easy-magic), which follows the group rules too. Villager enchanted books stay vanilla.

**Existing items.** The mod never removes or re-checks enchantments already on an item. Only new applications follow the new rules.

### Armor enchantments on any piece {#armor-enchantments-on-any-piece}

Depth Strider (boots), Respiration (helmet) or Swift Sneak (leggings) are tied to one slot in vanilla. Nytheria uses the setting `ANY_PIECE`, so they can go on any armor piece. For each wearer, one armor piece is the active source of that enchantment: the piece with the **highest level**. If levels are equal, the piece in the enchantment's own slot wins. So you can put Depth Strider on the helmet and keep Frost Walker and Soul Speed on the boots, and nothing becomes stronger than the best single piece in vanilla.

Limits: the attribute line of an item still names the original slot ("When on Feet") for a moved enchantment. Armor enchantments that depend on mod code stay tied to their own slot. Enchantments that already work in every slot (Protection, Thorns, Feather Falling) are unchanged. Accessories and Trinkets slots are not armor slots.

## No level cap {#no-level-cap}

- Levels from **1 to 32767** can be stored in items, saved in worlds, sent over the network and used in commands and data packs.
- Levels of 0 or below do not exist and are dropped. A level above 32767 from old data becomes 32767, and the item is kept.
- The enchantment's own maximum level is not changed. The anvil still stops raising a level at that maximum, but it never lowers a level that is already higher. The enchanting table and vanilla `/enchant` work as in vanilla.
- Levels 1 to 10 show as usual. Levels 11 to **20** are Roman numerals (XI to XX). Higher levels show as plain numbers, such as 21 or 255. A resource pack that defines `enchantment.level.<n>` overrides this.
- A level above the enchantment's own maximum is shown in **gold**. Curses are not marked.
- Safety guards are always on: the grindstone experience does not grow with levels above the enchantment's own maximum, and the number of projectiles from a Multishot-type enchantment is limited. Some effects grow with the level by design and are not limited, for example drop counts, knockback and Riptide strength.

### Setting an exact level {#setting-an-exact-level}

Operators can set a level with a command (permission level 2):

```
/etk setlevel <targets> <enchantment> <level>
```

`/enchanters_toolkit setlevel` is the same command. It sets the exact level on the main-hand item of each target, and level 0 removes the enchantment. It ignores groups, compatibility and the enchantment's own maximum. Only the config's `levelCap.maxLevel` applies. A plain book becomes an enchanted book, and an enchanted book that loses its last enchantment turns back into a plain book. See [Commands](wiki:commands).

## Toggle enchantments {#toggle-enchantments}

Sometimes an enchantment gets in the way. Silk Touch when you want ore, Frost Walker when you want to walk on lava, or Fortune on a pickaxe you use as a weapon. The Toolkit lets you switch single enchantments off without losing them.

### Toggle an enchantment {#toggle-an-enchantment}

1. Hold [[H]] and pick Toggle Enchantments. The key is rebindable under Controls in the category "Enchanter's Toolkit". See [the key note](wiki:mod-enchanter-s-toolkit#keys).
2. The screen shows your six equipment slots: head, chest, legs, feet, main hand, off hand.
3. Select the slot, then click an enchantment of that item to disable or enable it.
4. Close the screen with the same key or the inventory key.

### What the rules are {#what-the-rules-are}

- A disabled enchantment **stays on the item**. It still shows in the tooltip with a "(Disabled)" mark, and it still counts in the anvil, the grindstone and for compatibility. It has no gameplay effect: no damage, durability, drops, protection, attribute or movement effect.
- You can disable several enchantments of one item at once. Modded enchantments work like vanilla ones.
- **Curses cannot be toggled** in Nytheria. Enabling something is always allowed.
- Enchanted books cannot be toggled.
- Toggling is free and has no cooldown. The server allows up to 10 requests per second per player.
- The server checks every request (slot, item, enchantment and rules). A modified client cannot disable something the server forbids.
- When all enchantments of an item are enabled again, the item has no extra data and stacks with identical items again.
- The disabled list survives the anvil (for the left item), the smithing table and normal handling. The grindstone removes the entries of enchantments it removes. Repairing two items in the crafting grid creates a new item without the list.

:::warning Items in accessory slots
The toggle screen covers the six vanilla equipment slots only. [Trinkets](wiki:mods/trinkets-fabric) reads enchantments itself, so a disabled enchantment stays active on a trinket. With [Accessories](wiki:mods/accessories), Mending can still repair a toggled item. Toggle the item **before** you put it in such a slot.
:::

## Tooltips {#tooltips}

### Groups and descriptions {#groups-and-descriptions}

An enchanted tooltip lists enchantments under **one header per item group**, with a short description under each enchantment.

```
Swords:
 Sharpness V
  Increases melee damage.
 Smite III
  Increases damage to undead.
Durable Items:
 Unbreaking III
  Increases durability.
```

- Groups follow the order in which they first appear in the vanilla tooltip. Enchantments without a group go under a last header, "Other:".
- **Curses** are listed last, in their own red "Curses:" block.
- The mod ships its own description texts for the vanilla enchantments and for a set of enchantments from other mods. Resource packs can replace them. A level-specific text wins over the general one. If no text exists, the description line is left out.
- Header colour is dark aqua and description colour is dark grey. Lines wrap at 220 pixels.
- Descriptions are static text. They do not show numbers that a data pack changed.

### Fits on (books) {#fits-on-books}

An enchanted book shows a line "Fits on: A, B, C +N more" under each group header. It names up to three items that the group's enchantments fit on, Minecraft items first. If nothing fits, it reads "Fits on: nothing in this pack". It uses the same rule as the anvil, with the server's item groups.

### Three views on H {#three-views-on-h}

[[H]] ("Change Enchantment View") cycles the enchantment tooltip through three views. An action bar message names the view.

| View | What you see |
|---|---|
| Full | Headers, names and descriptions, plus the Fits on line on books |
| Names | Headers and names only |
| Compact | One line per group: the header and the enchantment names, separated by commas |

The key works in container screens only (inventory, chests, anvil, creative inventory and so on), not in the world, and not while a text field has focus. A full tooltip with six or more enchantments ends with a dark grey hint line, "Press H to change the enchantment view". The view is remembered in `config/enchanters_toolkit-client.json`.

### Tall tooltips scroll {#tall-tooltips-scroll}

A tooltip taller than the window used to lose its top lines. Now it scrolls, in container screens.

| Input | Effect |
|---|---|
| Mouse wheel | 30 GUI pixels per notch |
| Page Down, Page Up | Down and up by a page (80 % of the visible height) |
| Home, End | Jump to the top or bottom |

A dark strip with an arrow and the word "Scroll" marks the edge where more text follows. The wheel and the keys are taken only while a tall tooltip is showing, so [Mouse Tweaks](wiki:mods/mouse-tweaks) works as usual at other times. The scroll position resets when you hover another item.

### Marks on an enchantment {#marks-on-an-enchantment}

| Mark | Meaning |
|---|---|
| (Disabled) | You switched it off with Toggle Enchantments |
| (not meant for this item) | The item cannot normally take it, for example Luck of the Sea on a sword that was enchanted in creative mode or by a command. It says nothing about whether it does anything |
| (no effect on this item) | The mod can **prove** that the enchantment does nothing on this item. In a pack of this size it appears rarely or never, because other mods read enchantments themselves |

The "no effect" mark is only shown where it is provable. If you want to know why a mark is missing, operators can run `/etk audit noeffect`, which writes a report to the folder `enchanters_toolkit-audit` in the game directory.

### EMI pages {#emi-pages}

With [EMI Remastered](wiki:mods/emi-remastered), every enchantment gets an info page for its top-level book, with the group, the description and the number of items it fits. There is also a recipe category "Fits On": the input is the enchanted book and the outputs are the items it fits on, up to 45 per page.

## Keys {#keys}

| Key | Default | Action |
|---|---|---|
| Toggle Enchantments | [[H]] (wheel) | Opens the toggle screen |
| Change Enchantment View | [[H]] | In container screens: full, names, compact |
| Scroll Tooltip Down | [[Page Down]] | Scrolls a tall tooltip down by a page |
| Scroll Tooltip Up | [[Page Up]] | Scrolls it up |
| Scroll Tooltip to Top | [[Home]] | Jumps to the top |
| Scroll Tooltip to Bottom | [[End]] | Jumps to the bottom |

In Nytheria [[H]] is also used by other mods (the artifact toggles and more). Polybind turns a held key into a wheel, so pick Toggle Enchantments from it. In a container screen [[H]] changes the enchantment view at once, without a wheel. See [Controls](wiki:controls). If the server does not run the Toolkit, the toggle key shows "This server does not support toggling enchantments".

## Settings {#settings}

The file is `config/enchanters_toolkit.json`. It is read **once at startup**, so restart the game or server after you change it. Nytheria uses the mod's default for every value, and the file the pack carries does not list `groupedLayout`, `markNoEffect`, `markModdedNoEffect` or `markUnsupported`, so those also use their defaults.

| Key | Default | Nytheria | Meaning |
|---|---|---|---|
| `stacking.enabled` | `true` | `true` | Switch for stackable books |
| `stacking.maxStackSize` | `16` | `16` | Stack size, 1 to 64 |
| `itemGroups.enabled` | `true` | `true` | Switch for item groups |
| `itemGroups.armorScope` | `ANY_PIECE` | `ANY_PIECE` | Or `SAME_SLOT` for vanilla slots |
| `itemGroups.enchantingTableUsesGroups` | `true` | `true` | Group items count as primary items |
| `itemGroups.blockedPairs` | `[]` | `[]` | Pairs kept incompatible, such as `"minecraft:infinity=minecraft:mending"` |
| `itemGroups.enchantmentGroups` | `{}` | `{}` | Per-enchantment group override (a group id, `exact` or `vanilla`) |
| `itemGroups.groupItems` | `{}` | `{}` | Add or remove group members |
| `levelCap.enabled` | `true` | `true` | Switch for the display, anvil rule and command |
| `levelCap.maxLevel` | `32767` | `32767` | Highest level a new write can produce |
| `levelCap.romanNumeralsUpTo` | `20` | `20` | Roman numerals from 11 up to this level |
| `toggle.enabled` | `true` | `true` | Switch for toggling |
| `toggle.allowCurses` | `false` | `false` | Curses may be toggled |
| `toggle.blacklist` | `[]` | `[]` | Enchantments that can never be toggled |
| `toggle.maxTogglesPerSecond` | `10` | `10` | Server rate limit per player, 1 to 100 |
| `descriptions.enabled` | `true` | `true` | Switch for descriptions (client) |
| `descriptions.booksOnly` | `false` | `false` | Describe only enchanted books |
| `descriptions.requireShift` | `false` | `false` | Show descriptions only while Shift is held |
| `descriptions.showGroup` | `true` | `true` | Show the group headers |
| `descriptions.groupedLayout` | `true` | not in file, so `true` | Headers per group. `false` gives a `Group:` line under each enchantment |
| `descriptions.color` | `dark_gray` | `dark_gray` | Colour of the descriptions |
| `descriptions.groupColor` | `dark_aqua` | `dark_aqua` | Colour of the headers |
| `descriptions.wrapWidth` | `220` | `220` | Pixels, or 0 for no wrapping |
| `descriptions.indent` | one space | one space | Prefix of description lines |
| `descriptions.markNoEffect` | `true` | not in file, so `true` | The "no effect" mark |
| `descriptions.markModdedNoEffect` | `false` | not in file, so `false` | Allow it for other mods' enchantments |
| `descriptions.markUnsupported` | `true` | not in file, so `true` | The "not meant for this item" hint |

Data packs can add members to a group with the item tag `#enchanters_toolkit:groups/<id>`, remove them with `#enchanters_toolkit:exclude/<id>`, or remove an item from every group with `#enchanters_toolkit:exclude/all`. The mod ships none of these tags.

A file that is not valid JSON is copied to `enchanters_toolkit.json.broken-<date>-<time>` and the defaults are used. A wrong value uses the default for that key only.

## Server and client {#server-and-client}

- Install it on the server and on **every client**. It registers data component types, so Fabric requires matching mods on both sides.
- The server sends its settings and item groups to each client when you join and after `/reload`.
- `stacking.maxStackSize` must match on the server and the clients. If it differs, the client logs a warning and shows one chat message.
- The descriptions, views, scrolling, gold levels, curses block and Fits on line are client only. The "no effect" marks need the mod on the server too.

## What it replaced {#what-it-replaced}

The Toolkit declares these five mods as incompatible and the game refuses to start with them, so none of them is in the pack.

| Replaced mod | Author |
|---|---|
| Stackable Enchanted Books | The author of the Toolkit |
| Merge Enchantments | Dplayend |
| No Enchantment Cap Level | Dplayend |
| Toggle Enchantments | Dplayend |
| Enchantment Descriptions | Darkhax |

Old data is migrated. Items with the old `toggle:enchantments` data convert when they load. High levels stay, up to 32767. The stack size is imported from `config/stackable_enchanted_books.json` if the new config does not exist yet. The old toggle key was [[R]]. The Toolkit's own default is [[K]], and Nytheria puts it on the [[H]] wheel. The old config files `merge_enchantments_common.json`, `toggle_enchantments_common.json` and `stackable_enchanted_books.json` are still in the pack's config folder, but the Toolkit does not read them (except the one import), so changing them does nothing.

## How it works with other pack mods {#how-it-works-with-other-pack-mods}

| Mod | Note |
|---|---|
| [Easy Anvils](wiki:mods/easy-anvils) | Works together. For ordinary items Easy Anvils' cost model applies. For a stack of books in the left slot, the vanilla cost model is used, so vanilla's cost cap applies there |
| [Easy Magic](wiki:mods/easy-magic) | Follows the group rules. Its clue text shows the description. The group line is not shown in the table clue |
| [Puzzles Lib](wiki:mods/puzzles-lib) | Its `/enchant` follows the item group rules |
| [Obscura's Anvil Disenchanting](wiki:mods/obscura-s-anvil-disenchanting) | No clash. See [Anvil Disenchanting](wiki:mod-obscura-s-anvil-disenchanting) |
| [Simply Tooltips](wiki:mods/simply-tooltips) | Draws from the same tooltip lines. It can flatten the colours of the description and group lines, but the text stays |
| [EMI Remastered](wiki:mods/emi-remastered) | Adds the info pages and the "Fits On" category |
| [Random Enchant Fix](wiki:mods/random-enchant-fix) | Unrelated: it stops listed enchantments from being applied by loot |

## Uninstalling: back up first {#uninstalling-back-up-first}

:::warning Back up your world
Levels above 255 are not valid in vanilla. Without the Toolkit, an item with such a level fails to load and may be lost. The component `enchanters_toolkit:disabled_enchantments` is also unknown without it. Enable all enchantments again before removing the mod. There is no command that strips these values.
:::

## FAQ {#faq}

**Which key opens the toggle screen?** Toggle Enchantments on the [[H]] wheel in Nytheria. The old Toggle Enchantments mod used [[R]], and the Toolkit replaced it. Hold H and pick the Toolkit entry.

**Can I put two conflicting enchantments on one item, like Fortune and Silk Touch?** Yes. Any two different enchantments can share an item. Use the toggle screen to switch one off when it is in the way.

**Does a disabled enchantment still count?** It still counts in the anvil, the grindstone and for compatibility. It just does nothing until you enable it again.

**Why did my book stack shrink by one at the anvil?** The anvil takes one book per operation from a stack. That is the intended behaviour. Renaming is the one exception: it renames the whole stack.

**Can I toggle curses?** No, not in Nytheria. Operators could allow it with `toggle.allowCurses`, but the pack leaves it off.

**What are the enchantment levels above V?** Levels 11 to 20 use Roman numerals and bigger ones use numbers. Levels over an enchantment's own maximum are gold.

**Do descriptions work on a server without the mod?** Yes, on your client. The group rules then use the client's own data for display only, and the toggle key says that the server does not support it.

## Credits {#credits}

Navrelis wrote Enchanter's Toolkit, under the MIT licence. It is inspired by these mods: **Toggle Enchantments**, **Merge Enchantments** and **No Enchantment Cap Level** by Dplayend, **Enchantment Descriptions** by Darkhax, and **Stackable Enchanted Books** by the Toolkit's own author. The ideas were re-implemented from descriptions of how those mods behave. No code was copied, and all code and description texts are original. The mod is not affiliated with the authors of the other mods. Also see [Credits](wiki:credits).

## See also {#see-also}

- [Enchanting & Anvils](wiki:combat-and-gear#enchanting-and-anvils) - the table and anvil of the pack
- [Anvil Disenchanting](wiki:mod-obscura-s-anvil-disenchanting) - moving enchantments onto a book
- [Controls](wiki:controls) - the shared keys K and H
- [Made for Nytheria](wiki:made-for-nytheria) - every mod Navrelis made for the pack
