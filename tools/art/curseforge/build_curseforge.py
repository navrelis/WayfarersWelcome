"""Wayfarers Welcome CurseForge art: project logo and description header.

    py -3.12 tools/art/curseforge/build_curseforge.py            # write both PNGs
    py -3.12 tools/art/curseforge/build_curseforge.py --check    # exit 1 if a PNG differs from a fresh build

Outputs: docs/curseforge/logo_400.png (100x100 native at x4) and docs/curseforge/desc/header_800.png
(800x248: the night scene at x4, title lettering x4, brass rule and subtitle x2).
Same conventions as tools/art/build_gui.py: Python 3.12, numpy + OpenCV (cv2 only reads the scene PNG),
PNGs written by a small zlib writer, no randomness, integer nearest-neighbour scaling only.
Style and pixel data follow the Nytheria brand kit (../NytheriaBrand, read-only): the square icon frame
and sky (kit/build_core.py square_icon), the reduced N (template T3), the plate and ledger fonts
(brandkit/fonts.py) and the brass rule with diamond (concepts/c2_moonlit/make.py ornament_rule)."""
import struct
import sys
import zlib
from pathlib import Path

import cv2
import numpy as np

sys.dont_write_bytecode = True
HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[2]
OUT_LOGO = ROOT / "docs/curseforge/logo_400.png"
OUT_HEADER = ROOT / "docs/curseforge/desc/header_800.png"
SCENE = ROOT / "tools/art/sources/night_scene_300x162.png"

# Wayfarer / Nytheria palette (same hex values as NytheriaBrand brandkit/palette.py PAL)
PAL = {
    'P0': '#F3E2BD', 'P1': '#EAD5A9', 'P2': '#DEC392', 'P3': '#CBA977', 'PS': '#B48E5F', 'PW': '#FFF6DE',
    'LO': '#090B1A', 'L0': '#11152E', 'L1': '#1A2042', 'L2': '#232A55', 'L3': '#2A3261', 'L4': '#3A4586', 'N6': '#5563A6',
    'ST': '#C9B080', 'STd': '#8E7A58',
    'BO': '#3E1E0C', 'BD': '#92501F', 'BB': '#E0A324', 'BH': '#FFD852', 'BW': '#FFF0B0',
    'SH': '#FFF4D8', 'I3': '#5C70C0', 'LAV': '#BBCEF3',
    'E1': '#B33A1E', 'E2': '#E2622B', 'E3': '#FF9A3C', 'E4': '#FFD852', 'E5': '#FFF2B8',
    'PL': '#BC71C2', 'PLd': '#7B3148', 'PLo': '#3A1424', 'PLm': '#9A4E8C', 'PLh': '#E2A6E0',
}
BAYER4 = np.array([[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]], np.float32)


def C(key):
    h = PAL.get(key, key).lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)


def canvas(w, h):
    return np.zeros((h, w, 4), np.uint8)


def rect(img, x0, y0, x1, y1, key):
    """Fill the inclusive rectangle."""
    img[y0:y1 + 1, x0:x1 + 1] = C(key)


def over(dst, src, x, y):
    """Paste src (alpha 0 or 255) onto dst at x, y."""
    h, w = src.shape[:2]
    m = src[:, :, 3] > 0
    dst[y:y + h, x:x + w][m] = src[m]


def upscale(img, k):
    return np.repeat(np.repeat(img, k, axis=0), k, axis=1)


def shift(m, dx, dy):
    """Mask moved by dx, dy (zeros shifted in)."""
    out = np.zeros_like(m)
    h, w = m.shape
    out[max(dy, 0):h + min(dy, 0), max(dx, 0):w + min(dx, 0)] = m[max(-dy, 0):h - max(dy, 0),
                                                                    max(-dx, 0):w - max(dx, 0)]
    return out


def from_map(rows, keys):
    """Pixel map (list of strings) -> RGBA; '.' is transparent."""
    img = canvas(len(rows[0]), len(rows))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                img[y, x] = C(keys[ch])
    return img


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


# ============================================================================= brand pieces
# The Nytheria N reduced to 23x30 (brand kit template T2, the owner's N on its 2:1 stair grid): o plum outline,
# e plum extrusion, w paper white, 1..5 the sunset bands cream, gold, orange, ember, red.
N_KEYS = {'o': 'PLo', 'e': 'PLd', 'w': 'PW', '1': 'E5', '2': 'E4', '3': 'E3', '4': 'E2', '5': 'E1'}
N_MAP = ("..oooooooooo..oooooooo.",
         "..oooooooooo..oooooooo.",
         "oooowwwwwwoooooowwwwooo",
         "oooo111111oooooo1111ooo",
         "oo11oo11111oooo111111oo",
         "oo11o111111wooo111111oo",
         "oo22o2222222ooo222222oo",
         "oo2222222222ooo222222oo",
         "oo2222222222wwo222222oo",
         "oo222222222222o222222oo",
         "oo333333333333o333333oo",
         "oo333333333333w333333oo",
         "oo3333333333333333333oo",
         "oo3333333333333333333oo",
         "oo444444ee44444444444oo",
         "oo444444ee44444444444oo",
         "oo444444ee44444444444oo",
         "oo444444eee4444444444oo",
         "oo555555eee5555555555oo",
         "oo555555ooe5555555555oo",
         "oo555555ooeee55555555oo",
         "oo555555ooeee55555555oo",
         "ooee555eoooeee555555eoo",
         "ooeeeeeeoooeeeeeeeeeeoo",
         "ooeeeeeeoooeeeeeeeeeeoo",
         "ooeeeeeeoooooeeeeeeeeoo",
         "ooooeeeoooooooeeeeeeooo",
         "ooooeeeooo.oooeeeeeeooo",
         "..ooooooo...oooooooooo.",
         "..ooooooo...oooooooooo.")

BRASS = {'o': 'BO', 'W': 'BW', 'H': 'BH', 'B': 'BB', 'D': 'BD'}
DIAMOND9 = ("....o....",
            "...oWo...",
            "..oWHBo..",
            ".oWHBBDo.",
            "oWHBBBDDo",
            ".oHBBDDo.",
            "..oBDDo..",
            "...oDo...",
            "....o....")
DIAMOND5 = ("..o..",
            ".oWo.",
            "oHBDo",
            ".oDo.",
            "..o..")


def vgradient(w, h, keys, edge):
    """Brand sky: flat colour bands top to bottom, band borders mixed with a Bayer 4x4 pattern."""
    cols = np.array([C(k) for k in keys], np.uint8)
    n = len(cols)
    q = (np.arange(h, dtype=np.float32) + 0.5) / h * n - 0.5
    i0 = np.floor(q).astype(int)
    t = q - i0
    thr = (np.tile(BAYER4, (-(-h // 4), -(-w // 4)))[:h, :w] + 0.5) / 16.0
    tt = np.clip((t - 0.5) / edge + 0.5, 0.0, 1.0)
    use_next = tt[:, None] > thr
    lo = cols[np.clip(i0, 0, n - 1)]
    hi = cols[np.clip(i0 + 1, 0, n - 1)]
    return np.where(use_next[:, :, None], hi[:, None, :], lo[:, None, :]).astype(np.uint8)


def brass_cap(img, ox, oy, sx, sy, cap, outline_edges):
    """Right-triangle brass corner with its right angle at (ox, oy), growing by sx, sy. With outline_edges
    the two legs are BO too (a cap that sits on an object's outline corner)."""
    for dy in range(cap):
        for dx in range(cap - dy):
            s = dx + dy
            if s == cap - 1 or (outline_edges and (dx == 0 or dy == 0)):
                k = 'BO'
            elif s <= (3 if outline_edges else 1):
                k = 'BW'
            elif s <= (4 if outline_edges else max(2, cap // 3)):
                k = 'BH'
            elif s >= cap - 2:
                k = 'BD'
            else:
                k = 'BB'
            img[oy + sy * dy, ox + sx * dx] = C(k)


def rule(w, dia, gap, studs):
    """Brass rule (BH top, BB middle, BO bottom) across w px with a brass diamond in the middle."""
    d = from_map(dia, BRASS)
    h = d.shape[0]
    img = canvas(w, h)
    y = h // 2
    img[y, :] = C('BB')
    img[y - 1, 1:w - 1] = C('BH')
    img[y + 1, :] = C('BO')
    img[y, 0] = img[y, w - 1] = C('BD')
    cx = w // 2
    img[y - 1:y + 2, cx - h // 2 - gap:cx + h // 2 + gap + 1] = 0
    over(img, d, cx - h // 2, 0)
    if studs:
        for dx in (-gap - h // 2 + 1, gap + h // 2 - 1):
            img[y, cx + dx] = C('BW')
            img[y - 1, cx + dx] = C('BH')
            img[y + 1, cx + dx] = C('BD')
    return img


# ============================================================================= logo
N = 100                                    # native grid, x4 -> 400
FRAME = 4                                  # frame thickness (brand square icon at n >= 96)
# hand-placed stars in the open sky around the journal: (x, y, big)
STARS = ((12, 21, True), (9, 38, False), (18, 53, False), (13, 68, True), (21, 9, False), (40, 7, False),
         (61, 7, True), (79, 9, False), (86, 22, True), (91, 37, False), (83, 52, False), (88, 65, True),
         (19, 30, False), (80, 34, False))
# journal front cover, inclusive; the page block and back board sit 4 px further right and down
CX0, CY0, CX1, CY1 = 27, 12, 70, 77
DEPTH = 4


def logo_background():
    """Brand square icon at n = 100: night sky with dither, two dark hills with a lavender-blue rim,
    brass frame along the edge with corner caps. Returns (img, mask of free sky)."""
    img = canvas(N, N)
    img[:] = vgradient(N, N, ('LO', 'L0', 'L1', 'L2', 'L3'), 0.7)
    yy, xx = np.mgrid[:N, :N]
    hy = np.round(N * 0.905 - N * 0.035 * np.exp(-((xx - N * 0.62) / (N * 0.22)) ** 2)
                  - N * 0.02 * np.exp(-((xx - N * 0.16) / (N * 0.12)) ** 2)).astype(int)
    ground = yy >= hy
    img[ground] = C('LO')
    rim = ground & ~shift(ground, 0, 1)
    img[rim & (xx < N * 0.55)] = C('L3')
    img[rim & (xx >= N * 0.55)] = C('L2')
    free = ~ground
    free[:FRAME + 1] = free[-FRAME - 1:] = False
    free[:, :FRAME + 1] = free[:, -FRAME - 1:] = False
    return img, free


def logo_frame(img):
    layers = [('BO', 'BO'), ('BH', 'BB'), ('BB', 'BD'), ('BO', 'BO')]
    for o, (kl, kd) in enumerate(layers):
        x0, x1, y0, y1 = o, N - 1 - o, o, N - 1 - o
        img[y0, x0:x1 + 1] = C(kl)
        img[y0:y1 + 1, x0] = C(kl)
        img[y1, x0 + 1:x1 + 1] = C(kd)
        img[y0 + 1:y1 + 1, x1] = C(kd)
    cap = max(5, int(round(N * 0.085)))
    for cx, cy, sx, sy in ((FRAME, FRAME, 1, 1), (N - 1 - FRAME, FRAME, -1, 1), (FRAME, N - 1 - FRAME, 1, -1),
                           (N - 1 - FRAME, N - 1 - FRAME, -1, -1)):
        brass_cap(img, cx, cy, sx, sy, cap, False)


def put_stars(img, free):
    for x, y, big in STARS:
        if not free[y, x]:
            continue
        img[y, x] = C('SH') if big else C('LAV')
        if big:
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                if free[y + dy, x + dx]:
                    img[y + dy, x + dx] = C('I3')


def journal(img):
    """The guide's journal: navy leather cover with a spine hinge, gold stitching, brass corners, cream page
    block and back board to the lower right, plum ribbon bookmark, the Nytheria N and a brass rule."""
    d = DEPTH
    # drop shadow of the whole book onto the sky
    rect(img, CX0 + 1, CY0 + 1, CX1 + d + 2, CY1 + d + 2, 'LO')
    # back board (outline, board) and page block between back board and cover
    rect(img, CX0 - 1 + d, CY0 - 1 + d, CX1 + 1 + d, CY1 + 1 + d, 'LO')
    rect(img, CX0 + d, CY0 + d, CX1 + d, CY1 + d, 'L1')
    rect(img, CX0 + 1, CY0 + 1, CX1 + d - 1, CY1 + d - 1, 'P1')
    for x in range(CX1 + 2, CX1 + d):                         # fore edge: leaves, lit to the left
        for y in range(CY0 + 2, CY1 + d):
            img[y, x] = C('P0' if x == CX1 + 2 else 'P2')
            if (y + x) % 3 == 0:
                img[y, x] = C('P3' if x == CX1 + 2 else 'PS')
    for y in range(CY1 + 2, CY1 + d):                         # bottom edge of the leaves, in shade
        for x in range(CX0 + 2, CX1 + d):
            img[y, x] = C('P2' if y == CY1 + 2 else 'P3')
            if (x + y) % 3 == 0:
                img[y, x] = C('PS')
    ribbon(img)
    # front cover
    rect(img, CX0 - 1, CY0 - 1, CX1 + 1, CY1 + 1, 'LO')
    rect(img, CX0, CY0, CX1, CY1, 'L4')
    for y in range(CY0, CY1 + 1):                             # leather grain
        for x in range(CX0, CX1 + 1):
            if (x * 7 + y * 13) % 23 == 0:
                img[y, x] = C('L3')
            elif (x * 11 + y * 5) % 37 == 0:
                img[y, x] = C('N6')
    rect(img, CX0, CY0, CX1, CY0, 'N6')                       # lit top and left, shaded right and bottom
    rect(img, CX0, CY0, CX0, CY1, 'N6')
    rect(img, CX1, CY0 + 1, CX1, CY1, 'L3')
    rect(img, CX0 + 1, CY1, CX1, CY1, 'L3')
    hinge = CX0 + 5                                           # spine hinge: groove with a lit lip
    rect(img, CX0 + 1, CY0 + 1, hinge - 1, CY1 - 1, 'L3')
    rect(img, hinge, CY0 + 1, hinge, CY1 - 1, 'L1')
    rect(img, hinge + 1, CY0 + 1, hinge + 1, CY1 - 1, 'N6')
    # gold stitching: dashes 2 on, 1 off, around the face of the cover
    sx0, sy0, sx1, sy1 = hinge + 3, CY0 + 3, CX1 - 3, CY1 - 3
    path = ([(x, sy0) for x in range(sx0, sx1)] + [(sx1, y) for y in range(sy0, sy1)]
            + [(x, sy1) for x in range(sx1, sx0, -1)] + [(sx0, y) for y in range(sy1, sy0, -1)])
    for i, (x, y) in enumerate(path):
        if i % 3 != 2:
            img[y, x] = C('ST')
    # brass corners on the cover outline
    for ox, oy, sx, sy in ((CX0 - 1, CY0 - 1, 1, 1), (CX1 + 1, CY0 - 1, -1, 1), (CX0 - 1, CY1 + 1, 1, -1),
                           (CX1 + 1, CY1 + 1, -1, -1)):
        brass_cap(img, ox, oy, sx, sy, 9, True)
    # the N (with a one-pixel shadow) and a small brass rule under it, centred on the stitched face
    n_img = from_map(N_MAP, N_KEYS)
    r = rule(23, DIAMOND5, 1, False)
    fx = (sx0 + sx1 + 1) // 2
    total = n_img.shape[0] + 3 + r.shape[0]
    ny = (sy0 + sy1 + 1 - total) // 2
    nx = fx - n_img.shape[1] // 2
    sh = canvas(*n_img.shape[1::-1])
    sh[n_img[:, :, 3] > 0] = C('LO')
    over(img, sh, nx + 1, ny + 1)
    over(img, n_img, nx, ny)
    over(img, r, fx - r.shape[1] // 2, ny + n_img.shape[0] + 3)


RIBBON = ("oHPPPMo.",
          "oHPPPMo.",
          "oHPPPMo.",
          "oHPPPMo.",
          "oHPPPMo.",
          "oHPPPMo.",
          ".oHPPPMo",
          ".oHPPPMo",
          ".oHPPPMo",
          ".oHPPPMo",
          ".oHPPPMo",
          ".oHPPMMo",
          ".oHPoPMo",
          ".oHo.oMo",
          ".oo...oo")
RIBBON_KEYS = {'o': 'PLo', 'H': 'PLh', 'P': 'PL', 'M': 'PLm'}


def ribbon(img):
    """Plum bookmark hanging out of the bottom of the page block, a small drape step and a swallowtail."""
    over(img, from_map(RIBBON, RIBBON_KEYS), CX1 - 16, CY1 + 1)


def build_logo():
    img, free = logo_background()
    book = np.zeros((N, N), bool)
    book[CY0 - 2:CY1 + DEPTH + 4, CX0 - 2:CX1 + DEPTH + 4] = True
    free &= ~book
    put_stars(img, free)
    journal(img)
    logo_frame(img)
    img[:, :, 3] = 255
    return upscale(img, 4)


# ============================================================================= header
PLATE_H = 12
_P = {
    'W': ["##........##", "##........##", "##........##", "##........##", "##........##", "##...##...##",
          "##...##...##", "##...##...##", "##...##...##", "##...##...##", "###.####.###", ".####..####."],
    'M': [".####..####.", "###.####.###", "##...##...##", "##...##...##", "##...##...##", "##...##...##",
          "##...##...##", "##........##", "##........##", "##........##", "##........##", "##........##"],
    'A': [".######.", "########", "##....##", "##....##", "##....##", "########",
          "########", "##....##", "##....##", "##....##", "##....##", "##....##"],
    'Y': ["##....##", "##....##", "##....##", "##....##", "###..###", ".######.",
          "..####..", "...##...", "...##...", "...##...", "...##...", "...##..."],
    'S': [".######.", "########", "##......", "##......", "#######.", ".#######",
          "......##", "......##", "......##", "......##", "########", ".######."],
}


def _build(w, rects):
    g = [['.'] * w for _ in range(PLATE_H)]
    for x0, y0, x1, y1 in rects:
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                g[y][x] = '#'
    return [''.join(r) for r in g]


_P['E'] = _build(8, [(0, 0, 1, 11), (0, 0, 7, 1), (0, 5, 5, 6), (0, 10, 7, 11)])
_P['F'] = _build(8, [(0, 0, 1, 11), (0, 0, 7, 1), (0, 5, 5, 6)])
_P['L'] = _build(8, [(0, 0, 1, 11), (0, 10, 7, 11)])
_P['O'] = _build(8, [(1, 0, 6, 0), (0, 1, 7, 1), (0, 2, 1, 9), (6, 2, 7, 9), (0, 10, 7, 10), (1, 11, 6, 11)])
_P['C'] = _build(8, [(1, 0, 6, 0), (0, 1, 7, 1), (0, 2, 1, 9), (0, 10, 7, 10), (1, 11, 6, 11)])
_P['R'] = _build(8, [(0, 0, 1, 11), (0, 0, 5, 1), (6, 2, 7, 4), (0, 5, 5, 6), (4, 7, 5, 8), (6, 9, 7, 11)])

# ledger: the brand's small text face (7 rows plus one descender row)
_S = {
    'A': [".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"],
    'N': ["#...#", "##..#", "#.#.#", "#..##", "#...#", "#...#", "#...#"],
    'a': [".....", ".....", ".###.", "....#", ".####", "#...#", ".####"],
    'c': [".....", ".....", ".###.", "#...#", "#....", "#...#", ".###."],
    'd': ["....#", "....#", ".##.#", "#..##", "#...#", "#...#", ".####"],
    'e': [".....", ".....", ".###.", "#...#", "#####", "#....", ".####"],
    'f': ["..##", ".#..", "####", ".#..", ".#..", ".#..", ".#.."],
    'g': [".....", ".....", ".####", "#...#", "#...#", ".####", "....#", "####."],
    'h': ["#....", "#....", "#.##.", "##..#", "#...#", "#...#", "#...#"],
    'i': ["#", ".", "#", "#", "#", "#", "#"],
    'k': ["#...", "#...", "#..#", "#.#.", "##..", "#.#.", "#..#"],
    'l': ["#.", "#.", "#.", "#.", "#.", "#.", ".#"],
    'm': [".....", ".....", "##.#.", "#.#.#", "#.#.#", "#...#", "#...#"],
    'o': [".....", ".....", ".###.", "#...#", "#...#", "#...#", ".###."],
    'p': [".....", ".....", "#.##.", "##..#", "#...#", "####.", "#....", "#...."],
    'r': [".....", ".....", "#.##.", "##..#", "#....", "#....", "#...."],
    't': [".#.", ".#.", "###", ".#.", ".#.", ".#.", "..#"],
    'u': [".....", ".....", "#...#", "#...#", "#...#", "#...#", ".####"],
    'w': [".....", ".....", "#...#", "#...#", "#.#.#", "#.#.#", ".####"],
    'y': [".....", ".....", "#...#", "#...#", "#...#", ".####", "....#", "####."],
}


def text_mask(s, glyphs, h, space, spacing):
    cols = []
    for i, ch in enumerate(s):
        if ch == ' ':
            cols.append(np.zeros((h, space), bool))
        else:
            rows = glyphs[ch]
            rows = rows + ['.' * len(rows[0])] * (h - len(rows))
            cols.append(np.array([[c == '#' for c in r] for r in rows], bool))
        if i != len(s) - 1:
            cols.append(np.zeros((h, spacing), bool))
    return np.concatenate(cols, axis=1)


def title(s):
    """Plate lettering in the colours of the NYTHERIA wordmark: cream, gold, orange, ember, red bands,
    paper-white catch light on top edges, plum extrusion 2 px deep, dark plum outline."""
    m = text_mask(s, _P, PLATE_H, 4, 2)
    h, w = m.shape
    depth, pad = 2, 1
    big = np.zeros((h + depth + 2 * pad, w + 2 * pad), bool)
    big[pad:pad + h, pad:pad + w] = m
    ext = np.zeros_like(big)
    for d in range(1, depth + 1):
        ext |= shift(big, 0, d)
    ext &= ~big
    solid = big | ext
    outline = np.zeros_like(solid)
    for dx in (-1, 0, 1):
        for dy in (-1, 0, 1):
            outline |= shift(solid, dx, dy)
    outline &= ~solid
    img = canvas(big.shape[1], big.shape[0])
    img[outline] = C('PLo')
    img[ext] = C('PLd')
    fill = ('E5', 'E4', 'E3', 'E2', 'E1')
    for y in range(pad, pad + h):
        img[y][big[y]] = C(fill[(y - pad) * len(fill) // h])
    img[big & ~shift(big, 0, 1)] = C('PW')
    return img


def subtitle(s):
    """Ledger text in cream with a hard 1 px shadow."""
    m = text_mask(s, _S, 8, 3, 1)
    h, w = m.shape
    img = canvas(w + 1, h + 1)
    img[1:, 1:][m] = C('LO')
    img[:h, :w][m] = C('P0')
    return img


def darken(img, cx, cy, rx, ry, palette):
    """Calm the scene behind the lettering: inside an ellipse (soft dithered rim) every colour moves to the
    nearest darker colour of the scene's own palette."""
    pal = np.array(sorted(palette), np.int32)
    luma = pal @ np.array([299, 587, 114])
    lo = np.array(C('LO')[:3])
    step = {}
    for c, l in zip(pal, luma):
        target = c * 0.6 + lo * 0.4
        cand = [(np.abs(p - target).sum(), tuple(p)) for p, pl in zip(pal, luma) if pl < l]
        step[tuple(c)] = min(cand)[1] if cand else tuple(c)
    h, w = img.shape[:2]
    yy, xx = np.mgrid[:h, :w]
    d = ((xx + 0.5 - cx) / rx) ** 2 + ((yy + 0.5 - cy) / ry) ** 2
    thr = (np.tile(BAYER4, (-(-h // 4), -(-w // 4)))[:h, :w] + 0.5) / 16.0
    hit = np.clip((1.0 - d) / 0.35, 0.0, 1.0) > thr
    out = img.copy()
    for y, x in zip(*np.nonzero(hit)):
        out[y, x, :3] = step[tuple(int(v) for v in img[y, x, :3])]
    return out


HEADER_W, HEADER_H, HEADER_K = 800, 248, 4
SCENE_X, SCENE_Y = 50, 32                  # crop of the 300x162 scene (native), as in the brand header


def build_header():
    scene = read_png(SCENE)
    nw, nh = HEADER_W // HEADER_K, HEADER_H // HEADER_K
    bg = scene[SCENE_Y:SCENE_Y + nh, SCENE_X:SCENE_X + nw].copy()
    bg[:, :, 3] = 255
    palette = {tuple(int(v) for v in c) for c in bg[:, :, :3].reshape(-1, 3)}
    t = upscale(title("WAYFARERS WELCOME"), 4)
    sub = upscale(subtitle("A welcome guide for the Nytheria modpack"), 2)
    r = upscale(rule(t.shape[1] // 2, DIAMOND9, 9, True), 2)
    gap1, gap2 = 10, 14
    total = t.shape[0] + gap1 + r.shape[0] + gap2 + sub.shape[0]
    y0 = (HEADER_H - total) // 2
    bg = darken(bg, nw / 2, (y0 + total / 2) / HEADER_K, nw * 0.72, total / HEADER_K * 0.9, palette)
    img = upscale(bg, HEADER_K)
    over(img, t, (HEADER_W - t.shape[1]) // 2, y0)
    y = y0 + t.shape[0] + gap1
    over(img, r, (HEADER_W - r.shape[1]) // 2, y)
    y += r.shape[0] + gap2
    over(img, sub, (HEADER_W - sub.shape[1]) // 2, y)
    return img


# ============================================================================= main
def build():
    return {OUT_LOGO: png_bytes(build_logo()), OUT_HEADER: png_bytes(build_header())}


def main():
    files = build()
    if '--check' in sys.argv:
        bad = [p for p, b in files.items() if not p.is_file() or p.read_bytes() != b]
        for p in bad:
            print("DIFFERS:", p)
        print("check failed" if bad else f"check ok ({len(files)} files)")
        return 1 if bad else 0
    for p, b in files.items():
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_bytes(b)
        print("wrote", p.relative_to(ROOT))
    return 0


if __name__ == '__main__':
    sys.exit(main())
