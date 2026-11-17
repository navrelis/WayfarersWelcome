package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The baked body font faces (tools/font/BakeBodyFont.java). */
class BodyFontTest {
    @Test
    void scaleOneAndMissingScalesUseTheRightFace() {
        Assets a = Assets.get();
        assertSame(a.font, a.body(1), "scale 1 keeps the pixel font");
        assertSame(a.body(Assets.BODY_MAX_SCALE), a.body(Assets.BODY_MAX_SCALE + 3), "above the largest face, the largest face");
        for (int s = Assets.BODY_MIN_SCALE; s <= Assets.BODY_MAX_SCALE; s++) {
            Font f = a.body(s);
            assertTrue(f != a.font, "scale " + s + " has a body face");
            assertEquals(s, f.texels, "one texel per screen pixel at scale " + s);
            assertEquals(BubbleText.LINE, f.lineHeight, "scale " + s);
        }
    }

    @Test
    void everyFaceHasThePixelFontsCharactersInsideTheLine() {
        JsonObject pixel = Assets.json(Assets.FONT_ROOT + "glyphs.json").getAsJsonObject("glyphs");
        for (int s = Assets.BODY_MIN_SCALE; s <= Assets.BODY_MAX_SCALE; s++) {
            Font f = Assets.get().body(s);
            for (String c : pixel.keySet()) assertTrue(c.equals(" ") || f.has(c.charAt(0)), "scale " + s + " has " + c);
            JsonObject face = Assets.json(Assets.FONT_ROOT + "body/body_" + s + ".json");
            int line = face.get("line_height").getAsInt();
            for (Map.Entry<String, JsonElement> e : face.getAsJsonObject("glyphs").entrySet()) {
                JsonObject g = e.getValue().getAsJsonObject();
                int top = g.get("yoff").getAsInt(), bottom = top + g.get("h").getAsInt();
                assertTrue(top >= 0 && bottom <= line, "scale " + s + " glyph " + e.getKey() + " inside the line: " + top + ".." + bottom);
            }
            assertTrue(face.get("underline_offset").getAsInt() + face.get("underline_thickness").getAsInt() <= line, "underline inside the line");
        }
    }

    @Test
    void widthsAreScreenPixelsOverTheScale() {
        Font f = Assets.get().body(3);
        float w = f.width("Wayfarer");
        assertTrue(w > 20 && w < 60, "about the pixel font's width: " + w);
        assertEquals(w * 3, Math.round(w * 3 * 64) / 64f, 1e-3, "whole 1/64 screen pixels");
        assertEquals(f.width("a") + f.spaceAdvance + f.width("b"), f.width("a b"), 1e-4);
    }
}
