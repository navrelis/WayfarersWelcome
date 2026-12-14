---
title: Installation
slug: installation
section: Server
summary: Install Nytheria with the CurseForge app, check Java 21, set 10 GB of memory (8 GB is the minimum), use the K wheel for shaders, add the optional Java arguments and update safely.
---
Nytheria is a Minecraft 1.21.1 modpack for Fabric with about 400 mods, and the CurseForge app installs all of it for you, including Java 21. This page is for anyone who has not played the pack yet: it covers the requirements, the install, the memory setting, the first start and updates. A server for your friends is on [Get a Server](wiki:running-a-server).

**The short version:** install the pack with the CurseForge app, set the memory slider to **10,240 MB** (8,192 MB is the lowest the pack supports), start the game and use the [[K]] wheel to switch shaders on or off.

## Before you start {#before-you-start}

You need Minecraft Java Edition and the CurseForge app. The versions below are installed by the pack, so you do not install any of them yourself.

| Item | Value | Do you install it? |
|---|---|---|
| Minecraft | Java Edition 1.21.1 | The pack profile sets it |
| Mod loader | Fabric Loader 0.19.5 | The pack profile sets it |
| Fabric API | 0.116.17+1.21.1 | Part of the pack |
| Java | 21 | The CurseForge app installs it |
| Memory for the game | 10 GB (10,240 MB) recommended, 8 GB (8,192 MB) minimum | You set it in the app |
| Mods | About 400, part of the pack | You install nothing by hand |

The pack asks for a lot of memory because it loads several hundred mods and a large world generator. The pack's own measurements say that the memory in use during play is 6 to 7 GB, and a resource reload late in a long session needs about 9 to 10 GB. Below 8 GB the pack is not supported. Your PC needs more RAM than you give the game: a PC with 16 GB of RAM is the practical starting point for the 10 GB setting.

## Install with the CurseForge app {#install-with-the-curseforge-app}

Install the pack from the CurseForge app, which downloads the mods, the configuration and Java in one go.

1. Install the CurseForge app and open it.
2. Choose **Minecraft** as the game.
3. Open **Browse Modpacks**, search for **Nytheria** and click **Install**. The project page is also linked here: [Nytheria on CurseForge](https://www.curseforge.com/minecraft/modpacks/nytheria). While CurseForge reviews two of the mods, the newest version (v1.0.2) is on the [Direct Download](wiki:download) page.
4. Wait until the download is done. The app installs Java 21 as part of this.
5. Before the first start, set the memory (next section) and check that the profile uses the app's Java 21.
6. Click **Play** and log in to your Minecraft account in the launcher if asked.

:::note Menu names can differ
The names of the buttons come from the CurseForge app and can change between app versions. If a button is called something else on your screen, look for the same step.
:::

The instance lives in the app's folder for Minecraft instances, in a folder named after the pack profile. To open it, use the profile's menu in the app.

## Set the memory {#set-the-memory}

Set the memory to 10 GB (10,240 MB) before you play, because the CurseForge app starts the game with its own default and does not read the pack's memory file.

1. In the app, open the profile options of the Nytheria profile.
2. Move the memory slider to 10,240 MB.
3. Save the options.

If your PC cannot give the game 10 GB, give it at least 8,192 MB. That is the lowest value the pack supports.

Two helpers watch the value for you:

- [Memory Settings](wiki:mods/memory-settings) shows a warning when the game has less than 4,096 MB or more than 12,288 MB, and when your value is more than 30 percent away from its own recommendation table.
- [TickMender](wiki:mods/tickmender) shows a hint on the title screen with the recommended Java arguments. It adds "This modpack runs best with 10 GB of memory" only when the game has less than 10,000 MB and the PC has at least 16,000 MB of RAM.

Do not give the game all of your RAM. Windows and your other programs need memory too.

## Optional Java arguments {#optional-tuned-java-arguments}

The pack ships a tuned line of Java arguments for garbage collection. They are optional: the pack starts without them. They are meant to reduce long pauses while the game runs. This is the same line that the TickMender hint on the title screen offers with its Copy button.

The CurseForge app does not read the pack's `user_jvm_args.txt`, so you add the line yourself. Open the profile options (the three dots next to Play) and paste it into the field for additional arguments. Keep using the memory slider for the memory, and do not add `-Xmx` or `-Xms` to the line.

```text
-XX:+IgnoreUnrecognizedVMOptions -XX:+UseG1GC -XX:+UnlockExperimentalVMOptions -XX:+AlwaysPreTouch -XX:+DisableExplicitGC -XX:+PerfDisableSharedMem -XX:MaxGCPauseMillis=40 -XX:G1HeapRegionSize=16M -XX:G1NewSizePercent=23 -XX:G1ReservePercent=20 -XX:SurvivorRatio=32 -XX:G1MixedGCCountTarget=3 -XX:G1HeapWastePercent=20 -XX:InitiatingHeapOccupancyPercent=15 -XX:MaxTenuringThreshold=1 -XX:+UseStringDeduplication
```

According to the pack's own measurements, this G1 line beats the ZGC and AppCDS alternatives. At 8 GB, a long flight still has one or two full garbage collections of 1.2 to 1.9 seconds, whatever arguments you use. That is why the pack recommends 10 GB.

:::tip Running at the 8 GB minimum
The line contains `-XX:+AlwaysPreTouch`, which makes Java claim the whole heap at start. On an 8 GB PC you can remove this one flag from the line.
:::

## The first start {#the-first-start}

The first start is slower than later ones. The pack loads several hundred mods, and [Wayfarer's Compat](wiki:mods/wayfarer-s-compat) remaps four NeoForge mods once, which adds up to about half a minute the first time.

On the first start you will see:

- A custom main menu from [FancyMenu](wiki:mods/fancymenu) and a loading screen from [Drippy Loading Screen](wiki:mods/drippy-loading-screen). The main menu has a button for reporting bugs that opens the Nytheria Discord, and one for BisectHosting if you need a server.
- Starting settings from [Keybind Overrides](wiki:mods/keybind-overrides), which merges the pack's default options into your options once and then leaves your own changes alone.
- A shader setup from [Iris Shaders](wiki:mods/iris-shaders). The pack preselects the Complementary Unbound plus Euphoria Patches preset. The [[K]] wheel turns shaders on or off and opens the screen to pick another shader pack. The combined preset is built by Euphoria Patcher every time the game starts. See [Performance & Shaders](wiki:performance-and-shaders#shaders).
- Coming from the v2.0.2 beta, start a fresh world: progress from the old quest book does not carry over.
- New worlds use the Normal difficulty and the BetterX world type, which the pack forces on the world-creation screen.

When the main menu is up, continue with [Getting Started](wiki:getting-started).

## Updating the pack {#updating-the-pack}

When a new version is out, the CurseForge app offers an update on the pack. Make a copy of your worlds before you press it.

1. Open the pack folder from the profile menu of the app.
2. Copy the world folders from `saves` somewhere safe.
3. Update the pack in the app.
4. Open your world once and look around before you play for hours.

The pack's files do not include your worlds, your `options.txt` or `user_jvm_args.txt`, so an update does not bring its own copies of them. Keybind Overrides applies pack defaults once and keeps what you changed.

:::warning Removing mods can damage worlds
Nytheria is tuned as one pack. If you add or remove mods yourself, expect problems that nobody can reproduce for you. A mod that adds blocks, creatures, biomes or structures leaves holes in an existing world when it is removed, so test such changes on a copy.
:::

## Playing with friends {#servers}

You can play with friends without a server: open your singleplayer world to the network with [e4mc](wiki:mods/e4mc), which needs no port forwarding. For a permanent world, rent a server or run your own. [Play with Friends](wiki:multiplayer) explains the options, and [Get a Server](wiki:running-a-server) takes you from the order to a running server. Everyone needs the same pack version, and the quest mod must be on the server and on every client.

## Common problems {#common-problems}

**The game crashes or freezes after some time.** Memory is the usual cause. Check the slider against the table above and read [Troubleshooting](wiki:troubleshooting).

**The frame rate is low.** Switch shaders off with the [[K]] wheel, lower the render distance and read [Performance & Shaders](wiki:performance-and-shaders).

**The pack does not install or start.** Restart the CurseForge app and install again. Back up `saves` before you delete a profile.

**A friend cannot join.** Everyone needs the same pack version, including Nytheria Quests and Wayfarer's Compat.

**A key does nothing or opens a wheel.** Several actions share one key through a wheel. See [Controls](wiki:controls).

If nothing helps, ask on [Discord](https://discord.gg/kSp9d7YS2a) and look at the [FAQ](wiki:faq).

## See also {#see-also}

- [Getting Started](wiki:getting-started) - the first steps after the main menu
- [Performance & Shaders](wiki:performance-and-shaders) - video settings and shader packs
- [Get a Server](wiki:running-a-server) - a server for you and your friends
- [Play with Friends](wiki:multiplayer) - parties, claims and voice chat
- [Troubleshooting](wiki:troubleshooting) - startup and crash problems
- [Controls](wiki:controls) - keys and wheels
