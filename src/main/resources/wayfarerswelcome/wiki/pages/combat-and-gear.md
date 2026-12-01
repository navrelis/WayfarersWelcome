---
title: Combat & Gear
slug: combat-and-gear
section: Guides
summary: How fights and gear fit together: Better Combat swings, Simply Swords, armor past netherite, accessories, and the rebuilt enchanting table and anvil.
---
Combat in Nytheria is built from animated Better Combat swings, a large weapon catalogue from Simply Swords, armor that goes well past netherite, a shared accessory system, rebuilt enchanting and anvils, and a difficulty that is personal to every player. This page explains how the parts fit together, covers enchanting and anvils in full, and sends you to the page that holds the rest of the detail.

## Overview {#overview}

The pack does not change a single gear recipe. The two CraftTweaker scripts only touch Kibe's Angel Ring (see [Exploration & Travel](wiki:exploration-and-travel)) and the two explorer compasses, the global data packs hold no gear recipes, and Item Obliterator removes only a chunk loader and a coin pouch. Everything you craft, smith or find in this area is what the mods themselves provide.

Fights work in three layers:

- **Swings.** [Better Combat \[Fabric & Forge\]](wiki:mods/better-combat-fabric-forge) replaces the single vanilla hit with an animated swing per weapon type. Swings hit every target in an arc, chain into combos and can be done with two weapons at once. The details are on [Weapons & Fighting](wiki:weapons).
- **Gear.** Armor and accessories decide how much a hit hurts. [Armor & Accessories](wiki:armor-and-accessories) covers the armor sets, the 14 accessory slots and the 64 find-only artifacts.
- **Enchantments.** The enchanting table and the anvil are both replaced. [Enchanting & Anvils](wiki:combat-and-gear#enchanting-and-anvils) below explains the new rules, the enchantment tools and the books that stack to 16.

A fourth layer sits on top: **how hard the monsters hit you depends on you**. The Nytheria mod [Player Difficulty](wiki:mods/player-difficulty) gives every player a multiplier between 1.00x and 2.50x. See [Difficulty, Death & Graves](wiki:difficulty-scaling). [AttributeFix](wiki:mods/attributefix) also lifts the vanilla attribute caps, so armor is no longer capped at 30.

## Key rules at a glance {#key-rules-at-a-glance}

| Rule | Value | Details |
|---|---|---|
| Movement while attacking | x0.5 | [Weapons & Fighting](wiki:weapons) |
| Dual-wield attack speed | x1.2 | [Weapons & Fighting](wiki:weapons) |
| Simply Swords weapons | 75 standard, 57 unique (40 lootable) | [Weapons & Fighting](wiki:weapons) |
| Accessory slots | 14 | [Armor & Accessories](wiki:armor-and-accessories) |
| Find-only artifacts | 64 | [Armor & Accessories](wiki:armor-and-accessories) |
| Armor Damage Limit | 0.2 (a hit cannot remove more than 20 % of a piece's maximum durability) | [Difficulty, Death & Graves](wiki:difficulty-scaling) |
| Anvil break chance | 5 %, with no "Too Expensive" | [Anvil settings](wiki:combat-and-gear#anvil-easy-anvils) |
| Enchanted book stack size | 16 | [Books and moving enchantments](wiki:combat-and-gear#books-and-moving-enchantments) |
| Player Difficulty cap | 2.50x | [Difficulty, Death & Graves](wiki:difficulty-scaling) |
| Death penalty | Hunger x1.5 for 5 active minutes, -30 % damage | [Difficulty, Death & Graves](wiki:difficulty-scaling#the-death-penalty) |

## The mods behind it {#the-mods-behind-it}

The table is sorted by topic, not alphabetically.

| Mod | What it adds | In Nytheria |
|---|---|---|
| [Better Combat \[Fabric & Forge\]](wiki:mods/better-combat-fabric-forge) | Animated arc swings, combos, dual wielding | Vanilla sweeping is off; reworked sweeping is on |
| [Simply Swords \[Fabric & Forge\]](wiki:mods/simply-swords-fabric-forge) | 75 standard weapons in 15 types and 57 unique weapons | Unique weapons are loot only; runic weapons are smithed |
| [Artifacts Remastered](wiki:mods/artifacts-remastered) | 64 find-only accessories | Made for Nytheria; none is craftable |
| [Immersive Armors](wiki:mods/immersive-armors) | Ten armor sets with special effects | 40 items |
| [Advanced Netherite (Fabric)](wiki:mods/advanced-netherite-fabric) | Four tiers above netherite | 40 items plus 4 storage blocks |
| [DragonLoot](wiki:mods/dragonloot) | Dragon Scale gear and the Dragon Anvil | Scales drop from the Ender Dragon |
| [Armor Damage Limit](wiki:mods/armor-damage-limit) | Caps the durability one hit can remove | 20 % of a piece's maximum |
| [Accessories](wiki:mods/accessories) | Shared accessory slots | 12 slot types, 14 slots |
| [Easy Magic](wiki:mods/easy-magic) | Replaces the enchanting table | Items stay in the table; XP-point rerolls; hovering an offer lists everything it gives |
| [Easy Anvils](wiki:mods/easy-anvils) | Replaces the anvil | No "Too Expensive"; 5 % break chance |
| [Obscura's Anvil Disenchanting](wiki:mods/obscura-s-anvil-disenchanting) | Moves enchantments onto a book | Made for Nytheria |
| [Enchanter's Toolkit](wiki:mods/enchanter-s-toolkit) | Stackable books, item groups, no level cap, toggles, tooltip descriptions | Made for Nytheria; one jar with five features, all on |
| [Player Difficulty](wiki:mods/player-difficulty) | A difficulty multiplier per player | Made for Nytheria; cap 2.50x |

The remaining combat helpers are small: [playerAnimator](wiki:mods/playeranimator) plays the swing animations, [Polymorph](wiki:mods/polymorph) lets you choose a result when several recipes match, [Skeleton AI Fix](wiki:mods/skeleton-ai-fix) makes skeletons strafe less and shoot faster up close, and [Thief](wiki:mods/thief) gives stealing from villages consequences. [Mining Speed Tooltips](wiki:mods/mining-speed-tooltips) and [Durability Tooltip](wiki:mods/durability-tooltip) put numbers into tool tooltips.

## The gear route {#the-gear-route}

There is no fixed order, but the mods form a natural ladder. Treat this as a suggestion built from how the recipes connect.

1. **Iron, gold, diamond.** Simply Swords weapons of these materials are crafted at a crafting table. Diamond weapons also have a higher chance in loot chests.
2. **Netherite.** Netherite Simply Swords weapons are smithing upgrades of the diamond version, using a netherite ingot and a netherite upgrade template.
3. **Runic.** A netherite weapon plus a diamond plus a Runic Tablet gives an unidentified runic weapon. Click it to reveal its power.
4. **Advanced Netherite.** Netherite Ingot plus 4 iron ingots makes the first of four new tiers (iron, gold, emerald, diamond). Each tier upgrades the previous one.
5. **Dragon gear.** After the Ender Dragon, Dragon Scales upgrade netherite items into dragon armor, tools and a sword, and turn an anvil into the Dragon Anvil.
6. **Side branches.** Immersive Armors sets, Gilded Netherite, and the gear of the Aether, the Twilight Forest and other dimensions.

Unique Simply Swords weapons cannot be crafted at all. They turn up in chests, with a pity counter per player that makes sure you eventually find one. See [Weapons & Fighting](wiki:weapons).

:::tip Pick the branch that fits the fight
Each Advanced Netherite tier pacifies a different mob: phantoms (iron and diamond), piglins (gold and diamond) or endermen (emerald and diamond). You do not need the top tier for the mob you actually fight.
:::

## Where gear comes from {#where-gear-comes-from}

Gear reaches you in four ways, and each page of this topic covers one of them in detail.

- **Crafting and smithing.** Iron, gold and diamond Simply Swords weapons, Immersive Armors sets and the Advanced Netherite chain are all made at a crafting table or smithing table.
- **Chest loot.** Unique Simply Swords weapons and runic loot come from structure chests, and a pity counter guarantees them eventually. The 64 artifacts come from structure chests, underground campsites, archaeology, mimics and rare mob drops.
- **Boss drops.** The Ender Dragon drops Dragon Scales, and it can also drop a unique weapon.
- **Quest rewards.** Reward caches roll netherite items, gems and accessories, and a few chapters ask for finished sets.

## Gear from other dimensions {#gear-from-other-dimensions}

Several dimension and structure mods bring a full gear line of their own. The list below names the sets so you know where to look. Counts are approximate and were read from the mods' language files.

- [The Aether](wiki:mods/the-aether): gravitite, neptune, obsidian, phoenix, valkyrie and zanite armor, skyroot, holystone, zanite and gravitite tools, and swords such as the flaming, holy and lightning sword. Gloves, pendants and rings use the Aether's own accessory menu.
- [The Twilight Forest](wiki:mods/the-twilight-forest): ironwood, steeleaf, knightmetal, fiery, arctic and yeti sets, plus partial naga and phantom pieces.
- [Deeper and Darker](wiki:mods/deeper-and-darker): warden and resonarium armor.
- [Eternal Starlight](wiki:mods/eternal-starlight): deepsilver, glacite, starlit diamond, thermal springstone and unrealium armor.
- [BetterEnd: Remastered](wiki:mods/betterend-remastered): aeternium, crystalite, terminite and thallasium armor. [BetterNether: Remastered](wiki:mods/betternether-remastered): cincinnasite, Fireruby and nether ruby gear.
- [Galosphere](wiki:mods/galosphere) (sterling), [Clutter](wiki:mods/clutter) (silver) and [\[Let's Do\] Meadow](wiki:mods/let-s-do-meadow) (fur) add one set each.
- [L_Ender's Cataclysm](wiki:mods/l-ender-s-cataclysm): ignitium and cursium sets, bone reptile and sturdy pieces, and weapons such as the Meat Shredder, Laser Gatling and Cursed Bow. Cataclysm is a NeoForge mod that runs in Nytheria through [Nytheria Compat](wiki:mods/nytheria-compat).

The weapon and armor pages do not repeat these sets. For the realms that hold them, see [Dimensions](wiki:dimensions).

## Enchanting & Anvils {#enchanting-and-anvils}

Both the enchanting table and the anvil are replaced in Nytheria, and several smaller mods change what enchantments can do.

Two Fuzs mods rebuild the basics. [Easy Magic](wiki:mods/easy-magic) replaces the enchanting table: the vanilla table is disabled, and tables that generate in the world are converted. Your item stays in the table, hovering an offer lists every enchantment it will give you instead of a single clue, and you can reroll the offers for experience points instead of a new item. [Easy Anvils](wiki:mods/easy-anvils) replaces the anvil: there is no "Too Expensive" limit, renames are free, and the penalty that grows with every repair is capped. Vanilla tables and anvils in already generated areas stop working, so break them and place the new ones. Newly generated ones are converted.

Two mods made for Nytheria sit around them. [Obscura's Anvil Disenchanting](wiki:mods/obscura-s-anvil-disenchanting) moves enchantments from an item onto a book, and [Enchanter's Toolkit](wiki:mods/enchanter-s-toolkit) lets identical books stack to 16.

Smaller helpers fill in the gaps:

- [Enchanter's Toolkit](wiki:mods/enchanter-s-toolkit) is one mod with five features, and the pack has all five on. It stacks identical enchanted books (16), puts every enchantment into an item group so that any two different enchantments can sit on one item, removes the level cap, lets you switch single enchantments off and on, and adds a short description to every enchantment tooltip. It replaces the old Stackable Enchanted Books, Merge Enchantments, Toggle Enchantments and Enchantment Descriptions mods.
- [EMI Remastered](wiki:mods/emi-remastered) adds EMI pages that show where to get an enchantment, what it applies to and what it excludes. The Toolkit adds a "Fits On" page to EMI.
- [Random Enchant Fix](wiki:mods/random-enchant-fix) fixes loot tables that apply enchantments they should not.

### Enchanting table (Easy Magic) {#enchanting-table-easy-magic}

| Setting | Value | What it means for you |
|---|---|---|
| Maximum enchanting power | 15 | The highest power the table uses |
| Rerolls | On | You can reroll the offered enchantments |
| Reroll cost | 5 XP points and 1 lapis | Rerolling takes experience points, not levels |
| Enchantment hint | All | Hovering an offer lists every enchantment it will give, not a single clue |
| Bookshelves | Lenient | Torches and carpet between shelf and table do not block them |
| Chiseled bookshelves | Count only when facing the table | A chiseled shelf must face the table to give power |

### Anvil (Easy Anvils) {#anvil-easy-anvils}

| Setting | Value | What it means for you |
|---|---|---|
| "Too Expensive" limit | None | No combination is refused for cost |
| Renaming | Free for all items | Naming never costs levels |
| Book costs | Halved | Applying enchantments from books costs half |
| Rename and repair costs | Fixed | The cost does not climb with each use |
| Prior-work penalty | Limited, maximum increase 4 | The penalty that grows with each repair is capped |
| Books and penalties | Penalty-free for two books | Combining two enchanted books adds no prior-work penalty. Applying a book to an item still adds the (limited) penalty |
| Anvil break chance | 5 % per use | Vanilla is 12 % |
| Repair with matching material | 25 % durability per unit, cost 1 | Use the item's own material |
| Combine two items of the same kind | 12 % durability bonus, cost 2 more levels when the first item is not fully repaired | Combine two damaged pieces of the same item |

Renames and repairs also carry no prior-work penalty, and risk-free anvil renaming is on. Name tags can be edited without an anvil, a name tag has a crafting recipe, formatting codes work in names, and name tags do not drop from mobs.

### Books and moving enchantments {#books-and-moving-enchantments}

| Setting | Value | What it means for you |
|---|---|---|
| Disenchanting | Item plus book in an anvil | Enchantments move onto the book and the item comes back |
| Disenchanting cost | Factor 1.0, no fixed cost | The experience cost is not scaled or flattened |
| Stackable book size | 16 | Identical books stack to 16 |
| Toggle curses | Off | Curses stay on the item |

"Identical" means the same enchantments, levels, repair cost, name and components. The anvil and the grindstone take one book from a stack per operation. Servers must run the same stack size as every client.

### Enchant an item {#enchant-an-item}

1. Place the item in the Easy Magic table. It stays in the table while you choose.
2. Read the offers. Hover one to see every enchantment it will give, each with a short effect text from the Enchanter's Toolkit.
3. Pick an offer, or pay 5 XP points and 1 lapis to reroll until you like the list.
4. Build up bookshelves toward power 15. Chiseled bookshelves must face the table.

### Combine, repair and rename {#combine-repair-and-rename}

1. Put two items or an item and a book in an Easy Anvils anvil. Costs are halved for books, and the anvil can break 5 % of the time.
2. Repair with the item's own material (25 % per unit, 1 level per unit), or combine two of the same item (12 % bonus, 2 more levels if the first is not fully repaired).
3. Rename for free. Use a name tag if you prefer, since it can be edited without an anvil.

### Move enchantments onto a book {#move-enchantments-onto-a-book}

Put an enchanted item and a book into the anvil. The enchantments move onto the book and the item comes back. Identical books stack to 16, so a stack of them takes one slot.

### Item groups, levels and tooltips (Enchanter's Toolkit) {#enchanters-toolkit}

The full feature list is on [Enchanter's Toolkit](wiki:mod-enchanter-s-toolkit); moving enchantments onto books is on [Anvil Disenchanting](wiki:mod-obscura-s-anvil-disenchanting).

These settings come from the pack's `config/enchanters_toolkit.json`.

| Feature | Pack setting | What it means for you |
|---|---|---|
| Item groups | On | An enchantment goes on every item of its group, so Sharpness fits every sword, also modded ones. Any two different enchantments are compatible, for example Sharpness with Smite or Silk Touch with Fortune. The same enchantment cannot be on an item twice |
| Armor scope | Any piece | An armor enchantment such as Depth Strider can go on any armor piece. For each enchantment only the piece with the highest level counts |
| Enchanting table | Uses groups | The Easy Magic table offers group enchantments too |
| Level cap | On, up to 32,767 | Levels above 10 can be stored and shown, in Roman numerals up to 20 and as plain numbers beyond |
| Toggle | On, curses locked | Switch single enchantments on gear off and on. Curses cannot be toggled |
| Descriptions | On | Every enchantment tooltip lists its group and a short description |

The anvil still stops raising a level at the enchantment's own maximum, and the enchanting table works as in vanilla for levels.

#### Toggle an enchantment {#toggle-an-enchantment}

1. Hold [[H]]. It is the toggle wheel of the pack, so release on "Toggle Enchantments".
2. Pick one of your six equipment slots: head, chest, legs, feet, main hand or off hand.
3. Click an enchantment to switch it off or on. A disabled enchantment stays on the item and shows "(Disabled)" in the tooltip, but it does nothing.

Toggling is free and has no cooldown. Enchanted books cannot be toggled, and the server checks every request. Items in accessory slots are not covered fully: toggle the item first, then put it in the slot.

#### Read a tooltip {#read-a-tooltip}

- The descriptions are always shown in this pack. They do not wait for [[Shift]].
- In a menu, press [[H]] to change the enchantment view between full, compact and names only. The H wheel only opens in the world, so in a menu the key acts at once.
- Use [[Home]], [[End]], [[Page Up]] and [[Page Down]] to scroll a tall tooltip.
- An enchanted book also shows a "Fits on" line with the items its enchantments fit on.

## Helpers for fights {#helpers-for-fights}

A few small mods make fights easier to read and to plan:

- The [MmmMmmMmmMmm (Target Dummy)](wiki:mods/mmmmmmmmmmmm-target-dummy) shows how much damage a hit does and your damage per second. In the pack its boss mode uses 200 health. Give the dummy a banner to switch to boss mode.
- [Cut Through](wiki:mods/cut-through) lets a swing pass through grass and other transparent blocks to reach a mob.
- [Immersive Armor HUD](wiki:mods/immersive-armor-hud) shows armor durability next to the hotbar.
- [Max Health Fix](wiki:mods/max-health-fix) stops max health above 20 from resetting when you log in again.

The shared toggle key is [[H]]. The artifact toggles, Aether invisibility, the Twilight Forest red thread and Toggle Enchantments use it, and holding it opens the Polybind wheel. The Cataclysm armor abilities and the other Twilight Forest actions share the [[X]] wheel, and the AdventureZ dragon fire breath is on [[G]]. See [Armor & Accessories](wiki:armor-and-accessories) and [Controls](wiki:controls#combat-and-abilities).

## Tips {#tips}

- Keep spare lapis. A reroll costs 1 lapis and 5 XP points each time.
- Do not worry about "Too Expensive". It does not exist here, so a heavily worked item stays usable.
- Merge books with books first. Combining two enchanted books adds no prior-work penalty, and applying book enchantments costs half.
- Stack your books. Sixteen identical books take one slot, which keeps a shelf of storage small.
- Open the EMI page of an enchantment to see what it applies to and which ones it excludes.

## Pages in this topic {#pages-in-this-topic}

- [Weapons & Fighting](wiki:weapons) - Better Combat rules, Simply Swords weapons, runic forge and dual wielding
- [Armor & Accessories](wiki:armor-and-accessories) - armor sets, Advanced Netherite, dragon gear, artifacts and accessory slots
- [Difficulty, Death & Graves](wiki:difficulty-scaling) - the per-player multiplier, the death penalty, graves and the armor damage limit

## See also {#see-also}

- [Bosses](wiki:bosses) - what you are gearing up for
- [Caves, Ores & Mining](wiki:caves-and-ores) - tools outside the weapon system
- [Controls](wiki:controls) - the full key list including the H, X and K wheels
