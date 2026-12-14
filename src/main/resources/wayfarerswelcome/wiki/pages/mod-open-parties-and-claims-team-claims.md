---
title: Open Parties and Claims, Team Claims
slug: mod-open-parties-and-claims-team-claims
section: Mods
summary: Land claims and parties for Nytheria. Xaero96's Open Parties and Claims plus a Team Claims layer by Navrelis, with a team budget, a hub screen on P, a claims map, a Xaero World Map claim menu and a sync with FTB Teams.
---
**Open Parties and Claims: Team Claims** protects your base and lets a group of friends own land together. It is **Open Parties and Claims** (OPAC) by Xaero96, with a layer on top that Navrelis wrote for Nytheria: **team claims**, a shared budget for a party, one screen for everything, and a link to FTB Teams.

If you only want the short version: hold [[P]] and pick the hub, make a party with a friend, switch the **Claim as** button to **Team**, and claim your base on the map.

## At a glance {#at-a-glance}

|  |  |
|---|---|
| Side | Both. Install it on the server and on every client |
| Version in the pack | 1.7.2, built on Open Parties and Claims 0.32.7 |
| Minecraft | 1.21.1, Fabric (a NeoForge build exists too) |
| Needs | Fabric Loader 0.14 or newer, Fabric API, Forge Config API Port |
| Optional | [FTB Teams (Fabric)](wiki:mods/ftb-teams-fabric) for the party sync, [Xaero's World Map](wiki:mods/xaero-s-world-map) for the claim menu on the map |
| Replaces | The original Open Parties and Claims. The mod id is still `openpartiesandclaims`, so you cannot install both |
| Licence | LGPL-3.0-only |
| Source | github.com/navrelis/OPAC_PartyClaims |

## Why Nytheria has it {#why-nytheria-has-it}

Nytheria is made for friends. A base needs protection from strangers and from creepers, and a party of friends needs land that belongs to all of them, not only to whoever pressed the claim button. Stock OPAC counts every claim against the player who made it. The Team Claims layer gives a party its own pool of claims that no member's private budget pays for, so builders and explorers can share one big base without arguing about who is out of chunks.

For the play side of this, see [Play with Friends](wiki:multiplayer#claims-and-parties).

## Quick start {#quick-start}

1. **Make a party.** Any one of these does the job:
  - `/teamclaims create <name>`, which also sets up the team.
  - `/oparties create <name>`, OPAC's own command.
  - `/ftbteams party create <name>`. The sync (below) creates the matching OPAC party for you.
2. **Invite a friend.** Open the hub with [[P]], go to the **Party** page and type their name in the invite box, or press the button of an online player. They accept on the same page, in the list of invitations sent to them.
3. **Wait for a second member.** A team needs at least two members before it can have team claims.
4. **Switch to Team claiming.** On the hub, press **Claim as: Private / Team** so it reads **Team**.
5. **Claim.** Open the **Claims** page (or Xaero's World Map), select chunks and press **Claim**.
6. **Check your numbers.** `/teamclaims info` shows the team's claims, forceloads and every member's private numbers.

## Two budgets: private and team {#two-budgets-private-and-team}

Your claims come in two kinds, and **neither kind uses up the other**.

- **Private claims** belong to you alone. You get **500 chunks** and **10 forceloaded chunks**.
- **Team claims** belong to your party. They are made while the team sub-config (`team_<name>`) is the selected claim type. They count against the team's pool, whoever of the members made them.

The team pool depends only on how many members the team has (the owner counts, invited players do not):

| Members | Team claims | Team forceloads |
|---|---|---|
| 1 | 0 | 0 |
| 2 | 500 | 10 |
| 3 | 525 | 12 |
| 4 | 550 | 14 |
| 5 | 575 | 16 |

The formula is `500 + 25 per member beyond two` for claims and `10 + 2 per member beyond two` for forceloads. A team at its limit cannot make new team claims. The message says which limit it hit and, for a team that is too small, how many members it needs.

An admin can give one team extra claims and forceloads on top of the formula (the "team bonus"). The bonus also works for a team below the minimum member count.

### Forceloads {#forceloads}

A forceloaded chunk stays loaded even when nobody is near it. Team forceloads stay loaded while **any member of the team is online**. When the last member logs out they are released at once (the grace time is 0 minutes by default). They behave like OPAC forceloads: they get random ticks and natural spawning.

## Over the limit {#over-the-limit}

A team can end up with more claims than its limit, for example when a member leaves (the limit shrinks) or when an admin lowers the numbers. Nothing is removed at once.

1. **Warning.** Every online member gets a chat message with the amount over the limit, the time left and the ways out. Offline members see it at their next login, and online members are reminded once every 24 hours. `/teamclaims info` and the party screen show the countdown.
2. **Grace period.** The team has **168 real hours (7 days)**. The time counts while the server is off, too. In that time the team cannot make new team claims.
3. **After the deadline.** The newest team claims are unclaimed, newest first, until the team is back within its limit. Team forceloads work the same way: the newest forceloads are turned off, but the claims stay.
4. **Back within the limit earlier.** The countdown is cancelled and nothing is removed.

Ways out: unclaim, get more members, turn team claims into private claims with `/teamclaims convert topersonal` (they must fit your own limits), or ask an admin to raise the limits.

## When people leave or the party ends {#when-people-leave-or-the-party-ends}

- **A member leaves or is kicked.** Their team claims are handed to the party owner, so the team keeps its land. Their private claims stay theirs.
- **The party is disbanded** (by the owner, by expiry, by an admin, or through the FTB Teams sync). Team claims become private claims of the members who made them, but only as far as each player has room in their own private limit. The oldest are kept and the rest is **unclaimed at once, newest first**. Disbanding never turns a team pool into extra private land. This cannot be undone, and the confirmation says so.

## The hub on P {#the-hub-on-p}

The hub is the one OPAC menu. It has a sidebar with a page for each job. These all open it:

- [[P]] ("Open Parties and Claims Hub")
- The OPAC menu key ("Open Parties and Claims Menu"; the stock default is the apostrophe, in Nytheria it is [[P]] too)
- The OPAC button of Xaero's World Map, and **Open claims menu** in its right-click menu

[[P]] is shared in Nytheria with Social Interactions and FTB Teams, so holding it opens a Keybind Overrides wheel. See [Controls](wiki:controls).

| Page | What it has |
|---|---|
| **Overview** | Your party, the **Claim as: Private / Team** button, your budget lines, and a **This chunk** block with Claim, Forceload, Anchor (only if the server uses anchors) and About |
| **Party** | Create a party, accept or decline invitations, see members and ranks, invite, kick, make owner, rename, leave or disband |
| **Claims** | A map of the chunks around you for claiming without commands (see below) |
| **Team** | Only while your party is a team: the team budget, the required ranks, claim colour and name, protection settings, and the convert buttons |
| **Settings** | Your player config, the party claims config, server-wide configs, and the client options |
| **Admin** | Only for operators and admins (see the server owner section) |

The detailed config screens have collapsible groups, a search box and a reset-to-default button for each option.

### The Claims page {#the-claims-page}

- It draws the **terrain** of chunks your client has loaded, like a vanilla map, with claims over it in their colours and a border around each claim.
- **Zoom** has three steps (chunks of 6, 12 or 24 pixels), with the minus and plus buttons or the mouse wheel. The arrow keys move the map and **Centre** brings it back to you.
- **Click a chunk or drag a rectangle**, then press **Claim**, **Unclaim**, **Forceload** or **Unforceload**. The buttons are off when the selection is larger than 121 chunks.
- A small mark in the top left corner of a chunk shows whose it is:

| Mark | Meaning |
|---|---|
| White | Your own private claim |
| Yellow | Your team's claim |
| Green | A claim of another party member |
| Pink | A claim of an allied party |
| Light blue | A server claim |
| Grey | An expired claim |

A white square in the bottom right is a forceloaded chunk, and a red outline is your own chunk. Hover a chunk for its owner, name and forceload state.

## Claiming on Xaero's World Map {#claiming-on-xaeros-world-map}

With Xaero's World Map on Fabric (the pack has 1.47.0), Team Claims adds to the map:

- **Claim as Team** and **Claim as Private** in the right-click menu next to **Claim Selected**. They claim the selection once, in the mode you pick.
- **Switch to Team claiming** or **Switch to Private claiming**, which switches the mode for good, like the **Claim as** button.
- **Open claims menu**, which opens the hub.
- A button on the map that shows the mode and what you have used, for example **Claiming: Team 34/120**. A click switches the mode.

If a one-shot claim claims the wrong kind, switch the mode first with the button. This can happen when you are over a limit. The map entries are added by a mixin, so a World Map update that changes its screen can make them disappear. Nothing crashes.

## Team roles {#team-roles}

By default every member can claim, unclaim and forceload for the team. The party owner and admins can set a minimum rank for each of the three actions:

`/teamclaims roles <claim|unclaim|forceload> <member|claimer|moderator|admin|owner>`

The ranks, lowest first, are `member`, `claimer`, `moderator`, `admin` and `owner`. A player below the rank gets a message that names the rank needed. Personal claims are never restricted. The Team page of the hub shows and edits the same thing.

## Converting claims {#converting-claims}

Claimed before the team existed? Convert in an area around the chunk you stand in:

| Command | What it does |
|---|---|
| `/teamclaims convert toteam [radius]` | Turns your own claims there into team claims, keeping forceloads. Needs room in the team pool |
| `/teamclaims convert topersonal [radius]` | Turns your own team claims there into private claims. Needs room in your own limits |

Radius 0 is only your chunk. The server allows at most **4** by default (the hub offers up to 16, but the server's `convertMaxRadius` is the limit). Only your own claims are touched, never a teammate's. The command stops at the first claim that does not fit and gives one summary.

## Territory messages {#territory-messages}

When you walk into another claim, OPAC shows a line on the action bar with the claim's name and colour. A team's claims share one name and colour, so walking between claims of the **same team** shows nothing. `/teamclaims territorymessages [on|off]` turns the welcome messages off or on for you alone. It silences all claim messages for you, not just team ones.

## FTB Teams sync {#ftb-teams-sync}

Nytheria has [FTB Teams (Fabric)](wiki:mods/ftb-teams-fabric), so the sync is **on** (`ftbTeamsSync` is `true`). It keeps OPAC parties and FTB Teams parties in step in both directions, so you only ever make one team.

| Synced | Not synced |
|---|---|
| A party existing at all (create and disband) | Allies |
| Members joining, leaving and being kicked | The FTB team colour and description |
| The owner | Every other FTB team property |
| The name | Party chat |
| Ranks (OPAC owner is FTB owner, OPAC admin and moderator are FTB officer, claimer and member are FTB member) |  |
| Invitations |  |

Where the two disagree, **OPAC wins**. Something that cannot be synced yet, for example a player who has not logged in since FTB Teams was installed, is kept and tried again. Admins can look with `/teamclaims ftbsync status` and force a full check with `/teamclaims ftbsync resync`. The sync was tested with FTB Teams 2101.1.11, and the pack has 2101.1.12.

## Commands {#commands}

| Command | Who | What it does |
|---|---|---|
| `/teamclaims create <name>` | Player in no party | Creates a party with that team name and every member's team sub-config |
| `/oparties create [teamname]` | Player in no party | OPAC's own command. With a team name it does the same as the line above |
| `/teamclaims info` | Team member | Your team's numbers, roles, forceload state and every member's private numbers |
| `/teamclaims info <player>` | Level 2 | The same for another player's team, also offline |
| `/teamclaims list [page]` | Team member | The team claims, 10 per page, with clickable page arrows |
| `/teamclaims roles` | Team member | Shows the required ranks |
| `/teamclaims roles <action> <rank>` | Party owner and admins | Sets a required rank |
| `/teamclaims convert toteam|topersonal [radius]` | Team member | See above |
| `/teamclaims territorymessages [on|off]` | Everyone | Claim welcome messages for yourself |
| `/teamclaims bonus <team>` | Level 2 or `xaero.pac_admin_menu` | Shows a team's bonus and limits |
| `/teamclaims bonus <team> <claims|forceloads> <n>` | Level 2 or `xaero.pac_admin_menu` | Sets a team's bonus, 0 to 1,000,000 |
| `/teamclaims ftbsync status|resync` | Level 2 | State of the FTB Teams sync |
| `/oclaims ...`, `/oparties ...` | Players | OPAC's own claim and party commands, for example `/oclaims claim`, `/oclaims forceload`, `/oclaims about`, `/oparties destroy confirm` |

All of `/teamclaims` is off while `enabled` is `false` in the Team Claims server config.

## For server owners {#for-server-owners}

### Admin menu {#admin-menu}

The **Admin** page of the hub is for players with permission level 2 (operators) or the permission node `xaero.pac_admin_menu`. Nytheria's permission system is `ftb_ranks`. It lets you edit:

- **OPAC server** and **Team Claims** options, with a search box. Each option shows its value, default and range. Lists such as the protection exceptions stay in the toml file.
- **Players**: their bonus claims, bonus forceloads, bonus anchors and bonus anchor range.
- **Teams**: each team's bonus claims and forceloads.

Options only read at server start carry a "restart" badge. Every change is written to the server log with the name of who made it. The server checks every admin request itself, so a modified client gets nothing.

### Team Claims server config {#team-claims-server-config}

File: `config/openpartiesandclaims-teamclaims-server.toml`. A copy in `<world>/serverconfig/` overrides it for that world. Nytheria uses the defaults for every option.

| Option | Default | Nytheria | What it does |
|---|---|---|---|
| `enabled` | `true` | `true` | Off means OPAC acts like the original mod. Needs a restart |
| `maxTeamNameLength` | `24` (1 to 100) | `24` | Longest team name |
| `forceloadGraceMinutes` | `0` (0 to 1440) | `0` | Minutes a team's forceloads stay loaded after the last member left |
| `territoryMessagesDefault` | `true` | `true` | Whether players see claim welcome messages unless they chose otherwise |
| `convertMaxRadius` | `4` (0 to 16) | `4` | Largest radius of `/teamclaims convert` |
| `teamClaimsMinMembers` | `2` (1 to 100) | `2` | Members a team needs before it has any claims |
| `teamClaimsBase` | `500` | `500` | Team claim limit at the minimum member count |
| `teamClaimsPerExtraMember` | `25` | `25` | Claims added per member beyond the minimum |
| `teamForceloadsBase` | `10` | `10` | Team forceload limit at the minimum member count |
| `teamForceloadsPerExtraMember` | `2` | `2` | Forceloads added per member beyond the minimum |
| `overLimitGraceHours` | `168` (0 to 8760) | `168` | Real hours before the excess is removed. 0 removes it at the next check |
| `overLimitEnforcement` | `true` | `true` | `false` lets a team above its limit keep everything, with no countdown. The limits still refuse new claims |
| `ftbTeamsSync` | `true` | `true` | The FTB Teams sync. Needs a restart |

### OPAC server config, the values that matter {#opac-server-config-the-values-that-matter}

File: `config/openpartiesandclaims-server.toml`. Defaults are from the mod's code. "Nytheria" is the value in the instance config.

| Option | Default | Nytheria | What it does |
|---|---|---|---|
| `maxPlayerClaims` | `500` | `500` | Private claims per player |
| `maxPlayerClaimForceloads` | `10` | `10` | Private forceloads per player |
| `maxClaimDistance` | `5` | `25` | How far from your existing claims you can claim, in chunks |
| `maxSingleClaimActionSize` | `121` | `121` | Largest area for one claim, unclaim or forceload (11 by 11) |
| `claimWelcomeMessages` | `true` | `true` | The action bar line when entering a claim |
| `allowTouchingClaims` | `true` | `true` | Whether claims of different players may touch |
| `playerClaimsExpirationTime` | `8760` hours | `8760` hours | Inactive claims expire after a year |
| `partyOwnedClaims` | `false` | `false` | Upstream's party claims. Off, because the Team Claims layer replaces them |
| `anchorBasedClaiming` | `false` | `false` | Claim only near placed anchors. Off |
| `maxPartyMembers` | `64` | `64` | Party size |
| `maxPartyAllies` | `64` | `64` | Allied parties |
| `maxPartyInvites` | `16` | `16` | Open invitations |
| `partyExpirationTime` | `720` hours | `720` hours | Parties with no activity expire |
| `permissionSystem` | `"prometheus"` | `"ftb_ranks"` | Where permission nodes are read from |
| `primaryPartySystem` | `"argonauts_guilds"` | `"default"` | Which party system acts as the main one |
| `playerSubConfigLimit` | `64` | `64` | Sub-configs per player |

Anchor-based claiming, a feature of upstream OPAC, is **off**. If you turn it on, claiming works differently for everyone, team claims included, so read the mod's README first.

### Client config {#client-config}

File: `config/openpartiesandclaims-teamclaims-client.toml`, created on the first start of a client. You can also change these on the **Settings** page of the hub.

| Option | Default | What it does |
|---|---|---|
| `worldMap.worldMapButton` | `true` | Show the claim mode button on Xaero's World Map |
| `worldMap.worldMapButtonPosition` | `TOP_CENTER` | `TOP_LEFT`, `TOP_CENTER`, `TOP_RIGHT`, `BOTTOM_LEFT` or `BOTTOM_RIGHT` |
| `claimsMap.claimsMapZoom` | `1` (0 to 2) | The zoom the Claims page starts with: small, medium or large |

### Updating {#updating}

Update the server and every client together. The network version changed in 1.3.0 and 1.4.0, so an older client cannot join a newer server. Claims, parties and team files load unchanged. If you come from 1.1.0 or older, note that a team of one member has a team claim limit of 0 and loses its team claims after the grace period.

## Compatibility notes {#compatibility-notes}

- **Create.** The mod's metadata marks `opaccreatesupport` as incompatible.
- **NeoForge.** The mod has a NeoForge build with the same logic, but without the World Map entries.
- **Going back to stock OPAC.** Possible, but team sharing, roles and the team budget disappear. Longer team sub-config names are not loaded by stock. Back up the world first.
- **`partyOwnedClaims`.** Team Claims works with it on, but those claims count as the owner's private claims. Nytheria leaves it off.

## What it builds on and credits {#what-it-builds-on-and-credits}

- **Open Parties and Claims** by **Xaero96** and contributors (LGPL-3.0). This fork is based on version 0.32.7 of the `1.21` branch. Problems with this fork belong with Nytheria, not with Xaero96.
- **Team Claims layer:** Navrelis.
- **FTB Teams** by the FTB team, used through its public API when installed. Nothing of it is bundled.

## FAQ {#faq}

**Why can I not claim as a team?** Your party has fewer than two members, you are over a limit, your team's rank rule is above your rank, or the **Claim as** button is still on **Private**.

**Do team claims eat my private 500?** No. The two budgets never touch each other.

**A friend left our party. Did we lose our base?** No. Their team claims go to the party owner. The team limit shrinks though, so if you are now over it you have 7 days to fix it.

**Can I keep the old claims when I disband?** Only as far as each member's private limit allows. The oldest are kept, the rest is unclaimed.

**Why does P open a wheel?** Three mods share P. Hold it for the wheel, tap it to repeat your last pick. See [Controls](wiki:controls).

**Does the map need to be loaded for the claims map to show terrain?** The Claims page draws terrain only for chunks your client has loaded. Other chunks show a checkerboard with the claim colour.

## See also {#see-also}

- [Play with Friends](wiki:multiplayer#claims-and-parties) for the short play guide
- [Unified Xaero Worldmap](wiki:mod-unified-xaero-worldmap), which shares the map itself
- [Controls](wiki:controls)
- [Running a Server](wiki:running-a-server)
- [Made for Nytheria](wiki:made-for-nytheria)
