---
title: EMI Remastered
slug: mod-emi-remastered
section: Mods
summary: The one recipe viewer of Nytheria. Look up how to make anything and what it is used for, and see where items come from: chests, mobs, ores, trades, biomes and structures.
---
EMI Remastered is the recipe book of the whole pack. Hover any item, press [[R]] and it shows you how to make it. Press [[U]] and it shows what the item is used for. Press [[I]] and it tells you where to find it in the world.

It is a Fabric mod for Minecraft 1.21.1 by Navrelis. It is built on **EMI 1.1.24 by Emi** and carries **seven popular EMI add-ons inside the same jar**. Nytheria ships one jar, `EMIRemastered-1.21.1-2.1.0-Fabric.jar` (version 2.1.0+1.21.1), instead of eight. The mod id is still `emi`, so other mods that talk to EMI keep working.

## Why Nytheria uses it {#why-nytheria-uses-it}

A pack with about 400 mods has thousands of items. Nobody can know every recipe, and a recipe book is the fastest way to stop guessing. Nytheria uses EMI Remastered because:

- It is the **only recipe viewer** in the pack. There is no JEI and no REI, so there is one book and one set of keys to learn.
- It also answers "where do I find this?". Loot, ores, mob drops, villager trades, biomes and structures all have pages, not just crafting recipes.
- It is lighter than EMI plus seven add-ons, because the add-ons share one config and one reload.
- Its Item Info page and its search by source (`~`) turn the whole pack into something you can browse.

Other mods plug into it too. For example, the terminals of [Simple Storage Remastered](wiki:mods/simple-storage-remastered-tom-s-simple-storage-fork) have EMI recipe transfer, and you can drag items from EMI into its filter slots. See [Simple Storage](wiki:mod-simple-storage).

## The keys {#the-keys}

Hover an item (in EMI's list, in a recipe, in your inventory, or on an Item Info page) and press the key. The defaults below are what the pack uses. Every key can be changed in EMI's config screen.

| To do this | Key |
|---|---|
| Show how an item is made (the **Recipes** tab) | [[R]] or left click on the item |
| Show what an item is used for (the **Uses** tab) | [[U]] or right click on the item |
| Open **Item Info**: how to get it, what it is used for, details | [[I]] |
| Open a mob, biome or structure page | [[R]] on its spawn egg, icon or stack |
| Open the tag browser (the tag, or the tags of the item) | [[T]] |
| Show all recipes | [[Ctrl]]+[[Y]] |
| Favourite an item | [[A]] |
| Go back to the previous EMI page | [[Backspace]] |
| Focus the search bar | [[Ctrl]]+[[F]] |
| Show or hide EMI | [[Ctrl]]+[[O]] |
| Copy the hovered recipe as text (hold [[Shift]] for JSON) | [[Ctrl]]+[[C]] on EMI's recipe screen |

Some keys have no default: clear search, forward, show a recipe tree for a stack, and pin the sidebar. You can bind them in EMI's config screen under **Binds**, and the other keys are in the same place. The wider key list of the pack is on [Controls](wiki:controls).

:::tip Left click and right click
In EMI's item list, a left click on an item is the same as [[R]] and a right click is the same as [[U]]. If you only remember two things, remember those.
:::

## How to look things up {#how-to-look-things-up}

### How to find out how to make something {#how-to-find-out-how-to-make-something}

1. Open your inventory or any container. EMI shows its panels next to the screen.
2. Type part of the item's name into the search bar, or find the item in the list.
3. Click the item, or hover it and press [[R]].
4. Read the recipe. Use the tabs and arrows at the top to switch between recipe types, for example crafting, smelting or a mod's machine.
5. Press [[Backspace]] to go back.

If an item has no recipes, EMI opens its **Info** page instead.

### How to find out what an item is used for {#how-to-find-out-what-an-item-is-used-for}

1. Hover the item and press [[U]], or right click it.
2. The **Uses** tab lists every recipe that takes the item as an ingredient.

### How to craft from a recipe {#how-to-craft-from-a-recipe}

When a crafting table (or another station with a recipe) is open, a recipe on EMI's screen has a fill button. It moves the ingredients from your inventory into the grid for you.

| Action | Click |
|---|---|
| Fill the ingredients for one result | Left click |
| Fill for as many results as possible | [[Shift]] and left click |
| Fill for one result and put it on the cursor | [[Ctrl]] and left click |

EMI also has "miscraft prevention" turned on, so a recipe does not shift around under your cursor while you click.

### How to plan a long craft with the recipe tree {#how-to-plan-a-long-craft-with-the-recipe-tree}

Some items need a chain of other items. On a recipe screen, press the **recipe tree** button. EMI breaks the item down into its raw materials and shows the cost.

### How to favourite items {#how-to-favourite-items}

1. Hover an item and press [[A]].
2. It appears in the **left panel**, where your favourites are kept.
3. Press [[A]] on it again to remove it.

Favourites and your lookup history are saved in `emi.json` in the game folder.

### How to see where an item comes from (Item Info) {#how-to-see-where-an-item-comes-from-item-info}

1. Hover the item and press [[I]].
2. The page has three parts:
  - **How to Get**: crafting, smelting, loot, drops, world generation, villager trades, and other sources.
  - **Used For**: what you can do with it.
  - **Details**: fuel burn time, composting chance, advancements that use it as their icon, and tags.
3. Items that nothing in EMI produces say **No Known Source**. Those are usually creative-only items.

On the recipe screen and the Item Info screen a tab bar **Info | Recipes | Uses** switches between the three views without leaving the page.

### How to search {#how-to-search}

EMI's search bar understands more than plain text.

| Write | It finds |
|---|---|
| `bread` | items with "bread" in the name or tooltip |
| `@farmersdelight` | items from one mod |
| `#logs` | items in a tag |
| `$fire` | words in the tooltip |
| `~stronghold` | everything found in stronghold chests |
| `~cleric` | everything a cleric sells |
| `~"ore generation"` | ores that generate in the world |
| `~nosource` | items marked "No Known Source" |
| `-~crafting` | everything you cannot craft |
| `~nether ~chest` | chest loot found in the Nether |
| `a b` or `a | b` | both words, or either word |

The `~` search by source is new in EMI Remastered. A space means "and", a `\|` means "or", and a leading `-` means "not". The search bar colours `~` queries orange.

Nytheria keeps EMI's default for what plain text searches: names and tooltips, but not the mod name or tags. Use `@` and `#` for those.

## What is built in {#what-is-built-in}

EMI Remastered is EMI 1.1.24 plus these seven add-ons. Their authors are listed under [Credits](wiki:mod-emi-remastered#credits) below. Each part is a **module** with its own switch.

| Add-on (original author) | Module | What it gives you |
|---|---|---|
| EMI Loot (fzzyhmstrs) | `loot` | Categories for chest loot, block drops, mob drops, fishing, gifts, bartering and archaeology. Drop chances, conditions as icons, hints for Looting, Fortune, Silk Touch, fire and player kills, and the structures a chest is found in. A note appears when Lootr is installed, because every player gets their own loot |
| EMI Ores (Abbie) | `ores` | Pages for ore and geode generation with a height graph, biomes, your current height and the best height |
| EMIffect (Flamarine, Prismwork) | `effects` | Every status effect as an item in the list, with a description, attribute changes and where it comes from |
| EMI Enchanting (fzzyhmstrs) | `enchanting` | An Enchantment Info page: real maximum level, enchantments it cannot combine with, items it fits and where to find it |
| EMI Professions (Mrbysco, ShyNieke) | `professions` | A page per villager profession with its workstation and the real trades by level, plus the wandering trader |
| Let's Do EMI Compat (Pandaismyname1) | `letsdo` | Recipes for Let's Do mods that have no EMI support of their own, such as grape mashing, cake cutting and cooking cauldrons |
| Distraction Free Recipes (Toni, txnimc) | `distraction_free` | Hides the recipe list until you search, with a button to show it again |

Navrelis added five more modules of EMI Remastered's own:

| Module | What it gives you |
|---|---|
| `info` | The Item Info screen, the `~` search by source, the **Other Sources** category and the `/emiexport` command |
| `mobs` | A **Mob Info** page for every living mob: health, armour, attack damage, speed, where it spawns with spawn weight and group size, and a link to its drops |
| `tools` | The tag browser on [[T]] and the recipe copy on [[Ctrl]]+[[C]]. Made for pack developers |
| `stats` | A **Food** category with hunger, saturation and effects, plus food, tool, weapon and armour sections on the Item Info page |
| `world` | **Biome** pages (climate, tags, dimensions, mobs, structures, ores) and **Structure** pages (dimensions, biomes, spacing, loot) |

Mobs that have no spawn egg, such as the Ender Dragon and the Wither, are also shown in the list as the mob itself, so you can search them and open their page with [[R]].

### Hiding the recipe list {#hiding-the-recipe-list}

The Distraction Free module hides EMI's side panels until you search, so your inventory looks like vanilla. A **Show Recipes** or **Hide Recipes** button switches it. The pack's config has the panel pinned open (`distraction_free.pinned`), so it is always visible, and the **Hide Recipes** button hides it. EMI's own recipe screens always keep their panels.

## The config screen {#the-config-screen}

Open EMI's config screen with the **EMI** button next to the item list. Everything is in this one screen, including the add-on settings, which no longer have their own files. The file behind it is `config/emi.css`.

- After EMI's own groups comes a **Modules** group with one on or off switch per module. A tooltip tells you when a change takes effect: right away, after an EMI reload, or after a restart (`loot`, `ores`, `mobs` and `world`).
- The **Plugins** button next to **Presets** opens the plugin manager. It lists every EMI plugin of every mod with its load time, how many recipes and items it added, and an error marker. You can switch any plugin off there. This is the way to hide a duplicate, for example another mod's loot tab.
- Closing the screen saves and starts an EMI reload. You can also reload with [[F3]] + [[T]].

### Settings and the values Nytheria uses {#settings-and-the-values-nytheria-uses}

All twelve module switches are on, as by default. Most settings keep EMI's defaults. These are the ones you are likely to look for.

| Setting | Default | Nytheria |
|---|---|---|
| `general.cheat-mode` (give yourself items from the list) | `creative` | `false`, so the list never gives items |
| `general.index-source` | `creative` | `creative` |
| `general.help-level` | `normal` | `normal` |
| `general.search-tooltip-by-default` | `true` | `true` |
| `general.search-mod-name-by-default` | `false` | `false` |
| `general.search-tags-by-default` | `false` | `false` |
| `ui.center-search-bar` | `true` | `true` |
| `ui.recipe-book-action` | `toggle-craftables` | `toggle-craftables` |
| `ui.miscraft-prevention` | `true` | `true` |
| `ui.fluid-unit` | `liters` on Fabric | `liters` |
| `ui.recipe-tree-button` | `true` | `true` |
| `ui.left-sidebar-pages` | `favorites` | `favorites` |
| `ui.right-sidebar-pages` | `index, craftables` | `index, craftables` |
| `distraction_free.pinned` | `false` | `true` |
| `distraction_free.fade-duration` | `150` ms | `150` |
| `info.tooltip-hint` (adds the Item Info key to tooltips) | `true` | `false` |
| `info.tab-bar` | `true` | `true` |
| `info.primary-view` (what [[R]] opens) | `recipes` | `recipes` |
| `loot.split-chest-loot-by-trial` | `false` | `false` |
| `loot.chance-decimal-places` | `1` | `1` |
| `loot.structure-cache` | `true` | `true` |
| `ores.compact-biome-list` | `true` | `true` |
| `ores.biome-icons` | `5` | `5` |
| `professions.trade-rolls` | `8` | `8` |
| `mobs.compact-biome-count` | `5` | `5` |
| `mobs.eggless-in-index` | `true` | `true` |

Settings that change recipes or the item list say **Needs an EMI reload** in their tooltip.

:::note Old add-on files
The pack folder still holds files of the old add-ons, such as `emi_loot_config.toml`, `emi_ores-client.json` and `distraction_free_recipes-client.toml`. EMI Remastered does not read them. Only `config/emi.css` counts.
:::

## Playing on a server {#playing-on-a-server}

EMI Remastered runs on the client and on the server, and the **server part is optional**. Without it nearly everything works. These four modules need data only the server has:

| Module | Needs the mod on the server for |
|---|---|
| `loot` | The loot tables |
| `ores` | Ore and geode generation |
| `mobs` | Where mobs spawn |
| `world` | The structure list and their placement |

In single player you always have them. A client without the mod is not kicked. See [Running a Server](wiki:running-a-server).

## For pack makers: `/emiexport` and Other Sources {#for-pack-makers-emiexport-and-other-sources}

`/emiexport <recipes|items|sources|nosource|tags|all> [json|csv]` writes what EMI knows to `emi_export` in the game folder, for example every item that nothing produces. `/emiexport cancel` stops it. Items that are only handed out in code can be listed in `assets/<namespace>/emi_sources/*.json` of a resource pack. They then appear in the **Other Sources** category. Turtle scutes, armadillo scutes, dragon's breath and the dragon egg are built in.

## Recipes {#recipes}

EMI Remastered adds no blocks, items or crafting recipes of its own. It only shows the recipes of everything else.

## Credits {#credits}

EMI Remastered is Navrelis's merge. Navrelis asked the authors of the merged mods for permission to use and change their code.

| Part | Author | Licence |
|---|---|---|
| EMI 1.1.24 (the base) | Emi (emilyploszaj) | MIT |
| EMI Loot 0.7.9 | fzzyhmstrs, art by lxly9, ports by unilock | MIT |
| EMI Ores 1.3 | Abbie | LGPL-3.0-only for the code |
| EMIffect 2.1.5 | Flamarine and Prismwork | MIT |
| EMI Enchanting 0.1.2 | fzzyhmstrs | MIT |
| EMI Professions 1.0.3 | Mrbysco, ShyNieke | MIT |
| Let's Do EMI Compat 2.0.3 | Pandaismyname1 | MIT |
| Distraction Free Recipes 1.2.2 | Toni (txnimc) | MIT |
| Favourite remainder counts | aMelonRind | MIT |
| Biome icons of the ores module | Minecraft Fandom Wiki contributors | CC BY-NC-SA 3.0 |

The new code of the `info`, `mobs`, `tools`, `stats` and `world` modules is Navrelis's work and is MIT licensed. The source is public at [https\://github.com/navrelis/EMIRemastered](https://github.com/navrelis/EMIRemastered). More on [Credits](wiki:credits).

## FAQ {#faq}

**Do I need to install anything else?** No. The pack already contains it. If you add it to another instance, remove EMI and the seven add-on jars first. EMI Remastered declares their mod ids as its own, and a leftover jar stops the game at start-up.

**The list on the right is empty or hidden. Where did it go?** Press [[Ctrl]]+[[O]] to show EMI again. If you use the Distraction Free module with the panel unpinned, type something into the search bar or click **Show Recipes**.

**I can't give myself an item from the list.** Cheat mode is off in Nytheria. The list is for looking things up only.

**An item says "No Known Source". Is it broken?** No. It means EMI knows no recipe, drop, trade or world generation that produces it. That is normal for creative-only items.

**The loot or ore pages are missing on my server.** Those pages need EMI Remastered on the server as well. Ask the server owner to install it.

**I changed a setting and nothing happened.** Look at the tooltip of the setting. Many say **Needs an EMI reload**. Close the config screen, which starts a reload, or press [[F3]] + [[T]].

**Which key opens the recipe?** [[R]] for how to make it, [[U]] for what it is used for, [[I]] for where to get it.

## See also {#see-also}

- [Controls](wiki:controls) - all keys of the pack
- [Simple Storage](wiki:mod-simple-storage) - the Crafting Terminal and EMI
- [Keybind Overrides](wiki:mod-keybind-overrides) - when a key is shared between mods
- [Credits](wiki:credits)
