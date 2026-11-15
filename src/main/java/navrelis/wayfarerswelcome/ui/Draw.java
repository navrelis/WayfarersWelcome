package navrelis.wayfarerswelcome.ui;

import navrelis.wayfarerswelcome.render.RenderBackend;

/** GUI sprites from gui.json: nine-slice (edges stretched) or plain, with fill fallbacks. */
final class Draw {
    private Draw() {}

    static RenderBackend.Texture texture(RenderBackend b, String sprite) {
        return Assets.texture(b, Assets.get().sprite(sprite).path());
    }

    static void sprite(RenderBackend b, String name, float x, float y, float w, float h) {
        if (w <= 0 || h <= 0) return;
        Assets.Sprite s = Assets.get().sprite(name);
        RenderBackend.Texture t = Assets.texture(b, s.path());
        if (t == null) {
            fallback(b, name, x, y, w, h);
            return;
        }
        int[] sl = s.slice();
        if (sl == null || w < sl[0] + sl[2] || h < sl[1] + sl[3]) {
            b.blit(t, x, y, w, h, 0, 0, 1, 1, Palette.WHITE);
            return;
        }
        float tw = t.width(), th = t.height();
        float[] xs = {x, x + sl[0], x + w - sl[2], x + w};
        float[] ys = {y, y + sl[1], y + h - sl[3], y + h};
        float[] us = {0, sl[0] / tw, (tw - sl[2]) / tw, 1};
        float[] vs = {0, sl[1] / th, (th - sl[3]) / th, 1};
        for (int j = 0; j < 3; j++) {
            for (int i = 0; i < 3; i++) {
                float pw = xs[i + 1] - xs[i], ph = ys[j + 1] - ys[j];
                if (pw > 0 && ph > 0) b.blit(t, xs[i], ys[j], pw, ph, us[i], vs[j], us[i + 1], vs[j + 1], Palette.WHITE);
            }
        }
    }

    /** Where a span of size inner starts to sit in the middle of [start, start + outer): a whole screen pixel (a half GUI pixel at most off). */
    static float centre(RenderBackend b, float start, float outer, float inner) {
        float scale = b.guiScale();
        return Math.round((start + (outer - inner) / 2) * scale) / scale;
    }

    /** A whole texture centred in a box; false if missing. */
    static boolean imageCentred(RenderBackend b, RenderBackend.Texture t, float x, float y, float w, float h) {
        if (t == null) return false;
        return image(b, t, centre(b, x, w, t.width()), centre(b, y, h, t.height()), t.width(), t.height());
    }

    private static void fallback(RenderBackend b, String name, float x, float y, float w, float h) {
        int c = Palette.fallback(name);
        switch (name) {
            case "frame" -> {
                b.fill(x, y, w, 8, c);
                b.fill(x, y + h - 8, w, 8, c);
                b.fill(x, y + 8, 8, h - 16, c);
                b.fill(x + w - 8, y + 8, 8, h - 16, c);
                outline(b, x + 3, y + 3, w - 6, h - 6, Palette.GOLD);
            }
            case "divider", "progress_fill", "speech_tail", "ram_ok", "ram_warn", "ram_bad" -> b.fill(x, y, w, h, c);
            default -> {
                b.fill(x, y, w, h, c);
                outline(b, x, y, w, h, darker(c));
            }
        }
    }

    static void outline(RenderBackend b, float x, float y, float w, float h, int c) {
        b.fill(x, y, w, 1, c);
        b.fill(x, y + h - 1, w, 1, c);
        b.fill(x, y + 1, 1, h - 2, c);
        b.fill(x + w - 1, y + 1, 1, h - 2, c);
    }

    private static int darker(int c) {
        return (c & 0xFF000000) | ((c & 0xFEFEFE) >> 1);
    }

    /** A whole texture at x,y scaled to w,h; false if missing. */
    static boolean image(RenderBackend b, RenderBackend.Texture t, float x, float y, float w, float h) {
        if (t == null) return false;
        b.blit(t, x, y, w, h, 0, 0, 1, 1, Palette.WHITE);
        return true;
    }
}
