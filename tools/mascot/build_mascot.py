"""Builds the chibi Wayfarer mascot sprite sheet, mascot.json and previews.

Everything is drawn in code at native 44x48 (no scaling, no images). Deterministic.

    py -3.12 tools/mascot/build_mascot.py           # write outputs
    py -3.12 tools/mascot/build_mascot.py --check   # exit 1 if outputs differ from a fresh build

Needs numpy and OpenCV only (no Pillow, so no GIF previews; strip previews instead).
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

import cv2
import numpy as np

ROOT = Path(__file__).resolve().parents[2]
TEX_DIR = ROOT / "src/main/resources/assets/wayfarerswelcome/textures/mascot"
PREVIEW_DIR = ROOT / "tools/mascot/preview"

W, H = 44, 48
COLS = 5

# Palette: the Wayfarer's portrait colours plus brand palette entries (NytheriaBrand palette.py).
PAL = {
    "OL": "#2A1608",   # outline, dark warm brown (reads on parchment and on night navy)
    "hood": "#3F7043", "hoodS": "#2C5534", "hoodH": "#4E6A2A",
    "gold": "#E0A324", "goldH": "#FFD852", "goldD": "#B8741C",
    "skin": "#EAD5A9", "skinS": "#DEC392", "skinD": "#B48E5F", "blush": "#CD8F9B",
    "hair": "#3E1E0C", "hairM": "#6B4A2A", "hairH": "#8C6A43",
    "tunic": "#4E6A2A", "plum": "#7B3148", "navy": "#1A2042", "navyL": "#2A3261",
    "boot": "#6B4A2A", "bootD": "#3E1E0C",
    "eye": "#2A1608", "white": "#FFF6DE", "tongue": "#B33A1E",
    "page": "#F3E2BD", "pageS": "#DEC392", "pageD": "#B48E5F", "ribbon": "#BC71C2",
    "glass": "#BBCEF3", "glassS": "#8A9BCB", "brass": "#E0A324", "brassD": "#92501F",
}


def rgb(key: str) -> tuple:
    h = PAL[key].lstrip("#")
    return int(h[4:6], 16), int(h[2:4], 16), int(h[0:2], 16), 255  # BGRA for OpenCV


class Canvas:
    def __init__(self):
        self.img = np.zeros((H, W, 4), np.uint8)

    def px(self, x, y, col):
        if 0 <= x < W and 0 <= y < H:
            self.img[y, x] = rgb(col)

    def paint(self, mask, col):
        self.img[mask] = rgb(col)

    def part(self, mask, col):
        """Dark outline ring (4-neighbour) around mask, then the mask in col."""
        ring = dilate(mask) & ~mask
        self.img[ring] = rgb("OL")
        self.img[mask] = rgb(col)


def blank():
    return np.zeros((H, W), bool)


def dilate(m):
    d = m.copy()
    d[1:, :] |= m[:-1, :]
    d[:-1, :] |= m[1:, :]
    d[:, 1:] |= m[:, :-1]
    d[:, :-1] |= m[:, 1:]
    return d


def rect(x0, y0, x1, y1):
    m = blank()
    m[max(y0, 0):max(y1 + 1, 0), max(x0, 0):max(x1 + 1, 0)] = True
    return m


def ellipse(cx, cy, rx, ry):
    yy, xx = np.mgrid[0:H, 0:W]
    return ((xx + 0.5 - cx) / rx) ** 2 + ((yy + 0.5 - cy) / ry) ** 2 <= 1.0


def pts(points):
    m = blank()
    for x, y in points:
        if 0 <= x < W and 0 <= y < H:
            m[y, x] = True
    return m


def thick_line(x0, y0, x1, y1, t=3):
    m = blank()
    n = max(abs(x1 - x0), abs(y1 - y0), 1)
    for i in range(n + 1):
        x = round(x0 + (x1 - x0) * i / n)
        y = round(y0 + (y1 - y0) * i / n)
        a = t // 2
        m[max(y - a, 0):y - a + t, max(x - a, 0):x - a + t] = True
    return m


def shift(m, dx, dy):
    out = blank()
    ys, xs = np.nonzero(m)
    for y, x in zip(ys + dy, xs + dx):
        if 0 <= x < W and 0 <= y < H:
            out[y, x] = True
    return out


# ---------------------------------------------------------------- pieces

def draw_lamp_hanging(c, sway=0, dy=0):
    """Unlit closed lamp (pale glass, no flame) held by the back hand; drawn over the cloak."""
    c.part(rect(7, 38 + dy, 7, 39 + dy), "brassD")                  # handle
    body = rect(5 + sway, 40 + dy, 9 + sway, 44 + dy)
    c.part(body, "glass")
    c.paint(rect(5 + sway, 40 + dy, 9 + sway, 40 + dy), "brass")     # cap
    c.paint(rect(5 + sway, 44 + dy, 9 + sway, 44 + dy), "brass")     # base
    c.paint(rect(8 + sway, 41 + dy, 8 + sway, 43 + dy), "glassS")    # glass shade
    c.paint(pts([(6 + sway, 42 + dy)]), "white")                      # glint


def draw_lamp_standing(c):
    body = rect(3, 40, 7, 45)
    c.part(body, "glass")
    c.paint(rect(3, 40, 7, 40), "brass")
    c.paint(rect(3, 45, 7, 45), "brass")
    c.paint(rect(6, 41, 6, 44), "glassS")
    c.paint(pts([(4, 42)]), "white")
    c.paint(pts([(5, 39)]), "brassD")


def draw_boots(c):
    left = rect(14, 44, 19, 45) | pts([(20, 45)])
    right = rect(22, 44, 27, 45) | pts([(28, 45)])
    for b in (left, right):
        c.part(b, "boot")
        ys, xs = np.nonzero(b)
        c.paint(rect(xs.min(), 45, xs.max(), 45), "bootD")


def draw_body(c):
    cloak = blank()
    for y in range(28, 44):
        cloak[y, 13 - (y - 28) // 6: 29 + (y - 28) // 6] = True
    c.part(cloak, "hood")
    # shade left edge and hem, olive fold highlight on the right
    shade = blank()
    for y in range(28, 44):
        shade[y, 13 - (y - 28) // 6: 15 - (y - 28) // 6] = True
    shade[42:44, :] |= cloak[42:44, :]
    c.paint(shade & cloak, "hoodS")
    c.paint(pts([(27, 34), (27, 35), (28, 38), (28, 39), (28, 40)]) & cloak, "hoodH")
    # tunic front
    c.paint(rect(17, 30, 24, 42) & cloak, "tunic")
    c.paint(rect(17, 42, 24, 42) & cloak, "hoodS")
    # belt and buckle
    c.paint(rect(14, 38, 27, 38) & cloak, "boot")
    c.paint(rect(20, 38, 21, 38), "gold")
    # journal badge: plum cover with navy corner
    c.paint(rect(20, 32, 22, 34), "plum")
    c.paint(pts([(22, 34), (21, 34)]), "navy")
    c.paint(pts([(20, 32)]), "page")
    # clasp
    c.paint(rect(19, 29, 20, 30), "gold")
    c.paint(pts([(19, 29)]), "goldH")
    draw_boots(c)


def draw_head(c, hy, eyes, mouth, tip=0):
    # hood with swept-back tip (top-left)
    hood = ellipse(20, 18, 13, 11)
    peak = pts([(10, 5), (11, 5), (10, 6), (11, 6), (12, 6), (13, 6), (11, 7), (12, 7), (13, 7), (14, 7), (15, 7)])
    hood = shift(hood | peak, 0, hy)
    c.part(hood, "hood")
    yy, xx = np.mgrid[0:H, 0:W]
    u = (xx + 0.5 - 20) / 13
    v = (yy + 0.5 - (18 + hy)) / 11
    c.paint(hood & (-0.5 * u + 0.9 * v > 0.78), "hoodS")
    c.paint(hood & (0.8 * u - 0.7 * v > 0.78), "hoodH")
    c.paint(hood & (xx <= 9), "hoodS")
    # gold trim around the face opening, then the face
    ring = shift(ellipse(21, 19, 10, 9), 0, hy)
    c.paint(ring & hood, "gold")
    c.paint(shift(pts([(15, 10), (16, 10), (17, 10), (18, 10)]), 0, hy), "goldH")
    face = shift(ellipse(21, 19.5, 8, 7.5), 0, hy)
    c.paint(face, "skin")
    c.paint(face & shift(rect(13, 24, 29, 27), 0, hy) & (yy >= 25 + hy), "skinS")
    c.paint(face & shift(rect(13, 18, 14, 27), 0, hy), "skinS")
    # hair: fringe, back hair on the left, one swoop bang
    hair = face & shift(rect(13, 12, 29, 13), 0, hy)
    hair |= face & shift(rect(13, 14, 23, 14), 0, hy)
    hair |= face & shift(rect(13, 15, 15, 22), 0, hy)
    hair |= face & shift(rect(22, 15, 24, 15), 0, hy)
    c.paint(hair, "hair")
    c.paint(shift(pts([(17, 13), (18, 13), (19, 13), (21, 13), (16, 12)]), 0, hy) & hair, "hairH")
    c.paint(shift(pts([(14, 17), (14, 19), (15, 21)]), 0, hy) & hair, "hairM")
    # face parts
    s = lambda pts_, col: c.paint(shift(pts(pts_), 0, hy), col)
    s([(24, 21)], "skinD")                         # nose
    s([(16, 22), (17, 22), (26, 22), (27, 22)], "blush")
    if eyes == "open":
        s([(19, 17), (20, 17), (18, 18), (19, 18), (20, 18), (18, 19), (19, 19), (20, 19), (19, 20), (20, 20),
           (25, 17), (26, 17), (25, 18), (26, 18), (25, 19), (26, 19), (25, 20), (26, 20)], "eye")
        s([(19, 17), (25, 17)], "white")
    elif eyes == "half":
        s([(18, 19), (19, 19), (20, 19), (19, 20), (20, 20), (25, 19), (26, 19), (25, 20), (26, 20)], "eye")
    elif eyes == "closed":
        s([(18, 20), (19, 20), (20, 20), (25, 20), (26, 20)], "eye")
    elif eyes == "happy":
        s([(18, 20), (19, 19), (20, 19), (21, 20), (25, 20), (26, 19), (27, 20)], "eye")
    elif eyes == "down":
        s([(18, 18), (19, 18), (20, 18), (25, 18), (26, 18),
           (19, 19), (20, 19), (19, 20), (20, 20), (25, 19), (26, 19), (25, 20), (26, 20)], "eye")
        s([(19, 19), (25, 19)], "white")
    s([(18, 15), (19, 15), (20, 15), (25, 15), (26, 15)], "hairM")  # brows
    # mouth
    if mouth == "smile":
        s([(21, 23), (22, 24), (23, 24), (24, 23)], "hairM")
    elif mouth == "t0":
        s([(22, 23), (23, 23), (22, 24), (23, 24)], "hairM")
    elif mouth == "t1":
        s([(22, 23), (23, 23), (22, 24), (23, 24)], "eye")
    elif mouth == "t2":
        s([(21, 23), (22, 23), (23, 23), (24, 23), (21, 24), (22, 24), (23, 24), (24, 24), (22, 25), (23, 25)], "eye")
        s([(22, 25), (23, 25)], "tongue")
    elif mouth == "grin":
        s([(21, 23), (22, 23), (23, 23), (24, 23), (22, 24), (23, 24)], "eye")
        s([(22, 24), (23, 24)], "tongue")


def draw_arm(c, x0, y0, hx, hy_, hand_dy=0):
    c.part(thick_line(x0, y0, hx, hy_, 3), "hood")
    c.paint(thick_line(x0, y0, hx, hy_, 1), "hoodH")
    hand = rect(hx - 1, hy_ - 1 + hand_dy, hx + 1, hy_ + 1 + hand_dy)
    c.part(hand, "skin")
    c.paint(rect(hx - 1, hy_ + 1 + hand_dy, hx + 1, hy_ + 1 + hand_dy), "skinS")
    return hand


def sparkle(c, x, y, big=True):
    if big:
        c.paint(pts([(x, y - 2), (x, y + 2), (x - 2, y), (x + 2, y)]), "goldH")
        c.paint(pts([(x, y - 1), (x, y + 1), (x - 1, y), (x + 1, y)]), "goldH")
        c.paint(pts([(x, y)]), "white")
    else:
        c.paint(pts([(x, y - 1), (x, y + 1), (x - 1, y), (x + 1, y)]), "goldH")
        c.paint(pts([(x, y)]), "white")


def draw_journal(c, lift):
    pages = rect(14, 32, 27, 40)
    c.part(pages, "navyL")
    c.paint(rect(15, 33, 26, 39), "page")
    c.paint(rect(20, 33, 21, 39), "pageS")                      # spine shadow
    c.paint(rect(15, 39, 26, 39), "pageS")
    for y in (34, 36, 38):
        c.paint(rect(16, y, 19, y), "pageD")
        c.paint(rect(22, y, 25, y if y != 38 else 37), "pageD")
    c.paint(rect(20, 41, 20, 43), "ribbon")                     # bookmark ribbon
    if lift:
        c.part(pts([(26, 31), (27, 31), (27, 32), (26, 32), (25, 32)]), "page")
        c.paint(pts([(27, 33), (26, 33)]), "pageS")


# ---------------------------------------------------------------- poses

def pose(name):
    c = Canvas()
    hy = 0
    eyes, mouth = "open", "smile"
    dy_all = 0

    if name.startswith("idle") or name.startswith("blink") or name.startswith("talk"):
        if name == "idle_1":
            hy = 1
        if name.startswith("blink"):
            eyes = "half" if name == "blink_0" else "closed"
        if name.startswith("talk"):
            mouth = ("t0", "t1", "t2")[int(name[-1])]
        lamp = (0, 0)
        if name == "idle_1":
            lamp = (0, 1)
        if name == "idle_2":
            lamp = (1, 0)
        draw_arm(c, 12, 31, 7, 36 + lamp[1])
        draw_body(c)
        draw_head(c, hy, eyes, mouth)
        draw_arm(c, 29, 31, 30, 37 + lamp[1])
        draw_lamp_hanging(c, *lamp)
        return c.img

    if name.startswith("wave"):
        draw_arm(c, 12, 31, 7, 36)
        draw_body(c)
        draw_head(c, 0, "happy", "grin")
        draw_lamp_hanging(c)
        if name == "wave_up":
            draw_arm(c, 29, 31, 34, 27)
        elif name == "wave_0":
            draw_arm(c, 29, 31, 36, 22)
        else:
            draw_arm(c, 29, 31, 33, 22)
        return c.img

    if name.startswith("point"):
        draw_arm(c, 12, 31, 7, 36)
        draw_body(c)
        draw_head(c, 0, "open", "smile" if name == "point_0" else "grin")
        if name == "point_0":
            draw_arm(c, 29, 31, 36, 34)
        else:
            hand = draw_arm(c, 29, 32, 37, 33)
            c.part(rect(39, 32, 41, 32), "skin")                 # index finger
        draw_lamp_hanging(c)
        return c.img

    if name.startswith("happy"):
        n = int(name[-1])
        dy = (0, -3, -4, -2, 0)[n]
        hy = 1 if n in (0, 4) else 0
        sub = Canvas()
        draw_arm(sub, 12, 31, 7, 36)
        draw_body(sub)
        draw_head(sub, hy, "happy", "grin")
        if n in (1, 2, 3):
            draw_arm(sub, 29, 31, 33, 26)
        else:
            draw_arm(sub, 29, 31, 30, 37)
        draw_lamp_hanging(sub)
        # shift the whole figure up by dy (sparkles are added after, in frame coordinates)
        out = np.zeros_like(sub.img)
        if dy < 0:
            out[:dy, :] = sub.img[-dy:, :]
        else:
            out[:] = sub.img
        c.img = out
        if n == 1:
            sparkle(c, 4, 14, False); sparkle(c, 39, 12, False)
        if n == 2:
            sparkle(c, 4, 11); sparkle(c, 40, 9); sparkle(c, 38, 22, False); sparkle(c, 6, 24, False)
        if n == 3:
            sparkle(c, 3, 16, False); sparkle(c, 40, 14, False); sparkle(c, 37, 5, False)
        return c.img

    if name.startswith("read"):
        draw_lamp_standing(c)
        c.part(thick_line(12, 31, 14, 38, 3), "hood")
        c.part(thick_line(29, 31, 27, 38, 3), "hood")
        draw_body(c)
        draw_head(c, 1, "down", "smile")
        draw_journal(c, lift=(name == "read_1"))
        for hx in (14, 27):
            hand = rect(hx - 1, 38, hx + 1, 40)
            c.part(hand, "skin")
            c.paint(rect(hx - 1, 40, hx + 1, 40), "skinS")
        return c.img

    raise KeyError(name)


FRAMES = ["idle_0", "idle_1", "idle_2",
          "blink_0", "blink_1",
          "talk_0", "talk_1", "talk_2",
          "wave_up", "wave_0", "wave_1",
          "point_0", "point_1",
          "happy_0", "happy_1", "happy_2", "happy_3", "happy_4",
          "read_0", "read_1"]

ANIMS = {
    "idle": {"frames": ["idle_0", "idle_1", "idle_0", "idle_2"], "ms": [700, 500, 700, 500], "loop": True},
    "blink": {"frames": ["blink_0", "blink_1", "blink_0"], "ms": [60, 100, 60], "loop": False},
    "talk": {"frames": ["talk_0", "talk_1", "talk_2", "talk_1"], "ms": [110, 110, 110, 110], "loop": True},
    "wave": {"frames": ["wave_up", "wave_0", "wave_1", "wave_0", "wave_1", "wave_0", "wave_up"],
             "ms": [140, 160, 160, 160, 160, 160, 140], "loop": False},
    "point": {"frames": ["point_0", "point_1", "point_1", "point_0"], "ms": [140, 600, 600, 140], "loop": False},
    "happy": {"frames": ["happy_0", "happy_1", "happy_2", "happy_3", "happy_4"],
              "ms": [120, 100, 140, 100, 120], "loop": False},
    "read": {"frames": ["read_0", "read_1"], "ms": [1200, 500], "loop": True},
}


# ---------------------------------------------------------------- outputs

def build_frames():
    return {n: pose(n) for n in FRAMES}


def build_sheet(frames):
    rows = (len(FRAMES) + COLS - 1) // COLS
    sheet = np.zeros((rows * H, COLS * W, 4), np.uint8)
    positions = {}
    for i, n in enumerate(FRAMES):
        x, y = (i % COLS) * W, (i // COLS) * H
        sheet[y:y + H, x:x + W] = frames[n]
        positions[n] = [x, y]
    return sheet, positions


def build_json(positions):
    return json.dumps({"frame_w": W, "frame_h": H, "frames": positions, "animations": ANIMS}, indent=2) + "\n"


def over(bg_bgr, frame):
    a = frame[..., 3:4].astype(np.float32) / 255.0
    return (frame[..., :3] * a + np.array(bg_bgr, np.float32) * (1 - a)).astype(np.uint8)


def up(img, k):
    return cv2.resize(img, None, fx=k, fy=k, interpolation=cv2.INTER_NEAREST)


def label(img, text, x, y):
    cv2.putText(img, text, (x, y), cv2.FONT_HERSHEY_SIMPLEX, 0.4, (20, 20, 20), 1, cv2.LINE_AA)


PARCHMENT = (169, 213, 234)   # BGR of #EAD5A9
NIGHT = (46, 21, 17)          # BGR of #11152E


def preview_frames(frames, k=8):
    cols = 5
    rows = (len(FRAMES) + cols - 1) // cols
    cw, ch = W * k + 8, H * k + 24
    out = np.full((rows * ch, cols * cw, 3), PARCHMENT, np.uint8)
    for i, n in enumerate(FRAMES):
        x, y = (i % cols) * cw + 4, (i // cols) * ch + 18
        out[y:y + H * k, x:x + W * k] = over(PARCHMENT, up(frames[n], k))
        label(out, n, x, y - 5)
    return out


def preview_loops(frames, bg, names, k=4):
    """One row per animation: every frame of the loop in order, on the given background."""
    gap = 6
    rows = []
    maxw = 0
    for a in names:
        fr = ANIMS[a]["frames"]
        row = np.full((H * k + 18, len(fr) * (W * k + gap) + gap, 3), bg, np.uint8)
        for i, f in enumerate(fr):
            x = gap + i * (W * k + gap)
            row[18:18 + H * k, x:x + W * k] = over(bg, up(frames[f], k))
        txt_col = (20, 20, 20) if bg == PARCHMENT else (230, 230, 230)
        cv2.putText(row, a, (4, 13), cv2.FONT_HERSHEY_SIMPLEX, 0.45, txt_col, 1, cv2.LINE_AA)
        rows.append(row)
        maxw = max(maxw, row.shape[1])
    out = np.full((sum(r.shape[0] for r in rows), maxw, 3), bg, np.uint8)
    y = 0
    for r in rows:
        out[y:y + r.shape[0], :r.shape[1]] = r
        y += r.shape[0]
    return out


def png_bytes(img):
    ok, buf = cv2.imencode(".png", img)
    assert ok
    return buf.tobytes()


def outputs():
    frames = build_frames()
    sheet, positions = build_sheet(frames)
    names = list(ANIMS)
    return {
        TEX_DIR / "wayfarer.png": sheet,
        TEX_DIR / "mascot.json": build_json(positions),
        PREVIEW_DIR / "frames_x8.png": preview_frames(frames),
        PREVIEW_DIR / "loops_parchment.png": preview_loops(frames, PARCHMENT, names),
        PREVIEW_DIR / "loops_night.png": preview_loops(frames, NIGHT, names),
    }


def main():
    outs = outputs()
    if "--check" in sys.argv:
        bad = []
        for p, v in outs.items():
            if not p.exists():
                bad.append(f"missing {p}")
            elif isinstance(v, str):
                if p.read_text(encoding="utf-8") != v:
                    bad.append(f"differs {p}")
            else:
                disk = cv2.imread(str(p), cv2.IMREAD_UNCHANGED)
                if disk is None or disk.shape != v.shape or not np.array_equal(disk, v):
                    bad.append(f"differs {p}")
        if bad:
            print("\n".join(bad))
            sys.exit(1)
        print("mascot outputs are up to date")
        return
    for p, v in outs.items():
        p.parent.mkdir(parents=True, exist_ok=True)
        if isinstance(v, str):
            p.write_text(v, encoding="utf-8", newline="\n")
        else:
            p.write_bytes(png_bytes(v))
    print("wrote", ", ".join(str(p.relative_to(ROOT)) for p in outs))


if __name__ == "__main__":
    main()
