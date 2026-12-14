---
title: Per-Player Loot (Lootr Remastered)
slug: lootr-and-loot
section: Play together
summary: Every player gets their own loot from every chest. How Lootr Remastered 2.2.1 works for a group, which containers it converts, how a chest refills for you after 72 real hours and decays after 288, what to do when a chest looks empty, and how to break one.
---
In Nytheria every player gets their own loot from structure chests. [Lootr Remastered](wiki:mod-lootr-remastered), a Lootr fork made for Nytheria, rolls a separate inventory for each player who opens a container, so nobody has to race a friend to a dungeon. This page is part of [Structures & Dungeons](wiki:structures) and explains what is converted, what the pack's settings do, how a chest refills for you and how the extra loot works.

## How Lootr works for your group {#how-lootr-works-for-your-group}

1. **A container with a loot table is converted.** When a chest, barrel or other container that was generated with a loot table loads, Lootr turns it into a Lootr container. You see the change in its look (see below).
2. **You open it and get your own roll.** Your inventory is rolled from the loot table and saved in the world's `data/lootr` folder. The roll is random for each player (`randomize_seed` is on), so two friends do not get the same items.
3. **Take what you want.** What you take is gone from your inventory only. A friend who opens the same chest sees a fresh roll of their own. If you close the chest and come back, you see what you left.
4. **Nobody shares an inventory.** A party does not share one (`team_loot` is off), so every member has to open the container themselves. Teams and parties change nothing about this.
5. **The chest refills for you on a timer.** After your first opening the chest rerolls your loot every 72 real hours, up to 3 times, and then it decays for you (see the next section). Other players have their own timers.

The break rule that protects the group is simple: if you break a Lootr container the loot is gone for everyone. You have to sneak to do it, so you cannot do it by accident.

## Refill and decay: the personal cycle {#refill-and-decay-the-personal-cycle}

Lootr Remastered 2.2.0 added the personal cycle, and the pack ships with it on. It runs per player and per container, on the real clock, not on game ticks. Server downtime counts.

| Setting | Value in the pack | What it means for you |
|---|---|---|
| `personal_cycle.enabled` | true | The cycle is on |
| `personal_cycle.refresh_interval_hours` | 72.0 | A re-roll every 72 real hours (3 days) |
| `personal_cycle.refresh_count` | 3 | Up to 3 re-rolls |
| `personal_cycle.decay_after_last_refresh` | true | After the last re-roll the container decays for you |
| `personal_cycle.excluded_loot_tables` | none | No table is exempt |
| `personal_cycle.excluded_dimensions` | none | No dimension is exempt |
| `personal_cycle.overrides` | none | No per-table schedule |

The clock starts when you first open the container. With these values:

| When | What happens |
|---|---|
| hour 0 | You open it and get your first roll. The container shows a countdown. |
| hour 72 | Your first re-roll is due. |
| hour 144 | Your second re-roll is due. |
| hour 216 | Your third and last re-roll is due. |
| hour 288 | The container decays for you. It stays in the world and looks opened, but it no longer opens for you. |

- **A re-roll happens when you open the chest.** If your next re-roll is due, the container looks unopened again for you (it checks about every 30 seconds) and opening it gives you a new roll with the message "Your loot was refreshed (1 of 3)". If you were away for several periods you still get one re-roll, and it counts for every period that passed.
- **The messages tell you where you stand.** Each time you open a container you see "Refreshes for you in ..." with the time left and how many of the 3 re-rolls you used, or "Decays for you in ...". After the last decay you see "This container has decayed for you."
- **Decay is only for you.** Other players keep their own chest and their own timers. A decayed container is not removed from the world.
- **What the cycle does not cover.** Suspicious sand and gravel, decorated pots and item frames cannot refresh or decay: they keep one roll. Containers without a loot table (a chest someone filled by hand and converted with a command) and fake players (machines) are not part of it either. Structures tagged `lootr:personal_cycle_exempt` would keep their loot for good, but that tag is empty in the jar and the pack adds nothing to it.
- **Lootr's own refresh and decay are off.** `refresh_all`, `decay_all` and all their lists are empty in the pack, so only the personal cycle applies. The `refresh_value` of 72,000 ticks in `config/lootr.json` (60 minutes, the mod default is 24,000) is therefore inactive.

## What is converted {#what-is-converted}

These are converted when they have a loot table:

- **Chests and trapped chests:** the vanilla ones and blocks in the common wooden-chest and trapped-chest tags. A trapped Loot Chest still gives a redstone signal when opened.
- **Barrels:** the vanilla barrel and blocks in the common barrel tag.
- **Shulker boxes** that a structure generates with a loot table.
- **Chest minecarts**, for example in mineshafts (`convert_mineshafts` is on).
- **Decorated pots and suspicious sand and gravel** (archaeology).
- **Item frames** in structures that hold an item, and the elytra frame in an End ship (`convert_elytras_to_item_frames` is on), so every player can take an elytra. Frames that hold a map are not converted.

Furnaces, hoppers, ender chests, spawners and similar block entities are never converted. Chests you place yourself have no loot table, so they are not converted and stay yours.

The converted blocks have their own names: Loot Chest (also for trapped chests), Loot Barrel, Loot Shulker, Decorated Loot Pot, Minecart with Loot Chest and Item Frame with Loot. You cannot craft them. They sit in the creative tab "Lootr Remastered", and operators can place them with a command.

## How to tell if you opened it {#how-to-tell-if-you-opened-it}

Lootr uses its own textures (`vanilla_textures` is off), so you can tell at a glance whether you have already opened a container.

| Look | Meaning |
|---|---|
| Dark wood with bright gold bands and a teal gem on the front | You have not opened it yet. It also gives off particles (`unopened_particles` is on). |
| Faded grey-brown wood with dark iron bands and no gem | You have opened it (and it may be due for a refresh). |

Barrels, shulker boxes, pots and suspicious blocks have an opened and an unopened texture the same way. The look is per player: a chest that looks opened to you can look new to a friend. When a re-roll is due for you, the chest looks unopened again.

## What to do if a chest looks empty or someone else already opened it {#what-to-do-if-a-chest-looks-empty-or-someone-else-already-opened-it}

Another player opening a chest never empties it for you. If a Lootr container looks empty or does nothing, work through this list.

1. **Check the look.** If it looks unopened (gold bands, teal gem, particles), it has a full roll waiting for you. Open it yourself, even when a friend says they emptied it.
2. **Open it again.** If it looks opened, it holds what you left behind. Everything you took is gone from your copy.
3. **Read the message above the hotbar.** "Refreshes for you in ..." tells you when a new roll comes, up to 3 times. "This container has decayed for you." means your 288 hours are over and it will not open for you again.
4. **Check that it is a Lootr container.** A plain chest with no gold bands has no loot table. It was placed by a player or not converted yet, and then its items belong to everyone.
5. **Was it broken or blown up?** A sneak-break by anyone removes the container for all players. Creepers and TNT can destroy Lootr containers too, because the blast protection options are off. If the block is gone, the loot is gone.
6. **Think of the roll.** A loot table can simply roll little. If a structure chest keeps coming up empty for everyone, tell your server owner, who can check the table.
7. **Ask an operator to look.** An operator can stand in front of the chest and run `/lootr check`. It says if the container is converted, which loot table it uses, whether the table is fine, empty or missing, who opened it and whether integrated loot extends it. `/lootr cycle info` shows your cycle, and `/lootr cycle reset <player>` or `/lootr cycle expire <player>` can fix a timer.

Things that can remove an item from a roll: Item Obliterator bans a few items in this pack (see below), and they never come out of a chest.

## Numbers and settings in Nytheria {#numbers-and-settings-in-nytheria}

`config/lootr.json` sets these values. They are read at server start.

| Setting | Value | What it means for you |
|---|---|---|
| `seed.randomize_seed` | true | Every player gets a differently rolled inventory |
| `breaking.disable_break` | false | Survival players are not locked out of breaking |
| `breaking.enable_break` | false | Breaking works only while you sneak |
| `breaking.enable_fake_player_break` | false | Machines (fake players) cannot break containers |
| `breaking.break_to_drop_loot` | false | Breaking does not dump your own loot |
| `breaking.should_drop_player_loot` | false | A broken container drops nothing for the breaker |
| `breaking.blast_resistant` and `blast_immune` | false | Explosions can destroy containers |
| `breaking.power_comparators` | true | Comparators read a signal of 1 from Lootr containers |
| `conversion.convert_mineshafts` | true | Mineshaft chest minecarts are converted |
| `conversion.convert_structure_item_frames` | true | Item frames in structures are converted |
| `conversion.convert_elytras_to_item_frames` | true | The End ship elytra is a Lootr item frame |
| `conversion.bypass_spawn_protection` | true | Lootr containers open inside spawn protection |
| `decay.decay_all` | false | Lootr's own decay is off |
| `refresh.refresh_all` | false | Lootr's own refresh is off |
| `team.team_loot` | false | No shared team inventory |
| `integrated_loot.max_extra_stacks` | 4 | Extra loot from other mods: up to 4 stacks added per container |
| `item_bans.respect_item_obliterator` | true | Banned items are kept out of loot |
| `client.display_toasts` | true | Lootr toast notifications are on |

All the lists (`dimension_whitelist`, `loot_table_blacklist`, `loot_modid_blacklist`, the refresh, decay and cycle lists and the structure tags) are empty, so nothing is exempt from conversion. Lootr also adds advancements, such as 'X' Marks the Spot (first chest), Delightful Decade (10 containers) and Centennial (100 containers, which pays out a Centennial Trophy).

## Breaking containers {#breaking-containers}

You can break a Lootr container while sneaking, also in Survival. If you hit one without sneaking, the break is cancelled and a message warns "Breaking this block will prevent others from obtaining loot!" and tells you to sneak while breaking if you still want to. For Lootr minecarts and item frames the warning is the same idea with "destroy" in place of "break". Breaking does not hand out your own loot, and the container is gone for every player afterwards.

:::warning Think before you break
A broken container is gone for everyone on the server. Leave chests in place if friends still want to open them.
:::

## Integrated loot from other mods {#integrated-loot-from-other-mods}

Lootr Remastered replaces the old Loot Integrations mods, which are no longer in the pack. When a structure chest's loot table is rolled, Lootr adds one or two stacks from a matching pool of other loot tables (up to 4 stacks in total in this pack). The original loot is never removed, and the loot table files on disk are not changed. In the pack, modded items have a weight of 2 against 1 for vanilla, items already in the original loot are skipped, and maps are skipped so that opening a chest never starts a structure search.

The mod ships 6 pools and 51 rule files, and all 51 are active with the pack's mods.

| Pool | Source tables | Used by |
|---|---|---|
| Overworld common | 11: dungeon, mineshaft, desert and jungle temple, outpost, igloo, ruined portal, 4 trial chamber tables | Overworld structure chests |
| Overworld rare | 7: 3 stronghold, mansion, ancient city, 2 trial chamber reward tables | strongholds, mansions, ancient cities, trial rewards |
| Village | 16 village house tables | village chests |
| Ocean | 6: shipwrecks, ruins, buried treasure | ocean chests |
| Nether | 6: fortress, bastion, ruined portal | Nether chests |
| End | 1: end city treasure | End cities |

Vanilla structure chests and 43 rule files for other mods get the extras, among them YUNG's mods, When Dungeons Arise, Dungeons and Taverns, Repurposed Structures, Moog's structures, Structory, Terralith, Incendium and Explorify.

Seven progression and dimension mods are excluded and get no extras: the Aether, the Twilight Forest, Cataclysm, Eternal Starlight, Deeper and Darker, the Astral Dimension and Bosses of Mass Destruction. Their boss and dungeon chests keep only their own loot. Vanilla `spawn_bonus_chest`, the jungle temple dispenser and all dispenser tables are excluded too.

## Items that never drop {#items-that-never-drop}

Item Obliterator disables the Clutter coin pouch and every Kibe item except the Diamond, Angel and Light Ring. Lootr respects that (`respect_item_obliterator` and `filter_all_loot` are on): disabled items never come out of loot rolls, and they are removed from stored per-player inventories when you open them. No extra items are banned beyond that (`extra_banned_items` is empty).

## Tips {#tips}

- You do not have to arrive first. Everyone gets their own loot, so you can explore together.
- Several End Remastered eyes come from vanilla structure chests, so each player in a group can collect their own; see [The End Portal & the Ender Dragon](wiki:ender-dragon).
- The quest book has two small quests about Lootr chests in the Roadside Ruins chapter (see [Quest Book](wiki:quest-book)).
- EMI Loot and Advanced Loot Info show loot tables as they are in the data. According to the mod's documentation they do not show the extra stacks from integrated loot.
- Server operators have a `/lootr` command family at permission level 2. Useful ones: `/lootr check`, `/lootr locate table|structure`, `/lootr cycle info|reset|expire`, `/lootr openers`, and `/lootr verify`, which writes a report to `logs/lootr/verify-latest.md`.
- Chests you place yourself have no loot table, so they are never converted and stay yours.

## Notes {#notes}

- Whether containers from other chest mods are converted depends on whether they use the common chest and barrel tags and have a loot table. This was not checked for every mod.
- Open Parties and Claims has its own chest rules for claimed land (see [Multiplayer](wiki:multiplayer)). How those rules treat Lootr containers inside someone else's claim has not been checked.

## With friends {#with-friends}

Lootr is the reason a group can raid a dungeon together without a fight over the chests. Everyone opens the same chest and everyone gets a full roll of their own, so a friend who arrives late loses nothing, and a stronger player cannot sweep a room first. Because a party does not share one inventory, each of you has to open the chest yourself. Leave a chest standing when you are done: breaking one takes it away from the rest of the group. More about playing together is on the [Multiplayer](wiki:multiplayer) page.

## See also {#see-also}

- [Lootr Remastered](wiki:mod-lootr-remastered) - the mod page.
- [Structures & Dungeons](wiki:structures) - where the containers are.
- [Multiplayer](wiki:multiplayer) - playing together and sharing a world.
- [Tips & Tricks](wiki:tips-and-tricks) - more advice from across the pack.
- [FAQ](wiki:faq) - quick answers, including Lootr questions.
