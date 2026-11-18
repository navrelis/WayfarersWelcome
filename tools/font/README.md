# tools/font: the guide's body font

`BakeBodyFont.java` bakes Inter (SIL OFL 1.1, `source/OFL-Inter.txt`) into antialiased bitmap atlases. JDK only (Java2D), no other dependencies.

`source/Inter-Text.ttf` and `source/Inter-Display.ttf` are static weight-400 instances of the website's `inter-var.woff2` at optical
size 14 and 32, with the site's `font-feature-settings: "cv11", "ss01"` applied to the cmap (`py -3.12 tools/font/make_inter_instances.py`;
tools-only dependencies: `pip install fonttools brotli`). Shapes and kerning come from the text instance; the master also stores the
display instance's advances (`adv_display`), and `ui/Face` interpolates the advances for each CSS size like Chrome's
`font-optical-sizing: auto`. Every master carries the font's kerning pairs (`kerning`, applied by `ui/Font`), so text is as wide as on
the site (checked against Chrome by `FaceWidthTest`, within 0.5 %).

```
java tools/font/BakeBodyFont.java            # writes src/main/resources/wayfarerswelcome/font/body/
java tools/font/BakeBodyFont.java --check    # exits 1 unless the committed files are byte-identical
```

Run it from the repository root. The output depends only on the TTF and the JDK's Java2D (outline filling with
antialiasing; no system fonts, no hinting), so the same JDK version gives the same bytes.

## Font roles

| Text | Font |
|---|---|
| Page headings (all levels), tab ribbons, button labels (`Continue`, `<`, `>`), wordmark fallback | pixel font (monogram, `font/atlas.png`) |
| Paragraphs, list items and bullets, callouts and the tip box, links, keycaps and code spans, speech bubble, loading label, "Continue automatically" | body font (Inter), at GUI scale 1 the pixel font |

## Output

Per GUI scale `s` from 2 to 10: `body_<s>.png` (white glyphs, alpha = coverage) and `body_<s>.json` (same keys as the
pixel font's `glyphs.json`, all values in screen pixels at that scale, plus `scale`, `size`, `underline_offset`,
`underline_thickness`; `ascent` is the baseline below the line top). `adv` is a multiple of 1/64 pixel. `OFL.txt` is the
licence and ships in the jar.

The guide picks the face for its GUI scale (`Assets.body`), so one atlas texel is one screen pixel; every glyph starts on
a whole screen pixel (`Font.draw`). Above scale 10 the scale 10 face is scaled up; at scale 1 (windows smaller than
800x480) the pixel font is used, because Inter at 9 pixels is too small to read.

| Scale | Size (px) | x-height (px) | Line (px) | Baseline (px from line top) |
|---|---|---|---|---|
| 2 | 18.31 | 10 | 24 | 19 |
| 3 | 27.48 | 15 | 36 | 28 |
| 4 | 36.64 | 20 | 48 | 37 |
| 5 | 47.63 | 26 | 60 | 48 |
| 6 | 56.78 | 31 | 72 | 58 |
| 7 | 65.95 | 36 | 84 | 67 |
| 8 | 75.11 | 41 | 96 | 76 |
| 9 | 84.27 | 46 | 108 | 85 |
| 10 | 95.25 | 52 | 120 | 96 |

Choices (`BakeBodyFont.java` constants):
- Size: the x-height is a whole number of pixels, `floor(5.2 * scale)`, about the pixel font's 5 GUI pixels.
- Weight: Inter Regular (400); each outline is thickened by a 0.02 em stroke (ink only, the advances stay the font's),
  which reads about like Inter Medium and holds up better on the parchment.
- Baseline: capitals and descenders centred in the 12 GUI pixel line, then lowered until no glyph (brackets, accented
  capitals) starts above the line top, so the guide's scissors never cut a glyph.
- Characters: the pixel font's set (ASCII, Latin-1, dashes, curly quotes, bullet, ellipsis, euro). Kerning: the font's pairs.

## Display faces (wiki, Archivo)

`BakeBodyFont.java` also bakes the website's headings font, Archivo (SIL OFL 1.1, `source/OFL-Archivo.txt`), into
`font/display/<role>_<scale>.png/.json` for GUI scales 2 to 6 (`Assets.display(Assets.Display, scale)`; above 6 the scale 6 face
is scaled up, because the atlases are big: about 2.1 MB in all). The static instances `source/Archivo-<Role>.ttf` come from the
website's variable woff2 with `py -3.12 tools/font/make_archivo_instances.py` (tools-only dependencies: `pip install fonttools brotli`),
at the weights and widths its stylesheet uses.

| Role | Archivo | Size vs body | Use |
|---|---|---|---|
| TITLE | 800, width 118 | 2.8 | page title |
| H2 | 780, width 112 | 1.6 | section headings |
| H3 | 700, width 105 | 1.2 | subsections |
| NAV | 600, width 100 | 1.0 | navigation, callout titles |
| LABEL | 650, width 80 | 0.7 | table headers, small labels: lowercase letters are baked as capitals, advances include 0.12 em of letter spacing |

Line heights are whole GUI pixels (1.12 to 1.45 times the size). Characters: ASCII, Latin-1 letters, dashes, quotes, bullet,
ellipsis, euro (no Latin-1 symbols).
