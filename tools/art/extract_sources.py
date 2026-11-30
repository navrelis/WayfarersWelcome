"""One-time helper (not part of the normal build): copies the brand sources this build needs into
tools/art/sources/ so build_gui.py is self-contained. Needs the read-only NytheriaBrand checkout at ../NytheriaBrand.

    py -3.12 tools/art/extract_sources.py

Writes: sources/night_scene_300x162.png (c2 Moonlit night landscape at native size, no moon, via
concepts/c2_moonlit/make.py night_scene()), sources/wordmark_1x.png (byte copy of the approved C2
wordmark), sources/icon_square_{16,32,48}.png (the kit's own native square brand icon with its hand-reduced N,
kit/build_core.py small_icon(n, 'square'); the kit writes square icons only from 96 px up) and sources/icon_square_128.png
(byte copy of kit/out/logo/icon_square_128.png)."""
import shutil
import sys
from pathlib import Path

sys.dont_write_bytecode = True
BRAND = Path(r"../NytheriaBrand")
OUT = Path(__file__).resolve().parent / "sources"
sys.path.insert(0, str(BRAND))
sys.path.insert(0, str(BRAND / "concepts" / "c2_moonlit"))

import make  # noqa: E402  (c2_moonlit/make.py)
sys.path.insert(0, str(BRAND / "kit"))
import build_core  # noqa: E402  (kit/build_core.py)
from brandkit.io import write_png  # noqa: E402

OUT.mkdir(exist_ok=True)
write_png(OUT / "night_scene_300x162.png", make.night_scene())
shutil.copyfile(BRAND / "concepts/c2_moonlit/out/wordmark_1x.png", OUT / "wordmark_1x.png")
for n in (16, 32, 48):
    write_png(OUT / f"icon_square_{n}.png", build_core.small_icon(n, 'square'))
shutil.copyfile(BRAND / "kit/out/logo/icon_square_128.png", OUT / "icon_square_128.png")
print("ok")
