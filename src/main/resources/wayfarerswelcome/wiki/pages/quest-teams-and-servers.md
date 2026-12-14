---
title: Quests with Friends & Servers
slug: quest-teams-and-servers
section: Story & quests
summary: How a party shares the quest book and the story, the commands for players and operators, the config files, the Atlas export, and what Ember's Questing does underneath.
---
Nytheria's quest book is made to be played together. This page is for parties and for whoever runs the server: what is shared, what stays personal, and the commands and files behind it.

## What a party shares {#party}

Parties come from [FTB Teams (Fabric)](wiki:mods/ftb-teams-fabric). Make one with `/ftbteams party create <name>` or on the team screen (see [Play with Friends](wiki:multiplayer#teams-and-shared-quests)). Outside a party, you are a party of one.

| Shared by the party | Kept per player |
|---|---|
| All 52 chapters of the quest book | Claiming rewards: each of you claims your own copy |
| The story: its level, the fires reached, the night log | Your Cinder Coins and your pouch |
| Torn pages pasted into the journal | Ware limits at the fire |
| The Wayfarer's glimpses and her fires | One ember per night |
|  | The chance of a page in a chest |

How each kind of task adds up in a party is on [How Quests Count](wiki:quest-tasks#with-friends).

### Joining and leaving a party {#joining-and-leaving-a-party}

- **Joining:** your progress goes into the party's book. Each task keeps the higher count, and a quest done on either side counts as done.
- **Rewards from before you joined** are not yours to claim. The pack leaves Ember's Questing's late-join rewards off.
- **Leaving:** you take a copy of the party's progress with you, and the party keeps its own.

## What a server needs {#server}

- **[Nytheria Quests](wiki:mods/nytheria-quests) on the server and on every client.** It adds blocks, items and a story character, so a client without it cannot join.
- **[Ember's Questing](wiki:mods/ember-s-questing) 1.7.0 or newer (the pack ships 1.7.0), the same version on both sides.** Versions of the engine can differ in their network protocol.
- **GeckoLib 4.9.3 or newer** and Fabric API.
- **FTB Teams** for parties. Without it every player is their own team.
- **No FTB Quests.** The quest mod refuses to start next to it.

The quest book, the story and the pack's 173 requirement files ship inside the Nytheria Quests jar. Nothing has to be copied into the server's config. See [Get a Server](wiki:running-a-server) for the rest.

## Commands {#commands}

### For every player {#for-every-player}

| Command | What it does |
|---|---|
| `/nqjournal` | Opens the journal, like [[L]] |
| `/eq` | Opens the quest book |
| `/eq goto <quest>` | Opens the quest book on one quest |
| `/eq status` | Prints your quest status lines |
| `/eq claimall` | Claims every reward that needs no choice |
| `/eq claim <quest>` | Claims one quest's rewards |
| `/eq owner` | Shows which party your quest progress belongs to |
| `/nqkeeper ...` | The keeper's choices in chat, at the end of the story |

### For operators {#for-operators}

Everything under `/nytheriaquests` needs permission level 2. `/nq` is its short form.

| Command | What it does |
|---|---|
| `/nq eq explain <quest>` | For each task of a quest: is it counting now, and if not, why. Ends with a one-line verdict |
| `/nq eq validate` | Checks the requirement files and the quest index against the loaded book |
| `/nq debug on` / `off` | Shows in chat the events that reach your tasks and every change of a number |
| `/nq reload` | Reloads `config/nytheriaquests/` (settings, requirements, reward pools) |
| `/nq story validate` | Checks the story data |
| `/nq story show [player]` | The story state of a player's party: level, pages, facts and more |
| `/nq story wallet get <player>` | A player's Cinder Coins. `add` and `set` take an amount |
| `/nq story prologue leaf [player]` | Hands out a new torn leaf, for a player who lost it before finding the journal |
| `/nq story page grant [n] [player]` | Gives torn page items |
| `/nq progress_reset status` | Shows the progress reset setting and this world's stamp |
| `/nq atlas ...` | The Atlas export, below |

Ember's Questing has its own operator commands, such as `/eq complete <quest> [players]`, `/eq reset quest <quest> [players]`, `/eq reset chapter <chapter> [players]`, `/eq validate` and `/eq reload`.

## Config files {#config}

### `config/nytheriaquests/settings.json` {#config-nytheriaquests-settings-json}

Written with notes the first time the mod starts. The pack's values:

| Setting | Pack value | What it does |
|---|---|---|
| `feedback.enabled` | `true` | Action bar lines, sounds and particles when a task moves |
| `feedback.progress_interval_ticks` | `40` | At least 2 seconds between two progress lines for one task |
| `runtime.poll_interval_ticks` | `20` | How often places and inventories are checked (once a second) |
| `runtime.stat_poll_interval_ticks` | `100` | How often statistics and advancements are checked |
| `assist.structure_bounds` | `true` | The book's "inside a big structure" checks use the whole box around it |
| `assist.structure_margin` | `4` | How many blocks that box is widened |
| `progress_reset.id` | empty | Off. An id resets every world's quest and story progress once, after a backup into `<world>/nytheriaquests/reset_backups` |
| `atlas.budget_ms` | `20` | Milliseconds of each server tick the Atlas may use |
| `atlas.layout` | `files` | How the Atlas stores its records |

The player's own settings are in `config/nytheriaquests/client.json`; see [The Journal](wiki:quest-journal#settings).

### Where progress lives {#where-progress-lives}

| File | What it holds |
|---|---|
| `<world>/data/embersquesting_progress.dat` | The quest book's progress, per party |
| `<world>/nytheriaquests/eq_runtime_progress.json` | Counts of Nytheria's own tasks |
| `<world>/nytheriaquests/story/` | The story, one file per party and per player |

Back up the whole world folder, and these come with it.

## The Atlas {#atlas}

The Atlas is a tool for people who write quests. `/nq atlas all` writes everything the running game knows about the pack into `moddump/atlas_<date>/`: registries, worldgen, recipes, tags, advancements, loot tables with their chances, structures and where mobs spawn, and the links between them. You can also name parts: `registries`, `worldgen`, `loot`, `recipes`, `tags`, `advancements`. `/nq atlas status` shows progress and `/nq atlas cancel` stops it. On a client, `/nqatlas icons` draws every item into a PNG. The Atlas only reads; it changes nothing in the world.

## Under the hood {#under-the-hood}

- [Nytheria Quests](wiki:mods/nytheria-quests): Ember's Questing companion made for Nytheria: the quest book of 1,725 quests, the Wayfarer story with voice lines, a journal, a keeper and a boss fight.
- [Ember's Questing](wiki:mods/ember-s-questing): The quest book engine: every quest is a data file, and the server owns each team's progress.
- [Wayfarer’s Journal](wiki:mods/wayfarer-s-journal): The look of the quest book and the journal: the leather and brass pages of the Wayfarer's Journal.

**[Ember's Questing](wiki:mods/ember-s-questing)** is the quest engine. It gives the book its screen and chapter maps, the 3D world view of a chapter, the task types, dependencies and team progress, rewards and the reward inbox, Locate buttons and the tracker on your screen.

**[Nytheria Quests](wiki:mods/nytheria-quests)** is Navrelis's mod for the pack, formerly QuestBridge. On top of the engine it adds:

- the pack's own task, which counts things the engine cannot, such as resting by a lit campfire after dark (180 tasks),
- a reward that pays Cinder Coins and story items,
- the whole Wayfarer story: the journal, the fires and embers, the coins, the torn pages, her voice lines, the keeper and the ward,
- the quest book itself, its 173 requirement files and the story data, all inside the jar,
- a small built-in data pack that tunes where and how often some boss structures of L_Ender's Cataclysm, Bosses of Mass Destruction and Moog's Nether Structures generate,
- the Atlas and the check commands above.

**[Wayfarer’s Journal](wiki:mods/wayfarer-s-journal)** is the resource pack that gives the quest book its leather-and-brass look.

## See also {#see-also}

- [The Quest Book](wiki:quest-book) - how the book is built
- [Play with Friends](wiki:multiplayer) - parties, claims and voice chat
- [Get a Server](wiki:running-a-server) - hosting Nytheria
- [Commands](wiki:commands) - every command in the pack
