# tools/art: GUI art, background, wordmark, brand icon and bitmap font

```
py -3.12 tools/art/build_gui.py           # write all outputs
py -3.12 tools/art/build_gui.py --check   # exit 1 if any output differs from a fresh build
```

Python 3.12 (`py -3.12`) with numpy and OpenCV (OpenCV only reads source PNGs; PNGs are written by a small
zlib writer, so two runs are byte-identical). No Pillow, no extra packages, no randomness.

## Outputs (under `src/main/resources/assets/wayfarerswelcome/`, except the font)
| File | What | Source |
|---|---|---|
| `textures/gui/*.png`, `gui.json` | 22 sprites, drawn procedurally in `build_gui.py` | palette from NytheriaBrand `brandkit/palette.py`; frame corner caps traced from the Wayfarer's Journal `book.png`; buttons derived from the Journal `widget/button*.png` (`sources/journal_button*.png`, owner's MIT code) |
| `textures/background.png` | 300x162 night landscape, no moon | `sources/night_scene_300x162.png` = NytheriaBrand `concepts/c2_moonlit/make.py night_scene()` (one-time export by `extract_sources.py`) |
| `textures/wordmark.png` | 319x59 NYTHERIA C2 Moonlit wordmark | byte copy of `concepts/c2_moonlit/out/wordmark_1x.png` |
| `textures/guide_icon.png` | 48x48 (16x16 art pixels at 3 texels, drawn at 16x16 GUI px at +2,+2 inside the 20x20 button): the Wayfarer's face in her hood, the icon of the square "Wayfarer's Guide" button | hand-pixelled map `GUIDE_ICON` in `build_gui.py`, in the style of the pack's `icon_bug`/`icon_wiki` (outline `#090B1A`), colours from `textures/mascot/wayfarer.png` |
| `textures/gui/icon_button.png`, `icon_button_hover.png` | 60x60 frame of the square button (drawn at 20x20 GUI px), so it matches the pack's Discord, Wiki, Bug icon buttons | byte copies of the pack's FancyMenu `assets/nytheria/btn_square.png`, `btn_square_hover.png` (owner's art) in `sources/` |
| `icon.png` (128), `icon_16.png`, `icon_32.png`, `icon_48.png` | the mod icon (`fabric.mod.json` size map) and the early window icon (all four go to `glfwSetWindowIcon`, so Windows takes the small one for the title bar and taskbar): the Nytheria N on a night disc in a brass ring | byte copies of NytheriaBrand `kit/out/logo/icon_circle_{16,32,48,128}.png` in `sources/`. The 16 px one is a hand-drawn simplified N. The earlier bare N (pack `loading_n.png`) had no backing plate and was weak at 16 to 32 px |
| `atlas.png`, `glyphs.json`, `LICENSE.txt` in `src/main/resources/wayfarerswelcome/font/` (not under `assets/`: Minecraft would parse `font/*.json` as a font definition) | bitmap font, white on transparent | monogram by datagoblin (CC0), `font_src/monogram/` |

`sources/` and `font_src/` are committed, so the build needs nothing outside this repo. `extract_sources.py`
is a one-time helper that needs the read-only `../NytheriaBrand` checkout.

## Sprite notes for the code
- Sprites with a `slice` are nine-slice `[left, top, right, bottom]`. Every nine-slice edge is **1 px wide on the
  stretch axis**, so stretching and tiling give the same picture. Gold stitching on the frame is therefore a solid
  thread line, not dashes.
- `frame` (17x17, slice 8): the binding only, centre transparent. Draw `page` in the frame's inner rect
  (frame rect inset by 8 on every side).
- `page` (13x13, slice 5): parchment with a shaded rim.
- `tab`, `tab_hover`, `tab_selected` (20x16, slice `[3,3,6,3]`): plum ribbon, swallowtail on the right; the selected
  one has a brass clasp on the left. Text colours the mod uses: `tab` cream `#FFF6DE`, `tab_hover` white, `tab_selected` ink `#2B2118`.
- `button*` (7x20, slice 3): the Journal buttons. Text: cream `#FFF6DE`; disabled `#C9B080`.
- `progress_frame` (6x10, slice 2) is a brass trough: draw `progress_fill` (plain, 4x6, uniform across x, so scale or
  tile as you like) at an inset of 2 px on all sides (bar height 10 gives a 6 px fill).
- `speech` (12x12, slice 4): cream bubble, text ink `#2B2118`. `speech_tail` (10x8, plain, tip bottom-left): draw it
  so its first row overlaps the bubble's bottom outline row (that row is interior fill between two outline pixels).
- `callout` (10x10, slice 3): note box for parchment, plum bar on the left; text ink `#2B2118`.
- `keycap` (9x11, slice `[3,3,3,4]`): navy key, text cream, text line top at the key's top (cap height 7 fits inside).
- `scroll_track` (6x8, slice 2), `scroll_thumb` (6x10, slice `[2,3,2,3]`).
- `checkbox`, `checkbox_checked` (10x10): navy box, brass tick.
- `divider` (11x5, slice `[5,0,5,0]`): rule with brass diamonds at both ends; draw it 5 px high.
- `ram_ok`, `ram_warn`, `ram_bad` (9x9): green, amber, red status gems.
- Text colours on parchment (`ui/Palette.java`): body `#2B2118`, headings and italic `#7B3148`, bold `#8C3B12`, links `#2F5D8A`.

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
- `mock_screen_x2.png`: the 480x270 guide screen at x2 with these parts, sample text in the font and an empty mascot
  slot (dotted box) bottom-left.
