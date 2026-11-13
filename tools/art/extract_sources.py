"""One-time helper (not part of the normal build): copies the brand sources this build needs into
tools/art/sources/ so build_gui.py is self-contained. Needs the read-only NytheriaBrand checkout at ../NytheriaBrand.

    py -3.12 tools/art/extract_sources.py

Writes: sources/night_scene_300x162.png (c2 Moonlit night landscape at native size, no moon, via
concepts/c2_moonlit/make.py night_scene()), sources/wordmark_1x.png (byte copy of the approved C2
wordmark), sources/portrait_living.png (byte copy of the Wayfarer portrait)."""
import shutil
import sys
from pathlib import Path

sys.dont_write_bytecode = True
BRAND = Path(r"../NytheriaBrand")
QUESTS = Path(r"../NytheriaQuests\.claude\worktrees\nytheria-lead-wc")
OUT = Path(__file__).resolve().parent / "sources"
sys.path.insert(0, str(BRAND))
sys.path.insert(0, str(BRAND / "concepts" / "c2_moonlit"))

import make  # noqa: E402  (c2_moonlit/make.py)
from brandkit.io import write_png  # noqa: E402

OUT.mkdir(exist_ok=True)
write_png(OUT / "night_scene_300x162.png", make.night_scene())
shutil.copyfile(BRAND / "concepts/c2_moonlit/out/wordmark_1x.png", OUT / "wordmark_1x.png")
shutil.copyfile(QUESTS / "book/story/assets/nytheria/textures/gui/dialogue/portrait_living.png", OUT / "portrait_living.png")
print("ok")
