---
title: Nytheria Compat
slug: mod-nytheria-compat
section: Mods
summary: The internal layer that lets Nytheria run four NeoForge mods on Fabric: Cataclysm, Astral Dimension, Lionfish API and Curios. What it does, what it needs, its mod lock, and why bugs go to Nytheria and not to the mod authors.
---
**Nytheria Compat** is the part of the pack that lets four mods made for NeoForge run on Fabric. Without it, the Cataclysm bosses and the Astral Dimension would not exist in Nytheria. You will never click on it. It sits under the game, translates what those mods expect from NeoForge into things Fabric can give, and stays out of the way of everything else.

:::warning Experimental, and only for Nytheria
Nytheria Compat is an internal part of the Nytheria modpack. It is **not** a general NeoForge loader and is not meant for other packs. By its own README it is experimental and may crash or break worlds, so back up your worlds before you play. It used to be called **Sporran**; the mod id changed from `sporran` to `nytheria_compat`.
:::

## At a glance {#at-a-glance}

|  |  |
|---|---|
| Side | Both. Required on the server and on every client |
| Version in the pack | 1.0.3 for Minecraft 1.21.1 |
| Needs | Fabric Loader 0.19.5 or newer (the file only enforces 0.19.3, deliberately), Fabric API 0.116.14 or newer, Fabric Language Kotlin 1.13.12 or newer (the pack has 1.14.2), Java 21 |
| Also needs | GeckoLib for **Fabric** (4.9.3 in the pack) for Astral Dimension. The NeoForge GeckoLib is not needed |
| Made by | Nytheria Team (Navrelis), based on Kilt by BluSpring and AlphaMode |
| Licence | LGPL-2.1-only |
| Source | github.com/navrelis/NytheriaCompat |

## Why Nytheria has it {#why-nytheria-has-it}

Two of the pack's biggest features come only as NeoForge mods: L_Ender's Cataclysm, with its bosses and structures, and Astral Dimension, with two extra dimensions. The pack is a Fabric pack, so something had to bridge the two. Nytheria Compat is that bridge, and it is built for exactly these mods and no others. See [L_Ender's Cataclysm Bosses](wiki:bosses-cataclysm) and [Astral Dimension & Setback](wiki:dimension-astral-and-setback).

## The four mods it runs {#the-four-mods-it-runs}

| Mod | Version | Author | What it is |
|---|---|---|---|
| [L_Ender's Cataclysm](wiki:mods/l-ender-s-cataclysm) | 3.33 | L_Ender | Bosses, structures and gear |
| [Astral Dimension](wiki:mods/astral-dimension) | 3.0 | Mr.Sculk | Two extra dimensions. Needs GeckoLib for Fabric |
| [Curios API](wiki:mods/curios-api) | 9.5.1 | C4 (TheIllusiveC4) | The accessory slot API that Cataclysm needs |
| [Lionfish API](wiki:mods/lionfish-api) | 3.1 | L_Ender | A library for Cataclysm |

Nothing else runs through it. Fabric mods, data packs and resource packs stay plain Fabric and are meant to behave as they would without Nytheria Compat. The Twilight Forest is a native Fabric port and does not use it.

## What a player notices {#what-a-player-notices}

- **A longer first start.** The first time, Nytheria Compat remaps the NeoForge jars and Minecraft. This takes about **30 to 40 seconds** longer than a normal start. Later starts use a cache.
- **A cache folder.** `.nytheria_compat/` in the game folder holds it. It is safe to delete and is rebuilt on the next start.
- **No keys, commands or screens** of its own. The mods it runs have theirs.
- **A bit of log noise.** Some warnings in the log come from the mods themselves and also happen on NeoForge, for example missing translations, sounds and textures, unknown recipe categories and unknown tags.

## The mod lock {#the-mod-lock}

Nytheria Compat refuses to start in a game it was not made for. It checks two things, and the game stops with a message if one fails:

1. **Only the four NeoForge mods above.** Any other NeoForge mod gives an error such as "NeoForge mod X in Y is not allowed", and the text points you to Kilt if you want to run other NeoForge mods.
2. **Nytheria's core mods must be present.** It needs **Nytheria Quests** (or its old id `questbridge`) and **TickMender**. A mod counts as present when its id is loaded or when a loaded mod lists it under `provides`.

There is no setting that turns the lock off, not even in a development environment. For compatibility with Fabric mods that look for Kilt (Twilight Forest and Stellar View), Nytheria Compat also provides the mod id `kilt`.

## Config and switches {#config-and-switches}

There is almost nothing to set.

| What | Default | In Nytheria |
|---|---|---|
| `config/nytheria_compat_overrides.json` | Not present. It is an optional file for force-disabled mod ids and dependency overrides | Not used |
| `-Dnytheriacompat.neoDataFromFabricMods=true` | Off | Not set |
| Cache folder `.nytheria_compat/` | Created on first start | Created on first start |

NeoForge's own data features (`neoforge:overlays`, `neoforge:conditions`, biome and structure modifiers, global loot modifiers and data maps) apply **only** to the four NeoForge mods and to Nytheria Compat's own packs. Fabric mods, data packs and every other pack behave as on plain Fabric. A file with both `fabric:load_conditions` and `neoforge:conditions` is decided by Fabric API alone, and a file with only `neoforge:conditions` is still checked, so recipes for missing mods stay out. The log says what was left out ("Ignored ... not NeoForge mods"). The Java option above turns the old behaviour back on, where every pack's NeoForge data applies. The old `-Dsporran.*` option names still work.

The four mods have their own settings in the pack's `config` folder, such as `cataclysm-common.toml`, `cataclysm-client.toml` and the three `curios-*.toml` files.

## What goes in the mods folder {#what-goes-in-the-mods-folder}

On the server and every client:

- Fabric API
- Fabric Language Kotlin
- `NytheriaCompat-<version>.jar`
- The NeoForge 1.21.1 jars of the four mods
- GeckoLib for **Fabric**, not NeoForge. If only the NeoForge GeckoLib is present, the client refuses to start and shows a loader message asking for the Fabric version

The jars of the four mods are **not** part of Nytheria Compat. The project includes no third-party mods and none are redistributed by it.

## Do not install with {#do-not-install-with}

Kilt (it provides the same NeoForge classes, so use only one), **Embeddium**, **Async** and **Sinytra Connector**. The mod's metadata marks Embeddium, Async and Quilt Loader as breaking.

## Known limitations {#known-limitations}

- It is experimental. Only the four mods, in the versions above, are supported. Updating one of them to another version may need re-testing.
- A few minor NeoForge event gaps remain. The full list is in the mod's `docs/CHANGES.md`.
- It has been checked by automated tests, server and client runs and the pack's own test harness. Its first release states that it was not yet play-tested by hand through a full playthrough.

## Reporting bugs {#reporting-bugs}

:::note Report problems to the Nytheria Discord
Report problems with Nytheria Compat, and with Cataclysm or Astral Dimension in the pack, to Nytheria, at [Discord](https://discord.gg/kSp9d7YS2a). **Do not report them to the authors of Kilt or of the four mods.** They do not support running their mods on Fabric through Nytheria Compat, and most problems come from the compatibility layer rather than the mods. Please include your `latest.log` and the versions of every mod in your `mods` folder.
:::

## Version history {#version-history}

| Version | Date | What changed |
|---|---|---|
| 1.0.0 | 2 November 2026 | The first release under this name, after Sporran. The scope was cut to the four mods and the mod lock was added. Everything the four mods do not reach was removed or narrowed |
| 1.0.1 | 2 November 2026 | The lock accepts `nytheriaquests` (the renamed QuestBridge) or `questbridge` as the first core mod. TickMender is still required |
| 1.0.2 | 8 November 2026 | A required core mod counts as present when a loaded mod has its id or lists it in `provides` |
| 1.0.3 | 15 November 2026 | Riding statistics (boat, horse, pig, strider, camel) count again for vehicles you steer from the client. They stayed at 0 before |

## What it builds on and credits {#what-it-builds-on-and-credits}

- **Kilt** (version 21.1.13) by **BluSpring**, **AlphaMode** and the **KiltMC contributors**, licensed under the LGPL-2.1. Nytheria Compat is a modified version of it. If you want to run NeoForge mods on Fabric in general, use [Kilt](https://github.com/KiltMC/Kilt).
- It bundles **NeoForge** and **FancyModLoader** (LGPL-2.1), **Porting Lib** by the Fabricators of Create, and other libraries under their own licences. The full notices are in the mod's `NOTICE` file, and every changed source file carries a dated notice. What changed compared to Kilt is listed in `docs/CHANGES.md`.
- **L_Ender**, **Mr.Sculk** and **C4** made the mods that run through it. Please respect that some mod authors do not want their mods used on Fabric.
- It is independent. It is not affiliated with, endorsed by or supported by any mod author, nor by Mojang, Microsoft, NeoForged or FabricMC.

## FAQ {#faq}

**Can I use Nytheria Compat in my own pack?** No. The lock refuses any NeoForge mod other than the four and needs Nytheria's core mods. Use Kilt for other packs.

**Why is the first start so slow?** It remaps the NeoForge jars and Minecraft once. Later starts use the cache in `.nytheria_compat/`.

**The game says a NeoForge mod is not allowed.** Remove that mod. Nytheria Compat runs only Cataclysm, Astral Dimension, Lionfish API and Curios.

**The game says a required Fabric mod is missing.** Install Nytheria Quests and TickMender. The lock needs both.

**The client refuses to start and asks for GeckoLib.** Only the NeoForge GeckoLib is present. Install GeckoLib for Fabric.

**Should I tell L_Ender about a Cataclysm crash?** No. Ask on the Nytheria Discord, and attach `latest.log`.

**Is it safe for my world?** It is experimental. Back up your worlds first, as with any big pack update.

## See also {#see-also}

- [L_Ender's Cataclysm Bosses](wiki:bosses-cataclysm)
- [Astral Dimension & Setback](wiki:dimension-astral-and-setback)
- [TickMender](wiki:mod-tickmender), the other required core mod
- [Made for Nytheria](wiki:made-for-nytheria#nytheria-compat)
- [Troubleshooting](wiki:troubleshooting)
