---
title: Commands
slug: commands
section: Guides
summary: Chat commands every player can use, with the pack's cooldowns and limits: homes, teleports, back, rtp, teams, claims, voice chat and graves, plus operator commands.
---
Most things in Nytheria work without commands, but a few are very handy: homes, teleport requests, the way back after a death and the claim tools. This page lists the commands a normal player can run, with the values the pack sets, and then the commands that need operator rights. Commands are typed in chat. Press [[T]] and type the `/` yourself, because the slash key belongs to voice chat in this pack (see [Controls](wiki:controls#the-full-key-table)).

## The commands you will use most {#the-commands-you-will-use-most}

| Command | What it does |
|---|---|
| `/sethome`, `/home` | Save a home (up to 3) and go back to it |
| `/back` | Return to your last position, also the place you died |
| `/tpa <player>` | Ask to teleport to a friend |
| `/ftbteams party create <name>` | Start a party so the group shares the quest book |
| `/nqjournal` | Open the journal, like [[L]] |
| `/scaling` | See your personal difficulty multiplier |
| `/gravestones latest` | Find your latest grave |
| `/keybindoverrides` | Open the screen for shared keys and wheels |

Everything below is the full list.

## Plain Minecraft commands {#plain-minecraft-commands}

Minecraft itself gives every player a few commands. They are not part of the pack, and they work on any server.

| Command | What it does |
|---|---|
| `/help` | Lists the commands you may use |
| `/list` | Shows who is online |
| `/me <text>` | Writes an action line in chat |
| `/msg <player> <text>` (also `/tell`, `/w`) | Whispers to one player |
| `/teammsg <text>` (also `/tm`) | Writes to your vanilla team |

## Homes, spawn and teleports {#homes-and-teleports}

These come from [FTB Essentials (Forge & Fabric)](wiki:mods/ftb-essentials-forge-fabric). Every command here has a warm-up of 3 seconds.

| Command | What it does | Cooldown | Limit |
|---|---|---|---|
| `/sethome [name]` | Saves your position as a home | 10 s | 3 homes |
| `/home [name]` | Teleports you to a home | 10 s | - |
| `/delhome [name]` | Deletes a home | 10 s | - |
| `/listhomes` | Lists your homes | 10 s | - |
| `/back` | Takes you to your previous position, also your death position | 30 s | history of 10 positions |
| `/spawn` | Teleports you to the world spawn | 10 s | - |
| `/playerspawn` | Teleports you to your respawn point | 10 s | - |
| `/rtp` | Random teleport away from spawn | 600 s | 500 to 17,500 blocks, 100 tries, not in the End |
| `/tpa <player>` | Asks to teleport to another player | 10 s | - |
| `/tpahere <player>` | Asks another player to teleport to you | 10 s | - |
| `/tpaccept <id>` | Accepts a request | 10 s | - |
| `/tpdeny <id>` | Declines a request | 10 s | - |
| `/warp <name>` | Teleports you to a server warp | 10 s | - |
| `/listwarps` | Lists the warps | 10 s | - |

- **Homes.** You can have up to 3 homes. The mod's own default is one. There is no minimum height for a home.
- **Back.** `/back` is not limited to deaths; it works after any teleport (`only_on_death` is off). Use it right after a respawn to reach the place where you died.
- **Random teleport.** `/rtp` picks a spot 500 to 17,500 blocks from the world spawn and tries up to 100 times. The mod's default maximum is 25,000 blocks; the pack lowers it to 17,500. Players cannot choose their own distances, and the End is on the blacklist.
- **Warps.** Warps exist only after an operator runs `/setwarp`, so a new world has none.
- **No dimension blocks.** The pack blocks teleports from or to no dimension, so homes and `/tpa` work between dimensions. Only `/rtp` refuses the End.
- **Warm-up.** Every teleport command here has a 3 second warm-up before it fires.

:::tip Your way back after death
You get a grave where you die, and `/back` also remembers that position. Read [Difficulty, Death & Graves](wiki:difficulty-scaling) for the grave rules, and [Waystones](wiki:waystones) for the other fast way to travel.
:::

## Other FTB Essentials commands {#other-ftb-essentials-commands}

| Command | What it does |
|---|---|
| `/nickname [name]` | Changes your display name (up to 30 characters). Without a name it resets |
| `/trashcan` | Opens a trash inventory. It is also a sidebar button |
| `/leaderboard [type]` | Ranks all players by a statistic |
| `/recording`, `/streaming` | Tells other players that you are recording or streaming |
| `/kickme` | Disconnects you, for example when you are stuck or out of sync |
| `/give_me_kit <name>` | Takes a kit that an admin created |

The pack ships no kits, so `/give_me_kit` does nothing until a server admin creates one. `/enderchest` is switched off in the pack.

## Teams and parties {#teams-and-parties}

Quest and story progress follows your team, not you alone, so a party is how friends share the book. Every player starts in a personal team of one. Create a party on the team screen ([[P]] opens a wheel that includes it) or with a command. [FTB Teams (Fabric)](wiki:mods/ftb-teams-fabric) has no party size limit in the pack.

| Command | What it does |
|---|---|
| `/ftbteams party create <name>` | Creates a party |
| `/ftbteams party join` | Joins a party you were invited to |
| `/ftbteams party decline` | Declines an invitation |
| `/ftbteams party leave` | Leaves your party |
| `/ftbteams party invite <players>` | Invites players |
| `/ftbteams party kick <players>` | Removes members |
| `/ftbteams party transfer_ownership <player>` | Hands the party to another member |
| `/ftbteams party settings <key> <value>` | Changes a party setting |
| `/ftbteams party allies add|remove <player>` | Adds or removes an ally |
| `/ftbteams party allies list` | Lists your allies |

The quest book and the story are kept per team, so a party shares them. More is on [Play with Friends](wiki:multiplayer) and [The Quest Book](wiki:quest-book).

## Claims and claim parties {#claims-and-claim-parties}

[Open Parties and Claims: Team Claims](wiki:mods/open-parties-and-claims-team-claims) is the claim mod of the pack. There is no FTB Chunks. Open Parties and Claims keeps its own party list, and the pack mirrors it with FTB Teams in both directions, so a party you make in one place appears in the other. Allies, colours, descriptions and party chat are not synced. Where the two disagree, the claim mod wins.

| Command | What it does | Limit |
|---|---|---|
| `/oclaims claim`, `unclaim` | Claims or frees chunks | 500 claims |
| `/oclaims forceload`, `unforceload` | Keeps claimed chunks loaded, or stops that | 10 forceloads |
| `/oclaims about` | Shows your numbers | - |
| `/oclaims sub-claim use <sub-id>`, `current` | Chooses the claim sub-config | - |
| `/oclaims transfer ...` | Hands your claims to someone | - |
| `/oclaims clear confirm` | Removes all your claims | - |
| `/oparties create [teamname]`, `about`, `join <id>`, `leave` | Creates, shows, joins or leaves a claim party | 64 members, 64 allies, 16 invites |
| `/oparties member invite <player>`, `member kick <name>`, `member rank <name> <rank>` | Manages members; invite and kick need the moderator rank, ranks need admin | - |
| `/oparties ally add <player>`, `ally remove <owner>` | Manages allied parties | - |
| `/oparties transfer <new-owner> confirm`, `destroy confirm` | Hands over or deletes the party | - |
| `/oparties chat <message>` or `/opm <message>` | Sends a message to your party | - |
| `/opac ...` | Reads and sets your claim and party options (`get`, `set`, `sub create|delete|list`) | only the options the pack allows |
| `/teamclaims create <name>`, `info`, `list [page]` | Creates a team, shows team claim numbers, lists teams | team pool 500 claims plus 25 per extra member |
| `/teamclaims roles [claim|unclaim|forceload <rank>]` | Sets which rank may claim, unclaim or forceload; owner and admins only | - |
| `/teamclaims convert toteam|topersonal [radius]` | Moves claims between you and the team | radius up to 4 |
| `/teamclaims territorymessages [on|off]` | Switches territory messages | - |

A claim command covers up to 121 chunks per action, and the claim distance is 25 chunks. A team of one member has a team claim limit of 0 by default. The `anchor` and `unanchor` commands exist, but anchor-based claiming is off. The full rules are on [Claims & Parties](wiki:multiplayer#claims-and-parties).

PvP and duels come from Team Claims: `/pvp` switches PvP, and party members can only hurt each other in a duel.

## Voice chat and graves {#voice-chat-and-graves}

[Simple Voice Chat](wiki:mods/simple-voice-chat) has four commands for groups. They are open to every player because voice groups are enabled for everyone.

| Command | What it does |
|---|---|
| `/voicechat help` | Lists the voice chat commands |
| `/voicechat invite <player>` | Invites a player to your group |
| `/voicechat join <group>` | Joins a group |
| `/voicechat leave` | Leaves your group |

[Player Gravestones](wiki:mods/player-gravestones) gives you two:

| Command | What it does |
|---|---|
| `/gravestones latest` | Shows your latest grave that you have not collected |
| `/gravestones list` | Shows your own graves |

Looking at another player's graves, restoring and robbing need level 2 or higher.

## The story {#the-story}

[Nytheria Quests](wiki:mods/nytheria-quests) has two commands for players, and both act only for the player who types them.

| Command | What it does |
|---|---|
| `/nqjournal` | Opens the journal, like [[L]] and the "Open the journal" button in the quest book |
| `/nqkeeper talk|trade|request|buy <offer>` | The choices the keeper offers you in chat. The game writes them as clickable lines, so you rarely type it. It acts only beside the keeper, and it has a short wait between uses |

The rest of the mod's commands are for operators and are listed under [Operator commands](wiki:commands#operator-commands).

## Scaling, mob caps and tree felling {#scaling-mob-caps-and-tree-felling}

| Command | Mod | What it does |
|---|---|---|
| `/scaling` | [Player Difficulty](wiki:mods/player-difficulty) | Shows your own difficulty multiplier and what it is made of |
| `/scaling top [page]` | Player Difficulty | Shows the leaderboard of the highest multipliers (10 entries) |
| `/mobcaps` | [ServerCore](wiki:mods/servercore) | Shows the mob caps |
| `/fallingtree toggle` | [FallingTree](wiki:mods/fallingtree) | Turns tree felling on or off for you |

Your multiplier is personal, not a setting of the world. See [Difficulty, Death & Graves](wiki:difficulty-scaling) for what it does.

## Client commands {#client-commands}

These run on your own game and need no permission, so they also work on a server where you are a normal player.

| Command | Mod | What it does |
|---|---|---|
| `/keybindoverrides open|reload|conflicts` | [Keybind Overrides](wiki:mods/keybind-overrides) | Opens the shared-key screen, reloads it, or lists keys with several actions |
| `/keybindoverrides defaults status|apply|save` | Keybind Overrides | Shows, applies or saves the pack's default options |
| `/e4mc stop|restart|doctor|conninfo` | [e4mc](wiki:mods/e4mc) | Stops or restarts sharing your world, checks the connection, shows connection info |
| `/scalingdisplay [screens|hud|off|reload]` | Player Difficulty | Controls where your multiplier is shown |
| `/xaeroiconfix audit [live all]` | [Xaero Icon Fix](wiki:mods/xaero-icon-fix) | Checks the map and radar icons of the creatures in your game |
| `/clientsort` | [Client Sort](wiki:mods/client-sort) | ClientSort's own command |
| `/dynamiclighting` | [Obscura's Dynamic Lighting](wiki:mods/obscura-s-dynamic-lighting) | The hook for Dynamic Lighting's screen |
| `/glintsmith`, `/glintsmith reload`, `/glintsmith toggle` | [Glintsmith](wiki:mods/glintsmith) | Opens the glint settings, reads its config again, or switches all item outlines on and off |
| `/jadec handlers|config` | [Jade](wiki:mods/jade) | Jade's own client commands for its tooltip handlers and its config |
| `/nqjournal` | [Nytheria Quests](wiki:mods/nytheria-quests) | Opens the journal. It is a client command, so it works the same on a server |

The wheel itself is explained on [Controls](wiki:controls#keybind-wheels).

## Operator commands {#operator-commands}

These commands need operator rights. They are for server owners and for fixing problems, not for normal play. In FTB Essentials, level 2 is "game master", and a server rank can hand single commands to single players.

### FTB Essentials {#ftb-essentials}

| Command | What it does | Requirement |
|---|---|---|
| `/open anvil|crafting|smithing|stonecutter` | Opens that workstation without the block | level 2 |
| `/hat` | Swaps your held item and your helmet | level 2 |
| `/near [radius] [player]` | Lists players nearby | level 2 |
| `/heal`, `/feed`, `/extinguish`, `/fly`, `/god` | Healing, food, fire, flight and invulnerability | level 2 |
| `/speed`, `/invsee`, `/nicknamefor`, `/mute`, `/unmute` | Walk speed, inventory view, nicknames, muting | level 2 |
| `/setwarp`, `/delwarp`, `/teleport_last`, `/tpx`, `/jump`, `/tp_offline` (`/tpo`), `/kit ...` | Warps, admin teleports and kits | level 2 |

The mod's config text says that `/open anvil` allows users to open an anvil screen, but the only registration is under the admin-only `open` command. Players cannot use it.

### Other mods {#other-mods}

Level 2 unless stated.

- **Waystones:** `/waystones ...` (eight subcommands).
- **Hunger:** `/hungerdial get|set|reload` changes the pack's hunger multiplier of 0.65.
- **Graves:** `/gravestones restore|rob` (level 2) and `/gravestones whitelist` (level 3).
- **Loot:** `/lootr ...` and `/lootr verify` for [Lootr Remastered](wiki:mods/lootr-remastered).
- **Teams and claims:** `/ftbteams server ...` and `force-add|force-remove|force-disband`, `/oclaims admin-mode|moderator-mode|impersonate|teleport`, `/oparties admin-mode|impersonate`, `/teamclaims ftbsync status|resync` and `/teamclaims info <player>`.
- **Ranks:** `/ftbranks ...` needs level 4 or the ranks permission.
- **Scaling:** `/scaling admin ...` needs the admin permission.
- **Server tools:** `/pregen start|stop|status|help` for chunk pre-generation, `/observable ...` (level 4 or permission), `/servercore ...` (needs permission) and `/simple_storage_remastered doctor|top|...`.
- **Map import:** `/uxwm import|render|status|cancel` for [Unified Xaero Worldmap](wiki:mods/unified-xaero-worldmap) (`status` is level 2, the others level 3).
- **Other:** `/carryon debug|clear|place`, `/sbp ...`, `/trinkets`, `/curios`, `/accessories`, `/twilightforest` or `/tf ...`, `/supplementaries ...`, `/tide ...`, `/villagernames ...`, `/statistics`, `/ftblibrary ...`, `/ftbultimine serverconfig` and the `/nytheriaquests` tree (alias `/nq`, operators only).

Treat the list as a guide to what exists, not as a full command reference.

:::note The quest mod's commands
`/nytheriaquests` (alias `/nq`) is for operators (permission level 2). It checks and changes the state of the story and the quest book. Players have two commands of their own, `/nqjournal` and `/nqkeeper`, described under [The story](wiki:commands#the-story) above.
:::

Operators (level 3) also have TickMender's `/admin` tools.

## Notes {#notes}

- Cooldowns and limits are the pack's values from its configuration files (`config/ftbessentials.snbt` and `defaultconfigs/ftbessentials-server.snbt`). A server owner can change them, and a server rank can change them per rank. The only rank the pack ships is "Nytheria Release Lock", which switches off the quest editing commands (`/ftbquests editing_mode`, `locked`, `generate_chapter`, `reload` and a few more) so nobody edits the book by accident.
- FTB Essentials registers its commands under their plain names (its `register_to_namespace` setting is off), so you never need a prefix.

## See also {#see-also}

- [Controls](wiki:controls) - every key, including the wheel for shared keys
- [Claims & Parties](wiki:multiplayer#claims-and-parties) - claims and parties in detail
- [Multiplayer](wiki:multiplayer) - teams, voice chat and shared loot
- [Running a Server](wiki:running-a-server) - ranks and operator setup
- [Difficulty, Death & Graves](wiki:difficulty-scaling) - graves and `/back`
- [Troubleshooting](wiki:troubleshooting) - when a command or key does not work
