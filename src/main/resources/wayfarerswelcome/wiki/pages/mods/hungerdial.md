---
title: HungerDial
slug: mods/hungerdial
section: Mods
---
Navrelis' hunger mod: one multiplier scales all food exhaustion. Nytheria ships it at 0.65, so hunger drains 35 % slower.

| | |
|---|---|
| Author | Navrelis |
| Category | Made for Nytheria |
| Type | Mod |
| Environment | Client & Server |
| Version | 1.0.0 |

:::note In Nytheria
The multiplier is 0.65, which means 35 % less hunger drain than vanilla (`config/hungerdial.json`, `exhaustionMultiplier`).
:::

### What it adds {#what-it-adds}

Hunger Dial scales every source of food exhaustion (sprinting, jumping, mining, fighting and more) with one adjustable multiplier. Below 1.0 you get hungry more slowly, above 1.0 faster. It adds no items.

### Getting started {#getting-started}

Nothing to do: the pack default of **0.65** is active in every world. Operators can change it while the game runs:

- `/hungerdial get` shows the current value,
- `/hungerdial set <value>` changes it,
- `/hungerdial reload` reads `config/hungerdial.json` again.

### Tips {#tips}

- The effect happens on the server (or in singleplayer), so players on a server cannot change it.
- It makes long trips, big builds and boss fights less of a food problem, and it works together with food mods such as [Farmer's Delight Refabricated](wiki:mods/farmer-s-delight-refabricated).

## Mentioned in {#mentioned-in}

- [Difficulty, Death & Graves](wiki:difficulty-scaling)
- [FAQ](wiki:faq)
- [Farming & Cooking](wiki:farming-and-cooking)
- [Getting Started](wiki:getting-started)
- [Made for Nytheria](wiki:made-for-nytheria)
- [Player Difficulty](wiki:mod-player-difficulty)

## Links {#links}

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hungerdial)
