---
title: WorldWeaver and BCLib Remastered
slug: mod-worldweaver-bclib-remastered
section: Mods
summary: The two library mods under BetterEnd and BetterNether. They bring the BetterX world type, the Nether and End biome sources, anvil and alloying recipes, with every setting and the value Nytheria uses.
---
WorldWeaver Remastered and BCLib Remastered are the engine room of the Nether and the End. They add almost nothing you can hold in your hand. What they add is the machinery that lets [BetterNether: Remastered](wiki:mods/betternether-remastered) and [BetterEnd: Remastered](wiki:mods/betterend-remastered) build whole dimensions: the BetterX world type, the biome sources, the surface rules, the anvil and alloying recipe types, and the fog. This page covers both, because you never run one without the other. The short entries are on the mod list at [WorldWeaver Remastered](wiki:mods/worldweaver-remastered) and [BCLib Remastered](wiki:mods/bclib-remastered).

:::note Quick facts
|  | WorldWeaver Remastered | BCLib Remastered |
|---|---|---|
| Mod id | `wover` | `bclib` |
| Version in Nytheria | 30.5.7 | 30.5.7 |
| Side | Both | Both |
| Made by | Navrelis (remaster of BetterX's WorldWeaver) | Navrelis (remaster of BetterX's BCLib) |
| What it is | A data-driven world generation library | A library for the BetterX mods |
| Jar contents | 16 API modules and WunderLib 21.0.8 inside one jar | Blocks, models, anvil and alloying recipes, fog, config UI |
| Licence | MIT | MIT, with CC BY-NC-SA 4.0 for some assets |
:::

## What they are, and why Nytheria has them {#what-they-are-and-why-nytheria-has-them}

[BetterEnd: Remastered](wiki:mods/betterend-remastered) and [BetterNether: Remastered](wiki:mods/betternether-remastered) both need them. The jars say so: BetterEnd and BetterNether 30.5.7 refuse to load with a WorldWeaver or BCLib older than 30.5.7. Nytheria needs those two mods for the Nether and the End, so it needs these two as well. In the pack they also give you the **BetterX world type**, which new worlds use by default.

You do not need to do anything with them. Think of them as the foundation of a house.

## What each one does {#what-each-one-does}

### WorldWeaver Remastered {#worldweaver-remastered}

WorldWeaver is a toolbox for data-driven world generation. In one jar it carries 16 small modules, plus WunderLib 21.0.8 (a shared base library), so you do not install WunderLib on its own.

The 16 modules are Biome, Block, Common, Core, Datagen, Event, Feature, Generator, Item, Math, Preset, Recipe, Structure, Surface, Tag and UI. The parts that matter to a player:

| Part | What it does |
|---|---|
| Generator | The biome sources that place the BetterNether and BetterEnd biomes |
| Preset | World presets, including the BetterX world type |
| Surface | Surface rules, the blocks on top of the terrain |
| Feature | Placed features and placement modifiers, such as plant patches |
| Structure | Structure sets and templates |
| Item | Item helpers, and the item order of the creative tabs |
| UI | Config screens, the welcome screen and the world creation screens |

For players, WorldWeaver decides **which biome is where** in the Nether and End, and it adds the rate controls that BetterEnd and BetterNether show in their config screens.

### BCLib Remastered {#bclib-remastered}

BCLib is a library of blocks, recipes and tools:

- **Anvil recipes.** Hammer recipes that need an anvil of a given level, from level 0 to V. In EMI they show up as "Anvil (Level 0)" to "Anvil (Level V)". BetterEnd uses them for tool heads, plates and blades.
- **Alloying recipes.** The recipe type of the BetterEnd End Stone Smelter. EMI shows it as "Alloying".
- **Block families.** Wood, stone and metal sets with chairs, taburets, bar stools, signs, hanging signs, bars and furnaces. The BetterEnd and BetterNether wood and stone sets are built from them.
- **Biome fog.** Thicker fog where a biome asks for it, for example in the Ice Starfield and the End caves.
- **A world guardian.** When the internals of installed mods changed since a world was last played, a screen offers to create a backup and apply fixes.
- **Tags.** Shared tags such as `c:barrel`, `c:furnaces`, `c:hammers`, `c:leaves` and `c:saplings`.

## What the Remastered versions change {#what-the-remastered-versions-change}

The original libraries were written by the BetterX team. Navrelis remastered both for 1.21.1 Fabric. The pack runs 30.5.7. These are the changes that matter to players.

| Version | WorldWeaver | BCLib |
|---|---|---|
| 30.4.0 | A shared API for world generation rates, which BetterEnd and BetterNether use. Safer surface rules and biome source binding | Bars blocks render with the right connections |
| 30.5.0 | Fixes a startup crash seen next to Charms. The End layout is the same every time you restart | Vanilla shears work again |
| 30.5.1 | End biome lookups run in parallel. A memory leak after opening several worlds is fixed | Runtime block models can be shared. A server memory leak is fixed |
| 30.5.2 | No code changes | Structure erosion no longer shares one array between threads |
| 30.5.5 | The rarity multiplier for structures is applied once. No stray debug blocks in structures. The real biome is found during generation. Noise is stable per world seed. Placement modifiers fixed | Hanging signs drop. Signs, stairs and slabs are in the vanilla tags. The anvil recipe no longer crashes servers. Per-biome fog works. Datapack config files are found |
| 30.5.6 | End caves and lakes generate again. Fog data is synced to clients. Vertical biome stitching is deterministic with parallel generation | Custom biome fog on dedicated servers. Shears, piston immunity, portal frames and workbenches see the tag data again. Bonemeal spreads on Netherrack and End stone |
| 30.5.7 | The creative tabs list every item of the BetterX mods, including chairs and bar stools | No code changes |

:::warning Keep the BetterX mods on one version
Update BCLib, WorldWeaver, BetterEnd and BetterNether together. BetterEnd and BetterNether refuse to load with older libraries. From 30.5.5 on, the server and every client should run the same version, because the BCLib anvil recipe format changed.
:::

## The BetterX world type {#the-betterx-world-type}

New worlds use the **BetterX** world type. It is the preset that lets the Nether and the End use the BetterNether and BetterEnd generators. The pack forces it, so you do not pick it on the world screen. On a server, `force_default_world_preset` does the same for new server worlds.

| Dimension | BetterX generator in Nytheria |
|---|---|
| Overworld | **No.** It uses the normal generator, and TerraBlender mods such as [Terralith](wiki:mods/terralith) supply the biomes |
| The Nether | Yes, with [BetterNether: Remastered](wiki:mods/betternether-remastered) |
| The End | Yes, with [BetterEnd: Remastered](wiki:mods/betterend-remastered) |

World creation also offers "Large & BetterX" and "Ampl. & BetterX" presets. See [World Generation](wiki:world-generation), [The Nether](wiki:dimension-nether) and [The End](wiki:dimension-the-end) for what each dimension holds.

## Config and the value Nytheria uses {#config-and-the-value-nytheria-uses}

Files are in `config/wover/` and `config/bclib/`. Edit them while the game is closed, or use the in-game screen with [Mod Menu](wiki:mods/mod-menu).

| File and key | Default | Nytheria | What it does |
|---|:---:|:---:|---|
| `wover/client.json` `general.force_betterx_world_type` | `true` | `true` | New worlds use the BetterX world type |
| `wover/client.json` `general.betterx_overworld` | `true` | **`false`** | BetterX generator in the Overworld. Off in Nytheria |
| `wover/client.json` `general.betterx_nether` | `true` | `true` | BetterX generator in the Nether |
| `wover/client.json` `general.betterx_end` | `true` | `true` | BetterX generator in the End |
| `wover/client.json` `general.check_for_new_versions` | `true` | `true` | Shows a notice when an update is available |
| `wover/client.json` `general.prefere_modrinth` | `false` | `false` | Update links go to Modrinth instead of CurseForge |
| `wover/client.json` `loading.disable_experimental_warning` | `false` | `false` | Hides the experimental world warning |
| `wover/main.json` `server.force_default_world_preset` | `true` | `true` | New server worlds use the BetterX world type |
| `wover/main.json` `log.verbose` | `false` | **`true`** | Writes extra detail to the log |
| `bclib/client.json` `rendering.custom_fog_rendering` | `true` | `true` | Biome fog |
| `bclib/client.json` `rendering.nether_thick_fog` | `true` | `true` | Thicker Nether fog (needs custom fog) |
| `bclib/client.json` `rendering.fog_density` | `1.0` | `1.0` | Fog density (0 to 2) |
| `bclib/client.json` `ui.survives_on_hint` | `true` | `true` | Hint about what ground a plant survives on |
| `bclib/main.json` `patches.apply_patches` | `true` | `true` | Lets the world guardian apply fixes |

:::tip The two differences
Nytheria turns the BetterX Overworld off, and turns verbose logging on. Everything else in these four files is the default. Verbose logging only makes `latest.log` longer. If you need smaller logs, set `log.verbose` to `false`.
:::

## Compatibility and performance {#compatibility-and-performance}

- **Chunk generation mods.** [C2ME](wiki:mods/concurrent-chunk-management-engine) is in the pack. WorldWeaver 30.5.1 runs End biome lookups on all threads, which cut a 22 to 31 second lookup test to about 2 to 4 seconds. Vertical Nether biomes are the same on every thread since 30.5.6.
- **TerraBlender.** The Overworld biomes come from TerraBlender mods and are outside WorldWeaver's care. See [World Generation](wiki:world-generation).
- **Memory.** 30.5.1 fixed a leak that kept about 47 MB per extra world in a big modpack when you opened several worlds in one session. If your game runs for many hours, update to 30.5.1 or newer. Nytheria has 30.5.7.
- **Sodium and shaders.** A Sodium crash risk in BetterEnd's water colour sampling was fixed in 30.4.0. For shaders see [Performance & Shaders](wiki:performance-and-shaders).
- **Creative tabs and EMI.** Items are listed in a stable order, sorted by item id (30.4.0), and every item is in a tab (30.5.7).

## For pack makers and datapack authors {#for-pack-makers-and-datapack-authors}

- WorldWeaver tags live in the `wover` namespace, for example `wover:ores/end`. BetterEnd ores are listed there since 30.5.6.
- Recipe types: `bclib:smithing` (anvil and hammer), `bclib:alloying` and `betterend:infusion`.
- Data files for BCLib config sit in `data/<namespace>/config/`. They load again since 30.5.5.
- Biome fog data is synced to clients. It contains only the fog density.

## Credit {#credit}

WorldWeaver, BCLib and WunderLib come from the **BetterX team**, whose repositories are under `quiqueck` on GitHub. BetterEnd and BetterNether come from **paulevs** and **Bulldog83**. Remastered by **Navrelis**. See [Credits](wiki:credits).

## FAQ {#faq}

### Do I need WunderLib? {#do-i-need-wunderlib}

No. WorldWeaver carries WunderLib 21.0.8 inside its own jar. Do not add a second copy.

### What does "Guardian detected an incompatible world" mean? {#what-does-guardian-detected-an-incompatible-world-mean}

The guardian noticed that the internals of some installed mods changed since the world was last played. It can fix the world for you. The screen offers "Create Backup before applying Fixes", "Apply Fixes" and "Continue Without Fixes". Take the backup first.

### Why does the Overworld not use BetterX? {#why-does-the-overworld-not-use-betterx}

Nytheria's Overworld biomes come from TerraBlender mods such as Terralith. The pack turns `betterx_overworld` off so those biomes stay in charge.

### Can I use the libraries alone? {#can-i-use-the-libraries-alone}

They have no content on their own. They only help mods that need them.

### I get a "mod updates" pop-up. Can I stop it? {#i-get-a-mod-updates-pop-up-can-i-stop-it}

Yes. Turn off `check_for_new_versions` in `config/wover/client.json`, or click "Disable Check" on the pop-up.

### Where do I report problems? {#where-do-i-report-problems}

Ask in the Nytheria Discord at [Discord](https://discord.gg/kSp9d7YS2a).
