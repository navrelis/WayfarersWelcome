---
title: Artifacts Remastered
slug: mod-artifacts-remastered
section: Mods
summary: All 64 artifacts with their effects and numbers, where each one is found, how campsites, mimics and archaeology work, the shared ability key, and every setting with the value Nytheria uses.
---
[Artifacts Remastered](wiki:mods/artifacts-remastered) adds 64 treasures that you cannot craft. You find them in structure chests, in the sand, in underground campsites, on the odd zombie and inside mimics. Each one does one clear thing: a double jump, a bonus to Fortune, a pair of boots that walk on water. Navrelis made Artifacts Remastered for Nytheria as a fork of Artifacts by ochotonida. It replaces the original mod and keeps its mod id.

For the short guide to armor and accessory slots, see [Armor & Accessories](wiki:armor-and-accessories). This page lists every artifact.

## At a glance {#at-a-glance}

|  |  |
|---|---|
| Mod id | `artifacts` (the same as the original, so do not install both) |
| Version in Nytheria | 1.0.1 for Minecraft 1.21.1 on Fabric |
| Side | Both. Client and server must match |
| Items | 64: 48 from the original and 16 new |
| Crafting | None, with one cooking exception (the Eternal Steak) |
| Config folder | `config/artifacts/` with `general.toml`, `items.toml` and `client.toml` |
| Ability key | [[H]], shared with the rest of the pack |

## Why Nytheria has it {#why-nytheria-has-it}

Nytheria wants a reason to open every chest and brush every suspicious block. Artifacts give that reason. A good artifact changes how you play without being a weapon or armor, and each of the six slots has a few to choose from. Because [Lootr Remastered](wiki:mods/lootr-remastered) rolls the loot for each player, every friend gets their own chance at an artifact from the same chest.

## What Remastered changes {#what-remastered-changes}

| Change | Detail |
|---|---|
| 16 new artifacts | Sunglasses, Frost Gauntlet, Echo Pendant, Bottomless Quiver, Witch Hat, Chef's Hat, Beekeeper's Veil, Tidecaller Charm, Glowshroom Charm, Twilight Locket, Slayer's Sigil, Amulet of Mending, Hearthstone Mittens, Beastmaster's Brace, Green Thumb Gloves and Climbing Grips |
| Villager Hat | The discount it adds is capped at 50 % of a trade's base price, so trades are no longer nearly free |
| Antidote Vessel | Negative effects last 50 % as long. The old rule (cap every negative effect at 5 seconds) is a config option |
| Kitty Slippers | Wild cats and ocelots no longer flee, and taming them always works |
| Pickaxe Heater | Works with vein miners such as [FTB Ultimine (Fabric)](wiki:mods/ftb-ultimine-fabric) and with modded ores |
| Bug fixes | Taking off an artifact no longer strips a longer potion effect you already had. Warp Drive no longer wipes the ender pearl cooldown. Fluid walkers respect their toggle for hot-floor damage. Double jumps are checked by the server |
| Faster | Equipment is checked once per tick instead of once per ability, mob effects are only refreshed when they are missing or about to end, and the config syncs in one packet |
| Modpack friendly | Artifacts can appear in chests of modded structures. Works with both Trinkets and Accessories |
| Wandering trader buyback | Traders buy spare artifacts for emeralds |
| Collector advancements | A tab with one advancement per artifact |

## Where artifacts come from {#where-artifacts-come-from}

There is no crafting recipe for any artifact. Your options:

1. **Structure chests.** The chest tables below get a chance to hold one artifact. Each structure has its own short list, so you have to visit many places to complete a set.
2. **Archaeology.** Brushing suspicious sand and gravel in desert pyramids, desert wells, warm and cold ocean ruins and rare trail ruins has a 1 in 16 chance (6.25 %) to give an artifact instead of the normal find.
3. **Underground campsites.** Small camps generate between Y -60 and Y 40. A campsite chest holds supplies and has a 15 % chance of an artifact.
4. **Mimics.** 3 in 10 campsites have a mimic instead of a chest. Kill it and it drops an artifact.
5. **Mob equipment.** Skeletons, zombies, husks, drowned, strays, bogged, piglins, piglin brutes, zombified piglins and wither skeletons spawn wearing one with a 0.15 % chance.
6. **Witches.** A witch killed by a player drops a Witch Hat 2 % of the time.
7. **Cows.** A cow or mooshroom killed by a player drops an Everlasting Beef 1 time in 500.

### Chest chances {#chest-chances}

A "chance" here is the chance that one container holds an artifact at all. It is divided by the `artifactRarity` setting, which is 1.0 in Nytheria. Each chest gives at most one.

| Chest | Chance that it holds an artifact |
|---|---:|
| Bonus chest | 100 % |
| Bastion treasure | 65 % |
| Big underwater ruin | 45 % |
| Woodland mansion | 40 % |
| Jungle temple | 35 % |
| Abandoned mineshaft | 30 % |
| End city treasure | 30 % |
| Igloo | 30 % |
| Stronghold corridor | 30 % |
| Bastion hoglin stable | 25 % |
| Buried treasure | 25 % |
| Pillager outpost | 25 % |
| Ancient city ice box | 20 % |
| Desert pyramid | 20 % |
| Ancient city | 15 % |
| Dungeon (spawner room) | 15 % |
| Nether fortress | 15 % |
| Ruined portal | 15 % |
| Shipwreck treasure | 15 % |
| Village tannery chest | 20 % |
| Village temple chest | 20 % |
| Village toolsmith chest | 15 % |
| Village armorer chest | 10 % |
| Village weaponsmith chest | 10 % |
| Village snowy house chest | 8 % |
| Village taiga house chest | 8 % |
| Village butcher chest | 5 % |
| Village desert house chest | 5 % |
| Village plains house chest | 5 % |
| Village savanna house chest | 5 % |

The bastion hoglin stable, bastion treasure and woodland mansion can drop any artifact. Their wider pick is described below. Chests of structure mods such as YUNG's, Adventure Dungeons, Illager Invasion, Terralith and Repurposed Structures can hold artifacts too, because `enableModdedLootTables` is on. Which list each modded chest follows has not been checked.

### Which artifact do I get? {#which-artifact-do-i-get}

Most chests use a short list per structure (see the "Where to find it" column below). Campsite chests, mimics and the three "any artifact" chests use the full table. In it, every artifact has a weight of 8, with these exceptions:

| Weight | Artifacts |
|---:|---|
| 8 | Every artifact not named below, and the Witch Hat |
| 5 | Umbrella, Whoopee Cushion |
| 4 | Helium Flamingo |
| 2 | Everlasting Beef |

The Eternal Steak is not in the table. An artifact whose `generateAsLoot` setting is off is left out.

### Campsites and mimics {#campsites-and-mimics}

Campsites are small abandoned camps with a few chests and barrels in the cave rock. The setting `campsiteCount` is 40 attempts per chunk, and the camp needs flat ground and at most 6 blocks of ceiling height. The chest holds one to three tools or armor pieces, a few supplies, ores, and sometimes a book, a golden apple or an enchanted golden apple. About 15 % of the chests also hold an artifact. Barrels hold food, ores, tnt and minecart parts, and no artifacts. With Lootr Remastered, a campsite chest may also gain one extra stack of integrated loot.

A mimic looks like a chest and bites. By the mod's code it has 60 health, 5 attack damage and 80 % knockback resistance. Killing it unlocks the advancement Chest Slayer and drops an artifact. The mimic uses Lootr or Quark chest textures when those mods are present (`useModdedMimicTextures`).

### Mobs that wear artifacts {#mobs-that-wear-artifacts}

| Mob | Artifacts it can wear |
|---|---|
| Zombie | Cowboy Hat, Bunny Hoppers, Scarf of Invisibility |
| Husk | Vampiric Glove, Thorn Pendant |
| Skeleton | Night Vision Goggles, a Drinking Hat, Flame Pendant, Bottomless Quiver |
| Stray | Snowshoes, Steadfast Spikes, Frost Gauntlet |
| Bogged | Antidote Vessel, Rooted Boots |
| Drowned | Snorkel, Flippers |
| Piglin and zombified piglin | Golden Hook, Universal Attractor, Obsidian Skull |
| Piglin brute | Onion Ring, Strider Shoes |
| Wither skeleton | Fire Gauntlet, Antidote Vessel |
| Ghast | Only on April Fools' Day: Angler's Hat, Cowboy Hat, Villager Hat, Night Vision Goggles, Snorkel |

The chance is `entityEquipmentChance`, 0.15 % by default and in Nytheria.

### Everlasting Beef and Eternal Steak {#everlasting-beef-and-eternal-steak}

Everlasting Beef is food that is never used up. Eating it starts a 15 second cooldown. Cook it to get the Eternal Steak, which works the same way. A cow that dies while burning drops it already cooked.

| Cooked in | Time | Result | XP |
|---|---|---|---|
| Furnace | 200 ticks (10 seconds) | Eternal Steak | 0.35 |
| Smoker | 100 ticks (5 seconds) | Eternal Steak | 0.35 |
| Campfire | 600 ticks (30 seconds) | Eternal Steak | 0.35 |

Everlasting Beef also turns up in village butcher chests and bastion hoglin stables.

## Wearing artifacts {#wearing-artifacts}

Artifacts go into accessory slots. You need [Accessories](wiki:mods/accessories) or [Trinkets (Fabric)](wiki:mods/trinkets-fabric), and Nytheria has both. By the mod's own data, the Accessories slots are:

| Accessories slot | Artifacts |
|---|---|
| Hat | Head artifacts, face artifacts and the Whoopee Cushion |
| Necklace | Necklace artifacts |
| Hand | Hands artifacts |
| Belt | Belt artifacts |
| Shoes | Feet artifacts |

Of the 64 items, 61 fit a slot. The Umbrella, the Everlasting Beef and the Eternal Steak are held or eaten. The slot counts are 8 head, 4 face, 13 necklace, 14 hands, 11 belt, 10 feet and 1 any slot.

Settings let you change that. `slots.addFaceSlot` adds a separate face slot for the Trinkets mod (off), and `slots.removeSlotRestrictions` lets any artifact go in any slot, also for Trinkets only (off). Which slot menu you see when both mods are installed has not been tested in game.

### The ability key {#the-ability-key}

Six artifacts have an action. In Nytheria the five toggles sit on [[H]], together with actions of other mods. Hold [[H]] to open the Polybind wheel and pick one, or tap it to repeat your last pick. Activate Helium Flamingo has no key, so the Flamingo uses the sprint key. See [Controls](wiki:controls#the-h-ability-key).

| Action | What it does |
|---|---|
| Toggle Night Vision Goggles | On or off |
| Toggle Scarf of Invisibility | On or off |
| Toggle Charm of Sinking | On or off |
| Toggle Charm of Shrinking | On or off |
| Toggle Universal Attractor | On or off |
| Activate Helium Flamingo | Press in the air to start swimming |

Cooldowns show next to the hotbar (`enableCooldownOverlay`, on), and the Helium Flamingo has its own charge meter.

## The artifacts {#the-artifacts}

Every number comes from the pack's `config/artifacts/items.toml`. All of them equal the mod defaults, except the Chorus Totem. Each artifact has its own section and its own `generateAsLoot` switch in that file.

### Head {#head}

| Artifact | Effect | Where to find it |
|---|---|---|
| Plastic Drinking Hat | Drink 150 % faster and eat 50 % faster | Abandoned mineshaft, Buried treasure, Nether fortress; brushing desert well; worn by skeleton (the roll picks the Plastic or the Novelty hat) |
| Novelty Drinking Hat | The same bonuses as the plastic hat, with a sillier look | Abandoned mineshaft, Buried treasure, Nether fortress; brushing desert well; worn by skeleton (the roll picks the Plastic or the Novelty hat) |
| Villager Hat | +75 villager reputation. The discount it adds is capped at 50 % of a trade's base price | Igloo, Village (desert house, plains house, savanna house, snowy house, taiga house); brushing rare trail ruins; worn by ghast on April Fools |
| Superstitious Hat | +1 level of Looting | Abandoned mineshaft, Pillager outpost, Stronghold corridor, Big underwater ruin, Village (armorer); brushing desert well |
| Cowboy Hat | Ridden mounts are 40 % faster | Bastion hoglin stable, Nether fortress, Ruined portal; brushing desert pyramid; worn by ghast on April Fools, zombie |
| Angler's Hat | +1 Luck of the Sea and +1 Lure when fishing | Buried treasure, Jungle temple, Big underwater ruin, Village (tannery); brushing cold ocean ruin; worn by ghast on April Fools |
| Witch Hat (new) | Potions you drink last 1.5 times as long. A witch killed by a player drops it 2 % of the time | Woodland mansion; witch drop |
| Chef's Hat (new) | Food restores 1.5 times the saturation, and good effects from food last 1.25 times as long | Village (butcher, desert house, plains house, savanna house, snowy house, taiga house) |

### Face {#face}

By default, face artifacts share the head slot.

| Artifact | Effect | Where to find it |
|---|---|---|
| Snorkel | Breathe underwater for 30 seconds per dive | Buried treasure, Shipwreck treasure, Big underwater ruin; brushing desert pyramid; worn by drowned, ghast |
| Night Vision Goggles | Mild night vision (strength 15 %). Toggle with the ability key | Abandoned mineshaft, Nether fortress, Ruined portal, Shipwreck treasure; brushing desert pyramid; worn by ghast on April Fools, skeleton |
| Sunglasses (new) | Immune to Blindness and Darkness | Ancient city, Desert pyramid; brushing rare trail ruins |
| Beekeeper's Veil (new) | Bees are never angry at you, even when you harvest a hive without a campfire | Village (plains house, savanna house, tannery) |

### Necklace {#necklace}

| Artifact | Effect | Where to find it |
|---|---|---|
| Lucky Scarf | +1 level of Fortune | Buried treasure, Igloo, Ruined portal, Stronghold corridor, Big underwater ruin; brushing cold ocean ruin |
| Scarf of Invisibility | Makes you invisible. Toggle with the ability key | Desert pyramid, Pillager outpost, Shipwreck treasure, Village (tannery); worn by zombie |
| Cross Necklace | Invincibility after a hit lasts 20 ticks (1 second) longer. Piglins like it | Bastion treasure, Nether fortress, Pillager outpost, Big underwater ruin, Village (temple) |
| Panic Necklace | Speed I for 8 seconds after you take damage | Abandoned mineshaft, Bastion treasure, Pillager outpost |
| Shock Pendant | 25 % chance to strike an attacker with lightning. You take no lightning damage | Ancient city, Desert pyramid; brushing desert pyramid |
| Flame Pendant | 40 % chance to set an attacker on fire for 10 seconds. You get Fire Resistance when it triggers | Bastion hoglin stable, Desert pyramid; brushing rare trail ruins; worn by skeleton |
| Thorn Pendant | 50 % chance to hurt an attacker for 2 to 6 damage | Desert pyramid, Ruined portal; brushing rare trail ruins; worn by husk |
| Charm of Sinking | Move freely in water, with no fall damage underwater and a +1.5 oxygen bonus. Toggle with the ability key | Ancient city, Desert pyramid, Shipwreck treasure, Village (temple); brushing desert well |
| Charm of Shrinking | Makes you 50 % smaller. Toggle with the ability key | Nether fortress, Ruined portal, Dungeon, Village (weaponsmith); brushing rare trail ruins |
| Echo Pendant (new) | You make no vibrations. Sculk sensors, sculk shriekers and Wardens cannot hear you | Ancient city, Ancient city ice box |
| Amulet of Mending (new) | Every 5 seconds, repairs 1 durability on your most damaged held or worn item | End city, Stronghold corridor |
| Twilight Locket (new) | In light level 7 or lower: Speed I, and hostile mobs notice you from only 50 % of the usual range | Ancient city, Stronghold corridor, Woodland mansion |
| Slayer's Sigil (new) | +25 % damage to bosses, in melee and with projectiles | Bastion treasure, End city, Woodland mansion |

### Belt {#belt}

| Artifact | Effect | Where to find it |
|---|---|---|
| Cloud in a Bottle | Double jump with no fall damage from the jump, and +3 blocks of safe fall distance. When you sprint, the double jump adds 0.25 horizontal and 0.25 vertical speed | Abandoned mineshaft, End city, Pillager outpost, Big underwater ruin; brushing rare trail ruins |
| Obsidian Skull | Fire Resistance for 30 seconds after fire damage, then a 60 second cooldown | Abandoned mineshaft, Ruined portal, Shipwreck treasure; brushing desert pyramid; worn by piglin, zombified piglin |
| Antidote Vessel | Negative effects last 50 % as long. Piglins like it | Bastion treasure, Stronghold corridor, Village (temple); brushing cold ocean ruin; worn by bogged, wither skeleton |
| Universal Attractor | Pulls nearby items to you (Magnetism V). Toggle with the ability key. Piglins like it | Desert pyramid, Ruined portal, Shipwreck treasure; brushing desert well; worn by piglin, zombified piglin |
| Crystal Heart | +10 maximum health (5 hearts) | Bastion treasure, End city, Pillager outpost |
| Helium Flamingo | Press the sprint key in the air (it has no key of its own in Nytheria) to swim through the air for 8 seconds. It recharges for 15 seconds, and stopping early starts a 3 second cooldown | Ancient city, End city, Stronghold corridor |
| Chorus Totem | A fatal hit teleports you away and restores 10 health in Nytheria (the mod default is 9). It is used up | End city, Woodland mansion |
| Warp Drive | Ender pearls are not used up. Each throw costs 2 hunger points, and you take no pearl damage | Ancient city, End city, Dungeon, Village (temple); brushing desert well |
| Tidecaller Charm (new) | +1 Lure when fishing. In the rain, another +1 Lure and +1 Luck of the Sea | Buried treasure, Shipwreck treasure, Big underwater ruin |
| Bottomless Quiver (new) | 30 % chance that an arrow is not used up with a bow or crossbow. Saved arrows cannot be picked up | Pillager outpost, Dungeon, Stronghold corridor; worn by skeleton |
| Glowshroom Charm (new) | In light level 7 or lower, hostile mobs within 12 blocks get an outline that only you can see | Abandoned mineshaft, Ancient city; brushing rare trail ruins |

### Hands {#hands}

| Artifact | Effect | Where to find it |
|---|---|---|
| Digging Claws | +30 % mining speed, and your base mining level rises to stone | Abandoned mineshaft, Buried treasure, Village (toolsmith); brushing cold ocean ruin |
| Feral Claws | +30 % attack speed | Buried treasure, Shipwreck treasure, Village (weaponsmith); brushing rare trail ruins |
| Power Glove | +4 attack damage | Pillager outpost, Ruined portal, Stronghold corridor, Big underwater ruin; brushing desert pyramid |
| Fire Gauntlet | Melee hits set the target on fire for 8 seconds | Bastion treasure, Ruined portal, Big underwater ruin; brushing cold ocean ruin; worn by wither skeleton |
| Pocket Piston | +0.75 attack knockback | Nether fortress, Pillager outpost, Village (toolsmith); brushing rare trail ruins |
| Vampiric Glove | Melee hits heal you for 20 % of the damage dealt, at most 6 health per hit | Abandoned mineshaft, Desert pyramid, Village (armorer); brushing warm ocean ruin; worn by husk |
| Golden Hook | +50 % experience from creatures. Piglins like it | Bastion treasure, Buried treasure, Shipwreck treasure; worn by piglin, zombified piglin |
| Onion Ring | For every food point you eat, Haste II for 6 seconds | Abandoned mineshaft, Ancient city, Desert pyramid; brushing warm ocean ruin; worn by piglin brute |
| Pickaxe Heater | Mined ores drop smelted | Abandoned mineshaft, Ancient city, Bastion hoglin stable, Stronghold corridor; brushing rare trail ruins |
| Withered Bracelet | 30 % chance for a melee hit to inflict Wither II for 8 seconds | Bastion hoglin stable, Nether fortress, Dungeon; brushing cold ocean ruin |
| Frost Gauntlet (new) | Melee hits inflict Slowness II for 3 seconds and add 140 frozen ticks, which freezes the target fully | Ancient city ice box, Igloo; brushing cold ocean ruin; worn by stray |
| Hearthstone Mittens (new) | Immune to freezing. Regeneration within 4 blocks of a lit campfire | Ancient city ice box, Igloo, Village (snowy house, taiga house) |
| Beastmaster's Brace (new) | Your tamed pets deal 50 % more damage and take 25 % less, while you are in the same dimension | Jungle temple, Village (tannery, weaponsmith) |
| Green Thumb Gloves (new) | 3 extra random growth ticks per second for crops within 4 blocks (and 2 blocks above and below) | Village (plains house, savanna house, taiga house); brushing rare trail ruins |

### Feet {#feet}

| Artifact | Effect | Where to find it |
|---|---|---|
| Aqua-Dashers | Walk on water and other fluids while sprinting | Abandoned mineshaft, Ancient city, Buried treasure, Stronghold corridor; brushing warm ocean ruin, rare trail ruins |
| Bunny Hoppers | +40 % jump strength and +10 blocks of safe fall distance | Bastion hoglin stable, Buried treasure, Jungle temple, Village (tannery); brushing warm ocean ruin; worn by zombie |
| Kitty Slippers | Creepers keep away, attacking phantoms break off with a hiss, and wild cats and ocelots no longer flee. Taming them always works | Buried treasure, Jungle temple, Village (tannery); brushing desert pyramid |
| Running Shoes | +40 % sprint speed and +0.5 step height while sprinting | Nether fortress, Shipwreck treasure, Village (armorer); brushing warm ocean ruin |
| Snowshoes | Walk on powder snow and move 30 % faster on snow | Ancient city ice box, Igloo, Village (snowy house, taiga house); brushing rare trail ruins; worn by stray |
| Steadfast Spikes | Immune to knockback, and ice is no longer slippery | Bastion treasure, Pillager outpost, Shipwreck treasure, Village (armorer); brushing rare trail ruins; worn by stray |
| Flippers | +70 % swim speed | Buried treasure, Shipwreck treasure, Big underwater ruin; worn by drowned |
| Rooted Boots | On grass you regain 1 hunger point every 10 seconds. Plants grow after you eat while standing on grass | Ancient city, Jungle temple, Pillager outpost, Stronghold corridor; brushing rare trail ruins; worn by bogged |
| Strider Shoes | Stand on lava while sneaking. Hot floors such as magma blocks do not hurt | Nether fortress, Ruined portal, Dungeon; brushing warm ocean ruin; worn by piglin brute |
| Climbing Grips (new) | Walk into a wall to climb it. Sneak to hold on | Ancient city, Jungle temple; brushing rare trail ruins |

### Any slot, held and food {#any-slot-held-and-food}

| Item | Effect | Where to find it |
|---|---|---|
| Whoopee Cushion | 12 % chance of a fart sound when you sneak or double jump. Fits any slot | Desert pyramid, bonus chest, village tannery chest, brushing rare trail ruins |
| Umbrella | Slows your fall while held, and can be raised as a shield | Buried treasure, desert pyramid, village tannery chest, brushing desert wells |
| Everlasting Beef | Food that is not used up. 15 second cooldown | Bastion hoglin stable, village butcher chest, cow and mooshroom drops |
| Eternal Steak | The cooked version. 15 second cooldown | Cook an Everlasting Beef |

### Notes on single artifacts {#notes-on-single-artifacts}

- **Antidote Vessel.** It works on these effects: Blindness, Nausea, Mining Fatigue, Hunger, Levitation, Slowness, Poison, Weakness and Wither. In `multiply` mode (the default) they last half as long. In `cap` mode no negative effect lasts longer than `maxEffectDuration`, which is 5 seconds.
- **Sunglasses.** Immune to Blindness and Darkness.
- **Slayer's Sigil.** A boss is the Ender Dragon, the Wither, the Elder Guardian, the Warden, or anything in the tag `#c:bosses`. Which of the pack's modded bosses carry that tag has not been checked.
- **Kitty Slippers.** Creeper Overhaul creepers also keep away, because the creeper tag includes them.
- **Green Thumb Gloves.** They speed up crops, nether wart, sweet berry bushes and cocoa.
- **Chorus Totem.** The chance to trigger is 100 %, the cooldown is 0 and it is consumed. Nytheria sets the health it restores to 10. The mod default is 9.

## Trading {#trading}

Wandering traders buy artifacts. Each trader that spawns gets 2 buyback offers. Each offer takes one random artifact (never the Eternal Steak, never one with `generateAsLoot` off) and pays 12 emeralds, and each offer can be used once. It does not sell you artifacts. It is a way to turn spares into emeralds. The settings are in `trader_buyback`, and they apply to traders that spawn afterwards.

## Advancements {#advancements}

The mod has its own tab, called Artifacts Remastered:

| Advancement | You do |
|---|---|
| Artifacts Remastered | Find your first artifact |
| One per artifact (64) | Find that artifact |
| Hats, Eyewear, Neckwear, Belt Buckles, Handiwork, Footwear, Odds and Ends | Find an artifact of that slot |
| Treasure Hoarder | Find every artifact |
| Chest Slayer | Kill a Mimic |
| Adventurous Eater | Eat an artifact |
| Amateur Archaeologist | "Find an Artifact" |

## Settings {#settings}

All three files are created on first launch. Nytheria uses the defaults everywhere except one item value (Chorus Totem health).

### `general.toml` {#general-toml}

| Setting | Default | Nytheria | What it does |
|---|---|---|---|
| `artifactRarity` | 1.0 | 1.0 | Higher is rarer. 2.0 means about half as often. 10000 removes artifacts from chests |
| `archaeologyChance` | 0.0625 | 0.0625 | Chance that a suspicious block holds an artifact |
| `entityEquipmentChance` | 0.0015 | 0.0015 | Chance that a mob spawns wearing one |
| `campsite.campsiteCount` | 40 | 40 | Campsite attempts per chunk. 0 turns campsites off |
| `campsite.minY`, `campsite.maxY` | -60, 40 | -60, 40 | Height range of campsites |
| `campsite.mimicChance` | 0.3 | 0.3 | Chance that a campsite has a mimic |
| `campsite.minimalistCampsites` | false | false | One chest or mimic instead of a camp |
| `campsite.allowLightSources` | true | true | Camps may contain light blocks |
| `campsite.useModdedChests` | true | true | Use wooden chests from other mods |
| `slots.enableTrinketsCompat` | true | true | Add slots to the Trinkets menu |
| `slots.enableAccessoriesCompat` | true | true | Add slots to the Accessories menu |
| `slots.enableCuriosCompat` | true | true | Add slots to Curios (not used on Fabric) |
| `slots.addFaceSlot` | false | false | Separate face slot (Trinkets only) |
| `slots.removeSlotRestrictions` | false | false | Any artifact in any slot (Trinkets only) |
| `loot_injection.enableModdedLootTables` | true | true | Artifacts in chests of other mods' structures. Reload data packs to apply |
| `loot_injection.extraLootTables` | empty | empty | Extra tables, written as `mymod:chests/tower=minecraft:chests/simple_dungeon` |
| `trader_buyback.enabled` | true | true | Traders buy artifacts |
| `trader_buyback.offerCount` | 2 (0 to 5) | 2 | Offers per trader |
| `trader_buyback.emeraldPrice` | 12 (1 to 64) | 12 | Emeralds paid per artifact |

### `client.toml` {#client-toml}

| Setting | Default | Nytheria | What it does |
|---|---|---|---|
| `enableCooldownOverlay` | true | true | Show cooldowns next to the hotbar |
| `cooldownOverlayOffset` | 10 | 10 | Distance from the hotbar in pixels |
| `heliumFlamingoOverlayOffset` | 0 | 0 | Vertical place of the Helium Flamingo meter |
| `showFirstPersonGloves` | true | true | Glove models in first person |
| `showArtifactsOnPlayers` | true | true | Show worn artifacts on players (client only) |
| `showTooltips` | true | true | Tooltips that explain each effect |
| `useModdedMimicTextures` | true | true | Mimics copy Lootr or Quark chests |
| `umbrellaRenderMode` | auto | auto | `auto`, `vanilla` or `compat`. `auto` picks `compat` with Entity Model Features or Not Enough Animations |

### Item settings that matter {#item-settings-that-matter}

| Setting | Default | Nytheria |
|---|---|---|
| `antidote_vessel.mode` | multiply | multiply |
| `antidote_vessel.durationMultiplier` | 0.5 | 0.5 |
| `antidote_vessel.maxEffectDuration` | 5 seconds | 5 |
| `villager_hat.reputationBonus`, `villager_hat.maxDiscount` | 75, 0.5 | 75, 0.5 |
| `witch_hat.dropChance` | 0.02 | 0.02 |
| `everlasting_beef.dropRate` | 0.002 | 0.002 |
| `chorus_totem.healthRestored` | 9 | **10** |
| `snorkel.waterBreathingDuration`, `isInfinite` | 30, false | 30, false |
| `kitty_slippers.befriendCats`, `repelCreepers`, `repelPhantoms` | true | true |
| `scarf_of_invisibility.hideWhenInvisible` | false | false |

Every artifact also has `generateAsLoot`. Set it to false to stop that one from appearing in loot or being bought by traders.

## Credits {#credits}

Artifacts was created by **ochotonida**, with **Florens** and every contributor and translator of the original project. Artifacts Remastered is by **Navrelis**, who is listed as Obscura in the mod file. It is MIT licensed, like the original, and the original copyright notice is kept. Source: github.com/navrelis/ArtifactsRemastered. See [Credits](wiki:credits).

## FAQ {#faq}

**Can I craft artifacts?** No. The only recipe is cooking Everlasting Beef into Eternal Steak.

**I have an artifact but cannot wear it.** You need Trinkets or Accessories. Nytheria has both. The tooltip says so when none is installed.

**Which key do the abilities use?** [[H]] for the five toggles. In Nytheria a held [[H]] opens a wheel, because several mods share it. The Helium Flamingo uses the sprint key. See [Controls](wiki:controls).

**Does the Beastmaster's Brace work across dimensions?** No. You and your pet must be in the same dimension.

**Where is the best place to farm artifacts?** There is no sure place. Among structure chests, the bastion treasure chest has the best chance (65 %) and a woodland mansion chest has 40 %. The bonus chest has 100 %, but it only holds the Whoopee Cushion. Campsite chests and mimics draw from the whole table.

**Can two players get the same artifact from the same chest?** Yes. With Lootr Remastered every player rolls separately.

**I disabled an artifact in the config. What happens to the ones I have?** `generateAsLoot` only stops new ones from appearing in loot and trades. Items you already own stay.

## See also {#see-also}

- [Armor & Accessories](wiki:armor-and-accessories) - slots and the other armor of the pack
- [Controls](wiki:controls) - the shared ability key [[H]]
- [Per-Player Loot](wiki:lootr-and-loot) and [Lootr Remastered](wiki:mod-lootr-remastered) - how chests give each player a roll
- [Structures & Dungeons](wiki:structures) - where the chests are
- [Made for Nytheria](wiki:made-for-nytheria) - the other mods Navrelis made
