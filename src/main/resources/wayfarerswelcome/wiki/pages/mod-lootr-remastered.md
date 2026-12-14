---
title: Lootr Remastered
slug: mod-lootr-remastered
section: Mods
summary: Every player gets their own loot from every chest, barrel, cart and pot. How the personal refresh cycle works, what integrated loot adds, breaking rules, item bans, commands and every setting with the value Nytheria uses.
---
[Lootr Remastered](wiki:mods/lootr-remastered) is the mod that lets a whole group raid the same dungeon without a race for the chests. When you open a container that has a loot table, the mod rolls a private copy of that loot for you. What you take does not change what your friends see, and what they take does not change yours. Navrelis made Lootr Remastered for Nytheria as a fork of Lootr, and it replaces both Lootr and the old Loot Integrations mods in one jar.

This page goes deep on the mod itself. For the short player version, see [Per-Player Loot](wiki:lootr-and-loot).

## At a glance {#at-a-glance}

|  |  |
|---|---|
| Mod id | `lootr` (the same as the original, so other mods that link to Lootr keep working) |
| Version in Nytheria | 2.2.1 for Minecraft 1.21.1 on Fabric |
| Side | Both. It must be on the server and on every client |
| Needs | Fabric API and Cloth Config API |
| Config file | `config/lootr.json` (also in the Mod Menu screen) |
| Commands | `/lootr ...`, operators only (permission level 2) |

:::note A different mod from the one you may know
Lootr Remastered replaces the original Lootr and also the Loot Integrations mod with all its add-ons. It declares in its own mod file that it breaks with Loot Integrations, because running both would add extra loot twice.
:::

## Why Nytheria has it {#why-nytheria-has-it}

Nytheria has hundreds of structures and around 40 bosses, and it is built for friends. With vanilla chests the first player to arrive empties a dungeon. With Lootr Remastered a late friend loses nothing and a faster friend takes nothing from you. See [Play with Friends](wiki:multiplayer) for the rest of the group features.

## What Remastered changes {#what-remastered-changes}

The base is Lootr 1.11.38. Remastered keeps the design and adds this:

| Change | What it means for you |
|---|---|
| Integrated loot, built in | Structure chests get one to a few extra stacks from other loot tables, so loot is richer and more varied. Replaces Loot Integrations and its add-ons |
| Personal cycle (new in 2.2.0) | Your loot in a container refreshes on a real-time schedule and later decays for you only. See [below](wiki:mod-lootr-remastered#personal-cycle) |
| Item bans | Items that the pack disables never come out of loot or out of stored chest contents |
| `/lootr verify` | One command checks every loot table of the pack and writes a report |
| `/lootr check` and `/lootr locate` | Operators can inspect one container, or find containers by loot table or by structure |
| Faster and safer core | Saved data is no longer rewritten after every restart, unopened containers create no data, and several thread-safety bugs are fixed |
| New art | Every texture, the trophy model and the icon were drawn again. The artwork of the original is not used |
| Fabric only | The NeoForge build of the original is not part of this mod |

## What gets turned into a Loot container {#what-gets-turned-into-a-loot-container}

When a container with a loot table loads, the mod converts it. The new names you see in game are:

| Vanilla thing | Name after conversion |
|---|---|
| Chest | Loot Chest |
| Trapped chest | Loot Chest |
| Barrel | Loot Barrel |
| Shulker box | Loot Shulker |
| Decorated pot | Decorated Loot Pot |
| Suspicious sand and suspicious gravel | Sand and Gravel (you brush them as usual) |
| Chest minecart | Minecart with Loot Chest |
| Item frame with an item in a structure | Item Frame with Loot |

Elytra in the item frames of End ships are converted to Item Frames with Loot, so every player can take their own elytra. Chest minecarts in mineshafts are converted too. A chest that you place yourself has no loot table, so it is never converted and stays yours. Furnaces, hoppers, ender chests and spawners are never converted. Maps in item frames are left alone.

Converted containers show particles until you have opened them. After you open one, the particles stop for you only.

### How to loot with friends {#how-to-loot-with-friends}

1. Walk up to a chest, barrel or cart in a structure and open it as normal.
2. You see your own loot. Take what you want.
3. Your friend opens the same chest and sees a full, separate roll.
4. Leave the container where it is. Do not break it.

## Personal cycle {#personal-cycle}

Since 2.2.0 the mod can refresh your loot on a schedule. The cycle is **on in Nytheria**. It runs on real time, not on game days, and every player has their own clock for every container.

| Step | When | What happens |
|---|---|---|
| First opening | Hour 0 | Your clock starts |
| Re-roll 1 | 72 real hours later | The next time you open it, your loot is rolled again |
| Re-roll 2 | 144 hours | Same |
| Re-roll 3 | 216 hours | Same |
| Decay | 288 hours | The container has decayed for you and no longer opens. Other players keep their own |

Things worth knowing:

- The check happens when you open the container. A re-roll replaces your inventory once, even if several periods have passed.
- Server downtime counts, because the clock is the real clock.
- Messages tell you where you stand: "Your loot was refreshed (1 of 3)", "Refreshes for you in ..." and "Decays for you in ...". After the decay you see "This container has decayed for you."
- Suspicious sand and gravel, decorated pots and item frames never refresh or decay.
- Custom inventories, which have no loot table (made with the `/lootr custom-chest` commands), keep their contents.
- Fake players (machines of other mods) take no part in the cycle.
- If the old Lootr refresh or decay is set up for a container, that one wins and the personal cycle is skipped. In Nytheria nothing is set up for the old system, so the personal cycle applies everywhere.
- Containers in a structure that is listed in the tag `lootr:personal_cycle_exempt` keep their loot for good. The tag is empty in the jar.

:::tip A refresh is a reason to come back
With the defaults, an old dungeon is worth a second visit after three real days. If you do not want that on your own server, set `personal_cycle.enabled` to `false` and restart.
:::

## Breaking containers {#breaking-containers}

A Loot container belongs to everybody, so the mod protects it. If you hit one without sneaking, the break is cancelled and you read: "Breaking this block will prevent others from obtaining loot! Only break if really needed." Then: "To break the block anyway, sneak while breaking." Carts say the same for destroying them.

A broken container is gone for every player. Breaking does not drop your loot either (`should_drop_player_loot` and `break_to_drop_loot` are off in Nytheria). Machines cannot break containers (`enable_fake_player_break` is off). Comparators read a signal from a container (`power_comparators` is on).

## Integrated loot {#integrated-loot}

Integrated loot adds a few stacks from other loot tables to the loot of structure chests. The original loot is never removed. Think of it as a small bonus roll from a themed pool.

How it works:

1. Data pack rules pick loot tables, usually structure chests.
2. When such a table is rolled, one or two source tables are drawn from a pool and a few of their stacks are added.
3. The number of extra stacks is limited by the free slots of the container and by `max_extra_stacks`, which is 4 in Nytheria.
4. Items that the container already holds are skipped (`skip_existing_items`), and explorer maps are skipped (`skip_map_items`), so opening a chest never starts a structure search.
5. Items from other mods are drawn with a weight of 2, vanilla items with 1 (`modded_item_weight`), when a source roll has more candidates than the rule needs.
6. Command blocks, barriers, spawners, vaults, the debug stick and similar items on the tag `lootr:integrated_loot/excluded` are never added.

### The six pools {#the-six-pools}

| Pool | Source tables | What they are |
|---|---:|---|
| `lootr:overworld_common` | 11 | Dungeon, mineshaft, desert pyramid, jungle temple, pillager outpost, igloo, ruined portal and four trial chamber tables |
| `lootr:overworld_rare` | 7 | Three stronghold tables, woodland mansion, ancient city, two trial chamber reward tables |
| `lootr:village` | 16 | Every village house chest of vanilla |
| `lootr:ocean` | 6 | Shipwreck, underwater ruin and buried treasure tables |
| `lootr:nether` | 6 | Nether fortress, four bastion tables and ruined portal |
| `lootr:end` | 1 | End city treasure |

### What vanilla structures get {#what-vanilla-structures-get}

| Chest | Pool | Extra stacks asked for |
|---|---|---|
| Dungeon, mineshaft, desert pyramid, jungle temple, pillager outpost, ruined portal, trial chamber corridor, entrance and intersection | overworld_common | 1 |
| Igloo, ancient city ice box, trial chamber supply and intersection barrel | overworld_common | 0 or 1 |
| Woodland mansion, ancient city | overworld_rare | 2 |
| Stronghold corridor, crossing and library | overworld_rare | 1 |
| Trial chamber reward (ominous) | overworld_rare | 2 |
| Trial chamber reward | overworld_rare | 1 |
| Bastion treasure | nether | 2 |
| Nether fortress, bastion bridge, other and hoglin stable | nether | 1 |
| End city treasure | end | 2 |
| Buried treasure, shipwreck treasure | ocean | 2 |
| Big underwater ruin | ocean | 1 |
| Shipwreck supply and map, small underwater ruin | ocean | 0 or 1 |
| Village house chests | village | 1 |

The bonus chest, the jungle temple dispenser and all dispenser tables are excluded. Dispensers hold ammunition, not treasure.

### Structure mods {#structure-mods}

The jar ships 51 rule files. Each one only works when the mod it targets is installed. They cover, among others, YUNG's structure mods, When Dungeons Arise, Dungeons and Taverns, Repurposed Structures, Terralith, Incendium, Explorify, Structory, Medieval Buildings, Moog's Voyager, Soaring, Nether and End structures, Illager Invasion, Friends and Foes, Galosphere, BetterEnd, BetterNether, Supplementaries, Takes a Pillage and [Artifacts Remastered](wiki:mods/artifacts-remastered). For the Artifacts campsites, a chest gets 0 or 1 extra stack from the overworld_common pool and a barrel 0 or 1 from the village pool.

Mods that change dimensions or progression have rule files that only exclude: the Aether, the Twilight Forest, Cataclysm, Eternal Starlight, Deeper and Darker, the Astral Dimension and Bosses of Mass Destruction. Their chests get no extras, so their loot stays as the authors balanced it. See [Structures & Dungeons](wiki:structures).

:::note Loot viewers do not show the extras
EMI Loot and Advanced Loot Info read loot tables as they are in the data. They do not show the extra stacks of integrated loot.
:::

## Item bans {#item-bans}

The pack disables the Clutter coin pouch and every Kibe item except the three rings (Diamond, Angel, Light) with Item Obliterator. Lootr Remastered honours that list (`respect_item_obliterator`):

- Those items never come out of loot rolls (chests, carts, pots, archaeology, mob and block drops, integrated loot).
- If a banned stack is already inside a stored per-player inventory, it is deleted when you open the container. This is permanent.
- You can ban more items with `extra_banned_items`, using item ids such as `namespace:item` or tags such as `#namespace:tag`. Nytheria leaves it empty.

Only the top-level stack is checked. The contents of a bundle or a shulker box item are not.

## Achievements and the trophy {#achievements-and-the-trophy}

Lootr has its own advancement tab. The steps are: first Loot Chest, barrel, minecart, trapped chest, shulker box, item frame and pot, then 10, 25, 50 and 100 opened containers, and a hidden one for opening every kind. The 100 container step is called Centennial and gives the **Centennial Trophy**, a block you can place.

| Advancement | You do |
|---|---|
| 'X' Marks the Spot | Open your first Lootr chest |
| Barrel Booty | Open your first barrel |
| Tunnel Treasures | Open your first minecart |
| Surprise! | Open your first trapped chest |
| Bounty Box | Open your first shulker box |
| I was framed! | Loot an item from a Lootr item frame |
| Woe to the Pot | Loot your first decorated pot |
| Delightful Decade, Close Quarters, Half-Century | Open 10, 25 and 50 containers |
| Centennial | Open 100 containers. Reward: Centennial Trophy |
| Brush It Off, That Was 90% Gravity | Brush every kind of suspicious Lootr block |
| Emergency Escape Hatch | Trigger the emergency conversion on an eligible chest |

If you open a chest that the mod missed, it converts it on the spot and says: "The container you just opened has been converted into a Lootr container!"

## Commands {#commands}

All commands need operator rights (level 2). "Stand on" means the container is at your feet or in the block under you.

| Command | What it does |
|---|---|
| `/lootr check [pos]` | Reports on the container you look at (reach 8 blocks): loot table, status, structure, who opened it, whether integrated loot extends it |
| `/lootr locate table <loot_table> [radius]` | Finds containers that use a loot table. Only reads chunks that are already generated |
| `/lootr locate structure <structure> [radius]` | Finds a structure and lists its containers |
| `/lootr verify` and `/lootr verify rolls <0 to 100>` | Checks all loot tables and writes a report to `logs/lootr/verify-latest.md` (and `.json`) |
| `/lootr verify structures` | Shows the structures with problem containers from the last run |
| `/lootr integrated <loot_table>` | Says whether integrated loot extends that table and why |
| `/lootr integrated stats` | Counts of pools, rule files and rolls since the server started |
| `/lootr cycle info [player]` | Shows your personal cycle for the container you look at or stand on |
| `/lootr cycle reset <player>` | Resets that player's cycle in this container |
| `/lootr cycle expire <player>` | Moves their start back by one interval |
| `/lootr id`, `/lootr openers <x> <y> <z>` | Container id; who opened it |
| `/lootr open_as <player>` | Opens the stored inventory of that player |
| `/lootr clear <player>` | Deletes a player's stored inventories |
| `/lootr refresh`, `/lootr decay` | Sets the container you stand on to refresh or decay |
| `/lootr <chest, barrel, shulker_box, pot, sand, gravel> [table]` | Places a Lootr container with a loot table |
| `/lootr cart [table]`, `/lootr item_frame [table]` | Summons a Lootr cart or item frame |
| `/lootr cull` | Deletes data files of containers nobody has opened |

More in [Commands](wiki:commands).

## Settings {#settings}

The pack's `config/lootr.json` matches the mod's defaults except for one value. The important settings:

| Setting | Default | Nytheria | What it does |
|---|---|---|---|
| `seed.randomize_seed` | true | true | Every player gets differently rolled loot |
| `conversion.disable` | false | false | Turns all conversion off |
| `conversion.convert_mineshafts` | true | true | Convert minecarts in mineshafts |
| `conversion.convert_elytras_to_item_frames` | true | true | Elytra frames of End ships become Lootr frames |
| `conversion.convert_elytras_to_chests` | false | false | Turn those frames into a chest instead |
| `conversion.convert_structure_item_frames` | true | true | Convert item frames from structures |
| `conversion.bypass_spawn_protection` | true | true | Containers open inside spawn protection |
| `breaking.disable_break` | false | false | Lock breaking completely |
| `breaking.enable_break` | false | false | Allow breaking without sneaking |
| `breaking.enable_fake_player_break` | false | false | Let machines break containers |
| `breaking.power_comparators` | true | true | Comparators read a signal |
| `breaking.blast_resistant`, `breaking.blast_immune` | false | false | Creeper and TNT resistance, all explosions |
| `breaking.should_drop_player_loot` | false | false | A broken container drops your loot |
| `decay.decay_value` | 6000 ticks (5 minutes) | 6000 | Length of the old-style decay |
| `decay.decay_all` | false | false | Old-style decay for everything. Lists are empty |
| `refresh.refresh_value` | 24000 ticks (20 minutes) | **72000** (60 minutes) | Length of the old-style refresh. Has no effect while nothing is set to refresh |
| `refresh.refresh_all` | false | false | Old-style refresh for everything. Lists are empty |
| `team.team_loot` | false | false | One shared inventory per team |
| `item_bans.respect_item_obliterator` | true | true | Honour the Item Obliterator list |
| `item_bans.filter_all_loot` | true | true | Filter every loot roll, not only Lootr containers |
| `item_bans.scrub_saved_inventories` | true | true | Delete banned items from stored inventories when opened |
| `item_bans.extra_banned_items` | empty | empty | More bans |
| `integrated_loot.enabled` | true | true | Extra stacks on or off |
| `integrated_loot.max_extra_stacks` | 4 (0 to 9) | 4 | Hard cap per container |
| `integrated_loot.modded_item_weight` | 2 (1 to 1000) | 2 | Draw weight of modded items |
| `integrated_loot.skip_existing_items` | true | true | Do not add what the container already has |
| `integrated_loot.skip_map_items` | true | true | No explorer maps from source rolls |
| `personal_cycle.enabled` | true | true | The real-time cycle |
| `personal_cycle.refresh_interval_hours` | 72 (at least 0.0167) | 72 | Hours between re-rolls |
| `personal_cycle.refresh_count` | 3 | 3 | Number of re-rolls. 0 means never, and decay comes after the first interval |
| `personal_cycle.decay_after_last_refresh` | true | true | Decay one interval after the last re-roll |
| `personal_cycle.excluded_loot_tables`, `excluded_dimensions` | empty | empty | Containers that keep their loot for good |
| `personal_cycle.overrides` | empty | empty | `<table or namespace:*>=<hours>,<count>,<true or false>`. An exact table id beats a namespace |
| `client.unopened_particles` | true | true | Particles on containers you have not opened |
| `client.display_toasts` | true | true | Refresh and decay notices as toasts |
| `client.vanilla_textures` | false | false | Use vanilla looks instead of the Lootr look |

On a dedicated server, changes to the file need a restart.

## Known limits {#known-limits}

- Only the top-level stack is checked for bans, not the contents of bundles.
- Stacks that other mods add after the loot table roll, such as loot modifiers, do not pass through the all-loot ban filter. Lootr containers and stored inventories are scrubbed in every case.
- The mod does not change structures or loot tables on disk.
- With a loot seed of 0, extra stacks draw from the level's random, so the slot layout can differ from vanilla.

## Credits {#credits}

Lootr was written by **Noobanidus**, with **ZestyBlaze** and **embeddedt** named as contributors. Lootr Remastered is by **Navrelis**, and the original code is under the MIT licence. The idea of adding stacks from other loot tables is that of the mod **Loot Integrations** by **someaddons**. Lootr Remastered contains no code and no data from it. All art in this fork was drawn new. Source: github.com/navrelis/LootrRemastered. See [Credits](wiki:credits).

## FAQ {#faq}

**Do chests refill in Nytheria?** Yes, but slowly and only for you. The personal cycle gives you a fresh roll 72 real hours after your first opening, up to three times. Then the container decays for you. Older notes that say chests never refill describe the mod before 2.2.0.

**Why did my friend and I get different loot?** That is the point. Every player gets a separate roll (`randomize_seed` is on).

**A chest I opened is empty for me but my friend still finds loot.** You emptied your own copy. Nobody else's copy changes.

**Can I take my loot and then break the chest?** You can by sneaking, but it destroys the container for everyone. Please leave it.

**Does a party share one chest?** No. `team_loot` is off, so each member opens it on their own.

**I opened a chest and a message said it was converted.** The mod missed that chest at load time and used its emergency conversion. It is normal and gives you an advancement.

**A banned item vanished from my chest.** Item Obliterator bans some items in the pack, and Lootr removes them from stored inventories when you open the container.

**Why does EMI not show the extra loot?** Loot viewers read tables as they are in the data. The extra stacks are added during the roll.

**Where do I report a problem?** On the Nytheria Discord at [Discord](https://discord.gg/kSp9d7YS2a).

## See also {#see-also}

- [Per-Player Loot](wiki:lootr-and-loot) - the short player guide
- [Structures & Dungeons](wiki:structures) - where the containers are
- [Artifacts Remastered](wiki:mod-artifacts-remastered) - the treasures found in many of these chests
- [Commands](wiki:commands) - all pack commands
- [Made for Nytheria](wiki:made-for-nytheria) - the other mods Navrelis made
