# Wayfarers Welcome

A client-only Fabric mod for the Nytheria modpack (Minecraft 1.21.1, Fabric Loader 0.19.5 or newer, Fabric API, Java 21). While the pack boots, it shows a welcome guide with the Wayfarer as mascot. Players read pages while the game loads. This file is for the pack author: how to edit the pages and how to build the mod.

## What it does

1. **Early window.** A few seconds after launch a small Nytheria window opens with the guide. The progress bar is an estimate. It closes when the game window opens. On 64-bit Windows it opens right after Fabric has found the mods, drawn without OpenGL so graphics driver fixes such as Sodium's still apply to the game window. Elsewhere it opens a little later, when Minecraft starts. It is off on macOS. You can also switch it off with `"early_window": false` in `welcome.json` or with the Java argument `-Dwayfarerswelcome.early=false`.
2. **Guide over the boot screen.** In the game window the same guide replaces the boot loading screen, now with the real loading bar. While the last reload steps run and the bar sits at 99 %, the label reads "Almost there..." and a light band slides over the bar. **Continue** stays locked until the game has loaded. Ticking **Continue automatically** skips the wait for a click (it is saved per player and off by default).
3. **Reopen in game.** Like a wiki, with the pages read again each time. Three ways: a **Wayfarer's Guide** button on the title screen and in the pause menu (it never covers another button: if a pack puts a row of small icon buttons in its spot, it becomes a square mascot icon button at the end of that row, with a tooltip; otherwise it moves to the nearest free spot), a key you can bind in Controls (unbound by default), and the client command `/wayfarer`. In FancyMenu the button has the identifier `wayfarerswelcome_guide_button`, so layouts can move or hide it. The key is in the Controls category "Wayfarers Welcome".

The first launch opens `first_launch_page`. Later launches open `returning_page`. In game the guide reopens on the page the player read last.

## Where the files live

Everything is in `config/wayfarerswelcome/` inside the game instance:

```
config/wayfarerswelcome/
  welcome.json        settings and variables
  tips.md             the tip list
  pages/              one .md file per page
  player_state.json   written by the mod, per player
```

- The default files ship inside the mod jar. They are copied **only when the folder `config/wayfarerswelcome/` does not exist**. They are never overwritten. A mod update therefore does not change your files. To get new defaults, copy your edits somewhere, then delete or rename the folder and start the game.
- If your modpack ships its own `config/wayfarerswelcome/`, the jar defaults are not used. Do not ship `player_state.json`: it would mark the first launch as already seen.
- `player_state.json` stores three values: `first_launch_seen` (set on the first boot guide), `auto_continue` (the checkbox) and `last_page` (id of the page last opened). Delete the file to see the first-launch page again. An unreadable file is ignored.
- Edits show on the next game start. The in-game guide re-reads the files each time it opens.

## Page files

Every `*.md` file in `pages/` is a page. The file name does not matter (the defaults use `<order>_<id>.md`). Pages are sorted by `order`, and ties by file name. A file starts with front matter between two `---` lines, then the body.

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
| `id` | yes | Letters `a-z`, digits and `_` only. Used by `first_launch_page` and `returning_page`. |
| `title` | no | Page title. Default: the id. |
| `tab` | no | Label in the page list. Default: the title. Keep it to 12 characters or the label is cut short. |
| `order` | no | Whole number, lowest first. Default: 0. |
| `wayfarer` | no | The line the Wayfarer says in her speech bubble. Empty means no line. Keep it under about 110 characters. |
| `mascot` | no | Animation while the page is open. Default: `idle`. |

Other keys are ignored. `title`, `tab` and `wayfarer` can use `{variables}`. `id` and `mascot` cannot.

**Mascot animations** (from `textures/mascot/mascot.json`): `idle`, `talk`, `wave`, `point`, `happy`, `read`. `wave`, `point` and `happy` play once, then she goes back to idle. `read` loops. While the bubble types she switches to `talk`. The mod also plays `blink` by itself. An unknown name is ignored and she stays idle.

A file that cannot be read (no `---` first line, no closing `---`, a bad `id`, an `order` that is not a number) does not stop the game. It shows up as a page called "Broken page" with the file name and the reason, at the end of the list.

### What a page body can contain

| Write | Result |
|---|---|
| `# Heading` and `## Heading` | Two heading levels. The space after the `#` is needed. |
| Plain lines | A paragraph. Lines that follow each other join into one paragraph. A blank line starts the next one. |
| `- item` | A bullet. One level only. A line that follows without `- ` continues the bullet. |
| `> text` | A callout box. Following `>` lines join into one box. |
| `**bold**` and `*italic*` | Bold and italic. They can be nested. |
| `` `L` `` | A keycap, for keys like `L`, `K` or `Left Alt`. Also used for commands like `/home`. |
| `[label](https://...)` | A link. Only `http://` and `https://` open. In game a confirm screen appears first. |
| `https://example.com` | A bare URL becomes a link by itself. Trailing `.` `,` `;` `:` `!` `?` and `)` are left out of the link. |
| `{name}` | A variable (see below). |
| `::ram-check::` | On its own line. A live memory box: allocated GB against `ram_recommended_gb` and `ram_minimum_gb`, with a green, amber or red gem. |
| `::tip::` | On its own line. A box with one random tip from `tips.md`, picked again each time the page opens. Shows nothing if there are no tips. |

An unclosed `**`, `*`, `` ` `` or `[` stays as plain text. Those are all the directives the parser knows. Any other `::name::` line is shown as normal text.

**Not supported:** `###` and deeper headings, numbered lists, nested bullets, bullets with `*`, tables, images, HTML, code blocks, strikethrough, underline and hard line breaks. They are not errors, they just appear as plain text. Keep each page to about 220 words so it can be read while loading.

## welcome.json

Unknown keys are ignored. A missing key, or an unreadable file, falls back to the default.

| Key | Default | Meaning |
|---|---|---|
| `early_window` | `true` | Show the early window. Always off on macOS. |
| `early_window_software` | `true` | 64-bit Windows: open the early window right after Fabric has found the mods, drawn without OpenGL. With `false` (or the Java argument `-Dwayfarerswelcome.early.software=false`) it opens later, when Minecraft starts, with OpenGL, as in earlier versions. |
| `first_launch_page` | `"welcome"` | Page id shown on the first launch. Also the fallback when another page id is not found. If that is missing too, the first page is used. |
| `returning_page` | `"random_tip"` | Page id shown on later launches. `"random_tip"` opens the page with the id `ingame_tips`, whose `::tip::` shows a random tip. So keep a page with that id, or set a real page id here. |
| `sfx_volume` | `0.8` | Volume of the guide's own sounds, 0 to 1. It is multiplied with Minecraft's master volume, so muted stays muted. `0` means no guide sounds. Read once when the game starts. |
| `variables` | see below | Values for `{name}` in pages and tips. Your values are added to the built-in ones, so you only need to list what you change. Only text, numbers and true/false values count. |

Built-in variables and defaults:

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
| `ram_allocated_gb` | The memory the game really has, with one decimal. Filled in by the mod. Do not set it yourself. |

You can add your own variables, for example `"event": "Winter Fair"`, and use `{event}` anywhere. Variables work in titles, tabs, the Wayfarer line, page bodies, link targets (`[Join]({discord})`) and tips. A name that does not exist stays as written, braces included. To print a literal `{`, write `\{`. `ram_recommended_gb` and `ram_minimum_gb` must be numbers, because `::ram-check::` compares with them (it falls back to 10 and 8 otherwise).

## tips.md

One tip per line, starting with `- `. Everything else (headings, blank lines) is ignored. Tips can use the inline syntax from the table above (bold, italic, keycaps, links, variables), but not directives. Keep each under 140 characters. Tips only appear through `::tip::` and `returning_page: "random_tip"`.

## Build

Needs a JDK 21 or newer. The Gradle wrapper (Gradle 9.8.0) downloads everything else. The Gradle daemon here runs on JDK 25, and `build.gradle` sets `options.release = 21`, so the bytecode is Java 21, which Minecraft 1.21.1 requires.

```
.\gradlew.bat build
```

This runs the tests and writes the mod jar to `build/libs/`. Gradle also writes an `index.txt` into the jar that lists the default files, so a new file in `src/main/resources/wayfarerswelcome/defaults/` is picked up on the next build.

Art, mascot and sound are generated by scripts (Python 3.12, deterministic, no randomness between runs). Each one writes into `src/main/resources/` and has a `--check` mode that exits with 1 if the committed files differ from a fresh build:

```
py -3.12 tools/art/build_gui.py        [--check]   # GUI sprites, background, wordmark, portrait, icon, font (numpy, OpenCV)
py -3.12 tools/mascot/build_mascot.py  [--check]   # chibi Wayfarer sprite sheet and mascot.json (numpy, OpenCV)
py -3.12 tools/sound/build_sfx.py      [--check]   # voice blips and page, tab, tip sounds (standard library only)
```

More detail is in `tools/art/README.md` and `tools/sound/README.md`. `tools/art/extract_sources.py` is a one-time helper that needs other Nytheria checkouts. You do not need it to build.

## Licence

All rights reserved, Navrelis. The bitmap font is monogram by datagoblin (CC0). Its licence text ships in the jar.
