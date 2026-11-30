"""Wayfarers Welcome art build: GUI sprites, background, wordmark, brand icon, bitmap font, previews.

    py -3.12 tools/art/build_gui.py            # write everything
    py -3.12 tools/art/build_gui.py --check    # exit 1 if any output differs from a fresh build

Python 3.12 with numpy. No Pillow, no randomness: two runs give
byte-identical files. Inputs are in tools/art/sources/ and tools/art/font_src/ (see README.md).
Everything is drawn at native size (1 texel = 1 Minecraft GUI pixel); the previews scale by whole numbers."""
import json
import struct
import sys
import zlib
from pathlib import Path

import numpy as np

sys.dont_write_bytecode = True
HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
ASSETS = ROOT / "src/main/resources/assets/wayfarerswelcome"
# Outside assets/: Minecraft parses every assets/<ns>/font/*.json as a font definition and rejects upper-case paths.
FONT_OUT = ROOT / "src/main/resources/wayfarerswelcome/font"
OLD_FONT = ASSETS / "font"
SRC = HERE / "sources"
FONT_SRC = HERE / "font_src/monogram"
PREVIEW = HERE / "preview"

# Wayfarer palette (subset of NytheriaBrand brandkit/palette.py PAL, same hex values).
PAL = {
    'PW': '#FFF6DE',
    'LO': '#090B1A', 'L0': '#11152E', 'L1': '#1A2042', 'L2': '#232A55', 'L3': '#2A3261', 'L4': '#3A4586',
    'BB': '#E0A324', 'BH': '#FFD852',
}


def rgba(key):
    h = PAL.get(key, key).lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)


class Img:
    def __init__(self, w, h):
        self.w, self.h = w, h
        self.a = np.zeros((h, w, 4), np.uint8)

    def set(self, x, y, key):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.a[y, x] = rgba(key) if key else (0, 0, 0, 0)

    def clear(self, x, y):
        self.a[y, x] = 0

    def rect(self, x, y, w, h, key):
        self.a[y:y + h, x:x + w] = rgba(key)


def png_bytes(a):
    h, w, _ = a.shape
    raw = b''.join(b'\x00' + a[y].tobytes() for y in range(h))

    def chunk(t, d):
        return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
    return (b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0))
            + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b''))


# ----------------------------------------------------------------------------- nine-slice helpers
def edge_dist(x, y, w, h):
    return x, y, w - 1 - x, h - 1 - y


def ring(w, h, fn, corner_clear=True):
    """Image where fn(x, y, dl, dt, dr, db) -> palette key (or None). Outer corner pixels are cleared."""
    im = Img(w, h)
    for y in range(h):
        for x in range(w):
            k = fn(x, y, *edge_dist(x, y, w, h))
            if k:
                im.set(x, y, k)
    if corner_clear:
        for x, y in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
            im.clear(x, y)
    return im


# ----------------------------------------------------------------------------- GUI sprites
def sprite_keycap():
    w, h = 9, 11
    im = Img(w, h)
    for y in range(h):
        for x in range(w):
            if x in (0, w - 1) or y in (0, h - 1):
                k = 'LO'
            elif y == 1 or x == 1:
                k = 'L4'
            elif y == h - 2:
                k = 'L1'
            elif x == w - 2:
                k = 'L2'
            else:
                k = 'L3'
            im.set(x, y, k)
    for x, y in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        im.clear(x, y)
    return im


def sprite_checkbox(checked):
    def f(x, y, dl, dt, dr, db):
        d = min(dl, dt, dr, db)
        if d == 0:
            return 'LO'
        if d == 1:
            return 'L4' if (dt == 1 or dl == 1) else 'L2'
        return 'LO' if (dt == 2 or dl == 2) else 'L0'
    im = ring(10, 10, f)
    if checked:
        for cy, xs in enumerate(((5,), (4, 5), (0, 3, 4), (0, 1, 2, 3), (1, 2), (2,))):
            for cx in xs:
                im.set(2 + cx, 2 + cy, 'BH' if cy < 2 else 'BB')
    return im


# ----------------------------------------------------------------------------- font
FONT_CHARS = ([chr(c) for c in range(32, 127)] + [chr(c) for c in range(0xA0, 0x100) if c != 0xAD]
              + list('‘’“”•…°€–—'))
SYNTH = {  # glyphs monogram lacks (12 rows, bit 0 = left column)
    '‘': {3: 2, 4: 4}, '“': {3: 5, 4: 10}, '”': {3: 10, 4: 5},
    '•': {6: 14, 7: 14, 8: 14}, '–': {6: 31},
}


def build_font():
    src = json.loads((FONT_SRC / "monogram-bitmap.json").read_text(encoding='utf8'))
    for ch, rows in SYNTH.items():
        if ch not in src:
            src[ch] = [rows.get(i, 0) for i in range(12)]
    src[' '] = [0] * 12
    glyphs = {}
    rows_used = [i for ch in FONT_CHARS if ch != ' ' and ch != ' ' for i, r in enumerate(src[ch]) if r]
    top = min(rows_used)
    bottom = max(rows_used)
    line_height = bottom - top + 1
    cap_row = [i for i, r in enumerate(src['H']) if r]
    ascent = max(cap_row) + 1 - top  # baseline distance from the line top
    space_advance = 3
    items = []
    for ch in FONT_CHARS:
        rows = src[ch if ch != ' ' else ' ']
        pix = np.array([[(r >> b) & 1 for b in range(5)] for r in rows], bool)
        if not pix.any():
            glyphs[ch] = dict(x=0, y=0, w=0, h=0, xoff=0, yoff=0, adv=space_advance)
            continue
        ys, xs = np.where(pix)
        crop = pix[ys.min():ys.max() + 1, xs.min():xs.max() + 1]
        w = int(xs.max() - xs.min() + 1)
        items.append((ch, crop, dict(w=w, h=crop.shape[0], xoff=0, yoff=int(ys.min() - top), adv=w + 1)))
    # shelf pack into a 128 px wide atlas, 1 px padding
    items.sort(key=lambda t: (-t[1].shape[0], ord(t[0])))
    aw, x, y, shelf = 128, 1, 1, 0
    placed = []
    for ch, crop, g in items:
        if x + g['w'] + 1 > aw:
            x, y, shelf = 1, y + shelf + 1, 0
        placed.append((ch, crop, g, x, y))
        shelf = max(shelf, g['h'])
        x += g['w'] + 1
    ah = 1
    while ah < y + shelf + 1:
        ah *= 2
    atlas = np.zeros((ah, aw, 4), np.uint8)
    for ch, crop, g, px, py in placed:
        atlas[py:py + g['h'], px:px + g['w']][crop] = (255, 255, 255, 255)
        glyphs[ch] = dict(x=px, y=py, **g)
    glyphs = {ch: glyphs[ch] for ch in sorted(glyphs)}
    meta = {"line_height": line_height, "ascent": ascent, "space_advance": space_advance, "glyphs": glyphs}
    return atlas, meta


def text_width(meta, s):
    return sum(meta['glyphs'].get(c, meta['glyphs']['?'])['adv'] if c != ' ' else meta['space_advance'] for c in s)


def draw_text(canvas, atlas, meta, x, y, s, key):
    """Blit text; (x, y) is the top-left of the line box (glyph y offsets are relative to the line top)."""
    col = rgba(key)
    for c in s:
        g = meta['glyphs'].get(c) or meta['glyphs']['?']
        if g['w']:
            m = atlas[g['y']:g['y'] + g['h'], g['x']:g['x'] + g['w'], 3] > 0
            region = canvas[y + g['yoff']:y + g['yoff'] + g['h'], x + g['xoff']:x + g['xoff'] + g['w']]
            region[m] = col
        x += g['adv'] if c != ' ' else meta['space_advance']
    return x


# ----------------------------------------------------------------------------- previews
def blit(canvas, im, x, y):
    h, w = im.shape[:2]
    y0, x0 = max(0, y), max(0, x)
    y1, x1 = min(canvas.shape[0], y + h), min(canvas.shape[1], x + w)
    if y1 <= y0 or x1 <= x0:
        return
    sub = im[y0 - y:y1 - y, x0 - x:x1 - x]
    reg = canvas[y0:y1, x0:x1]
    m = sub[:, :, 3] > 0
    reg[m] = sub[m]


def up(a, k):
    return np.repeat(np.repeat(a, k, axis=0), k, axis=1)


def fill(h, w, key):
    c = np.zeros((h, w, 4), np.uint8)
    c[:] = rgba(key)
    return c


def contact_sheet(sprites, sl, atlas, meta):
    names = list(sprites)
    cells = []
    for n in names:
        im = sprites[n]
        label = n
        cw = max(im.shape[1] * 4, (text_width(meta, label) + 2) * 2) + 12
        cells.append((n, im, cw))
    width = 1100
    rows, row, x = [], [], 8
    for c in cells:
        if x + c[2] > width:
            rows.append(row)
            row, x = [], 8
        row.append(c)
        x += c[2]
    rows.append(row)
    heights = [max(c[1].shape[0] * 4 for c in r) + 40 for r in rows]
    sheet = fill(sum(heights) + 8, width, '#1B1F36')
    y = 8
    for r, hh in zip(rows, heights):
        x = 8
        for n, im, cw in r:
            blit(sheet, up(im, 4), x, y)
            lab = np.zeros((meta['line_height'] + 2, text_width(meta, n) + 2, 4), np.uint8)
            draw_text(lab, atlas, meta, 1, 1, n, 'PW')
            blit(sheet, up(lab, 2), x, y + hh - 34)
            x += cw
        y += hh
    return sheet


# The Wayfarer's face in her hood, hand-pixelled in the style of the pack's icon_bug/icon_wiki (16x16 art pixels,
# 1-pixel outline in the pack icons' outline colour, light from the top left). Colours from textures/mascot/wayfarer.png.
GUIDE_ICON_PAL = {
    'O': '#090B1A',  # outline (pack icons)
    'G': '#3F7043', 'D': '#2C5534',  # hood, lit / shade
    'H': '#FFD852', 'Y': '#E0A324', 'B': '#92501F',  # gold rim: highlight, base, shade
    'R': '#3E1E0C', 'r': '#6B4A2A',  # hair, hair light
    'S': '#EAD5A9', 's': '#DEC392',  # skin, skin shade
    'E': '#2A1608', 'P': '#CD8F9B', 'm': '#B48E5F',  # eyes, blush, mouth
}
GUIDE_ICON = (
    ".....OO.........",
    "....OGGOOOO.....",
    "...OGGGGGGGOO...",
    "..OGGGGGGGGDDO..",
    "..OGGHHYYYYGDO..",
    ".OGGHRRRRRRYDDO.",
    ".OGYRRrRRRRRYDO.",
    ".OGYRSSRSSSRYDO.",
    ".OGYSSSSSSSSYDO.",
    ".OGYSESSSSESYDO.",
    ".OGYSESSSSESBDO.",
    ".ODYPSSSSSSPBDO.",
    ".ODDYSSmmSsBDDO.",
    "..ODDYssssBDDO..",
    "...ODDYYBBDDO...",
    "....OOOOOOOO....",
)


def guide_icon():
    """48x48 icon of the square "Wayfarer's Guide" button: GUIDE_ICON at 3 texels per art pixel, like the pack's
    icon_*.png (drawn at 16x16 GUI px)."""
    assert len(GUIDE_ICON) == 16 and all(len(r) == 16 for r in GUIDE_ICON)
    a = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(GUIDE_ICON):
        for x, c in enumerate(row):
            if c != '.':
                a[y, x] = rgba(GUIDE_ICON_PAL[c])
    return up(a, 3)


# ----------------------------------------------------------------------------- build
def build():
    out = {}
    S = {}
    S['keycap'] = sprite_keycap()
    S['checkbox'] = sprite_checkbox(False)
    S['checkbox_checked'] = sprite_checkbox(True)
    SLICE = {'keycap': [3, 3, 3, 4]}
    sprites_json = {}
    arrays = {}
    for name, im in S.items():
        out[f"textures/gui/{name}.png"] = png_bytes(im.a)
        entry = {"file": f"textures/gui/{name}.png"}
        if name in SLICE:
            entry["slice"] = SLICE[name]
        sprites_json[name] = entry
        arrays[name] = im.a
    out["textures/gui/gui.json"] = (json.dumps({"sprites": sprites_json}, indent=1) + "\n").encode()

    out["textures/background.png"] = (SRC / "night_scene_300x162.png").read_bytes()
    out["textures/wordmark.png"] = (SRC / "wordmark_1x.png").read_bytes()
    out["textures/guide_icon.png"] = png_bytes(guide_icon())
    # The guide header's brand mark: the Nytheria N in the gold frame, as on CurseForge (byte copy of NytheriaBrand
    # kit/out/logo/icon_square_400.png = kit/out/curseforge/logo_400.png; the backends area-resample it to the device size).
    out["textures/brand_mark.png"] = (SRC / "icon_square_400.png").read_bytes()
    # The pack's own square icon-button frame (60x60, drawn at 20x20 GUI px), so ours matches its icon row.
    out["textures/gui/icon_button.png"] = (SRC / "btn_square.png").read_bytes()
    out["textures/gui/icon_button_hover.png"] = (SRC / "btn_square_hover.png").read_bytes()
    # The early window's title bar and taskbar icon (EarlyWindow.ICONS): the round Nytheria N, the same files the pack's
    # FancyMenu sets on the game window later (its window_icon_16/32 = kit icon_circle_16/32), so the taskbar keeps one N.
    # The mod icon (icon.png, icon_16/32/48.png) is the owner's own art, placed by hand, and is not written here.
    for size in (16, 32, 48, 128):
        out[f"textures/window_icon_{size}.png"] = (SRC / f"icon_circle_{size}.png").read_bytes()

    atlas, meta = build_font()
    font = {"atlas.png": png_bytes(atlas),
            "glyphs.json": (json.dumps(meta, indent=1, ensure_ascii=True) + "\n").encode(),
            "LICENSE.txt": font_license().encode('utf8')}

    previews = {}
    previews["contact_sheet_x4.png"] = png_bytes(contact_sheet(arrays, SLICE, atlas, meta))
    return ({str(ASSETS / k): v for k, v in out.items()} | {str(FONT_OUT / k): v for k, v in font.items()}
            | {str(PREVIEW / k): v for k, v in previews.items()})


def font_license():
    mit = (FONT_SRC / "LICENSE").read_text(encoding='utf8').strip()
    credits = (FONT_SRC / "credits.txt").read_text(encoding='utf8').strip().split('\n# SPECIAL THANKS')[0].strip()
    return ("font/atlas.png and font/glyphs.json are derived from the monogram bitmap font by Vinicius Menezio\n"
            "(datagoblin), https://datagoblin.itch.io/monogram, source https://gitlab.com/datagoblin/monogram\n\n"
            "The font is released under Creative Commons Zero 1.0 (public domain dedication,\n"
            "https://creativecommons.org/publicdomain/zero/1.0/): the author's own statement follows.\n\n"
            + credits + "\n\n"
            "The monogram repository also carries an MIT licence file (its build scripts), reproduced here as well:\n\n"
            + mit + "\n\n"
            "Changes: glyph shapes are unchanged; five missing glyphs (typographic quotes, bullet, en dash) were\n"
            "added in the same style, spacing is proportional, and the glyphs are packed into one atlas.\n")


def main():
    files = build()
    if '--check' in sys.argv:
        bad = [p for p, b in files.items() if not Path(p).is_file() or Path(p).read_bytes() != b]
        if OLD_FONT.exists():
            bad.append(f"{OLD_FONT} (old font location, must not exist)")
        for p in bad:
            print("DIFFERS:", p)
        print("check failed" if bad else f"check ok ({len(files)} files)")
        sys.exit(1 if bad else 0)
    for p, b in files.items():
        Path(p).parent.mkdir(parents=True, exist_ok=True)
        Path(p).write_bytes(b)
    print(f"wrote {len(files)} files")


if __name__ == '__main__':
    main()
