# CurseForge listing: Wayfarers Welcome 1.3.0

Everything the form asks for, ready to copy. The description itself is in `description.md` (Markdown) and `description.html` (for the editor's source view).

## Project

| Field | Value |
|---|---|
| Project name | Wayfarers Welcome |
| Summary (under 100 characters) | A welcome guide with an animated Wayfarer to read while the Nytheria modpack loads. |
| Summary, short variant (under 60) | A welcome guide to read while Nytheria loads. |
| Class | Mods |
| License | All Rights Reserved |

Summary lengths: 83 and 45 characters.

### Categories

CurseForge lists these for Minecraft mods (checked on the Mods browse page on 2026-11-15). The form takes one main category and up to four more; three are relevant.

| Role | Category | Why |
|---|---|---|
| Main | Utility & QoL | A guide you can open any time, which makes the long start and the first days easier. |
| Additional | Map and Information | Its job is to show information: pages, tips and links, in game and while loading. |
| Additional | Cosmetic | It restyles the boot loading screen with the look of the Nytheria website and an animated mascot. |

Left out on purpose: Adventure and RPG (it adds no gameplay), Performance (it does not speed up loading), Server Utility (client only).

## Compatibility

| Field | Value |
|---|---|
| Minecraft version | 1.21.1 |
| Mod loader | Fabric |
| Environment | Client |
| Java version | Java 21 |

## Related projects

| Project | Relationship |
|---|---|
| Fabric API (slug `fabric-api`) | Required dependency |

## File

| Field | Value |
|---|---|
| File to upload | `build/libs/wayfarerswelcome-1.3.0.jar` (the file `.\gradlew.bat build` writes; there is no sources jar in that folder) |
| Display name | Wayfarers Welcome 1.3.0 |
| Release type | Release |

### Changelog (1.3.0)

```
- Pack makers can let the player choose a resource pack in the guide, with comparison pictures.
- The player is asked once. The choice can be changed in the guide later.
- Off unless the pack sets it up.
```

### Changelog (1.2.2)

```
- The built-in wiki is up to date with the Nytheria website, including the new and renamed mods.
- The guide pages and tips for new players are up to date: the first night, the quest book, the compasses and more.
- New Nytheria "N" in the guide header and on the loading window.
```

### Changelog (1.2.1)

```
- New mod icon.
```

### Changelog (1.2.0)

```
- Any modpack can now brand the guide from config/wayfarerswelcome/: window title, icon, logo, 15 colours, the mascot (on, off or its own) and the wiki (on, off or its own). The README explains how.
- The small loading window opens much earlier: about 30 seconds earlier in a large modpack.
- The loading bar is honest: it learns from the last boots how long the start takes, and warns you shortly before the screen goes dark while the game window takes over.
- New switch "early_window_awt" in welcome.json (Windows only, on by default). Set it to false to get the old OpenGL loading window back.
```

### Changelog (1.1.5)

```
- The small loading window opens about 30 seconds later in the start (when Minecraft itself starts, instead of right after the mod loader).
- Clicking a link in the guide now copies it to your clipboard instead of opening your browser.
- Internal cleanup.
```

### Changelog (1.1.4)

```
- The guide pages, the tips and the in-game wiki now name the new Nytheria keys. Many keys are now wheels: hold the key and pick an action.
- The guide says where to find things: hold U for the Wayfarer's Guide, hold K for shaders, hold O for overlays, and Ultimine is on the backtick key (^ on German keyboards).
- The in-game wiki has the newest website text, including the new Controls page, and 14 updated mod icons.
```

### Changelog (1.1.3)

```
- The small loading window that opens first now shows the Nytheria N logo in the title bar and taskbar, instead of the mod's own book icon.
- The Nytheria N stays in the taskbar during the whole start: after the loading window closes, the game window shows the N too, instead of Minecraft's icon. This needs the loading window to have opened, and it does not happen on macOS or Wayland. Unless another mod sets its own icon, the N stays for the whole session.
- The guide frees the pictures it has not shown for a while (it keeps the 32 most recent and loads one again when you open its page), and lets go of the boot loading screen once it is closed.
```

### Changelog (1.1.2)

```
- The guide header shows the Nytheria N logo (as on the modpack's CurseForge page) beside the NYTHERIA wordmark, instead of the mod's own book icon.
```

### Changelog (1.1.1)

```
Small patch
```

### Changelog (1.1.0)

```
Wayfarers Welcome 1.1.0, the in-game wiki.

- The whole guide now looks like the Nytheria website (nytheria.pages.dev) at the same window size, in the boot window and in game, and the book is gone. It is sized by your display scale like a browser, and the settings card has guide size steps from 75 to 150 %.
- The header has every menu of the site. A menu's name opens its first page, the arrow next to it opens the menu. On narrow windows the menus fold into one "Menu". The guide pages are in the Guide menu.
- The home page is like the site's: hero, numbers, the story beats and the footer. Offline, with all website pages and 427 mod pages.
- Search window with Ctrl+K or the search button. It finds pages, mods and sections.
- Mod pages have a details card with type, runs on, version, mod id, file and tags, and link buttons that open your browser.
- Text is drawn at the same width as in a browser.
- At boot a strip under the header shows the loading bar and the "Continue automatically" switch. Continue is the button at the top right.
- The settings are in a card under the gear button in the header.
- Links between pages are followed inside the wiki. Links to other sites open your browser.
- Go back and forward with the header arrows, Alt+Left and Alt+Right, or the mouse side buttons.
- The Wayfarer sits at the bottom right and says the summary of each page in a bubble. It hides by itself, on a click or key, or when you scroll. Click her to show it again.
- Mascot sounds are now off by default; turn them on in the settings card.
```

### Changelog (1.0.0)

```
Wayfarers Welcome 1.0.0, the first release.

- Early window: a small Nytheria window with the guide opens early in the start (not on macOS).
- The guide replaces the boot loading screen, with a real loading bar and a Continue button that unlocks when the game is ready.
- Optional "Continue automatically" to go straight to the main menu once loaded.
- The Wayfarer, a small animated mascot with a speech bubble, a short launch intro and two spoken lines.
- Pages to read while you wait: welcome, memory, FPS tips, first days, in-game tips, server and links. Later starts open on a random tip.
- Open the guide again in game from a button on the title screen and pause menu, an unbound key, or the /wayfarer command.
- Settings (gear button): guide sound volume and mute, guide size, mascot sounds on or off, voice lines on or off.
- Menu music stays off while the guide is up. The guide's sounds follow Minecraft's master volume.
```

## Gallery

Upload the images from `docs/curseforge/gallery/` in this order. Each row is the title and the one-sentence description for the form.

| File | Title | Description |
|---|---|---|
| `01_boot.png` | The guide while the game loads | The welcome guide with the Wayfarer and a loading strip takes the place of the boot loading screen. |
| `02_guide.png` | Pages to read | Pick a page from the Guide menu while you wait: memory, FPS tips, first days and more. |
| `03_settings.png` | Settings | The gear button in the header opens guide volume, mute, guide size, mascot sounds and voice lines. |

Owner screenshots, if you add them, use this pattern (replace the text in angle brackets, then delete what you do not use):

| File | Title | Description |
|---|---|---|
| `04_<what>.png` | `<Short title>` | `<One sentence about what the screenshot shows.>` |
| `05_<what>.png` | `<Short title>` | `<One sentence about what the screenshot shows.>` |
| `06_<what>.png` | `<Short title>` | `<One sentence about what the screenshot shows.>` |

Ideas: the "Wayfarer's Guide" button on the title screen, the same button in the pause menu, the in-game guide over a world.

## Upload steps

1. Create the project (class Mods), fill in name, summary, categories and license from the tables above.
2. Upload the logo `logo_400.png` in the project logo field (made by another worker, in `docs/curseforge/`).
3. Description: open the editor, paste `description.md` (Markdown mode) or `description.html` (source view). The images are paths like `desc/section_features.png`. Upload each one in the editor (they are in `docs/curseforge/desc/`, plus `header_800.png`), then replace every path with the URL the editor gives you. Check the preview at 800 px width.
4. Related projects: add Fabric API as a required dependency.
5. Gallery: add `01_boot.png`, `02_guide.png`, `03_settings.png` and any screenshots with the titles and descriptions above. Make one of them the featured image if you like.
6. File: upload `build/libs/wayfarerswelcome-1.3.0.jar`, display name "Wayfarers Welcome 1.3.0", release type Release, Minecraft 1.21.1, Fabric, Java 21, the changelog above.
7. Environment: Client. Submit for review.
