---
title: Weapons & Fighting
slug: weapons
section: Guides
summary: How melee works: Better Combat swings, combos and dual wielding, every Simply Swords weapon type, the Runic Forge, unique weapons and the pity counter.
---
Fighting in Nytheria is a swing system with a large weapon catalogue on top. This page is part of [Combat & Gear](wiki:combat-and-gear) and covers how swings, combos and dual wielding work, how Simply Swords weapons are crafted, upgraded and found, and which settings the pack changes.

## Overview {#overview}

[Better Combat \[Fabric & Forge\]](wiki:mods/better-combat-fabric-forge) replaces the single vanilla hit with an animated swing for each weapon type, and [Simply Swords \[Fabric & Forge\]](wiki:mods/simply-swords-fabric-forge) supplies most of the weapons. The pack does not change any weapon recipe, so crafting and smithing are exactly what the mods define.

Three small mods tune the feel. [Cut Through](wiki:mods/cut-through) lets a swing pass through grass and other transparent blocks to reach a mob, [Skeleton AI Fix](wiki:mods/skeleton-ai-fix) makes skeletons strafe less and shoot faster when you are close, and the [MmmMmmMmmMmm (Target Dummy)](wiki:mods/mmmmmmmmmmmm-target-dummy) shows your hit damage and damage per second, which helps when you compare weapons.

## Better Combat: swings and combos {#better-combat-swings-and-combos}

Better Combat gives every weapon an animated swing that hits all targets in an arc. Swings chain into combos, and a combo resets when you stop attacking for three times the weapon's cooldown. Attacks start fast, because the upswing multiplier is 0 and a hit lands on the click, and fast attacks apply reduced knockback. Nearly all of these server settings are Better Combat's own defaults. Nytheria changes who a swing may hit (see below).

| Setting | Value | What it means for you |
|---|---|---|
| Movement while attacking | x0.5 | You move at half speed during a swing, smoothly, and not while mounted |
| Vanilla sweeping | Off | The vanilla sweep attack is disabled |
| Reworked sweeping | On | Each extra target a swing hits weakens it; the floor is reached at 4 extra targets |
| Maximum sweeping penalty | -50 % damage | The lowest damage a sweeping swing can drop to |
| Combo reset | 3.0 x cooldown | Idle this long and the combo starts over |
| Attacking through walls | Off | A swing does not hit what is behind a wall |

Sweeping sound and particles play only for swords. A sword still cleaves several mobs at once, but each extra target costs the swing some force.

### Who a wide swing can hurt {#who-a-wide-swing-can-hurt}

A swing in an arc could hit things you did not mean to hit, so Better Combat sorts every entity into one of three groups. Nytheria makes passive animals neutral, so a wide swing no longer hits your livestock unless you aim at one. Stock Better Combat treats them as hostile.

| Group | Hit by the arc? | Examples |
|---|---|---|
| Hostile | Yes, anything in the arc | All hostile mobs, everything undead, every entity that is not listed elsewhere |
| Neutral | Only if you aim at it | Players, villagers, iron golems, wandering traders, both Goblin Traders, snow golems, copper and tuff golems, clay golems, passive animals, your own pets and teammates |
| Friendly | Never | Allay |

### Client defaults {#client-defaults}

The pack leaves the mod's client defaults on: hold the attack button to keep swinging, mine with weapons, swing through grass (not through Farmer's Delight blocks), attack instead of mining when enemies are close, a red crosshair highlight, weapon trails, and attack range in tooltips. Arms in first person are off. The pack binds no Better Combat keys, so Feint and "Toggle Mine with Weapons" have no default key.

## Dual wielding {#dual-wielding}

You can hold a one-handed weapon in each hand. Dual wielding raises your attack speed by 20 % (x1.2), and both hands deal full damage. Whether a weapon can be dual-wielded is data-driven, and a two-handed weapon leaves the off-hand empty.

| Hands | Better Combat types | Simply Swords types |
|---|---|---|
| One-handed (can be dual-wielded) | sword, axe, claw, coral blade, cutlass, fist, mace, pickaxe, rapier, sickle, wand, dagger, lance, trident | chakram, cutlass, longsword, rapier, sai, spear, warglaive |
| Two-handed | anchor, battlestaff, claymore, double axe, heavy axe, glaive, halberd, hammer, katana, scythe, soul knife, staff, spear, twin blade, two-handed bows and crossbows | claymore, glaive, greataxe, greathammer, halberd, katana, twinblade |

The Simply Swords scythe has no attribute file of its own and falls back to the Better Combat scythe, which is two-handed. Items from other mods that lack an attribute file get a preset from their item name (for example anything called claymore, dagger or rapier), so most modded weapons swing correctly without extra setup.

## Simply Swords {#simply-swords}

Simply Swords adds 75 standard weapons and, in this pack, 57 unique weapons (the mod's 58th, Dreadtide, needs another mod that Nytheria does not ship). The standard weapons come in 15 types and five materials: iron, gold, diamond, netherite and runic. The 15 types are chakram, claymore, cutlass, glaive, greataxe, greathammer, halberd, katana, longsword, rapier, sai, scythe, spear, twinblade and warglaive.

### Stats {#stats}

The pack keeps the mod's default weapon stats. The type decides the base damage and speed, so a heavy type hits harder and swings slower. The damage of a weapon is 1 (your own hands), plus 3, plus the type modifier, plus a bonus of the material: iron 2, gold 0, diamond 3, netherite 4, runic 5. Attack speed is 4.0 plus the speed modifier, the same for every material. The damage columns are the tooltip values without enchantments.

| Type | Type damage modifier | Speed modifier | Attack speed | Iron | Gold | Diamond | Netherite | Runic |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Chakram | -1.0 | -3.0 | 1.0 | 5 | 3 | 6 | 7 | 8 |
| Claymore | +2.0 | -2.8 | 1.2 | 8 | 6 | 9 | 10 | 11 |
| Cutlass | 0 | -2.0 | 2.0 | 6 | 4 | 7 | 8 | 9 |
| Glaive | 0 | -2.6 | 1.4 | 6 | 4 | 7 | 8 | 9 |
| Greataxe | +3.0 | -3.1 | 0.9 | 9 | 7 | 10 | 11 | 12 |
| Greathammer | +4.0 | -3.2 | 0.8 | 10 | 8 | 11 | 12 | 13 |
| Halberd | +3.0 | -2.8 | 1.2 | 9 | 7 | 10 | 11 | 12 |
| Katana | 0 | -2.0 | 2.0 | 6 | 4 | 7 | 8 | 9 |
| Longsword | 0 | -2.4 | 1.6 | 6 | 4 | 7 | 8 | 9 |
| Rapier | -1.0 | -1.8 | 2.2 | 5 | 3 | 6 | 7 | 8 |
| Sai | -3.0 | -1.5 | 2.5 | 3 | 1 | 4 | 5 | 6 |
| Scythe | +1.0 | -2.7 | 1.3 | 7 | 5 | 8 | 9 | 10 |
| Spear | 0 | -2.7 | 1.3 | 6 | 4 | 7 | 8 | 9 |
| Twinblade | 0 | -2.0 | 2.0 | 6 | 4 | 7 | 8 | 9 |
| Warglaive | 0 | -2.2 | 1.8 | 6 | 4 | 7 | 8 | 9 |

Runic and unique weapons have their own materials: runic weapons have 2,031 durability and enchantability 25, unique weapons 3,270 and 30. Iron, gold, diamond and netherite weapons are repaired with iron ingots, gold ingots, diamonds and netherite ingots. Runic weapons are repaired with netherite ingots, and unique weapons with Runic Tablets.

### Crafting and upgrading {#crafting-and-upgrading}

- **Iron, gold and diamond:** crafted at a crafting table.
- **Netherite:** smithing. Combine the diamond version, a netherite ingot and a netherite upgrade template.
- **Runic:** smithing. Put a netherite weapon in the base slot, a Diamond in the addition slot and a Runic Tablet in the template slot. The result is an unidentified runic weapon; click it to reveal its power.
- **Reroll:** use the same recipe with the runic weapon as the base to roll a new power.
- **Repair:** runic weapons are repaired with netherite ingots. They always run at full strength, and some powers can roll the "Greater" prefix.

You can also craft a Sword on a Stick from an iron longsword, string and a stick.

### Unique weapons {#unique-weapons}

Unique weapons cannot be crafted. The mod places them in chests as loot, and 40 of the 57 are lootable. The other 17 are progression forms or special pickups, such as the Waking and Awakened Lichblade, the Ionbound Stormscale, the Righteous and Tainted Relic, Sunfire, Harbinger and Enigma.

The loot settings are the mod's defaults. The scale is a percent, so 0.1 means 0.1 % per chest:

| Loot | Chance value |
|---|---:|
| Standard weapons (iron, gold) | 0.1 |
| Rare weapons (diamond) | 0.4 |
| Runic Tablets | 0.7 |
| Unique weapons | 0.05 |

A pity counter makes sure you do not go empty-handed forever. Each player has their own counter, and it advances once for each area of 2x2 chunks in which you open chests. From the 26th counted chest the unique chance climbs by 0.2 percentage points per chest, and the 75th counted chest always holds a unique weapon. A Runic Tablet is guaranteed by the 60th counted chest. Chests in ruined portals and villages roll nothing and count for nothing.

Where the loot comes from is also tuned. The Ender Dragon's own loot table has a 5 % chance to drop a unique weapon, while ruined portal chests and all 16 village chest tables are set to 0.0, so those chests never hold Simply Swords loot. Runic weapons are never loot: you smith them.

### Awakening and the Runic Forge {#awakening-and-the-runic-forge}

A unique weapon found as loot starts at Awakening level 0. At the **Runic Forge** you feed it Runic Tablets to raise it up to level 8. By default it starts with 50 % of its full damage and 75 % of its full attack speed, and its unique ability stays sealed until level 4. Gem effectiveness also grows with the level. Hold [[Alt]] over a tooltip for details. The Lichblade and Dormant Relic families have their own persistent forms.

Craft the Runic Forge in this pattern: top row gold ingot, obsidian, gold ingot; middle row amethyst shard, smithing table, amethyst shard; bottom row gold ingot, Runic Tablet, gold ingot. Place a weapon in the top centre slot and the forge shows its tablets and gems in editor slots: eight for tablets, one for a Runefused gem and one for a Netherfused gem.

:::tip Use the recipe, not the in-game picture
The in-jar guide draws a different Runic Forge layout. The game uses the recipe above, so follow it.
:::

### Gems {#gems}

Smelting a unique weapon (1,000 ticks, 50 seconds, 35 XP) or a gem (500 ticks, 25 seconds) in a furnace gives an **Empowered Remnant**. A smithing table turns it into a gem: Runic Tablet as template, Empowered Remnant as base, and Crying Obsidian for a **Runefused Gem** or a Netherite Ingot for a **Netherfused Gem**. Unique weapons have both socket types. A Contained Remnant is crafted from 3 Empowered Remnants, 4 iron ingots and 2 glass, and changes form every 15 minutes while you carry it.

### Abilities {#abilities}

Unique weapons and gems have active abilities. They never target passive mobs, armor stands or villagers, and vanilla teams and Open Parties and Claims parties protect their members from your abilities. Enchantments such as Sharpness raise ability damage. Mobs holding these weapons use the ability with a 50 % chance every 4 seconds (80 ticks), at half ability damage, and ability damage against players is halved as well.

The abilities use the "Use Mainhand Weapon Ability" and "Use Offhand Weapon Ability" controls. Both are unbound in the pack, and while unbound the ability fires on a normal right click.

## How it fits together {#how-it-fits-together}

A practical weapon path follows the recipes. Start with iron or diamond Simply Swords, move to netherite once you have a template, then take a netherite weapon to a Runic Tablet for a runic version. Unique weapons are a parallel branch that you find, not craft, and the Runic Forge makes them stronger the more tablets you feed it. For the armor that goes with them see [Armor & Accessories](wiki:armor-and-accessories); for the fights themselves see [Bosses](wiki:bosses).

:::note Check the dual-wield table in game
The hand lists above come from the weapon attribute files. A modded weapon with a custom attribute file can differ, so try dual wielding with the pair you plan to use.
:::

## See also {#see-also}

- [Combat & Gear](wiki:combat-and-gear) - the hub for this topic
- [Armor & Accessories](wiki:armor-and-accessories) - what to wear while you swing
- [Enchanting & Anvils](wiki:combat-and-gear#enchanting-and-anvils) - enchant and repair your weapons
- [Difficulty, Death & Graves](wiki:difficulty-scaling) - why monsters hit harder as you get stronger
- [Bosses](wiki:bosses) - what you are gearing up for
- [Controls](wiki:controls) - the full key list, including the H wheel
