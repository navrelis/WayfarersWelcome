---
title: Obscura's Simple Storage
slug: mods/obscura-s-simple-storage
section: Mods
---
Navrelis' optimised fork of Tom's Simple Storage (version 5): connect chests into one network and use them from a searchable terminal.

| | |
|---|---|
| Author | Navrelis |
| Category | Made for Nytheria |
| Type | Mod |
| Environment | Client & Server |
| Version | v5.1.1 |

:::note In Nytheria
Wireless terminal range 32 blocks, advanced wireless 128 blocks; a level 1 beacon gives the whole dimension and a level 3 beacon any dimension; connector scan range 16 and up to 2048 cables; Create belts are blocked (`config/toms_storage.json`, which version 5 migrates to the new mod id `obscuras_storage`). The Tidy button moves 8 stacks per tick, runs at most 30 seconds and has a 30-second cooldown.
:::

### What it adds {#what-it-adds}

Obscura's Simple Storage is Navrelis' optimized version of Tom's Simple Storage. It joins normal containers such as chests and barrels into one storage network:

- **Inventory Connector:** connects all touching containers into one network.
- **Inventory Trim:** fills gaps between containers.
- **Storage Terminal:** shows and searches all items in the network. The **Crafting Terminal** adds a crafting grid.
- **Inventory Cable** with **Cable Connectors:** reaches containers further away.
- **Wireless Terminal** and **Advanced Wireless Terminal:** access the network from a distance.
- **Basic Inventory Hopper**, **Level Emitter**, **Inventory Proxy**, **Inventory Interface**, **Open Crate**, **Filing Cabinet**, **Shulker Dock**, item, tag, condition and polymorphic filters and a **Paint Kit**.
- Version 5 adds a **Tidy** button (merges stacks and moves strays into place), **Frame Labels** (a glow item frame on a chest makes it accept only that item), comparator output, the `/obscuras_storage doctor` network check (operators) and a search syntax with `@mod`, `#tag` and `$component`.

### Getting started {#getting-started}

1. Place chests next to each other and put an **Inventory Connector** next to them.
2. Place a **Storage Terminal** on one of the connected containers.
3. Open the terminal: you see and search all items at once.

For containers further away, run **Inventory Cable** and attach them with **Cable Connectors**.

### Tips {#tips}

- Bind a Wireless Terminal by sneaking and right-clicking a terminal with it. It reaches 32 blocks; the advanced one reaches 128 blocks.
- A beacon next to the bound terminal extends the reach: with a level 1 beacon the terminal works anywhere in the dimension, with a level 3 beacon even across dimensions.
- The terminal offers several sorting and search modes, and three control schemes.
- Use the Inventory Configurator to filter what a connected container accepts.

## Mentioned in {#mentioned-in}

- [Controls](wiki:controls)
- [EMI Remastered](wiki:mod-emi-remastered)
- [Glintsmith](wiki:mod-glintsmith)
- [Made for Nytheria](wiki:made-for-nytheria)
- [Obscura's Omni Hopper](wiki:mod-omni-hopper)
- [Obscura's Simple Storage](wiki:mod-simple-storage)
- [Storage & Logistics](wiki:storage-and-logistics)
- [Tips & Tricks](wiki:tips-and-tricks)

## Links {#links}

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/obscuras-simple-storage)
