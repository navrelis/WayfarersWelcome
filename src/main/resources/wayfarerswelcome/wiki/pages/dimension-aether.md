---
title: The Aether
slug: dimension-aether
section: World
summary: A sky dimension behind a glowstone portal filled with water, with three locked dungeons for the Slider, the Valkyrie Queen and the Sun Spirit, mounts and quests.
---
The Aether is a sky dimension you reach through a glowstone portal filled with water. It is added by [The Aether](wiki:mods/the-aether) 1.5.11, a native Fabric jar, together with the add-ons [Aether Villages](wiki:mods/aether-villages), [Protect Your Moa](wiki:mods/aether-addon-protect-your-moa) and [Enhanced Extinguishing](wiki:mods/aether-addon-enhanced-extinguishing). It is one of the nine dimensions of the pack (see [Dimensions](wiki:dimensions)) and the home of three bosses, each in a locked dungeon.

## Quick facts {#quick-facts}

|  |  |
|---|---|
| Dimension id | `aether:the_aether` |
| Added by | The Aether 1.5.11, with Aether Villages 1.0.8, Protect Your Moa and Enhanced Extinguishing |
| How to get in | Build a glowstone frame in the Overworld and pour water into it |
| Frame block | Glowstone |
| Activation | Water poured into the frame (no activation item) |
| Way back | The portal returns you to the Overworld; falling out of the Aether also lands you in the Overworld |
| Beds work | Yes |
| Respawn anchors work | No |
| Fixed time | None (the dimension type sets no fixed time) |
| Height (min Y / height) | 0 / 256 |
| Quest chapters | *The Glowstone Door*, *Three Locked Dungeons* and *Gravitite and the Moa* (The Sky Above) |

## Getting there {#getting-there}

The Aether has no portal item. Follow these steps:

1. Collect 10 glowstone and a bucket. This is what the quest *Glowstone and Nerve* asks for. Glowstone comes from the Nether.
2. Build a glowstone frame in the Overworld, shaped like a Nether portal frame: 4 wide and 5 tall, with the corners left empty.
3. Fill a bucket with water and pour it into the frame. The portal lights up.
4. Walk in and wait a moment. You arrive on a small island in the sky.

The mod's tag for the activation item is empty, and the pack gives no free frame item. Water poured into the frame is the only trigger, read from the mod's code. The mod's blacklist keeps portals out of dungeon blocks and blue aerclouds.

The first quests of *A Door of Water and Light* walk you through the portal. The pack's config gives you starting loot when you enter: the Book of Lore and Golden Parachutes. Portal creation is allowed.

:::note Where you land
New players do not spawn in the Aether, and the pack leaves the option that would drop you there off. The Aether is a place you travel to on purpose.
:::

:::tip Make the way home easy
The portal on the Aether side is your only quick way back to your Overworld base. If you fall off the islands instead, you land in the Overworld, wherever the fall puts you. Note your portal's coordinates before you explore.
:::

## Day and night in the Aether {#day-and-night-in-the-aether}

The dimension runs from Y 0 to Y 256, has no ceiling and has a sky. In Nytheria the mod's eternal day stays on, so the Aether stays bright until the Sun Spirit is beaten. Until then a Sun Altar tells you that "the sun spirit is still in control of this realm". The Sun Spirit drops a Sun Altar when it falls, and you can use it to change the time of day. The mod's time cycle is not synced to the Overworld, and its pro tips say an Aether day lasts three times as long as a surface day.

## What you find {#what-you-find}

The Aether has 4 biomes and 5 structures that can generate: 4 from the mod itself and 1 from Aether Villages.

### Biomes {#biomes}

The Aether has four biomes, all of the Skyroot family: Skyroot Forest, Skyroot Woodland, Skyroot Grove and Skyroot Meadow. The forest is the densest, with six or seven tree clusters per chunk. The quests in *The Glowstone Door* send you to each one, and you need skyroot logs for your first tools.

### Structures {#structures}

| Structure | Mod | Grid (chunks) | What it is |
|---|---|---|---|
| Bronze Dungeon | The Aether | 6 / 5 | The first and most common dungeon; the Slider lives here |
| Silver Dungeon | The Aether | 36 / 24 | Home of the Valkyrie Queen |
| Gold Dungeon | The Aether | 36 / 24 | Home of the Sun Spirit |
| Large Aercloud | The Aether | 6 / 3 | A big cloud to find from the sky |
| Olympic Citadel | Aether Villages | 70 / 65 | A rare village-like citadel |

All Aether structure sets keep the mod's default spacing. The pack edits none of them.

### Settings in Nytheria {#settings-in-nytheria}

| Setting | Value | What it means for you |
|---|---|---|
| Starting loot on entry | on | You receive the Book of Lore and Golden Parachutes when you first enter |
| Free portal-frame item | none | You build the frame yourself |
| Spawn the player in the Aether | off | New players start in the Overworld |
| Falling into the Overworld | allowed | Falling out of the Aether lands you in the Overworld |
| Portal creation | allowed | You can build your own portal |
| Eternal day | not disabled | The mod's eternal day option is left on |
| Non-Aether tools on Aether blocks | debuffed | Use Aether tools there |
| Life Shard cap | 10 | The pack caps Life Shards at 10 |
| Beds explode | off | Beds are safe to use |
| Gloves for set abilities | required | Aether armor set abilities need gloves |
| Tall grass | generated | The Aether has tall grass |
| Holiday trees | seasonal only | Not always on |
| Valkyrie Cape in Silver Dungeon loot | on | The cape can drop from the Silver Dungeon chests |
| Golden Feather in Silver Dungeon loot | off | Not in the chests |
| Ambrosium Shards edible | on | A shard restores half a heart |

The mod's optional data packs, Temporary Freezing and Ruined Portals, are not added automatically.

### Materials and food {#materials-and-food}

The Aether adds its own ores and materials: ambrosium, zanite, gravitite, icestone and Aether dirt. They all sit in holystone, the stone of the islands. Their heights, from the mod's data:

| Ore | Y range | Veins per chunk |
|---|---|---:|
| Ambrosium | 0 to 128 | 20 |
| Icestone | 0 to 128 | 10 |
| Zanite | 0 to 75 | 14 |
| Gravitite | 0 to 74, thickest near the bottom | 7 (plus 5 buried) |

A name scan of the mod's items finds 7 food-like items, among them Blue Berry, Enchanted Berry, Candy Cane and Gingerbread Man.

### Loot and travel {#loot-and-travel}

Aether chests are on the exclude list of Lootr Remastered's integrated loot, so their loot tables get no extra stacks from other mods. Chests are still per player (see [Per-Player Loot](wiki:lootr-and-loot)). Wild waystones only generate in the Overworld, the Nether and the End, so the Aether has none. See [Waystones](wiki:waystones) for how to travel.

### Death and respawn {#death-and-respawn}

Beds work in the Aether, so you can set a bed spawn there. Respawn anchors do not work. If you die in the Aether without a bed, see [Difficulty, Death & Graves](wiki:difficulty-scaling) for what happens next.

### Gear and keys {#gear-and-keys}

The Aether brings its own gear: gravitite, neptune, obsidian, phoenix, valkyrie and zanite armor, several tool sets, and swords such as the flaming, holy and lightning swords and the valkyrie lance. Gloves, pendants and rings are accessories with their own menu. Three Aether keys matter in play: [[V]] toggles invisibility (it sits on the shared V wheel), [[I]] opens the Aether accessories inventory, and [[Space]] activates the Gravitite Jump, sharing the key with Jump. See [Controls](wiki:controls) for all keys.

## Creatures and bosses {#creatures-and-bosses}

The mod adds 21 mob types, including its 3 bosses. Ten are hostile or neutral (Aechor Plant, Cockatrice, Evil Whirlwind, Fire Minion, Mimic, Sentry, Valkyrie, Zephyr, and the Blue and Golden Swet), seven are passive (Aerbunny, Aerwhale, Flying Cow, Moa, Phyg, Sheepuff and Whirlwind) and one is summoned (Cloud Minion). Thirteen of these types appear in the biomes' spawn lists. The Mimic, Sentry, Fire Minion and Valkyrie are dungeon mobs.

The Aether has its own mob categories and caps, set by ServerCore: 15 surface monsters, 5 darkness monsters, 4 sky monsters and 1 aerwhale per player.

### Mounts and pets {#mounts-and-pets}

The Moa, Phyg and Flying Cow are mountable animals and take a saddle. A Nature Staff commands tamed Moas, and a Swet Cape lets you ride Swets. Protect Your Moa gives Moas chests and craftable Moa Armor. See [Animals, Pets & Mounts](wiki:animals-and-taming) for taming in general.

### The three dungeon bosses {#the-three-dungeon-bosses}

All three bosses use the mod's default health and are covered by Boss Ultimatum. Each drops the key to the treasure chest in its own boss room. The Slider only wakes and takes damage from a pickaxe, and the Valkyrie Queen takes 10 Victory Medals from you when the fight starts.

| Boss | Dungeon | HP | Main drops | Quest |
|---|---|---:|---|---|
| Slider | Bronze Dungeon | 400 | Bronze dungeon key, 7 to 9 carved stone | *The Slider*, *A Bronze Key*; in *Titans of Nytheria*: *Too Square* |
| Valkyrie Queen | Silver Dungeon | 500 | Silver dungeon key, golden sword | *The Valkyrie Queen*, *A Silver Key*; *Too Proud* |
| Sun Spirit | Gold Dungeon | 500 | Gold dungeon key, sun altar | *The Sun Spirit*, *A Gold Key*; *Too Hot* |

According to the quest text, you need 10 Victory Medals before the Valkyrie Queen fight. For more bosses, see [Bosses](wiki:bosses).

### What the dungeon chests hold {#what-the-dungeon-chests-hold}

From the loot tables in the mod jar:

| Dungeon | Notable items |
|---|---|
| Bronze | Neptune armor pieces, Valkyrie Lance, Hammer of Kingbdogz, Cloud Staff, Flaming Sword, Phoenix Bow, Sentry Boots, Shield of Repulsion, zanite tools and armor, the music disc *Slider's Wrath* |
| Silver | Holy Sword, Lightning Sword, Invisibility Cloak, Regeneration Stone, Valkyrie armor and tools, gravitite gear, the Valkyrie Cape (allowed by the pack config), two music discs |
| Gold | Phoenix armor, gravitite armor and tools, Life Shards, Healing Stone, Ice Ring and Ice Pendant, Golden Gummy Swets |

## Dangers and what to bring {#dangers-and-what-to-bring}

- **Falling.** The pack does not turn off falling out of the Aether into the Overworld. The entry kit includes Golden Parachutes.
- **Tools.** Bring Aether tools, because other tools are debuffed on Aether blocks.
- **Gear for the dungeons.** The chapter *Three Locked Dungeons* asks for a cloud staff, a flaming sword and a valkyrie lance, and the first chapter expects zanite and gravitite armor.
- **Mimics.** Some chests in the first labyrinth have teeth. The optional quest *A Chest That Bites* suggests opening them with a sword in your other hand. A Mimic always leaves a chest behind.
- **Dungeon guards.** Stone sentries roll out of the walls when you step wrong. Fight them one at a time in the corridors. The quest *Chest Guards* asks for eight.
- **Sealed doors.** Every dungeon seals itself until its guardian has fallen, so you cannot skip the boss.

:::warning Falling out of the Aether
If you fall out of the Aether you land in the Overworld. Keep your Golden Parachutes with you.
:::

### Tips for groups {#tips-for-groups}

- **Make Aether tools before you mine.** Other tools are debuffed on Aether blocks. A skyroot pickaxe comes first, then a holystone pickaxe (three holystone and two sticks) and zanite tools (a pickaxe is three zanite gemstones and two sticks).
- **Each of you needs a parachute.** A Golden Parachute is four golden aerclouds in a square. The quest *Safe Landing* warns that a real fall is longer than thirty paces, so open the canopy early. The quest gives you one as a reward and suggests keeping a second one for the next jump.
- **Gather the 10 Victory Medals together.** Each lesser Valkyrie in the silver halls drops one when beaten. Fight them one at a time. The Valkyrie Queen will not see anyone with fewer than ten.
- **Bring fire resistance for the gold dungeon.** The Sun Spirit hangs over a floor of fire and answers every hit with a fireball.
- **Mount up.** A saddled Moa, Phyg or Flying Cow is the safest way across island gaps. Protect Your Moa adds chests and armour to Moas.
- **Carry an Explorer's Compass (optional).** The quest *A Compass for Dungeons* describes the recipe: a recovery compass, two netherite, two iron and four eyes of ender. It points at ruins and saves long flights over empty cloud.

## In the quest book {#in-the-quest-book}

**The Sky Above** has 3 chapters and 99 quests: *The Glowstone Door*, *Three Locked Dungeons* and *Gravitite and the Moa*. The [chapter map](wiki:quest-book#chapter-map) shows the whole book.

## See also {#see-also}

- [Dimensions](wiki:dimensions) - all nine dimensions and how to enter them
- [Bosses](wiki:bosses) - every boss in the pack, with the counting rule
- [Animals, Pets & Mounts](wiki:animals-and-taming) - taming Moas and other mounts
- [The Otherside](wiki:dimension-otherside) - the next dimension on the quest road
- [Controls](wiki:controls) - the Aether keys in context
