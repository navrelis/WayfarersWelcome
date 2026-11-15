package navrelis.wayfarerswelcome.ui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * A bitmap font from the jar: the pixel font (/wayfarerswelcome/font/atlas.png + glyphs.json, one texel per GUI pixel) or
 * a body font face (font/body/body_s.png + .json, baked for GUI scale s: one texel per screen pixel). Metrics in the json
 * are texels; this class works in GUI pixels. Without the atlas, glyphs are drawn as boxes.
 */
final class Font {
    static final String ATLAS = Assets.FONT_ROOT + "atlas.png";

    record Glyph(int x, int y, int w, int h, int xoff, int yoff, float adv) {}

    final String atlas;
    /** Atlas texels per GUI pixel: 1 for the pixel font, the GUI scale for a body face. */
    final int texels;
    final int lineHeight;
    /** Baseline below the line top; link underline position and thickness; all GUI pixels. */
    final float ascent, underlineOffset, underlineThickness;
    final float spaceAdvance;
    private final Map<Character, Glyph> glyphs;

    private Font(String atlas, int texels, float lineHeight, float ascent, float spaceAdvance, float underlineOffset, float underlineThickness,
            Map<Character, Glyph> glyphs) {
        this.atlas = atlas;
        this.texels = texels;
        this.lineHeight = Math.round(lineHeight / texels);
        this.ascent = ascent / texels;
        this.spaceAdvance = spaceAdvance / texels;
        this.underlineOffset = underlineOffset / texels;
        this.underlineThickness = underlineThickness / texels;
        this.glyphs = glyphs;
    }

    static Font load(JsonObject o) {
        return load(o, ATLAS);
    }

    static Font load(JsonObject o, String atlas) {
        Map<Character, Glyph> glyphs = new HashMap<>();
        if (o == null) return new Font(atlas, 1, 12, 10, 3, 11, 1, glyphs);
        try {
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("glyphs").entrySet()) {
                if (e.getKey().length() != 1) continue;
                JsonObject g = e.getValue().getAsJsonObject();
                glyphs.put(e.getKey().charAt(0), new Glyph(g.get("x").getAsInt(), g.get("y").getAsInt(), g.get("w").getAsInt(),
                        g.get("h").getAsInt(), g.get("xoff").getAsInt(), g.get("yoff").getAsInt(), g.get("adv").getAsFloat()));
            }
            int texels = o.has("scale") ? o.get("scale").getAsInt() : 1;
            float ascent = o.get("ascent").getAsFloat();
            return new Font(atlas, texels, o.get("line_height").getAsFloat(), ascent, o.get("space_advance").getAsFloat(),
                    o.has("underline_offset") ? o.get("underline_offset").getAsFloat() : ascent + texels,
                    o.has("underline_thickness") ? o.get("underline_thickness").getAsFloat() : texels, glyphs);
        } catch (Exception e) {
            Assets.warnOnce("glyphs " + atlas, "Broken glyphs for " + atlas + ", using fallback drawing: " + e);
            return new Font(atlas, 1, 12, 10, 3, 11, 1, new HashMap<>());
        }
    }

    boolean has(char c) {
        return glyphs.containsKey(c);
    }

    private Glyph glyph(char c) {
        Glyph g = glyphs.get(c);
        return g != null ? g : glyphs.get('?');
    }

    /** In texels. */
    private float advanceTexels(char c) {
        if (c == ' ') return spaceAdvance * texels;
        Glyph g = glyph(c);
        return g != null ? g.adv : 6 * texels;
    }

    float width(String s) {
        float w = 0;
        for (int i = 0; i < s.length(); i++) w += advanceTexels(s.charAt(i));
        return w / texels;
    }

    /** Draws s with its line top at y; every glyph starts on a whole texel (a whole screen pixel for a body face). */
    void draw(RenderBackend b, String s, float x, float y, int argb) {
        drawAt(b, s, x, y, argb, false);
    }

    /** fine: the origin snaps to a whole screen pixel instead (half a GUI pixel for the pixel font), for centred text. */
    private void drawAt(RenderBackend b, String s, float x, float y, int argb, boolean fine) {
        RenderBackend.Texture tex = glyphs.isEmpty() ? null : Assets.texture(b, atlas);
        float tw = tex == null ? 1 : tex.width(), th = tex == null ? 1 : tex.height();
        float k = texels, snap = fine ? Math.max(k, b.guiScale()) : k;
        float ox = Math.round(x * snap) * k / snap, oy = Math.round(y * snap) * k / snap, pen = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            Glyph g = c == ' ' ? null : glyph(c);
            float gx = ox + Math.round(pen);
            if (c != ' ' && (tex == null || g == null)) {
                b.fill(gx / k, y + 3, (Math.round(advanceTexels(c)) - k) / k, 7, argb & 0x00FFFFFF | 0x90000000);
            } else if (g != null && g.w > 0) {
                b.blit(tex, (gx + g.xoff) / k, (oy + g.yoff) / k, g.w / k, g.h / k, g.x / tw, g.y / th, (g.x + g.w) / tw, (g.y + g.h) / th, argb);
            }
            pen += advanceTexels(c);
        }
    }

    /** Text with an optional drop shadow. */
    void draw(RenderBackend b, String s, float x, float y, int argb, boolean shadow) {
        drawAt(b, s, x, y, argb, shadow, false);
    }

    private void drawAt(RenderBackend b, String s, float x, float y, int argb, boolean shadow, boolean fine) {
        if (shadow) drawAt(b, s, x + 1, y + 1, (argb & 0xFF000000) | ((argb & 0xFCFCFC) >> 2), fine);
        drawAt(b, s, x, y, argb, fine);
    }

    /**
     * The ink of s (only drawn pixels: no trailing advance, no shadow) relative to the pen start and the line top, GUI pixels:
     * left, top, right, bottom. All zero for a text without ink.
     */
    float[] ink(String s) {
        float l = Float.MAX_VALUE, t = Float.MAX_VALUE, r = -Float.MAX_VALUE, bt = -Float.MAX_VALUE, pen = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            Glyph g = c == ' ' ? null : glyph(c);
            if (g != null && g.w > 0) {
                l = Math.min(l, (Math.round(pen) + g.xoff) / (float) texels);
                r = Math.max(r, (Math.round(pen) + g.xoff + g.w) / (float) texels);
                t = Math.min(t, g.yoff / (float) texels);
                bt = Math.max(bt, (g.yoff + g.h) / (float) texels);
            }
            pen += advanceTexels(c);
        }
        return r < l ? new float[4] : new float[] {l, t, r, bt};
    }

    /** Draws s with its ink centred in the box (the shadow, if any, hangs off the centred ink). */
    void drawCentred(RenderBackend b, String s, float bx, float by, float bw, float bh, int argb, boolean shadow) {
        float[] ink = ink(s);
        drawAt(b, s, Draw.centre(b, bx, bw, ink[2] - ink[0]) - ink[0], Draw.centre(b, by, bh, ink[3] - ink[1]) - ink[1], argb, shadow, true);
    }

    /** Draws s with the left of its ink at x and the cap height of the font (the same for every text) centred in the band. */
    void drawLeft(RenderBackend b, String s, float x, float by, float bh, int argb) {
        float[] cap = ink("H");
        drawAt(b, s, x - ink(s)[0], Draw.centre(b, by, bh, cap[3] - cap[1]) - cap[1], argb, false, true);
    }
}
