---
title: Lootr Remastered
slug: mods/lootr-remastered
section: Mods
---
Gives every player their own loot from structure chests, barrels, shulker boxes and chest minecarts, with built-in loot integration for structure mods.

| | |
|---|---|
| Author | Navrelis |
| Category | Structures & Dungeons |
| Type | Mod |
| Environment | Client & Server |
| Version | 1.21.1-2.2.1 |

:::note In Nytheria
Config `config/lootr.json`: the only value that differs from the mod default is `refresh.refresh_value` (72000 ticks instead of 24000), and it is inactive because the decay and refresh lists are empty, so containers never refill or decay. Breaking needs sneaking (`disable_break` false, `enable_break` false); `break_to_drop_loot`, `team_loot` and fake-player breaking are off. Integrated loot is on (modded item weight 2, up to 4 extra stacks, map items skipped) with 6 pools and 51 rule files, all active; the progression and dimension mods are excluded. Item Obliterator bans the Kibe chunk loader and the Clutter coin pouch from loot.
:::

### What it adds {#what-it-adds}

Lootr Remastered is Navrelis' maintained fork of Lootr, and in Nytheria it also does the job of the old Loot Integrations mods. It makes loot containers **per player**. When you open a chest, trapped chest, barrel, shulker box, decorated pot, chest minecart or a structure item frame, you get your own roll of its loot. Another player who opens the same container gets their own roll too. Suspicious sand and gravel are per player as well. Unopened containers show particles until you have looted them.

The mod also adds extra loot. When a structure chest is rolled, Lootr adds one or two stacks of items from other mods and never removes the original loot. Vanilla structures and over 40 structure mods get these extras. The Aether, the Twilight Forest, Cataclysm, Eternal Starlight, Deeper and Darker, the Astral Dimension and Bosses of Mass Destruction do not.

### Getting started {#getting-started}

Open loot containers as usual. You do not need to rush to a structure before your friends, and a party does not share one inventory, so every member opens the container themselves.

### Tips {#tips}

- In Nytheria, containers **do not refill**. Once you have looted a container, your share is gone.
- A Lootr container can be broken **while you sneak**, also in Survival. Without sneaking the break is cancelled with a warning. Breaking it removes it for every player and does not hand out your own loot, so leave containers in place for your friends.
- **Elytra** in End city item frames are per player, so every player can take one.
- Several End Remastered eyes come from structure chests, so each player in a group can collect their own set.
- Two items never come out of loot: the Kibe chunk loader and the Clutter coin pouch, which Item Obliterator disables.
- Server operators have the `/lootr` command family; see [Per-Player Loot](wiki:lootr-and-loot) for the details.

## Mentioned in {#mentioned-in}

- [Artifacts Remastered](wiki:mod-artifacts-remastered)
- [BetterEnd Remastered](wiki:mod-betterend-remastered)
- [Commands](wiki:commands)
- [Dragon Mounts Fabric](wiki:mod-dragon-mounts-fabric)
- [Exploration & Travel](wiki:exploration-and-travel)
- [FAQ](wiki:faq)
- [Lootr Remastered](wiki:mod-lootr-remastered)
- [Made for Nytheria](wiki:made-for-nytheria)
- [Play with Friends](wiki:multiplayer)
- [Player Difficulty](wiki:mod-player-difficulty)
- [Structures & Dungeons](wiki:structures)
- [Tips & Tricks](wiki:tips-and-tricks)

## Links {#links}

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/lootr-remastered)
- [Source code](https://github.com/navrelis/LootrRemastered)
