---
title: Wayfarer's Compat
slug: mod-wayfarers-compat
section: Mods
summary: The internal layer that lets Nytheria run four NeoForge mods on Fabric: Cataclysm, Astral Dimension, Lionfish API and Curios. What it does, what it needs, which NeoForge mods it loads, and why bugs do not go to the mod authors.
---
**Wayfarer's Compat** is the part of the pack that lets four mods made for NeoForge run on Fabric. Without it, the Cataclysm bosses and the Astral Dimension would not exist in Nytheria. You will never click on it. It sits under the game, translates what those mods expect from NeoForge into things Fabric can give, and stays out of the way of everything else.

:::warning Experimental, and only for four mods
Wayfarer's Compat is **not** a general NeoForge loader: it runs four named mods and ignores every other NeoForge mod. By its own README it is experimental and may crash or break worlds, so back up your worlds before you play. It is a fork of Kilt and was made from the earlier Nytheria Compat (before that, Sporran).
:::

## At a glance {#at-a-glance}

|  |  |
|---|---|
| Side | Both. Required on the server and on every client |
| Version in the pack | 1.0.0 for Minecraft 1.21.1 |
| Needs | Fabric Loader 0.19.3 or newer (0.19.5 recommended), Fabric API 0.116.14 or newer, Fabric Language Kotlin 1.13.12 or newer (the pack has 1.14.4), Java 21 |
| Also needs | GeckoLib for **Fabric** (4.9.6 in the pack) for Astral Dimension. The NeoForge GeckoLib is not needed |
| Made by | Nytheria Team (Navrelis), based on Kilt by BluSpring and AlphaMode |
| Licence | LGPL-2.1-only |
| Source | github.com/navrelis/WayfarersCompat |

## Why Nytheria has it {#why-nytheria-has-it}

Two of the pack's biggest features come only as NeoForge mods: L_Ender's Cataclysm, with its bosses and structures, and Astral Dimension, with two extra dimensions. The pack is a Fabric pack, so something had to bridge the two. Wayfarer's Compat is that bridge, and it is built for exactly these mods and no others. See [L_Ender's Cataclysm Bosses](wiki:bosses-cataclysm) and [Astral Dimension & Setback](wiki:dimension-astral-and-setback).

## The four mods it runs {#the-four-mods-it-runs}

| Mod | Version | Author | What it is |
|---|---|---|---|
| [L_Ender's Cataclysm](wiki:mods/l-ender-s-cataclysm) | 3.33 | L_Ender | Bosses, structures and gear |
| [Astral Dimension](wiki:mods/astral-dimension) | 3.0 | Mr.Sculk | Two extra dimensions. Needs GeckoLib for Fabric |
| [Curios API](wiki:mods/curios-api) | 9.5.1 | C4 (TheIllusiveC4) | The accessory slot API that Cataclysm needs |
| [Lionfish API](wiki:mods/lionfish-api) | 3.1 | L_Ender | A library for Cataclysm |

Nothing else runs through it. Fabric mods, data packs and resource packs stay plain Fabric and are meant to behave as they would without Wayfarer's Compat. The Twilight Forest is a native Fabric port and does not use it.

## What a player notices {#what-a-player-notices}

- **A longer first start.** The first time, Wayfarer's Compat remaps the NeoForge jars of the four mods. This takes up to about **half a minute** longer than a normal start. Later starts use a cache.
- **A cache folder.** `.wayfarers_compat/` in the game folder holds it. You can delete it while the game is closed, and it is rebuilt at the next start.

## Which mods it loads {#which-mods-it-loads}

Wayfarer's Compat checks the mods folder at start:

1. **All four mods must be there.** With one missing, the game stops and names it.
2. **Any version of the four is accepted.** A version that was not tested gets one warning in the log and is loaded.
3. **Every other NeoForge mod is ignored.** It is not loaded, and the log says so. The game does not stop because of it.

No other mod or modpack is needed besides the requirements above. For compatibility with Fabric mods that look for Kilt (Twilight Forest and Stellar View), Wayfarer's Compat also provides the mod id `kilt`.

## Config and switches {#config-and-switches}

There is almost nothing to set.

| What | Default | In Nytheria |
|---|---|---|
| `config/wayfarers_compat_overrides.json` | Not present. It is an optional file for disabled mod ids and dependency overrides | Not used |
| `-Dwayfarerscompat.neoDataFromFabricMods=true` | Off | Not set |
| Cache folder `.wayfarers_compat/` | Created on first start | Created on first start |

NeoForge's own data features (overlays, conditions, biome and structure modifiers, loot modifier lists and data maps) apply **only** to the NeoForge mods Wayfarer's Compat runs and to its own packs. Fabric mods and data packs behave as on plain Fabric. A file with both `fabric:load_conditions` and `neoforge:conditions` is decided by Fabric API alone, and a file with only `neoforge:conditions` is still checked, so recipes for missing mods stay out. The log says what was left out ("Ignored ..."). The Java option above applies NeoForge data from every pack instead.

The four mods have their own settings in the pack's `config` folder, such as `cataclysm-common.toml`, `cataclysm-client.toml` and the three `curios-*.toml` files.

## What goes in the mods folder {#what-goes-in-the-mods-folder}

On the server and every client:

- Fabric API
- Fabric Language Kotlin
- `WayfarersCompat-<version>.jar`
- The NeoForge 1.21.1 jars of all four mods
- GeckoLib for **Fabric**, not NeoForge. Without it the game stops with a message asking for the Fabric version

The jars of the four mods are **not** part of Wayfarer's Compat. Nothing of them is in its jar, and it downloads nothing.

## Do not install with {#do-not-install-with}

Kilt, **Embeddium** and **Async**. The mod's metadata also marks Quilt Loader, the older Nytheria Compat and CreativeCore below 2.12.33 as breaking.

## Known limitations {#known-limitations}

- It is experimental. The four mods were tested in the versions above. Another version loads with a warning and may need re-testing.
- A few minor NeoForge event gaps remain. The full list is in the mod's `docs/CHANGES.md`.

## Reporting bugs {#reporting-bugs}

:::note Report problems to Nytheria, not to the mod authors
Report problems with the pack, also with Cataclysm or Astral Dimension in it, on the Nytheria Discord at [Discord](https://discord.gg/kSp9d7YS2a). The mod itself has an [issue tracker](https://github.com/navrelis/WayfarersCompat/issues). **Do not report them to the authors of Kilt or of the four mods.** They do not support running their mods on Fabric through Wayfarer's Compat. Please include your `latest.log` and the versions of every mod in your `mods` folder.
:::

## Version history {#version-history}

| Version | Date | What changed |
|---|---|---|
| 1.0.0 | 13 December 2026 | The first release under this name, made from Nytheria Compat 1.0.10. New mod id `wayfarers_compat`, cache folder and override file. Other NeoForge mods are now ignored instead of stopping the game, and no other mods are required any more. Content that is not from the four mods behaves like vanilla with Fabric API again |

## What it builds on and credits {#what-it-builds-on-and-credits}

- **Kilt** (version 21.1.13) by **BluSpring**, **AlphaMode** and the **KiltMC contributors**, licensed under the LGPL-2.1. Wayfarer's Compat is a modified version of it. If you want to run NeoForge mods on Fabric in general, use [Kilt](https://github.com/KiltMC/Kilt).
- It bundles **NeoForge** and **FancyModLoader** (LGPL-2.1), **Porting Lib** by the Fabricators of Create, and other libraries under their own licences. The full notices are in the mod's `NOTICE` file, and every changed source file carries a dated notice. What changed compared to Kilt is listed in `docs/CHANGES.md`.
- **L_Ender**, **Mr.Sculk** and **C4** made the mods that run through it. Please respect that some mod authors do not want their mods used on Fabric.
- It is independent. It is not affiliated with, endorsed by or supported by any mod author, nor by Mojang, Microsoft, NeoForged or FabricMC.

## FAQ {#faq}

**Can I use Wayfarer's Compat in my own pack?** It needs nothing from Nytheria, but it only runs Cataclysm, Astral Dimension, Lionfish API and Curios. For other NeoForge mods, use Kilt.

**Why is the first start so slow?** It writes remapped copies of the four NeoForge jars once. Later starts use the cache in `.wayfarers_compat/`.

**My other NeoForge mod does not show up.** That is intended. Wayfarer's Compat ignores every NeoForge mod other than the four.

**The game says Wayfarer's Compat needs all four mods.** Put the NeoForge 1.21.1 jar it names into the `mods` folder.

**The game asks for GeckoLib.** Install GeckoLib for Fabric. The NeoForge version is not used.

**Should I tell L_Ender about a Cataclysm crash?** No. Ask on the Nytheria Discord, and attach `latest.log`.

**Is it safe for my world?** It is experimental. Back up your worlds first, as with any big pack update.

## See also {#see-also}

- [L_Ender's Cataclysm Bosses](wiki:bosses-cataclysm)
- [Astral Dimension & Setback](wiki:dimension-astral-and-setback)
- [TickMender](wiki:mod-tickmender)
- [Made for Nytheria](wiki:made-for-nytheria#wayfarers-compat)
- [Troubleshooting](wiki:troubleshooting)
