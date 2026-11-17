---
title: Fishing with Tide
slug: fishing
section: Guides
summary: Fishing with Tide 2.1.1: 102 fish, 13 rods, hooks, lines, bait, the Angling Table, the catching minigame, crates, the fishing journal, lava and void fishing, and what to cook.
---
Fishing in Nytheria is not the vanilla bobber. The [Tide](wiki:mods/tide-2) mod gives you rods you upgrade, hooks that decide where you can fish, lines and bait that tune the bite, a short minigame for every catch, crates you fish up and a journal that records every fish. This page is a child of [Farming & Cooking](wiki:farming-and-cooking) and covers the gear, every fish, the pack's settings and how to cook the catch.

## Start fishing with Tide {#start-fishing-with-tide}

You need a rod, a hook and some bait. This is the cheapest route, and it is the same order the quest chapter Rod, Line and Shore teaches (see [Quest Book](wiki:quest-book)).

1. **Craft a fishing rod.** The vanilla rod (sticks and string) works, because the pack lets Tide take over the vanilla rod. A Stone Rod (3 cobblestone and 2 string) is the first Tide rod.
2. **Craft an Angling Table.** 2 string on top, 2 copper ingots in the middle and 2 planks at the bottom. The table is where you fit a hook, a line and a bobber to a rod.
3. **Craft a Fishing Hook.** An iron nugget, a cobblestone and an iron nugget in a column. Put it on the rod at the Angling Table.
4. **Craft Bait.** One bait plant (any crop, mushroom or small flower), rotten flesh, any seeds and bone meal, shapeless. You get 4 bait. The rod tooltip says "Bait slots (right click to fill)", so right-click the bait onto the rod.
5. **Find water.** Surface fish need open water above Y 40. Underground fish need water in a cave. Lava and void fishing need a special hook (see below).
6. **Cast.** Hold right-click to cast farther and release to throw. Hold to cast is on in this pack.
7. **Win the minigame.** When a fish bites, a bar appears. According to the mod's description, you right-click when the bar is inside the coloured region to reel the fish in, and you must not let it slip away. Each fish has its own speed and strength. The result is shown as Miss, Good or Perfect Catch.
8. **Look at the catch.** Fish items have a size in centimetres (fish item sizes are set to always). Keep the first fish for your journal.

:::tip Early tip
The first-fish quest pays 16 Bait, and Lucky Bait, Magnetic Bait and a Diamond Rod are quests of their own. You never have to fish, but the chapter is a good checklist.
:::

## What Tide adds {#what-tide-adds}

Tide 2.1.1 adds 102 fish, 13 rods, 6 hooks, 5 lines, 33 bobbers and 5 kinds of bait. The 102 fish are counted from the jar's fish data: 22 freshwater, 23 saltwater, 20 underground, 11 lava and 26 void. The mod also gives the four vanilla fish (cod, salmon, tropical fish and pufferfish) fishing data, and the Fishing Journal and the Fish Satchel accept them. [Wakes](wiki:mods/wakes), which draws water wakes, is cosmetic and does not change fishing.

Every Tide fish is also a living mob with a spawn egg, and each has a bucket, so a bucket can hold a live fish ("Bucketable" in the tooltip). Whether and where fish spawn in the world without a rod has not been checked.

## What the pack changes {#what-the-pack-changes}

Tide's config sits in `config/tide/tide_server.json` and `config/tide/tide_client.json`. These are the values the pack ships.

| Setting | Value | What it means for you |
|---|---|---|
| Override vanilla rod | on | The vanilla fishing rod uses Tide's fishing too |
| Hold to cast | on | Hold right-click to cast farther |
| Rod durability multiplier | 1.0 | Normal rod wear |
| Minigame | on, difficulty x1.0 | Every catch is a short minigame |
| Third-party minigames | on | No other fishing mod is installed in the pack, so this changes nothing |
| Fish item sizes | always | Every fish item has a length |
| Bucketable fish | when living | You can bucket a live fish |
| Crate selection weight | 4.0 | Crates are one of the things the line can bring up |
| Bedrock-breaking items | on | The Chasm Eel item can eat bedrock |
| Starting journal | off | You are not given a Fishing Journal |
| Journal discovery toasts | off | No pop-up when a new fish is discovered |
| Void fishing height | Overworld Y -70, Nether Y -6, End Y 50 | Where the void starts (the world bottom plus -6 in the Overworld and Nether, Y 50 in the End) |
| Info display | top right | Where the Fish Finder shows its readout |
| Journal clock and units | AM/PM, Celsius, real date | How the journal shows time and temperature |

## Rods {#rods}

Thirteen Tide rods exist. Durability and bait slots are the values in the jar. Rods with more bait slots can carry more bait at once.

| Rod | Durability | Bait slots | Special bonus | How you get it in this pack |
|---|---:|---:|---|---|
| Stone Fishing Rod | 48 | 1 | none | Craft: 3 cobblestone and 2 string, the vanilla rod pattern with cobblestone for the sticks |
| Iron Fishing Rod | 64 | 1 | none | Smithing table: string, a vanilla or Stone rod, an iron ingot |
| Golden Fishing Rod | 36 | 2 | +1 luck | Smithing table: string, a vanilla, Stone or Iron rod, a gold ingot |
| Crystal Fishing Rod | 80 | 2 | sound when a fish bites | Smithing table: string, a vanilla, Stone, Iron or Golden rod, an amethyst shard |
| Diamond Fishing Rod | 128 | 2 | extra XP | Smithing table: string, any rod up to Crystal, a diamond |
| Netherite Fishing Rod | 512 | 2 | can fish in lava | Smithing table: netherite upgrade template, a Diamond rod, a netherite ingot |
| Midas Fishing Rod | 256 | 3 | +1 luck, can catch extra gold items | Smithing table: string, a Golden rod, a Midas Fish |
| Suncatcher | 256 | 6 | +1 luck in sunlight | Fished up as rare loot in Plains biomes |
| Rod of Resonance | 256 | 3 | shows which fish is hooked | No recipe or loot entry found |
| Prismarine Fishing Rod | 256 | 3 | +1 speed and luck in rain | No recipe or loot entry found |
| Rod of the Hero | 256 | 4 | can catch extra loot | No recipe or loot entry found |
| Blazing Fishing Rod | 256 | 4 | catches Nether fish in any lava | No recipe or loot entry found |
| Beeline | 256 | 5 | none listed | No recipe or loot entry found |

The five rods marked "No recipe or loot entry found" have no crafting recipe in the jar, no loot table entry in Tide or any other mod of the pack, and no quest reward. As far as the pack's data goes they are only available through creative mode or commands.

The Suncatcher comes from a loot entry that applies in Plains biomes. It is a rare roll next to the normal catches (weight 1.5, against 10 for surface junk and 5 for surface treasure).

The Midas rod adds a bonus roll from a gold table: gold ingots most often, then golden carrots, golden apples and gold blocks, with an enchanted golden apple or a totem of undying very rarely.

## Hooks {#hooks}

A hook decides which fish and fluids you can reach. You fit one at the Angling Table.

| Hook | Effect | Recipe |
|---|---|---|
| Fishing Hook | the plain hook | 2 iron nuggets and a cobblestone (nugget, cobblestone, nugget in a column) |
| Fiery Hook | raises the water temperature | Blaze rod and 3 iron ingots |
| Permafrost Hook | lowers the water temperature | Blue ice and 3 iron ingots |
| Twilight Hook | inverts fish time preferences | Clock and 3 iron ingots |
| Lavaproof Hook | allows fishing in lava | Gold ingot and 3 obsidian |
| Hook of the Depths | allows fishing in the void | 4 crying obsidian and a dragon breath |

The Fiery, Permafrost and Twilight recipes are all the same shape: the special item at the top right and three iron ingots in a V below it. The Lavaproof Hook is the same shape with a gold ingot on top and obsidian in the V. For the Hook of the Depths the dragon breath sits in the middle of the grid, with crying obsidian at the top right, left, right and bottom.

## Lines, bobbers and bait {#lines-bobbers-and-bait}

**Lines** change the minigame and the speed of fish. You fit one at the Angling Table.

| Line | Effect | Recipe |
|---|---|---|
| Fishing Line | none | 3 string in a column |
| Copper Line | -10% fish speed | Fishing Line between 2 copper ingots |
| Iron Line | -15% catch difficulty | Fishing Line between 2 iron ingots |
| Golden Line | -5% fish speed, +1 fishing luck | Fishing Line between 2 gold ingots |
| Diamond Line | -25% catch difficulty | Fishing Line between 2 diamonds |

**Bobbers** are cosmetic. There are 33. Each is shapeless: a slime ball, any planks and one extra item. The 16 coloured bobbers use the matching dye. The others use an apple, golden apple, enchanted golden apple, iron ingot, gold ingot, diamond, netherite ingot, amethyst shard, echo shard, chorus fruit, feather, glow lichen, nautilus shell, ender pearl, heart of the sea, grass block or a chicken (the Duck Bobber).

**Bait** goes into the rod's bait slots.

| Bait | Effect | How you get it |
|---|---|---|
| Bait | +2 fishing speed | Craft 4: bait plant, rotten flesh, seeds, bone meal (shapeless) |
| Lucky Bait | +2 fishing luck | Craft 16: 8 Bait around a rabbit's foot |
| Magnetic Bait | makes crates 5 times more likely | Craft 4: 2 Bait, 2 iron nuggets, lapis lazuli, redstone dust and prismarine crystals |
| Abyss Bait | +2 fishing speed | Craft 4 from one Pale Clubfish (a void fish of the End) |
| Incandescent Bait | +1 fishing speed | Craft 4 from one Incandescent Larva (an Overworld void fish) |

Magnetic Bait is a shaped recipe. The top row is lapis lazuli, Bait, redstone dust. The middle row is an iron nugget, Bait, an iron nugget. The prismarine crystals go at the bottom centre.

## The Angling Table and gadgets {#the-angling-table-and-gadgets}

The Angling Table (screen name: Upgrade Rod) is where you fit a hook, a line and a bobber to a rod and take them off again. Put one in your base before you fish seriously.

| Item | Recipe | What it does |
|---|---|---|
| Angling Table | 2 string, 2 copper ingots, 2 planks | Fits hooks, lines and bobbers to a rod |
| Fish Display | 8 sticks around a log | Shows a fish in your base |
| Wooden Crate | 8 wooden slabs in a ring | A crate you can place and open |
| Jelly Torch | 1 Luminescent Jellyfish or 1 Sun Emblem makes 8 | Can be placed underwater |
| Pocket Watch | clock and chain | Shows the precise time |
| Lunar Calendar | paper, ink sac, spyglass | Shows the current moon phase |
| Depth Meter | 3 iron ingots, a stick, redstone dust | Shows the depth below sea level |
| Climate Gauge | 5 glass, an iron nugget, redstone dust | Shows the biome temperature, unaffected by weather or season |
| Weather Radio | lightning rod, redstone dust, 5 copper ingots | Shows the upcoming weather |
| Fish Finder | pocket watch, lunar calendar, depth meter, climate gauge, weather radio | Shows all of that fishing information at once |
| Fish Satchel | any fish in the middle of 4 leather | Right-click to open; collects fish automatically while open |

The gadgets (Pocket Watch to Fish Finder) are the tools for timing a rare fish. The Fish Finder's readout sits in the top right of the screen.

## Where the fish live {#where-the-fish-live}

All numbers here come from the fish files in the jar. Fish are grouped like the journal groups them. Each fish also has its own speed and strength, which change the minigame.

:::note How to read the tables
- Surface fish live in water above Y 40, in the Overworld. "Below Y 10" and "Y -20 to 40" mean the hook's height. Underground fish also need water.
- Time uses Minecraft ticks. Tick 0 is sunrise, 6000 noon, 12000 sunset and 18000 midnight. "Day" is 0 to 12000 and "night" is 12000 to 24000. A range such as 21000 to 15000 wraps past 24000.
- The Twilight Hook inverts the time preferences. The Pocket Watch shows the exact time.
- Rarity is the label the journal shows. The seven legendary fish are Shooting Starfish, Coelacanth, Devils Hole Pupfish, Midas Fish, Alpha Fish, Voidseeker and Dragon Fish.
- A few fish also name a season. No seasons mod is installed in the pack, so Tide ignores the season and those fish bite all year.
:::

### Freshwater (22) {#freshwater-22}

Lakes and rivers of the Overworld, above Y 40. Biome names are from Tide's own biome tags.

| Fish | Rarity | Where and when |
|---|---|---|
| Arapaima | Rare | Jungle, Swamp |
| Black Crappie | Common | anywhere |
| Blossom Bass | Rare | Cherry Grove |
| Bluegill | Common | anywhere |
| Brook Trout | Common | anywhere |
| Bull Shark | Very Rare | ticks 11000 to 2000; rivers |
| Carp | Common | ticks 18000 to 12000 |
| Catfish | Uncommon | night |
| Frostbite Flounder | Rare | frozen biomes |
| Guppy | Uncommon | anywhere |
| Largemouth Bass | Common | anywhere |
| Mirage Catfish | Rare | night; Desert |
| Mooneye | Very Rare | ticks 12000 to 1000 |
| Pike | Common | anywhere |
| Rainbow Trout | Common | anywhere |
| Sand Tiger Shark | Rare | ticks 9000 to 3000; Desert |
| Slimy Salmon | Rare | Swamp |
| Smallmouth Bass | Common | anywhere |
| Sturgeon | Rare | anywhere |
| Walleye | Uncommon | ticks 9000 to 4000 |
| White Crappie | Common | anywhere |
| Yellow Perch | Common | ticks 21000 to 15000 |

### Saltwater (23) {#saltwater-23}

Oceans and the coast, above Y 40. The Aquathorn lives in an Ocean Monument. The four deep-sea moon fish need the exact moon phase (use the Lunar Calendar).

| Fish | Rarity | Where and when |
|---|---|---|
| Anchovy | Common | anywhere |
| Angelfish | Uncommon | anywhere |
| Aquathorn | Very Rare | in Ocean Monument |
| Coelacanth | Legendary | ticks 13000 to 23000; during rain or storm; deep oceans |
| Flounder | Common | anywhere |
| Great White Shark | Very Rare | ticks 11000 to 17000, 22000 to 3000 |
| Mackerel | Common | anywhere |
| Mahi-Mahi | Rare | anywhere |
| Manta Ray | Rare | anywhere |
| Marstilus | Very Rare | Waning Gibbous or Waxing Gibbous |
| Neptune Koi | Very Rare | New Moon |
| Ocean Perch | Common | anywhere |
| Pluto Snail | Very Rare | Waning Crescent or Waxing Crescent |
| Red Snapper | Common | anywhere |
| Sailfish | Rare | anywhere |
| Saturn Cuttlefish | Very Rare | First Quarter |
| Shooting Starfish | Legendary | Full Moon; ticks 13000 to 23000; deep oceans |
| Snook | Common | coast |
| Spore Stalker | Rare | Mushroom Fields |
| Sun Emblem | Very Rare | ticks 23000 to 12000; Full Moon |
| Swordfish | Rare | anywhere |
| Tuna | Common | anywhere |
| Urania's Pisces | Very Rare | Third Quarter |

### Underground (20) {#underground-20}

Water in caves, in the Overworld. The Midas Fish needs fishing luck 5, which you add up from the rod, line and bait (Golden Rod +1, Golden Line +1, Lucky Bait +2).

| Fish | Rarity | Where and when |
|---|---|---|
| Abyss Angler | Uncommon | below Y -20 |
| Angler Fish | Uncommon | Y -20 to 40 |
| Bedrock Tetra | Rare | below Y -20 |
| Cave Crawler | Common | Y -30 to 40 |
| Cave Eel | Common | Y -45 to 40 |
| Chasm Eel | Very Rare | below Y -20 |
| Crystal Shrimp | Uncommon | below Y 35 |
| Crystalline Carp | Rare | below Y 10 |
| Deep Grouper | Common | below Y 30 |
| Devils Hole Pupfish | Legendary | Y 20 to 30 |
| Dripstone Darter | Uncommon | Dripstone Caves; below Y 40 |
| Echo Snapper | Very Rare | Deep Dark or in Ancient City; below Y 30 |
| Gilded Minnow | Rare | below Y 30 |
| Glowfish | Uncommon | Y -50 to 40 |
| Iron Tetra | Uncommon | below Y 50 |
| Lapis Lanternfish | Uncommon | below Y 20 |
| Luminescent Jellyfish | Rare | below Y 5 |
| Midas Fish | Legendary | fishing luck 5 or more; below Y 41 |
| Shadow Snapper | Common | below Y 10 |
| Windbass | Very Rare | in Trial Chambers; below Y 30 |

### Lava (11) {#lava-11}

Cast with a Lavaproof Hook, a Netherite Fishing Rod or a Blazing Fishing Rod. Six lava fish bite in any lava, five only in the Nether.

| Fish | Rarity | Where and when |
|---|---|---|
| Ash Perch | Common | any lava |
| Blazing Swordfish | Very Rare | Nether lava |
| Crimson Fangjaw | Rare | Nether lava |
| Ember Koi | Common | any lava |
| Inferno Guppy | Rare | any lava |
| Magma Mackerel | Common | any lava |
| Obsidian Pike | Uncommon | any lava |
| Soulscale | Rare | Nether lava |
| Volcano Tuna | Uncommon | any lava |
| Warped Guppy | Rare | Nether lava |
| Witherfin | Rare | Nether lava |

### Void (26) {#void-26}

Cast with the Hook of the Depths over the void: 12 fish in the Overworld void and 14 in the End void. This pack's Tide data has no void fish for the Nether, although the Nether has a void height setting.

| Fish | Rarity | Where and when |
|---|---|---|
| Alpha Fish | Legendary | Overworld void |
| Amber Rockfish | Common | End void |
| Bedrock Bug | Common | Overworld void |
| Blue Neonfish | Uncommon | Overworld void |
| Chorus Cod | Uncommon | End void |
| Darkness Eater | Very Rare | Overworld void |
| Deep Blue | Uncommon | Overworld void |
| Dragon Fish | Legendary | End void |
| Elytrout | Rare | End void |
| Ender Glider | Uncommon | End void |
| Enderfin | Common | End void |
| Endergazer | Uncommon | End void |
| Flying Dutchman's Sock | Rare | End void |
| Incandescent Larva | Common | Overworld void |
| Judgment Fish | Uncommon | Overworld void |
| Mantyvern | Very Rare | End void |
| Nephrosilu | Rare | Overworld void |
| Pale Clubfish | Common | End void |
| Pentapus | Rare | Overworld void |
| Red 40 | Rare | End void |
| Shadow Shark | Very Rare | Overworld void |
| Sleepy Carp | Common | Overworld void |
| Snatcher Squid | Very Rare | End void |
| Vengeance | Rare | Overworld void |
| Violet Carp | Uncommon | End void |
| Voidseeker | Legendary | End void |

## Lava and void fishing {#lava-and-void-fishing}

- **Lava:** fit a Lavaproof Hook to any rod, or use a Netherite Fishing Rod, and cast into lava. Lava fish also have junk (obsidian fragments and fish bones) and a rare Nether treasure (netherite scrap and ancient debris).
- **Void:** fit the Hook of the Depths (4 crying obsidian and a dragon breath) and cast where the hook falls below the void height: Y 50 in the End, and Y -70 in the Overworld, Y -6 in the Nether, below the bottom of the world. In the End the void is the open space around the islands, so the End is the practical place. The advancement Into the A-fish is for a first void catch.
- **Hot or cold water:** the Fiery Hook raises the water temperature and the Permafrost Hook lowers it. Fish that prefer warm or cold water react to it.

## Fish that turn into something else {#fish-that-turn-into-something-else}

Some fish are ingredients. These are all shapeless or smithing recipes from the jar.

| Fish | Result |
|---|---|
| Crystal Shrimp | 4 amethyst shards |
| Gilded Minnow | 2 raw gold |
| Iron Tetra | 2 raw iron |
| Lapis Lanternfish | 2 lapis lazuli |
| Glowfish | 2 glow ink sacs |
| Luminescent Jellyfish or Sun Emblem | 8 Jelly Torches |
| Pale Clubfish | 4 Abyss Bait |
| Incandescent Larva | 4 Incandescent Bait |
| Enderfin | 1 ender pearl |
| Endergazer | 1 ender eye |
| Elytrout | 1 phantom membrane |
| Fish Bone | 2 bone meal |
| 4 Obsidian Fragments | 1 obsidian |
| Midas Fish | a Midas Fishing Rod, with a Golden rod and string at a smithing table |
| Coelacanth | an Enchanted Pocket Watch, with a Pocket Watch: use it on a mob to freeze it in time |
| Shooting Starfish | a Starlight Bow, with a bow: shoots arrows as shooting stars, 60% chance not to use ammo |
| Dragon Fish | Dragonfin Boots, with netherite boots and a dragon breath at a smithing table: one jump in mid-air |
| Chasm Eel | use it on bedrock to eat the block |
| Voidseeker | when eaten, sends you to your respawn point |

The vanilla Eye of Ender is switched off for use by the End Remastered mod in this pack, so the ender eye from an Endergazer is only an ingredient. See [The End Portal & the Ender Dragon](wiki:ender-dragon).

## Crates and other catches {#crates-and-other-catches}

Besides fish, the line can bring up a crate. Crates are placed as blocks and opened for loot. The pack sets the crate selection weight to 4.0. A Magnetic Bait multiplies that weight by 5.

| Crate | Where you get it | Typical contents |
|---|---|---|
| Wooden, surface freshwater | open freshwater above Y 40 | salmon, cooked fish, bass, sticks, cobblestone, iron nuggets, wheat |
| Wooden, surface saltwater | open ocean above Y 40 | cooked fish, ocean perch, red snapper, iron and gold, an emerald, a used fishing rod |
| Wooden, underground | water at Y 0 to 40 | sticks, iron nuggets, cobblestone, andesite, gold, lapis, a stone pickaxe |
| Wooden, deep | water below Y 0 | iron nuggets, raw copper and iron, gold, lapis, redstone, emeralds, diamonds |
| Obsidian, surface lava | lava above Y 40 | gold nuggets, flint, bone, obsidian, obsidian fragments |
| Obsidian, underground lava | lava at Y 0 to 40 | coal, bone, obsidian, crying obsidian, magma blocks, gold, diamonds |
| Obsidian, deep lava | lava below Y 0 | iron, bone, obsidian, crying obsidian, copper, gold, diamonds |
| Obsidian, Nether | any lava in the Nether | magma mackerel, ash perch, nether bricks and wart, blaze powder, magma cream, gold, netherite scrap |
| Purpur, End | the End | end stone, chorus fruit, ender pearls, popped chorus fruit, shulker shells, a rare enchanted elytra |

Every crate also holds one Fishy Note. A Fishy Note is read by right-clicking it: it shows the profile of a fish you have not discovered yet. A special crafting recipe combines a Fishy Note with a fish to make a note for that fish. Crates can also roll an enchanted book.

Other things the line brings up:

- **Junk and treasure:** surface water uses the vanilla junk and treasure tables (treasure only in open water). Underground water has its own junk (a wooden pickaxe, boots, bones and so on) and treasure (name tag, saddle, ingots, a gold pickaxe, a bow, a rod, a book).
- **Special places:** near a desert well you can fish desert-well treasure (gold and iron nuggets, emeralds, a diamond). In an Ocean Monument you can fish prismarine shards, crystals, wet sponge and a rare armour trim. In Trial Chambers you can fish copper, wind charges, armour trims and a heavy core.

## Fill your fishing journal {#fill-your-fishing-journal}

The Fishing Journal records every fish. You craft it yourself, because the pack does not hand one out.

1. **Craft the journal.** Any fish and a book, shapeless. The fish can be any Tide fish or a vanilla cod, salmon, tropical fish or pufferfish.
2. **Open it.** Right-click the journal. It has pages for freshwater, saltwater, underground, lava and void fish. Fish you have not caught yet are not filled in.
3. **Catch each fish once.** After a catch the page fills in: description, location, time of day, weather, moon phase, dimensions, depth and luck requirements, plus your first catch, total caught, largest and smallest catch. The journal shows time as AM/PM and temperatures in Celsius in this pack.
4. **Use the gadgets.** The Pocket Watch, Lunar Calendar, Depth Meter, Climate Gauge and Weather Radio, or the Fish Finder that combines them, tell you when the conditions are right. See the fish tables above.
5. **Read Fishy Notes.** Each crate has one. Right-click it to see the profile of a fish you have not found yet.
6. **Change the hook.** Lava needs the Lavaproof Hook (or a Netherite rod), and the void needs the Hook of the Depths. The Twilight Hook flips the time conditions so day fish can be caught at night and the other way round.
7. **Chase the milestones.** Tide has advancements for half the journal (Aquatic Archivist), the complete journal (A Reel Completionist), your first legendary fish (One in a Million), every rod (Hooked on Variety) and a first crate (That's No Fish!).

:::note Completion needs the whole list
The journal wants every fish with fishing data. The 102 Tide fish are listed in the tables above. The four vanilla fish also have fishing data, so check your journal for them too.
:::

## After the catch {#after-the-catch}

Cook fish by smelting, smoking or on a campfire. Which item you get depends on the fish.

| Cooked item | Fish |
|---|---|
| Cooked Fish | 59 mid-sized fish, for example trout, bass, perch, snapper, flounder, eels and most deep fish |
| Small Cooked Fish | 11 small fish: Guppy, Anchovy, Iron Tetra, Lapis Lanternfish, Gilded Minnow, Bedrock Tetra, Devils Hole Pupfish, Incandescent Larva, Bedrock Bug, Red 40 and Flying Dutchman's Sock |
| Large Cooked Fish | 16 big fish: Arapaima, Sand Tiger Shark, Sturgeon, Bull Shark, Mahi-Mahi, Sailfish, Swordfish, Manta Ray, Urania's Pisces, Great White Shark, Coelacanth, Darkness Eater, Shadow Shark, Mantyvern, Snatcher Squid and Dragon Fish |
| Grilled Tuna | Tuna |

That is 87 cookable fish. The other 15 cannot be cooked or cut: Aquathorn, Chorus Cod, Shooting Starfish, Voidseeker and the 11 lava fish (Ash Perch, Blazing Swordfish, Crimson Fangjaw, Ember Koi, Inferno Guppy, Magma Mackerel, Obsidian Pike, Soulscale, Volcano Tuna, Warped Guppy and Witherfin).

**Fish slices.** Put any of the 87 cookable fish on a [Farmer's Delight](wiki:mods/farmer-s-delight-refabricated) cutting board and cut it with a knife. You get 2 Fish Slices and 1 bone meal. A Fish Slice cooks in the same three ways into a Cooked Fish Slice. See [Farming & Cooking](wiki:farming-and-cooking) for the cutting board and the dishes.

## How it fits together {#how-it-fits-together}

1. **Early:** an Angling Table, a Fishing Hook, a Fishing Line and a Stone Rod, and Bait from the farm.
2. **Mid:** upgrade the rod at a smithing table through Iron, Golden and Diamond. Add a Golden Line for luck and an Iron or Diamond Line for easier catches. Craft the journal.
3. **Late:** a Netherite rod and the Lavaproof Hook for lava, the Hook of the Depths for the void, and Midas, Starlight and Dragonfin gear from the legendary fish.

This is a route, not a rule. The pack never makes you fish, and the quest chapter around it is optional.

## Tips {#tips}

- Craft the Fishing Journal yourself: the pack does not give you one.
- Bait is made in fours and Lucky Bait in sixteens from 8 bait and a rabbit foot, so stock up before a long session.
- Time rare fish with the Pocket Watch and the Lunar Calendar. The moon fish only bite in one moon phase.
- The pack lets you bucket a live fish, so keep a bucket when you want the fish as a creature rather than an item.
- Cut fish into slices or cook them before you eat them. See [Farming & Cooking](wiki:farming-and-cooking).
- Operators have two Tide commands at permission level 2: `/fishing test` (loot, crate or fish, needs a cast line) and `/journal` (unlock, lock and reset a player's journal). Normal players cannot use them.

## See also {#see-also}

- [Farming & Cooking](wiki:farming-and-cooking) - food in the pack, and what to do with the catch
- [Quest Book](wiki:quest-book) - the Rod, Line and Shore chapter in The Hearth
- [Mobs & Creatures](wiki:mobs-and-creatures) - why the pack's mob counts say "fish included"
