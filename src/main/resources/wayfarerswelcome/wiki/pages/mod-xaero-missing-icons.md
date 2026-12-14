---
title: Xaero's Missing Icons
slug: mod-xaero-missing-icons
section: Mods
summary: The icon pack that gives every mob in Nytheria a real radar icon on Xaero's Minimap and World Map. It started as its own resource pack and now lives inside Xaero Icon Fix.
---
Xaero's radar can show a mob as a little picture or as a plain dot. Many modded mobs used to be dots, because Xaero could not build a picture of them. **Xaero's Missing Icons** is the set of pixel-art icons that fills the gap.

Navrelis drew it for Nytheria from each mob's own model and texture. It covers **611 kinds of living mob** from 35 mods and Minecraft itself.

:::note The name in the game
In the game's resource pack list this pack is called **Nytheria Xaero Icons (built-in)**. It comes inside [Xaero Icon Fix](wiki:mods/xaero-icon-fix) and you cannot switch it off. [Xaero Icon Fix](wiki:mod-xaero-icon-fix) explains the mod around it.
:::

## From a resource pack to a built-in pack {#from-a-resource-pack-to-a-built-in-pack}

This page used to describe a separate download. Here is what happened, so you do not look for a file that is gone.

| Version | Date | What it was | Mobs covered |
|---|---|---|---|
| Nytheria Xaero Icons 1.0.0 | 2026-09-29 | A separate resource pack for Xaero's Minimap 26.5.0 | 217 mobs, 241 sprites |
| Xaero Icon Fix 2.0.0 | 2026-09-30 | The pack was merged into the mod and ships inside its jar | 611 mobs, 501 sprites |

The separate resource pack is **no longer released and not needed**. If an old `Nytheria Xaero Icons.zip` is in your `resourcepacks` folder, remove it. Nytheria uses the built-in pack in Xaero Icon Fix 2.0.0.

## Why mobs were dots {#why-mobs-were-dots}

| Cause | What happened |
|---|---|
| GeckoLib mobs | Xaero's automatic icon needs a vanilla mob renderer. [GeckoLib](wiki:mods/geckolib) mobs do not have one, so the icon failed and you got a dot |
| Icon packs with texture keys only | A definition with no `default` entry falls back to the failing automatic icon for every texture it does not list |
| Fresh Animations | [Fresh Animations](wiki:mods/fresh-animations) replaces the vanilla model parts, so the automatic icon drew the wrong thing or nothing |
| Newer texture names | Icon Fresh 1.3 keys chickens, cows and pigs by Minecraft 1.21.5 names. 1.21.1 uses the old ones, and saddled pigs and striders were not listed at all |

## Which mobs have an icon {#which-mobs-have-an-icon}

Every living mob type of the Nytheria pack has a definition, except the player, who is drawn as a head by Xaero Icon Fix. The numbers below are counted in the pack that Nytheria ships.

| Mod or source | Mobs |
|---|---|
| [Tide 2](wiki:mods/tide-2) | 102 (every fish has its own icon) |
| [Astral Dimension](wiki:mods/astral-dimension) | 88 |
| Minecraft (with Fresh Animations models and [Vanilla Backport](wiki:mods/vanilla-backport) mobs) | 86 |
| [The Twilight Forest](wiki:mods/the-twilight-forest) | 59 |
| [L_Ender's Cataclysm](wiki:mods/l-ender-s-cataclysm) | 39 |
| [Eternal Starlight](wiki:mods/eternal-starlight) | 34 |
| [AdventureZ](wiki:mods/adventurez) | 28 |
| Aether | 21 |
| [Creeper Overhaul](wiki:mods/creeper-overhaul) | 16 |
| [\[Let's Do\] WilderNature](wiki:mods/let-s-do-wildernature) | 16 |
| [Simply Swords \[Fabric & Forge\]](wiki:mods/simply-swords-fabric-forge) | 15 |
| [Clutter](wiki:mods/clutter) | 14 |
| [Friends&Foes (Fabric)](wiki:mods/friends-foes-fabric) | 11 |
| [Illager Invasion](wiki:mods/illager-invasion) | 11 |
| [Deeper and Darker](wiki:mods/deeper-and-darker) | 8 |
| Eternal Nether | 8 |
| BetterNether Remastered | 7 |
| [Galosphere](wiki:mods/galosphere) | 7 |
| BetterEnd Remastered | 6 |
| Bosses of Mass Destruction, Takes a Pillage, Variants and Ventures | 4 each |
| Oh The Biomes We've Gone, Ecologics, Supplementaries | 3 each |
| Goblin Traders, Meadow, Vinery, YUNG's Cave Biomes | 2 each |
| Artifacts, Let's Do Beach Party, Dummmmmmy, Dusty Decorations, Let's Do Furniture, Winter Overhaul | 1 each |

Together that is 611 icon definitions. Cataclysm and Astral Dimension run through [Wayfarer's Compat](wiki:mods/wayfarer-s-compat), and their mobs are covered like any other.

Mobs with several skins or colours have one icon per variant, for example the Butterfly (19 colours), the Jellyfish (3 colours), the Llama and Trader Llama (all carpet colours), the Pumpkin Warden (all faces), and saddled pigs and striders.

### How the icons are made {#how-the-icons-are-made}

| Where the icon comes from | Definitions |
|---|---|
| Drawn from the mob's own model and texture | 139 |
| Cut from in-game portraits taken by the audit | 331 |
| Mirrors an icon of Icon Xaero's (83) or Icon Fresh (53) | 136 |
| Left out on purpose | 5 |

Every sprite is pixel art, one texture pixel per icon pixel, so it looks like the mob does in the game. Xaero adds the black outline. The pack contains 501 sprite images.

The five left out on purpose are `astral_dimension:fire_orb` (a short-lived attack orb), `friendsandfoes:player_illusion` (a decoy that looks like a player, so Xaero draws it with the real skin), `galosphere:spectator_vision` (an invisible camera helper), `simplyswords:soulstalker_stride` (a drawn effect) and `twilightforest:plateau_boss` (an invisible placeholder).

## Pack order {#pack-order}

Xaero reads an icon definition from **only the highest resource pack that has it**. It does not merge packs. In Nytheria the order is:

1. **Nytheria Xaero Icons (built-in)**, at the top
2. [Icon Xaero's](wiki:mods/icon-xaero-s) (version 1.22)
3. [Icon Fresh](wiki:mods/icon-fresh) (version 1.3)

Keep Icon Xaero's and Icon Fresh **enabled and below** the built-in pack. 136 definitions only point at their sprites, because those packs keep all rights and are not copied. If you switch them off, those mobs get a generated fallback icon instead. Minecraft puts the built-in pack at the top whenever it is missing from your list. You can drag another pack above it on purpose.

## How to see the icons {#how-to-see-the-icons}

1. Open Xaero's Minimap settings and the **Entity Radar Settings**, and make sure the radar is on and **Icons/Heads** is not set to *No Icons*. The settings are Xaero's own.
2. Look at the radar while mobs are close. A mob with an icon shows its little face or body, not a dot.
3. If you just changed resource packs, press [[F3]] + [[T]] to reload.

The same icons appear on Xaero's World Map. See [Exploration & Travel](wiki:exploration-and-travel#maps).

## For pack makers {#for-pack-makers}

- **Find the variant name of a mob.** Set `debug_entity_variant_ids = true` in `config/xaero/minimap/client.cfg`. Xaero then prints the id of every newly seen variant in chat and in the log.
- **Check coverage.** Run `/xaeroiconfix audit` (see [Xaero Icon Fix](wiki:mod-xaero-icon-fix#checking-the-icons-yourself-xaeroiconfix-audit)). The report is `xaeroiconfix/icon_audit.txt`.
- **Add a mob.** The pack is made by a script in the Xaero Icon Fix repository (`icons/generate.js`). It fails if a living mob in the audit report has no entry, so no mob can be forgotten. Entries and rendering rules are in `icons/README.md` there.

## Options and recipes {#options-and-recipes}

There are no options. The pack has no config file and no switch, and it adds no blocks, items or recipes.

## Credits {#credits}

- **The pack and its generator** are by Navrelis, part of Xaero Icon Fix (MIT licensed).
- **The art** is drawn from each mob's own model and texture, so the looks belong to the artists of those mods, Fresh Animations (FreshLX) and Minecraft. No third-party icon was copied.
- **Icon Xaero's and Icon Fresh** are by godkyo98. The pack only references their sprites.
- **Xaero's Minimap and World Map** are by Xaero96.

More on [Credits](wiki:credits).

## FAQ {#faq}

**The old page said 217 mobs. Which is right?** 217 was the first separate pack (1.0.0, 2026-09-29). The built-in pack of Xaero Icon Fix 2.0.0 covers 611.

**Do I need to download "Nytheria Xaero Icons"?** No. It is no longer released, and everything it had is built in.

**A mob still shows a dot.** Check that Icon Xaero's and Icon Fresh are enabled below the built-in pack, press [[F3]] + [[T]], and check Xaero's **Icons/Heads** setting. Five mob types have no icon on purpose. If a mod was added to the pack after the icons were made, the mod's fallback draws an icon from the mob's own model.

**Does it work on a server?** Icons are drawn on your own computer. Nothing is needed on the server.

**Why is the pack at the top of the list and not removable?** Because Xaero only reads the highest pack that has an icon for a mob. See [Pack order](wiki:mod-xaero-missing-icons#pack-order).

## See also {#see-also}

- [Xaero Icon Fix](wiki:mod-xaero-icon-fix) - the mod that carries the pack
- [Exploration & Travel](wiki:exploration-and-travel#maps) - maps and the radar
- [Credits](wiki:credits)
