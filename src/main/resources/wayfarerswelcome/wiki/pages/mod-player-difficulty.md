---
title: Player Difficulty
slug: mod-player-difficulty
section: Mods
summary: How Player Difficulty works in Nytheria. Your own multiplier from 1.00x to 2.50x, what raises and lowers it, the death penalty and relief, the bonus XP and loot, every command and every setting.
---
[Player Difficulty](wiki:mods/player-difficulty) gives every player their own difficulty. Monsters in Nytheria need more damage from you and hit you harder the further you have come, and they ease off when you stop fighting and start building. Nobody else is affected by your number, and nothing about it is a world setting. This page goes deeper than [Difficulty, Death & Graves](wiki:difficulty-scaling), which covers the death penalty, graves and respawning for players.

:::note Version in the pack
Nytheria ships **Player Difficulty 2.0.0** with its default settings, unchanged. The mod was called Nytheria Scaling in its early days, and you may still see "Scaling" in game: the command is `/scaling` and the on-screen line says "Scaling 1.65x".
:::

## What it is and why Nytheria has it {#what-it-is-and-why-nytheria-has-it}

Nytheria has about 40 bosses and a very wide range of gear. A fixed difficulty is either dull for a veteran or brutal for a newcomer, and it is worse when friends play together at different speeds. Player Difficulty fixes this per person. A friend who has just started stays near 1.00x while you can be at 2.00x in the same world, and a pet or summon counts as its owner.

Navrelis wrote the mod for Nytheria. It runs on the server, and the pack ships it on every client as well, because the server refuses clients that do not have it (see [Server owners](wiki:mod-player-difficulty#server-owners)). It adds no items, blocks, effects or attributes. Everything it does is a number you can look up with `/scaling`.

It was built with the pack's own ladder in mind: ten stages from The Road to the Astral bosses, read from your own advancements. Builders are meant to stay comfortable, fighters are meant to be challenged.

## The short version {#the-short-version}

- Your multiplier **M** runs from **1.00x** to **2.50x**.
- At 2.50x a monster needs **2.5 times** the damage from you to die, and deals **2.0 times** the damage to you. Between 1.00x and 2.50x it moves in a straight line. Monster health itself never changes.
- Three dials make your number: what you have **proven** (potential), how you **play now** (playstyle) and a **temporary cut** after a death (relief).
- Builders stay near 1.00x at any gear and any hours. Fighters climb over many hours, and the whole ladder plus the best gear is needed for 2.50x.
- A high multiplier pays back: up to **+100 % experience** per kill and up to a **50 % chance of one extra loot roll** from the monster you kill.
- Dying starts a short penalty (more hunger, less damage), but also a temporary relief on your number.
- The Ender Dragon is never scaled. Bosses get half of each effect.

## What your multiplier does {#what-your-multiplier-does}

The multiplier is the number you see. At the default settings, the damage you deal to a monster is divided by it, and the damage a monster deals to you is multiplied by a smaller factor that rises toward 2.0. This is worked out after armour and enchantments, so your gear still counts in full.

| Your multiplier | Monsters need this much damage from you | Monsters deal this much damage to you | Bosses need | Bosses deal |
|---|---|---|---|---|
| 1.00x | 1.00x | 1.00x | 1.00x | 1.00x |
| 1.25x | 1.25x | 1.17x | 1.13x | 1.08x |
| 1.50x | 1.50x | 1.33x | 1.25x | 1.17x |
| 1.75x | 1.75x | 1.50x | 1.38x | 1.25x |
| 2.00x | 2.00x | 1.67x | 1.50x | 1.33x |
| 2.25x | 2.25x | 1.83x | 1.63x | 1.42x |
| 2.50x | 2.50x | 2.00x | 1.75x | 1.50x |

How the table is made: take `share = (M - 1) / 1.5`. Monsters need `1 + 1.5 x share` times your damage and deal `1 + 1.0 x share` times damage. For bosses, both extras are halved. The columns are rounded.

What is and is not scaled:

| Scaled | Not scaled |
|---|---|
| Damage you deal to monsters (divided by the factor) | Damage between players (also not counted for anything) |
| Damage monsters deal to you (multiplied by the factor) | Falling, lava, drowning and other damage that no monster caused |
| Wither, poison and fire damage that a monster caused | Knockback and the length of effects |
| Hits from your pets and summons, treated as yours | Mob healing and regeneration |
|  | The Ender Dragon, and the training dummy of a dummy mod |

Three more rules keep it fair:

- **One-hit cap.** The extra damage of one scaled hit never takes away more than **70 %** of your maximum health. A hit that was already bigger before scaling passes unchanged.
- **Bosses get half.** A monster counts as a boss when it is in the tag `c:bosses`, the mod's own boss tag or has a boss scoreboard tag. The own tag lists the Warden, the Elder Guardian, the Deeper and Darker Stalker, the Astral bosses and a few more from Cataclysm and Eternal Starlight.
- **Armour comes first.** The factor is applied after armour and enchantments have been worked out, so Protection and your armour keep their full value.

## How your multiplier is made {#how-your-multiplier-is-made}

The formula is `M = 1 + (P - 1) x S x (1 - R)`. In words, what you have proven (P) is switched on by how you play (S) and lowered for a while after a death (R).

### Potential: what you have proven {#potential-what-you-have-proven}

Potential **P** starts at 1.00 and gains four parts. They add up to a possible **2.50**:

| Part | Largest gain | How it grows |
|---|---|---|
| The ladder | 0.80 | Ten stages of the pack, from your own advancements and kills. It rises when you pass a boss or a dimension and almost never falls |
| Gear | 0.30 | Your best armour, max health and weapon, rated from their attributes. The peak you reach is kept and fades by 0.02 per active hour |
| Kill score | 0.25 | A sum of kill values. 63 % of it is reached at a kill score of 1500 |
| Active time | 0.15 | 63 % of it is reached after 40 active hours |

The four gains add up to 0.80 + 0.30 + 0.25 + 0.15 = 1.50, so P reaches 2.50 only when everything is complete.

#### The ladder {#the-ladder}

Each stage has a weight and a count of entries you need. A stage counts by fraction: two of the four entries it needs is half its weight. Once an entry is done it stays done. The scan runs when you join, when you respawn and every 60 seconds. It reads **your own** advancements and kill statistics, not the shared quest team, not experience and not where you stand.

| Stage | Weight | Entries needed | Largest gain to P |
|---|---|---|---|
| S1 The Road | 0.04 | 1 of 2 | 0.032 |
| S2 The Deep | 0.08 | 2 of 4 | 0.064 |
| U1 Twilight Forest | 0.08 | 4 of 8 | 0.064 |
| S3 The Burning Road | 0.10 | 3 of 6 | 0.080 |
| S4 The Sky Above | 0.10 | 3 of 5 | 0.080 |
| U2 Cataclysm | 0.14 | 4 of 8 | 0.112 |
| S5 The Listening Dark | 0.10 | 2 of 4 | 0.080 |
| S6 The Far Shore | 0.12 | 3 of 6 | 0.096 |
| S7 The Stars | 0.12 | 3 of 6 | 0.096 |
| U3 Astral | 0.12 | 3 of 7 | 0.096 |

The entries of each stage, in plain words:

| Stage | Entries (any of these count) |
|---|---|
| S1 The Road | Hero of the Village, Voluntary Exile |
| S2 The Deep | Defeat the Night Lich, defeat the Void Blossom, find an Ancient City, kill the Warden |
| U1 Twilight Forest | The eight progress advancements: Naga, Lich, Labyrinth, Hydra, Knights, Ur-Ghast, Yeti and Glacier |
| S3 The Burning Road | Enter the Nether, defeat the Gauntlet, the Blackstone Golem advancement, kill the Wildfire, a full set of Netherite armour, summon the Wither |
| S4 The Sky Above | Enter the Aether, the bronze, silver and gold dungeons, Gravitite armour |
| U2 Cataclysm | Kill Ignis, the Netherite Monstrosity, the Ender Guardian, the Harbinger, the Leviathan, the Ancient Remnant, the Maledictus or Scylla (Cataclysm's own kill advancements) |
| S5 The Listening Dark | Enter the Otherside, explore it, Warden armour, kill the Stalker |
| S6 The Far Shore | Enter the End, kill the Dragon, find an End City, find Elytra, defeat the Obsidilith, the Eye advancement |
| S7 The Stars | Enter Eternal Starlight, challenge the Gatekeeper, kill the Golem, kill the Lunar Monstrosity, kill Permafrost, a full set of Unrealium armour |
| U3 Astral | The Astral advancement, kill the Anomal, the Jailor, the Tower of Malice, the Void Titan, the Void Visage or the Void Giant |

You can raise the ladder only by playing the pack. Time alone does not do it. If a stage's mod were missing on a server, that stage would leave the ladder, so the numbers stay fair.

#### Gear {#gear}

Your gear is rated by what the numbers on it say, so modded gear counts without anyone adding it by hand:

- **Defence** is your effective health against a reference hit of 10 damage. The scale runs from 20 (bare) to 420.
- **Offence** is your best weapon's damage per second. The scale runs from 4 (fist) to 26.
- **Gear rating** = 0.6 x defence + 0.4 x offence. Your gear gain to P is 0.30 times the highest rating you have reached.

| Loadout | Effective health | Damage per second | Gear rating | Gain to P |
|---|---|---|---|---|
| No armour, fist | 20 | 4.0 | 0.00 | 0.00 |
| Iron armour, iron sword | 33 | 9.6 | 0.20 | 0.06 |
| Diamond armour, diamond sword | 67 | 11.2 | 0.37 | 0.11 |
| Netherite armour, netherite sword | 71 | 12.8 | 0.41 | 0.12 |
| Diamond with Protection IV, diamond sword | 185 | 11.2 | 0.57 | 0.17 |
| Netherite with Protection IV, Sharpness V sword | 198 | 17.6 | 0.70 | 0.21 |
| A top armour set with Protection IV, The Incinerator with Sharpness V | 278 | 23.8 | 0.88 | 0.26 |
| The same with a Crystal Heart (30 max health) | 417 | 23.8 | 0.96 | 0.29 |
| Top set, 54 max health, Astral Sword | 750 | 78.0 | 1.00 | 0.30 |

The rating counts attributes only. Bows, active abilities, potions, dodge chances and things stored in backpacks are not rated. Taking your gear off does not lower you in any useful time: from a peak of 0.70 down to bare takes about 26 active hours, and the first fight in real gear restores it at once.

#### Kills {#kills}

Every kill is worth a **kill value**. A normal zombie killed in a real fight is 1.0. The value of a mob grows with its health and attack:

`value = square root of ((max health / 20) x ((1 + attack) / 4))`, kept between 0.25 and 12.

Then it is multiplied by these factors:

| Factor | Value | When |
|---|---|---|
| Your share | 1.0 when alone | The share of damage you really did. Shared kills are split by damage, and a share below 0.05 earns nothing |
| Mob never noticed you | 0.1 | A mob that never targeted you and never hurt you |
| Monster spawner | 0.25 | Mobs from a monster spawner (trial spawners count in full, 1.0) |
| Repetition | 1 / (1 + count / 20) | Many kills of one type in a short time. The count halves every 30 active minutes |
| Pet damage | 0.5 weight | A pet's damage counts half as much when sharing |

Bosses are worth the base value times 4, up to a cap of 60, and ignore the repetition rule. The pack sets fixed values for some bosses:

| Boss | Kill value |
|---|---|
| Ender Dragon | 40 |
| Wither | 30 |
| The Eye (AdventureZ), Void Visage | 30 |
| Void Titan | 28 |
| Hydra, Slider, Sun Spirit, Starlight Golem, Lunar Monstrosity, Gatekeeper, Ur-Ghast | 25 |
| Alpha Yeti | 20 |
| Minoshroom | 15 |
| Knight Phantom | 6 |

Bone meal farms and spawner rooms are worth little by design. The kill gain to P is `0.25 x (1 - e^(-score / 1500))`.

#### Active time {#active-time}

Only active play counts: standing still, being AFK, waiting on the death screen and being logged out count for nothing, and nothing runs down in that time either. Repeating the same inputs in the same small area loses credit: half after 10 minutes and none after 20 minutes. The time gain to P is `0.15 x (1 - e^(-hours / 40))`.

### Playstyle: how you play now {#playstyle-how-you-play-now}

Playstyle **S** is a number from 0 to 1 that switches your potential on. Every **20 seconds** of activity is one window, and each window is sorted into one class:

| Class | What it is | Effect on S |
|---|---|---|
| Aggressive | You went after a monster, hit a boss, or are in a fight that has lasted about a minute (3 of your last 6 windows had a fight event of your own), whoever started it | Raises S. 63 % of the way up takes 3.5 hours of such windows |
| Defensive | A short exchange that a monster started, such as a zombie at the door | Lifts S only to 0.35 |
| Productive | You built, dug, farmed, crafted, smelted, bred, fished or clicked in containers (3 actions or more in the window) | Lowers S. 63 % of the way down takes 10 hours of such windows |
| Neutral | Everything else, including travel, exploring, standing with input and the two minutes after a fight | Changes nothing |

Walking around cannot lower your multiplier. A **veteran floor** keeps S at no less than 70 % of its long-term value (a 30-hour average), so one building weekend does not undo a long fighting career.

Your fight share is turned into S by a curve: 0 below a fight share of 8 %, 1 at 100 %, and in between with the exponent 0.8. This is why a builder with 2 % of the windows in combat sits at exactly 0, and a typical fighter is at 0.8 or more.

`/scaling` gives you a label and an arrow:

| Label | S |
|---|---|
| Builder | below 0.20 |
| Explorer | below 0.45 |
| Adventurer | below 0.75 |
| Fighter | 0.75 and up |

The arrow says whether S is rising, falling or steady against the last hour.

### How fast you climb {#how-fast-you-climb}

These are the mod author's own targets, not measurements, so treat them as a guide and not a promise. They assume you follow the pack's pace.

| Active hours | Typical fighter (about 60 % of windows in combat) | Mostly builder (about 18 % in combat) |
|---|---|---|
| 5 | 1.11x | - |
| 10 | 1.33x | - |
| 15 | 1.45x | - |
| 20 | 1.65x | - |
| 30 | 1.98x | 1.13x |
| 50 | 2.24x | 1.22x |
| 100 | 2.33x | 1.35x |

A pure builder stays at 1.00x at any potential. That holds even with 2 % of the windows in combat, as long as at least 40 % of the windows are productive. A fighter at the top (2.46x) who turns to building is at 2.39x after one hour, 2.12x after five and 1.61x after twenty. Fighting brings you back over hours.

### Relief: a temporary cut after a death {#relief-a-temporary-cut-after-a-death}

If a monster (or something a monster started, like a wither effect) kills you, your multiplier drops for a while. This is **relief**, and it is the pack's way to say that dying should not trap you in a bad run.

- One death takes **30 %** off the part of M above 1.00x. So 2.50x becomes 2.05x, and a 1.65x player drops to about 1.46x.
- Up to two more deaths in the same fight add 10 % each, to at most **50 %**. The lowest a fully progressed fighter can reach is 1.75x.
- Relief is gone **30 active minutes** after the last death that added to it. A minute in a fight counts as three, so after 10 minutes of fighting it is gone.
- It is also a budget: it refills over 60 active minutes. After a chain of deaths, the second and third add relief only while the budget is still empty, and the budget starts to refill when the hunger part of the penalty ends. In practice a chain is possible for about the first 5 minutes.
- A death caused by another player or by a command gives no relief. A death very soon after respawning, with much worse gear than your best, or without a monster involved gives less or none.

Dying on purpose is not a shortcut. Every death adds a penalty, relief is capped at half, the bonus rewards are off while any penalty remains, and the design measures the gain from the best deliberate strategy at under 1 % for a fully progressed player.

## The death penalty {#the-death-penalty}

Every death except one caused by another player or by a command starts a short penalty in two parts. A totem that saves you is not a death.

| Part | At full strength | Clock |
|---|---|---|
| Hunger | Food exhaustion times 1.5, so 50 % more hunger | 5 minutes of active play |
| Damage | 30 % less damage dealt | 5 minutes of fighting. Dropped after 45 active minutes without combat |

It is weaker at a low multiplier: a quarter of the strength at 1.00x, full from 1.5x. If you die again within 15 minutes the penalty stacks up to level 3. Each level adds 0.25 to the hunger factor and takes 5 % more off your damage. A repeat death adds half of the base duration, and the time left on each part never goes above twice the base length (10 minutes). Nothing runs down while you are AFK, dead or offline, and the death screen does not count.

The pack also has [HungerDial](wiki:mods/hungerdial), which multiplies all food exhaustion by 0.65. While the penalty is on, you drain hunger at 0.65 x 1.5 = 0.975 of the vanilla rate, which is about the vanilla speed.

The optional extra penalties of the mod (lower max health, less luck, slower experience, more damage taken) exist but are off in Nytheria.

## Rewards for a high multiplier {#rewards-for-a-high-multiplier}

Your multiplier pays out. Both rewards grow with how far you are from 1.00x:

| Reward | At the cap (2.50x) | At 1.65x (without relief) |
|---|---|---|
| Bonus experience for each kill, given straight to you | +100 % | +43 % |
| Chance of one extra roll of the killed mob's own loot table | 50 % | 22 % |

- The extra roll is a second roll of the mob's loot table, made at the mob. It does not touch chests or [Lootr Remastered](wiki:mods/lootr-remastered), and it does not apply to bosses.
- While relief is active, both rewards are multiplied by (1 - R) squared. While any part of a death penalty remains, both are off.
- The Ender Dragon is not scaled but pays bonus experience: the kill is credited at the lethal hit and the bonus is paid at each of the 11 experience awards of its death animation. There is no extra loot roll for the dragon.
- The mod defines **milestone tiers** at 1.50x, 2.00x, 2.25x and 2.45x. When you first reach one, you get a chat line "Scaling milestone reached" and the tag `player_difficulty.tier_150`, `_200`, `_225` or `_245`. The pack sets **no reward commands** for them, so for now it is only a message.

## Commands and screens {#commands-and-screens}

Every player can use `/scaling`. All output is plain text.

| Command | Who | What it does |
|---|---|---|
| `/scaling` | everyone | Your multiplier, its three dials, label and trend, effects, penalty, relief and rewards |
| `/scaling top [page]` | everyone | The highest multipliers with their labels, 10 to a page, offline players marked, your own place |
| `/scalingdisplay` | client | Shows where the line is drawn |
| `/scalingdisplay screens`, `hud` or `off` | client | Draw it on screens, add a small permanent line, or hide it |
| `/scalingdisplay reload` | client | Reads the client options again |

This is a shortened `/scaling` for a 20-hour fighter two minutes after dying to a monster (the real one is a little longer and uses an arrow character):

```
Scaling 1.47x   Fighter -> steady
  Potential 1.77: ladder 0.42 + gear 0.21 + kills 0.09 + time 0.06
  Playstyle 0.84   Relief 28 %: 1.65x -> 1.47x
  Monsters need x1.47 damage from you and deal x1.31 damage to you.
  Death penalty: 50 % more hunger for 3:00 of play; 30 % less damage for your next 5:00 of fighting.
  Relief: gone after 28:00 of play, or sooner in fights.
  Bonus: paused while a part of the penalty remains.
```

The on-screen line sits at the top centre of the **pause screen** and the **survival inventory**, for example "Scaling 1.65x  Fighter" and an arrow. While something is going on it adds items such as `Hungry 3:12`, `Weakened: next 5:00 of fighting` and `Relief -0.20x 26:00`. Hover over the line to see the three dials. It is not drawn in creative mode. See [Commands](wiki:commands) for the other commands of the pack.

## Server owners {#server-owners}

This section is for the person who runs the server. See [Running a Server](wiki:running-a-server) for the rest.

- **The client mod is required.** A client without Player Difficulty is refused while it joins, with the message "This server requires the Player Difficulty mod 2.0.0 on the client. Install it and join again." The single player owner and the host of a LAN world are never refused, but a LAN guest without the mod is. The key `general.requireClientMod` switches the check off.
- **Admin commands** `/scaling admin ...` need permission level 2, or the node `player_difficulty.command.admin` when a permission mod is present. They include `get`, `explain`, `history`, `set`, `add`, `progress` (and `progress add`, `clear`, `rescan`), `reset`, `bootstrap`, `freeze`, `exempt`, `penalty clear` and `apply`, `relief grant`, `reload`, `check` and `config get` and `set`.
- **Existing players** are seeded the first time the mod sees them, from the vanilla statistics of the world (play time and kills, both counted at 70 %), the gear they wear and the advancements they already hold.
- **Data** lives in `config/player_difficulty.json` (the server config), `config/player_difficulty-client.json` (client display) and one small file per player in `<world>/player_difficulty/players/`.
- **Quest rewards** can run admin commands, for example `scaling admin relief grant {p} 0.3`.

## Settings in Nytheria {#settings-in-nytheria}

Nytheria uses the **default** values for every key. The file has 135 keys. These are the ones you are likely to look for:

| Key | Default and Nytheria value | What it does |
|---|---|---|
| `general.enabled` | `true` | Master switch |
| `general.requireClientMod` | `true` | Refuse clients that lack the mod |
| `model.maxMultiplier` | `2.5` | The cap of M and of P |
| `potential.ladder.weight` | `0.8` | Largest ladder gain |
| `potential.gear.weight` | `0.3` | Largest gear gain |
| `potential.kills.weight` | `0.25` | Largest kill gain |
| `potential.kills.scoreScale` | `1500` | Kill score for 63 % of the kill gain |
| `potential.time.weight` | `0.15` | Largest time gain |
| `potential.time.tauHours` | `40` | Hours for 63 % of the time gain |
| `potential.ladder.scanSeconds` | `60` | How often the ladder is scanned |
| `playstyle.riseTauHours` | `3.5` | Hours of aggressive play for 63 % of the way up |
| `playstyle.fallTauHours` | `10` | Hours of productive play for 63 % of the way down |
| `playstyle.veteranShare` | `0.7` | The veteran floor |
| `playstyle.defensiveTarget` | `0.35` | What short defensive exchanges can lift S to |
| `playstyle.labelBands` | `0.2, 0.45, 0.75` | Builder, Explorer, Adventurer, Fighter |
| `effects.mobToughnessAtCap` | `2.5` | Damage a monster needs at the cap |
| `effects.damageTakenAtCap` | `2.0` | Damage you take at the cap |
| `effects.oneShotCapFraction` | `0.7` | Largest share of max health one scaled hit may remove |
| `effects.boss.toughnessShare`, `effects.boss.damageTakenShare` | `0.5` | Bosses get half of each effect |
| `effects.scalePetDamage` | `true` | Pets and summons count as the owner |
| `activity.windowSeconds` | `20` | Length of an activity window |
| `kills.valueMin`, `kills.valueMax` | `0.25`, `12` | Range of the base kill value |
| `kills.bossBonus`, `kills.bossValueMax` | `4`, `60` | Boss factor and cap |
| `kills.spawnerFactor` | `0.25` | Kills of spawner mobs |
| `kills.unengagedFactor` | `0.1` | Kills of mobs that never noticed you |
| `gear.referenceHit` | `10` | The hit used to rate armour |
| `gear.effectiveHealthMin`, `gear.effectiveHealthMax` | `20`, `420` | Ends of the defence scale |
| `gear.damagePerSecondMin`, `gear.damagePerSecondMax` | `4`, `26` | Ends of the offence scale |
| `gear.defenceWeight` | `0.6` | Share of defence in the gear rating |
| `gear.peakDecayPerActiveHour` | `0.02` | How fast the gear peak fades |
| `relief.firstDeath` | `0.3` | Relief of the first death |
| `relief.chainDeath`, `relief.chainDeaths` | `0.1`, `2` | Added by each chained death, and how many |
| `relief.max` | `0.5` | Largest relief at any time |
| `relief.fadeMinutes` | `30` | When relief is gone |
| `relief.combatFadeFactor` | `3` | A fought minute counts this many times |
| `relief.tokenRefillMinutes` | `60` | Refill time of the relief budget |
| `penalty.durationMinutes` | `5` | Length of each penalty part |
| `penalty.hungerMultiplier` | `1.5` | Food exhaustion factor |
| `penalty.damageDealtReduction` | `0.3` | Less damage dealt |
| `penalty.stack.maxLevel` | `3` | How far the penalty stacks |
| `penalty.fullStrengthAt`, `penalty.minShare` | `1.5`, `0.25` | Penalty strength at a low multiplier |
| `penalty.onPvpDeath`, `penalty.onCommandDeath` | `false` | No penalty for such deaths |
| `rewards.enabled` | `true` | Bonus experience and loot |
| `rewards.xpBonusAtCap` | `1.0` | +100 % experience at the cap |
| `rewards.extraLootChanceAtCap` | `0.5` | 50 % chance of an extra roll at the cap |
| `rewards.bossExtraLoot` | `false` | No extra roll for bosses |
| `rewards.milestones` | 1.5, 2.0, 2.25, 2.45 with no commands | Milestone tiers |
| `bootstrap.enabled` | `true` | Seed new records from vanilla statistics |
| `display.chatOnDeath`, `display.chatOnMilestone` | `true` | Chat lines |
| `display.leaderboardSize` | `10` | Places in `/scaling top` |

Apply changes with `/scaling admin reload`.

## Frequently asked questions {#frequently-asked-questions}

### Can I see my own multiplier? {#can-i-see-my-own-multiplier}

Yes. Run `/scaling`, or look at the top of the pause screen or your inventory.

### Does my friend's multiplier change my fights? {#does-my-friends-multiplier-change-my-fights}

No. Each person has their own. Two players hitting the same monster each deal damage as their own number says. Your pets and summons use yours.

### I only build. Will monsters get harder? {#i-only-build-will-monsters-get-harder}

No. A builder stays near 1.00x, whatever the gear and the number of hours. Even a mostly-builder is at 1.13x after 30 active hours.

### Can I lower my multiplier on purpose? {#can-i-lower-my-multiplier-on-purpose}

Yes, by building, digging, farming and crafting for many hours. Travel and exploring change nothing. Taking off gear does not help in any useful time. The multiplier comes back when you fight again.

### Does dying make the game easier? {#does-dying-make-the-game-easier}

For a short time, yes: relief lowers your number by up to half of the part above 1.00x. But every death starts a penalty and turns off the bonus XP and loot while it runs. The mod is built so dying on purpose is not worth it.

### Why is my number lower after a death? {#why-is-my-number-lower-after-a-death}

That is relief. It fades in 30 active minutes, or in about 10 minutes of fighting.

### Is the Ender Dragon scaled? {#is-the-ender-dragon-scaled}

No. The dragon is not scaled, though it pays bonus experience at a high multiplier. Other bosses get half of each effect.

### Do spawner farms raise my number? {#do-spawner-farms-raise-my-number}

Barely. Spawner mobs are worth a quarter, mobs that never noticed you a tenth, and many kills of one type in a short time are worth less and less.

### Does it work in PvP? {#does-it-work-in-pvp}

Damage between players is never scaled or counted, and a death by a player gives no relief and no penalty.

### The server says I need the mod. Why? {#the-server-says-i-need-the-mod-why}

The server checks that your client has the mod while you join. Install the pack through your launcher as usual and it is included. See [Installation](wiki:installation).

## Credits {#credits}

Player Difficulty was written for Nytheria by Navrelis under the MIT licence. It is an original mod and not a fork. Its ladder reads advancements and kills from the pack's boss and dimension mods. It can use the Fabric Permissions API and the Text Placeholder API when they are present, and it works without them.

## Related pages {#related-pages}

- [Difficulty, Death & Graves](wiki:difficulty-scaling) for the player's view of death, graves and respawning
- [Commands](wiki:commands), [Combat & Gear](wiki:combat-and-gear) and [Armor & Accessories](wiki:armor-and-accessories)
- [Bosses](wiki:bosses) and [The Ender Dragon](wiki:ender-dragon)
- [Running a Server](wiki:running-a-server) and [Play with Friends](wiki:multiplayer)
- [Made for Nytheria](wiki:made-for-nytheria) for the other mods Navrelis wrote
