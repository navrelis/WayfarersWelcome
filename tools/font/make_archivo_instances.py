"""Static Archivo instances, one per display role, from the website's variable woff2 (the weights and widths its style.css
uses: page title 800/118%, h2 780/112%, h3 700/105%, nav 600/100%, label 650/80%).
Tools-only dependencies: pip install fonttools brotli.  Usage: py -3.12 tools/font/make_archivo_instances.py [woff2]
The TTFs are committed in tools/font/source/; BakeBodyFont.java reads them."""
import sys
from pathlib import Path
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont

SRC = Path(sys.argv[1] if len(sys.argv) > 1 else r"../Website_Nytheria\static\fonts\archivo-var.woff2")
OUT = Path(__file__).parent / "source"
ROLES = {"Title": (800, 118), "H2": (780, 112), "H3": (700, 105), "Nav": (600, 100), "Label": (650, 80)}

for role, (wght, wdth) in ROLES.items():
    inst = instantiateVariableFont(TTFont(SRC), {"wght": wght, "wdth": wdth}, inplace=False)
    inst.flavor = None
    path = OUT / f"Archivo-{role}.ttf"
    inst.save(path)
    print("wrote", path, wght, wdth)
