---
title: Wayfarer's Welcome
slug: mod-wayfarers-welcome
section: Mods
summary: The welcome guide you read while Nytheria loads, with the Wayfarer as your small guide. What it shows, how to reopen it, its settings, and how pack makers edit its pages.
---
**Wayfarer's Welcome** turns the long first start of Nytheria into something to read. While the game loads, a small guide in the style of the journal shows pages about the pack, memory, tips and the server, with the Wayfarer as an animated guide who talks in a speech bubble. When the game is ready you press **Continue**.

You can open the same guide again at any time in game, like a small wiki.

## At a glance {#at-a-glance}

|  |  |
|---|---|
| Side | Client only. Not needed on a server, and it changes nothing in the world |
| Version | 1.0.0 |
| Needs | Minecraft 1.21.1, Fabric Loader 0.19.1 or newer, Fabric API, Java 21 |
| Made by | Navrelis |
| Licence | All rights reserved |
| Fonts | Monogram by datagoblin (CC0) and Inter by The Inter Project Authors (SIL Open Font License 1.1) |

:::note About the instance
The Wayfarer's Welcome jar is not in the development instance this wiki was checked against, so there is no instance config to compare. The values below are the mod's own defaults, which are already set up for Nytheria (the server address, the Discord link, the memory advice).
:::

## Why Nytheria has it {#why-nytheria-has-it}

A pack this size takes a while to start, and the first start is the slowest. A blank loading screen is a poor welcome. The guide gives you the things you would otherwise ask on Discord: how much memory to give the game, how to get more frames per second, what to do on the first day, and where the server and the wiki are. It also gives the story a face before you reach the first quest, because the Wayfarer is the guide from the quest book. See [The Story](wiki:the-story).

## What you see {#what-you-see}

### While the game starts {#while-the-game-starts}

1. **The early window.** Shortly after the launcher starts the game, a small window titled "Nytheria" opens with the guide (854 by 480, or the size the launcher asks for). Its progress bar is an estimate, based on how long your last starts took. The window closes when the game window opens.
2. **The guide over the boot screen.** In the game window, the same guide replaces the boot loading screen, now with the real loading bar. At the very end, while the last reload steps run and the bar sits at 99 %, the label reads "Almost there..." and a light band slides over the bar.
3. **Continue.** The **Continue** button (or [[Enter]]) stays locked until the game has fully loaded. Tick **Continue automatically** and the guide goes straight to the main menu when loading is done. That choice is saved per player and is off by default.
4. **Music.** Minecraft's menu music stays quiet while the guide is up and starts shortly after you continue.
5. **The Wayfarer.** She waves, points, reads and talks. A short intro greets you at launch, and a click skips it. She also says a greeting at the start and a short line when the game is ready (the "voice lines").

:::warning Do not close the early window by hand
Closing the early window with the window button quits the game. Leave it open until the game window appears.
:::

The early window is off on macOS. On 64-bit Windows it opens right after Fabric has found the mods, drawn without OpenGL, so graphics driver fixes such as Sodium's still apply to the game window. On other systems it opens a little later, when Minecraft starts.

### The pages {#the-pages}

The guide has a list of pages. The first start opens the **Welcome** page. Later starts open **In-game Tips**, which shows one random tip from a list.

| Page | What it is about |
|---|---|
| Welcome | A first hello |
| About the Pack | What Nytheria is: the world in numbers, the quest book and the gentler way to survive |
| Memory | How much RAM to give the game, with a live memory box |
| More FPS | Tips for a smoother frame rate: shaders, render distance, particles and more |
| Tips from the Author | A note from Navrelis with the things worth knowing first |
| First Days | The first night, the torn leaf and the first day |
| In-game Tips | A random tip each time you open it |
| The Nytheria SMP | The server address and how to join |
| Your Own Server | The hosting partner, the ports and the memory a server needs |
| Links | Wiki, Discord, troubleshooting, server and hosting |

The Memory page has a small live box that compares the memory the game really has with the advice (10 GB recommended, 8 GB minimum) and shows a green, amber or red gem.

## Open it again in game {#open-it-again-in-game}

There are three ways:

1. **The button.** A **Wayfarer's Guide** button on the title screen and in the pause menu. By default it sits just under the lowest button, as wide as that button, and never covers another button. Where a menu has a row of small square icon buttons (Discord, wiki, bug report), it becomes a square icon button with the Wayfarer's head, placed after the last icon, with the tooltip "Wayfarer's Guide". If that does not fit, it moves to the nearest free spot. With FancyMenu, the button has the identifier `wayfarerswelcome_guide_button`, so layouts can move or hide it.
2. **The key.** **Open Wayfarer's Guide** in Controls, in the category **Wayfarers Welcome**. The mod leaves it unbound, and Nytheria puts it on the [[U]] wheel: hold [[U]] and pick it. It works while no menu is open.
3. **The command.** Type `/wayfarer` in chat. It is a client command, so it works on any server.

In the in-game guide, **Close** or [[Esc]] closes it. The left and right arrow keys, or the `<` and `>` buttons, turn the page. The mouse wheel, the up and down arrows, Page Up, Page Down, Home and End scroll. The guide reopens on the page you read last.

## Settings {#settings}

Click the gear button next to the page arrows. These settings change only the guide, never Minecraft's own volume or GUI scale, and the game remembers them.

| Setting | What it does |
|---|---|
| Guide sounds | A volume slider and a mute switch for the guide's own sounds |
| Guide size | Make the guide smaller or larger, or leave it on Auto. It never grows past what fits your window |
| Mascot sounds | The soft sounds while the speech bubble types on or off |
| Voice lines | The Wayfarer's two spoken lines on or off |

The guide's volume is Minecraft's master volume times the guide's own volume, so a muted game stays muted. The guide plays its sounds through Java's own audio, because it runs before Minecraft's sound engine exists. If Java cannot open an audio line, the guide stays silent and logs one line.

## Config files (pack makers and server owners) {#config-files-pack-makers-and-server-owners}

Everything lives in `config/wayfarerswelcome/` in the game folder:

| File | What it is |
|---|---|
| `welcome.json` | Settings and variables |
| `tips.md` | The tip list |
| `pages/` | One `.md` file per page |
| `player_state.json` | Written by the mod, per player |
| `boot_timing.json` | Written by the mod, the last three boot times |

The default files ship inside the jar. They are copied **only if the `config/wayfarerswelcome/` folder does not exist**, and they are never overwritten. A mod update therefore does not change your files. To get new defaults, move your edits aside, delete the folder and start the game. If a pack ships its own folder, do not put `player_state.json` in it (it would mark the first launch as already seen) and do not ship `boot_timing.json` (it only holds times of one machine).

### welcome.json {#welcome-json}

| Key | Default | What it does |
|---|---|---|
| `early_window` | `true` | Show the early window. Always off on macOS |
| `early_window_software` | `true` | On 64-bit Windows, open the early window right after Fabric has found the mods, drawn without OpenGL. `false` opens it later, when Minecraft starts |
| `first_launch_page` | `"welcome"` | Page id shown on the first launch |
| `returning_page` | `"random_tip"` | Page id shown on later launches. `"random_tip"` opens the page with the id `ingame_tips` |
| `sfx_volume` | `0.8` | Volume of the guide's sounds, 0 to 1 |
| `variables` | see below | Values for `{name}` in pages and tips |

You can also switch the early window off with the Java argument `-Dwayfarerswelcome.early=false`. A value of the wrong type goes back to its default and a warning naming the key goes to the log. Only a file that is not valid JSON resets every setting.

Built-in variables and their defaults, which are the Nytheria values:

| Variable | Default |
|---|---|
| `server_ip` | `nytheria.modded.fun` |
| `discord` | `https://discord.gg/kSp9d7YS2a` |
| `wiki` | `https://nytheria.pages.dev` |
| `bisect_url` | `https://www.bisecthosting.com/OBCR` |
| `bisect_code` | `OBCR` |
| `ram_recommended_gb` | `10` |
| `ram_minimum_gb` | `8` |
| `author` | `Navrelis` |
| `pack_name` | `Nytheria` |
| `ram_allocated_gb` | Filled in by the mod with the memory the game really has. Do not set it |

You can add variables of your own and use `{name}` in titles, tabs, the Wayfarer's line, page bodies, link targets and tips. Write `\{` for a literal brace.

### player_state.json {#player-state-json}

| Key | What it stores |
|---|---|
| `first_launch_seen` | Set after the first boot guide. Delete the file to see the first-launch page again |
| `auto_continue` | The "Continue automatically" tick |
| `last_page` | The page you read last |
| `sfx_volume`, `sfx_muted` | Your guide volume (0 to 1, default 1) and mute |
| `guide_scale` | Guide size (0 means Auto) |
| `voice_lines` | The Wayfarer's two spoken lines, on by default |

Edits show the next time the guide opens. Three settings are read only once: `early_window` and `early_window_software` before the game starts, and `sfx_volume` when the first sound plays.

### Writing a page {#writing-a-page}

Every `.md` file in `pages/` is a page. It starts with front matter between two `---` lines:

```
---
id: memory
title: Memory
tab: Memory
order: 30
wayfarer: Give the game enough room and the road stays smooth.
mascot: point
---
# Memory
Body text here.
```

| Key | Needed | Meaning |
|---|---|---|
| `id` | yes | Letters `a-z`, digits and `_` only |
| `title` | no | Page title. Default is the id |
| `tab` | no | Label in the page list, about 12 characters at most |
| `order` | no | Whole number, lowest first |
| `wayfarer` | no | The line the Wayfarer says in her bubble, under about 110 characters |
| `mascot` | no | Animation: `idle`, `talk`, `wave`, `point`, `happy` or `read` |

A page body can use `#` and `##` headings, paragraphs, `-` bullets, `>` callouts, `**bold**`, `*italic*`, `` `L` `` keycaps, links (only `http://` and `https://`), bare URLs, `{variables}`, a `::ram-check::` line (the live memory box) and a `::tip::` line (a random tip). Tables, images, numbered lists, deeper headings and HTML are not supported and show as plain text. Keep a page to about 220 words so it can be read while loading. A file that cannot be read shows up as a page called "Broken page" with the reason, and does not stop the game.

`tips.md` holds one tip per line, each starting with `-`, under about 140 characters.

## Compatibility {#compatibility}

- **Fabric API** is required. The mod is client only.
- **FancyMenu.** The guide button works with FancyMenu layouts, see above.
- **Sodium.** The early window is drawn without OpenGL on 64-bit Windows so that Sodium's driver workarounds still apply to the game window.
- **macOS.** No early window. The guide still replaces the boot screen in the game window.

## What it builds on and credits {#what-it-builds-on-and-credits}

- **Navrelis** made the mod, the mascot, the art and the sounds.
- The Wayfarer is the guide from Nytheria Quests.
- **Monogram** pixel font by datagoblin, released as CC0. **Inter** body font by The Inter Project Authors under the SIL Open Font License 1.1, baked into bitmap atlases. Both licence texts ship in the jar.

## FAQ {#faq}

**Does it make the game load faster?** No. It gives you something to read while you wait. The guide replaces the loading screen instead of adding to it, and the early window runs on its own thread.

**Can I turn the voice off?** Yes. Click the gear button and switch **Voice lines** off. **Mascot sounds** does the same for the soft speech sounds, and you can also mute all guide sounds.

**Can I skip it?** Once the game has loaded, press Continue or [[Enter]]. To never click at all, tick **Continue automatically**.

**How do I see the first-launch page again?** Delete `config/wayfarerswelcome/player_state.json`.

**The guide button covers something on my title screen.** It is placed so that it never covers another button. With FancyMenu you can move or hide it by its identifier.

**Do I need it on a server?** No. It is client side only.

## See also {#see-also}

- [Wayfarer's Journal](wiki:mod-wayfarers-journal), the matching GUI look
- [Installation](wiki:installation) and [Performance & Shaders](wiki:performance-and-shaders) for the memory advice
- [Made for Nytheria](wiki:made-for-nytheria)
