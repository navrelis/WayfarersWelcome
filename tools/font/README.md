# tools/font: the guide's body font

`BakeBodyFont.java` bakes Inter (`source/Inter-VF.ttf`, SIL OFL 1.1, `source/OFL-Inter.txt`; copied from the
NytheriaBrand kit `navrelis/fonts/`) into antialiased bitmap atlases. JDK only (Java2D), no other dependencies.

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
- Weight: Inter's variable font loads as Regular in Java2D; each outline is thickened by a 0.02 em stroke (advances grow
  by the same amount), which reads about like Inter Medium and holds up better on the parchment.
- Baseline: capitals and descenders centred in the 12 GUI pixel line, then lowered until no glyph (brackets, accented
  capitals) starts above the line top, so the guide's scissors never cut a glyph.
- Characters: the pixel font's set (ASCII, Latin-1, dashes, curly quotes, bullet, ellipsis, euro). No kerning.
