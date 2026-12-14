# Wayfarers Welcome

A client-only Fabric mod made for the Nytheria modpack (Minecraft 1.21.1, Fabric Loader 0.19.1 or newer, Fabric API, Java 21). While the pack boots, it shows a welcome guide with the Wayfarer as mascot. Players read pages while the game loads. This file is for the pack author: how to edit the pages, how to use the guide in your own pack, and how to build the mod. Nytheria's look is the default. Another pack can set its own title, icons, logo, mascot and wiki (see "Using it in your own modpack").

## What it does

1. **Early window.** A small window titled "Nytheria" (or the pack's `window_title`) shows the guide while the game loads (854x480, or the size the launcher asks for). On Windows (the default) it opens right after the mod loader, as an AWT window drawn in software: first a short splash with the logo and a bar, then the guide once the game's libraries are ready. With `"early_window_awt": false` (or `-Dwayfarerswelcome.early.awt=false`), and on Linux, it opens when Minecraft starts (after the mod loader and its preLaunch hooks) and is drawn with OpenGL. The progress bar is an estimate, based on how long the last boots took. The window closes when the game window opens. Closing it by hand quits the game. It is off on macOS. You can also switch it off with `"early_window": false` in `welcome.json` or with the Java argument `-Dwayfarerswelcome.early=false`. Its title bar and taskbar icon is the square Nytheria N, or the pack's own icons. After the hand-over the game window first gets Minecraft's own icon and right after that the same N again, so the taskbar keeps the N during the whole start. A mod that sets its own window icon later (in the Nytheria pack that is FancyMenu) wins; without such a mod the N stays for the whole session. Not on macOS or Wayland, and not when the early window was off or did not open (then Minecraft's icon stays).
2. **Guide over the boot screen.** In the game window the same guide replaces the boot loading screen, now with the real loading bar in a strip under the header. While the last reload steps run and the bar sits at 99 %, the label reads "Almost there..." and a light band slides over the bar. **Continue** (the header button, or Enter) stays locked until the game has loaded. The **Continue automatically** switch in the strip skips the wait for a click (it is saved per player and off by default). Minecraft's menu music stays quiet while the guide is up and starts shortly after you continue.
3. **Reopen in game.** Like a wiki, with the pages read again each time. Three ways:
   - A **Wayfarer's Guide** button on the title screen and in the pause menu. By default it sits just under the lowest button, as wide as that button. It never covers another button. If a pack has a row of small square icon buttons in that spot (Discord, wiki, bug report), it becomes a square icon button with the mascot's head (with another pack's mascot or none: the pack's guide icon or logo), same size as the others, placed after the last icon of that row (before the first one if there is no room), and the tooltip says "Wayfarer's Guide". If that does not work either, it moves to the nearest free spot (under another button, or above the top one). FancyMenu adds its buttons late, so the spot is worked out again every frame until a FancyMenu layout moves the button. In FancyMenu the button has the identifier `wayfarerswelcome_guide_button`, so layouts can move or hide it.
   - A key, "Open Wayfarer's Guide" in the Controls category "Wayfarers Welcome". It is unbound by default and works while no menu is open.
   - The client command `/wayfarer`.

   In the in-game guide the **Close** button or Esc closes it. Up, down, Page Up, Page Down, Home and End scroll.

4. **Website look.** The whole guide is a full-window view that looks like the Nytheria website (there is no book). The pages of `config/wayfarerswelcome/pages/` are its "Guide" section, the first one in the Menu; the arrows beside the page name step through them. The gear in the header opens the settings card. The header starts with the Nytheria N logo (the modpack's logo, `textures/brand_mark.png`, not the mod icon) and the NYTHERIA wordmark, or the pack's own logo and wordmark. The view has a header with section menus, search (with a results dropdown, Ctrl+K) and back/forward arrows, hero banners, an "On this page" list, and mod pages with a details card. By default it holds the Nytheria website pages and all 426 mod pages, bundled in the jar (`wayfarerswelcome/wiki/`). A pack can show its own wiki or none. Links between pages are followed inside the wiki; a click on a link to another site copies it to the clipboard. Back and forward also work on Alt+Left/Right and the mouse side buttons. The Wayfarer sits at the bottom right and says the page summary in a bubble; it hides by itself, on a click or key, or when you scroll, and a click on her shows it again. A pack can replace her with its own mascot or show none.

A pack can also ask the player to choose a resource pack on the first launch (`pack_choice` in `welcome.json`, see [docs/pack-choice.md](docs/pack-choice.md)). The first launch opens `first_launch_page`. Later launches open `returning_page`. In game the guide reopens on the page the player read last.

Sounds: the guide has its own small sounds (speech blips while the Wayfarer talks, a page turn, a tab tap, a tip chime). They are generated by `tools/sound/build_sfx.py`, contain no third-party audio and play through Java's own audio, not Minecraft's sound engine, because the guide runs before that engine exists. The volume is Minecraft's master volume times `sfx_volume` times the player's own volume from the guide's settings card (which also has a mute switch). If Java cannot open an audio line, the guide stays silent and logs one line.

## Where the files live

Everything is in `config/wayfarerswelcome/` inside the game instance:

```
config/wayfarerswelcome/
  welcome.json        settings and variables
  tips.md             the tip list
  pages/              one .md file per page
  player_state.json   written by the mod, per player
  boot_timing.json    written by the mod, the last 3 boot times
```

- The default files ship inside the mod jar. They are copied **only when the folder `config/wayfarerswelcome/` does not exist**. They are never overwritten. A mod update therefore does not change your files. To get new defaults, copy your edits somewhere, then delete or rename the folder and start the game.
- If your modpack ships its own `config/wayfarerswelcome/`, the jar defaults are not used. Do not ship `player_state.json`: it would mark the first launch as already seen. Do not ship `boot_timing.json` either, it only holds the times of the machine it was written on.
- `player_state.json` stores these values: `first_launch_seen` (set on the first boot guide), `auto_continue` (the Continue automatically switch), `last_page` (id of the page last opened; the in-game guide opens there again), and the guide's settings card: `sfx_volume` (0 to 1, default 0.5), `sfx_muted` (true or false, default false) and `guide_scale` (the guide size in percent, like a browser zoom: 75, 90, 100 = Auto (the display scale, default), 110, 125 or 150; never larger than the window allows; other values mean Auto) and `voice_lines` (true or false: the Wayfarer's two spoken lines in the boot guide, on by default), `mascot_sounds` (true or false: the Wayfarer's blips while her speech bubble types, off by default). The settings change only the guide, not Minecraft's volume or GUI Scale. Delete the file to see the first-launch page again. An unreadable file is ignored.
- `boot_timing.json` keeps `window_ms` (loader start to game window) and `load_ms` (game window to loaded) of the last 3 boots. The early progress bar uses them as its estimate. Delete the file to reset the estimate. An unreadable file is ignored.
- Edits show the next time the guide opens: the boot guide reads the files at each game start, the in-game guide each time it opens. Two settings are read only once: `early_window` before the game starts, and `sfx_volume` when the first sound plays.

## Page files

Every file ending in `.md` in `pages/` is a page (folders inside `pages/` are not read, and neither are hidden files whose name starts with a dot, like the `._` files macOS creates). The file name does not matter (the defaults use `<order>_<id>.md`). Pages are sorted by `order`, and ties by file name. A file starts with front matter between two `---` lines, then the body.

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
| `tab` | no | Label in the page list. Default: the title. Keep it to about 12 characters: a longer label is cut off with `..` when it does not fit. |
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
| `- item` | A bullet. The `- ` must be at the very start of the line. One level only. A line that follows without `- ` continues the bullet, so leave a blank line before the next paragraph. |
| `> text` | A callout box. Following `>` lines join into one box. |
| `**bold**` and `*italic*` | Bold and italic. They can be nested. |
| `` `L` `` | A keycap, for keys like `L`, `K` or `Left Alt`. Also used for commands like `/home`. |
| `[label](https://...)` | A link. Only `http://` and `https://` links work. A click copies the link to the clipboard and shows "Link copied to your clipboard". Nothing opens a browser. |
| `https://example.com` | A bare URL becomes a link by itself. Trailing `.` `,` `;` `:` `!` `?` `)` `'` and `"` are left out of the link. |
| `{name}` | A variable (see below). |
| `::ram-check::` | On its own line. A live memory box: allocated GB against `ram_recommended_gb` and `ram_minimum_gb`, with a green, amber or red gem. |
| `::tip::` | On its own line. A box with one random tip from `tips.md`, picked again each time the page opens. Shows nothing if there are no tips. |

An unclosed `**`, `*`, `` ` `` or `[` stays as plain text. Those are all the directives the parser knows. Any other `::name::` line is shown as normal text.

**Not supported:** `###` and deeper headings, numbered lists, nested bullets, bullets with `*`, tables, images, HTML, code blocks, strikethrough, underline and hard line breaks. They are not errors, they just appear as plain text. Keep each page to about 220 words so it can be read while loading.

## welcome.json

Unknown keys are ignored. A missing key, or an unreadable file, falls back to the default. Keep each value the type shown below (`true`/`false`, text, a number): a value of the wrong type goes back to its default on its own (the other settings stay) and a warning naming the key goes to the log. Only a file that is not valid JSON at all resets every setting.

| Key | Default | Meaning |
|---|---|---|
| `early_window` | `true` | Show the early window. Always off on macOS. |
| `early_window_awt` | `true` | Windows only: open the early window right after the mod loader, as a plain AWT window (about 30 s earlier in a large pack). `false` brings back the old OpenGL window, which opens when Minecraft starts. Also `-Dwayfarerswelcome.early.awt=false`. Read once, before the game starts. |
| `first_launch_page` | `"welcome"` | Page id shown on the first launch. Also the fallback when another page id is not found. If that is missing too, the first page is used. |
| `returning_page` | `"random_tip"` | Page id shown on later launches. `"random_tip"` opens the page with the id `ingame_tips`, whose `::tip::` shows a random tip. So keep a page with that id, or set a real page id here. |
| `sfx_volume` | `0.8` | Volume of the guide's own sounds, 0 to 1 (anything outside is clamped). It is multiplied with Minecraft's master volume from `options.txt`, so muted stays muted. `0` means no guide sounds. Read once, when the first sound plays. |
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

## Using it in your own modpack

The mod was made for Nytheria, but any pack can brand it. Everything a pack changes lives in `config/wayfarerswelcome/`. Nothing in the jar has to change.

**What ships where.** The jar holds Nytheria's defaults: the window title, the N icons and logo, the Wayfarer, the Nytheria wiki and the pages. The jar's defaults are copied into `config/wayfarerswelcome/` only when that folder does not exist. So a pack ships its own folder with its own `welcome.json`, `tips.md` and `pages/`, plus the files below. A branding setting or file you leave out falls back to Nytheria's default (pages and tips do not: only what is in the folder is shown). Branding files are read once per game start.

### Pack files

```
config/wayfarerswelcome/
  welcome.json              window_title, mascot, wiki, colors (see below)
  branding/
    icon_16.png             window and taskbar icon, 16x16
    icon_32.png             32x32
    icon_48.png             48x48
    icon_128.png            128x128
    logo.png                the square mark at the left of the header
    wordmark.png            the name image right of the logo (optional)
    guide_icon.png          the in-game icon button's picture (optional)
  mascot/                   only with "mascot": "custom"
    mascot.json             frames and animations
    mascot.png              the sprite sheet (another name via "sheet")
    voice_greeting.wav      spoken at boot start (optional)
    voice_ready.wav         spoken when loading is done (optional)
  wiki/                     only with "wiki": "custom"
    index.json, site.json, pages/, img/
```

- **Icons:** any of the four sizes is enough. They are used for the early window and the game window. If none is valid, the Nytheria N icons stay.
- **Logo and wordmark:** the logo is drawn 38x38, so make it square. The wordmark is drawn 25 px high, its width follows the image. It is left out when the window is narrow. A pack logo without a wordmark shows `pack_name` as text instead. Without a pack logo the Nytheria N and wordmark stay.
- **Guide icon:** the square icon button on the title and pause screen (see "Reopen in game"). With the Wayfarer as mascot it is always her head. With `"mascot": "none"` or `"custom"` it is `guide_icon.png`, or the header logo if that file is missing. It is shrunk to 48 px.

**Image rules.** Every image is a PNG, at most 1024x1024 px and at most 4 MB. A file that breaks a rule, or does not decode, is skipped: the default is used and the log gets one warning that names the file.

### welcome.json keys for branding

These sit at the top level of `welcome.json`, next to `early_window`. A value that is not one of the listed ones falls back to the default, with a warning in the log.

| Key | Default | Meaning |
|---|---|---|
| `window_title` | `pack_name` | Title of the early window. Missing or empty: the `pack_name` variable. |
| `mascot` | `"wayfarer"` | `"wayfarer"`: the Wayfarer. `"none"`: no mascot (see below). `"custom"`: your own mascot from `mascot/`. Without `mascot/mascot.json` this is `"none"`, with a warning. |
| `wiki` | `"bundled"` | `"bundled"`: the Nytheria wiki from the jar. `"none"`: only your guide pages. `"custom"`: your own wiki bundle in `wiki/`. Without the `wiki/` folder this is `"none"`, with a warning. |
| `colors` | none | Colour overrides, name to `"#RRGGBB"` or `"#AARRGGBB"`. The names are listed under Colours below. Unknown names are ignored with a warning. |

The `wiki` key here is not the same as the `wiki` variable inside `variables` (that one is an address, see Wiki below).

**`pack_name`** (in `variables`) names the pack in the guide. It is the fallback window title and the header text next to a pack logo without wordmark. In the wiki, a note box titled `In <pack_name>` gets the pack style, and mod pages of mods marked `"custom": true` get a `Made for <pack_name>` chip.

**Mascot `"none"`:** no figure, no speech bubble, no voice lines and no blips. The settings card hides the voice and mascot sound switches. The boot intro shows your header logo rising in the middle instead of the Wayfarer. The caption "Welcome, traveller!" stays.

**Edit the default pages.** The jar's pages talk about the Wayfarer (for example "Today she is your guide" on the welcome page), and their `wayfarer:` lines are her speech. A pack with `"mascot": "none"` or `"custom"` should rewrite them. The names "Wayfarer's Guide" (button and key) and the `/wayfarer` command stay the same for every pack.

### mascot.json

`mascot/mascot.json` uses the same format as the Wayfarer's file in the jar (`assets/wayfarerswelcome/textures/mascot/mascot.json`, a good example to copy):

```json
{
  "frame_w": 44, "frame_h": 48,
  "frames": { "idle_0": [0, 0], "idle_1": [44, 0], "talk_0": [0, 48] },
  "animations": {
    "idle": { "frames": ["idle_0", "idle_1"], "ms": [600, 600], "loop": true },
    "talk": { "frames": ["talk_0", "idle_0"], "ms": [120, 120], "loop": true }
  },
  "sheet": "mascot.png",
  "voice_lines": {
    "greeting": ["Welcome to Aurora Peaks!", "Have a look around while it loads."],
    "ready": "All set. Press Continue."
  }
}
```

| Key | Needed | Meaning |
|---|---|---|
| `frame_w`, `frame_h` | yes | Size of one frame in px, above 0. |
| `frames` | yes | Frame name to `[x, y]`, the top-left corner in the sheet. Every frame must lie inside the sheet. |
| `animations` | yes | Animation name to `frames` (list of frame names), `ms` (optional list, time per frame in ms; a frame without a value gets 100 ms) and `loop` (true or false, default false). |
| `sheet` | no | File name of the sprite sheet in `mascot/`. Default `mascot.png`. The image rules above apply. |
| `voice_lines` | no | `greeting` and `ready`: the bubble text for the two voice lines. A text or a list of parts shown one after another. Each part must fit the bubble (about 2 to 3 lines). |

Names the guide uses: `idle` (steady pose), `talk` (while the bubble types), `blink` (now and then while idle, only when the shown frame is `idle_0` or `idle_2`), `wave` then `happy` (the boot intro). The intro starts on the frame `idle_0`. A page's `mascot:` key can name any other animation of yours (the Wayfarer has `point` and `read`). A missing animation is skipped.

Voice lines: `voice_greeting.wav` plays when the boot guide starts, `voice_ready.wav` when loading is done, each once per game start. They must be WAV, 16-bit PCM, mono, 44100 Hz. A line without a WAV is not spoken. A WAV without text plays without a bubble.

A broken `mascot.json` (bad JSON, a missing key, a frame outside the sheet, an animation naming an unknown frame) or a missing or invalid sheet: no mascot, one warning. A bad WAV: only that line is dropped, with a warning.

### Wiki

With `"wiki": "custom"` the guide reads a wiki bundle from `config/wayfarerswelcome/wiki/`. The format is in `docs/wiki-format.md`: `index.json`, an optional `site.json` for the home page and footer, `pages/<slug>.md` and `img/*.png`. Paths in the bundle are relative to the `wiki/` folder. If `index.json` is missing or broken, the log gets a warning and the guide shows no wiki.

- **`variables.wiki`** is the web address of your wiki. A link to that host (for example `https://wiki.example.com/getting-started.html`) opens the matching page inside the guide. Links to other sites are copied to the clipboard.
- A guide page link to a wiki page that does not exist is shown as plain text. With `"wiki": "none"` that is every wiki link.

### Colours

Set these in `"colors"` in `welcome.json`, each as `"#RRGGBB"` or `"#AARRGGBB"`, for example `"colors": {"accent": "#4FC3B5", "link": "#8FE3D8"}`. A colour you leave out keeps Nytheria's default. Other names are ignored with a warning.

| Name | Default | What it colours |
|---|---|---|
| `background` | `#0B0E1F` | Page background and the header bar (84 % opaque). When set, also the game window's first paint (otherwise navy `#1B2340`). |
| `background_alt` | `#11152E` | Boot loading strip, page heroes without a photo, section bar, image placeholders. |
| `background_deep` | `#090B1A` | Footer, home page bands, shading over hero photos, code blocks, search backdrop. |
| `surface` | `#151A36` | Cards, tables, dropdowns, search panel, settings card. |
| `surface_raised` | `#1B2145` | Hovered and active items, table header rows, switches. |
| `surface_high` | `#232A55` | Switch hover, inline code background. |
| `line` | `#1FBBCEF3` | Hairlines and borders (stronger borders use the same colour with more alpha). |
| `text` | `#E8EBF7` | Body text, footer links, code text. |
| `text_soft` | `#C3C9E5` | Secondary text, italics, blockquotes, footer text, key hints. |
| `text_muted` | `#949DC6` | Captions, hints, table heads, footer fine print, search placeholder. |
| `heading` | `#FFF6DE` | Headings, bold text, keycap letters, text over hero photos. |
| `link` | `#FFC861` | Links (hover: a lighter shade). |
| `accent` | `#E0A324` | Heading bars, list markers, labels, loading bar, switches that are on, footer titles, selected rows, search matches. |
| `ember` | `#FF9A3C` | Call-to-action buttons: Continue and Close, home page buttons, trailer play button. |
| `quote` | `#BC71C2` | Blockquote bars and the `In <pack_name>` note box. |

- `line` should carry an alpha (`#AARRGGBB`), like the default, or borders get too strong.
- Hover, deep and bright shades follow their base colour once you set it (for example the link hover or the Continue button's hover).
- Not recoloured: the tip, note and warning callouts (their colours have a meaning) and all images: your logo, the mascot, the footer's pixel sky and `background.png`.

### Example: Aurora Peaks

A pack "Aurora Peaks" with its own logo and icons, no mascot and no wiki. `welcome.json`:

```json
{
  "early_window": true,
  "first_launch_page": "welcome",
  "returning_page": "random_tip",
  "mascot": "none",
  "wiki": "none",
  "variables": {
    "pack_name": "Aurora Peaks",
    "discord": "https://discord.gg/example",
    "wiki": "https://aurorapeaks.example.com",
    "author": "Aurora Team"
  }
}
```

Files the pack ships:

```
config/wayfarerswelcome/
  welcome.json
  tips.md
  pages/10_welcome.md       rewritten, no Wayfarer lines
  pages/70_ingame_tips.md   keeps the id ingame_tips for returning_page
  branding/icon_16.png
  branding/icon_32.png
  branding/icon_48.png
  branding/icon_128.png
  branding/logo.png
```

The header shows the Aurora logo with "Aurora Peaks" as text next to it. The in-game icon button uses the logo too. The Menu has only the Guide section.

## Build

Needs a JDK 21 or newer. The Gradle wrapper (Gradle 9.8.0) downloads everything else. The Gradle daemon here runs on JDK 25, and `build.gradle` sets `options.release = 21`, so the bytecode is Java 21, which Minecraft 1.21.1 requires.

```
.\gradlew.bat build
```

This runs the tests and writes the mod jar to `build/libs/`. Gradle also writes an `index.txt` into the jar that lists the default files, so a new file in `src/main/resources/wayfarerswelcome/defaults/` is picked up on the next build.

Art, mascot and sound are generated by scripts (Python 3.12, deterministic, no randomness between runs). Each one writes into `src/main/resources/` and has a `--check` mode that exits with 1 if the committed files differ from a fresh build:

```
py -3.12 tools/art/build_gui.py        [--check]   # GUI sprites, background, wordmark, window icons, brand mark, font (numpy, OpenCV)
py -3.12 tools/mascot/build_mascot.py  [--check]   # chibi Wayfarer sprite sheet and mascot.json (numpy, OpenCV)
py -3.12 tools/sound/build_sfx.py      [--check]   # voice blips and page, tab, tip sounds (standard library only)
```

The smooth body font (Inter) is baked by a single-file Java program, run with the JDK from the repository root (no other dependencies; details in `tools/font/README.md`):

```
java tools/font/BakeBodyFont.java      [--check]   # font/body/body_<scale>.png + .json for GUI scales 2 to 10
```

More detail is in `tools/art/README.md` and `tools/sound/README.md`. `tools/art/extract_sources.py` is a one-time helper that needs the NytheriaBrand checkout. You do not need it to build.

## Licence

All rights reserved, Navrelis. The bitmap font is monogram by datagoblin (CC0). The body font is Inter by The Inter Project Authors (SIL Open Font License 1.1), baked into bitmap atlases. Both licence texts ship in the jar (`wayfarerswelcome/font/LICENSE.txt`, `wayfarerswelcome/font/body/OFL.txt`).
