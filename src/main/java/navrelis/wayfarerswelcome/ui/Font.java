package navrelis.wayfarerswelcome.ui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import navrelis.wayfarerswelcome.render.RenderBackend;

/** Our bitmap font (/wayfarerswelcome/font/atlas.png + glyphs.json). Without it, glyphs are drawn as boxes. */
final class Font {
    static final String ATLAS = Assets.FONT_ROOT + "atlas.png";

    record Glyph(int x, int y, int w, int h, int xoff, int yoff, int adv) {}

    final int lineHeight;
    final int ascent;
    final int spaceAdvance;
    private final Map<Character, Glyph> glyphs;

    private Font(int lineHeight, int ascent, int spaceAdvance, Map<Character, Glyph> glyphs) {
        this.lineHeight = lineHeight;
        this.ascent = ascent;
        this.spaceAdvance = spaceAdvance;
        this.glyphs = glyphs;
    }

    static Font load(JsonObject o) {
        Map<Character, Glyph> glyphs = new HashMap<>();
        if (o == null) return new Font(12, 10, 3, glyphs);
        try {
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("glyphs").entrySet()) {
                if (e.getKey().length() != 1) continue;
                JsonObject g = e.getValue().getAsJsonObject();
                glyphs.put(e.getKey().charAt(0), new Glyph(g.get("x").getAsInt(), g.get("y").getAsInt(), g.get("w").getAsInt(),
                        g.get("h").getAsInt(), g.get("xoff").getAsInt(), g.get("yoff").getAsInt(), g.get("adv").getAsInt()));
            }
            return new Font(o.get("line_height").getAsInt(), o.get("ascent").getAsInt(), o.get("space_advance").getAsInt(), glyphs);
        } catch (Exception e) {
            Assets.warnOnce("glyphs", "Broken glyphs.json, using fallback drawing: " + e);
            return new Font(12, 10, 3, new HashMap<>());
        }
    }

    boolean has(char c) {
        return glyphs.containsKey(c);
    }

    private Glyph glyph(char c) {
        Glyph g = glyphs.get(c);
        return g != null ? g : glyphs.get('?');
    }

    int advance(char c) {
        if (c == ' ') return spaceAdvance;
        Glyph g = glyph(c);
        return g != null ? g.adv : 6;
    }

    int width(String s) {
        int w = 0;
        for (int i = 0; i < s.length(); i++) w += advance(s.charAt(i));
        return w;
    }

    /** Draws s with its line top at y. */
    void draw(RenderBackend b, String s, float x, float y, int argb) {
        RenderBackend.Texture atlas = glyphs.isEmpty() ? null : Assets.texture(b, ATLAS);
        float tw = atlas == null ? 1 : atlas.width(), th = atlas == null ? 1 : atlas.height();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            Glyph g = c == ' ' ? null : glyph(c);
            if (c != ' ' && (atlas == null || g == null)) {
                b.fill(x, y + 3, advance(c) - 1, 7, argb & 0x00FFFFFF | 0x90000000);
            } else if (g != null && g.w > 0) {
                b.blit(atlas, x + g.xoff, y + g.yoff, g.w, g.h, g.x / tw, g.y / th, (g.x + g.w) / tw, (g.y + g.h) / th, argb);
            }
            x += advance(c);
        }
    }

    /** Text with optional fake bold (drawn twice 1 px apart) and drop shadow. */
    void draw(RenderBackend b, String s, float x, float y, int argb, boolean bold, boolean shadow) {
        if (shadow) {
            int sc = (argb & 0xFF000000) | ((argb & 0xFCFCFC) >> 2);
            draw(b, s, x + 1, y + 1, sc);
            if (bold) draw(b, s, x + 2, y + 1, sc);
        }
        draw(b, s, x, y, argb);
        if (bold) draw(b, s, x + 1, y, argb);
    }
}
