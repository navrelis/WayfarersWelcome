# tools/art: GUI art, background, wordmark, brand icon, brand mark and bitmap font

```
py -3.12 tools/art/build_gui.py           # write all outputs
py -3.12 tools/art/build_gui.py --check   # exit 1 if any output differs from a fresh build
```

Python 3.12 (`py -3.12`) with numpy (PNGs are written by a small
zlib writer, so two runs are byte-identical). No Pillow, no extra packages, no randomness.

## Outputs (under `src/main/resources/assets/wayfarerswelcome/`, except the font)
| File | What | Source |
|---|---|---|
| `textures/gui/*.png`, `gui.json` | 3 sprites (`keycap`, `checkbox`, `checkbox_checked`), drawn procedurally in `build_gui.py` | palette from NytheriaBrand `brandkit/palette.py` |
| `textures/background.png` | 300x162 night landscape, no moon | `sources/night_scene_300x162.png` = NytheriaBrand `concepts/c2_moonlit/make.py night_scene()` (one-time export by `extract_sources.py`) |
| `textures/wordmark.png` | 319x59 NYTHERIA C2 Moonlit wordmark | byte copy of `concepts/c2_moonlit/out/wordmark_1x.png` |
| `textures/guide_icon.png` | 48x48 (16x16 art pixels at 3 texels, drawn at 16x16 GUI px at +2,+2 inside the 20x20 button): the Wayfarer's face in her hood, the icon of the square "Wayfarer's Guide" button | hand-pixelled map `GUIDE_ICON` in `build_gui.py`, in the style of the pack's `icon_bug`/`icon_wiki` (outline `#090B1A`), colours from `textures/mascot/wayfarer.png` |
| `textures/brand_mark.png` | 400x400 brand mark of the guide header (`SiteHeader`, drawn at 38x38 CSS px, area-resampled to the device size, so it stays sharp up to 400 device px): the Nytheria N on a night sky in the gold frame, the modpack's CurseForge logo. Not the mod icon | byte copy of NytheriaBrand `kit/out/logo/icon_square_400.png` (same bytes as `kit/out/curseforge/logo_400.png`) in `sources/` |
| `textures/gui/icon_button.png`, `icon_button_hover.png` | 60x60 frame of the square button (drawn at 20x20 GUI px), so it matches the pack's Discord, Wiki, Bug icon buttons | byte copies of the pack's FancyMenu `assets/nytheria/btn_square.png`, `btn_square_hover.png` (owner's art) in `sources/` |
| `textures/window_icon_16.png`, `_32`, `_48`, `_128` | the early window's title bar and taskbar icon (`EarlyWindow.ICONS`; all four go to `glfwSetWindowIcon`, so Windows takes the small one for the title bar and taskbar): the Nytheria N in the gold frame on a night sky, like `brand_mark.png`. After the hand-over the game window's icon is set by FancyMenu (the pack's `window_icon_*` setting), not by this mod | 16/32/48: `sources/icon_square_{16,32,48}.png`, the kit's native square icon with its hand-reduced N (NytheriaBrand `kit/build_core.py` `small_icon(n, 'square')`, exported by `extract_sources.py`; the kit writes square icons only from 96 px up, and an area downscale of the 128 one blurs the N). 128: byte copy of `kit/out/logo/icon_square_128.png` |
| `icon.png` (128), `icon_16.png`, `icon_32.png`, `icon_48.png` (not written by the build) | the mod icon (`fabric.mod.json` size map, mod list): the owner's own art (journal with the N, 1.1.1), placed by hand | not built: `build_gui.py` and `--check` leave these four files alone |
| `atlas.png`, `glyphs.json`, `LICENSE.txt` in `src/main/resources/wayfarerswelcome/font/` (not under `assets/`: Minecraft would parse `font/*.json` as a font definition) | bitmap font, white on transparent | monogram by datagoblin (CC0), `font_src/monogram/` |

`sources/` and `font_src/` are committed, so the build needs nothing outside this repo. `extract_sources.py`
is a one-time helper that needs the read-only `../NytheriaBrand` checkout.

## Sprite notes for the code
- Sprites with a `slice` are nine-slice `[left, top, right, bottom]`. Every nine-slice edge is **1 px wide on the
  stretch axis**, so stretching and tiling give the same picture.
- `keycap` (9x11, slice `[3,3,3,4]`): navy key, text cream, text line top at the key's top (cap height 7 fits inside).
- `checkbox`, `checkbox_checked` (10x10): navy box, brass tick (task lists).

## Font format (`font/glyphs.json`)
`{"line_height": 12, "ascent": 10, "space_advance": 3, "glyphs": {"A": {"x","y","w","h","xoff","yoff","adv"}, ...}}`

A glyph is the `w` x `h` rectangle at `x`,`y` in `atlas.png`. To draw it with the pen at `(px, lineTop)` put its top-left at
`(px + xoff, lineTop + yoff)`, then advance the pen by `adv`. The baseline is `ascent` below the line top. Capital
letters are 7 px high, lowercase x-height 5 px, descenders 2 px, accents on capitals use the top 2 rows of the line.
`line_height` 12 clears every accent; plain text looks fine at 10 or 11. Glyphs are proportional (ink width + 1).
Space (and U+00A0) has no pixels and advances `space_advance`. The atlas is 128x128.

Coverage: ASCII 32 to 126, Latin-1 U+00A1 to U+00FF (not U+00AD), plus curly single and double quotes, bullet,
ellipsis, degree, euro, en dash and em dash. monogram lacks the curly opening quotes, the closing double quote, the
bullet and the en dash; these five were added in the same style (en dash equals the hyphen).

Licence: monogram is CC0 (author's statement in `font_src/monogram/credits.txt` and on the itch.io page; the repo readme
says "CC0 monospace bitmap font"). The repo also contains an MIT `LICENSE` for its tooling. Both texts are in
`font/LICENSE.txt`, which ships in the jar.

## Previews (`preview/`, committed)
- `icon_row_preview.py` (not part of the build): the pack's Discord, Wiki, Bug buttons next to ours, normal and hovered,
  to `build/icon_row_preview_x3.png` and `_x6.png`. Needs the pack copy `.test_instances/pack` (or its assets folder as argument).
- `contact_sheet_x4.png`: every sprite at x4.
