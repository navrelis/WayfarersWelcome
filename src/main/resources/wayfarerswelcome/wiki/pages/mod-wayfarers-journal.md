---
title: Wayfarer's Journal
slug: mod-wayfarers-journal
section: Mods
summary: The leather-and-parchment GUI resource pack Navrelis made for Nytheria. What it restyles, how it is switched on, how to pick the Jade theme, and what it cannot change.
---
**Wayfarer's Journal** is the resource pack that makes every screen in Nytheria look like a traveller's journal: parchment pages, a navy leather binding with gold stitching, brass corner caps and a plum ribbon. Your inventory, chests, menus, hearts and hunger bar all share one look, and so do the screens of most mods in the pack.

It is a pure resource pack. It adds no items, no blocks and no gameplay.

## At a glance {#at-a-glance}

|  |  |
|---|---|
| Type | Resource pack (GUI), client side only |
| Version in the pack | 1.0.1 |
| Minecraft | 1.21 and 1.21.1 (`pack_format` 34); the tooltips are made for 1.21.1 |
| Made by | Navrelis, for Nytheria |
| Licence | MIT |
| Needed on a server | No |
| Settings | None. It is a resource pack, so it only has an on/off switch and a place in the list |

## Why Nytheria has it {#why-nytheria-has-it}

The pack has about 400 mods, and each mod draws its screens in its own colours. Without a shared look, the game would feel like a patchwork. Wayfarer's Journal gives the whole interface one voice, and that voice matches the story: you play a wayfarer, and your screens are the pages of a journal. It also matches the quest book and the journal you open with [[L]]. See [The Quest Book](wiki:quest-book).

## What it restyles {#what-it-restyles}

### The vanilla interface {#the-vanilla-interface}

- **Inventories and containers.** Every container screen is a parchment page with inked mauve slot wells: inventory, crafting, furnaces, chests, anvil, enchanting, brewing, smithing and the others. Empty slots show sepia ghost icons (the armour and tool shapes you know from vanilla).
- **Entity windows.** The player and horse windows are night-sky windows.
- **Creative inventory.** Navy tabs, gold corner caps and a stitched binding.
- **Buttons and sliders.** The "Campfire Journal" style: navy, notched, with a gold rim and small ember sparks on hover. Text fields use the parchment style.
- **HUD.** Hearts, hunger, armour, air bubbles, the XP bar, hotbar, crosshair, boss bars (they keep their colour meaning) and the locator bar.
- **Menus.** Translucent leather backgrounds, brass separators, toasts, lists and the advancements screen.
- **Other screens.** The recipe book, villager trades, the beacon (also the BetterBeacons one) and the written book page.

### Mod screens {#mod-screens}

The pack converts the screens of 85 mods of the Nytheria pack in version 1.0.0. Screens with item slots get parchment pages. Config screens, popups and panels that are dark by design get the navy button family. The mods' own artwork (books, themed backgrounds, icons) is kept on purpose.

Mods with converted screens include: Accessories, Artifacts Remastered, Astral Dimension, Better Advancements, Cataclysm, Cloth Config, EMI Remastered and EMI Loot, FancyMenu, Farmer's Delight, FramedBlocks, Jade, Let's Do (Bakery, Beachparty, Brewery, Candlelight, Farm and Charm, HerbalBrews, Meadow, Vinery, WilderNature), Mob Grindworks, Mod Menu, Simple Storage Remastered, Simple Voice Chat, Sophisticated Core, Storage and Building, Supplementaries, The Aether, The Twilight Forest, Tide, Waystones and many more. The full list is in the pack's CurseForge description.

Version 1.0.1 added two HUD mods:

- **Overflowing Bars.** The armour row above 20 points (the "2x" row) and the toughness bar use the journal armour icon.
- **AppleSkin.** The saturation outline over the hunger bar traces the journal drumstick, so it no longer shows stray yellow pixels.

Not every mod screen is covered. In the 1.0.0 audit of the 124 installed mods that have GUI textures, 620 of 1,582 distinct GUI textures were in the journal style. The rest keep the mod's own look.

### Xaero's minimap frame {#xaeros-minimap-frame}

Xaero's Minimap gets a navy leather frame with gold stitching and gold corners (frame style 0).

### Tooltips and the slot glow {#tooltips-and-the-slot-glow}

Item tooltips get a night-ink body and a brass border, and the slot under your cursor glows warm brass. Minecraft draws these in code, not from textures, so the pack replaces two core shaders (`rendertype_gui` and `rendertype_gui_overlay`). There is nothing to switch on.

| Part | Vanilla | Journal |
|---|---|---|
| Tooltip body | dark purple | night ink `#131832` |
| Tooltip border | purple gradient | brass, `#FFD852` at the top to `#92501F` at the bottom |
| Slot hover glow | white | warm brass `#FFD47A` |

Tooltip text keeps its colour. Some mods draw their own tooltip-style boxes with the same vanilla colours (for example FTB Library, Sophisticated Core and the Let's Do block info overlay). Those get the journal look too.

### Themes for other mods {#themes-for-other-mods}

The zip also holds colour themes for three mods:

- **Jade.** A theme called "Wayfarer's Journal", see the next section.
- **EMI Remastered.** A text colour file so recipe screens read well on parchment (needs EMI Remastered 2.1.0 or newer, which Nytheria has).
- **FTB Quests.** A quest book theme. Nytheria uses [Ember's Questing](wiki:mods/ember-s-questing) for its quest book, so you will not see this one.

## How it is switched on in Nytheria {#how-it-is-switched-on-in-nytheria}

Nytheria's default options list the pack as an enabled resource pack, so a fresh install starts with it on. The zip is `Wayfarer-s-Journal-v1.0.1.zip` in the `resourcepacks` folder.

If you ever see vanilla GUIs, check the order:

1. Open **Options**, then **Resource Packs**.
2. Make sure **Wayfarer's Journal** is in the right-hand column.
3. Move it above the resource packs that mods add themselves. A pack that sits higher wins, so a mod's built-in pack above the Journal makes that mod keep its own look.

:::note The quest book has its own Journal theme
The quest book and the journal screen use a colour theme with the same name, `wayfarersjournal:journal`. It ships with Nytheria Quests and is selected in `config/embersquesting/client_defaults.json`. It does not depend on this resource pack. See [The Quest Book](wiki:quest-book).
:::

### Picking the Jade theme {#picking-the-jade-theme}

Jade does not change theme on its own. In the pack's current config, Jade still uses its default theme `jade:dark`, so choose the journal one yourself:

1. Look at a block or a mob so Jade shows its tooltip.
2. Open Jade's settings, for example from Mod Menu.
3. Under the overlay options, select the theme **Wayfarer's Journal**.

Server owners and tinkerers can set `overlay.activeTheme` to `jade:wayfarersjournal` in `config/jade/jade.json` while the game is closed.

## Related settings in the pack {#related-settings-in-the-pack}

The pack has no options of its own. These settings of other mods sit next to it:

| Setting | Where | Nytheria value | Why it matters here |
|---|---|---|---|
| `raiseHotbarPixels` | `config/misctweaks/client_config.toml` (Misc Tweaks) | `2` | The hotbar, XP bar and HUD bars sit 2 pixels above the screen edge. The journal HUD was drawn for that. |
| Overflowing Bars | `config/overflowingbars-client.toml` | mod defaults | Hearts, armour and toughness are drawn by this mod. [TickMender](wiki:mods/tickmender) raises them by the same 2 pixels. |
| `activeTheme` | `config/jade/jade.json` | `jade:dark` | Jade needs its theme picked by hand, see above. |

## Compatibility {#compatibility}

- **Loader.** A resource pack does not depend on the loader. It was tested on Fabric only.
- **Sodium, Sodium Extra, ImmediatelyFast, Iris.** They do not touch the two GUI shaders, so tooltips work with them. Iris only replaces shaders while it draws the world with a shader pack on, so the tooltips also work with shaders enabled. The Iris case is marked in the pack's notes as still needing a check in the game.
- **Other packs.** Any pack or mod that replaces `rendertype_gui` or `rendertype_gui_overlay` fights with this one. Whichever sits higher in the list wins. No such pack is in Nytheria.
- **Mod updates.** If a mod update moves or renames its GUI textures, that mod can lose the journal look until the pack is updated.

### What a resource pack cannot change {#what-a-resource-pack-cannot-change}

- Screens drawn entirely in code keep the colours their mod gives them. This covers parts of Sodium, Iris, YACL, Cloth Config and FTB Library.
- Container titles are drawn by the game in `#404040`. That is readable on the parchment.
- White hover highlights stay white in a few places: EMI item list hovers, the vanilla drag-split slot preview, the Accessories experimental screen, Curios and a few mod buttons. They are drawn through another shader, and recolouring it would also change unrelated buttons.
- A tooltip box that fades by changing its alpha shows the vanilla purple while it fades.

## What it builds on and credits {#what-it-builds-on-and-credits}

- **Design, textures, shaders and art:** Navrelis. This covers the vanilla GUI and HUD (526 generated textures), the converted mod GUIs (824 textures in 1.0.0), the Jade and EMI themes and the pack art.
- **Mod artwork:** the converted screens start from the textures of the mods themselves. Their authors keep their credit, and the mods' own backgrounds and icons are left as they are.
- **Minecraft:** the generator redraws vanilla GUI textures from the vanilla 1.21.1 client jar.
- **Licence:** MIT. The licence text ships inside the zip as `CREDITS.txt`.

## FAQ {#faq}

**The game turned off all my resource packs after I added this one. What happened?** Very rarely, a graphics driver cannot compile one of the two shaders. Minecraft 1.21.1 then removes all selected packs, not only this one. The shaders compiled on an AMD driver and other drivers are untested. If it happens, put the other packs back, leave Wayfarer's Journal out and tell us your GPU and driver in the Nytheria Discord.

**Some screens are still blue or purple. Is that a bug?** Usually not. Screens drawn in code, and mods outside the list above, keep their own look. If a mod that should be styled looks wrong, check that the Journal sits above that mod's built-in pack in the list.

**Can I use it on another pack?** You can try, but it is made for the mods of Nytheria. Mods it does not know keep their own look, and it only contains the `minecraft` namespace, one Xaero namespace and the namespaces of mods installed in Nytheria.

**Do I need it on the server?** No. It is client only.

**Why is my hotbar 2 pixels off the bottom?** That is the `raiseHotbarPixels = 2` setting of Misc Tweaks, which the journal HUD was drawn for. It is not part of the resource pack.

## See also {#see-also}

- [Made for Nytheria](wiki:made-for-nytheria) for the other mods Navrelis made
- [Atmosphere & Visuals](wiki:atmosphere-and-visuals) for the packs, shaders and the sky
- [Wayfarer's Welcome](wiki:mod-wayfarers-welcome), the boot guide in the same style
- [Troubleshooting](wiki:troubleshooting)
