---
title: Performance & Shaders
slug: performance-and-shaders
section: Server
summary: How Nytheria keeps about 400 mods running well: memory, the performance mods, TickMender, the starting video settings, the included shader packs (the K wheel) and tips for weaker PCs.
---
Nytheria runs about 400 mods on Minecraft 1.21.1 with Fabric, so it ships a full set of speed mods, its own repair mod [TickMender](wiki:mods/tickmender) and a memory recommendation. Shaders are included, and the [[K]] wheel switches them on and off. This page covers memory, the performance mods, the starting video settings, the shader packs and the steps for a PC that struggles.

**The short version:** give the game 10 GB, leave the starting video settings alone, and turn shaders off first with the [[K]] wheel if the frame rate is low.

## Memory first {#memory-first}

Give the game 10 GB (10,240 MB). The pack does not support less than 8 GB (8,192 MB). The pack's own measurements say that the memory in use during play is 6 to 7 GB, and that a resource reload late in a long session needs about 9 to 10 GB. The same figures are on the [Installation](wiki:installation) page, together with the steps for the CurseForge app.

- The CurseForge app does not read the pack's `user_jvm_args.txt` and starts the game with its own small default. You set the memory with the slider in the profile options.
- [Memory Settings](wiki:mods/memory-settings) warns when the game has less than 4,096 MB or more than 12,288 MB, and when your value is more than 30 percent away from its own table. Do not give the game all of your RAM.
- TickMender shows a title-screen hint with the recommended Java arguments. It adds "This modpack runs best with 10 GB of memory" only when the game has less than 10,000 MB and the PC has at least 16,000 MB of RAM.

According to the pack's own measurements, the pack's tuned G1 line of Java arguments beats the ZGC and AppCDS alternatives, but at 8 GB a long flight still causes one or two full garbage collections of 1.2 to 1.9 seconds, whatever arguments you use. That is the reason for the 10 GB recommendation. The line is optional and is printed on the Installation page.

## Overview {#overview}

Performance in a pack this size comes from four layers. Rendering mods draw less. Game-logic mods do the same work with fewer steps. Memory and loading mods shrink what stays in RAM. Finally, TickMender repairs known problems in other mods. Everything below works without any setting from you.

## Performance mods {#performance-mods}

Nytheria lists more than 30 mods in the catalogue category Performance, plus the shader helper Euphoria Patcher. The table names the main ones by job. Server-side mods are invisible to players but matter when you host a world.

| Job | Mods |
|---|---|
| Rendering | [Sodium](wiki:mods/sodium) (the rendering engine), [Sodium Extra](wiki:mods/sodium-extra) and [Reese's Sodium Options](wiki:mods/reese-s-sodium-options) (the video screen), [ImmediatelyFast](wiki:mods/immediatelyfast) (text, GUI and held items), [Entity Culling Fabric/Forge](wiki:mods/entity-culling-fabric-forge) and [MoreCulling](wiki:mods/moreculling) (skip what you cannot see), [Particle Core](wiki:mods/particle-core), [BadOptimizations](wiki:mods/badoptimizations), [Ixeris](wiki:mods/ixeris) (input on its own thread), [Fast Paintings](wiki:mods/fast-paintings), [Fast Item Frames](wiki:mods/fast-item-frames) |
| Game logic and world generation | [Lithium (Fabric/NeoForge)](wiki:mods/lithium-fabric-neoforge), [Concurrent Chunk Management Engine](wiki:mods/concurrent-chunk-management-engine) (C2ME), [ScalableLux](wiki:mods/scalablelux) (light engine), [Noisium](wiki:mods/noisiumforked), [Chunk Sending](wiki:mods/chunk-sending) |
| Memory and loading | [FerriteCore (Fabric)](wiki:mods/ferritecore-fabric), [ModernFix](wiki:mods/modernfix), [Ksyxis](wiki:mods/ksyxis) (no spawn chunks at world start), [Not Enough Recipe Book \[NERB\]](wiki:mods/not-enough-recipe-book-nerb), [fix GPU memory leak](wiki:mods/fix-gpu-memory-leak) |
| Busy worlds | [Alternate Current](wiki:mods/alternate-current) (redstone), [Clumps](wiki:mods/clumps) (XP orbs), [Leaky - Item Lag Fix](wiki:mods/leaky-item-lag-fix) (dropped items), [Let Me Despawn](wiki:mods/let-me-despawn), [Leaves Be Gone](wiki:mods/leaves-be-gone) |
| Background | [Dynamic FPS](wiki:mods/dynamic-fps) cuts resource use while the window is unfocused or idle |
| Server side | [ServerCore](wiki:mods/servercore), [Very Many Players (Fabric)](wiki:mods/very-many-players-fabric), Alternate Current, [spark](wiki:mods/spark), [Observable](wiki:mods/observable) |

The shipped Sodium defaults are applied once through Keybind Overrides: automatic chunk builder threads, deferred chunk building, a render-ahead limit of 3, block face and fog occlusion culling, and entity culling on. A pack update only reaches settings you never changed.

## TickMender {#tickmender}

[TickMender](wiki:mods/tickmender) is a mod made for Nytheria. It does not change gameplay. It carries 57 switches, and all but one are on in the pack. They fix lag spikes, memory leaks, load-time stalls and noisy logs, in the game itself and in other mods, among them Puzzles Lib, the Aether, the Twilight Forest, Better Caves and Iris. A log filter keeps known, harmless warnings of other mods out of the log. See [TickMender](wiki:mod-tickmender) for every switch.

- **Camera shake limit.** TickMender caps the screen shake that other mods cause at strength 0.5 and 6 degrees per frame, so shake from other mods is weaker.
- **Java hint.** On the title screen it shows the recommended Java arguments with a Copy button, a Done button and "Do not show again". It never writes launcher files and never contains `-Xmx` or `-Xms`.
- **Measured effect.** According to its README, a warm start loaded a world in 6 to 8 seconds instead of 34 to 47 seconds in most runs on the author's PC. Your numbers will differ.

## Starting video settings {#starting-video-settings}

The pack ships these video settings as a good starting point on the first launch. After that, your own changes are kept.

| Setting | Starting value |
|---|---|
| Render distance | 12 chunks |
| Simulation distance | 10 chunks |
| Max frame rate | 140 |
| VSync | off |
| Graphics | Fancy |
| Entity distance | 75 % |
| Biome blend | 2 |
| Mipmap levels | 4 |
| Particles | All |
| Clouds | on |
| Fullscreen | on |
| GUI scale | 3 |

These values are one machine's settings, so treat them as a starting point rather than a promise. [Keybind Overrides](wiki:mods/keybind-overrides) applies them once, and a later pack update only reaches options you never touched. Press [[F11]] to switch between full screen and a window if you want a chat or the CurseForge app next to the game.

## Shaders {#shaders}

Shaders give the world shadows, water and sky effects, and they cost frame rate, above all the shadows. Nytheria includes three shader packs and a ready-made preset.

### What is included {#what-is-included}

[Iris Shaders](wiki:mods/iris-shaders) 1.8.14-beta.1 loads the packs and runs on Sodium. The pack folder holds three shader packs and one generated preset folder:

| Entry | What it is |
|---|---|
| [BSL Shaders](wiki:mods/bsl-shaders) v10.1.1 | BSL Shaders |
| [Complementary Shaders - Unbound](wiki:mods/complementary-shaders-unbound) r5.10.1 | Complementary Shaders - Unbound |
| [Derivative Shaders](wiki:mods/derivative-shaders) d24.4.4 | Derivative Shaders |
| [Complementary Unbound + Euphoria Patches](wiki:mods/complementaryunbound-r5-10-1-euphoriapatches-1-11-6) | The preset folder that [Euphoria Patches](wiki:mods/euphoria-patches) builds from Complementary Unbound at start-up, with its extra settings. It is the pack that Iris has preselected |

Shadows render up to 24 chunks at most (`maxShadowRenderDistance`), and Iris uses the sRGB colour space.

### Switch shaders on and off {#switch-shaders-on-and-off}

- [[K]] is a wheel with two actions. **Toggle Shaders** turns shaders on or off. The Complementary Unbound plus Euphoria Patches preset is already selected, so one pick switches it on. Once you have picked it, a tap of [[K]] repeats it.
- The **shader pack screen**, where you pick another pack, is the other action on the [[K]] wheel.
- Reload Shaders has no key in the pack. Bind one in Key Binds if you want it. See [Controls](wiki:controls#keybind-wheels).

### Shaders and the other visual mods {#shaders-and-the-other-visual-mods}

- [Stellar View Remastered](wiki:mods/stellar-view-remastered) draws the night sky, and hands the sky to the shader while one is active. It takes the sky back when you switch shaders off.
- Dynamic Lighting adds ordinary block light for held items. A shader pack with its own hand-held light can count a torch twice.
- [Early Bedtime](wiki:mods/early-bedtime) lets you sleep from tick 11,500 instead of later, because it exists for shader packs that get dark quickly.

More about the look of the world, the weather and the sky is on [Atmosphere & Visuals](wiki:atmosphere-and-visuals).

## Tips for a weaker PC {#tips-for-a-weaker-pc}

Change one thing at a time and check the frame rate after each step.

1. **Switch shaders off with the [[K]] wheel.** Shaders are the largest single cost.
2. **Lower the render distance** from 12, then the simulation distance from 10.
3. **Reduce particles** from All. The pack adds many particle effects.
4. **Switch Graphics from Fancy to Fast.**
5. **Turn off the Fresh Animations packs.** They animate mobs and need Entity Model Features and Entity Texture Features to work.
6. **Lower the entity distance** below 75 %.
7. **Check the memory** against the first section.

Two settings are already in your favour. [Dynamic FPS](wiki:mods/dynamic-fps) lowers the frame rate while the window is in the background, which is why the frame rate drops when you alt-tab. [Sodium Extra](wiki:mods/sodium-extra) adds extra pages to the video screen where you can switch off single effects.

:::tip Fly slower through new land
New terrain is the heaviest work for the game. The pack lowers C2ME's chunk sending speed multiplier from 200 to 100 percent, so chunks arrive a little slower and without bursts. Flying fast through unexplored land with a long render distance still costs more than anything else.
:::

## Particles, light and animation {#particles-light-and-animation}

Several visual mods have a cost you can see in the frame rate, and the pack already trims some of it.

- **Particles.** [Particular Reforged](wiki:mods/particular-reforged) has its fireflies, falling leaves and waterfall spray switched off. Subtle Effects has particle culling on, with a render distance of 5.
- **Light.** Dynamic Lighting runs in `fancy` mode with the `short` range. Self light and entity lights are on.
- **Animation.** The Fresh Animations family and Fresh Moves are resource packs. Entity Model Features, Entity Texture Features and Entity Sound Features make them work, and NotEnoughAnimations adds more animation.
- **Camera.** Camera Overhaul is on, also in third person, with a sway of 0.6 and a screen-shake maximum of 2.5. TickMender's camera shake limit (half strength, 6 degrees per frame) applies on top of it.
- **Biome colours.** Better Biome ReBlend adds its own blend radius of 7 on top of the biome blend of 2 in the table above.

## Resource packs and speed {#resource-packs-and-speed}

The `resourcepacks` folder holds 16 packs: the Fresh Animations family and Fresh Moves, two icon packs, Enhanced Boss Bars, the waystone textures, Modded Swords x Punchy, the Wayfarer's Journal theme, a fix for the Aether and Mandala's GUI x Nytheria (off until you enable it). The pack's default selection enables most of the others, and the later entries win where two packs change the same file. The Fresh Animations packs sit above the base pack, as their add-ons require, and Enhanced Boss Bars is enabled by default. If you turn the animation packs off to save frame rate, leave the rest of the list as it is.

Three global resource pack folders are always on. They hold the quest book theme, a fix for the EMI defaults and a few small fixes, so there is nothing to tune in them.

## Hosting a world {#hosting-a-world}

If you host, the server-side mods matter more than the video settings. [ServerCore](wiki:mods/servercore) and Very Many Players tune ticking and busy servers, [Chunk Sending](wiki:mods/chunk-sending) reduces network load, and Alternate Current speeds up redstone. The server pack asks for 10 GB of RAM in its `variables.txt` (8G to 12G, depending on the machine), and the machine needs about 25 percent more than that. Memory advice for servers, the ports and the step-by-step setup are on [Get a Server](wiki:running-a-server). The server pack leaves out all the rendering mods above, because a server draws nothing.

## Finding the cause of lag {#finding-the-cause-of-lag}

- **The debug screen.** [BetterF3](wiki:mods/betterf3) replaces the [[F3]] screen with a tidier one. Watch the memory value. If it climbs to the top again and again, the game needs more memory or something leaks.
- **spark** (also on the server) is a profiler for the client and the server that shows what uses CPU time and memory. Attach its report when you ask for help on [Discord](https://discord.gg/kSp9d7YS2a).
- **Observable** is a lag profiler for busy chunks and entities. Its key is unbound; bind one in Key Binds if you want it.

If the game crashes or freezes instead of just running slowly, read [Troubleshooting](wiki:troubleshooting).

## See also {#see-also}

- [Installation](wiki:installation) - memory slider and the optional Java arguments
- [Troubleshooting](wiki:troubleshooting) - startup problems, crashes and keys
- [Controls](wiki:controls) - the shader keys and the Keybind Overrides wheels
- [Atmosphere & Visuals](wiki:atmosphere-and-visuals) - sky, weather, sound and light
- [Made for Nytheria](wiki:made-for-nytheria) - TickMender and the other mods built for the pack
