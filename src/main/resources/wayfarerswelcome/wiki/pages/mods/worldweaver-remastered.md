---
title: WorldWeaver: Remastered
slug: mods/worldweaver-remastered
section: Mods
---
Navrelis' remastered WorldWeaver: the world-generation library that sets up Nytheria's BetterX world type for the Nether and the End.

| | |
|---|---|
| Author | Navrelis |
| Category | Made for Nytheria |
| Type | Mod |
| Environment | Client & Server |
| Version | 30.5.7 |

:::note In Nytheria
`force_betterx_world_type: true`, `betterx_overworld: false`, `betterx_nether: true`, `betterx_end: true` (`config/wover/client.json`); the server forces the default world preset (`config/wover/main.json`).
:::

### What it adds {#what-it-adds}

WorldWeaver: Remastered is a world-generation library maintained by Navrelis for Nytheria. It is needed by [BCLib: Remastered](wiki:mods/bclib-remastered), [BetterNether: Remastered](wiki:mods/betternether-remastered) and [BetterEnd: Remastered](wiki:mods/betterend-remastered). It adds no items, but it controls which **world type** new worlds use.

In Nytheria it is set up like this:

- New worlds use the **BetterX** world type.
- The **Nether** and the **End** use the BetterX generator, so BetterNether, BetterEnd, Incendium and Nullscape biomes can appear there.
- The **Overworld** does not use BetterX; its terrain comes from [Terralith](wiki:mods/terralith) and [Oh The Biomes We've Gone](wiki:mods/oh-the-biomes-we-ve-gone).

### Getting started {#getting-started}

When you create a world, leave the world type as Nytheria sets it. On a dedicated server, the default world preset is also forced, so the server uses the same setup.

### Tips {#tips}

- If you create a world with a different world type, the Nether and End will not have the intended biomes.
- Keep this mod together with BCLib, BetterNether and BetterEnd; they only work as a set.
- See [World Generation](wiki:world-generation) for how all world generation mods fit together.

## Mentioned in {#mentioned-in}

- [BetterEnd Remastered](wiki:mod-betterend-remastered)
- [BetterNether Remastered](wiki:mod-betternether-remastered)
- [Made for Nytheria](wiki:made-for-nytheria)
- [The Nether](wiki:dimension-nether)
- [World Generation](wiki:world-generation)
- [WorldWeaver and BCLib Remastered](wiki:mod-worldweaver-bclib-remastered)

## Links {#links}

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/worldweaver-remastered)
- [Source code](https://github.com/quiqueck/WorldWeaver)
