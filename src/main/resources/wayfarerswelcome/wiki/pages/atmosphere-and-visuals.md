---
title: Atmosphere & Visuals
slug: atmosphere-and-visuals
section: World
summary: The resource packs, sky, weather, light, sound and camera mods behind Nytheria's look and feel, with the pack's own settings. Shaders are on the performance page.
---
Nytheria is built to look and sound alive: animated mobs, a real night sky, drifting leaves, moving light, living ambience and a custom interface. This page covers the resource packs and the visual and sound mods behind that and the settings the pack ships. Shaders and frame-rate tuning live on [Performance & Shaders](wiki:performance-and-shaders).

## Overview {#overview}

Most of the atmosphere comes from three layers. Resource packs change how things look and are animated. Visual mods add sky, weather, particles and light. Sound mods add ambience, music and footsteps. Shaders are the one part that is off by default; turn them on with Toggle Shaders on the [[K]] wheel.

## Resource packs {#default-resource-packs}

The pack folder holds 16 resource packs as zip files. Three more load as global packs from the pack itself (the quest book theme, a recipe viewer fix and small resource fixes), and Xaero Icon Fix carries its own icon pack. The packs below are the ones you will notice.

| Pack | Made by | What it does | On by default |
|---|---|---|---|
| [Mandala's GUI x Nytheria](wiki:mods/mandala-s-gui-x-nytheria) | Navrelis | Nytheria's interface: Mandala's GUI, merged and recoloured | No, switch it on yourself |
| [Fresh Animations](wiki:mods/fresh-animations) | FreshLX | Animated mob models; works with Entity Model Features | Yes |
| Fresh Animations add-ons | FreshLX | Extensions, details, emissive eyes and spiders | Yes |
| [Fresh Moves](wiki:mods/fresh-moves) | Ithan | Player animations, with animated eyes | Yes |
| [Icon Fresh](wiki:mods/icon-fresh) | godkyo98 | Xaero map icons that match Fresh Animations | Yes |
| [Icon Xaero's](wiki:mods/icon-xaero-s) | godkyo98 | Icons for Xaero's Minimap and World Map | Yes |
| [Enhanced Boss Bars](wiki:mods/enhanced-boss-bars) | Nakuring | The look of boss bars | Yes |
| [Fresh Waystones Texture](wiki:mods/fresh-waystones-texture) | zozozrob | Waystone textures | Yes |
| [Diagonalwalls Aether Fix](wiki:mods/diagonalwalls-aether-fix) | The pack owner | Stops Diagonal Walls from processing Aether walls, which would cause hundreds of model errors and a long start-up | No (loaded as a global pack) |

**Enhanced Boss Bars is on by default.**

The default list names built-in packs of vanilla and Fabric API, packs that live inside mods (Xaero Icon Fix, Moonlight, the Accessorify pack, Punchy, ClientSort's dark buttons and the black icons of Simple Voice Chat) and the packs from the folder. Later entries have priority over earlier ones, so the Fresh Animations add-ons sit above the base pack, as they require. The Fresh Animations add-ons now include Creepers and Objects too.

Three more packs are always on and never appear in the list: the quest book theme, a fix for recipe viewer defaults in EMI, and small resource fixes. They are loaded as global packs, so you cannot turn them off in the screen. The folder also holds Modded Swords x Punchy, a compatibility pack for Better Combat.

**Mods that support resource packs.** [Continuity](wiki:mods/continuity) draws connected textures, and [\[EMF\] Entity Model Features \[Fabric & Forge\]](wiki:mods/emf-entity-model-features-fabric-forge), [\[ETF\] Entity Texture Features - \[Fabric & Forge\]](wiki:mods/etf-entity-texture-features-fabric-forge) and [\[ESF\] Entity Sound Features](wiki:mods/esf-entity-sound-features) let packs change models, textures and sounds of mobs. [Polytone](wiki:mods/polytone), [Resource Pack Overrides](wiki:mods/resource-pack-overrides) and [BetterGrassify](wiki:mods/bettergrassify) handle smaller jobs.

## Sky, weather and clouds {#sky-weather-and-clouds}

[Stellar View Remastered](wiki:mods/stellar-view-remastered) gives the night sky real stars and planets, shooting stars and meteor showers. It keeps the vanilla moon cycle (the moon itself is drawn as a real moon, not the vanilla texture) and adds light pollution. In the pack it replaces the sky in all five of the dimensions it supports: the Overworld, the Nether, the End, the Twilight Forest and the Aether. The shooting-star chance and the meteor-shower chance are both 10 in every one of them, and in the End the stars are always visible. Version 1.1.0 also draws its own soft clouds in the Overworld with a cloud renderer built into the mod, unless a shader pack brings its own. The pack ships no separate cloud mod. Eternal Starlight, the Otherside, the Astral Dimension and Setback are not in its list, so they keep their own skies. When you switch on a shader, Stellar View hands the sky over to it, and takes it back when shaders go off.

[Cool Rain](wiki:mods/cool-rain) gives rain a different sound on each material. [Snow! Real Magic! (Fabric)](wiki:mods/snow-real-magic-fabric) makes snow pile up, and [Winter Overhaul](wiki:mods/winter-overhaul) adds winter detail to snowy biomes; both are explained on [World Generation](wiki:world-generation). [Falling Leaves (Fabric)](wiki:mods/falling-leaves-fabric) drops leaves from trees: its spawn rate is 10 and its winter factor is 0.1. Wind is on everywhere except in the Nether and the End.

## Sky in each dimension {#sky-in-each-dimension}

| Dimension | Time | Light and sky |
|---|---|---|
| Overworld | day and night | Stellar View stars, planets, meteors and clouds |
| Nether, End | fixed (Nether 18000, End 18000) | Stellar View sky; End stars always visible |
| Aether | no fixed time | Stellar View sky |
| Twilight Forest | fixed dusk, 13000 | Stellar View sky, ambient light 0.01 |
| Eternal Starlight | fixed 12900, blue dusk | not in Stellar View's list, ambient light 0 |
| Otherside | fixed 18000, stone ceiling | no skylight, ambient light 0.05 |
| Astral Dimension, Setback | no fixed time | not touched by Stellar View; Setback has no skylight |

If you play with a shader pack that gets dark early, [Early Bedtime](wiki:mods/early-bedtime) lets you sleep from tick 11,500.

## Particles and effects {#particles-and-effects}

| Mod | What it adds | Pack settings |
|---|---|---|
| [Particular Reforged](wiki:mods/particular-reforged) | Water splashes and cave dust | Fireflies, falling leaves, cascades, waterfall spray and bubbles are off, so other mods do them |
| [Subtle Effects](wiki:mods/subtle-effects) | Many small particle details and a few sounds | Particle culling on; render distance 5 |
| [Visuality](wiki:mods/visuality) | Sparkles, rain circles, hit particles | - |
| [Effectual](wiki:mods/effectual) | More particle effects | - |
| [Particle Effects](wiki:mods/particle-effects) | Textured particles for the vanilla effects | - |
| [Dyed Flames](wiki:mods/dyed-flames) | Coloured fire to match the source block | - |
| [Wakes](wiki:mods/wakes) | Splashes and wakes behind boats and swimmers | - |

The pack keeps the particle count under control with [Particle Core](wiki:mods/particle-core), which culls and optimises particles; see [Performance & Shaders](wiki:performance-and-shaders).

## Light and fire {#light-and-fire}

[Obscura's Dynamic Lighting](wiki:mods/obscura-s-dynamic-lighting), called Dynamic Lighting in the pack, lets held items, dropped items and burning entities light up their surroundings, and the light moves with them. The pack uses mode `fancy`, range `short` (the light loses 2 levels per block), own light and entity lights on, and "simple" lighting for creepers and TNT. The key "Toggle Own Light" is not bound. The light group also includes [Additional Lights](wiki:mods/additional-lights) and [Sooty Chimneys](wiki:mods/sooty-chimneys).

:::tip Shaders and torches
A shader pack with its own hand-held light counts a torch twice when Dynamic Lighting is on. If that looks too bright, turn off the shader's hand-held light or Dynamic Lighting's own light in its settings.
:::

## Animation and camera {#animation-and-camera}

The animation pack family is Fresh Animations with its add-ons and Fresh Moves. They need Entity Model Features and Entity Texture Features, which the pack includes. Other mods add to the picture: [Not Enough Animations](wiki:mods/not-enough-animations) animates the player in more situations, [Skin Layers 3D](wiki:mods/skin-layers-3d) gives skins depth, and [ItemPhysic Full](wiki:mods/itemphysic-full) makes dropped items lie on the ground.

[CameraOverhaul](wiki:mods/cameraoverhaul) is on and also works in third person; its sway is 0.6 and its maximum screen shake 2.5. TickMender adds a limit for camera shake (strength 0.5, maximum 6 degrees). [Better Third Person](wiki:mods/better-third-person) gives the third-person camera its own rotation.

## Blocks and models {#blocks-and-models}

[Fast Paintings](wiki:mods/fast-paintings), [Connectible Chains \[Fabric\]](wiki:mods/connectible-chains-fabric) and [Beautify: Refabricated](wiki:mods/beautify-refabricated) polish block details, and the resource pack mods above smooth model gaps and grass edges.

## Sound and music {#sound-and-music}

[AmbientSounds 6](wiki:mods/ambientsounds-6) plays ambient loops for biomes, weather, caves and the time of day. [Biome Music](wiki:mods/biome-music) picks music by biome, cave, night, water, the End and the Nether, and the pause between songs is half of vanilla's (`delayModifier 0.5`). Music stops while a record plays. [Presence Footsteps](wiki:mods/presence-footsteps) gives footsteps that match the block; its settings are on the [[F8]] wheel. Cool Rain adds rain sounds and thunder, Subtle Effects adds a few sounds with its particles, Entity Sound Features lets packs vary mob sounds, and [Melody](wiki:mods/melody) is the library that plays background music.

The pack's own sound settings are:

| Mod | Setting | Value |
|---|---|---|
| AmbientSounds | General volume; dimension factors | 0.85; every factor 1 |
| Biome Music | Delay between songs; variance; smart music | Half of vanilla (0.5); on; on |
| Presence Footsteps | Own steps; other players; hostile mobs; passive mobs | 70; 100; 100; 85 |
| Presence Footsteps | Wet; foliage; running bonus | 50; 85; +7 |
| Presence Footsteps | Footwear sounds; multiplayer | On; on |

## How it fits together {#how-it-fits-together}

The layers are tuned to avoid doing the same job twice. Particular has its fireflies, falling leaves and waterfall spray switched off, because Subtle Effects and Falling Leaves already provide them. Fresh Animations needs the three entity-feature mods, so they come with the pack. Stellar View and the shader pack take turns with the sky. Dynamic Lighting and a shader pack with its own hand-held light overlap, as the tip above says. Better Biome ReBlend widens the colour blending between biomes, so biome borders look soft in the Overworld.

## Tips {#tips}

- Pack order matters: when two packs change the same file, the one with higher priority wins. The default list is ordered lowest priority first.
- [Resource Pack Overrides](wiki:mods/resource-pack-overrides) keeps the important packs active and tidies the selection screen, so do not be surprised if some packs do not appear there.
- Open the Presence Footsteps settings from the [[F8]] wheel if your steps sound too loud.
- If you find the screen shake or sway too strong, Camera Overhaul and TickMender both have limits that can be changed in their configs.

## Shaders {#shaders}

The pack ships three shader packs and one generated preset, and shaders are off by default. The pack uses Iris to load them. The full list, the key to toggle them and the settings are on [Performance & Shaders](wiki:performance-and-shaders).

## See also {#see-also}

- [Performance & Shaders](wiki:performance-and-shaders) - shader packs, video settings and FPS tuning.
- [World Generation](wiki:world-generation) - the snow, river and weather mods in context.
- [Controls](wiki:controls) - the keys for shaders, zoom and the wheel.
- [Made for Nytheria](wiki:made-for-nytheria) - the mods built for the pack, such as Stellar View Remastered.
