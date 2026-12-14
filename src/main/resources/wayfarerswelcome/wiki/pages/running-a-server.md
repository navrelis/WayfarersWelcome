---
title: Get a Server
slug: running-a-server
section: Server
summary: Step by step: rent a Nytheria server with code OBCR or run your own, pick the RAM, open the ports, install the server pack, set the whitelist and ranks, back up and update.
---
A server keeps your world online while you and your friends come and go. The easy way is a rented server with BisectHosting. If you have a machine of your own, the second half of this page walks you through running the server pack yourself. Everything else about playing together is on [Play with Friends](wiki:multiplayer).

[BisectHosting: 25% off your first month with code OBCR](https://www.bisecthosting.com/OBCR?r=NytheriaWebsite)

Code **OBCR** gives you 25% off your first month of a new BisectHosting server. [Get a server](https://www.bisecthosting.com/OBCR?r=NytheriaWebsite) (affiliate link).

## What you need before you start {#what-you-need-before-you-start}

| Item | Value |
|---|---|
| Minecraft | 1.21.1 |
| Mod loader | Fabric Loader 0.19.5 (the start script downloads the server launcher for you) |
| Java | 21 |
| Memory | 10 GB for the server is the default. 8 GB is the lowest value the pack supports. The machine needs about 25 % more than you give the server |
| Ports | **25565 TCP** for the game and **24454 UDP** for voice chat |
| Server pack | The separate download that matches your pack version: 310 mods, about 852 MB (852,398,347 bytes) |
| Players | The same pack version in the CurseForge app. Install it as usual and the client mods come with it |

:::note Server and clients must match
A mismatch is the most common reason a player cannot join. Nytheria Quests, Ember's Questing and Wayfarer's Compat must be on the server and on every client, with the same versions. Player Difficulty is required on every client too. When the pack updates, update the server the same day.
:::

## Pick your RAM {#pick-your-ram}

Choose the value from the memory the machine or panel really has. The server pack's own table:

| Machine or panel memory | RAM setting |
|---|---|
| 10 to 11 GB | 8G |
| 12 to 14 GB | 10G (the default) |
| 16 GB or more | 12G |

More than 12G is possible, and the start script switches its memory tuning on its own. The rule is always the same: the machine needs about 25 % more memory than the RAM value. On a hosting panel the panel's memory limit must be above RAM plus 25 %, otherwise the server is killed while it starts. For a bigger group, rent a bigger plan and set RAM higher.

## Option A: a BisectHosting server {#option-a-a-bisecthosting-server}

1. **Order the server.** Use the [BisectHosting link](https://www.bisecthosting.com/OBCR?r=NytheriaWebsite) and enter code **OBCR** at checkout for 25% off the first month. Pick a plan with at least 12 GB of memory, so the 10G setting fits.
2. **Open the game panel** and stop the server if it is running.
3. **Put the Nytheria server pack on it.** BisectHosting says some plans offer one-click modpack installs in the panel, and any plan can take a pack you upload yourself. For an upload, extract the server pack so that the `mods`, `config` and `defaultconfigs` folders end up in the server's root folder, upload everything to a fresh server (SFTP or the panel's Files tab), or upload the zip and unarchive it there. Start from an empty server, not on top of an old world or another pack.
4. **Set Java and memory in the panel.** Choose Java 21 and put the memory in the panel's own memory field.
5. **Set the server jar.** A hosting panel starts the jar itself and ignores `start.bat`, `start.sh` and `variables.txt`. Use `fabric-server-launch.jar`, which is included in the pack. If the panel needs a download address, use `https://meta.fabricmc.net/v2/versions/loader/1.21.1/0.19.5/1.1.2/server/jar`.
6. **Leave the memory flags out of the startup line.** Do not put `-Xms` or `-Xmx` in the flags field, because the panel sets them. If the panel has a field for Java flags, use the line in [the panel flags below](wiki:running-a-server#panel-flags).
7. **Accept the EULA** in the panel, then start the server and wait for the console to say it is ready. The first start takes a few minutes.
8. **Give yourself owner** (see [Make yourself owner](wiki:running-a-server#make-yourself-owner)) and **share the address** with your friends.

Ports: a BisectHosting panel normally gives you the game port. Voice chat needs a UDP port next to it. If your friends cannot hear each other, ask BisectHosting support to open UDP 24454 for the server. Menus in the panel can change, so look for the same step if a button has a different name.

## Option B: run it yourself {#option-b-run-it-yourself}

### Step 1: install Java 21 {#step-1-install-java-21}

Install Java 21 (Adoptium Temurin works well). The start script checks the version and stops with a message if it is not Java 21. If Java 21 is not your system default, set `JAVA` in `variables.txt` to the full path of its `java` program.

### Step 2: unpack the server pack {#step-2-unpack-the-server-pack}

Unzip the server pack into an empty folder. It holds `mods`, `config`, `defaultconfigs`, `global_packs`, `datapacks`, `villagerpacks`, `moonlight-global-datapacks`, `scripts`, the start scripts, `variables.txt`, `server.properties` and a README. It has fewer jars than the client pack, because it leaves out everything that only draws things on a screen. While CurseForge reviews two of the mods, the server pack is on the [Direct Download](wiki:download) page.

### Step 3: set variables.txt {#step-3-set-variables-txt}

Open `variables.txt` in a text editor. These are the lines that matter:

| Key | Default | What it does |
|---|---|---|
| `RAM` | `10G` | Heap size in whole gigabytes, for example 8G, 10G or 12G. The script builds `-Xms` and `-Xmx` and the tuning flags from it |
| `JAVA` | `java` | The Java program. Change it to a full path if needed |
| `RESTART` | `true` | Restart the server by itself 10 seconds after a crash or stop. Press Ctrl+C in that window to cancel |

Below 6G the script refuses to start, and between 6G and 8G it warns you. Leave the three version lines and `JAVA_ARGS` alone unless you know what you are doing.

### Step 4: open the ports {#step-4-open-the-ports}

| Port | Protocol | Used for |
|---|---|---|
| 25565 | TCP | The game |
| 24454 | UDP | Voice chat (Simple Voice Chat) |

Open or forward both on your router and on your firewall. They are separate: the voice port is UDP, not TCP.

### Step 5: first start {#step-5-first-start}

| System | How to start |
|---|---|
| Windows | Double click `start.bat` |
| Linux or macOS | Run `bash start.sh` |

On the first start the script downloads the Fabric server launcher and asks you to accept Mojang's EULA (type `I agree`). Then Minecraft fetches its own server files and generates the world. The first start is slower than later ones, because [Wayfarer's Compat](wiki:mods/wayfarer-s-compat) remaps its NeoForge jars once and the pack has several hundred mods. Wait for the console to say it is ready.

### Step 6: make yourself owner {#make-yourself-owner}

Nobody has a rank on a new server. Type these into the **server console**, without a slash:

```text
ftbranks add <your name> owner
op <your name>
save-all
```

Ranks are saved to disk only when the world saves, so always run `save-all` after you give or take a rank. A crash before that loses it, and so does `ftbranks reload`.

### Step 7: pregenerate the land (optional) {#step-7-pregenerate-the-land-optional}

Generating land ahead of time makes exploring much smoother. Nytheria includes [Fabric Chunk Pregenerator](wiki:mods/fabric-chunk-pregenerator). In the console, `/pregen start 200` generates a radius of 200 chunks (about 3,200 blocks) around spawn. It needs operator level 2.

### Step 8: share the address {#step-8-share-the-address}

Tell your friends the address. They install the same pack in the CurseForge app and join from the multiplayer screen.

## Settings you will want to change {#settings-you-will-want-to-change}

The template's `server.properties` ships these values. They are the server pack's, not part of the client pack, so change them to suit your group:

| Setting | Value | Note |
|---|---|---|
| `difficulty` | normal |  |
| `pvp` | true | Player-versus-player is allowed |
| `max-players` | 10 | Raise it for a bigger group |
| `spawn-protection` | 0 |  |
| `view-distance` / `simulation-distance` | 10 / 10 | Lower both if the server lags |
| `online-mode` | true | Keep it on, so only real accounts join |
| `white-list` | false | Off, anybody with the address can join |
| `allow-flight` | true | Needed by many of the pack's flying items |
| `op-permission-level` | 4 |  |
| `server-port` | 25565 |  |
| `motd` | Nytheria \| Fabric 1.21.1 Adventure |  |

### Whitelist {#whitelist}

A public address invites strangers. To lock the server to your friends:

1. In the console, run `whitelist add <name>` for each friend.
2. Run `whitelist on`, or set `white-list=true` in `server.properties` and restart. Setting `enforce-whitelist=true` also removes players who are not on the list when it changes.
3. `whitelist remove <name>` and `whitelist list` manage the list. The file is `whitelist.json`.

### Operators {#operators}

`op <name>` makes a player an operator. Operator level 4 is the top. For day-to-day help, ranks are the safer tool: they give a moderator bans and teleports without the right to stop the server. See the table below.

## Ranks {#ranks}

Ranks exist only on a dedicated server. The pack has ten Nytheria ranks, all stored in the file `config/ftbranks-pack.snbt`. [FTB Ranks (Fabric)](wiki:mods/ftb-ranks-fabric) reads the highest-power rank. Ranks do not inherit from each other, so every staff rank lists everything it needs. A rank without a condition applies only after `ftbranks add <player> <rank>`. The rank `member` is automatic for every player. Use the lower-case name in commands.

| Rank | Power | Kind | What it gives |
|---|---:|---|---|
| owner | 1000 | Staff | Everything, including `op`, `deop`, `stop` and the Ranks commands |
| admin | 500 | Staff | All commands except a blocked list (ranks, op, deop, stop and similar); whitelist, teleport, `near` up to 100,000 blocks, claim admin tools |
| moderator | 200 | Staff | Bans and pardons, teleport, `invsee`, `tp_offline`, the whitelist command, `near` up to 1,000 blocks, claim moderator mode |
| helper | 100 | Staff | Mute, unmute, kick, `near` up to 200 blocks, teleport to players |
| creator | 50 | Prefix | Coloured prefix only (purple) |
| builder | 40 | Prefix | Prefix only (aqua) |
| supporter | 30 | Prefix | Prefix only (pink) |
| vip | 20 | Prefix | Prefix only (gold) |
| veteran | 10 | Prefix | Prefix only (dark aqua) |
| member | 1 | Automatic | Prefix only (grey) |

Useful commands: `ftbranks add <name> <rank>`, `ftbranks remove <name> <rank>` and `ftbranks list_all_ranks`. After you edit `config/ftbranks-pack.snbt`, run `save-all` first, then `ftbranks reload`, and look at the log for errors. A world that already exists needs one step to get the ranks: stop the server, delete `world/serverconfig/ftbranks/ranks.snbt` (keep `players.snbt`) and start again. New worlds need nothing.

In chat a message reads `[Admin] Steve: hello`. The format comes from the data pack `nytheria_chat_format` in `global_packs/required_data`. Do not rename or delete it. Singleplayer worlds and worlds opened with e4mc never show ranks.

None of the player ranks changes homes, claims, teleports or cooldowns.

## Voice chat and claims {#voice-chat-and-claims}

Open UDP port 24454 for voice chat. The server config for Simple Voice Chat sets a range of 48 blocks and a whisper range of 24 blocks, with groups on and recording allowed. `force_voice_chat` is off, so players without the mod are not kicked.

Open Parties and Claims reads its admin rights through FTB Ranks. Only owner, admin and moderator get claim nodes: owner and admin hold the admin nodes, and moderators have claim moderator mode. Staff with these nodes can use `/oclaims admin-mode`, `moderator-mode`, `impersonate` and `teleport`, and `/oparties admin-mode` and `impersonate`. See [Claims & Parties](wiki:multiplayer#claims-and-parties).

## Nytheria Shield on a server {#nytheria-shield-on-a-server}

**Nytheria Shield** is an optional extra for server owners. Its client part is already in the pack, so your players carry it. The server part is a separate jar that is not public and is not in the server pack. It lets a server ask each player's game which mods and packs it runs, and refuse a player whose answer does not match the rules the owner set. It works on dedicated servers only. If you want it, ask the author, and read the player's side on the [mod page](wiki:mod-nytheria-shield). A server that does not run it is never asked, and players see nothing.

## Keep these mods off the server {#keep-these-mods-off-the-server}

The server pack leaves out the mods that only draw things or only change the player's screen, and some of them break a server if they are present. If you build your own server from the client pack, do not copy these to the server:

| Group | Mods |
|---|---|
| Rendering and shaders | Sodium, Sodium Extra, Reese's Sodium Options, Iris, Euphoria Patcher, ImmediatelyFast, Entity Culling, More Culling, BadOptimizations, Ixeris, Particle Core, Dynamic FPS |
| Look and animation | Entity Model Features, Entity Texture Features, Entity Sound Features, NotEnoughAnimations, Continuity, Camera Overhaul, Falling Leaves, Particular, Visuality, Wakes, Dynamic Lighting, Presence Footsteps, Ambient Sounds |
| Menus and HUD | Mod Menu, FancyMenu, Drippy Loading Screen, Keybind Overrides, Controlling, Mouse Tweaks, Searchables, BetterF3, Overflowing Bars, Immersive Armor HUD, Pick Up Notifier, Chat Heads, FancyToasts |
| Sharing and tools | e4mc, Server Browser, Memory Settings, Crash Assistant, Nytheria Shield (client part), No Report Button |
| Own mods and fixes | Stellar View Remastered, Glintsmith, Nytheria Xaero Icon Fix |
| Do not use on a server | **Configured** (it stops players from joining), **Stellar View Remastered** and **Mod Menu** (Stellar View needs Mod Menu, which is client-only, and the server then refuses to start) |

The server pack build leaves out 85 jars of the client pack in total, and its own self-check confirms that every jar it keeps is the same file as the client's. The jars the server **must** have are the ones every client has too: Nytheria Quests, Ember's Questing, Wayfarer's Compat, Player Difficulty, Open Parties and Claims, Simple Voice Chat and the content mods. If you are unsure about a mod, use the pack's server build and do not add jars by hand.

## Panel flags {#panel-flags}

Only for hosting panels that have a field for Java flags, with no memory flags in it (standard 8G to 12G profile):

```text
-XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=200 -XX:+UnlockExperimentalVMOptions -XX:+DisableExplicitGC -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40 -XX:G1HeapRegionSize=8M -XX:G1ReservePercent=20 -XX:G1HeapWastePercent=5 -XX:G1MixedGCCountTarget=4 -XX:InitiatingHeapOccupancyPercent=15 -XX:G1MixedGCLiveThresholdPercent=90 -XX:G1RSetUpdatingPauseTimePercent=5 -XX:SurvivorRatio=32 -XX:+PerfDisableSharedMem -XX:MaxTenuringThreshold=1 -XX:+UseStringDeduplication -XX:ReservedCodeCacheSize=400M
```

`-XX:+AlwaysPreTouch` is left out on purpose. On a panel the memory limit is often close to the heap size, and pre-touching the whole heap at start is a common reason for a server being killed before it finishes booting. Above 12G, swap the sizing flags (`G1NewSizePercent`, `G1MaxNewSizePercent`, `G1HeapRegionSize`, `G1ReservePercent` and `InitiatingHeapOccupancyPercent`) for `-XX:G1NewSizePercent=40 -XX:G1MaxNewSizePercent=50 -XX:G1HeapRegionSize=16M -XX:G1ReservePercent=15 -XX:InitiatingHeapOccupancyPercent=20`.

## Backups {#backups}

The server pack has no backup mod, so you make backups yourself or with your host's backup tool.

1. Run `save-all` in the console, so everything is on disk.
2. Stop the server, or use the panel's backup button while it is running.
3. Copy the `world` folder to somewhere safe. Also copy `server.properties`, `ops.json`, `whitelist.json` and the rank files in `config/`.
4. Keep a few older copies. Back up before every update and before you try anything risky.

To restore, stop the server, put the copy of `world` back and start again.

## Keeping the server up to date {#keeping-the-server-up-to-date}

When the client pack updates, the server has to follow, because a mismatch stops players from joining. Compare the mod list of the server with the client's before you announce an update.

1. Back up `world/` (see above).
2. Stop the server.
3. Replace `mods/`, `config/`, `defaultconfigs/` and `global_packs/` with the ones from the new server pack. Updating replaces `config/`, so keep a copy of your own edits, for example in `ftbranks-pack.snbt`.
4. Keep `world/`, `server.properties`, `ops.json`, `whitelist.json` and `eula.txt`.
5. Start the server and check the console for errors before you invite people.

## Commands for server owners {#commands-for-server-owners}

| Command | Level | Use |
|---|---|---|
| `ftbranks add <player> <rank>` | owner / console | Give a rank |
| `/setwarp`, `/delwarp` | 2 | Create and remove server warps for `/warp` |
| `/teamclaims ftbsync status|resync` | 2 | Check and force the party sync |
| `/gravestones restore`, `rob` | 2 | Restore or inspect graves |
| `/lootr verify` | 2 | Check loot tables |
| `/hungerdial get|set|reload` | 2 | Change the hunger multiplier |
| `/scaling admin ...` | 2 | Player Difficulty admin tools. See [Player Difficulty](wiki:mod-player-difficulty) |
| `/pregen start <radius>` | 2 | Generate land ahead of time |
| `/waystones ...` | 2 | Waystone admin tools |
| `/nytheriaquests ...` (alias `/nq`) | 2 | Check and change the state of the quest book and the story |

Staff ranks hand out many of these through rank nodes. Full lists are on [Commands](wiki:commands).

## Teleports and limits players get {#teleports-and-limits-players-get}

These values come from FTB Essentials and apply in singleplayer as well as on a server. Every command has a 3-second warm-up. Ranks do not change them.

| Command | Cooldown | Limit |
|---|---:|---|
| `/home`, `/sethome`, `/delhome`, `/listhomes` | 10 s | 3 homes |
| `/back` | 30 s | Remembers 10 positions, also after any teleport |
| `/spawn`, `/playerspawn` | 10 s each | World spawn; your own respawn point |
| `/rtp` | 600 s | 500 to 17,500 blocks from spawn, not in the End |
| `/tpa`, `/tpahere`, `/tpaccept`, `/tpdeny` | 10 s | Requests between players |
| `/warp`, `/listwarps` | 10 s | Warps exist only after an admin runs `/setwarp` |

The ender chest command is off. Commands such as `/heal`, `/fly`, `/god`, `/hat` and `/open` need operator level 2.

## Common problems {#common-problems}

- **Players cannot join.** Compare the mod versions. The server and every client must match, and Nytheria Quests, Ember's Questing and Wayfarer's Compat must be on both sides. A client without Player Difficulty is refused too.
- **Nobody hears anyone.** Open UDP 24454 and check that the voice mod is on the client.
- **The server is killed while it starts.** The machine or panel has too little memory for the RAM value. Lower `RAM`, or raise the limit to RAM plus 25 %.
- **"Needs Java 21".** Set `JAVA` in `variables.txt` to a Java 21 installation.
- **The launcher file is broken.** Delete `fabric-server-launch.jar` and start again, and it downloads anew.
- **Vanilla chat format.** Ranks and their chat format exist only on a server built from the server pack. Singleplayer and LAN worlds use vanilla chat.
- **Slow first start.** The first start remaps the NeoForge jars and can take a minute longer.

More help is on [Troubleshooting](wiki:troubleshooting). The Nytheria Discord is at [Discord](https://discord.gg/kSp9d7YS2a).

## See also {#see-also}

- [Play with Friends](wiki:multiplayer) - the hub for parties, loot and voice chat
- [Claims & Parties](wiki:multiplayer#claims-and-parties) - limits and admin rights
- [Installation](wiki:installation) - the client side, memory and Java
- [Commands](wiki:commands) - player and operator commands
- [Troubleshooting](wiki:troubleshooting) - startup and connection problems
