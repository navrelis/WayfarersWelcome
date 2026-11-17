---
title: Nytheria Shield
slug: mod-nytheria-shield
section: Mods
summary: The small client part of Nytheria Shield, the server-checked mod verification for Fabric 1.21.1. What it does in your game, exactly what it tells a server that asks, and what it never does.
---
**Nytheria Shield** is a mod-verification and anti-cheat system for servers. The jar in your Nytheria `mods` folder is its **client part**. It is small, it has no screens, no keys and no settings, and it only ever speaks when a server that runs Nytheria Shield asks it a question.

This page covers the client part and what you, as a player, see. The server part is private and is not described here.

## At a glance {#at-a-glance}

|  |  |
|---|---|
| Part in the pack | `nytheria-shield-client`, the client jar |
| Version | 2.0.2 |
| Needs | Minecraft 1.21.1, Fabric Loader 0.16.10 or newer, Fabric API, Java 21 |
| Side | Client. The server part is a separate jar that the server's owner gets from the author |
| Authors | Navrelis and DerZocker42. The licence file in the jar names DerZocker42 as copyright holder |
| Licence | All rights reserved. The client jar may be downloaded unmodified from the official CurseForge project and used to play |

## Why Nytheria has it {#why-nytheria-has-it}

A modded server is only fun when everyone plays by the same rules. A server owner needs a way to know which mods a player runs, so that a hacked client or a mod that gives an unfair edge does not spoil the game for everyone else. Nytheria Shield gives a server that way. The client part is what lets your game answer. It is part of the pack, so you do not have to do anything. Whether a particular server runs Nytheria Shield is up to that server's owner.

## What it does in your game {#what-it-does-in-your-game}

**Almost nothing.** Here is the whole story from your side.

1. **In singleplayer and on servers that do not run Nytheria Shield:** nothing. The client only answers a question that carries this mod's own channel name. A server without Nytheria Shield never asks, so the client sends nothing, checks nothing and logs nothing. In singleplayer the built-in server never asks either.
2. **When you join a server that runs Nytheria Shield:** while you are still on the loading screen, before you spawn, the server asks your game for a short answer. Your game builds it and sends it back. You do not see this happen.
3. **If the answer is accepted,** the join goes on as usual and you spawn.
4. **If it is refused,** you are disconnected during login and never spawn. You see a message. The text of that message is written by the server's owner, so it is the owner's place to explain it.
5. **While you play,** the server may ask again at random times, and your game answers again. After every resource reload your game also tells the server that your packs changed, which can lead to a check sooner.

There is nothing to click and no lag you will notice.

## What it tells a server {#what-it-tells-a-server}

Whichever server asks, this is exactly what it learns, and nothing else.

**At login:**

- The id and version of every mod that Fabric Loader knows, including nested mods, `minecraft` and `java`.
- For each mod jar, each unloaded jar in `mods/`, each `-javaagent` jar, each resource pack from your `resourcepacks` folder and your active Iris shader pack: what kind it is, which mod or pack owns it, the **bare file or folder name**, its SHA-256 hash and its exact size in bytes.
- A short identifier of the build key of your client jar, a random challenge that the server just sent (echoed back), and a signature that proves the answer came from a genuine Nytheria Shield client of the right build.

**During a check while you are connected:** the challenge, the build key identifier, one combined hash over your mod jars, your current resource and shader packs in the same form, and a new signature. After each resource reload, a short note that your packs changed.

**What it never sends:** file paths (only file or folder names), account data, chat, coordinates, screenshots or anything from outside the lists above.

:::warning Only join servers you trust
The answer goes to **whichever server asks**. A server owner you do not trust can read your mod list and file hashes. That is true of any mod-check system. Join servers you would trust with that.
:::

## Keys, commands, screens and settings {#keys-commands-screens-and-settings}

None. The client jar has no key binding, no command, no screen and no config file.

## For server owners {#for-server-owners}

The server jar holds the rules, the config files, the extra checks and the Discord notifications. It is **not public**, because it contains the build key. If you run a Nytheria server or a server of your own and want it, ask the author. Nytheria Shield is only for dedicated servers: the server part refuses to activate in singleplayer or on a LAN world.

Players need the matching client release. See "Compatibility" below.

## Compatibility {#compatibility}

- **Same release on both sides.** Every release has its own build key. A client from another build is refused as an unknown client build, even when the version number looks the same. Version 2.0.2 uses a new key, so a 2.0.0 or 2.0.1 client is refused by a 2.0.2 server, and a 2.0.2 client does not work against an older server. This is why the pack and the server are updated together.
- **Other mods.** The client jar declares no mixins, so it does not change how the game plays. It only reads what Fabric Loader and your game folder already know, and it needs Fabric API.
- **Changing your mods.** If you add, remove or change mods or packs, the next check will see it. If a Shield server refuses you after you changed something, put the pack back as it was shipped, or ask the server's staff.

## What it builds on and credits {#what-it-builds-on-and-credits}

- **Navrelis** and **DerZocker42** are the authors of Nytheria Shield. The licence file in the jar names DerZocker42 as copyright holder.
- **Navrelis** made major changes and the full overhaul for 2.0.0.
- The licence notice inside the jar forbids decompiling, modifying, repackaging, extracting its key or bypassing its checks. Please respect that.

## FAQ {#faq}

**Is it spyware?** No. It sends the list above, only to a server that asks over this mod's own channel, and only that. You can read the full list on this page.

**Will it ban me?** The client part cannot ban or kick anyone by itself. It only answers. What a server does with the answer is up to that server's owner.

**Does it slow my game?** No. It answers a few short questions and is idle otherwise.

**Why was I refused when I joined?** The message comes from the server's owner and is the best place to start. The usual reasons are an out of date client jar, or mods or packs that the server does not allow. Re-install the pack as it was shipped and ask the server's staff.

**Does it work on other servers I play on?** It answers any server that asks over its channel. Servers that do not run Nytheria Shield never ask.

**Do I need to do anything when the pack updates?** No. The client jar updates with the pack.

## See also {#see-also}

- [Made for Nytheria](wiki:made-for-nytheria)
- [Play with Friends](wiki:multiplayer)
- [Running a Server](wiki:running-a-server)
- [Troubleshooting](wiki:troubleshooting)
