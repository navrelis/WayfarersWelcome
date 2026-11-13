"""Side-by-side preview of the pack's Discord, Wiki and Bug icon buttons next to our "Wayfarer's Guide" icon button.

    py -3.12 tools/art/preview/icon_row_preview.py [pack_assets_dir]

Top row normal, bottom row hovered, on the title background's main colour. Writes build/icon_row_preview_x3.png
(1 texel = 1 screen px, i.e. GUI scale 3) and build/icon_row_preview_x6.png (nearest neighbour). Reads the pack art
from the pack copy (.test_instances/pack, found in a parent folder of the repo) and ours from src/main/resources."""
import sys
from pathlib import Path

import cv2
import numpy as np

ROOT = Path(__file__).resolve().parents[3]
TEX = ROOT / "src/main/resources/assets/wayfarerswelcome/textures"
BG = (0x11, 0x15, 0x2E)  # most common colour of the pack's bg_title.png
GAP = 4 * 3  # texels between buttons (4 GUI px)


def pack_dir():
    if len(sys.argv) > 1:
        return Path(sys.argv[1])
    for p in [ROOT, *ROOT.parents]:
        d = p / ".test_instances/pack/config/fancymenu/assets/nytheria"
        if d.is_dir():
            return d
    sys.exit("pack assets not found; pass the folder with btn_square.png and icon_*.png")


def read(path):
    a = cv2.imread(str(path), cv2.IMREAD_UNCHANGED)
    return a[:, :, [2, 1, 0, 3]].astype(np.float32)


def over(dst, src, x, y):
    h, w = src.shape[:2]
    a = src[..., 3:4] / 255.0
    dst[y:y + h, x:x + w] = src[..., :3] * a + dst[y:y + h, x:x + w] * (1 - a)


def main():
    d = pack_dir()
    buttons = [(d / "btn_square.png", d / "btn_square_hover.png", d / f"icon_{n}.png") for n in ("discord", "wiki", "bug")]
    buttons.append((TEX / "gui/icon_button.png", TEX / "gui/icon_button_hover.png", TEX / "guide_icon.png"))
    w = GAP + len(buttons) * (60 + GAP)
    h = GAP + 2 * (60 + GAP)
    img = np.zeros((h, w, 3), np.float32)
    img[:] = BG
    for i, (normal, hover, icon) in enumerate(buttons):
        x = GAP + i * (60 + GAP)
        for j, frame in enumerate((normal, hover)):
            y = GAP + j * (60 + GAP)
            over(img, read(frame), x, y)
            over(img, read(icon), x + 6, y + 6)  # 16x16 GUI px at +2,+2 inside the 20x20 button
    out = ROOT / "build"
    out.mkdir(exist_ok=True)
    rgb = np.clip(img + 0.5, 0, 255).astype(np.uint8)[:, :, ::-1]
    cv2.imwrite(str(out / "icon_row_preview_x3.png"), rgb)
    cv2.imwrite(str(out / "icon_row_preview_x6.png"), np.repeat(np.repeat(rgb, 2, 0), 2, 1))
    print("wrote", out / "icon_row_preview_x3.png", "and", out / "icon_row_preview_x6.png")


if __name__ == '__main__':
    main()
