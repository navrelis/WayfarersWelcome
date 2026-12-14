---
title: Play with Friends
slug: multiplayer
section: Play together
summary: How you and your friends play Nytheria together: open a world or get a server, make a party, claim a base, talk in voice chat, and what each of you keeps.
---
Nytheria is made for you and your friends around one world. Your party shares the quest book, but each of you rolls your own loot and has your own difficulty. A bad night is never the end. This page shows how to start, how to share a base and what each of you keeps.

## Why it is better together {#why-it-is-better-together}

- **One story, shared.** Your party works through the quest book as a team. A quest one of you finishes is done for all, so a group of mixed play times keeps moving. See [The Quest Book](wiki:quest-book).
- **No loot races.** Chests give every player their own loot ([Lootr Remastered](wiki:mods/lootr-remastered)). Nobody has to wait at the dungeon chest. See [Per-Player Loot](wiki:lootr-and-loot).
- **A fair fight for everyone.** Each player has their own difficulty multiplier, so a veteran and a newcomer can stand in the same boss arena. See [Difficulty, Death & Graves](wiki:difficulty-scaling).
- **Bosses are made for groups.** Around 40 bosses and a dragon with 600 HP are far more fun with a team. See [Bosses](wiki:bosses).
- **A base that is yours.** Parties and claims protect what you build. See [Claims and parties](wiki:multiplayer#claims-and-parties).
- **Talk while you play.** Proximity voice chat is built in.
- **A recoverable bad night.** Deaths leave a grave with your items and XP, and Waystones let the group meet again. See [Difficulty, Death & Graves](wiki:difficulty-scaling).

## Three ways to start {#three-ways-to-start}

| Way | Good for | What you need |
|---|---|---|
| Open your world with e4mc | A session with friends while the host plays | The host's game and the same pack on every client |
| A rented server | A world that stays online, with no hardware of your own | A server from a host such as BisectHosting, see [Get a Server](wiki:running-a-server) |
| Your own server | A world that stays online on your own machine | A machine that runs the server, ports 25565 (TCP) and 24454 (UDP) |

Everyone needs the same pack version, and the quest mod must be on the server and on every client. You can also start alone and invite people later, because the pack plays the same in singleplayer.

:::tip A server for your group
If your group wants a world that stays online, a rented server is the easy way. Code **OBCR** gives you 25% off your first month of a new BisectHosting server. [Get a server](https://www.bisecthosting.com/OBCR?r=NytheriaWebsite) (affiliate link)
:::

## Who shares what {#who-shares-what}

| Shared by the team or party | Yours alone |
|---|---|
| Quest progress, in every chapter | Your difficulty multiplier |
| The party and its team claims | Your loot in every Lootr container |
| Location sharing on the map | Your activated Waystones |
| Voice chat groups | Your grave and your items |

## A first evening with friends {#a-first-evening-with-friends}

A simple order that avoids the usual trouble:

1. **Agree how you play.** A world opened with e4mc or a server. Everyone installs the same pack and mod versions.
2. **Make a party.** One of you runs `/ftbteams party create <name>` and invites the others. Open Parties and Claims mirrors the party, so it shows up in the claim menu too.
3. **Pick a base and claim it.** A party of two or more members can use team claims, which do not use up anyone's private 500 chunks.
4. **Test voice chat.** Hold [[V]] (push to talk) and test it with someone near you.
5. **Light the first fire together.** Open the journal with [[L]] and start the quest book as a team. See [Getting Started](wiki:getting-started#first-night).
6. **Agree about containers.** Tell newcomers that sneaking while breaking a Lootr container takes the loot away from the others.

## The mods behind it {#the-mods-behind-it}

- [e4mc](wiki:mods/e4mc): Lets players open a LAN world to friends over the internet without setting up port forwarding.
- [FTB Teams (Fabric)](wiki:mods/ftb-teams-fabric): Lets players form teams, which other FTB mods such as FTB Quests can share progress across.
- [Open Parties and Claims: Team Claims](wiki:mods/open-parties-and-claims-team-claims): Navrelis' fork of Open Parties and Claims with a Team Claims layer: party members share claims, and a party keeps its territory when someone leaves.
- [Simple Voice Chat](wiki:mods/simple-voice-chat): Adds proximity voice chat: nearby players hear you, and groups let you talk across the world.
- [Lootr Remastered](wiki:mods/lootr-remastered): Gives every player their own loot from structure chests, barrels, shulker boxes and chest minecarts, with built-in loot integration for structure mods.
- [Player Gravestones](wiki:mods/player-gravestones): When you die, your items and experience are stored in a grave at your death spot, which you can open to get everything back.
- [Unified Xaero Worldmap](wiki:mods/unified-xaero-worldmap): Navrelis' shared map: every explored tile of Xaero's World Map is merged on the server and sent to all players.
- [Player Difficulty](wiki:mods/player-difficulty): Per-player difficulty scaling from your progress through dimensions and bosses, your gear, kills and play time, eased after a death.

## Open your world with e4mc {#open-your-world-with-e4mc}

[e4mc](wiki:mods/e4mc) lets the host of a singleplayer world open it to LAN and posts a public address that friends can use. You do not have to forward a port. The pack's config uses the e4mc broker, has the whitelist option off and turns on the peer-to-peer connection (Dialtone) for both host and player.

The pack also sets `restoreDedicatedCommands = true`. Commands that normally exist only on a dedicated server, such as `/ban` and `/whitelist`, therefore work in your LAN world.

e4mc has four client commands:

| Command | Use |
|---|---|
| `/e4mc stop` | Stop sharing the world |
| `/e4mc restart` | Start sharing again |
| `/e4mc doctor` | Check the connection when friends cannot join |
| `/e4mc conninfo` | Show the connection information |

:::note Ranks do not exist in LAN worlds
Singleplayer and LAN worlds have no ranks and use the vanilla chat format. Ranks are a dedicated-server feature. See [Get a Server](wiki:running-a-server).
:::

## Join or run a server {#join-or-run-a-server}

Every server needs the ports 25565 (TCP, the game) and 24454 (UDP, voice chat). The server pack's template sets PvP on, difficulty normal and a limit of 10 players, with online mode on, the whitelist off and a view and simulation distance of 10. These are the template's values for a server you set up yourself, and you can change them. The step-by-step guide is on [Get a Server](wiki:running-a-server). Server Browser adds a server list to the multiplayer screen, and the pack lists no official server in it.

## Teams and shared quests {#teams-and-shared-quests}

Everyone starts in a personal team. You make a party with `/ftbteams party create <name>` or with the team screen. [FTB Teams (Fabric)](wiki:mods/ftb-teams-fabric) puts no limit on the party size (OPAC's own party limit is 64) and no limit on lives, and nobody is kicked after a death.

Quest progress belongs to the team: all the quests that watch what you do count for the whole party. Quest items are never consumed, so one player's finished task does not use up anything the others need.

Party commands that every player can use:

- `/ftbteams party create <name>`, `join`, `decline` and `leave`
- `/ftbteams party invite <players>` and `kick <players>`
- `/ftbteams party transfer_ownership <player>`
- `/ftbteams party allies add|remove <player>` and `allies list`

The party screen is on [[P]], which is shared with Social Interactions and the Open Parties and Claims menu. Hold the key to open the Keybind Overrides wheel and pick one. See [Controls](wiki:controls).

![The party screen with a party called Wayfarers, two members listed and a short team chat between them](img/shots/friends_party_screen.png =640x360 "A party of two with its own chat.")

## Claims and parties {#claims-and-parties}

Land is protected by [Open Parties and Claims: Team Claims](wiki:mods/open-parties-and-claims-team-claims), the pack's fork of Open Parties and Claims (OPAC) by Xaero96. The pack has version 1.5.0, built on OPAC 0.32.7, with a Team Claims layer that Navrelis wrote for Nytheria. Hold [[P]] and pick its hub, the one screen for your party, your claims and the claim map. This section covers what you can claim, how a party shares claims, and what a claim does and does not protect. There is no FTB Chunks in the pack. The mod page has the complete details: [Open Parties and Claims, Team Claims](wiki:mod-open-parties-and-claims-team-claims).

### How claims work {#how-claims-work}

A claim is one chunk of land that you protect. Inside your claims other players cannot break, place or use things unless your settings let them. You claim from the world map, from the claim menu or with commands. OPAC draws claims on both the minimap and the world map.

There are two kinds of claims, and they use separate budgets:

- **Private claims** belong to you. You get 500 chunks and 10 forceloaded chunks.
- **Team claims** belong to a team. A team needs at least two members before it has any. Neither budget counts against the other.

A party is a group of players who trust each other. OPAC keeps its own party list, and with `ftbTeamsSync = true` it mirrors it with FTB Teams in both directions. If the two disagree, OPAC wins. Allies, colour, description and party chat are not synced, and the sync option is read when the server starts. Parties are the same ones that share your quest progress, so one `/ftbteams party create` is enough for both.

OPAC reads its limits and admin rights through FTB Ranks. In singleplayer and LAN worlds there are no ranks, so only the numbers below apply.

### Per-player limits {#per-player-limits}

| Setting | Value | What it means for you |
|---|---|---|
| Claims per player | 500 chunks | Your private budget |
| Forceloads per player | 10 chunks | Chunks that stay loaded while you are online |
| Claim distance | 25 chunks from you | You can claim up to 25 chunks away (the mod default is 5) |
| Chunks per action | 121 (11 by 11) | The largest area for one claim, unclaim or forceload |
| Touching claims | allowed | Your claims may sit next to each other |
| Claimable dimensions | all | Every dimension can be claimed |
| Player claims expire after | 8,760 hours (365 days) | Expired claims turn into "expired claims" |
| Parties expire after | 720 hours (30 days) | Inactive parties are deleted |
| Party size | 64 members, 64 allies, 16 invites | OPAC's own limits |

Claims are not tied to an anchor block, because anchor-based claiming is off.

### The team pool {#the-team-pool}

| Team size | Team claims | Team forceloads |
|---|---|---|
| 1 | 0 | 0 |
| 2 | 500 | 10 |
| 3 | 525 | 12 |
| 4 | 550 | 14 |

The formula is 500 claims plus 25 per member beyond two, and 10 forceloads plus 2 per member beyond two. A team of one has no team claims, although its private budget still applies.

More settings of the team layer:

| Setting | Value | What it means for you |
|---|---|---|
| Team forceload grace | 0 minutes | Team forceloads are released as soon as the last member logs off |
| Over-limit grace | 168 hours (7 days) | A team above its limit has 7 real days before the newest team claims are unclaimed |
| Convert radius | 4 chunks at most | Largest area for one conversion between private and team claims |
| Team name | up to 24 characters |  |
| Territory messages | on by default | A message appears when you enter or leave team land |

### What a claim protects {#what-a-claim-protects}

These are OPAC's defaults for new players; the pack does not override them:

| Rule | Value |
|---|---|
| Claimed chunks are protected | yes |
| Full access | members of your party |
| Fluids, pistons and dispensers from outside | blocked |
| Hostile and friendly natural spawns inside | still allowed |
| Player-versus-player combat inside | allowed |
| Explosions and fire | no exceptions |
| Personal forceloads | need the owner online |
| Party members on the map | shown (location sharing on, allies off) |

The server config adds exceptions. Anyone can use a crafting table in a claim. Minecarts are exceptions, and all friendly entities except boats are protected. No hostile mob is protected. The Supplementaries slingshot is a banned item, and fireworks are allowed. Several access groups, such as villagers, trade, item frames, armor stands, doors and chests, are optional exceptions you can set per player.

### Claim your base {#claim-your-base}

1. Hold [[P]] and pick the Open Parties and Claims hub (Social Interactions and FTB Teams are on the same wheel), or open the world map and use its claim tool.
2. Select the chunks and claim them. You can also run `/oclaims claim`, with optional area arguments.
3. Use `/oclaims forceload` for chunks that must stay loaded while you are online. You have 10.
4. Use `/oclaims about` to check how many claims and forceloads you have left.

### Make a team and claim as a team {#make-a-team-and-claim-as-a-team}

1. Create a party with `/ftbteams party create <name>` or `/oparties create [teamname]` and invite at least one other player.
2. Run `/teamclaims create <name>` to make the team.
3. Select the team sub-config, named `team_<name>`. Claims made while it is selected are team claims. `/oclaims sub-claim use <sub-id>` chooses it.
4. Check the numbers with `/teamclaims info`, and the list with `/teamclaims list`.
5. To move existing claims, run `/teamclaims convert toteam [radius]` or `topersonal [radius]`.

By default every member can make, unclaim and forceload team claims. The owner and admins can restrict each of the three actions to a minimum rank with `/teamclaims roles`. When a member leaves, their team claims go to the party owner.

### Player commands {#player-commands}

| Command | What it does |
|---|---|
| `/oclaims claim`, `unclaim`, `forceload`, `unforceload` | Claim, free or forceload chunks, with optional area arguments |
| `/oclaims about` | Show your numbers |
| `/oclaims sub-claim use <sub-id>` / `current` | Choose or show the claim sub-config |
| `/oclaims transfer ...` | Hand claims to someone else |
| `/oclaims clear confirm` | Remove all your claims |
| `/oparties create [teamname]`, `about`, `join <id>`, `leave` | Manage your OPAC party |
| `/oparties member invite <player>`, `member kick <name>`, `member rank <name> <rank>` | Invite and kick need moderator rank; ranks need admin |
| `/oparties ally add <player>`, `ally remove <owner>` | Allies |
| `/oparties transfer <new-owner> confirm`, `destroy confirm`, `chat <message>` | Hand over, delete, or chat (`/opm` is the short form) |
| `/opac get`, `set`, `sub create|delete|list` | Read and change your own claim settings |
| `/teamclaims create <name>`, `info`, `list [page]`, `roles`, `convert`, `territorymessages [on|off]` | Team Claims |

### Claim tips {#claim-tips}

- Claim before you build a farm or chest room. Hostile and friendly spawns still happen inside claims, so light the area up.
- Use team claims for a shared base so nobody spends their private 500 chunks on it.
- If a member leaves, the team's limit shrinks. A team that ends up above the new limit has 7 days to unclaim land or recruit before the newest team claims are released.
- Do not rely on a claim to stop PvP. Combat between players is allowed inside claims by default; `/pvp` switches it, and party members cannot hurt each other outside a duel.
- Personal forceloads need their owner online, and team forceloads are released as soon as the last team member logs off. A farm cannot keep running while nobody from the team is online, so plan for it.
- Lootr containers inside your claim are still per-player loot. See [Per-Player Loot](wiki:lootr-and-loot).
- Admin tools (`/oclaims admin-mode`, `moderator-mode`, `impersonate`, `teleport`) are for staff ranks on a server. See [Get a Server](wiki:running-a-server).

## Voice chat {#voice-chat}

[Simple Voice Chat](wiki:mods/simple-voice-chat) gives proximity voice. The server config sets a range of 48 blocks and a whisper range of 24 blocks. Groups are on, recording is allowed, and players without the mod are not kicked. Voice uses UDP port 24454, which is separate from the game port. Open it on your firewall or host panel.

Every player can use the group commands `/voicechat invite <player>`, `join <group>` and `leave`. The pack's client file sets the microphone to push-to-talk, starts you muted and runs a local voice server, so voice is set up for singleplayer and LAN worlds too.

Push to talk has a key of its own, [[V]]: hold it while you talk. The other seven voice actions (the voice chat menu, groups, settings, volumes, mute, disable and hide icons) share [[J]] in a Keybind Overrides wheel. Test push to talk with a friend. See [Controls](wiki:controls) and [Troubleshooting](wiki:troubleshooting#voice-chat-and-servers).

## Loot, PvP and death {#loot-pvp-and-death}

[Lootr Remastered](wiki:mods/lootr-remastered) gives every player a separate inventory in chests, barrels, shulker boxes and other containers. A party does not share one (`team_loot = false`). Containers can be broken while sneaking, which stops other players from getting their loot. Read [Per-Player Loot](wiki:lootr-and-loot) before you break one.

PvP is on by default and `/pvp` switches it (10-second wait after combat). Party members cannot hurt each other; to fight a friend, send a duel request (it expires after 60 seconds). The server template turns it on, and Open Parties and Claims allows player-versus-player combat inside claims by default. Player Difficulty adds no death penalty after a death caused by another player, their pet or TNT.

When you die, [Player Gravestones](wiki:mods/player-gravestones) puts your items and XP into a grave. Other players can rob it after 24 hours. Read [Difficulty, Death & Graves](wiki:difficulty-scaling) for the rest.

Player Difficulty 2.1.1 works per player. Your multiplier depends on your own play, so a new friend does not inherit yours. `/scaling` shows your breakdown and `/scaling top` shows the leaderboard of the highest multipliers. Every client needs the mod, and the pack includes it. See [Player Difficulty](wiki:mod-player-difficulty).

## Sharing places and the map {#sharing-places-and-the-map}

Each player activates Waystones for themselves. Sharestones of one colour connect to each other and anyone can use them. Portstones only send you away. See [Waystones](wiki:waystones).

[Unified Xaero Worldmap](wiki:mods/unified-xaero-worldmap) shares Xaero's World Map between all players on a server, with live sync and a catch-up when you join. Party members appear on the map while location sharing is on, which is the default.

## Chat and privacy {#chat-and-privacy}

Chat privacy comes from [TickMender](wiki:mods/tickmender): chat messages are sent unsigned. WATUT shows small typing and idle indicators over players within 10 blocks. Chat Heads shows a head next to each message. On a dedicated server, chat reads `[Rank] Name: message`.

## Joining late {#joining-late}

A friend who joins later installs the same pack, joins the party and the claim, and plays the book from the start. Quests count what you do, so they do not have to wait for the group. Their difficulty starts at 1.00 and grows with their own play.

## Pages in this topic {#pages-in-this-topic}

- [Get a Server](wiki:running-a-server) - order a server, install the pack, ranks and updates
- [Made for Nytheria](wiki:made-for-nytheria) - the mods Navrelis built for the pack, including Team Claims

## See also {#see-also}

- [Controls](wiki:controls) - the shared keys for voice chat and parties
- [Commands](wiki:commands) - every command a normal player can use
- [Per-Player Loot](wiki:lootr-and-loot) - how Lootr containers behave
- [Exploration & Travel](wiki:exploration-and-travel) - the shared map and claim display
- [Troubleshooting](wiki:troubleshooting) - connection and voice problems
