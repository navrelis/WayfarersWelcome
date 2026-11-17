---
title: Controls
slug: controls
section: Guides
summary: Every key of a fresh install in one searchable table, grouped by what you want to do, plus how the Polybind wheels work and which keys you have to bind yourself.
---
Nytheria ships its own key layout. When several mods want the same key, [Polybind](wiki:mods/polybind) turns that key into a small wheel instead of letting one mod win. This page lists every key a fresh install has, grouped by purpose. Use the search box of the site (or [[Ctrl]]+[[F]] in your browser) to find an action by name.

If you changed a key yourself, your choice stays. The pack only sets keys you never touched, and a later pack update only reaches keys that are still untouched. On the first launch the game keeps a backup of your old settings as `options.txt.polybind-backup`.

## The keys you need first {#the-keys-you-need-first}

| Key | Action | Mod |
|---|---|---|
| [[L]] | Open the journal (press it again to close it) | [Nytheria Quests](wiki:mods/nytheria-quests) |
| [[M]] | World map | [Xaero's World Map](wiki:mods/xaero-s-world-map) |
| [[K]] | Shaders on or off (a shared key, see below) | [Iris Shaders](wiki:mods/iris-shaders) |
| [[H]] | Ability wheel: artifacts, Twilight Forest actions, dragon fire | several |
| [[B]] | Backpack, storage terminal and restock (wheel) | [Sophisticated Backpacks (Unofficial Fabric port)](wiki:mods/sophisticated-backpacks-unofficial-fabric-port), [Obscura's Simple Storage](wiki:mods/obscura-s-simple-storage) |
| [[P]] | Social screen, teams, parties and claims (wheel) | Minecraft, [FTB Teams (Fabric)](wiki:mods/ftb-teams-fabric), [Open Parties and Claims: Team Claims](wiki:mods/open-parties-and-claims-team-claims) |
| [[R]] (on an item in your inventory) | Show its recipes | [EMI Remastered](wiki:mods/emi-remastered) |
| [[T]] | Chat. Type the `/` of a command yourself | Minecraft |
| World 2 (hold) | Ultimine: mine a whole vein or tree. US keyboards must rebind it | [FTB Ultimine (Fabric)](wiki:mods/ftb-ultimine-fabric) |

:::note The slash key does not open chat
The pack unbinds the vanilla "chat with command" key and the vanilla Advancements key. That frees [[/]] for voice chat. Press [[T]] for chat and type the slash yourself. Advancements has no key by default, so bind one in Key Binds if you want it.
:::

## Polybind wheels {#polybind-wheels}

Minecraft lets only one action win a key. Polybind lifts that limit. A key that carries two or more actions works in one of three modes, and the pack default is the wheel.

1. **Hold** the key for a moment (the wheel opens after 180 milliseconds).
2. **Move the mouse** to the action you want and let go of the key. Only that action fires.
3. From then on a quick **tap** repeats your last pick without showing the wheel. A key you have never picked on opens the wheel straight away.

A wheel shows up to eight actions per page. Scroll to change the page, press [[1]] to [[8]] to pick an action, and press [[Esc]] or the right mouse button to cancel. Polybind remembers your pick for every key.

| Mode | What happens |
|---|---|
| Wheel | The behaviour above. This is the pack default |
| All fire | Every action on the key fires once at the same time |
| Vanilla | Polybind leaves the key alone and the usual single-winner rule applies |

A wheel key acts like "all fire" when no wheel can be shown: a screen is open, you are not in a world, or only one action is left on the key. Keys that carry an action which must be held down do not open a wheel on their own. In the pack these are attack, use, the four walking keys, jump, sneak and sprint, so [[Space]], [[Left Shift]] and [[Left Ctrl]] fire all their actions together.

To change a mode, or to untick an action you do not want on a wheel, press the **Polybind...** button in the Key Binds screen, type `/polybind`, or bind the "Open Polybind" key (it has no key by default).

:::tip Make an action your own
A key with a single action never opens a wheel. Rebind one action of a busy key to a free key if you want it back on a plain press.
:::

The full story of modes and pack defaults is on [Polybind](wiki:mod-polybind).

### Shared keys at a glance {#shared-keys-at-a-glance}

These keys carry more than one action in a fresh install, counted from the pack's key list.

| Key | Actions | What is on it |
|---|---:|---|
| [[H]] | 12 | Six artifact actions, four Twilight Forest actions, AdventureZ dragon fire breath, Enchanter's Toolkit enchantment view |
| [[/]] | 8 | The voice chat actions |
| Middle mouse | 5 | Pick block and four sort actions |
| [[B]] | 4 | Open backpack, open terminal, toggle restock, highlight connected inventories |
| [[P]] | 4 | Social interactions, FTB Teams, Open Parties and Claims menu and hub |
| [[]]] | 3 | Undo and redo (with [[Ctrl]] held), world map settings |
| [[K]] | 3 | Toggle shaders, Toggle Enchantments, Open Dungeon Configs |
| [[V]] | 3 | Aether invisibility, Sculk Transmitter, Quiver |
| [[Space]] | 3 | Jump, Gravitite jump, Magma Wings (fire together) |
| [[R]] | 2 | Reach-around placement, reload shaders |
| [[G]] | 2 | Cycle tooltip tab, Punchy sword inspect (one of its two animations) |
| [[N]] | 2 | New waypoint, waypoint screen |
| [[Num Plus]] | 2 | Quick waypoint, build modifier menu |
| [[Left Shift]] | 2 | Sneak and Carry (fire together) |
| [[Left Ctrl]] | 2 | Sprint and Soul Elytra boost (fire together) |

The middle mouse button is a wheel in the world and fires every action while a screen is open. In an inventory it therefore picks the block under the cursor and sorts together.

## The H ability key {#the-h-ability-key}

[[H]] is the shared ability key of the pack. Twelve actions sit on it, and it opens the Polybind wheel when you hold it. Tap it to repeat your last pick. This is why an artifact toggle or a Twilight Forest action has no key of its own in the Key Binds list: it is on H.

| Source | Actions on H | Count |
|---|---|---:|
| [Artifacts Remastered](wiki:mods/artifacts-remastered) | Toggle Charm of Shrinking, toggle Charm of Sinking, activate Helium Flamingo, toggle Night Vision Goggles, toggle Scarf of Invisibility, toggle Universal Attractor | 6 |
| [The Twilight Forest](wiki:mods/the-twilight-forest) | Zoom with goggles, see the red thread with goggles, swap hotbar, cycle the maps stored in an item display | 4 |
| [AdventureZ](wiki:mods/adventurez) | Dragon fire breath | 1 |
| [Enchanter's Toolkit](wiki:mods/enchanter-s-toolkit) | Change the enchantment view in tooltips | 1 |

What the artifacts do is on [Artifacts Remastered](wiki:mod-artifacts-remastered), and the enchantment view on [Enchanter's Toolkit](wiki:mod-enchanter-s-toolkit). The Cataclysm abilities are not on H. The pack leaves them without a key, so bind them yourself (see [Unbound by default](wiki:controls#unbound-by-default)).

## The full key table {#the-full-key-table}

### Moving and the basics {#moving-and-the-basics}

These are the vanilla defaults. The pack changes only chat-with-command and Advancements.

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
| Middle mouse button | Pick block (and sort, see below) |
| [[T]] | Chat |
| [[Tab]] | Player list |
| [[F5]] | Change camera perspective |
| [[F2]] | Screenshot |
| [[F11]] | Full screen |
| None | Chat with command, Advancements, smooth camera, spectator outlines, save and load hotbar |

Toggle versions of sneak, sprint and crawl are off in the pack's settings, so you hold those keys.

### Journal, quests and conversations {#journal-quests-and-conversations}

| Key | Action | Mod |
|---|---|---|
| [[L]] | Open the journal. In the journal it closes it again | Nytheria Quests |
| [[1]] to [[5]] | In the journal: jump to a section. The fifth only exists when the quest book is installed | Nytheria Quests |
| Arrow keys, [[Page Up]], [[Page Down]] | In the journal: turn the page of a leaf you are reading or of the book | Nytheria Quests |
| [[Up]] [[Down]] | In the journal: step along the road in the first section | Nytheria Quests |
| [[Enter]] | Skip a conversation line while no replies are offered | Nytheria Quests |
| [[1]] to [[3]] | Pick a reply in a conversation | Nytheria Quests |
| [[Up]] [[Down]] then [[Enter]] or [[Space]] | Pick a reply with the arrows | Nytheria Quests |

`/nqjournal` opens the journal from chat, and right clicking the torn leaf opens it before you have found her book. A tab in your inventory opens it as well. See [The Story](wiki:the-story) and [The Quest Book](wiki:quest-book).

### Inventory, storage and recipes {#inventory-storage-and-recipes}

| Key | Action | Mod |
|---|---|---|
| [[B]] | Open your backpack | Sophisticated Backpacks |
| [[B]] | Open the bound wireless terminal | Obscura's Simple Storage |
| [[B]] | Toggle restock: tops up a block stack in your main hand that has fewer than 16 from the network | Obscura's Simple Storage |
| [[B]] | Highlight connected inventories through walls | Obscura's Simple Storage |
| Middle mouse | Sort: a plain click sorts in creative order, [[Shift]] by quantity, [[Ctrl]] alphabetically, [[Alt]] by raw id | [Client Sort](wiki:mods/client-sort) |
| Middle mouse | Sort inventory, sort backpack, sort storage | [Inventory Essentials](wiki:mods/inventory-essentials), Sophisticated Backpacks, [Sophisticated Storage (Unofficial Fabric port)](wiki:mods/sophisticated-storage-unofficial-fabric-port) |
| [[Space]] + click | Move every item of that type out of the inventory you click in | Inventory Essentials |
| [[Ctrl]]+[[Space]] + click | Move one of each item | Inventory Essentials |
| [[Shift]]+[[Ctrl]] + click | Move all items of the same type | Inventory Essentials |
| [[Shift]]+[[Ctrl]] + drop click | Drop all items of the same type | Inventory Essentials |
| [[Ctrl]] + click | Move one item instead of the stack | Inventory Essentials |
| [[Shift]] + move the mouse over items | Quick-transfer them without clicking each | Inventory Essentials |
| None | Backpack upgrade toggles 1 to 5, tool swap, inventory interaction, restock and dump to container | Sophisticated Backpacks, Inventory Essentials |
| None | Open accessories screen | [Accessories](wiki:mods/accessories) |
| None | Open equipped ender chest, use spyglass accessory, open selection widget | [Accessorify](wiki:mods/accessorify) |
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
| World 2 (hold) | Ultimine: mine connected blocks, up to 32 | FTB Ultimine |
| Ultimine key + sneak | Open the shape menu | FTB Ultimine |
| Scroll wheel, or [[Up]] / [[Down]], while the Ultimine key is held | Change the Ultimine shape | FTB Ultimine |
| Sneak while you chop a log | Fell one log, not the whole tree | [FallingTree](wiki:mods/fallingtree) |
| [[R]] | Toggle reach-around placement | [Bridging Mod](wiki:mods/bridging-mod) |
| [[Left Alt]] | Build-mode radial menu | [Sophisticated Building](wiki:mods/effortless-building-sophisticated-enhanced-fork) |
| [[Num Plus]] | Build modifier menu | Sophisticated Building |
| [[Ctrl]] + [[]]] | Undo and redo a build. The mod only reacts while Ctrl is held, and the pack puts both on this one key, so it is a wheel (with the map settings). The mod's own keys are [[Ctrl]]+[[Z]] and [[Ctrl]]+[[Y]] | Sophisticated Building |
| [[Left Shift]] | Carry a block entity, animal or player (shares the key with sneak) | [Carry On](wiki:mods/carry-on) |
| None | Previous build mode, toggle disabled build mode, player settings | Sophisticated Building |

#### The Ultimine key {#ultimine-key}

The pack puts Ultimine on the key Minecraft lists as "World 2". That is the extra key on ISO keyboards, left of the [[Y]] or [[Z]] key. On a German keyboard it is the [[<]] key. American keyboards do not have it.

:::warning US keyboards need a rebind
If your keyboard has no World 2 key, open **Options > Controls > Key Binds**, search for "Ultimine" and bind another key. The mod's own default is the grave accent, [[`]], which is free in the pack.
:::

The two Ultimine shape keys ("Cycle to Next Shape" and "Cycle to Previous Shape") have no default key. The pack sets Ultimine to at most 32 blocks per use, with a tool in hand, and it stops when the tool has 2 durability left. FallingTree fells up to 150 logs. Both are described on [Caves, Ores & Mining](wiki:caves-and-ores).

### Combat and abilities {#combat-and-abilities}

| Key | Action | Mod |
|---|---|---|
| Left mouse button | Attack. Swings hit in an arc and chain into combos | [Better Combat \[Fabric & Forge\]](wiki:mods/better-combat-fabric-forge) |
| Right mouse button | Block with a shield. Also fires a Simply Swords ability while its key is unbound | Minecraft, [Simply Swords \[Fabric & Forge\]](wiki:mods/simply-swords-fabric-forge) |
| None | Feint (cancel an attack), toggle "mine with weapons" | Better Combat |
| None | Use mainhand weapon ability, use offhand weapon ability | Simply Swords |
| [[H]] | Toggle Charm of Shrinking, toggle Charm of Sinking, activate Helium Flamingo, toggle Night Vision Goggles, toggle Scarf of Invisibility, toggle Universal Attractor | [Artifacts Remastered](wiki:mods/artifacts-remastered) |
| [[H]] | Dragon fire breath | [AdventureZ](wiki:mods/adventurez) |
| [[H]] | Twilight Forest: zoom with goggles, see the red thread with goggles, swap hotbar, cycle maps in an item display | [The Twilight Forest](wiki:mods/the-twilight-forest) |
| [[H]] | Change enchantment view in tooltips | [Enchanter's Toolkit](wiki:mods/enchanter-s-toolkit) |
| [[K]] | Open the Toggle Enchantments menu | Enchanter's Toolkit |
| [[Home]] [[End]] [[Page Up]] [[Page Down]] | Scroll a long enchantment tooltip to the top, bottom, up or down | Enchanter's Toolkit |
| [[V]] | Open the quiver (wheel) | [Supplementaries](wiki:mods/supplementaries) |
| None | Cataclysm ability, helmet ability, chestplate ability, boots ability | [L_Ender's Cataclysm](wiki:mods/l-ender-s-cataclysm) |
| None | Dragon fly down | AdventureZ |
| None | Punchy: Inspect | [Punchy! - First person animations](wiki:mods/punchy-first-person-animations) |
| [[G]] | Punchy: sword inspect animation | Punchy |
| [[F8]] | Open the Punchy menu | Punchy |

:::warning The Cataclysm ability keys are unbound
The pack leaves all four Cataclysm armor and weapon ability actions without a key. Bind them under **Key Binds** (search "Cataclysm") before you rely on them. Free keys that you can use are listed in [Unbound by default](wiki:controls#unbound-by-default).
:::

### Mounts and dimension gear {#mounts-and-dimension-gear}

Dragon taming, breeding and riding are on [Dragon Mounts](wiki:mod-dragon-mounts-fabric).

| Key | Action | Mod |
|---|---|---|
| [[Space]] | Dragon mount: ascend (it is the jump key) | [Dragon Mounts Fabric (Unofficial Port)](wiki:mods/dragon-mounts-fabric-unofficial-port) |
| [[Z]] | Dragon mount: descend | Dragon Mounts |
| [[F6]] | Dragon mount: toggle camera-driven flight ("Flight Commands") | Dragon Mounts |
| [[Space]] | Activate the Gravitite jump (Aether) and fly with Magma Wings (Astral Dimension) | The Aether, [Astral Dimension](wiki:mods/astral-dimension) |
| [[V]] | Toggle invisibility (Aether) | The Aether |
| [[V]] | Use the Sculk Transmitter | [Deeper and Darker](wiki:mods/deeper-and-darker) |
| [[Left Ctrl]] | Boost the Soul Elytra | Deeper and Darker |

### Maps, waypoints and teams {#maps-waypoints-and-teams}

| Key | Action | Mod |
|---|---|---|
| [[M]] | Open the world map | [Xaero's World Map](wiki:mods/xaero-s-world-map) |
| [[N]] | New waypoint, or the waypoint screen (wheel) | [Xaero's Minimap](wiki:mods/xaero-s-minimap) |
| [[Num Plus]] | Quick waypoint (wheel with the build modifier menu) | Xaero's Minimap |
| [[Up]] [[Down]] | Minimap zoom in and out | Xaero's Minimap |
| [[Left]] | Enlarge the minimap | Xaero's Minimap |
| [[Right]] | Show or hide the minimap | Xaero's Minimap |
| [[]]] | Open the map settings (a wheel with build undo and redo) | Xaero's World Map |
| [[Right Shift]] | Quick manual confirmation in the map screens | Xaero's mods |
| [[P]] | Social interactions | Minecraft |
| [[P]] | Team screen | FTB Teams |
| [[P]] | Parties and claims menu, and the claims hub | Open Parties and Claims |
| None | The toggles for waypoints, slime chunks, chunk grid, light overlay, entity radar, claims and the other map extras | Xaero's mods |

Maps are explained on [Exploration & Travel](wiki:exploration-and-travel#maps), and parties and claims on [Claims & Parties](wiki:multiplayer#claims-and-parties).

### Voice chat {#voice-chat}

All eight voice chat actions live on [[/]], so the key is a wheel: hold it and pick.

| Action on the wheel | What it does |
|---|---|
| Voice Chat Menu | Opens the voice chat screen |
| Group Management | Create, join and leave groups |
| Voice Chat Settings | Microphone, volume and filters |
| Adjust Volumes | Volume of each player |
| Mute Microphone | Mute or unmute yourself |
| Disable Voice Chat | Turn voice chat off or on |
| Hide Voice Chat Icons | Hide the icons over players |
| Push to Talk | Talks only while the key is held, which a wheel cannot do (see below) |

Push to talk is the pack's default way to speak, and it only works while you hold the key. A key on a wheel cannot be held, so bind **Push to Talk** to a key of its own in Key Binds. The pack hears you at 48 blocks and whispers reach 24. See [Play with Friends](wiki:multiplayer).

### Views, shaders and performance {#views-shaders-and-performance}

| Key | Action | Mod |
|---|---|---|
| [[K]] | Toggle shaders (wheel with Toggle Enchantments and Dungeon Configs) | Iris Shaders |
| [[O]] | Shader pack selection screen | Iris Shaders |
| [[R]] | Reload shaders (wheel with reach-around) | Iris Shaders |
| [[C]] (hold) | Zoom | [Just Zoom](wiki:mods/just-zoom) |
| Mouse side buttons 9 and 10 | Zoom in and zoom out | Just Zoom |
| [[G]] | Cycle the tab of a tooltip that has several tabs | [Simply Tooltips](wiki:mods/simply-tooltips) |
| [[F9]] | Update the culling cache of framed blocks | [FramedBlocks Fabric](wiki:mods/framedblocks-fabric) |
| [[F10]] | Open the Presence Footsteps settings | [Presence Footsteps](wiki:mods/presence-footsteps) |
| [[J]] | Punchy sword inspect (the second animation) | Punchy |
| [[K]] | Open the dungeon configs screen | [Almanac Lib](wiki:mods/almanac-lib) |
| None | Toggle dynamic FPS and force unfocused mode | [Dynamic FPS](wiki:mods/dynamic-fps) |
| None | Toggle your own light (dynamic lighting) | [Obscura's Dynamic Lighting](wiki:mods/obscura-s-dynamic-lighting) |
| None | Toggle item outlines, open Glintsmith settings | [Glintsmith](wiki:mods/glintsmith) |
| None | Jade overlay, config, fluid and narrate keys | [Jade](wiki:mods/jade) |
| None | Open Mod Menu, open the mod list of Configured | [Mod Menu](wiki:mods/mod-menu), [Configured](wiki:mods/configured) |

The Mod Menu and the Polybind screen are the quickest way into a mod's settings. Performance advice is on [Performance & Shaders](wiki:performance-and-shaders).

## Unbound by default {#unbound-by-default}

These actions exist but have no key. Bind any of them in **Key Binds**. The [Controlling](wiki:mods/controlling) mod puts a search box at the top of that screen, so type the action's name.

- Accessories screen, Accessorify ender chest, spyglass and selection widget
- Better Combat feint and "mine with weapons"
- Simply Swords mainhand and offhand abilities
- Cataclysm ability, helmet, chestplate and boots abilities
- AdventureZ dragon fly down
- Ultimine next and previous shape
- Backpack upgrade toggles 1 to 5, tool swap and inventory interaction
- Inventory Essentials restock container, restock inventory and dump to container
- ClientSort fill stacks, restock and transfer
- Dynamic FPS toggles, Jade keys, Mod Menu, Configured, Glintsmith, Presence Footsteps toggle
- Punchy: Inspect
- Open Polybind
- Vanilla advancements, chat with command, smooth camera, spectator outlines
- Many map toggles of Xaero's mods

## Keyboard layouts {#keyboard-layouts}

Key ids in the pack follow US key positions. The game shows the label of your own layout in the Controls screen.

| Key id | US keyboard | German (QWERTZ) keyboard |
|---|---|---|
| World 2 | does not exist | the extra key left of Y: `<` `>` `|` |
| Slash | `/` | the same physical key, labelled `-` |
| Right bracket | `]` | the same physical key, labelled `+` |
| Y and Z | Y, Z | the two physical keys swap their labels |

Letters, digits, F-keys, arrows, Enter and Tab are the same on both layouts, apart from Y and Z. The right [[Alt]] key of a German keyboard is AltGr.

## Known quirks {#known-quirks}

- **K is a wheel.** The first time you press [[K]] for shaders, a wheel opens because you have never picked on that key. Pick "Toggle Shaders" once, and from then on a quick tap toggles shaders.
- **A key opens a wheel instead of acting.** That is the shared-key wheel. Hold, pick, release.
- **Push to talk does not work on the slash key.** See the voice chat section.
- **Jade has no key** in this pack by default.

## See also {#see-also}

- [Commands](wiki:commands) - chat commands, including `/polybind`
- [Troubleshooting](wiki:troubleshooting) - keys that do not work
- [Combat & Gear](wiki:combat-and-gear) - enchanting keys and abilities in context
- [Armor & Accessories](wiki:armor-and-accessories) - what the artifact toggles do
- [Performance & Shaders](wiki:performance-and-shaders) - shader keys and settings
