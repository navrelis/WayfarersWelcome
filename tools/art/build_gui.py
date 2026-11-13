"""Wayfarers Welcome art build: GUI sprites, background, wordmark, brand icon, bitmap font, previews.

    py -3.12 tools/art/build_gui.py            # write everything
    py -3.12 tools/art/build_gui.py --check    # exit 1 if any output differs from a fresh build

Python 3.12 with numpy + OpenCV (cv2 only reads source PNGs). No Pillow, no randomness: two runs give
byte-identical files. Inputs are in tools/art/sources/ and tools/art/font_src/ (see README.md).
Everything is drawn at native size (1 texel = 1 Minecraft GUI pixel); the previews scale by whole numbers."""
import json
import struct
import sys
import zlib
from pathlib import Path

import cv2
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
    'P0': '#F3E2BD', 'P1': '#EAD5A9', 'P2': '#DEC392', 'P3': '#CBA977', 'PS': '#B48E5F', 'PW': '#FFF6DE',
    'LO': '#090B1A', 'L0': '#11152E', 'L1': '#1A2042', 'L2': '#232A55', 'L3': '#2A3261', 'L4': '#3A4586',
    'ST': '#C9B080', 'STd': '#8E7A58',
    'BO': '#3E1E0C', 'BD': '#92501F', 'BB': '#E0A324', 'BH': '#FFD852', 'BW': '#FFF0B0',
    'E0': '#7A2410', 'E1': '#B33A1E', 'E2': '#E2622B', 'E3': '#FF9A3C',
    'PL': '#BC71C2', 'PLn': '#AB5EA3', 'PLd': '#7B3148', 'PLo': '#3A1424', 'PLm': '#9A4E8C', 'PLh': '#E2A6E0',
    'N3': '#212850', 'N4': '#2A3261', 'N6': '#5563A6',
    # status greens (only the RAM "ok" icon; the Wayfarer palette has none)
    'GO': '#1F4A2A', 'GD': '#3C8A45', 'GB': '#62B65A', 'GH': '#A4DC8C',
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


def read_png(path):
    bgr = cv2.imread(str(path), cv2.IMREAD_UNCHANGED)
    return np.ascontiguousarray(bgr[:, :, [2, 1, 0, 3]])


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
CAP = [  # brass corner cap, top-left, 8x8. ' ' transparent, '.' leave the leather under it
    [' ', 'BO', 'BO', 'BO', 'BO', 'BO', 'BO', 'BO'],
    ['BO', 'BH', 'BH', 'BH', 'BH', 'BH', 'BH', 'BO'],
    ['BO', 'BH', 'BW', 'BB', 'BB', 'BD', 'BO', '.'],
    ['BO', 'BH', 'BB', 'BB', 'BD', 'BO', '.', '.'],
    ['BO', 'BH', 'BB', 'BD', 'BO', '.', '.', '.'],
    ['BO', 'BH', 'BD', 'BO', '.', '.', '.', '.'],
    ['BO', 'BH', 'BO', '.', '.', '.', '.', '.'],
    ['BO', 'BO', '.', '.', '.', '.', '.', '.'],
]
FR_TOP = ['LO', 'L4', 'L3', 'L2', 'ST', 'L2', 'L1', 'L0']     # outer -> inner
FR_LEFT = FR_TOP
FR_BOTTOM = ['LO', 'L0', 'L1', 'L1', 'STd', 'L1', 'L1', 'L0']
FR_RIGHT = ['LO', 'L0', 'L1', 'L2', 'STd', 'L2', 'L1', 'L0']


def sprite_frame():
    n = 17
    im = Img(n, n)
    for y in range(n):
        for x in range(n):
            dl, dt, dr, db = edge_dist(x, y, n, n)
            d = min(dl, dt, dr, db)
            if d >= 8:
                continue
            if d == dt:
                k = FR_TOP[dt]
            elif d == dl:
                k = FR_LEFT[dl]
            elif d == db:
                k = FR_BOTTOM[db]
            else:
                k = FR_RIGHT[dr]
            im.set(x, y, k)
    for fx, fy in ((False, False), (True, False), (False, True), (True, True)):
        for cy in range(8):
            for cx in range(8):
                k = CAP[cy][cx]
                if k == '.':
                    continue
                x = n - 1 - cx if fx else cx
                y = n - 1 - cy if fy else cy
                if k == ' ':
                    im.clear(x, y)
                else:
                    im.set(x, y, k)
    return im


def sprite_page():
    ramp = ['PS', 'P3', 'P3', 'P2', 'P1']
    return ring(13, 13, lambda x, y, dl, dt, dr, db: ramp[min(min(dl, dt, dr, db), 5)] if min(dl, dt, dr, db) < 5 else 'P0',
                corner_clear=False)


def sprite_tab(kind):
    w, h = 20, 16
    body, hi, lo = {'normal': ('PLm', 'PL', 'PLd'), 'hover': ('PLn', 'PLh', 'PLm'),
                    'selected': ('PL', 'PLh', 'PLm')}[kind]
    im = Img(w, h)
    for y in range(h):
        t = abs(y - 7.5)
        depth = max(0, int(5.5 - t))
        right = w - 1 - depth
        for x in range(right + 1):
            if x == 0 or y == 0 or y == h - 1 or x == right:
                k = 'PLo'
            elif y == 1:
                k = hi
            elif y == h - 2:
                k = lo
            else:
                k = body
            im.set(x, y, k)
    im.clear(0, 0)
    im.clear(0, h - 1)
    if kind == 'selected':
        for y in range(1, h - 1):
            im.set(1, y, 'BH')
            im.set(2, y, 'BB' if y < h - 2 else 'BD')
    return im


def journal_button(name):
    src = read_png(SRC / name)
    cols = [0, 1, 2, 100, 197, 198, 199]
    im = Img(7, 20)
    im.a[:] = src[:, cols]
    return im


def sprite_progress_frame():
    def f(x, y, dl, dt, dr, db):
        d = min(dl, dt, dr, db)
        if d == 0:
            return 'BO'
        if d == 1:
            return 'BH' if (dt == 1 or dl == 1) else 'BD'
        return 'LO' if y == 2 else 'L0'
    return ring(6, 10, f)


def sprite_progress_fill():
    im = Img(4, 6)
    for y, k in enumerate(['BW', 'BH', 'BB', 'BB', 'BD', 'BD']):
        im.rect(0, y, 4, 1, k)
    return im


def sprite_speech():
    def f(x, y, dl, dt, dr, db):
        d = min(dl, dt, dr, db)
        return 'LO' if d == 0 else 'P2' if d == 1 else 'PW'
    return ring(12, 12, f)


def sprite_speech_tail():
    w, h = 10, 8
    im = Img(w, h)
    for y in range(h):
        f = 1 - y / (h - 1)
        left = int(round(2 * f))
        right = int(round(9 * f))
        for x in range(left, right + 1):
            edge = x == left or x == right or y == h - 1
            if y == 0:
                edge = x == left or x == right
            im.set(x, y, 'LO' if edge else 'PW')
    return im


def sprite_callout():
    def f(x, y, dl, dt, dr, db):
        if x <= 1:
            return 'PLd' if x == 0 else 'PL'
        d = min(dt, dr, db)
        return 'P3' if d == 0 else 'P2' if x == 2 or d == 1 else 'P1'
    return ring(10, 10, f)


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


def sprite_scroll_track():
    return ring(6, 8, lambda x, y, dl, dt, dr, db: 'LO' if min(dl, dt, dr, db) == 0 else 'L0')


def sprite_scroll_thumb():
    def f(x, y, dl, dt, dr, db):
        d = min(dl, dt, dr, db)
        if d == 0:
            return 'LO'
        if d == 1:
            return 'ST' if (dt == 1 or dl == 1) else 'STd'
        return 'STd'
    return ring(6, 10, f)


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


def sprite_divider():
    im = Img(11, 5)
    for ox in (0, 6):
        for y in range(5):
            for x in range(5):
                d = abs(x - 2) + abs(y - 2)
                if d <= 2:
                    im.set(ox + x, y, 'BO' if d == 2 else 'BH' if d == 0 else 'BB')
    im.set(5, 2, 'PS')
    im.set(5, 3, 'P3')
    return im


def sprite_ram(kind):
    base, hi, glyph = {'ok': ('GD', 'GB', [(2, 4), (3, 5), (4, 4), (5, 3), (6, 2)]),
                       'warn': ('BB', 'BH', [(4, 2), (4, 3), (4, 4), (4, 6)]),
                       'bad': ('E1', 'E2', [(2, 2), (3, 3), (4, 4), (5, 5), (6, 6), (6, 2), (5, 3), (3, 5), (2, 6)])}[kind]
    outline = {'ok': 'GO', 'warn': 'BO', 'bad': 'E0'}[kind]
    inside = np.zeros((9, 9), bool)
    for y in range(9):
        for x in range(9):
            inside[y, x] = (x - 4) ** 2 + (y - 4) ** 2 <= 4.3 ** 2
    im = Img(9, 9)
    for y in range(9):
        for x in range(9):
            if not inside[y, x]:
                continue
            edge = any(not (0 <= x + dx < 9 and 0 <= y + dy < 9 and inside[y + dy, x + dx])
                       for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            im.set(x, y, outline if edge else hi if y < 4 else base)
    for x, y in glyph:
        im.set(x, y, 'PW')
    return im

def masked_icon(w, h, inside, fill, outline):
    """Icon from a boolean mask: the mask's edge pixels get the outline key, the rest fill(x, y) -> key."""
    im = Img(w, h)
    for y in range(h):
        for x in range(w):
            if not inside(x, y):
                continue
            edge = any(not inside(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            im.set(x, y, outline if edge else fill(x, y))
    return im


def sprite_gear():
    """11x11 brass cog for the settings button: ring with eight teeth and a hole, lit from the top left."""
    def inside(x, y):
        if not (0 <= x < 11 and 0 <= y < 11):
            return False
        dx, dy = x - 5, y - 5
        r2 = dx * dx + dy * dy
        if r2 <= 2:
            return False
        ax, ay = abs(dx), abs(dy)
        return r2 <= 13 or (ax <= 1 and ay >= 4) or (ay <= 1 and ax >= 4) or (ax in (3, 4) and ay in (3, 4))
    return masked_icon(11, 11, inside, lambda x, y: 'BH' if x + y < 9 else 'BB' if x + y < 11 else 'BD', 'BO')


def sprite_speaker(on):
    """13x11 brass loudspeaker for the dark journal buttons: box and horn, then cream sound waves (on) or a red cross (off)."""
    def inside(x, y):
        if x < 0 or x > 6:
            return False
        lo, hi = {5: (2, 8), 6: (1, 9)}.get(x, (3, 7))
        return lo <= y <= hi
    im = masked_icon(13, 11, inside, lambda x, y: 'BH' if y <= 4 else 'BB' if y <= 6 else 'BD', 'BO')
    if on:
        for x, y in ((8, 3), (9, 4), (9, 5), (9, 6), (8, 7), (10, 2), (11, 3), (12, 4), (12, 5), (12, 6), (11, 7), (10, 8)):
            im.set(x, y, 'PW')
    else:
        for i in range(5):
            im.set(8 + i, 3 + i, 'E2')
            im.set(12 - i, 3 + i, 'E2')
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


def nine(canvas, spr, sl, x, y, w, h):
    l, t, r, b = sl
    sh, sw = spr.shape[:2]

    def axis(n, ns, a, c):
        idx = []
        for i in range(n):
            if i < a:
                idx.append(i)
            elif i >= n - c:
                idx.append(ns - (n - i))
            else:
                idx.append(a + (i - a) * (ns - a - c) // max(1, n - a - c))
        return np.array(idx)
    xs, ys = axis(w, sw, l, r), axis(h, sh, t, b)
    blit(canvas, spr[ys][:, xs], x, y)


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


def wrap(meta, s, width):
    lines, cur = [], ''
    for word in s.split(' '):
        t = (cur + ' ' + word).strip()
        if text_width(meta, t) <= width:
            cur = t
        else:
            lines.append(cur)
            cur = word
    lines.append(cur)
    return lines


def mock_screen(S, sl, atlas, meta, background, wordmark):
    W, H = 480, 270
    cv = np.zeros((H, W, 4), np.uint8)
    bg = up(background, 2)
    oy, ox = (bg.shape[0] - H) // 2, (bg.shape[1] - W) // 2
    cv[:] = bg[oy:oy + H, ox:ox + W]
    blit(cv, wordmark, (W - 319) // 2, 4)
    fx, fy, fw, fh = 96, 68, 376, 194
    nine(cv, S['frame'], sl['frame'], fx, fy, fw, fh)
    px, py, pw, ph = fx + 8, fy + 8, fw - 16, fh - 16
    nine(cv, S['page'], sl['page'], px, py, pw, ph)
    T = lambda x, y, s, k: draw_text(cv, atlas, meta, x, y, s, k)
    # ribbon tab list (left column of the page)
    tabs = ["Welcome", "About the pack", "Recommended RAM", "FPS tips", "From the author", "SMP server", "Wiki and links"]
    for i, t in enumerate(tabs):
        kind = 'tab_selected' if i == 0 else 'tab_hover' if i == 3 else 'tab'
        tx, ty, tw = px + 5, py + 8 + i * 17, 112 + (6 if i == 0 else 0)
        nine(cv, S[kind], sl[kind], tx, ty, tw, 16)
        T(tx + (7 if i == 0 else 5), ty + 4, t, 'L1' if kind == 'tab_selected' else 'PW')
    cx0 = px + 130
    cw = pw - 130 - 16
    T(cx0, py + 8, "Welcome, Wayfarer", 'PLd')
    nine(cv, S['divider'], sl['divider'], cx0, py + 21, cw, 5)
    y = py + 30
    para = "Nytheria is loading in the background. Read on while the world wakes up, or reopen this guide any time."
    for line in wrap(meta, para, cw):
        T(cx0, y, line, 'L1')
        y += meta['line_height'] - 1
    y += 3
    nine(cv, S['callout'], sl['callout'], cx0, y, cw, 27)
    for j, line in enumerate(wrap(meta, "Tip: 6 GB of RAM is a good start for Nytheria.", cw - 12)):
        T(cx0 + 8, y + 3 + j * 10, line, 'L1')
    y += 32
    T(cx0, y + 1, "Reopen the guide:", 'L1')
    kx = cx0 + text_width(meta, "Reopen the guide:") + 4
    for key_label in ("G", "Esc"):
        kw = text_width(meta, key_label) + 6
        nine(cv, S['keycap'], sl['keycap'], kx, y - 1, kw, 11)
        T(kx + 3, y - 1, key_label, 'PW')
        kx += kw + 3
    y += 14
    rx = cx0
    for kind, label in (('ram_ok', "8 GB"), ('ram_warn', "4 GB"), ('ram_bad', "2 GB")):
        blit(cv, S[kind], rx, y)
        T(rx + 12, y + 1, label, 'L1')
        rx += 12 + text_width(meta, label) + 8
    # scrollbar on the right edge of the page
    sx = px + pw - 9
    nine(cv, S['scroll_track'], sl['scroll_track'], sx, py + 8, 6, ph - 44)
    nine(cv, S['scroll_thumb'], sl['scroll_thumb'], sx, py + 10, 6, 48)
    # bottom rows: checkbox, loading bar, buttons
    blit(cv, S['checkbox_checked'], px + 8, py + 128)
    T(px + 22, py + 129, "Go to the main menu automatically once loaded", 'L1')
    T(px + 8, py + 141, "Loading Nytheria... 62%", 'L1')
    nine(cv, S['progress_frame'], sl['progress_frame'], px + 8, py + ph - 22, 150, 10)
    nine(cv, S['progress_fill'], [0, 0, 0, 0], px + 10, py + ph - 20, int(146 * 0.62), 6)
    for i, (kind, label, col) in enumerate((('button_disabled', "Continue", 'ST'), ('button', "Open wiki", 'PW'))):
        bx = px + 168 + i * 90
        nine(cv, S[kind], sl[kind], bx, py + ph - 27, 86, 20)
        T(bx + 43 - text_width(meta, label) // 2, py + ph - 21, label, col)
    # mascot slot (empty) with its speech bubble
    nine(cv, S['speech'], sl['speech'], 8, 132, 84, 52)
    blit(cv, S['speech_tail'], 18, 183)
    for j, line in enumerate(wrap(meta, "Welcome, traveller! Take your time.", 72)):
        T(14, 139 + j * 10, line, 'L1')
    for x in range(6, 90, 4):
        cv[198, x] = rgba('N6')
        cv[262, x] = rgba('N6')
    for yy in range(198, 263, 4):
        cv[yy, 6] = rgba('N6')
        cv[yy, 88] = rgba('N6')
    return up(cv, 2)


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
    S['frame'] = sprite_frame()
    S['page'] = sprite_page()
    S['tab'] = sprite_tab('normal')
    S['tab_hover'] = sprite_tab('hover')
    S['tab_selected'] = sprite_tab('selected')
    S['button'] = journal_button('journal_button.png')
    S['button_hover'] = journal_button('journal_button_highlighted.png')
    S['button_disabled'] = journal_button('journal_button_disabled.png')
    S['progress_frame'] = sprite_progress_frame()
    S['progress_fill'] = sprite_progress_fill()
    S['speech'] = sprite_speech()
    S['speech_tail'] = sprite_speech_tail()
    S['callout'] = sprite_callout()
    S['keycap'] = sprite_keycap()
    S['scroll_track'] = sprite_scroll_track()
    S['scroll_thumb'] = sprite_scroll_thumb()
    S['checkbox'] = sprite_checkbox(False)
    S['checkbox_checked'] = sprite_checkbox(True)
    S['divider'] = sprite_divider()
    S['ram_ok'] = sprite_ram('ok')
    S['ram_warn'] = sprite_ram('warn')
    S['ram_bad'] = sprite_ram('bad')
    S['gear'] = sprite_gear()
    S['speaker_on'] = sprite_speaker(True)
    S['speaker_off'] = sprite_speaker(False)
    SLICE = {'frame': [8, 8, 8, 8], 'page': [5, 5, 5, 5], 'tab': [3, 3, 6, 3], 'tab_hover': [3, 3, 6, 3],
             'tab_selected': [3, 3, 6, 3], 'button': [3, 3, 3, 3], 'button_hover': [3, 3, 3, 3],
             'button_disabled': [3, 3, 3, 3], 'progress_frame': [2, 2, 2, 2], 'speech': [4, 4, 4, 4],
             'callout': [3, 3, 3, 3], 'keycap': [3, 3, 3, 4], 'scroll_track': [2, 2, 2, 2],
             'scroll_thumb': [2, 3, 2, 3], 'divider': [5, 0, 5, 0]}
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
    # The pack's own square icon-button frame (60x60, drawn at 20x20 GUI px), so ours matches its icon row.
    out["textures/gui/icon_button.png"] = (SRC / "btn_square.png").read_bytes()
    out["textures/gui/icon_button_hover.png"] = (SRC / "btn_square_hover.png").read_bytes()
    out["icon.png"] = (SRC / "icon_circle_128.png").read_bytes()
    for size in (16, 32, 48):
        out[f"icon_{size}.png"] = (SRC / f"icon_circle_{size}.png").read_bytes()

    atlas, meta = build_font()
    font = {"atlas.png": png_bytes(atlas),
            "glyphs.json": (json.dumps(meta, indent=1, ensure_ascii=True) + "\n").encode(),
            "LICENSE.txt": font_license().encode('utf8')}

    previews = {}
    previews["contact_sheet_x4.png"] = png_bytes(contact_sheet(arrays, SLICE, atlas, meta))
    previews["mock_screen_x2.png"] = png_bytes(mock_screen(arrays, SLICE, atlas, meta,
                                                           read_png(SRC / "night_scene_300x162.png"),
                                                           read_png(SRC / "wordmark_1x.png")))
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
