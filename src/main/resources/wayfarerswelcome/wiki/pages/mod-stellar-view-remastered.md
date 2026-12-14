---
title: Stellar View Remastered
slug: mod-stellar-view-remastered
section: Mods
summary: A real night sky with a Milky Way, planets, moons, shooting stars and soft clouds, which steps aside by itself when you switch a shader pack on.
---
Stellar View Remastered is the sky of Nytheria. It replaces the flat vanilla stars with a night sky built from individual stars, dust clouds, galaxies, planets and moons, and since version 1.1.0 it also draws its own soft clouds. Navrelis made it for the pack as a maintained fork of Stellar View by Povstalec. This page covers what the sky holds, every setting that matters, and how it behaves with shaders. Its short entry is on the [mod list](wiki:mods/stellar-view-remastered), and the sky in the pack is also touched on in [Atmosphere & Visuals](wiki:atmosphere-and-visuals).

:::note Quick facts
|  |  |
|---|---|
| Version in the pack | 1.1.0 (file `StellarViewRemastered-1.21.1-1.1.0-Fabric.jar`) |
| Game | Minecraft 1.21.1, Fabric Loader 0.16.14 or newer, Java 21, Fabric API |
| Mod id | `stellarview` |
| Side | Visual only. The server does not need it and nothing on the server changes |
| Config file | `config/stellarview-client.toml` |
| Licence | MIT |
| Based on | Stellar View 0.5.3 by Povstalec |
:::

## What it does in Nytheria {#what-it-does-in-nytheria}

You look up on a clear night and the sky is full. A band of dust and stars makes the Milky Way, planets and moons drift across, and now and then a shooting star crosses. The sky also reacts to where you stand and to the light around you. Stars dim when you are close to a lamp or a campfire, so the best view is away from your base.

Nytheria turns the replacement on in five places. The Overworld, the Nether, the End, the Twilight Forest and the Aether all use the Stellar View sky. You can read about those worlds on [The Overworld](wiki:dimension-overworld), [The Nether](wiki:dimension-nether), [The End](wiki:dimension-the-end), [The Twilight Forest](wiki:dimension-twilight-forest) and [The Aether](wiki:dimension-aether).

In the End the stars stay visible all the time. In the pack that setting is on, which is also the mod's own default.

## What Remastered changes {#what-remastered-changes}

Stellar View Remastered keeps the original mod id and config file, so old configs, resource packs and add-ons keep working. For the same reason you must never install it next to the original Stellar View. Use one or the other.

| Change | What you notice |
|---|---|
| **Vanilla Moon Cycle** (new option, on by default) | The Moon stays opposite the Sun. It rises at sunset, sets at sunrise and is not in the daytime sky. The original had a realistic 8-day orbit, so the Moon often hung in the daytime sky and at new moon showed as a dark square beside the Sun |
| **Disable With Shaders** (new option, on by default) | While an Iris shader pack is active, Stellar View draws nothing and the shader pack draws the sun, moon and stars. Switch shaders off and the Stellar View sky is back on the next frame, with no restart |
| **Meteor chances work** | The two chance options had no effect in the original. Now they are percentages with a default of 10. Meteors are much rarer than before |
| **Bug fixes** | A crash with a static sky in the End, sliders you could not set with the mouse, objects drawn in the wrong place, the Sun staying dim after a visit to the End, stars drawn twice, a sky that swept across a time jump, and GPU buffers that leaked on every resource reload |
| **Less work per frame** | Layers that are fully transparent or off screen are no longer built. The mod's own memory allocation on the render thread went from about 159 KiB to about 39 KiB at night, and from about 124 KiB to about 27 KiB by day (measured in a large modpack with a sky-only view, estimates) |
| **Smaller download** | About 0.6 MB instead of about 1.3 MB |
| **Own clouds** (1.1.0) | Soft, voluminous clouds instead of flat vanilla ones. See [Clouds](wiki:mod-stellar-view-remastered#clouds) |
| **Mod Menu is optional** | It is still the easiest way to reach the config screen, and the pack ships it |

The full list of fixes is in the mod's changelog on its [GitHub page](https://github.com/navrelis/StellarViewRemastered).

## What is in the sky {#what-is-in-the-sky}

The numbers below are counted from the data files inside the pack's jar. Every item is a data file, so resource packs can change or add objects.

| Group | Files in the jar | Examples |
|---|---:|---|
| Planets and dwarf planets | 26 | Mercury to Neptune, Pluto, Ceres, Eris, Haumea, Makemake, Sedna, the Proxima Centauri and Rigil Kentaurus planets, and one extra planet file for the End |
| Moons | 51 | Luna, Phobos and Deimos, the big moons of Jupiter, Titan, Triton, the small moons of Pluto |
| Star fields (galaxies) | 12 | The Milky Way and its satellites such as the two Magellanic Clouds, Andromeda with M32 and M110, Triangulum, NGC 3109, the Pegasus Dwarf |
| Stars | 9 | Sol, the Alpha Centauri stars, Proxima Centauri, Betelgeuse, and the supernova remnants SN 1987A and SN 1885A |
| Nebulae | 6 | Crab, Dumbbell, Eagle, Lagoon, Orion and Ring |
| Constellations | 2 | Orion and the Pleiades |
| Black holes | 1 | Sagittarius A |
| Dust cloud and star distributions | 11 | The shapes that dust and stars follow inside the galaxies |
| Textures | 129 | Planet, moon, nebula, ring and meteor images |

The jar holds four "view centers", one each for the Overworld, the End, the Aether and the Twilight Forest. The Twilight Forest also has its own planet and a purple Milky Way. The mod also ships 25 shader files for stars, dust clouds and clouds, and English, German, Czech, Hungarian and Japanese texts.

## Where to find things {#where-to-find-things}

- **Overworld.** Look up at night. The Sun and the Moon are part of the system too, and with the vanilla moon cycle the Moon is only in the night sky.
- **Shooting stars.** About one in every ten 1000-tick periods has one, and about one day in ten has a meteor shower (the default 10 percent).
- **End.** The stars are always visible, day or night.
- **Twilight Forest and Aether.** Both skies are replaced by default, using the data that comes with the mod.
- **Stars look dim.** You are close to a light source. Stars dim near light on purpose. Walk away from your lamps.

## Clouds {#clouds}

Version 1.1.0 draws its own clouds in place of the flat vanilla ones. They are many overlapping puffs, drawn in vanilla style.

- White by day, warm orange toward the Sun at sunrise and sunset with violet on the far side, dark blue at night (brighter at full moon), with a silver lining around the Sun.
- Rain and thunder make them grow, merge and darken smoothly. Lightning lights them up.
- Far clouds shrink and melt into the fog. Close clouds fade softly when you fly through them.
- They follow the vanilla cloud setting: Off means no clouds, Fast means flat sheets, Fancy means the full volume. Fabulous graphics works too.
- They are built on a background thread. With the default settings that is about 13,000 puffs and about 0.2 MB of cloud data, and no network access is used.

Clouds are left alone in dimensions with their own sky or cloud renderer (the Aether, the Twilight Forest, the Nether and the End). While an Iris shader pack is active, the pack's own clouds are used. If you add the standalone Better Clouds mod, Stellar View leaves the clouds to it. With Sodium, the Stellar View clouds replace Sodium's, and the cloud height from Sodium Extra is respected. Nytheria has both Sodium and Sodium Extra.

The cloud look was inspired by Better Clouds by Qendolin. Stellar View's renderer is an independent implementation.

## Settings {#settings}

Open the screen from [Mod Menu](wiki:mods/mod-menu): pick Stellar View Remastered and press Configure. It has a page for each world (Overworld, Nether, End, Aether, Twilight Forest), a General page and a Clouds page. Changes apply right away.

You can also edit `config/stellarview-client.toml`. The file ignores lines that start with `#` or `[`, a value that is not `true` or `false` falls back to its default with a warning in the log, and numbers outside the allowed range are clamped. Keys that are missing from the file simply use their default.

:::note Nytheria runs the defaults
Every key in the pack's `stellarview-client.toml` is at the mod's default. The pack's file was written before version 1.1.0, so it does not list `client.disable_with_shaders`, `client.overworld.vanilla_moon_cycle` or the Clouds section. They use their defaults, which are the values below.
:::

### General {#general}

| Setting | Key | Default | Nytheria |
|---|---|---|---|
| Disable With Shaders | `client.disable_with_shaders` | on | default (on) |
| Static Sky | `client.static_sky` | off | off |
| Instancing | `client.instancing` | on | on |
| Alt vertex build order | `client.alt_vertex_build_order` | off | off |
| Use game ticks | `client.use_game_ticks` | off | off |
| Tick multiplier (1 to 1000) | `client.tick_multiplier` | 1 | 1 |
| Disable view center rotation | `client.disable_view_center_rotation` | off | off |
| Space region render distance (1 to 12) | `client.space_region_render_distance` | 8 | 8 |
| Gravitational lensing | `client.gravitational_lensing` | on | on |
| Dust clouds | `client.dust_clouds` | on | on |
| Disable stars | `client.disable_stars` | off | off |
| Textured stars | `client.textured_stars` | on | on |
| Light pollution | `client.light_pollution` | on | on |
| Star brightness (0 to 100) | `client.star_brightness` | 100 | 100 |
| Dust cloud brightness (0 to 100) | `client.dust_cloud_brightness` | 100 | 100 |

### Per world {#per-world}

Each world has the same switches under its own prefix: Overworld `client.overworld.`, Nether `client.nether.`, End `client.end.`, Aether `client.aether.` and Twilight Forest `client.twilightforest.`.

| Setting | Overworld | Nether | End | Aether | Twilight Forest |
|---|---|---|---|---|---|
| Replace the vanilla sky (`replace_vanilla`, `replace_default` in the Aether and Twilight Forest) | on | on | on | on | on |
| Config priority over resource packs (`config_priority`) | off | off | off | off | off |
| Stars always visible (`stars_always_visible`) | off | off | **on** | not offered | not offered |
| Meteor shower chance per day, 0 to 100 (`meteor_shower_chance`) | 10 | 10 | 10 | 10 | 10 |
| Shooting star chance per 1000 ticks, 0 to 100 (`shooting_star_chance`) | 10 | 10 | 10 | 10 | 10 |

Nytheria uses these values as listed. The End row is the only one that differs from the other worlds, and it is the mod's own default there.

### Overworld extras {#overworld-extras}

| Setting | Key | Default | Nytheria |
|---|---|---|---|
| Vanilla Moon Cycle | `client.overworld.vanilla_moon_cycle` | on | default (on) |
| Use the vanilla Moon texture | `client.overworld.vanilla_moon` | off | off |
| Z rotation multiplier (0 to 3000) | `client.overworld_z_rotation_multiplier` | 3000 | 3000 |
| Sol offsets X, Y, Z (-120 to 120) | `client.overworld.sol_x_offset`, `_y_`, `_z_` | 0 | 0 |
| Sol rotations X, Y, Z (0 to 360) | `client.overworld.sol_x_rotation`, `_y_`, `_z_` | 0 | 0 |

### Clouds {#clouds-2}

| Setting | Range | Default | Nytheria |
|---|---|---|---|
| Enabled | on or off | on | default (on) |
| Cloud distance | 100 to 350 % of render distance | 200 % | default |
| Coverage | 0 to 100 % | 50 % | default |
| Cloud size | 50 to 200 % | 100 % | default |
| Thickness | 0 to 96 blocks | 40 | default |
| Height offset | -128 to 256 blocks | 0 | default |
| Opacity | 10 to 200 % | 100 % | default |
| Drift speed | 0 to 1000 % of vanilla | 100 % | default |
| Brightness | 50 to 150 % | 100 % | default |
| Sunset glow | 0 to 150 % | 100 % | default |

The keys are `client.clouds.enabled`, `distance`, `coverage`, `cloud_size`, `thickness`, `height_offset`, `opacity`, `drift_speed`, `brightness` and `sunset_glow`, in the section "Clouds Config".

## Shaders and other mods {#shaders-and-other-mods}

1. Switch a shader pack on with Toggle Shaders on the [[K]] wheel. Stellar View stops drawing the sky, and the shader pack draws sun, moon and stars as its author meant it.
2. Switch shaders off again (a tap of [[K]] repeats Toggle Shaders). The Stellar View sky comes back on the next frame. You do not need to restart or reload resources.
3. If you want the old behaviour, turn off **Disable With Shaders**. Stellar View then draws its sky under the shader, which is what the original did. Turn on **Static Sky** too, which is meant for that case.

The hand-over was checked by the mod's author on Iris 1.8.14 with Complementary Unbound r5.9.3 (with and without Euphoria Patches 1.10.5) and BSL 10.1.1. The pack now ships r5.10.1 with Euphoria Patches 1.11.6. Derivative was not on that list. Iris itself is optional: without it, nothing changes. More about shader packs is on [Performance & Shaders](wiki:performance-and-shaders#shaders).

| Mod | How it fits |
|---|---|
| [Iris Shaders](wiki:mods/iris-shaders) | Hands the sky to the active shader pack, and hands back the clouds |
| [Sodium](wiki:mods/sodium) and [Sodium Extra](wiki:mods/sodium-extra) | Stellar View's clouds replace Sodium's, and the cloud height from Sodium Extra is respected |
| [Mod Menu](wiki:mods/mod-menu) | The Configure button for the settings screen |
| [The Aether](wiki:mods/the-aether), [The Twilight Forest](wiki:mods/the-twilight-forest) | Their skies are replaced by default |
| Better Clouds (not in the pack) | If you add it, it takes over the clouds |

## Performance {#performance}

Stellar View does most of its work while the sky is visible, and skips layers that are fully transparent or off screen, so daytime costs less than night. If you need frames:

1. Open the Clouds page and lower **Cloud distance** first. The mod's own text says the cost grows with the square of this value.
2. Raise **Cloud size**. Small clouds cost more.
3. Switch **Enabled** off to get vanilla (or Sodium) clouds back.
4. In General, **Dust clouds** and **Space region render distance** also set how much of the sky is drawn.

The mod says no more about frame times than the allocation numbers above, so test the changes on your own PC. The general advice is on [Performance & Shaders](wiki:performance-and-shaders).

## Credits {#credits}

- **Povstalec** (in-game name Woldericz_Junior), who made the original [Stellar View](https://github.com/Povstalec/StellarView). Stellar View Remastered is built on this work. If you like the sky, please look at the original project too.
- **Noobly Walker, tehgreatdoge, Erdragh and tristankechlo**, upstream contributors named in the jar.
- **Navrelis**, who made Remastered. Source: [navrelis/StellarViewRemastered](https://github.com/navrelis/StellarViewRemastered).
- **Qendolin**, whose Better Clouds inspired the cloud look.
- Licence: MIT, with the copyright notices of both authors inside the jar. The documentation for resource pack authors is kept for the original mod at [moddedmc.wiki](https://moddedmc.wiki/cs/project/stellarview/docs).

See also [Credits](wiki:credits).

## FAQ {#faq}

### I see two skies at once with a shader pack. {#i-see-two-skies-at-once-with-a-shader-pack}

Check that **Disable With Shaders** is on (General page). It is the default. If it is on and you still see two skies, switch shaders off and on again with the [[K]] wheel.

### Where is the Moon during the day? {#where-is-the-moon-during-the-day}

It is not there, on purpose. The Vanilla Moon Cycle keeps the Moon opposite the Sun. Turn that option off in the Overworld page for the realistic orbit, where the Moon can also show in the daytime sky.

### How do I get more shooting stars? {#how-do-i-get-more-shooting-stars}

Raise **Shooting star chance** and **Meteor shower chance** on the Overworld page. Setting both to 100 gives the frequency of the original mod, which was a meteor shower every day and a shooting star in every 1000 ticks.

### The clouds look too thick or too bright. {#the-clouds-look-too-thick-or-too-bright}

Open the Clouds page. **Coverage**, **Opacity** and **Brightness** change the look. **Reset to Defaults** is on the same page.

### Can I get the vanilla clouds back? {#can-i-get-the-vanilla-clouds-back}

Yes. Switch **Enabled** off on the Clouds page. Vanilla clouds, or Sodium's if Sodium draws them, return.

### Do I need it on a server? {#do-i-need-it-on-a-server}

No. It is purely visual and does not change anything on the server.

### Can I install the original Stellar View as well? {#can-i-install-the-original-stellar-view-as-well}

No. It has the same mod id and config file. Use one of the two.

### Why is the sky different in the End? {#why-is-the-sky-different-in-the-end}

The End has its own sky data and its stars are always visible. See [The End](wiki:dimension-the-end).
