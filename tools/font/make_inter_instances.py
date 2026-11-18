"""Static Inter instances for the body master, from the website's variable woff2: weight 400 at the two ends of the optical size
axis (opsz 14 = text, 32 = display). A browser sets opsz to the font size in CSS px, so BakeBodyFont.java bakes the shapes and
kerning of the text instance and both instances' advances, and ui/Face interpolates the advances for each size.
The site's font-feature-settings "cv11", "ss01" (single-storey a, open digits) are applied by pointing the cmap at the
alternate glyphs, since Java2D cannot switch OpenType features.
Tools-only dependencies: pip install fonttools brotli.  Usage: py -3.12 tools/font/make_inter_instances.py [woff2]
The TTFs are committed in tools/font/source/; BakeBodyFont.java reads them."""
import sys
from pathlib import Path
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont

SRC = Path(sys.argv[1] if len(sys.argv) > 1 else r"../Website_Nytheria\static\fonts\inter-var.woff2")
OUT = Path(__file__).parent / "source"
FEATURES = ("cv11", "ss01")
OPSZ = {"Text": 14, "Display": 32}


def apply_features(font):
    """Remaps the cmap through the single substitutions of FEATURES."""
    gsub = font["GSUB"].table
    subst = {}
    for fr in gsub.FeatureList.FeatureRecord:
        if fr.FeatureTag not in FEATURES:
            continue
        for li in fr.Feature.LookupListIndex:
            lookup = gsub.LookupList.Lookup[li]
            assert lookup.LookupType == 1, (fr.FeatureTag, lookup.LookupType)
            for st in lookup.SubTable:
                subst.update(st.mapping)
    for table in font["cmap"].tables:
        for code, glyph in table.cmap.items():
            table.cmap[code] = subst.get(glyph, glyph)
    return len(subst)


for name, opsz in OPSZ.items():
    inst = instantiateVariableFont(TTFont(SRC), {"wght": 400, "opsz": opsz}, inplace=False)
    n = apply_features(inst)
    inst.flavor = None
    path = OUT / f"Inter-{name}.ttf"
    inst.save(path)
    print("wrote", path, "opsz", opsz, n, "substitutions")
