---
title: L_Ender's Cataclysm Bosses
slug: bosses-cataclysm
section: Story & quests
summary: The eight boss-bar bosses and three mini-bosses of L_Ender's Cataclysm. Where each arena is, how to start every fight, HP, attacks, tactics, exact drops, recipes and quests.
---
[L_Ender's Cataclysm](wiki:mods/l-ender-s-cataclysm) adds eight bosses with a boss bar and three mini-bosses, spread over the Overworld, the Nether and the End. This page belongs to the [Bosses](wiki:bosses) hub and covers every fight from the first step to the last drop. Cataclysm is a NeoForge mod. It runs in Nytheria on Fabric through [Wayfarer's Compat](wiki:mods/wayfarer-s-compat), Navrelis's compatibility layer based on Kilt.

The numbers on this page come from the mod's jar (loot tables, recipes, structures, advancements), from the mod's code, and from the pack's own config `cataclysm-common.toml`. The pack leaves every health and attack multiplier at 1.0, so the mod's own values are what you meet. Attack lists and attack damage come from the mod code and from a fan guide that was checked against the code, and nobody tested the fights in play for this page. The tactics are advice, not a report from a fight.

## At a glance {#at-a-glance}

| Boss | Where | HP | Armor | Attack | How the fight starts | Quest chapter |
|---|---|---:|---:|---:|---|---|
| Ignis | Burning Arena, Nether | 450 | 10 | 14 | Burning Ashes on the Altar of Fire | Two Arenas in the Nether |
| Netherite Monstrosity | Soul Forge, Nether | 600 | 12 | 25 | Walk close, or hit it. It wakes up | Two Arenas in the Nether |
| Ender Guardian | Ruined Citadel, End | 333 | 20 | 16 | Stand within 6 blocks of the Altar of Void | The Last Arena |
| The Harbinger | Ancient Factory, underground | 390 | 12 | 9 | Right-click it with a Nether Star | Sand, Iron and Ice |
| The Leviathan | Sunken City, deep ocean | 400 | 10 | 15 | Abyssal Sacrifice on the Altar of Abyss | Under the Waves |
| Ancient Remnant | Cursed Pyramid, Overworld | 450 | 12 | 25 | Right-click it with a Necklace of the Desert | Sand, Iron and Ice |
| Maledictus | Frosted Prison, Overworld | 420 | 10 | 13 | Strange Key, Door of Seal, Cursed Tombstone | Sand, Iron and Ice |
| Scylla | Acropolis, floating over the ocean | 390 | 12 | 18 | Right-click her while she sleeps | Under the Waves |

The three mini-bosses (Ender Golem, Amethyst Crab, Ignited Revenant) are in [their own section](wiki:bosses-cataclysm#mini-bosses).

## Before you go in {#before-you-go-in}

- **Boss Ultimatum does not cover these bosses.** Its rule about healing a boss after repeated deaths does not apply here. See [Boss Ultimatum](wiki:bosses#boss-ultimatum).
- **Player Difficulty counts the kills.** In [Player Difficulty](wiki:mods/player-difficulty) the Cataclysm is one step of the progression ladder ("U2 Cataclysm"). The step counts as done when you have killed four of the eight bosses. See [Difficulty and player scaling](wiki:difficulty-scaling).
- **The ability keys.** The helmet, chestplate and boots abilities are on the [[X]] wheel. The main ability of a weapon or armor piece ("Cataclysm Ability") has no key, so bind it yourself: open **Key Binds**, search "Cataclysm" and give it a key. See [Controls](wiki:controls#combat-and-abilities).
- **Block damage.** The pack's config sets "ignore mob griefing" to true for all eight boss-bar bosses. They break blocks even when the `mobGriefing` game rule is off. The Ender Golem, the Kobolediator and the Clawdian do not ignore the rule. Fight away from your base.
- **Damage caps.** The config limits how much one hit and one second of a boss's damage can deal (the cap per hit is in each boss section). Heavy single hits do not get bigger than that.
- **Healing.** All eight heal 25 HP per second while they have no target, so walking away to rest does not work. Hitting one in melee stops the healing for about 10 seconds, according to the guide.
- A Totem of Undying works from an accessory slot with [Charm of Undying (Fabric/Forge/Quilt)](wiki:mods/charm-of-undying-fabric-forge-quilt). See [Armor and accessories](wiki:armor-and-accessories).
- Dying is not the end. Your things wait in a grave.

## Finding the arenas {#finding-the-arenas}

Each arena is a structure with its own spacing grid in Nytheria. The full table is on [Structures and dungeons](wiki:structures#boss-lairs). The four with a pack value (Burning Arena, Cursed Pyramid, Frosted Prison and Acropolis) use a spacing of 56 chunks and a separation of 35, and **never generate within 1,000 blocks of the world's centre**, so walk outward before you search.

| Structure | Where it generates | Grid (chunks) |
|---|---|---|
| Burning Arena | Nether Wastes, Magma Land and Ash Barrens | 56 / 35 |
| Soul Forge | Eight Nether biomes, including crimson forest, nether wastes, soul sand valley and warped forest | 60 / 50 |
| Ruined Citadel | End highlands and End midlands | 50 / 25 |
| Ancient Factory | Underground, start about y -30 | 112 / 70 |
| Sunken City | Deep oceans | 100 / 70 |
| Cursed Pyramid | 28 biomes (deserts, badlands and savannas) | 56 / 35 |
| Frosted Prison | 14 snowy biomes | 56 / 35 |
| Acropolis | Six ocean biomes (warm, lukewarm and plain oceans), floating at about y 200 | 56 / 35 |
| Amethyst Nest | Lush caves, underground | 32 / 8 |

You can also use `/locate structure cataclysm:<name>`, for example `cataclysm:soul_black_smith` for the Soul Forge. The mod has eight **Eyes**. Right-click one and it flies toward the nearest matching structure within 100 chunks. It is not used up when thrown and has a 3-second cooldown.

| Eye | Points to | Recipe |
|---|---|---|
| Eye of Flame | Burning Arena | Row 1: three Blaze Powder. Row 2: Netherite Scrap, Eye of Ender, Netherite Scrap. Row 3: three Soul Sand |
| Eye of Monstrous | Soul Forge | Lava Bucket, Netherite Scrap, Blackstone and an Eye of Ender in a ring (Blackstone left and right of the Eye, Netherite Scrap above and below, Lava Buckets in the corners) |
| Eye of Void | Ruined Citadel | Row 1: Purpur Pillar, Shulker Shell, Purpur Pillar. Row 2: End Stone Bricks, Eye of Ender, End Stone Bricks. Row 3: Purpur Block, Shulker Shell, Purpur Block |
| Eye of Mech | Ancient Factory | Eye of Ender in the middle, Iron Ingots above, below, left and right, Redstone Blocks in the corners |
| Eye of Abyss | Sunken City | Eye of Ender in the middle, Obsidian above, below, left and right, Crying Obsidian in the corners |
| Eye of Desert | Cursed Pyramid | Row 1: Gold Ingot, Chiseled Sandstone, Emerald. Row 2: Dead Bush, Eye of Ender, Cactus. Row 3: Rotten Flesh, Chiseled Sandstone, Bone |
| Eye of Curse | Frosted Prison | Row 1: Gold Ingot, Bone, Gold Ingot. Row 2: Phantom Membrane, Eye of Ender, Phantom Membrane. Row 3: Gold Ingot, Rotten Flesh, Gold Ingot |
| Eye of Storm | Acropolis | Row 1: Prismarine Shard, Lightning Rod, Prismarine Shard. Row 2: Diamond, Eye of Ender, Diamond. Row 3: Prismarine Crystals, Water Bucket, Prismarine Crystals |

Only the Eye of Flame has a quest. The End Remastered mod has its own "cursed eye" item. It is a different thing from Cataclysm's Eye of Curse.

### Fighting a boss again {#fighting-a-boss-again}

When one of five bosses dies (Ender Guardian, Netherite Monstrosity, Harbinger, Ancient Remnant, Scylla), it leaves a **Boss Respawner** block at its home. The block has no recipe. Right-click it with the boss's own Eye (Eye of Void, Monstrous, Mech, Desert or Storm) and one Eye is used up. About one second later, if a player is within 9 blocks and the world is not on Peaceful, the boss appears again and the block is gone. The quest *A Respawner Block* asks you to use one.

The other three work differently. Ignis and the Leviathan keep their altars, so you feed them again. Maledictus leaves a new Cursed Tombstone, and you light it again after its recharge of about a minute.

## Ignis {#ignis}

Ignis is a fire knight with a sword and a big shield. He fights in an arena in the Nether, and his three phases get faster and angrier.

### Where to find him {#where-to-find-him}

The Burning Arena generates in Nether Wastes, Magma Land and Ash Barrens (grid 56 / 35, never within 1,000 blocks of the centre). The Eye of Flame points to it. Inside it holds the Altar of Fire and two Ignited Revenants. Ignited Berserkers (65 HP, attack 7.5) spawn in Nether fortresses after Ignis has died once in the world.

### How to summon him {#how-to-summon-him}

1. Get **Burning Ashes**. They are crafted from four Dying Embers in a 2 by 2 square. The first Ashes come from an Ignited Revenant, which drops one every time. Later you can also farm Dying Embers from Ignited Berserkers (0 to 2 per kill).
2. Right-click the Altar of Fire with the Ashes. One item goes into the altar. A different item pops the Ashes back out.
3. After about 6 seconds the altar clears blocks around itself (3 blocks to each side and 3 up), breaks Basalt in a wider box, uses up the Ashes and spawns Ignis 3 blocks above it.

The altar does not check difficulty or players, and the altar stays afterwards. The altar block hurts you if you stand in it (campfire damage). The quest *Altar of Fire* gives you one Burning Ashes.

### Health and attacks {#health-and-attacks}

| Stat | Value | Source |
|---|---|---|
| HP | 450 | code |
| Armor | 10 | code |
| Attack damage | 14 | code |
| Damage cap | 20 per hit, 14 per second, range 15 | pack config |
| XP | 500 | code |
| Phase 2 | at 300 HP (soul flame, blue) | code |
| Phase 3 | at 150 HP (berserk, shield gone) | code |

Attacks, with numbers from the guide:

- **Sword and shield.** Overhead and sweeping sword swings, a shield smash and body checks. His poke and skewer give you **Blazing Brand**. It stacks to level V, each level strips 20 % of your armor and toughness, and it heals him when he hits you (25 HP at level V). Milk clears it.
- **Fireballs.** A normal fireball and a stronger Abyss fireball. When you stand more than 5 blocks above him he throws volleys.
- **Shield break.** Hit three Abyss fireballs back at him. He breaks the shield himself and roars, which stuns everyone within 12 blocks for 3 seconds.
- **Jump smash and counter-guard.** He has a 12 % chance to guard against a hit.
- **Phase 2.** The same moves, faster, with combos.
- **Phase 3.** Spin attack, upper slash, earth shudders, a reinforced smash about every 90 seconds, and an **ultimate attack** about once a minute within 15 blocks. He takes half damage during its 4-second windup.

### How to fight him {#how-to-fight-him}

- **Alone.** Drink Fire Resistance, bring milk for Blazing Brand, and bring a way to step back out of his reach. The shield only falls when you send three Abyss fireballs back, so stand above him on purpose and bat them away. Cover the floor near the arena edge, because lava waits below. A hit counts at most 20, so a heavy weapon wastes damage. Fast hits are better.
- **In a group.** One player stands higher and plays catcher for the fireballs. Everyone else hits his back. Never all stand in front of the shield.

### Drops {#drops}

| Item | Chance | Amount |
|---|---|---|
| Ignitium Ingot | always | 3 |
| Music Disc Ignis | 10 %, looting does not change it | 1 |
| XP | always | 500 |

### What the drops unlock {#what-the-drops-unlock}

- **Ignitium Ingots** upgrade a netherite piece into Ignitium armor (helmet, chestplate, leggings and boots) at a smithing table with the Ignitium Upgrade Template. They also make The Incinerator, the Bulwark of the Flame and the Blazing Grips, and a Block of Ignitium. See [Crafting with boss drops](wiki:bosses-cataclysm#crafting-with-boss-drops).
- The Annihilator plus an Ignitium Ingot at the Mechanical Fusion Anvil makes The Immolator.

### Quest in the book {#quest-in-the-book}

In the group **Cataclysm**, chapter **Two Arenas in the Nether**: *First Arena Found*, *Burning Ashes*, *Altar of Fire*, *A Revenant Downed*, *Ignis* (needs the Altar of Fire and *Arena Torches*), *Ignited Berserkers* (optional, kill 10), *The Eye of Flame* (optional) and *Both Forges Cold*. In **The Last Arena**, *Ignis Counted*.

## Netherite Monstrosity {#netherite-monstrosity}

The Netherite Monstrosity is a towering golem of netherite blocks with glowing seams. It has the most HP of the eight Cataclysm bosses.

![The Netherite Monstrosity, a towering golem of netherite blocks with glowing seams, stands over the player in a grassy meadow with its boss bar at the top of the screen](img/shots/boss_fight.png =640x360 "The Netherite Monstrosity, summoned in a meadow for this picture. In your world it waits in the Soul Forge.")

### Where to find it {#where-to-find-it}

The Soul Forge generates in eight Nether biomes, among them the crimson forest, nether wastes, soul sand valley and warped forest (grid 60 / 50). The Eye of Monstrous points to it. The Monstrosity stands in the forge and a Netherite Ministrosity waits below it.

### How to summon it {#how-to-summon-it}

You do not need an item. It **sleeps** in the forge and wakes when a player gets within about 16 blocks with a clear line of sight, or when anyone hurts it. Standing up takes about 2 seconds, and you can already hit it. Spawned by command, egg or spawner it is awake at once. After a kill you use an Eye of Monstrous on the Boss Respawner.

### Health and attacks {#health-and-attacks-2}

| Stat | Value | Source |
|---|---|---|
| HP | 600 | code |
| Armor and toughness | 12 and 5 | code |
| Attack damage | 25 | code |
| Damage cap | 25 per hit, 20 per second, range 18 | pack config |
| XP | 500 | code |
| Berserk phase | at 240 HP (40 %) | code |

Attacks, with numbers from the guide:

- **Ground smash.** Within about 6 blocks. 25 damage plus 8 % of your maximum health, and it disables a shield for 6 seconds.
- **Shoulder charge.** From about 6 blocks. 10 damage, Bone Fracture (slowness) for 5 seconds, and it breaks blocks.
- **Overpower.** Fists punch the ground, flame-jet lines follow, then a rock shockwave reaches about 15 blocks (about 17 per hit).
- **Lava bombs.** From 14 blocks or more, three at a time. They leave lava for about 20 seconds. After three volleys it must stand in lava and drains the lava within 16 blocks to heal 45 HP.
- **Flare bombs.** From 10 blocks or more, a volley of five (7 damage and burning), each with four flame jets.
- **Berserk.** At 240 HP it roars, takes no body damage during the roar, adds fire to its smash and doubles its flame jets.

Head hits do 1.5 times damage. It is immune to fire. The official wiki says the berserk starts at 25 %. The pack's jar says 40 %, and this page uses the jar.

### How to fight it {#how-to-fight-it}

- **Alone.** Drink Fire Resistance. Hold a shield for the bombs and the charge, but lower it before a smash. Aim bows at the head and lead the fight away from lava.
- **In a group.** One player kites at 10 to 14 blocks during the bomb phases while the others hit its legs. When it drops to 240 HP, everyone steps back for the roar.

### Drops {#drops-2}

| Item | Chance | Amount |
|---|---|---|
| Infernal Forge | always | 1 |
| Monstrous Horn | always | 1 |
| Lava Power Cell | always | 16 to 24 |
| Music Disc Netherite Monstrosity | 10 % | 1 |
| XP | always | 500 |

### What the drops unlock {#what-the-drops-unlock-2}

- **Monstrous Horn**, a netherite helmet and a Netherite Upgrade Template make the **Monstrous Helm** at a smithing table.
- **Infernal Forge** is a weapon. It also fuses with a Void Core into the Void Forge and with Astrape into Brontes.
- **Lava Power Cell** tames the Netherite Ministrosity (120 HP, a pet and not a boss). The Netherite Effigy item calls one for you. It is crafted from a Netherite Ingot, Nether Bricks, a Redstone Block, a Totem of Undying and Gold Ingots.

### Quest in the book {#quest-in-the-book-2}

In **Two Arenas in the Nether**: *Soul Forge*, *A Ministrosity Summoned*, *A Power Cell Offered*, *A Ministrosity*, *Forge Guard* (kill the Ministrosity), *Netherite Monstrosity* and *Both Forges Cold*. In **The Last Arena**, *Monstrosity Counted*.

## Ender Guardian {#ender-guardian}

The Ender Guardian is a heavily armored End guard with huge fists. It lives in a ruined citadel on the main End islands.

### Where to find it {#where-to-find-it-2}

The Ruined Citadel generates on End highlands and midlands (grid 50 / 25) and keeps away from End cities. The Eye of Void points to it. The Altar of Void sits inside, and Ender Golems walk the halls.

### How to summon it {#how-to-summon-it-2}

No item is needed. When a player stands within 6 blocks of the Altar of Void and the world is not on Peaceful, the altar spawns the Ender Guardian and **breaks itself**. So one citadel gives one fight until the Boss Respawner appears. After the kill, use an Eye of Void on it.

### Health and attacks {#health-and-attacks-3}

| Stat | Value | Source |
|---|---|---|
| HP | 333 | code |
| Armor | 20 (15 in phase 2) | code, guide |
| Attack damage | 16 | code |
| Damage cap | 22 per hit, 13 per second, range 12 | pack config |
| XP | 300 | code |
| Phase 2 | at 166 HP (50 %) | code |

Attacks, with numbers from the guide:

- **Phase 1.** Punches, **Gravity Punch** (pulls everyone within 12 blocks toward it), an uppercut with nine homing bullets (6 damage and Levitation), a stomp with Void Runes (9 damage), a teleport punch, and a Void Vortex with a Rocket Punch when you stand 3 or more blocks above it. Arrows and tridents bounce off its helmet, and shulker bullets never hurt it.
- **Phase 2.** The helmet breaks and its armor drops. **Mass Destruction** (fists slam for about 18 and break End stone and purpur about 15 blocks around), a triple stomp, an uppercut that sends seven rune lines, and **Air Strike** (it teleports above you for about 24 damage, roughly every 30 seconds).

### How to fight it {#how-to-fight-it-2}

- **Alone.** Fight in melee in phase 1, because ranged hits bounce off. Do not build height, or the vortex finds you. In phase 2 a bow or crossbow works.
- **In a group.** Spread out so Gravity Punch and the teleport punch only reach one player. Keep someone close so it always has a target, because with no target it regains 25 HP per second.

### Drops {#drops-3}

| Item | Chance | Amount |
|---|---|---|
| Gauntlet of Guard | always | 1 |
| Music Disc Ender Guardian | 10 % | 1 |
| XP | always | 300 |

### What the drops unlock {#what-the-drops-unlock-3}

- **Gauntlet of Guard** is a weapon. At the Mechanical Fusion Anvil it becomes the Gauntlet of Bulwark (with a Bulwark of the Flame) or the Gauntlet of Maelstrom (with a Sandstorm in a Bottle).
- The Eye of Void (for the Boss Respawner) is the only other thing the fight is tied to.

### Quest in the book {#quest-in-the-book-3}

In **The Last Arena**: *A Quiet Citadel*, *Ruined Citadel*, *Altar of Void* (place six torches), *An Ender Golem*, *Ender Guardian*, *Altar Rebuilt* (optional, kill it again), *A Respawner Block*, *Guardian Counted* and *Ability Wheel Set* (use the Gauntlet of Guard). Remember that the ability needs a key you set yourself.

## The Harbinger {#the-harbinger}

The Harbinger is a flying war machine of the Ancient Factory. It shoots missiles and lasers, and it is only vulnerable to certain things.

### Where to find it {#where-to-find-it-3}

The Ancient Factory generates underground (start about y -30, grid 112 / 70). The Eye of Mech points to it. The factory is walled with Dungeon Blocks, and you have to find the intended entrance. The Harbinger waits dormant inside, and factory guards (The Prowler, 160 HP) patrol the halls.

### How to summon it {#how-to-summon-it-3}

**Right-click the dormant Harbinger with a Nether Star.** The star is used up, the Harbinger activates, and it heals to full HP. No other item works. The Nether Star is the Wither's drop. After a kill use an Eye of Mech on the Boss Respawner.

### Health and attacks {#health-and-attacks-4}

| Stat | Value | Source |
|---|---|---|
| HP | 390 | code |
| Armor | 12 | code |
| Attack damage | 9 | code |
| Knockback resistance | 50 % | code |
| Damage cap | 22 per hit, 14 per second, range 35 | pack config |
| XP | 300 | code |
| Phase 2 (enraged) | at 195 HP (50 %) | code |

Attacks, with numbers from the guide:

- **Missile mode and laser mode** alternate every 15 seconds. Wither Missiles (8 damage), homing missile volleys and Laser Beams (5).
- **Wither Howitzers.** Five shells, seven when enraged.
- **Charge.** Melee damage plus a share of your maximum health, and it smashes terrain.
- **Death Laser.** After three overload points. 5 damage plus 5 % of your maximum health, and it sets you on fire when enraged.
- **Enraged.** It deflects arrows.
- **EMP blocks.** Damage from an EMP block is the only thing that stuns it. Power an EMP block next to it with a lever or redstone for about 5 seconds of free hits. Each block fires once.

### How to fight it {#how-to-fight-it-3}

- **Alone.** Use pillars or walls as cover against the laser, save the EMP stun for burst damage, and fight in melee in phase 2 because arrows are deflected. The official wiki gives an attack of 8 and full knockback resistance. The jar says 9 and 50 %, and this page uses the jar.
- **In a group.** One player pulls it beside an EMP pillar while another works the lever.

### Drops {#drops-4}

| Item | Chance | Amount |
|---|---|---|
| Block of Witherite | always | 1 |
| Music Disc The Harbinger | 10 % | 1 |
| XP | always | 300 |

### What the drops unlock {#what-the-drops-unlock-4}

- **Block of Witherite** becomes nine Witherite Ingots. They are the metal for the Mechanical Fusion Anvil, the Wither Assault Shoulder Weapon, the Laser Gatling and the Meat Shredder. See [Crafting with boss drops](wiki:bosses-cataclysm#crafting-with-boss-drops).

### Quest in the book {#quest-in-the-book-4}

In **Sand, Iron and Ice**: *Ancient Factory*, *Factory Guards* (kill three), *Harbinger Woken* (give it a Nether Star), *The Harbinger*, *Witherite Block* and *Fusion Anvil*. In **The Last Arena**, *Harbinger Counted*.

## The Leviathan {#the-leviathan}

The Leviathan is a giant sea beast with tentacles and a tail. It fights in deep water, and it cannot be damaged when its eyes are above the surface.

### Where to find it {#where-to-find-it-4}

The Sunken City generates in deep oceans (grid 100 / 70). The Eye of Abyss points to it. The **Altar of Abyss** sits at the bottom of the lower pool. The **Altar of Amethyst** in the city is not a summoner. It only blesses crab meat (see [Mini-bosses](wiki:bosses-cataclysm#mini-bosses)).

### How to summon it {#how-to-summon-it-4}

Right-click the Altar of Abyss with an **Abyssal Sacrifice**. After about 6 seconds the altar clears a column of 7 by 7 blocks and 6 blocks up, spawns the Leviathan and uses up the item. There is no check for difficulty or players, and no Boss Respawner. A second Sacrifice during the fight calls a second Leviathan.

The Abyssal Sacrifice is a shapeless recipe of nine items: Nautilus Shell, Athame, a Crystallized Coral **or** a Coral Chunk, a Diamond Block, Heart of the Sea, an Emerald Block, an Iron Block, an Amethyst Block and a Gold Block.

- **Athame** drops from Deepling Priests and Deepling Warlocks every time.
- **Crystallized Coral** is made from four Crystallized Coral Fragments in a 2 by 2 square. The Coral Golem drops the fragments.
- **Coral Chunk** drops from Coralssus, a mount that deeplings ride.

Coral Golems, Priests and Warlocks only spawn in the open deep ocean after the first Leviathan kill. Before that, the priests that the Sunken City places by hand are your Athame source. Where the first coral piece comes from before the first kill is not confirmed.

### Health and attacks {#health-and-attacks-5}

| Stat | Value | Source |
|---|---|---|
| HP | 400 | code |
| Armor | 10 | code |
| Attack damage | 15 | code |
| Damage cap | 20 per hit, 15 per second, range 38 | pack config |
| XP | 500 | code |
| Phase 2 | at 200 HP (50 %) | code |
| Out of water | immune, with a chat message | config `immune_out_of_water` |

Attacks, with numbers from the guide:

- **Bite** (about 24 and a 5-second stun), **tentacle strikes** (about 16) and **tail whip** (about 16 plus Bone Fracture).
- **Tentacle grab.** 17 damage and a hold of about 8 seconds, which charges its Abyss Blast.
- **Tongue pull** from 26 or more blocks away.
- **Rush.** A roar, Darkness within 48 blocks and about 16 per hit. Hitting it during the windup cancels the rush and stuns it for 4 seconds.
- **Abyss Blast** (10 per hit and stacking Abyssal Burn), **Abyss Portals**, **Abyss Mines** (10 seconds of Abyssal Fear, which stops healing) and the **Dimensional Rift** (10 per hit for 30 seconds).
- **Phase 2.** About 10 seconds of transformation while it cannot be hurt, then homing Abyss Orbs.

**Blessed Amethyst Crab Meat** clears Abyssal Burn, Fear and Darkness.

### How to fight it {#how-to-fight-it-4}

- **Alone.** You need water breathing (Conduit, Respiration or a potion). Keep it in the water, since it takes no damage with its eyes above the surface. A trident with Impaling works. Clear the deeplings of the lower level first, and bring Blessed Amethyst Crab Meat. Keep valuable blocks out of the 7 by 7 column above the altar.
- **In a group.** One player stays at range to bait the rush while melee players hit the tail and body. Share the crab meat.

### Drops {#drops-5}

| Item | Chance | Amount |
|---|---|---|
| Tidal Claws | always | 1 |
| Abyssal Egg | always | 1 |
| Music Disc The Leviathan | 10 % | 1 |
| XP | always | 500 |

### What the drops unlock {#what-the-drops-unlock-5}

- **Tidal Claws** are a weapon.
- **Abyssal Egg** hatches into a Baby Leviathan pet. The guide says it takes about ten minutes.
- The first kill also starts the natural spawns of Coral Golems, Priests and Warlocks, which you need for further Sacrifices.

### Quest in the book {#quest-in-the-book-5}

In **Under the Waves**: *The Sunken City*, *Altar of the Abyss*, *Abyssal Sacrifice*, *Abyssal Egg*, *Tidal Claws*, *The Leviathan*, *Two Seas Quiet*, *A Lionfish Down* and *Deepling Band*. In **The Last Arena**, *Leviathan Counted*.

## Ancient Remnant {#ancient-remnant}

The Ancient Remnant is a huge undead sand beast that sleeps in the lowest hall of the Cursed Pyramid. It cannot be damaged while it sleeps.

### Where to find it {#where-to-find-it-5}

The Cursed Pyramid generates in 28 biomes (deserts, badlands and savannas), grid 56 / 35, never within 1,000 blocks of the centre. The Eye of Desert points to it. The Remnant lies in the lower hall. The pyramid also holds Kobolediators (180 HP, wake within about 16 blocks), Koboletons and Wadjets (150 HP). Kill or avoid the Kobolediator first.

### How to summon it {#how-to-summon-it-5}

You need a **Necklace of the Desert**. It has no recipe. You brush it out of **Suspicious Sand** inside the pyramid:

1. Bring a Brush (the quest *A Brush Crafted* covers it).
2. Brush the suspicious sand blocks in the pyramid. Some blocks always hold the necklace, mostly in the lower hall. The ordinary ones hold it only 1 time in 9, next to pottery sherds, a diamond, an emerald, TNT or gunpowder. Which parts of the pyramid generate differs from one pyramid to the next.
3. Right-click the sleeping Remnant with the necklace. The necklace is used up and the Remnant stands up, which takes about 4 seconds.

After a kill use an Eye of Desert on the Boss Respawner. A respawned Remnant is awake at once.

### Health and attacks {#health-and-attacks-6}

| Stat | Value | Source |
|---|---|---|
| HP | 450 | code |
| Armor and toughness | 12 and 4 | code |
| Attack damage | 25 | code |
| Damage cap | 21 per hit, 14 per second, range 14 | pack config |
| XP | 500 | code |
| Phase 2 | at 225 HP (50 %): roar, short invulnerability, then 1 HP per second of regeneration and double stomps | code |

Attacks, with numbers from the guide:

- **Bite** (about 35), **tail swing** (about 27 and a 5-second stun) and **stomp wave** (about 23, up to 19 blocks).
- **Earthquake.** Three slams (about 26) with ripples (11). Jump to avoid them.
- **Sandstorm Roar.** Three sandstorms for 15 seconds (7 magic damage) and the **Curse of Desert**, which reverses your controls.
- **Ancient Desert Steles.** 11 each plus the curse.
- **Charge.** Needs a full rage meter. 50 damage plus 10 % of your maximum health per hit, and it ends with a 6-second stun that is your damage window.

It is undead, so Smite works. It is immune to fire. Arrows and tridents do nothing unless it is stunned after a charge.

### How to fight it {#how-to-fight-it-5}

- **Alone.** Bring a Smite weapon and milk for the Curse of Desert. Jump over the quake ripples and hit it during the charge stun.
- **In a group.** Spread out so the charge can only follow one player.

### Drops {#drops-6}

| Item | Chance | Amount |
|---|---|---|
| Block of Ancient Metal | always | 1 |
| Remnant Skull | always | 1 |
| Sandstorm in a Bottle | always | 1 |
| Music Disc Ancient Remnant | 10 % | 1 |
| XP | always | 500 |

### What the drops unlock {#what-the-drops-unlock-6}

- **Block of Ancient Metal** becomes nine Ancient Metal Ingots for the Ancient Spear and other gear.
- **Sandstorm in a Bottle** makes the Gauntlet of Maelstrom (with a Gauntlet of Guard) and Wrath of the Desert (with a Cursed Bow) at the Mechanical Fusion Anvil.
- **Remnant Skull** calls a Modern Remnant pet when you use it on the ground.

### Quest in the book {#quest-in-the-book-6}

In **Sand, Iron and Ice**: *Desert Site*, *Cursed Pyramid*, *Suspicious Sand Found*, *Pyramid Brush*, *Desert Necklace*, *Remnant Woken*, *Sand Husks* (kill 10 koboletons), *Ancient Remnant*, *Ancient Metal* and *Three Giants Down*. In **The Last Arena**, *Remnant Counted*.

## Maledictus {#maledictus}

Maledictus is a cursed warrior with a mace and a halberd. He is sealed in the Frosted Prison.

### Where to find him {#where-to-find-him-2}

The Frosted Prison generates in 14 snowy biomes, grid 56 / 35, never within 1,000 blocks of the centre. The Eye of Curse points to it. The Cursed Tombstone is in the bottom level. The Door of Seal (40 blocks) closes the sealed room, and Aptrgangrs and draugr guard the levels.

### How to summon him {#how-to-summon-him-2}

1. Kill an **Aptrgangr** (160 HP). It always drops a **Strange Key**.
2. Right-click the **Door of Seal** with the Strange Key. The key is not used up.
3. Right-click the **Cursed Tombstone**. It must have charged for about a minute after it generated. If it says its power is still weak, wait. When it lights, it shakes the screen, clears blocks around it, spawns Maledictus and destroys itself. Any item or an empty hand works. The tombstone does not check the difficulty.

After a kill, Maledictus leaves a new tombstone. Wait for its recharge of about a minute and light it again. There is no Boss Respawner.

### Health and attacks {#health-and-attacks-7}

| Stat | Value | Source |
|---|---|---|
| HP | 420 | code |
| Armor | 10 | code |
| Attack damage | 13 | code |
| Damage cap | 20 per hit, 13 per second, range 14 | pack config |
| XP | 500 | code |
| Phases | at 210 HP (50 %) and 105 HP (25 %), they add dash chains and halberd rings | code |

Attacks, with numbers from the guide:

- **Mace combos** and uppercuts, **leap smash** and **air slams** (mace shockwaves and halberd rings).
- **Phantom Arrows.** 5 damage each, homing.
- **Phantom Halberds.** 11 damage, ignores armor and shields. The floor is marked beforehand.
- **Grab.** From 9 blocks. It ends in a slam that ignores shields and Protection. He cannot be hurt while holding someone.
- **Battle Cry.** A 7-block explosion, only with stored rage.
- **Rage.** One point for every hit that lands on you, up to 5, each adding 20 % damage. One point fades every 10 seconds without a hit.

### How to fight him {#how-to-fight-him-2}

- **Alone.** He is undead, so Smite works. Step off the marked floor squares, do not trade hits to build his rage, and carry a Totem of Undying for the grab slam and the battle cry.
- **In a group.** Spread out so the grab only takes one player. Use the time while he holds someone to heal, not to attack.

### Drops {#drops-7}

| Item | Chance | Amount |
|---|---|---|
| Cursium Ingot | always | 3 to 4 |
| Music Disc Maledictus | 10 % | 1 |
| XP | always | 500 |

### What the drops unlock {#what-the-drops-unlock-7}

- **Cursium Ingots** upgrade a netherite piece into Cursium armor (with the Cursium Upgrade Template), and make the Soul Render, the Cursed Bow, The Annihilator and a Block of Cursium. They need **Black Steel Ingots** too, which the Aptrgangr drops (1 to 2 per kill) and prison chests hold. See [Crafting with boss drops](wiki:bosses-cataclysm#crafting-with-boss-drops).

### Quest in the book {#quest-in-the-book-7}

In **Sand, Iron and Ice**: *Frosted Prison*, *Prison Guards*, *Strange Key*, *The Altar's Price*, *Maledictus* and *Cursium Ingot*. In **The Last Arena**, *Maledictus Counted*.

## Scylla {#scylla}

Scylla is the Storm Empress. She waits on a floating Acropolis high above the ocean, with an anchor and a lightning spear.

### Where to find her {#where-to-find-her}

The Acropolis generates over six ocean biomes (warm, lukewarm and plain oceans), floating at about y 200, grid 56 / 35, never within 1,000 blocks of the centre. The Eye of Storm points to it. Acropolis guards are the Clawdian (225 HP, a structure mob and not a boss), Cindaria, Hippocamtus, Drowned Host, Symbiocto and Urchinkin. Carry a Water Bucket or bridge blocks, since you are fighting at y 200 over open water.

### How to summon her {#how-to-summon-her}

**Right-click Scylla while she sleeps**, with any item or an empty hand. She wakes, heals to full and her boss bar shows. That is all. The anchor she holds is not the trigger. After a kill use an Eye of Storm on the Boss Respawner, and she stays where she was woken.

### Health and attacks {#health-and-attacks-8}

| Stat | Value | Source |
|---|---|---|
| HP | 390 | code |
| Armor | 12 | code |
| Attack damage | 18, plus up to 5 % of your maximum health | code, guide |
| Damage cap | 21 per hit, 13 per second, range 12 | pack config |
| XP | 500 | code |
| Phases | at 260 HP and 130 HP (a third each) | guide |

Each phase change starts a storm ritual. She cannot be hurt during it and the weather turns to thunder (the pack lets her change the weather).

Attacks, with numbers from the guide:

- **Parry.** Hits from the front build a chance that she blocks your hit. Attack from the side or from behind.
- **Anchor.** Sweeps, smashes, a spin (three hits) and a throw with a hook that drags you.
- **Water Spear** (14) adds **Wetness**: each stack adds 20 % lightning damage, up to 5. **Lightning Spear** (14).
- **Storm Serpents** (homing, 16), **Thunder Cloud**, lightning blasts under your feet and a ground slam wave.
- **Electric Whip** and a whip and spear combo in the last phase.

Lightning ignores armor and shields. Protection still helps.

### How to fight her {#how-to-fight-her}

- **Alone.** Trust Protection or a Totem over armor points. Fight from behind her, hit two or three times and step away to reposition (the cap is 21 per hit). Do not stack Wetness before a lightning attack.
- **In a group.** One player tanks in front for the parry while the others strike from the flank. Make sure not everyone is wet at once.

### Drops {#drops-8}

| Item | Chance | Amount |
|---|---|---|
| Lacrima | always | 8 to 16 |
| Essence of the Storm | always | 3 to 4 |
| Music Disc Scylla | 10 % | 1 |
| XP | always | 500 |

The Clawdian drops 5 to 8 Lacrima and a Chitin Claw.

### What the drops unlock {#what-the-drops-unlock-8}

- **Essence of the Storm** and **Lacrima** make Astrape and Ceraunus (two lightning weapons), the Azure Sea Shield and Azure Seastone. See [Crafting with boss drops](wiki:bosses-cataclysm#crafting-with-boss-drops).
- The Infernal Forge and Astrape fuse into Brontes. The Eye of Storm is the only way to repeat the fight and farm more Essence.

### Quest in the book {#quest-in-the-book-8}

In **Under the Waves**: *The Acropolis*, *Clawdian Shells*, *Scylla*, *Essence of the Storm*, *Lacrima*, *A Storm Item* and *Two Seas Quiet*. In **The Last Arena**, *Scylla Counted*.

## Mini-bosses {#mini-bosses}

The three mini-bosses have no boss bar. They sit in the mod's boss code package.

| Mini-boss | Where | HP | Armor | Attack | Drops |
|---|---|---|---|---|---|
| Ender Golem | Ruined Citadel | 150 | 12 | 10 | Void Core, always |
| Amethyst Crab | Amethyst Nest, lush caves | 200 | 10 | 13 | Crab Meat 4 to 10, Crab Shell 3 to 5 |
| Ignited Revenant | Burning Arena | 80 | 12 | 6 | Burning Ashes, always |

- **Ender Golem.** It stands in the Ruined Citadel (three in total) and attacks on sight. The Void Core fuses with the Infernal Forge into the Void Forge, and with the Wither Assault Shoulder Weapon into the Void Assault Shoulder Weapon. Quest: *An Ender Golem*.
- **Amethyst Crab.** It lives in the **Amethyst Nest**, a small underground structure in lush caves. It also spawns naturally in lush caves. Crab Meat goes into the Altar of Amethyst in the Sunken City: wait about 6 seconds and you get Blessed Amethyst Crab Meat, which gives a 90-second Blessing of Amethyst that clears Abyssal Burn, Fear and Darkness. Crab Shells make Bloom Stone Pauldrons. Quests: *An Amethyst Crab* and *An Amethyst Nest* (optional).
- **Ignited Revenant.** Two stand in every Burning Arena. They drop the Burning Ashes you need for Ignis. Quest: *A Revenant Downed*.

Other tough structure mobs are not counted as bosses: the Wadjet (150 HP), the Kobolediator (180), the Aptrgangr (160) and the Clawdian (225).

## Crafting with boss drops {#crafting-with-boss-drops}

All recipes below are in the pack's jar. Most gear at the end is crafted at a **Mechanical Fusion Anvil** (Witherite Ingots in rows 1 and 3, and Redstone Block, Anvil, Redstone Block in the middle row).

| Result | Recipe | Used for |
|---|---|---|
| Ignitium armor | Netherite piece, Ignitium Ingot and an Ignitium Upgrade Template (smithing). The template: Nether Bricks on the corners, Blaze Powder on the sides and a Netherite Upgrade Template in the middle | Fire armor from Ignis |
| The Incinerator | Netherite Sword, Blaze Rods and Ignitium Ingots | A fire weapon |
| Bulwark of the Flame | Shield, Blaze Rods, Ignitium Ingots and Nether Bricks | A shield |
| Blazing Grips | Eight Nether Bricks around one Ignitium Ingot | A grip |
| Monstrous Helm | Netherite helmet, Monstrous Horn and a Netherite Upgrade Template (smithing) | Armor from the Monstrosity |
| Cursium armor | Netherite piece and Cursium Ingot, with the Cursium Upgrade Template (Gold Ingots, Black Steel Ingots and a Netherite Upgrade Template) | Armor from Maledictus |
| Soul Render, Cursed Bow, The Annihilator | Cursium Ingots with Black Steel Ingots (the bow also needs String) | Weapons from Maledictus |
| Astrape, Ceraunus | Essence of the Storm and Lacrima in a pattern | Lightning weapons from Scylla |
| Azure Sea Shield | Gold Nuggets, Gold Ingot and Lacrima | A shield from Scylla |
| Wither Assault Shoulder Weapon, Laser Gatling, Meat Shredder | Witherite Ingots with gunpowder, redstone and iron | Harbinger weapons |
| The Immolator | The Annihilator plus Ignitium Ingot (fusion) | Cross-boss weapon |
| Brontes | Infernal Forge plus Astrape (fusion) | Cross-boss weapon |
| Void Forge | Infernal Forge plus Void Core (fusion) | Cross-boss weapon |
| Gauntlet of Bulwark | Gauntlet of Guard plus Bulwark of the Flame (fusion) | Cross-boss weapon |
| Gauntlet of Maelstrom | Gauntlet of Guard plus Sandstorm in a Bottle (fusion) | Cross-boss weapon |
| Wrath of the Desert | Cursed Bow plus Sandstorm in a Bottle (fusion) | Cross-boss weapon |

Cross-boss fusions need both parts, so the fights lead into each other. The quest *A Cataclysm Weapon* accepts any one of Astrape, Ceraunus, Soul Render, Cursed Bow, The Annihilator, Meat Shredder, The Incinerator, Laser Gatling or the Black Steel Sword.

## Notes {#notes}

- **Not tested in play.** Everything on this page comes from the jar, the mod code, the pack's config and a fan guide checked against the code. Attack damage and attack lists marked "guide" are the least certain.
- **Pack changes.** The pack changes only the spacing of the four landmarks in the table above. The health and attack multipliers are 1.0. Nothing else in the pack changes Cataclysm's loot or recipes.
- **Not confirmed.** Where the first Coral Chunk or Crystallized Coral for the first Abyssal Sacrifice comes from, and whether the mod's extra mob spawns (Ignited Berserkers, deeplings, the crab) are all active under Wayfarer's Compat. The quest book has a quest for the Berserkers, so they probably do.
- **Official wiki.** The official wiki is partly outdated. It says the Monstrosity goes berserk at 25 % (the jar says 40 %), the Harbinger attacks for 8 (9), the Clawdian has 220 HP (225), and that the Leviathan's immunity depends on `mobGriefing` (not seen in the code).

## In the quest book {#in-the-quest-book}

**Cataclysm** has 4 chapters and 161 quests: *Two Arenas in the Nether*, *Sand, Iron and Ice*, *Under the Waves* and *The Last Arena*. The quest *The Cataclysmfarer* (defeat all eight) follows the mod's own advancement `kill_all_bosses`. The capstone chapter has the optional *Cataclysmfarer Counted*. The [chapter map](wiki:quest-book#chapter-map) shows the whole book.

## See also {#see-also}

- [Bosses](wiki:bosses) - all bosses and mini-bosses in a table.
- [The Nether](wiki:dimension-nether) - Ignis and the Netherite Monstrosity live here.
- [The End](wiki:dimension-the-end) - the Ruined Citadel and the Ender Guardian.
- [Controls](wiki:controls) - the Cataclysm ability keys on X, and the one you bind yourself.
- [Structures and dungeons](wiki:structures) - spacing and where Cataclysm's structures fit among the rest.
- [Bosses of Mass Destruction](wiki:bosses-mass-destruction) - the four boss fights covered by Boss Ultimatum.
- [Twilight Forest bosses](wiki:bosses-twilight-forest) - the other large boss group.
