---
title: Xaero Icon Fix
slug: mod-xaero-icon-fix
section: Mods
summary: Makes the radar on Xaero's Minimap and World Map draw the right icons. Players show as their own head and hat, and every modded mob gets a real icon instead of a dot.
---
Xaero Icon Fix is a small client-side mod by Navrelis. It makes the **radar icons** on [Xaero's Minimap](wiki:mods/xaero-s-minimap) (and the same icons on [Xaero's World Map](wiki:mods/xaero-s-world-map)) look right in Nytheria. Its full name in the mod list is *Nytheria Xaero Icon Fix*, version 2.0.0.

It does three things:

1. **Players** show up as the plain vanilla head and hat with **their own skin**, whatever custom player model or skin feature is on.
2. **Mobs** get a built-in icon pack. Every living mob of the pack has an icon, including modded mobs that Xaero would draw as a dot. You can read about that pack on [Xaero's Missing Icons](wiki:mod-xaero-missing-icons).
3. **A fallback** draws an icon from the mob's own model when Xaero cannot build one, so a dot or a pink-and-black square is the last resort.

You do not set anything up. There is no config file. If you play with friends, this is why you can tell who is who on the map. See [Exploration & Travel](wiki:exploration-and-travel#maps) for the maps themselves.

## Why Nytheria needs it {#why-nytheria-needs-it}

Xaero builds a radar icon by looking at how the game draws a mob, and then redrawing the head of that model small. That breaks in Nytheria for three reasons.

| Problem | What you would see |
|---|---|
| [Fresh Moves](wiki:mods/fresh-moves) and [\[EMF\] Entity Model Features \[Fabric & Forge\]](wiki:mods/emf-entity-model-features-fabric-forge) replace the player's head and hat with animated parts | A hat floating off the head, missing parts, or a cut-off head |
| [\[ETF\] Entity Texture Features - \[Fabric & Forge\]](wiki:mods/etf-entity-texture-features-fabric-forge) can hand Xaero the wrong skin | Your own skin on every player's icon after a resource reload |
| [Skin Layers 3D](wiki:mods/skin-layers-3d) swaps the hat for a 3D mesh when a player is close | A strange hat on the icon |
| Mobs drawn by [GeckoLib](wiki:mods/geckolib), or by Fresh Animations models, cannot be traced | A plain dot on the radar |
| Icon packs written for newer Minecraft versions use texture names that 1.21.1 does not have | Chickens, cows and pigs missing their icons |

Xaero has no official hook for this, so the mod uses mixins. That is why it is made for one Xaero version: it was built and tested against Xaero's Minimap 26.5.0 and Xaero's World Map 1.46.0. If a Xaero update renames the parts it patches, the game stops at start-up with an error that names `xaeroiconfix` instead of silently drawing wrong icons.

## What you see in the game {#what-you-see-in-the-game}

### Players {#players}

Players on the radar are drawn as **the plain vanilla head and hat**, using the skin the game downloaded for exactly that player.

- The hat is shown unless the player switched it off in Skin Customization. Spectators always show it.
- Each player and each skin has its own icon, so two players never share one.
- Right after you join, a player may show a default skin for a moment. The icon is rebuilt once the real skin has downloaded.
- The icon has the same black outline and size as every other Xaero head icon.

This also holds on Xaero's World Map, which draws the minimap's radar.

Xaero's flat skin faces for friends outside your loaded radar range (tracked party players) are not changed on purpose.

### Mobs {#mobs}

Every living mob in the pack has an icon definition inside the mod (611 of them, see [Xaero's Missing Icons](wiki:mod-xaero-missing-icons)). If a mob has an icon in the pack, you see that one.

### Fallback icons {#fallback-icons}

Sometimes Xaero cannot build an icon, or an icon names a sprite that is missing (for example a resource pack that is switched off). Then the mod draws the mob with **its own renderer** and reduces it to pixel art:

- The head from the front if the model has a head, otherwise the whole body from the front.
- A neutral pose: no fire, no red hurt tint, no death tilt, no name tag, no shadow, not invisible.
- The same size and outline as Xaero's own model icons.

Only failures are replaced. An icon that loads is drawn by Xaero as always. If even the fallback cannot draw something (particle-only entities such as `aether:whirlwind`), the mob stays a dot and the game log says why, once per mob type.

## How to turn the radar icons on {#how-to-turn-the-radar-icons-on}

The radar and its icons are Xaero's own settings, not this mod's.

1. Open the Xaero's Minimap settings. The pack leaves the key for the minimap settings unbound, so bind one first under Options, Controls if you want it. See [Controls](wiki:controls).
2. Open **Entity Radar Settings**.
3. Make sure the radar is displayed and **Icons/Heads** is not set to *No Icons*. Xaero then draws icons instead of coloured dots.
4. If a mob still shows a name instead of an icon, the setting **Entity Name When Icon Fails** is on. It shows the name when no icon can be made.

## Checking the icons yourself: `/xaeroiconfix audit` {#checking-the-icons-yourself-xaeroiconfix-audit}

The mod has two client commands that ask Xaero for the radar icon of every kind of living entity, the same way the radar does. They are mostly for pack makers, but anyone can run them.

| Command | What it does |
|---|---|
| `/xaeroiconfix audit` | Works in any world. Asks for the icon of every living entity type, one after the other, and shows progress in chat |
| `/xaeroiconfix audit live` | Singleplayer only. Does the fresh pass, then summons every living mob in front of you in batches of 8, with no AI and while the server is frozen, and checks the icon of the real mob |
| `/xaeroiconfix audit live all` | Same as `live`, but also exports portraits of every mob, not only the failed ones |

The report is written to `xaeroiconfix/icon_audit.txt` in the game folder. The audit also checks your own player icon and saves it as `xaeroiconfix/player_icon.png`.

:::warning Use a test world for audit live
`audit live` moves your camera and summons every mob of the pack, bosses included, for a moment. Use it in a spare creative world, not in your main world.
:::

Each line of the report has a status:

| Status | Meaning |
|---|---|
| `OK` | An icon was built, by Xaero or by this mod's fallback |
| `DOT` | Xaero shows a plain dot |
| `FAILED` | No icon and no fallback icon. The radar shows a dot |
| `NOT_INSTANTIATED` | The client could not make an instance of the mob |
| `NOT_SUMMONABLE` | Live pass: the server could not create the mob |
| `NOT_SEEN` | Live pass: the mob was summoned but never reached the client |

## Options {#options}

There is no config file and no in-game screen. The only switches are Java arguments, for pack makers.

| Argument | Default | Effect |
|---|---|---|
| `-Dxaeroiconfix.fallback=false` | fallback on | Turns the fallback icons off, so you see what Xaero does alone |
| `-Dxaeroiconfix.audit.portraits=failed` or `all` | `failed` | Which mobs get portraits in the audit |
| `-Dxaeroiconfix.autoAudit=true` | off | Unattended audit that opens a test world, runs the live audit and quits. Never set for players |

Nytheria uses none of them.

## Compatibility and install notes {#compatibility-and-install-notes}

- **Client only.** It is marked client-side, so servers and the server pack skip it.
- **Needs** Fabric Loader, Fabric API and Java 21. Xaero's Minimap is optional: without it the mod does nothing, adds no pack and only says so in the log.
- **Version.** Made for Xaero's Minimap 26.5.0. Other versions are untested by the author, so a different Xaero version is worth a look if icons break.
- **Resource packs.** A resource pack that defines its own icon for `minecraft:player` still wins. The mod only replaces what Xaero's model icon would draw.
- **Keep Icon Xaero's and Icon Fresh on.** Many built-in definitions point at their hand-drawn sprites. Without them those mobs fall back to the generated icon. Leave them below the built-in pack in the pack list.
- **Removed pack.** The separate resource pack "Nytheria Xaero Icons" is no longer released and is not needed. If an old zip is still in your `resourcepacks` folder, remove it.

## Recipes {#recipes}

This mod has no blocks, items or recipes.

## Credits {#credits}

- **Xaero Icon Fix** is made by Navrelis and is MIT licensed.
- **Xaero's Minimap** and **Xaero's World Map** are by Xaero96. This mod only changes how their radar icons are drawn.
- **Icon Xaero's** and **Icon Fresh** are by godkyo98. The built-in pack references their sprites and never copies them, because those packs keep all rights.
- The player fix is made to work next to Entity Model Features and Entity Texture Features (by Traben), Fresh Animations (by FreshLX), Fresh Moves (by Ithan) and 3D Skin Layers (by tr7zw), and does not change them. More on [Credits](wiki:credits).

## FAQ {#faq}

**Do I have to install this?** It is already in the pack. You can leave it as it is.

**A player's icon shows my skin.** That was a known problem of Xaero with Entity Texture Features. This mod fixes it by choosing the icon by the player's own skin. Reload resources with [[F3]] + [[T]] if an old icon stuck.

**A mob still shows a dot.** Check that Xaero's Icons/Heads setting is on, and that Icon Xaero's and Icon Fresh are enabled. Some entities have nothing to draw. Five types are left alone on purpose, for example invisible helper entities and effect-only entities.

**Can I switch the built-in pack off?** No. It is a required pack that Minecraft puts at the top of the list. You can still drag another icon pack above it if you want that pack's icons to win.

**Does it slow the game down?** Icons are built once and then cached per variant, as in plain Xaero. The mod only changes how a new icon is made.

**Where do I report a problem?** On the Nytheria Discord at [Discord](https://discord.gg/kSp9d7YS2a).

## See also {#see-also}

- [Xaero's Missing Icons](wiki:mod-xaero-missing-icons) - the icon pack inside this mod
- [Exploration & Travel](wiki:exploration-and-travel#maps) - maps and the radar
- [Unified Xaero Worldmap](wiki:mods/unified-xaero-worldmap) - the shared world map
- [Controls](wiki:controls)
