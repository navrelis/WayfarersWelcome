package navrelis.wayfarerswelcome.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.Inflater;

/**
 * A high-resolution master of a font face (font/body/body, font/display/&lt;role&gt;: .json metrics + .alpha coverage, baked
 * by tools/font/BakeBodyFont.java) that makes the face at any device pixel size: every glyph is area-resampled (the
 * coverage of each device pixel, like an antialiasing rasteriser) with its pen origin and baseline on whole device pixels.
 * Advances and kerning are the font's at the exact size, so a text is as wide as in a browser; a master with an optical size
 * range ("opsz": the body) interpolates its advances for the CSS size like the site's font-optical-sizing: auto.
 */
final class Face {
    /** adv at the master's smallest optical size, advDisplay at its largest (the same without an opsz range). */
    record Glyph(int x, int y, int w, int h, int xoff, int yoff, float adv, float advDisplay) {}

    /**
     * The face at one CSS size and device scale: an atlas of size device px (white, alpha = coverage; shared by every size within a
     * quarter device px), glyph offsets from the pen origin and the baseline, advances, space, ascent and descent in device px at the
     * exact size; kerning in master px by {@link #pair}, kernScale device px per master px.
     */
    record Strike(float size, int width, int height, int[] argb, Map<Character, Glyph> glyphs, Map<Integer, Float> kerning, float kernScale,
            float space, float ascent, float descent) {}

    final String name;
    private final float size, ascent, descent, space, spaceDisplay;
    /** The CSS sizes of adv and advDisplay; both 0 without an opsz range. */
    private final float opszText, opszDisplay;
    private final int width, height;
    private final byte[] alpha;
    private final Map<Character, Glyph> glyphs;
    private final Map<Integer, Float> kerning;
    /** The most recently used sizes (fluid CSS sizes make a new one with every window width); an evicted one is made again, identical. */
    private final Lru<String, Strike> strikes = new Lru<>(32);
    /** Atlases by device size in quarter px. */
    private final Lru<Integer, Strike> atlases = new Lru<>(32);

    private Face(String name, float size, float ascent, float descent, float space, float spaceDisplay, float opszText, float opszDisplay, int width,
            int height, byte[] alpha, Map<Character, Glyph> glyphs, Map<Integer, Float> kerning) {
        this.name = name;
        this.size = size;
        this.ascent = ascent;
        this.descent = descent;
        this.space = space;
        this.spaceDisplay = spaceDisplay;
        this.opszText = opszText;
        this.opszDisplay = opszDisplay;
        this.width = width;
        this.height = height;
        this.alpha = alpha;
        this.glyphs = glyphs;
        this.kerning = kerning;
    }

    /** The kerning key of the pair a, b. */
    static int pair(char a, char b) {
        return a << 16 | b;
    }

    /** The master at base (+ ".json", ".alpha"), or null if missing or broken (logged once). */
    static Face load(String base) {
        JsonObject o = Assets.json(base + ".json");
        if (o == null) return null;
        try (InputStream in = Face.class.getResourceAsStream(base + ".alpha")) {
            if (in == null) {
                Assets.warnOnce(base, "Missing " + base + ".alpha, using the pixel font");
                return null;
            }
            int w = o.get("width").getAsInt(), h = o.get("height").getAsInt();
            byte[] alpha = new byte[w * h];
            Inflater inf = new Inflater();
            inf.setInput(in.readAllBytes());
            int n = 0;
            while (n < alpha.length && !inf.finished()) n += inf.inflate(alpha, n, alpha.length - n);
            inf.end();
            Map<Character, Glyph> glyphs = new HashMap<>();
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("glyphs").entrySet()) {
                if (e.getKey().length() != 1) continue;
                JsonObject g = e.getValue().getAsJsonObject();
                float adv = g.get("adv").getAsFloat();
                glyphs.put(e.getKey().charAt(0), new Glyph(g.get("x").getAsInt(), g.get("y").getAsInt(), g.get("w").getAsInt(), g.get("h").getAsInt(),
                        g.get("xoff").getAsInt(), g.get("yoff").getAsInt(), adv, g.has("adv_display") ? g.get("adv_display").getAsFloat() : adv));
            }
            Map<Integer, Float> kerning = new HashMap<>();
            if (o.has("kerning")) {
                for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("kerning").entrySet()) {
                    if (e.getKey().length() == 2) kerning.put(pair(e.getKey().charAt(0), e.getKey().charAt(1)), e.getValue().getAsFloat());
                }
            }
            float space = o.get("space_advance").getAsFloat();
            JsonArray opsz = o.has("opsz") ? o.getAsJsonArray("opsz") : null;
            return new Face(base.substring(base.lastIndexOf('/') + 1), o.get("size").getAsFloat(), o.get("ascent").getAsFloat(),
                    o.get("descent").getAsFloat(), space, o.has("space_advance_display") ? o.get("space_advance_display").getAsFloat() : space,
                    opsz == null ? 0 : opsz.get(0).getAsFloat(), opsz == null ? 0 : opsz.get(1).getAsFloat(), w, h, alpha, glyphs, kerning);
        } catch (Exception e) {
            Assets.warnOnce(base, "Broken font master " + base + ", using the pixel font: " + e);
            return null;
        }
    }

    /**
     * The face at cssSize CSS px with a CSS line height of cssLine, drawn at scale device px per CSS px. The baseline sits where
     * a browser puts it (half-leading above the ascent), rounded to a whole device pixel.
     */
    Font font(float cssSize, float cssLine, float scale) {
        Strike s = strike(cssSize, scale);
        float lineDev = cssLine * scale;
        int baseline = Math.round((lineDev - s.ascent - s.descent) / 2 + s.ascent);
        return Font.of("font:" + name + "@" + s.size, s, scale, Math.max(1, Math.round(cssLine)), baseline);
    }

    /**
     * The face at cssSize CSS px drawn at scale device px per CSS px: advances for cssSize * scale device px, not rounded (nor does
     * a browser), the glyphs drawn at that size within a quarter device px.
     */
    Strike strike(float cssSize, float scale) {
        return strikes.get(cssSize + "x" + scale, k -> {
            float px = cssSize * scale, r = px / size;
            float t = opszDisplay > opszText ? Math.clamp((cssSize - opszText) / (opszDisplay - opszText), 0f, 1f) : 0;
            Strike a = atlases.get(Math.max(4, Math.round(px * 4)), q -> atlas(q / 4f));
            Map<Character, Glyph> out = new HashMap<>();
            for (Map.Entry<Character, Glyph> e : a.glyphs.entrySet()) {
                Glyph g = glyphs.get(e.getKey()), ag = e.getValue();
                float adv = (g.adv + (g.advDisplay - g.adv) * t) * r;
                out.put(e.getKey(), new Glyph(ag.x, ag.y, ag.w, ag.h, ag.xoff, ag.yoff, adv, adv));
            }
            return new Strike(a.size, a.width, a.height, a.argb, out, kerning, r, (space + (spaceDisplay - space) * t) * r, ascent * r, descent * r);
        });
    }

    /** The glyphs resampled to px device px (no advances). */
    private Strike atlas(float px) {
        float r = px / size;
        List<Character> keys = new ArrayList<>(glyphs.keySet());
        keys.sort(null);
        Map<Character, int[]> boxes = new HashMap<>();
        Map<Character, float[]> coverage = new HashMap<>();
        for (char c : keys) {
            Glyph g = glyphs.get(c);
            if (g.w == 0 || g.h == 0) continue;
            int x0 = (int) Math.floor(g.xoff * r), x1 = (int) Math.ceil((g.xoff + g.w) * r);
            int y0 = (int) Math.floor(g.yoff * r), y1 = (int) Math.ceil((g.yoff + g.h) * r);
            float[][] wx = taps(x0, x1, g.xoff, g.w, r), wy = taps(y0, y1, g.yoff, g.h, r);
            int dw = x1 - x0, dh = y1 - y0;
            float[] cov = new float[dw * dh];
            float norm = r * r / 255f;
            for (int j = 0; j < dh; j++) {
                float[] ty = wy[j];
                int ly0 = (int) ty[0];
                for (int i = 0; i < dw; i++) {
                    float[] tx = wx[i];
                    int lx0 = (int) tx[0];
                    float sum = 0;
                    for (int b = 1; b < ty.length; b++) {
                        int row = (g.y + ly0 + b - 1) * width + g.x + lx0;
                        float rowSum = 0;
                        for (int a = 1; a < tx.length; a++) rowSum += (alpha[row + a - 1] & 0xFF) * tx[a];
                        sum += rowSum * ty[b];
                    }
                    cov[j * dw + i] = Math.min(1, sum * norm);
                }
            }
            boxes.put(c, new int[] {x0, y0, dw, dh});
            coverage.put(c, cov);
        }
        // shelf packing in character order, 1 px gap
        int area = 0;
        for (int[] bx : boxes.values()) area += (bx[2] + 1) * (bx[3] + 1);
        int aw = Math.max(16, Integer.highestOneBit((int) Math.ceil(Math.sqrt(area * 1.2)) - 1) << 1);
        Map<Character, int[]> pos = new HashMap<>();
        int x = 0, y = 0, row = 0;
        for (char c : keys) {
            int[] bx = boxes.get(c);
            if (bx == null) continue;
            if (x + bx[2] > aw) {
                x = 0;
                y += row + 1;
                row = 0;
            }
            pos.put(c, new int[] {x, y});
            x += bx[2] + 1;
            row = Math.max(row, bx[3]);
        }
        int ah = Math.max(1, y + row);
        int[] argb = new int[aw * ah];
        Map<Character, Glyph> out = new HashMap<>();
        for (char c : keys) {
            int[] bx = boxes.get(c), p = pos.get(c);
            if (bx == null) {
                out.put(c, new Glyph(0, 0, 0, 0, 0, 0, 0, 0));
                continue;
            }
            float[] cov = coverage.get(c);
            for (int j = 0; j < bx[3]; j++) {
                for (int i = 0; i < bx[2]; i++) argb[(p[1] + j) * aw + p[0] + i] = Math.round(cov[j * bx[2] + i] * 255) << 24 | 0xFFFFFF;
            }
            out.put(c, new Glyph(p[0], p[1], bx[2], bx[3], bx[0], bx[1], 0, 0));
        }
        return new Strike(px, aw, ah, argb, out, Map.of(), 0, 0, 0, 0);
    }

    /**
     * Per device pixel d in [d0, d1): {first master pixel (glyph-local), weight of it, weight of the next, ...}: how much of each
     * master pixel of the glyph (offset off, length n) lies in the device pixel's box [d / r, (d + 1) / r).
     */
    private static float[][] taps(int d0, int d1, int off, int n, float r) {
        float[][] t = new float[d1 - d0][];
        for (int d = d0; d < d1; d++) {
            double a = d / r - off, b = (d + 1) / r - off;
            int k0 = Math.max(0, (int) Math.floor(a)), k1 = Math.min(n, (int) Math.ceil(b));
            float[] w = new float[Math.max(0, k1 - k0) + 1];
            w[0] = k0;
            for (int k = k0; k < k1; k++) w[k - k0 + 1] = (float) (Math.min(b, k + 1) - Math.max(a, k));
            t[d - d0] = w;
        }
        return t;
    }
}
