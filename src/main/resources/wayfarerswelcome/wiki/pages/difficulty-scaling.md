---
title: Difficulty, Death & Graves
slug: difficulty-scaling
section: Play together
summary: Your own difficulty from 1.00x to 2.50x, what a death costs, how graves keep your items, where you respawn, the armor damage limit and the Boss Ultimatum rule.
---
Monsters in Nytheria get tougher as you prove yourself, and they ease off when you stop fighting. Every player has a number of their own, so friends at different speeds can share one world. When you do die, a grave keeps your items and experience until you collect them. This page covers your difficulty, the death penalty, graves, where you respawn and the Boss Ultimatum rule. For gear, see [Combat & Gear](wiki:combat-and-gear).

## Your own difficulty {#how-it-works}

[Player Difficulty](wiki:mods/player-difficulty) gives every player a personal multiplier. The pack ships **version 2.1.1**. The mod was called Nytheria Scaling in its early days, and the game still says "Scaling": the command is `/scaling` and the line on your screen reads "Scaling 1.65x".

Your multiplier starts at **1.00x** and can reach **2.50x**. Three things make it:

- **What you have proven.** Passing bosses and dimensions on the pack's ten-stage ladder, your best gear, your kills and your hours of play all add up.
- **How you play right now.** Fighting switches the multiplier on. Building, digging, farming and crafting switch it off again, so a builder stays around 1.00x, whatever gear they wear.
- **A cut after a death.** Dying to a monster lowers your number for a while.

The formula is `M = 1 + (P - 1) x S x (1 - R)`, where P is what you proved, S is your playstyle and R is the relief after a death. The full details, every table and every setting are on [Player Difficulty](wiki:mod-player-difficulty).

### What the multiplier does {#what-the-multiplier-does}

At 2.50x a monster needs 2.5 times the damage from you to die, and it deals 2.0 times the damage to you. Between 1.00x and 2.50x the effect rises in a straight line. Monster health itself never changes.

| Your multiplier | Monsters need this much damage from you | Monsters deal this much damage to you |
|---|---|---|
| 1.00x | 1.00x | 1.00x |
| 1.50x | 1.50x | 1.33x |
| 2.00x | 2.00x | 1.67x |
| 2.50x | 2.50x | 2.00x |

- **Bosses get half of each effect.** At 2.50x a boss needs 1.75 times your damage and deals 1.5 times damage to you.
- **The Ender Dragon is not scaled.** It still pays bonus experience.
- **One hit never takes more than 70 % of your maximum health because of scaling.**
- **Not scaled:** damage between players, falling, lava and other damage that no monster caused, knockback and the length of effects.
- **Armour comes first.** The factor is applied after armour and enchantments, so your gear counts in full.
- **Pets count as you.** A wolf or a summon hits with its owner's number.

A high number also pays you back: up to **+100 % experience** per kill and up to a **50 % chance of one extra loot roll** from the mob you killed (not from bosses).

:::note Builders are safe
A pure builder stays at 1.00x at any gear and any number of hours. A friend who fights a lot climbs over many hours. The mod author's own targets for a typical fighter are about 1.33x after 10 active hours and about 1.65x after 20, and these are targets, not measurements.
:::

### Check your number {#check-your-number}

Run `/scaling` to see your multiplier, its parts, your label (Builder, Explorer, Adventurer or Fighter), any penalty and relief, and your rewards. `/scaling top` lists the highest multipliers, 10 to a page. Both are open to every player. The line at the top of the pause screen and the survival inventory shows the same number, and hovering it shows the parts. `/scalingdisplay` changes how that line is drawn. See [Commands](wiki:commands).

:::warning The client mod is required on a server
A server refuses a client that lacks Player Difficulty. The pack includes it, so install the pack through the CurseForge app and you have it. Singleplayer and the host of a LAN world are never refused, but a LAN guest without the mod is.
:::

## The death penalty {#the-death-penalty}

Every death except one caused by another player or by a command starts a short penalty. A Totem of Undying that saves you is not a death.

| Part | At full strength | How long it runs |
|---|---|---|
| Hunger | You get 50 % hungrier (food exhaustion x1.5) | 5 minutes of active play |
| Damage | You deal 30 % less damage | 5 minutes of fighting |

- **It is weaker at a low multiplier.** At 1.00x it has a quarter of its strength, and from 1.5x on it is at full strength.
- **Dying again within 15 minutes stacks it** up to level 3. Each level adds 0.25 to the hunger factor and takes 5 % more off your damage.
- **Nothing runs down while you are AFK, dead or logged out.**
- **[HungerDial](wiki:mods/hungerdial) lowers all hunger to 0.65 of vanilla.** With the penalty on, you drain hunger at 0.65 x 1.5 = 0.975 of the vanilla rate, about vanilla speed.
- **Bonus experience and extra loot are switched off** while any part of the penalty is running.

### Relief: dying does not trap you {#relief-dying-does-not-trap-you}

A death caused by a monster also gives you **relief**. It takes **30 %** off the part of your multiplier above 1.00x, so 2.50x becomes 2.05x for a while. Up to two more deaths in the same fight add 10 % each, to at most **50 %**. Relief is gone **30 active minutes** after your last relief death, or after about 10 minutes of fighting. Dying on purpose is not worth it: every death adds a penalty and turns off your bonus rewards.

:::tip Survive the first minutes after a death
Eat before you fight. For five minutes you are hungrier and weaker, so collect your grave first and fight afterwards.
:::

## Graves {#graves}

The mod [Player Gravestones](wiki:mods/player-gravestones) puts a grave block where you died. It stores your items and your experience and tells you the location in chat. Nothing is lost on death, and you need no special item to get a grave.

You collect a grave by **right clicking it**. Your items go back into your inventory and identical stacks merge. A grave has **no time-out**, so it stays as long as the world does. It glows when you are within 15 blocks.

The grave stands on a block that shows where you died:

| Where you died | Block under the grave |
|---|---|
| Overworld | Cobblestone |
| Nether | Soul soil |
| End | End stone |
| Any other dimension | Dirt |

Items in Accessories, Trinkets, Levelz and Traveler's Backpack slots go into the grave too, and soulbound items stay with you.

:::warning Other players can rob a grave
After **24 hours**, other players can rob your grave, and they are told who robbed it. Collect your grave on the same day. Graves are also created over the void, so a grave can hover where you fell.
:::

### Grave settings {#grave-settings}

| Setting | Value | What it means for you |
|---|---|---|
| Grave stores | Items and experience | You lose neither |
| How to collect | Right click the grave | Nothing else triggers it |
| Item needed | None | No key, shovel or special item |
| Time-out | None | The grave stays |
| Robbing by other players | After 24 hours | Collect it on the same day |
| Lowest Y for a grave | Overworld -60, other dimensions 3 | Below that height no grave is made |
| Grave backups per player | 100 | An operator can restore old graves |
| Hunger on respawn | Reset | You come back fed |
| Random item loss | Off | Nothing disappears |

The config also gives you a Grave Compass when you respawn, which is used up when you use it. That setting is on in the pack's file, but it has not been tested in play.

### Getting your items back {#getting-your-items-back}

1. **Read the chat.** The grave location was announced there when you died.
2. **Open the world map** with [[M]]. [Xaero's Minimap](wiki:mods/xaero-s-minimap) sets a death waypoint and removes it when you walk within four blocks.
3. **Type `/gravestones latest`** to see your latest uncollected grave, or `/gravestones list` to see your graves.
4. **Use `/back`** if you want to return fast. It takes you to your previous position, also after a death, with a three-second warm-up and a 30-second cooldown.
5. **Right click the grave** to collect everything.

Trips between waystones cost experience, and after a death your experience is in the grave. Scrolls and warp plates are free, so they are the safer way back. See [Waystones](wiki:waystones).

## Where you respawn {#where-you-respawn}

You respawn at your bed, at a respawn anchor you charged, or at the world spawn. Which of these works depends on the dimension you are in.

| Dimension | Beds work | Respawn anchor works |
|---|---|---|
| Overworld | Yes | No |
| Nether | No | Yes |
| End | No | No |
| The Aether | Yes | No |
| The Otherside | Yes | No |
| Eternal Starlight | Yes | Yes |
| The Twilight Forest | Yes | No |
| Astral Dimension | No | Yes |
| Setback | No | No |

So a respawn anchor does not work in the Overworld, and a bed does not set your respawn in the Nether. Put the right one where you will need it. You can sleep from tick 11,500 on, which is earlier than vanilla, thanks to [Early Bedtime](wiki:mods/early-bedtime).

## Armor Damage Limit {#armor-damage-limit}

[Armor Damage Limit](wiki:mods/armor-damage-limit) protects your gear from a single hit. The setting is 0.2, so one hit can remove at most 20 % of a piece's maximum durability, and every piece is covered. See [Armor & Accessories](wiki:armor-and-accessories).

## Boss Ultimatum {#boss-ultimatum}

[Boss Ultimatum (Modpack Utils Series)](wiki:mods/boss-ultimatum-modpack-utils-series) adds a rule to some boss fights that punishes player deaths. From the third player it kills directly, every further player death restores the boss to half of its maximum health. Only direct kills count, so a death to fall damage or another mob does not strengthen the boss. The Ender Dragon follows its own rule: it heals a flat 120 HP for each player it kills, starting with its second kill.

The rule covers 15 bosses: the four Bosses of Mass Destruction bosses, the Ender Dragon, the Wither, the Valkyrie Queen, the Sun Spirit, the Slider, The Eye, the Blackstone Golem, the Soul Reaper, the Piglin Beast, the Stalker and the Invoker. It does not cover Cataclysm, Twilight Forest, Astral Dimension or Eternal Starlight bosses, the Void Shadow, the Warden or the Elder Guardian. See [Bosses](wiki:bosses) and [The Ender Dragon](wiki:ender-dragon).

## Tips {#tips}

- Look at `/scaling` before a hard fight. Strong gear and many fights push it up, and a few hours of building bring it down again.
- After a death, play carefully for a few minutes. The extra hunger and the lost damage run out on their own, so carry food.
- Open the grave first and keep fighting second. Your items are in the grave, not on the ground, so nothing despawns.
- If you die inside someone else's claim, your items may drop normally instead of going into a grave. In your own claim they go into a grave.
- [Charm of Undying (Fabric/Forge/Quilt)](wiki:mods/charm-of-undying-fabric-forge-quilt) lets a Totem of Undying work as an accessory.
- In a fight with a Boss Ultimatum boss, avoid dying. Repeated deaths undo your progress.

## With friends {#with-friends}

Every player has a multiplier of their own, so a group is not tied to its strongest member. A friend who joins late starts at 1.00x, a friend who fights a lot climbs higher, and a friend who mostly builds stays low. The fighters earn the bonus experience and extra loot rolls of a high value, and the builders keep an easier game. Pets use their owner's number. Your own number never changes what your friends take or deal. See [Play with Friends](wiki:multiplayer).

## See also {#see-also}

- [Player Difficulty](wiki:mod-player-difficulty) - the full mod page: formula, ladder, gear, relief and every setting
- [Combat & Gear](wiki:combat-and-gear) - gear, enchanting and anvils
- [Armor & Accessories](wiki:armor-and-accessories) - armor values and the artifacts that help you survive
- [Weapons & Fighting](wiki:weapons) - the damage side of a fight
- [Getting Started](wiki:getting-started) - the first nights and what can kill you
- [Dimensions](wiki:dimensions) - every dimension with its beds and anchors
- [Waystones](wiki:waystones) - travel back to your grave
- [Bosses](wiki:bosses) - the fights Boss Ultimatum covers
- [The Ender Dragon](wiki:ender-dragon) - why the dragon is not scaled
