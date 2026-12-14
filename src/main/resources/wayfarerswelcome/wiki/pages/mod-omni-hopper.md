---
title: Obscura's Omni Hopper
slug: mod-omni-hopper
section: Mods
summary: A hopper that pulls from any side and pushes to any other side, 1.6 times as fast as vanilla. How to place it, how it behaves, its recipe and why it is handy next to the storage network.
---
The Omni Hopper is a hopper that is not stuck to the top and bottom. It pulls items from **any** side and pushes them out of **any other** side. That makes tight builds, sideways item lines and storage feeds much easier than with a vanilla hopper. Navrelis made it and Nytheria ships version **3.0.4** (mod id `omnihopper`, shown in game as "Omni Hopper").

## Why Nytheria has it {#why-nytheria-has-it}

A vanilla hopper only pushes in the direction it points and only pulls from above. Nytheria has plenty of chests, furnaces, mob farms and a [storage network](wiki:storage-and-logistics#storage-networks). The Omni Hopper lets you run a line of items past a corner, up a wall or from a side-mounted chest without building extra machinery. It also moves items faster. It is a small mod with one block, and it needs no setup.

|  |  |
|---|---|
| Version in the pack | v3.0.1 |
| Mod id | `omnihopper` |
| Author | Navrelis |
| Side | both (needs to be on the server and the client) |
| Needs | Fabric API, Java 21 |
| Config | none |
| Licence | All Rights Reserved |

## The block {#the-block}

There is one block and one item, the **Omni Hopper**. It has two faces that matter.

- The **input** side is the wide bowl. This is where it pulls items from.
- The **output** side is the little spout. This is where it pushes items to.

The input and output are always on different sides. With six sides for the input and five left for the output, that is **30 valid combinations**.

| Fact | Value |
|---|---|
| Inventory | 5 slots, the same window as a vanilla hopper |
| Speed | one item every **5 ticks** (a vanilla hopper needs 8), so 1.6 times as fast |
| Pulls from | any inventory on the input side, and item entities (dropped items) in the space on that side |
| Pushes to | any inventory on the output side |
| Redstone | a redstone signal switches it off, like a vanilla hopper |
| Comparator | reads how full the five slots are |
| Waterlogging | can be waterlogged |
| Mining | hardness 3.0, blast resistance 4.8. Needs a pickaxe, stone or better, to drop |
| Contents when broken | spill out as items |

Each cycle it tries to pull one item in (only when it is not full) and to push one item out (only when it is not empty). When it moved something, the next cycle starts 5 ticks later.

## Recipe {#recipe}

| Item | Makes | Grid, top to bottom |
|---|---:|---|
| Omni Hopper | 1 | iron ingot, -, iron ingot; diamond, chest, diamond; -, iron ingot, - |

The recipe is read from the mod's data in the pack. A dash means an empty slot.

## Place it the way you want {#place-it-the-way-you-want}

The game decides the two sides when you place the block.

1. Pick the block you want the hopper to push **into**, for example a chest.
2. Aim at the face of that block where the hopper should sit, and place it. The **output spout points into the block you clicked**.
3. The **input bowl faces toward you**, on the side opposite to where you are looking. If you look steeply down, the bowl faces up.
4. If the input and output would be the same side, the game picks another side for the output.

Two things set the sides: **where you look** sets the bowl, and **which face you click** sets the spout. They do not have to line up, and that is how you make a corner.

| You look | You click | Bowl (input) | Spout (output) |
|---|---|---|---|
| East | the west face of a block | west | east |
| East | the top face of a block | west | down |
| North | the south face of a block | south | north |
| Steeply down | the west face of a block | up | east, into the block |

If you get a side wrong, break the hopper and place it again from another angle. The block is the same for every combination, so you only need one item.

:::tip Check the shape before you walk away
The bowl and the spout have different shapes, so you can see both sides in the world. If an item does not move, look for the bowl: it must touch the inventory you want to pull from.
:::

## How to build with it {#how-to-build-with-it}

### Feed a chest from the side {#feed-a-chest-from-the-side}

1. Put the chest where the items should end up.
2. Stand on the side the items will come from and face the chest. Aim at the chest's face on your side and place the Omni Hopper there. The spout points into the chest and the bowl faces you.
3. Put the source against the bowl: a chest, a dropper, or an item line. Items arrive in the chest at one every 5 ticks.

### Pull from a chest and push around a corner {#pull-from-a-chest-and-push-around-a-corner}

1. Decide where the corner will be and where the chest you want to empty will sit: on the side the bowl will face.
2. Face along the line from that chest toward the hopper when you place it, so the bowl faces the chest.
3. Click the face of the receiving block that you want the spout to point into. Clicking the top face of a chest sends items down into it.
4. Chain several Omni Hoppers to run an item line along a wall or around a corner. Each hopper has its own input and output.

### Feed the storage network {#feed-the-storage-network}

The Omni Hopper works with anything that exposes an item inventory to Fabric, and that includes the Inventory Connector and the Inventory Interface of [Simple Storage Remastered](wiki:mods/simple-storage-remastered-tom-s-simple-storage-fork). Place the hopper so that the spout touches an Inventory Interface and it drops items into the whole network. Place it so that the bowl touches an Interface and it pulls items out of the network. See [Simple Storage Remastered](wiki:mod-simple-storage) for the blocks that move items in and out of a network.

### Collect dropped items {#collect-dropped-items}

Put the bowl at the spot where items fall or lie. It also picks up item entities in the space on its input side, so it can empty a collection floor into a chest.

## Good to know {#good-to-know}

- It works with any block that has an inventory the Fabric transfer system can use, so chests, barrels, furnaces and modded blocks all work. A furnace keeps its own rules for which side takes input, fuel and output.
- A full hopper stops pulling. A hopper with a full target stops pushing, and it waits.
- There is no filter and no screen with settings. It is a plain 5-slot hopper.
- Other mods' hoppers and pipes can also insert into an Omni Hopper and take items from it.

## Credits {#credits}

The Omni Hopper was written by **Navrelis**. The mod's licence is All Rights Reserved, so please ask before you reuse its code or assets.

## FAQ {#faq}

**Can I turn it after placing it?** No. Break it and place it again. You get the item back.

**Does it need a pickaxe?** Yes, a stone pickaxe or better, or it drops nothing. A vanilla hopper has the same hardness.

**Is it faster than a vanilla hopper?** Yes, it moves one item every 5 ticks instead of 8.

**Can it pull items from the ground?** Yes, it picks up dropped items on its input side.

**Does it work with the Simple Storage network?** Yes, through an Inventory Interface or a connector. See above.

**Why did my redstone line stop?** A hopper that gets a redstone signal turns off. Remove the power to switch it on again.

## See also {#see-also}

- [Simple Storage Remastered](wiki:mod-simple-storage): the network the hopper can feed
- [Storage Networks](wiki:storage-and-logistics#storage-networks): item movement in the pack
- [The mod's catalog entry](wiki:mods/obscura-s-omni-hopper)
