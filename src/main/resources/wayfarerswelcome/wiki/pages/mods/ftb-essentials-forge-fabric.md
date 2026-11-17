---
title: FTB Essentials (Forge & Fabric)
slug: mods/ftb-essentials-forge-fabric
section: Mods
---
Adds everyday commands for homes, teleporting and convenience: /sethome, /home, /back, /spawn, /tpa, /rtp, /warp and more.

| | |
|---|---|
| Authors | FTB, FTBTeam |
| Category | Multiplayer & Social |
| Type | Mod |
| Environment | Unknown |
| Version | 2101.1.10 |

:::note In Nytheria
`/enderchest` is disabled; homes max 3; all teleports have a 3 s warm-up; cooldowns: `/back` 30 s, `/home`, `/spawn`, `/tpa`, `/warp` 10 s, `/rtp` 600 s; `/rtp` range 500-17,500 blocks and blocked in the End (`config/ftbessentials.snbt`, `defaultconfigs/ftbessentials-server.snbt`).
:::

### What it adds {#what-it-adds}

FTB Essentials adds common server commands. The most useful ones for players are:

- `/sethome <name>`, `/home <name>`, `/delhome <name>` and `/listhomes`: up to **3 homes** in Nytheria.
- `/back`: return to where you died or last teleported from.
- `/spawn`: go to the world spawn.
- `/tpa <player>` and `/tpahere <player>`: ask to teleport to a player, or ask them to come to you; the other player accepts with `/tpaccept`.
- `/rtp`: random teleport into unexplored land.
- `/warp <name>`: go to a warp that an admin has set.

It also has admin commands such as `/fly`, `/god`, `/heal`, `/invsee` and `/kit`, which need operator rights.

### Getting started {#getting-started}

Set your first home as soon as you have a base: `/sethome base`. Teleports have a **3-second warm-up**, so stand still until it finishes.

### Tips {#tips}

- `/rtp` moves you between 500 and 17,500 blocks from spawn, has a 10-minute cooldown and does not work in the End.
- `/back` has a 30-second cooldown; `/home`, `/spawn`, `/tpa` and `/warp` have 10 seconds.
- `/enderchest` is disabled in Nytheria, so carry a real ender chest.
- More commands are listed on [Commands](wiki:commands).

## Mentioned in {#mentioned-in}

- [Commands](wiki:commands)
- [Exploration & Travel](wiki:exploration-and-travel)
- [Storage & Logistics](wiki:storage-and-logistics)

## Links {#links}

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/ftb-essentials)
- [Wiki / Docs](https://docs.feed-the-beast.com/)
- [Source code](https://github.com/FTBTeam/FTB-Essentials)
