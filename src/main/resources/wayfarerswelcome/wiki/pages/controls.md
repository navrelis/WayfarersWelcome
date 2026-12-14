---
title: Controls
slug: controls
section: Guides
summary: Every key of a fresh install in one searchable table, grouped by what you want to do, plus how the Keybind Overrides wheels work and which keys you have to bind yourself.
---
Nytheria ships its own key layout. When several mods want the same key, [Keybind Overrides](wiki:mods/keybind-overrides) turns that key into a small wheel instead of letting one mod win. This page lists every key a fresh install has, grouped by purpose. Use the search box of the site (or [[Ctrl]]+[[F]] in your browser) to find an action by name.

If you changed a key yourself, your choice stays. The pack only sets keys you never touched, and a later pack update only reaches keys that are still untouched. On the first launch the game keeps a backup of your old settings as `options.txt.keybindoverrides-backup`.

Key names on this page are the US key positions. On a German keyboard some keys have other labels, see [Keyboard layouts](wiki:controls#keyboard-layouts).

## The keys you need first {#the-keys-you-need-first}

| Key | Action | Mod |
|---|---|---|
| [[L]] | Open the journal (press it again to close it) | [Nytheria Quests](wiki:mods/nytheria-quests) |
| [[M]] | World map | [Xaero's World Map](wiki:mods/xaero-s-world-map) |
| [[U]] | Wheel: Wayfarer's Guide, advancements, the quest tracker and unpinning quests | several |
| [[K]] | Wheel: shaders on or off, and the shader pack screen | [Iris Shaders](wiki:mods/iris-shaders) |
| [[H]] | Toggle wheel: artifacts, Aether invisibility, Twilight red thread, Toggle Enchantments | several |
| [[X]] | Ability wheel: Cataclysm armor abilities, Twilight Forest hotbar swap and map cycle | several |
| [[B]] | Wheel: backpack, storage terminal, equipped ender chest and more | [Sophisticated Backpacks (Unofficial Fabric port)](wiki:mods/sophisticated-backpacks-unofficial-fabric-port), [Simple Storage Remastered](wiki:mods/simple-storage-remastered-tom-s-simple-storage-fork), [Accessories Remastered](wiki:mods/accessories-remastered) |
| [[P]] | Wheel: social screen, teams, parties and claims | Minecraft, [FTB Teams (Fabric)](wiki:mods/ftb-teams-fabric), [Open Parties and Claims: Team Claims](wiki:mods/open-parties-and-claims-team-claims) |
| [[J]] and [[V]] (hold) | Voice chat wheel, and push to talk | [Simple Voice Chat](wiki:mods/simple-voice-chat) |
| [[F8]] | Wheel: the settings screens of Mod Menu, Keybind Overrides, Jade and more | several |
| [[R]] (on an item in your inventory) | Show its recipes | [EMI Remastered](wiki:mods/emi-remastered) |
| [[T]] and [[/]] | Chat, and chat that starts with the slash of a command | Minecraft |
| [[`]] (hold) | Ultimine: mine a whole vein or tree | [FTB Ultimine (Fabric)](wiki:mods/ftb-ultimine-fabric) |

:::note Many keys are wheels
A key with several actions opens a wheel when you hold it. Pick an action and let go. After that, a quick tap repeats your last pick. A wheel key you have never picked on opens the wheel on the first press, so the first press of [[K]] shows the wheel instead of switching shaders.
:::

## Keybind Overrides wheels {#keybind-wheels}

Minecraft lets only one action win a key. Keybind Overrides lifts that limit. A key that carries two or more actions works in one of three modes, and the pack default is the wheel.

1. **Hold** the key for a moment (the wheel opens after 180 milliseconds).
2. **Move the mouse** to the action you want and let go of the key. Only that action fires.
3. From then on a quick **tap** repeats your last pick without showing the wheel. A key you have never picked on opens the wheel straight away.

A wheel shows up to eight actions per page. Scroll to change the page, press [[1]] to [[8]] to pick an action, and press [[Esc]] or the right mouse button to cancel. Keybind Overrides remembers your pick for every key.

| Mode | What happens |
|---|---|
| Wheel | The behaviour above. This is the pack default |
| All fire | Every action on the key fires once at the same time |
| Vanilla | Keybind Overrides leaves the key alone and the usual single-winner rule applies |

A wheel key acts like "all fire" when no wheel can be shown: a screen is open, you are not in a world, or only one action is left on the key. Keys that carry an action which must be held down do not open a wheel, because a wheel cannot hold a key for you. The pack lists these hold actions, among them walking, jump, sneak, sprint, attack, use, crawl, Ultimine, zoom, push to talk and the quiver. So [[Space]], [[Left Shift]], [[Left Ctrl]] and [[Z]] fire all their actions together. [[G]] is set to all fire as well.

Some actions only work inside a screen, such as sorting, a tooltip tab or the enchantment view. The pack keeps Keybind Overrides away from these, so they never show on a wheel and work in menus as their mod intends.

To change a mode, or to untick an action you do not want on a wheel, press the **Keybind Overrides...** button in the Key Binds screen, type `/keybindoverrides`, or pick "Open Keybind Overrides" on the [[F8]] wheel.

:::tip Make an action your own
A key with a single action never opens a wheel. Rebind one action of a busy key to a free key if you want it back on a plain press.
:::

The full story of modes and pack defaults is on [Keybind Overrides](wiki:mod-keybind-overrides).

### Shared keys at a glance {#shared-keys-at-a-glance}

These keys carry more than one action in a fresh install, counted from the pack's key list. "In menus" are the screen-only actions that never show on the wheel.

| Key | Mode | Actions | What is on it |
|---|---|---:|---|
| [[H]] | Wheel | 8 | Five artifact toggles, Aether invisibility, Twilight red thread vision, Toggle Enchantments. In menus: the enchantment view |
| [[F8]] | Wheel | 8 | Mod Menu, Keybind Overrides, Punchy menu, Jade settings, Glintsmith settings, Just Zoom options, Presence Footsteps settings, minimap settings |
| [[O]] | Wheel | 8 | Minimap on or off, in-world waypoints, chunk claims, light overlay, Jade overlay, Jade fluids, Glintsmith item outlines, own light |
| [[B]] | Wheel | 7 | Open backpack, backpack tool swap, backpack inventory interaction, open terminal, toggle restock, highlight connected inventories, open equipped ender chest |
| [[J]] | Wheel | 7 | Voice chat menu, groups, settings, volumes, mute, disable, hide icons |
| [[N]] | Wheel | 7 | New waypoint, quick waypoint, waypoint screen, switch waypoint set, minimap zoom in and out, manual cave mode |
| [[U]] | Wheel | 6 | Wayfarer's Guide, advancements, quest tracker, unpin the top, newest or all tracked quests |
| [[\]] | Wheel | 5 | Build modifier menu, build mode on or off, previous build mode, building player settings, reach-around placement |
| [[X]] | Wheel | 5 | Cataclysm helmet, chestplate and boots ability, Twilight Forest hotbar swap and map cycle |
| [[P]] | Wheel | 4 | Social interactions, FTB Teams, Open Parties and Claims menu and hub |
| [[K]] | Wheel | 2 | Toggle shaders, shader pack screen |
| [[Space]] | All fire | 3 | Jump, Gravitite jump, Magma Wings |
| [[G]] | All fire | 2 | AdventureZ dragon fire breath, Punchy sword inspect. In menus: the tooltip tab |
| [[Z]] | All fire | 2 | Fly down on a Dragon Mounts dragon and on an AdventureZ dragon |
| [[Left Shift]] | All fire | 2 | Sneak and Carry |
| [[Left Ctrl]] | All fire | 2 | Sprint and Soul Elytra boost |

The middle mouse button, [[Page Up]] and [[Page Down]] also carry several actions, but only one of them works outside a screen. The middle mouse button picks a block in the world and sorts in menus. Page Up and Page Down work the quest build preview in the world and scroll a long enchantment tooltip in menus.

## The H ability key {#the-h-ability-key}

[[H]] is the toggle key of the pack. Eight actions sit on it, and it opens the Keybind Overrides wheel when you hold it. Once you have picked, a tap repeats your last pick. This is why an artifact toggle has no key of its own in the Key Binds list: it is on H.

| Source | Actions on H | Count |
|---|---|---:|
| [Artifacts Remastered](wiki:mods/artifacts-remastered) | Toggle Charm of Shrinking, toggle Charm of Sinking, toggle Night Vision Goggles, toggle Scarf of Invisibility, toggle Universal Attractor | 5 |
| [The Aether](wiki:mods/the-aether) | Toggle invisibility | 1 |
| [The Twilight Forest](wiki:mods/the-twilight-forest) | See the red thread with goggles | 1 |
| [Enchanter's Toolkit](wiki:mods/enchanter-s-toolkit) | Open the Toggle Enchantments menu | 1 |

In a menu, [[H]] changes the enchantment view in tooltips (Enchanter's Toolkit). What the artifacts do is on [Artifacts Remastered](wiki:mod-artifacts-remastered), and the enchantment view on [Enchanter's Toolkit](wiki:mod-enchanter-s-toolkit). The Helium Flamingo has no key, so it uses the sprint key. The Cataclysm armor abilities and the other Twilight Forest actions are on the [[X]] wheel (see [Combat and abilities](wiki:controls#combat-and-abilities)).

## The full key table {#the-full-key-table}

### Moving and the basics {#moving-and-the-basics}

These are the vanilla defaults, apart from Advancements (now on the [[U]] wheel, because [[L]] is the journal) and the creative hotbar keys.

| Key | Action |
|---|---|
| [[W]] [[A]] [[S]] [[D]] | Walk |
| [[Space]] | Jump |
| [[Left Shift]] | Sneak (also Carry, see below) |
| [[Left Ctrl]] | Sprint (also boosts a Soul Elytra) |
| [[Right Ctrl]] | Crawl ([Crawl (Fabric/NeoForge)](wiki:mods/crawl-fabric-neoforge)) |
| [[E]] | Inventory |
| [[Q]] | Drop item |
| [[F]] | Swap main hand and off hand |
| [[1]] to [[9]] | Hotbar slots |
| Left mouse button | Attack or mine |
| Right mouse button | Use or place |
| Middle mouse button | Pick block (and sort in menus, see below) |
| [[T]] | Chat |
| [[/]] | Chat with command |
| [[Tab]] | Player list |
| [[U]] | Advancements (wheel) |
| [[F5]] | Change camera perspective |
| [[F2]] | Screenshot |
| [[F11]] | Full screen |
| None | Smooth camera, spectator outlines, save and load hotbar |

Toggle versions of sneak, sprint and crawl are off in the pack's settings, so you hold those keys.

### Journal, quests and conversations {#journal-quests-and-conversations}

| Key | Action | Mod |
|---|---|---|
| [[L]] | Open the journal. In the journal it closes it again | Nytheria Quests |
| [[1]] to [[4]] | In the journal: jump to a section | Nytheria Quests |
| Arrow keys, [[Page Up]], [[Page Down]] | In the journal: turn the page of a leaf you are reading or of the book | Nytheria Quests |
| [[Up]] [[Down]] | In the journal: step along the road in the first section | Nytheria Quests |
| [[Enter]] | Skip a conversation line while no replies are offered | Nytheria Quests |
| [[1]] to [[3]] | Pick a reply in a conversation | Nytheria Quests |
| [[Up]] [[Down]] then [[Enter]] or [[Space]] | Pick a reply with the arrows | Nytheria Quests |
| [[U]] | Wheel: unpin the top, newest or all tracked quests | Nytheria Quests |
| [[U]] | Wheel: show or hide the quest tracker | [Ember's Questing](wiki:mods/ember-s-questing) |
| [[U]] | Wheel: open Wayfarer's Guide | [Wayfarer's Welcome](wiki:mod-wayfarers-welcome) |
| [[Up]] [[Down]] | Quest build preview: layer up or down (with sneak: move it away or back) | Ember's Questing |
| [[Left]] [[Right]] | Quest build preview: switch the view (with sneak: move it left or right) | Ember's Questing |
| [[Page Up]] | Quest build preview: show the missing blocks | Ember's Questing |
| [[Page Down]] | Quest build preview: rotate it | Ember's Questing |

`/nqjournal` opens the journal from chat, and right clicking the torn leaf opens it before you have found her book. A tab in your inventory opens it as well. See [The Story](wiki:the-story) and [The Quest Book](wiki:quest-book).

### Inventory, storage and recipes {#inventory-storage-and-recipes}

| Key | Action | Mod |
|---|---|---|
| [[B]] | Open your backpack | Sophisticated Backpacks |
| [[B]] | Swap to the right tool for the block or mob you look at, and run the inventory interaction upgrades | Sophisticated Backpacks |
| [[B]] | Open the bound wireless terminal | Simple Storage Remastered |
| [[B]] | Toggle restock: tops up a block stack in your main hand that has fewer than 16 from the network | Simple Storage Remastered |
| [[B]] | Highlight connected inventories through walls | Simple Storage Remastered |
| [[B]] | Open the equipped ender chest | [Accessories Remastered](wiki:mods/accessories-remastered) |
| Middle mouse | In menus, sort: a plain click sorts in creative order, [[Shift]] by quantity, [[Ctrl]] alphabetically, [[Alt]] by raw id | [Client Sort](wiki:mods/client-sort) |
| Middle mouse | In menus: sort inventory, sort backpack, sort storage | [Inventory Essentials](wiki:mods/inventory-essentials), Sophisticated Backpacks, [Sophisticated Storage (Unofficial Fabric port)](wiki:mods/sophisticated-storage-unofficial-fabric-port) |
| [[Space]] + click | Move every item of that type out of the inventory you click in | Inventory Essentials |
| [[Ctrl]]+[[Space]] + click | Move one of each item | Inventory Essentials |
| [[Shift]]+[[Ctrl]] + click | Move all items of the same type | Inventory Essentials |
| [[Shift]]+[[Ctrl]] + drop click | Drop all items of the same type | Inventory Essentials |
| [[Ctrl]] + click | Move one item instead of the stack | Inventory Essentials |
| [[Shift]] + move the mouse over items | Quick-transfer them without clicking each | Inventory Essentials |
| None | Backpack upgrade toggles 1 to 5, restock and dump to container | Sophisticated Backpacks, Inventory Essentials |
| None | Open accessories screen | [Accessories Remastered](wiki:mods/accessories-remastered) |
| None | Use spyglass accessory, open selection widget | Accessorify |
| [[I]] | Open or close the Aether accessories inventory | [The Aether](wiki:mods/the-aether) |

Mouse Tweaks adds drag and scroll tweaks and has no key. The storage network keys are explained on [Simple Storage](wiki:mod-simple-storage). Inventory Essentials' bulk moves are on in the pack: the clicks above are its settings, not guesses.

The recipe viewer [EMI Remastered](wiki:mods/emi-remastered) keeps its keys in its own config (more on [EMI Remastered](wiki:mod-emi-remastered)):

| Key | Action in EMI |
|---|---|
| [[R]] or left click on an item | Show recipes |
| [[U]] or right click on an item | Show uses |
| [[A]] | Favourite an item |
| [[I]] | Open the item info screen |
| [[T]] | Open the tag browser |
| [[Ctrl]]+[[O]] | Hide or show the panel |
| [[Ctrl]]+[[F]] | Focus the search box |
| [[Ctrl]]+[[C]] | Copy the recipe |
| [[Backspace]] | Go back |
| Left click on a recipe | Craft one |
| [[Shift]] + left click on a recipe | Craft all |

### Mining, building and carrying {#mining-building-and-carrying}

Build modes, undo and the modifier menu are explained on [Effortless Building](wiki:mod-effortless-building).

| Key | Action | Mod |
|---|---|---|
| [[`]] (hold) | Ultimine: mine connected blocks, up to 32 | FTB Ultimine |
| Ultimine key + sneak | Open the shape menu | FTB Ultimine |
| Scroll wheel, or [[Up]] / [[Down]], while the Ultimine key is held | Change the Ultimine shape | FTB Ultimine |
| Sneak while you chop a log | Fell one log, not the whole tree | [FallingTree](wiki:mods/fallingtree) |
| [[Left Alt]] (hold) | Build-mode radial menu | [Effortless Building Expanded](wiki:mods/effortless-building-expanded) |
| [[Ctrl]] + [[[]] | Undo a build. The mod only reacts while Ctrl is held | Effortless Building Expanded |
| [[Ctrl]] + [[]]] | Redo a build | Effortless Building Expanded |
| [[\]] | Wheel: build modifier menu, build mode on or off, previous build mode, player settings | Effortless Building Expanded |
| [[\]] | Wheel: toggle reach-around placement | [Bridging Mod](wiki:mods/bridging-mod) |
| [[Left Shift]] | Carry a block entity, animal or player (shares the key with sneak) | [Carry On](wiki:mods/carry-on) |

Using Ultimine again and again adds a cooldown: none for uses 1 to 10, then 1 second (11 to 20), 2 seconds (21 to 40) and 5 seconds from use 41. A pause of 30 seconds resets the count.

#### The Ultimine key {#ultimine-key}

The pack puts Ultimine on the backtick key [[`]], left of [[1]]. That is the mod's own default. On a German keyboard the same key is labelled `^`. Hold it while you mine.

The two Ultimine shape keys ("Cycle to Next Shape" and "Cycle to Previous Shape") have no default key. The pack sets Ultimine to at most 32 blocks per use, with a tool in hand, and it stops when the tool has 2 durability left. FallingTree fells up to 150 logs. Both are described on [Caves, Ores & Mining](wiki:caves-and-ores).

### Combat and abilities {#combat-and-abilities}

| Key | Action | Mod |
|---|---|---|
| Left mouse button | Attack. Swings hit in an arc and chain into combos | [Better Combat \[Fabric & Forge\]](wiki:mods/better-combat-fabric-forge) |
| Right mouse button | Block with a shield. Also fires a Simply Swords ability while its key is unbound | Minecraft, [Simply Swords \[Fabric & Forge\]](wiki:mods/simply-swords-fabric-forge) |
| None | Feint (cancel an attack), toggle "mine with weapons" | Better Combat |
| None | Use mainhand weapon ability, use offhand weapon ability | Simply Swords |
| [[H]] | Toggle Charm of Shrinking, toggle Charm of Sinking, toggle Night Vision Goggles, toggle Scarf of Invisibility, toggle Universal Attractor | [Artifacts Remastered](wiki:mods/artifacts-remastered) |
| None | Activate Helium Flamingo. Without a key it uses the sprint key | Artifacts Remastered |
| [[X]] | Cataclysm helmet ability, chestplate ability, boots ability | [L_Ender's Cataclysm](wiki:mods/l-ender-s-cataclysm) |
| None | Cataclysm Ability (the main ability of a weapon or armor piece) | L_Ender's Cataclysm |
| [[X]] | Twilight Forest: swap hotbar, cycle the maps stored in an item display | [The Twilight Forest](wiki:mods/the-twilight-forest) |
| [[H]] | Twilight Forest: see the red thread with goggles | The Twilight Forest |
| None | Twilight Forest: zoom with goggles | The Twilight Forest |
| [[G]] | Dragon fire breath (fires together with the sword inspect) | [AdventureZ](wiki:mods/adventurez) |
| [[H]] | Open the Toggle Enchantments menu | [Enchanter's Toolkit](wiki:mods/enchanter-s-toolkit) |
| [[H]] (in a menu) | Change the enchantment view in tooltips | Enchanter's Toolkit |
| [[Home]] [[End]] [[Page Up]] [[Page Down]] | In a menu: scroll a long enchantment tooltip to the top, bottom, up or down | Enchanter's Toolkit |
| [[R]] (hold) | Open the quiver | [Supplementaries](wiki:mods/supplementaries) |
| None | Punchy: Inspect | [Punchy! - First person animations](wiki:mods/punchy-first-person-animations) |
| [[G]] | Punchy: sword inspect animation | Punchy |
| [[F8]] | Open the Punchy menu (wheel) | Punchy |

:::note Cataclysm armor abilities are on X
The helmet, chestplate and boots abilities sit on the [[X]] wheel. The general "Cataclysm Ability" action has no key. Bind it under **Key Binds** (search "Cataclysm") if you need it. Free keys are listed in [Unbound by default](wiki:controls#unbound-by-default).
:::

### Mounts and dimension gear {#mounts-and-dimension-gear}

Dragon taming, breeding and riding are on [Dragon Mounts](wiki:mod-dragon-mounts-fabric).

| Key | Action | Mod |
|---|---|---|
| [[Space]] | Dragon mount: ascend (it is the jump key) | [Dragon Mounts Fabric (Unofficial Port)](wiki:mods/dragon-mounts-fabric-unofficial-port) |
| [[Z]] (hold) | Dragon mount: descend | Dragon Mounts |
| [[Z]] (hold) | Dragon fly down | [AdventureZ](wiki:mods/adventurez) |
| [[F6]] | Dragon mount: toggle camera-driven flight ("Flight Commands") | Dragon Mounts |
| [[Space]] | Activate the Gravitite jump (Aether) and fly with Magma Wings (Astral Dimension) | The Aether, [Astral Dimension](wiki:mods/astral-dimension) |
| [[H]] | Toggle invisibility (Aether) | The Aether |
| [[Y]] (hold) | Use the Sculk Transmitter | [Deeper and Darker](wiki:mods/deeper-and-darker) |
| [[Left Ctrl]] | Boost the Soul Elytra | Deeper and Darker |

### Maps, waypoints and teams {#maps-waypoints-and-teams}

| Key | Action | Mod |
|---|---|---|
| [[M]] | Open the world map | [Xaero's World Map](wiki:mods/xaero-s-world-map) |
| [[N]] | Wheel: new waypoint, quick waypoint, waypoint screen, switch waypoint set | [Xaero's Minimap](wiki:mods/xaero-s-minimap) |
| [[N]] | Wheel: minimap zoom in and out, manual cave mode | Xaero's Minimap |
| [[,]] (hold) | Enlarge the minimap | Xaero's Minimap |
| [[O]] | Wheel: minimap on or off, in-world waypoints, chunk claims, light overlay | Xaero's mods |
| [[F8]] | Minimap settings (wheel) | Xaero's Minimap |
| [[Right Shift]] | Quick manual confirmation in the map screens | Xaero's mods |
| [[P]] | Social interactions | Minecraft |
| [[P]] | Team screen | FTB Teams |
| [[P]] | Parties and claims menu, and the claims hub | Open Parties and Claims |
| None | World map settings, slime chunks, chunk grid, entity radar, on-map waypoints, tracked players and the other map extras | Xaero's mods |

Maps are explained on [Exploration & Travel](wiki:exploration-and-travel#maps), and parties and claims on [Claims & Parties](wiki:multiplayer#claims-and-parties).

### Voice chat {#voice-chat}

Seven voice chat actions live on [[J]], so the key is a wheel: hold it and pick.

| Action on the wheel | What it does |
|---|---|
| Voice Chat Menu | Opens the voice chat screen |
| Group Management | Create, join and leave groups |
| Voice Chat Settings | Microphone, volume and filters |
| Adjust Volumes | Volume of each player |
| Mute Microphone | Mute or unmute yourself |
| Disable Voice Chat | Turn voice chat off or on |
| Hide Voice Chat Icons | Hide the icons over players |

Push to talk is the pack's default way to speak. It has its own key, [[V]]: hold it while you talk. Whisper and Toggle Recording have no key. The pack hears you at 48 blocks and whispers reach 24. See [Play with Friends](wiki:multiplayer).

### Views, shaders and performance {#views-shaders-and-performance}

| Key | Action | Mod |
|---|---|---|
| [[K]] | Wheel: toggle shaders, shader pack selection screen | Iris Shaders |
| None | Reload shaders | Iris Shaders |
| [[C]] (hold) | Zoom | [Just Zoom](wiki:mods/just-zoom) |
| Mouse wheel while you zoom | Zoom in and zoom out | Just Zoom |
| [[G]] (in a menu) | Cycle the tab of a tooltip that has several tabs | [Simply Tooltips](wiki:mods/simply-tooltips) |
| [[O]] | Wheel: toggle your own light (dynamic lighting) | [Obscura's Dynamic Lighting](wiki:mods/obscura-s-dynamic-lighting) |
| [[O]] | Wheel: toggle item outlines | [Glintsmith](wiki:mods/glintsmith) |
| [[O]] | Wheel: Jade overlay on or off, show fluids | [Jade](wiki:mods/jade) |
| [[F8]] | Wheel: open Mod Menu, Keybind Overrides, Jade, Glintsmith, Just Zoom and Presence Footsteps settings | [Mod Menu](wiki:mods/mod-menu) and others |
| None | Update and clear the culling cache of framed blocks | [FramedBlocks Fabric](wiki:mods/framedblocks-fabric) |
| None | Toggle dynamic FPS and force unfocused mode | [Dynamic FPS](wiki:mods/dynamic-fps) |
| None | Open the dungeon configs screen | [Almanac Lib](wiki:mods/almanac-lib) |
| None | Presence Footsteps on or off, open the mod list of Configured, Jade narrate | [Presence Footsteps](wiki:mods/presence-footsteps), [Configured](wiki:mods/configured), Jade |

The [[F8]] wheel and the Keybind Overrides screen are the quickest way into a mod's settings. Performance advice is on [Performance & Shaders](wiki:performance-and-shaders).

## Unbound by default {#unbound-by-default}

These actions exist but have no key. Bind any of them in **Key Binds**. The [Controlling](wiki:mods/controlling) mod puts a search box at the top of that screen, so type the action's name.

- Accessories screen, Accessorify spyglass and selection widget
- Better Combat feint and "mine with weapons"
- Simply Swords mainhand and offhand abilities
- Cataclysm Ability (helmet, chestplate and boots are on [[X]])
- Activate Helium Flamingo (uses the sprint key while unbound)
- Twilight Forest zoom with goggles
- Ultimine next and previous shape
- Backpack upgrade toggles 1 to 5
- Inventory Essentials restock container, restock inventory and dump to container
- ClientSort fill stacks, restock and transfer
- Voice chat whisper and toggle recording
- Iris reload shaders, Dynamic FPS toggles, FramedBlocks cache keys, Entity Culling toggles
- Jade narrate, Configured, Presence Footsteps toggle, Dungeon Configs
- Punchy: Inspect
- Ember's Questing: open the quest book and its other screen keys (the journal opens the book)
- Vanilla smooth camera, spectator outlines, save and load hotbar
- Xaero's World Map settings and many map toggles of Xaero's mods

## Keyboard layouts {#keyboard-layouts}

Key names in the pack follow US key positions. The game shows the label of your own layout in the Controls screen. On a German (QWERTZ) keyboard these keys have another label:

| US key | German keyboard |
|---|---|
| [[Z]] | Y |
| [[Y]] | Z |
| [[`]] (backtick) | ^ |
| [[/]] | - |
| [[[]] | Ü |
| [[]]] | + |
| [[\]] | # |

Letters, digits, F-keys, arrows, Enter and Tab are the same on both layouts, apart from Y and Z. The right [[Alt]] key of a German keyboard is AltGr.

## Known quirks {#known-quirks}

- **K is a wheel.** The first time you press [[K]] for shaders, a wheel opens because you have never picked on that key. Pick "Toggle Shaders" once, and from then on a quick tap toggles shaders.
- **A key opens a wheel instead of acting.** That is the shared-key wheel. Hold, pick, release.
- **A hold action keeps its key on all fire.** Push to talk, zoom, Ultimine and the other hold actions each have a key of their own. If you move one onto a busy key, every action on that key fires together.

## See also {#see-also}

- [Commands](wiki:commands) - chat commands, including `/keybindoverrides`
- [Troubleshooting](wiki:troubleshooting) - keys that do not work
- [Combat & Gear](wiki:combat-and-gear) - enchanting keys and abilities in context
- [Armor & Accessories](wiki:armor-and-accessories) - what the artifact toggles do
- [Performance & Shaders](wiki:performance-and-shaders) - shader keys and settings
