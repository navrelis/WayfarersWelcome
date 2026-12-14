---
title: Open Parties and Claims: Team Claims
slug: mods/open-parties-and-claims-team-claims
section: Mods
---
Navrelis' fork of Open Parties and Claims with a Team Claims layer: party members share claims, and a party keeps its territory when someone leaves.

:::note In Nytheria
500 claims and 10 forceloads per player, claims within 25 chunks of the player, up to 121 chunks per action, up to 64 party members and 64 allies, 16 open invites, claims of inactive players expire after 8760 hours and parties of only inactive members after 720 hours; forceloading only works while you are online and the original party claims are off, because Team Claims replaces them (`config/openpartiesandclaims-server.toml`). Natural mob spawns are still allowed inside claims, and the slingshot from Supplementaries is banned.
:::

### What it adds {#what-it-adds}

This is Navrelis' fork of Open Parties and Claims (by xaero96) with **Team Claims**, built on OPAC 0.32.7. It keeps everything the original does:

- **Claims** protect blocks, containers and entities in your chunks from other players, explosions and other griefing.
- **Forceloading** keeps chosen claimed chunks loaded.
- **Parties** group players, and parties can have **allies**. Party members can share their positions on the map.

Team Claims adds: when you create a party, every member gets a shared **team claim** configuration. Any member can unclaim or forceload team claims, the whole team uses one shared claim budget, colour, name and protection settings are shared (owner and admins change them), and when a member leaves, the claims they made for the team stay with the party owner.

### Getting started {#getting-started}

- Hold [[P]] and pick the mod's menu or hub. In Nytheria [[P]] is a [Keybind Overrides](wiki:mods/keybind-overrides) wheel shared with the FTB Teams screen and social interactions.
- Create a party with `/oparties create <name>` (or `/teamclaims create <name>`).
- Personal claims still work next to team claims. Claims are drawn on [Xaero's World Map](wiki:mods/xaero-s-world-map) and [Xaero's Minimap](wiki:mods/xaero-s-minimap).

### Tips {#tips}

- Every player can claim up to **500 chunks** and forceload **10**; claims within 25 chunks of where you stand.
- Forceloaded chunks only stay loaded while you (or a team member) are online.
- Claims of players who have been inactive for a year expire.
- OPAC parties are separate from [FTB Teams (Fabric)](wiki:mods/ftb-teams-fabric) teams.
- **PvP:** `/pvp` switches it, players can challenge each other to duels, and party members cannot hurt each other outside a duel.

## Mentioned in {#mentioned-in}

- [Commands](wiki:commands)
- [Controls](wiki:controls)
- [FAQ](wiki:faq)
- [Made for Nytheria](wiki:made-for-nytheria)
- [Play with Friends](wiki:multiplayer)
- [Simple Storage Remastered](wiki:mod-simple-storage)

## Links {#links}

- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/open-parties-and-claims-team-claims)
- [Source code](https://github.com/navrelis/OPAC_PartyClaims)
