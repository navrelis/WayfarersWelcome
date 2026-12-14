---
title: Obscura's Panoramica
slug: mod-panoramica
section: Mods
summary: A client-side tool that takes the six-image cube panorama Minecraft uses on its title screen. How to capture, where the files go, how to turn them into a title-screen background, and its two settings.
---
Obscura's Panoramica takes the cubic panorama that Minecraft's own title screen spins around. Press one key in a world and you get six square images, named and ordered so a resource pack can use them straight away. It is a client-side mod by Navrelis, and it never touches a server.

:::note It is a tool for makers, not part of the play experience
In the current Nytheria development instance the Panoramica jar is not in the mods folder, so the key below is not in the pack unless you add the mod yourself. It is listed with the Nytheria mods because Navrelis made it. If you only want to play, you can skip this page.
:::

## What it is for {#what-it-is-for}

- A **custom title screen** for a resource pack or modpack, in place of the vanilla background.
- **Menu backgrounds and skyboxes** for servers, maps and adventure packs.
- **Showcases.** Capture a spawn, a build or a landscape as a cube panorama.
- **360 viewers.** The six faces are a standard cube map, so most 360 and skybox tools take them directly or after a quick conversion.

|  |  |
|---|---|
| Mod id | `obscuraspanoramica` |
| Release for 1.21.1 | 1.1.0 (Fabric, Forge and NeoForge builds; the settings file in the pack folder matches this release) |
| Author | Navrelis |
| Side | client only. It registers no network packets and works on any server |
| Config file | `config/obscuraspanoramica-client.properties` |
| Licence | All Rights Reserved |

## Take a panorama {#take-a-panorama}

1. Load into any world, in singleplayer or on a server.
2. Look toward the view you want in the middle of the panorama. That direction becomes the **front** image.
3. Press [[R]]. The key is listed as **Capture Panorama** under "Obscura's Panoramica" in Controls.
4. Wait a moment. Your camera turns through all six directions for a short warm-up so every direction has loaded. Then all six faces are captured at the same instant, and your view returns exactly where it was.
5. A message "Panorama saved to ..." appears with a link. Click it to open the folder.

The mod hides your hand, the HUD and the block outline while it captures, and it does not freeze a singleplayer world. It works in fullscreen and in a maximised window, because the game window is never resized.

:::warning R is already taken in Nytheria
Nytheria uses [[R]] for the quiver of Supplementaries, which you hold. If you add Panoramica, Keybind Overrides would make both fire together on R, because a key with a hold action never opens a wheel. You can rebind Capture Panorama to a free key in Controls instead. See [Controls](wiki:controls) and [Keybind Overrides](wiki:mod-keybind-overrides).
:::

## Where the images go {#where-the-images-go}

Each capture makes a new folder:

```
<game folder>/screenshots/panorama_<yyyy-MM-dd_HH.mm.ss>/
    panorama_0.png   front
    panorama_1.png   right
    panorama_2.png   back
    panorama_3.png   left
    panorama_4.png   up
    panorama_5.png   down
```

These names and this order are the ones the vanilla title screen expects. In the game folder of the Nytheria instance it is the usual `screenshots` folder.

## Use the images as a title-screen background {#use-the-images-as-a-title-screen-background}

1. Make a resource pack folder with a `pack.mcmeta` for your Minecraft version.
2. Copy the six files to `assets/minecraft/textures/gui/title/background/` inside the pack and keep the names `panorama_0.png` to `panorama_5.png`.
3. Enable the pack in the Resource Packs screen. The title screen now rotates around your capture.

## Settings {#settings}

The file `config/obscuraspanoramica-client.properties` is created the first time you capture. Edit it by hand. It is read once per game session, the first time you capture, so restart the game after a change.

| Key | Values | Default | Nytheria's file | What it does |
|---|---|---|---|---|
| `panoramaResolution` | `-1`, or 64 to 4096 | `-1` | `-1` | Edge length in pixels of each of the six square images. `-1` uses the larger side of your window's framebuffer. It is always limited to the largest image your graphics card can render |
| `screenshotDelay` | 1 to 100 | `5` | `5` | Warm-up ticks (20 ticks is one second) the camera spends facing each direction before the capture. Raise it if the images show missing chunks |

Both values in the Nytheria instance are the defaults. Old config files keep working.

## Good to know {#good-to-know}

- **Shaders and rendering mods are not tested.** The capture uses the game's normal rendering path, but results with shader packs or deep rendering mods may differ from what you see on screen.
- **Open screens block it.** Close menus first. Opening a menu, leaving the world, respawning, changing dimension or spectating another entity cancels a running capture and restores your view.
- **You must be in your own view.** The mod says "A panorama can only be captured from your own point of view" while you spectate someone.
- **Holding the key** captures exactly once. Presses during a capture are ignored.
- **Saving happens in the background**, so the game does not freeze while the PNGs are written.

## Credits and licence {#credits-and-licence}

Written by **Navrelis**. The mod is released under All Rights Reserved. It follows vanilla's own panorama routine for the camera and the file layout.

## FAQ {#faq}

**Where are my images?** In `screenshots/panorama_<date>/` in your game folder, and the chat message links to the folder.

**Why does my view turn by itself after I press the key?** That is the warm-up. The mod looks in every direction so chunks load, then it snaps your view back.

**What resolution do I get?** With `-1` it is the larger side of your window. Set a fixed value from 64 to 4096 for a bigger or smaller cube.

**Does it work in fullscreen?** Yes.

**The images show gray or missing chunks.** Raise `screenshotDelay`, for example to 15, and capture again after the area has loaded.

**Do other players need it?** No. It is client-only.

## See also {#see-also}

- [Keybind Overrides](wiki:mod-keybind-overrides): the wheel that appears when a key is shared
- [Controls](wiki:controls): rebinding keys
- [Atmosphere & Visuals](wiki:atmosphere-and-visuals): the other look-and-feel mods of the pack
