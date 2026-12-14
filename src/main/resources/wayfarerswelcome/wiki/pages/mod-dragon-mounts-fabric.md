---
title: Dragon Mounts Fabric
slug: mod-dragon-mounts-fabric
section: Mods
summary: Hatch dragon eggs, raise the hatchlings and fly on their backs. The eight breeds, where each egg hatches, how taming, breeding and riding work, the loot chances, the keys and every setting.
---
[Dragon Mounts Fabric](wiki:mods/dragon-mounts-fabric-unofficial-port) lets you hatch a dragon egg, raise the baby, saddle it and fly on its back. It is one of the few things in Nytheria that is a pet, a mount and a long project all at once. This page covers everything the mod does, with the numbers. For other pets and rides see [Animals, Pets & Mounts](wiki:animals-and-taming).

:::note Version in the pack
Nytheria ships **Dragon Mounts Fabric 1.21.1-1.0.0** with its default settings, unchanged. The mod id is `dragonmounts`, so the config files are `dragonmounts-common.toml` and `dragonmounts-client.toml`.
:::

## What it is and why Nytheria has it {#what-it-is-and-why-nytheria-has-it}

Dragon Mounts is an old idea: the Ender Dragon's egg is not just a trophy, it can hatch. Nytheria has a big End, around 40 bosses and a lot of travelling, and a dragon you raised yourself is a fitting reward for all three. It also gives the Ender Dragon fight a second prize. After the fight you can hatch the egg on your own island.

The mod you are playing is an **unofficial native Fabric port** by Navrelis. It is based on Dragon Mounts: Legacy by Kay9, which carries on the original Dragon Mounts by ata4 (BarracudaATA). Legacy only runs on NeoForge, so Navrelis rebuilt it for Fabric 1.21.1. It does not use Wayfarer's Compat or Sinytra Connector, and it is not one of the four NeoForge jars that run through [Wayfarer's Compat](wiki:mods/wayfarer-s-compat).

What the Fabric version changes or adds around Legacy:

- The code was ported to run directly on Fabric, with Fabric events in place of NeoForge ones.
- The egg loot also reaches the replacement chests of several structure mods (see [Where eggs are found](wiki:mod-dragon-mounts-fabric#where-eggs-are-found)).
- After every Ender Dragon kill an egg is put back on the exit portal, but only if there is none there already, so mods that place their own egg do not cause a second one.
- Dragon eggs are kept out of Lootr's "integrated loot", so they do not turn up in unrelated modded chests.
- Dragons and eggs cannot be picked up with Carry On.
- Jade shows egg and dragon details, and EMI has info pages and entries for every breed.

## The short version {#the-short-version}

- There are **8 breeds**: Aether, End, Fire, Forest, Ghost, Ice, Nether and Water.
- You get an egg from chest loot or by right-clicking the vanilla Dragon Egg. Place it and right-click it to start hatching.
- **Where** you hatch decides the breed. A hatching egg looks at its surroundings and can change breed until the last stage.
- The baby needs **fish** to be tamed (1 in 5 per fish). It takes about **60 minutes** of loaded play time to grow up.
- Saddle an adult and ride it. **Jump** goes up, [[Z]] goes down, [[F6]] switches camera-driven flight.
- Two tamed adults fed fish lay an egg. Each dragon can do this **twice**.
- There is no recipe in this mod. Dragons do not spawn in the wild. There is no dragon armor, no whistle and no dragon fire.

## Getting your first egg {#getting-your-first-egg}

You have two ways. Pick the one that fits where you are in the pack.

### From the Ender Dragon {#from-the-ender-dragon}

1. Beat the Ender Dragon. See [The Ender Dragon](wiki:ender-dragon) for the fight.
2. Find the Dragon Egg on top of the exit portal. By default Dragon Mounts puts one there after every kill if there is none yet.
3. Right-click the egg where it stands. It turns into a **hatching End Dragon Egg** at once.
4. Punching a vanilla egg still makes it jump away, as in vanilla. Punching a hatching one does not.

### From chests {#from-chests}

1. Explore structures and open chests. Eggs are rare, and the breed depends on the structure (table below).
2. Take the egg. It is a placeable block, and it keeps its breed, its custom name and its hatch stage when you pick it up and place it again.
3. Place it where you want it to hatch, then right-click it to start.

:::tip Choose the spot before you right-click
An egg you have not started does not change breed. The check for a better home only happens while it is hatching. Carry it to the right place first, then start it.
:::

## Eggs and hatching {#eggs-and-hatching}

A dragon egg is a block. It is placeable even in water (it can be waterlogged), and it falls like sand if the block under it goes away. Hover over the item to see the stage text.

### Right-click to start {#right-click-to-start}

A new egg waits, **dormant**, until you right-click it. Jade says "Dormant (right-click to start hatching)". After the click it shows "Hatching: stage X of Y".

### The four stages {#the-four-stages}

The hatch stage runs from 0 to 3. While an egg is hatching, it rolls on every random block tick:

| Roll | What happens |
|---|---|
| 10 % of the time (`hatch_chance` 0.1, the same for all eight breeds) | Moves to the next stage. At stage 3 the egg breaks and a baby dragon comes out |
| The other 90 % | At stages 0 to 2 the egg checks its surroundings and may start to change breed. At stage 3 it just cracks, and the breed is locked |

The stage text on the egg item reads:

| Stage | Text |
|---|---|
| 0 | It looks like this Egg will take a long time to hatch. |
| 1 | What will hatch from this? It doesn't seem close to hatching. |
| 2 | It appears to move occasionally. It may be close to hatching. |
| 3 | Sounds can be heard coming from inside! It will hatch soon! |

Four lucky rolls are needed, so on average **about 40 random ticks**. With the vanilla random tick speed of 3, a block gets a random tick about once per 68 seconds, which makes roughly 45 minutes on average. This is a calculation from the code and not a timed test, and it varies a lot from egg to egg. The egg only ticks while its chunk is loaded.

When the baby hatches it has the egg's breed and custom name, and it is a **hatchling**.

### Habitats: where you hatch decides the breed {#habitats-where-you-hatch-decides-the-breed}

Every hatching egg adds up "habitat points" for each breed, from the 3 by 3 by 3 cube around it. The breed with the most points wins, but only if it has **more than 2**. If that is not the egg's current breed, the egg changes into it over about 10 seconds (200 ticks). This can happen many times until stage 3. You can see a transition by the particles and the new egg texture.

| Breed | Points come from | What you need, in short |
|---|---|---|
| Aether | World height above Y 200: 3 points | Hatch it at Y 201 or higher |
| End | A lingering dragon's breath cloud on the egg: 10 points | Put the egg in a dragon's breath cloud (the vanilla Dragon Egg also becomes this breed directly) |
| Fire | Blocks in the cube that are fire, lava, magma blocks or campfires: 1 point each. Lava as a fluid in the cube: 3 points each | 3 fire-type blocks, or just 1 lava block (it counts both ways) |
| Forest | Leaves, saplings, flowers, moss blocks, moss carpet, vines: 0.5 points each. A jungle biome: 2 points | 6 forest blocks, or in a jungle just 2 of them |
| Ghost | Below Y 0 with no sight of the sky: 1 point, plus 2 points for low light (an egg itself gives off almost no light, so this part is always met) | Hatch it below Y 0 with a roof over it |
| Ice | Any ice or snow in the cube: 0.5 points each | 6 ice or snow blocks |
| Nether | Netherrack-type stone, soul fire bases, warped and crimson stems, glowstone, shroomlight, nether wart, ancient debris, quartz and gold ore, soul fire and more: 0.5 points each. Nether biome: 3 points | Any Nether biome is enough on its own |
| Water | Water in the cube: 1 point each. Corals, seagrass, kelp, prismarine, sea lanterns and sea pickles: 0.5 points each | 3 water blocks, or a mix with the others |

:::note About the numbers
Block points are rounded down. Five forest blocks give 2.5, which counts as 2, so it is not enough. Six give 3, which wins. Only breeds with **more than 2** points can win, so 2 points never changes an egg.
:::

A few practical hints:

- A covered spot deep in a cave, below Y 0, hatches **Ghost** eggs.
- The Nether is the easy place for **Nether** dragons. Bring the egg through the portal and place it anywhere.
- For **Aether**, build a platform above Y 200 in the Overworld, or use a high place in any dimension.
- To stop all of this, set `update_habitats` to `false`. Then an egg keeps the breed it was found with.

## The eight breeds {#the-eight-breeds}

All breeds start from the same adult body: 60 health, 8 attack damage, ground speed 0.3, flying speed 0.32, full knockback resistance and a body 2.75 blocks wide and tall. A few breeds change one number.

| Breed | Change to the base body | Immune to |
|---|---|---|
| Aether | Flying speed 0.392 (about 22 % faster in the air) | Cactus, sweet berry bushes, dragon's breath |
| End | 75 health instead of 60 | Cactus, sweet berry bushes, dragon's breath |
| Fire | None | Fire, flames, lava, hot floors, cactus, sweet berry bushes, dragon's breath |
| Forest | None | Cactus, sweet berry bushes, dragon's breath |
| Ghost | None | Drowning, cactus, sweet berry bushes, dragon's breath |
| Ice | None | Drowning, freezing, cactus, sweet berry bushes, dragon's breath |
| Nether | 8 armor | Fire, flames, lava, hot floors, cactus, sweet berry bushes, dragon's breath |
| Water | None | Drowning, cactus, sweet berry bushes, dragon's breath |

Dragons heal on their own, slowly: each tick there is a 0.1 % chance to heal one health point.

### Breed abilities {#breed-abilities}

Five breeds change the ground as they walk. Hatchlings do not use them. The footprint abilities need the `mobGriefing` game rule to be on and work while the dragon is on the ground.

| Breed | Ability | What it does |
|---|---|---|
| Fire | Hot Feet | Burns away small plants under its feet, such as flowers, saplings, crops, grass, ferns, sugar cane and dead bushes. About 5 % chance per footprint |
| Forest | Green Toes | Turns dirt back to grass, grows flowers and mushrooms, and acts like bone meal on plants. About 5 % chance per footprint |
| Ghost | Reaper Step | Kills tall plants and crops (a dead bush appears, rarely a wither rose), destroys small flowers and mushrooms (dropping sticks), and turns grass to dirt, dirt to soul soil and sand to soul sand. About 2.5 % chance per footprint |
| Ice | Frost Walker and Snow Stepper | Freezes water under it into frosted ice in a wide circle (radius multiplier 3). In cold biomes it also lays snow layers, about 50 % chance per footprint |
| Water | Hydro Step | Always: waters farmland fully, wets sponges, turns magma blocks into blackstone, rusts copper by one step and puts out fire |

Aether, End and Nether dragons have no ground ability. They rely on their numbers.

## Taming and raising {#taming-and-raising}

### Life stages {#life-stages}

A new dragon is a hatchling and needs **72,000 ticks, which is 60 minutes**, to grow up. Time only counts while the dragon is loaded. Its age is split in three parts:

| Stage | Age | What it can do |
|---|---|---|
| Hatchling | 0 to 30 minutes | Cannot fly, cannot be saddled, does not attack. Leaves no footprints |
| Juvenile | 30 to 60 minutes | Can fly and carry a saddle. Footprint abilities start |
| Adult | 60 minutes and more | Full size, can breed |

Size, health and damage grow with age. A hatchling is about a third of the adult size. Its health and damage are only 10 % of the adult values (6 health and 0.8 damage), and they rise in a straight line until the dragon is grown. Jade shows the life stage.

### Taming {#taming}

1. Find a dragon that is not yet tame. This is the baby that hatched from your egg.
2. Hold a fish and right-click the dragon. Fish means the `minecraft:fishes` item tag: cod, salmon, tropical fish, pufferfish and the cooked cod and salmon, plus any fish other mods add to that tag.
3. Each fish is used up and has a **1 in 5 chance** to tame the dragon. Hearts mean it worked, smoke means try again.
4. A tamed dragon follows you, sits when told to and fights for you.

### Looking after your dragon {#looking-after-your-dragon}

| Do this | Use | Result |
|---|---|---|
| Heal | Any meat (the `meat` item tag), when it is hurt | Heals as much as the food's nutrition |
| Sit or stand | A bone, or sneak and right-click | Toggles sitting |
| Saddle | A saddle, on a tamed juvenile or adult | Saddled. Only its owner can then ride it |
| Take the saddle off | Shears | The saddle drops back to you. The shears lose 1 durability |

A dragon defends its owner. It attacks what hurts you and what you hit, and it fights back when hurt. Hatchlings and dragons with a rider do not attack.

Dragons never despawn, and a tamed one follows you around.

## Riding and flying {#riding-and-flying}

1. Make sure the dragon is tamed, a juvenile or adult, and saddled.
2. Right-click it with something that is not fish, and without sneaking (sneak and right-click makes it sit). You mount it.
3. By default the camera goes to third person when you mount (setting `third_person_on_mount`).
4. Walk with the usual movement keys. The dragon runs on the ground.
5. Press [[Space]] (jump). A dragon that can fly takes off with a strong jump.

In the air:

| Key | Action |
|---|---|
| [[Space]] | Fly up |
| [[Z]] | Fly down ("Flight Descent", rebindable, category Dragon Mounts) |
| [[F6]] | Turn camera-driven flight on or off ("Flight Commands", rebindable). A message tells you which |
| Move forward | Fly in the direction you face. With camera-driven flight on, looking up or down climbs or dives |

With **camera-driven flight on** (the default) the dragon climbs or dives with your camera pitch while you move forward. Switch it off and only [[Space]] and [[Z]] change your height.

A dragon flies on its own whenever it is not a hatchling, not in water and more than about 3 blocks (scaled by its size) above the ground. It lands again when it reaches the ground. Flying speed is the dragon's `flying_speed` number: 0.32 for most, 0.392 for Aether dragons.

The pack's default options already set both keys: [[Z]] for descent and [[F6]] for camera flight. See [Controls](wiki:controls) for the other keys.

:::note Camera distance
In the third person view the camera sits 6 blocks back (distance 6.0), 4 blocks up (vertical 4.0) and centred (horizontal 0.0), for both the back and the front view. You can change all six numbers in `dragonmounts-client.toml`.
:::

## Breeding {#breeding}

1. Raise two dragons to **adults**. Both must be tamed.
2. Stand them within about 8 blocks of each other.
3. Feed **fish** to each of them. Hearts appear.
4. They meet and an **egg** appears where they stand. It starts hatching at once.
5. The new egg has one parent's breed, picked at random, unless a data pack defines a cross-breed. The mod itself has none, and I found none in Nytheria's data packs.
6. If both parents have custom names, the baby's name is a mix of the two.

Each dragon can breed only **2 times** (`reproduction_limits`, same for all eight breeds). Both parents use up one of their two tries. A dragon that has used both tries will not breed any more.

Because the egg starts in its parents' place, it can still change breed while hatching, like any egg. Move the egg or choose the spot with care if you want a particular breed.

## Where eggs are found {#where-eggs-are-found}

Dragon eggs appear in structure chests, **on by default** (`use_loot_tables = true`). The chance is a plain random chance per chest, the numbers below are Nytheria's values and are all the defaults:

| Breed | Chest | Chance |
|---|---|---|
| Aether | Dungeon (`simple_dungeon`) | 15 % |
| Fire | Desert pyramid | 7.5 % |
| Forest | Jungle temple | 30 % |
| Ghost | Woodland mansion | 20 % |
| Ghost | Abandoned mineshaft | 9.5 % |
| Ice | Igloo | 20 % |
| Nether | Bastion treasure room | 35 % |
| Water | Buried treasure | 17.5 % |
| End | No chest. The vanilla Dragon Egg becomes this breed | none |

Several structure mods replace these chests, and the mod shares the chance with the replacement. These are installed in Nytheria and covered: YUNG's Better Dungeons (skeleton, zombie and small dungeon chests, Aether), YUNG's Better Desert Temples (Fire), YUNG's Better Jungle Temples (Forest), YUNG's Better Ocean Monuments (upper side chamber, Water), Repurposed Structures (dungeons, jungle pyramids, mansions, igloos and bastion treasure), Let's Do Beachparty (buried treasure, Water) and Moog's Nether Structures (dragon arena chest, Nether). The Ghost rule also covers the chest tables under `minecraft:chests/illager_mansion`. Whether every structure of the pack that replaces a vanilla chest is covered has not been checked one by one.

Chests that Lootr turns into per-player chests give each player their own roll. See [Per-Player Loot](wiki:lootr-and-loot). Eggs do not turn up in other modded chests, because the mod keeps them out of Lootr's integrated loot.

## Settings {#settings}

The files are `config/dragonmounts-common.toml` (world and server) and `config/dragonmounts-client.toml` (your game). Nytheria uses the default for every setting, so the right column also lists the default.

| Setting | Default | Nytheria | What it does |
|---|---|---|---|
| `allow_egg_override` | `true` | `true` | Right-clicking the vanilla Dragon Egg makes it hatchable |
| `replenish_eggs` | `true` | `true` | Puts an egg on the exit portal after every Ender Dragon kill, if there is none |
| `use_loot_tables` | `true` | `true` | Eggs appear in structure chests |
| `update_habitats` | `true` | `true` | Hatching eggs can change breed to fit their surroundings |
| `egg_loot_chances.*` | see the chest table | defaults | 0 never, 1 always. One entry per chest, for example `aether_in_simple_dungeon_chance` |
| `reproduction_limits.<breed>` | `2` for all eight | `2` | How many times a dragon can breed. `-1` is no limit, `0` is never |
| `camera_driven_flight` | `true` | `true` | Vertical flight follows the camera pitch |
| `third_person_on_mount` | `true` | `true` | Switch to third person when you mount and back when you get off |
| `camera_offsets.third_person_back` and `third_person_front` | distance 6.0, vertical 4.0, horizontal 0.0 | same | Where the third person camera sits while you ride |

Rebind [[Z]] and [[F6]] in the controls screen under "Dragon Mounts".

## Works with {#works-with}

| Mod | What changes |
|---|---|
| [Jade](wiki:mods/jade) | Shows an egg's breed and stage, and a dragon's breed, life stage and whether it is saddled |
| [EMI Remastered](wiki:mods/emi-remastered) | One egg and one spawn egg per breed, plus info pages for hatching, habitats and the vanilla egg |
| [Carry On](wiki:mods/carry-on) | Dragons and dragon eggs cannot be picked up |
| [Lootr Remastered](wiki:mods/lootr-remastered) | Eggs in Lootr chests are per player, and excluded from integrated loot |
| [AdventureZ](wiki:mods/adventurez) | Its own dragon can also be hatched. The pack has `allow_dragon_hatching` set to `false`, so the vanilla Dragon Egg belongs to Dragon Mounts |
| [Mod Menu](wiki:mods/mod-menu) | Shows the mod and a link to the original Dragon Mounts: Legacy |
| [Fabric API](wiki:mods/fabric-api) and [Forge Config API Port](wiki:mods/forge-config-api-port) | Needed by the mod |

:::note Not the same as the Dragon Tuning data pack
`nytheria_dragon_tuning` is not about your dragon. It sets the **Ender Dragon's** health to 600 through True Ending. Your tamed dragons use the numbers on this page.
:::

## What this mod does not have {#what-this-mod-does-not-have}

- **No recipes.** The jar has none. Dragons come from eggs only.
- **No wild dragons.** Nothing spawns on its own.
- **No dragon armor, no whistle, no fire breath.** The ambient sounds of dragons are only sounds. Fire breath on [[G]] belongs to AdventureZ, not to this mod.
- **Spawn eggs are for creative mode.** Using one on a dragon of the same breed spawns a baby.

## Credits {#credits}

- **Dragon Mounts: Legacy** by **Kay9** is the mod this port is based on.
- **Dragon Mounts** by **ata4 / BarracudaATA** is the original mod, including the dragon model and its animation.
- **Fabric port** by **Navrelis**, for Nytheria and for everyone.
- Licence: GNU GPL v3, the same as the upstream mod. The port is unofficial and not endorsed by Kay9 or ata4.

If a problem only happens in this port, report it to the port's own issue tracker or on the Nytheria Discord ([Discord](https://discord.gg/kSp9d7YS2a)), not to the original authors. See also [Credits](wiki:credits).

## FAQ {#faq}

**How do I get the first dragon?** Beat the Ender Dragon, then right-click the Dragon Egg on the exit portal. Or find an egg in a chest. Place it, right-click it, wait for the four stages.

**My egg changed colour and breed. Is that a bug?** No. It is the habitat system. Hatching eggs adapt to where they sit until stage 3. Move the egg before you start it, or set `update_habitats` to `false`.

**Can I carry an egg that is already hatching?** Yes, you can break it and place it again. It keeps its breed, name and stage.

**Why can't I saddle my baby?** A hatchling is under 30 minutes old. Wait until it is a juvenile. Jade shows the life stage.

**The fish does not tame it.** Each fish has a 1 in 5 chance. Keep feeding fish. Cooked fish work too.

**Can I ride a dragon in the Nether, the End or the Aether?** Nothing in the mod blocks flying in other dimensions. Check the usual limits of the pack, such as the height of the dimension.

**Does it fight bosses?** It attacks what hurts you or what you hit, with the attack damage on this page. Bosses scale to you through [Player Difficulty](wiki:mods/player-difficulty), and the dragon does not change that.

**How do I breed more?** Two tamed adults, fish for both. Each dragon has 2 tries.

**Can my friends ride my dragon?** No. Only its owner can saddle and ride it. See [Play with Friends](wiki:multiplayer) for sharing the world.

## See also {#see-also}

- [Animals, Pets & Mounts](wiki:animals-and-taming): all other pets and rides
- [The Ender Dragon](wiki:ender-dragon): the fight that gives you the first egg
- [Per-Player Loot](wiki:lootr-and-loot): how chests give each player their own loot
- [Structures](wiki:structures): where the chests are
- [Controls](wiki:controls): the shared keys
- [Made for Nytheria](wiki:made-for-nytheria): the other mods Navrelis made
