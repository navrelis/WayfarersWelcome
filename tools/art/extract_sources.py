"""One-time helper (not part of the normal build): copies the brand sources this build needs into
tools/art/sources/ so build_gui.py is self-contained. Needs the read-only NytheriaBrand checkout at ../NytheriaBrand.

    py -3.12 tools/art/extract_sources.py

Writes: sources/night_scene_300x162.png (c2 Moonlit night landscape at native size, no moon, via
concepts/c2_moonlit/make.py night_scene()), sources/wordmark_1x.png (byte copy of the approved C2
wordmark) and the dark square Nytheria logo from designs/look1_night_road/logo_dark: logo_400.png,
icon_128.png and icon_32.png as byte copies, icon_16.png and icon_48.png made the way its make.py makes the 32 (the
icon scene averaged down, one dark line, corner radius 7 % of the side; no stars at 16). Needs cv2 as well as numpy."""
import importlib.util
import shutil
import sys
from pathlib import Path

sys.dont_write_bytecode = True
BRAND = Path(r"../NytheriaBrand")
OUT = Path(__file__).resolve().parent / "sources"
sys.path.insert(0, str(BRAND))
sys.path.insert(0, str(BRAND / "concepts" / "c2_moonlit"))

import make  # noqa: E402  (c2_moonlit/make.py)
from brandkit.io import write_png  # noqa: E402

DARK = BRAND.resolve() / "designs/look1_night_road/logo_dark"
spec = importlib.util.spec_from_file_location("logo_dark_make", DARK / "make.py")
dark = importlib.util.module_from_spec(spec)
spec.loader.exec_module(dark)


def square_icon(px):
    """logo_dark's icon() at a size its make.py does not write."""
    L, M, K = dark.L, dark.M, dark.K
    n = 3 if px == 48 else 1  # 160 scene cells to px: whole-number area averaging
    img = dark.cv2.resize(dark.upscale(L.icon_scene(), n), (px, px), interpolation=dark.cv2.INTER_AREA)
    if px > 16:
        for fx, fy, _ in L.ICONS[32][2]:
            img[round(fy * px), round(fx * px)] = L.C("LAV")
    shape = M.corner_shape(2 * K.BOX, M.round_corner(0.072 * px))
    return dark.paint(img, dark.whole(M.lines(shape, (1,))[:K.BOX, :K.BOX], px), 1, dark.F.NIGHT[:1])


OUT.mkdir(exist_ok=True)
for name in ("logo_400.png", "icon_128.png", "icon_32.png"):
    shutil.copyfile(DARK / name, OUT / name)
for px in (16, 48):
    write_png(OUT / f"icon_{px}.png", square_icon(px))
write_png(OUT / "night_scene_300x162.png", make.night_scene())
shutil.copyfile(BRAND / "concepts/c2_moonlit/out/wordmark_1x.png", OUT / "wordmark_1x.png")
print("ok")
