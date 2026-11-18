package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

/** The body face: one master (tools/font/BakeBodyFont.java) resampled at run time to any device size (Face). */
class BodyFontTest {
    private static final float[] SCALES = {0.75f, 1, 1.1f, 1.25f, 4 / 3f, 1.5f, 2};

    @Test
    void everyScaleGetsAFaceOfTheSitesSizeOnWholeDevicePixels() {
        Assets a = Assets.get();
        for (float s : SCALES) {
            Font f = a.body(s);
            assertNotSame(a.font, f, "scale " + s + " has a body face");
            assertEquals(s, f.texels, "atlas texels are device px at scale " + s);
            assertEquals(29, f.lineHeight, "17 px x 1.68, rounded, at scale " + s);
            assertEquals(Math.round(f.ascent * s), f.ascent * s, 1e-4, "the baseline is on a whole device px at scale " + s);
        }
        assertSame(a.body(1.25f), a.body(1.25f), "cached");
    }

    @Test
    void strikesAreTheExactDeviceSize() {
        Face face = Face.load(Assets.FONT_ROOT + "body/body");
        assertNotNull(face);
        assertEquals(17, face.strike(17, 1).size());
        assertEquals(21.25f, face.strike(17, 1.25f).size(), "not rounded, like a browser");
        assertSame(face.strike(17, 1.25f), face.strike(17, 1.25f), "cached per size");
    }

    @Test
    void resamplingKeepsTheInkArea() {
        Face face = Face.load(Assets.FONT_ROOT + "body/body");
        float small = ink(face.strike(17, 1)), large = ink(face.strike(17, 2));
        assertEquals(4, large / small, 0.12, "an area filter: twice the size, four times the ink (" + small + " / " + large + ")");
    }

    private static float ink(Face.Strike s) {
        float sum = 0;
        for (int p : s.argb()) sum += (p >>> 24) / 255f;
        return sum;
    }

    @Test
    void everyFaceHasThePixelFontsCharactersInsideTheLine() {
        JsonObject pixel = Assets.json(Assets.FONT_ROOT + "glyphs.json").getAsJsonObject("glyphs");
        for (float s : SCALES) {
            Font f = Assets.get().body(s);
            for (String c : pixel.keySet()) assertTrue(c.equals(" ") || f.has(c.charAt(0)), "scale " + s + " has " + c);
            Face.Strike strike = Face.load(Assets.FONT_ROOT + "body/body").strike(17, s);
            float line = 29 * s, baseline = f.ascent * s;
            for (var e : strike.glyphs().entrySet()) {
                Face.Glyph g = e.getValue();
                if (g.h() == 0 || e.getKey() > 0x7E) continue;
                float top = baseline + g.yoff(), bottom = top + g.h();
                assertTrue(top >= 0 && bottom <= line, "scale " + s + " glyph " + e.getKey() + " inside the line: " + top + ".." + bottom);
            }
        }
    }

    @Test
    void widthsAreTheSitesCssPixels() {
        Font one = Assets.get().body(1), big = Assets.get().body(1.25f);
        float w = one.width("Wayfarer");
        assertTrue(w > 55 && w < 85, "Inter 17 px: about 70 CSS px: " + w);
        assertEquals(w, big.width("Wayfarer"), 1e-3f, "the same CSS width at 1.25");
        assertEquals(one.width("a") + one.spaceAdvance + one.width("b"), one.width("a b"), 1e-4);
    }
}
