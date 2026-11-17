---
title: Anvil Disenchanting
slug: mod-obscura-s-anvil-disenchanting
section: Mods
summary: How Obscura's Anvil Disenchanting works in Nytheria. Move every enchantment from an item onto a book at the anvil, get the item back clean, the exact level cost with examples, merging into a book you already have, and the three settings.
---
[Obscura's Anvil Disenchanting](wiki:mods/obscura-s-anvil-disenchanting) lets the anvil take the enchantments off an item and put them on a book. You keep the item, which comes back without enchantments, and you get an enchanted book you can use on something else. There are no new items and no new blocks: it only teaches the anvil two new tricks. This page is the full guide. The short version of enchanting in Nytheria is in [Enchanting & Anvils](wiki:combat-and-gear#enchanting-and-anvils).

:::note Version in the pack
Nytheria ships **Obscura's Anvil Disenchanting 1.0.0** for Minecraft 1.21.1 on Fabric, with all three settings at their defaults. Its mod id is `anvildisenchanting` and the in-game name is "Anvil Disenchanting". It runs on both server and client.
:::

## What it is and why Nytheria has it {#what-it-is-and-why-nytheria-has-it}

In vanilla you cannot get an enchantment back once it is on an item. Nytheria is full of gear that you swap out as you go from boss to boss, and the pack has many enchantments. Losing a good Mending, Unbreaking or a rare modded enchantment every time you upgrade a tool would feel bad. This mod lets you save it.

It sits beside the pack's anvil mod, [Easy Anvils](wiki:mods/easy-anvils), and the book handling of [Enchanter's Toolkit](wiki:mods/enchanter-s-toolkit). The three have not been tested together in game for this guide. Navrelis made it for Nytheria, and its CurseForge listing is named "Obscura's Anvil Disenchanting".

## The short version {#the-short-version}

- Put an enchanted item in the anvil with **exactly one plain book**.
- The result is an **enchanted book with every enchantment** of the item.
- When you take the book, the item comes back to your inventory **without enchantments** (curses too).
- The cost is in experience levels. A typical good tool costs about 10 levels.
- You can also merge the enchantments of an item **into a book you already have**.

## What you can do at the anvil {#what-you-can-do-at-the-anvil}

There are two moves, and both need the book to be a single book in its slot.

| What you want | Left slot | Right slot | Result |
|---|---|---|---|
| Move all enchantments onto a new book | Enchanted item | One plain book | An enchanted book with the item's enchantments |
| The same, slots swapped | One plain book | Enchanted item | The same enchanted book |
| Add an item's enchantments to a book you already have | One enchanted book | Enchanted item | One enchanted book with both sets combined |

The enchanted item in these moves cannot itself be an enchanted book. The plain book is the normal Book item, not an enchanted book.

:::tip Putting the book in the right slot
The game's own anvil already puts an enchanted book **on** an item when the item is in the left slot and the book in the right slot. The merge move above is the other way round: the enchanted book goes in the **left** slot and the item in the **right** slot. If you do it the vanilla way round, you apply the book to the item instead.
:::

### Move all enchantments onto a book {#move-all-enchantments-onto-a-book}

1. Craft a plain **Book**. The vanilla recipe is 3 Paper and 1 Leather, shapeless.
2. Open an anvil, such as an [Easy Anvils](wiki:mods/easy-anvils) anvil.
3. Put the enchanted item in one slot and **one** Book in the other slot. A stack of books does not work, so place just one.
4. The result slot shows an enchanted book. The cost in levels appears as usual.
5. Take the result. The book is made, the plain book is used up, and the item goes into your inventory without enchantments. If your inventory is full, it drops at your feet.

What comes back is a copy of your item with its enchantments removed. Its name, damage and other data stay as they were.

### Merge an item's enchantments into a book {#merge-an-items-enchantments-into-a-book}

1. Put a single enchanted book in the **left** slot.
2. Put the enchanted item in the **right** slot.
3. The result is a new enchanted book with the enchantments of both. Take it. The item comes back clean, as above.

For each enchantment, the combined level is worked out like this:

| On the item | On the book | Combined level |
|---|---|---|
| Level 3 | Not there | 3 |
| Not there | Level 2 | 2 |
| Level 3 | Level 2 | 3 (the higher one) |
| Level 4 | Level 4 | 5 (one more), but never above the enchantment's own maximum |

Every level is capped at the enchantment's own maximum in a merge. If something carries a level above that maximum, for example from the Toolkit's no-cap levels, the merge brings it down to the maximum. Moving onto a **plain** book copies the levels exactly as they are.

The merge does not check whether two enchantments agree with each other. It collects all of them on one book, because a book can hold anything. What you can then apply to an item follows the normal anvil and [Enchanter's Toolkit](wiki:mods/enchanter-s-toolkit) item group rules.

## What it costs {#what-it-costs}

The anvil shows the cost in **experience levels**. You pay it when you take the result, as with any anvil work.

**The formula.** For each enchantment on the result, count its level (capped at the enchantment's own maximum) times a weight, and add them all up. The weight comes from the enchantment's "anvil cost" in its definition:

> weight = the anvil cost divided by 2 (rounded down), but at least 1

| Weight | Enchantments of the base game (their maximum level) |
|---|---|
| **1** per level | Sharpness (5), Smite (5), Bane of Arthropods (5), Efficiency (5), Power (5), Density (5), Piercing (4), Protection (4), Feather Falling (4), Fire Protection (4), Projectile Protection (4), Knockback (2), Loyalty (3), Quick Charge (3), Unbreaking (3) |
| **2** per level | Mending (1), Aqua Affinity (1), Flame (1), Multishot (1), Fire Aspect (2), Frost Walker (2), Punch (2), Blast Protection (4), Breach (4), Impaling (5), Depth Strider (3), Fortune (3), Looting (3), Luck of the Sea (3), Lure (3), Respiration (3), Riptide (3), Sweeping Edge (3), Wind Burst (3) |
| **4** per level | Silk Touch (1), Infinity (1), Channeling (1), Binding Curse (1), Vanishing Curse (1), Soul Speed (3), Swift Sneak (3), Thorns (3) |

Enchantments from other mods use their own anvil cost, so they follow the same rule.

The sum is then multiplied by the **Experience Cost Factor** (1.0 in Nytheria) and rounded. A factor of 0 gives a flat cost of 1 level.

### Examples {#examples}

| Item or book | Working | Cost |
|---|---|---|
| Sword with Sharpness V, Unbreaking III, Mending | 1x5 + 1x3 + 2x1 = 5 + 3 + 2 | **10 levels** |
| Chestplate with Protection IV, Unbreaking III, Mending, Thorns III | 4 + 3 + 2 + 4x3 = 4 + 3 + 2 + 12 | **21 levels** |
| Pickaxe with Efficiency V, Fortune III, Unbreaking III, Mending | 5 + 2x3 + 3 + 2 = 5 + 6 + 3 + 2 | **16 levels** |
| Merge: item with Sharpness IV into a book with Sharpness IV | Level goes to V: 1x5 | **5 levels** |
| Merge: item with Mending into a book with Silk Touch | 2x1 + 4x1 | **6 levels** |

In a merge, the cost counts the **combined** book, not just the item. So moving a lot onto a book that already has a lot costs more than moving the item alone.

:::note About the "Too Expensive" limit
Nytheria's anvil mod removes the "Too Expensive" limit (see [Enchanting & Anvils](wiki:combat-and-gear#enchanting-and-anvils)). This mod sets its cost on its own, so whether that limit also lifts for these results has not been checked in game. Normal costs are far below 40 levels either way.
:::

## Settings {#settings}

The settings are in `config/anvildisenchanting-common.toml`. The pack uses the defaults for all three.

| Setting | What it does | Default | Range | Nytheria |
|---|---|---|---|---|
| `Fixed Experience Cost` | A flat level cost for every transfer. 1000 means it is off | `1000` | any whole number | `1000` (off) |
| `Should Return` | Whether the anvil gives you back the item you disenchanted. `0` blocks the return | `1` | any whole number | `1` |
| `Experience Cost Factor` | Multiplies the cost from the formula. Ignored when a fixed cost is set | `1.0` | 0.0 to 1000.0 | `1.0` |

How they combine:

- If **Fixed Experience Cost** is anything other than 1000, the cost is that number, but never below 1.
- Otherwise the cost is the formula times the factor, rounded. A factor of 0 gives a cost of 1.
- If **Should Return** is `0`, the item is **not** given back. It is used up with the book. Do not set this on a survival world unless that is what you want.
- If the fixed cost is exactly **0**, the cost is shown as 1 level, and the code pays 1 level back when you take the result, so the transfer is free. This refund only happens while **Should Return** is not `0`. This comes from reading the mod's code and has not been tried in game.

The mod uses the Forge Config API Port that is in the pack, which reads the file. Edit it while the game is closed. On a server, change the file on the server.

## Limits and good to know {#limits-and-good-to-know}

- The book must be a **single book** in its slot. A stack of two or more plain books, or a stack of enchanted books (they stack to 16 with [Enchanter's Toolkit](wiki:mods/enchanter-s-toolkit)), will not work. Take one out and place it alone.
- All enchantments of the item move at once. You cannot choose just one.
- **Curses move too**, and they come off the item.
- Other data of the item, such as its name, damage and repair history, stays on the returned item.
- Nothing happens if the item has no enchantments.

## FAQ {#faq}

**Does the item come back?** Yes. It is a copy of your item with its enchantments removed. It goes into your inventory when you take the book. With **Should Return** set to 0 it does not.

**Can I move only one enchantment?** No. Every enchantment of the item goes onto the book. If you want to use only some, use the enchanted book on an item at an anvil. With the Toolkit you can also switch an unwanted one off on the item with the toggle key instead.

**Why does my anvil not show a result?** Check that the book is a single plain Book and not a stack, that the item has enchantments, and that the item is not an enchanted book itself. For a merge, the enchanted book must be in the **left** slot.

**Is it free of XP?** No. The cost is levels, from the formula above. A good three-enchantment tool is about 10 levels.

**Do enchantments from other mods work?** Yes. Any enchantment on the item moves. Its weight comes from its own anvil cost.

**Does it work in multiplayer?** It needs to be on the server and on every client. The cost and the result are decided by the server.

**Can I use this to get a Mending book from a tool?** Yes. Put the tool and a plain Book in the anvil. The book carries Mending and all other enchantments.

## Credits {#credits}

Navrelis made Obscura's Anvil Disenchanting for Nytheria. The jar names Navrelis as its author. Its licence in the jar is "All Rights Reserved". The mod uses the Fabric Loader and Fabric API, and the Forge Config API Port for its settings (see [Forge Config API Port](wiki:mods/forge-config-api-port)). Also see [Credits](wiki:credits).

## See also {#see-also}

- [Enchanting & Anvils](wiki:combat-and-gear#enchanting-and-anvils) - the table, the anvil and the books
- [Enchanter's Toolkit](wiki:mod-enchanter-s-toolkit) - stackable books, item groups and toggling
- [Tips & Tricks](wiki:tips-and-tricks) - small habits that save time
- [Made for Nytheria](wiki:made-for-nytheria) - every mod Navrelis made for the pack
