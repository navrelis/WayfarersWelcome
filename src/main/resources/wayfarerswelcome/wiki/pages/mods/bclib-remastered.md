---
title: BCLib: Remastered
slug: mods/bclib-remastered
section: Mods
---
Navrelis' remastered BetterX library: shared code, world presets, recipe types and world repair for BetterNether and BetterEnd: Remastered.

| | |
|---|---|
| Author | Navrelis |
| Category | Made for Nytheria |
| Type | Mod |
| Environment | Client & Server |
| Version | 30.5.7 |

:::note In Nytheria
World patches are enabled (`config/bclib/main.json`).
:::

### What it adds {#what-it-adds}

BCLib: Remastered is the shared library behind [BetterNether: Remastered](wiki:mods/betternether-remastered) and [BetterEnd: Remastered](wiki:mods/betterend-remastered), maintained by Navrelis for Nytheria. It has no items of its own, but you notice it in a few places:

- **World types:** it provides the **BetterX**, **Large & BetterX** and **Ampl. & BetterX** world presets.
- **Recipes:** it defines the **alloying** and **leveled anvil** recipe types used by the BetterX mods. [EMI Remastered](wiki:mods/emi-remastered) shows them in their own tabs.
- **World repair:** when the internals of an installed mod change, its "Guardian" can offer to patch the world. It asks you to make a backup first.
- **Server check:** it warns when the BCLib version of a server and a client do not match.

### Getting started {#getting-started}

There is nothing to do. When you create a new world, keep the world type that Nytheria selects (see [WorldWeaver: Remastered](wiki:mods/worldweaver-remastered)). If BCLib ever shows the "Guardian detected an incompatible World" screen, make a backup before you apply fixes.

### Tips {#tips}

- Never delete this mod on its own; BetterNether and BetterEnd will not start without it.
- If you play on a server, make sure the server uses the same pack version, otherwise BCLib reports a version mismatch.

## Mentioned in {#mentioned-in}

- [BetterEnd Remastered](wiki:mod-betterend-remastered)
- [BetterNether Remastered](wiki:mod-betternether-remastered)
- [Made for Nytheria](wiki:made-for-nytheria)
- [World Generation](wiki:world-generation)
- [WorldWeaver and BCLib Remastered](wiki:mod-worldweaver-bclib-remastered)

## Links {#links}

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/bclib-remastered)
- [Source code](https://github.com/quiqueck/bclib)
