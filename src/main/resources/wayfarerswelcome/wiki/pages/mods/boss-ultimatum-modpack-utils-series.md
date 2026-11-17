---
title: Boss Ultimatum (Modpack Utils Series)
slug: mods/boss-ultimatum-modpack-utils-series
section: Mods
---
Bosses that keep killing players heal back up: from the third player kill on, each kill resets the boss to half health, so throwing yourself at a boss does not work.

| | |
|---|---|
| Author | ElocinDev |
| Category | Mobs & Bosses |
| Type | Mod |
| Environment | Client & Server |
| Version | 1.0.0 |

:::note In Nytheria
All entries use `direct_kill: true`, so only players killed by the boss itself count. The Bosses of Mass Destruction bosses, the Wither, the three Aether bosses, AdventureZ's The Eye/Blackstone Golem/Soul Reaper/Piglin Beast, the Stalker and the Invoker have `ultimatum_death_count: 3` with `ultimatum_heals_maxhp: true` and `ultimatum_death_healing: 0.5`: from the 3rd player kill on, each kill sets their health to 50 % of max. The Ender Dragon has `ultimatum_death_count: 2` and heals a flat 120 HP per kill from the 2nd kill on. The config also lists `health_gain_per_death: 0.1` and a Hard-only entry, but the mod (1.0.0) never reads `health_gain_per_death`, and the Hard entry repeats the same 50 % reset (`config/bossultimatum.json5`). The Cataclysm, Twilight Forest, Astral Dimension and Eternal Starlight bosses are not listed and are therefore not affected.
:::

### What it adds {#what-it-adds}

Boss Ultimatum is a modpack utility. It gives chosen bosses an **ultimatum**: the boss counts how many players it has killed, and once that count reaches a set number, every further kill heals it. It adds no items or mobs.

### Getting started {#getting-started}

The rule is always active. In Nytheria it covers:

- the four [Bosses of Mass Destruction](wiki:mods/bosses-of-mass-destruction) bosses,
- the Wither,
- the Aether bosses (Slider, Valkyrie Queen, Sun Spirit),
- AdventureZ's The Eye, Blackstone Golem, Soul Reaper and Piglin Beast,
- the Deeper and Darker Stalker,
- the Illager Invasion Invoker.

For these bosses, the **third** player kill and every kill after it set the boss to **50 %** of its maximum health. The first two kills do nothing. The **Ender Dragon** has its own rule: from its **second** player kill on, each kill heals it by **120 HP**.

Only kills by the boss itself count, not deaths from falling or lava near it. The count belongs to that boss and starts at zero for a newly spawned one.

### Tips {#tips}

- Do not rush back into a fight after dying. Recover, re-equip and come back prepared.
- Fight in a group so one death does not end the attempt.
- The rule is the same on every difficulty.
- See [Bosses](wiki:bosses) and [The Ender Dragon](wiki:ender-dragon) for how the fights work.

## Mentioned in {#mentioned-in}

- [Bosses](wiki:bosses)
- [Difficulty, Death & Graves](wiki:difficulty-scaling)
- [The End Portal & the Ender Dragon](wiki:ender-dragon)
- [Tips & Tricks](wiki:tips-and-tricks)

## Links {#links}

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/boss-ultimatum)
- [Source code](https://github.com/nvb-uy/BossUltimatum)
