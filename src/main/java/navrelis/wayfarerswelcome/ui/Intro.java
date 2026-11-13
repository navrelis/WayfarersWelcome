package navrelis.wayfarerswelcome.ui;

import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The boot guide's launch intro, about two seconds: the Wayfarer rises in large in the middle of the background, waves
 * over a "Welcome, traveller!" ribbon, then glides and shrinks to her place in the guide's bottom strip while the guide
 * fades in. Pure timing plus drawing; the guide decides when it runs. It plays once per run of the game: the start time
 * is kept here on the caller's monotonic clock, so a guide made again after the early window continues where the first
 * one was. Every draw starts on a whole screen pixel.
 */
final class Intro {
    /** Seconds; the guide is fully in at LENGTH. */
    static final float LENGTH = 2.2f;
    /** Rise in, the first wave frame, caption in and out, guide fade, glide to the strip (seconds). */
    private static final float RISE = 0.45f, FADE_IN = 0.3f, WAVE_AT = 0.2f, CAPTION_IN = 0.35f, CAPTION_SHOWN = 0.6f,
            CAPTION_OUT = 1.45f, CAPTION_GONE = 1.65f, GUIDE_FROM = 1.5f, GUIDE_IN = 2.1f, GLIDE_FROM = 1.55f;
    /** GUI pixels: how far she rises, the caption's slide, the gap between her feet and the ribbon, the ribbon's height. */
    private static final int RISE_BY = 14, CAPTION_BY = 4, GAP = 4, RIBBON_H = 16, RIBBON_PAD = 5;
    static final String CAPTION = "Welcome, traveller!";
    /** She waves, then is happy; the last happy frame holds until she lands. */
    private static final String[] SEQUENCE = {"wave", "happy"};

    private static double startedAt = Double.NaN;
    private static boolean skipped;

    private Intro() {}

    /** Forgets this run's intro (tests). */
    static synchronized void resetRun() {
        startedAt = Double.NaN;
        skipped = false;
    }

    /** Seconds into this run's intro at now (seconds, monotonic); the first call starts it. LENGTH once over or skipped. */
    static synchronized float time(double now) {
        if (Double.isNaN(startedAt)) startedAt = now;
        return skipped ? LENGTH : (float) Math.max(0, Math.min(LENGTH, now - startedAt));
    }

    /** Jumps to the end for the rest of the run (a click or key during the intro). */
    static synchronized void skip() {
        skipped = true;
    }

    // ---- timeline (t = seconds into the intro) ----

    /** How far the guide has faded in, 0..1. */
    static float guide(float t) {
        return smooth(ramp(t, GUIDE_FROM, GUIDE_IN));
    }

    /** How far she has glided from the middle to the strip, 0..1. */
    static float glide(float t) {
        float x = ramp(t, GLIDE_FROM, LENGTH);
        return x < 0.5f ? 4 * x * x * x : 1 - (float) Math.pow(-2 * x + 2, 3) / 2;
    }

    /** The caption ribbon's opacity, 0..1. */
    static float caption(float t) {
        return smooth(Math.min(ramp(t, CAPTION_IN, CAPTION_SHOWN), 1 - ramp(t, CAPTION_OUT, CAPTION_GONE)));
    }

    /** The Wayfarer's opacity, 0..1. */
    static float opacity(float t) {
        return smooth(ramp(t, 0, FADE_IN));
    }

    /** GUI pixels she still sits below her place in the middle; a small overshoot at the end of the rise. */
    static float rise(float t) {
        float x = ramp(t, 0, RISE) - 1, c = 1.70158f; // ease out back
        return (-(c + 1) * x * x * x - c * x * x) * RISE_BY;
    }

    /** The mascot frame at t: the first idle pose, the wave, then the happy hop, holding its last frame. */
    static String frame(Assets.Mascot m, float t) {
        String last = "idle_0";
        float ms = (t - WAVE_AT) * 1000;
        if (m == null || ms < 0) return last;
        for (String name : SEQUENCE) {
            Assets.Anim a = m.anims().get(name);
            if (a == null) continue;
            for (int i = 0; i < a.frames().size(); i++) {
                last = a.frames().get(i);
                if ((ms -= a.ms()[i]) < 0) return last;
            }
        }
        return last;
    }

    /** Whole GUI pixels per mascot texel in the middle: about two fifths of the height, 2x to 4x. */
    static int upscale(int guiHeight, int frameH) {
        return Math.max(2, Math.min(4, guiHeight * 2 / 5 / frameH));
    }

    // ---- drawing ----

    /** Draws the intro's foreground at t over whatever is below; target = her place in the bottom strip. */
    static void draw(RenderBackend b, float t, GuideView.Rect target, Font font) {
        int w = b.guiWidth(), h = b.guiHeight(), s = Math.max(1, b.guiScale());
        Assets.Mascot m = Assets.get().mascot;
        int fw = m != null ? m.frameW() : 44, fh = m != null ? m.frameH() : 48, k = upscale(h, fh);
        // her and the ribbon as one group, a little above the middle
        int top = (h - fh * k - GAP - RIBBON_H) / 2 - h / 24, cx = w / 2;
        float g = glide(t);
        float x = lerp(cx - fw * k / 2f, target.x(), g), y = lerp(top + rise(t), target.y(), g);
        float x0 = snap(x, s), y0 = snap(y, s), x1 = snap(x + lerp(fw * k, fw, g), s), y1 = snap(y + lerp(fh * k, fh, g), s);
        wayfarer(b, m, frame(m, t), x0, y0, x1 - x0, y1 - y0, alpha(opacity(t)));
        float c = caption(t);
        if (c > 0) ribbon(b, font, cx, top + fh * k + GAP + Math.round((1 - c) * CAPTION_BY), alpha(c));
    }

    private static void wayfarer(RenderBackend b, Assets.Mascot m, String frame, float x, float y, float w, float h, int alpha) {
        RenderBackend.Texture sheet = m == null ? null : Assets.texture(b, GuideView.MASCOT);
        if (sheet == null) { // the guide's fallback figure, scaled
            int s = Math.max(1, b.guiScale());
            float k = w / 44;
            b.fill(snap(x + 12 * k, s), snap(y + 16 * k, s), snap(20 * k, s), snap(32 * k, s), alpha << 24 | Palette.PLUM & 0xFFFFFF);
            b.fill(snap(x + 14 * k, s), snap(y + 4 * k, s), snap(16 * k, s), snap(14 * k, s), alpha << 24 | Palette.PARCHMENT & 0xFFFFFF);
            return;
        }
        int[] f = m.frames().get(frame);
        if (f == null) return;
        float sw = sheet.width(), sh = sheet.height();
        b.blit(sheet, x, y, w, h, f[0] / sw, f[1] / sh, (f[0] + m.frameW()) / sw, (f[1] + m.frameH()) / sh, alpha << 24 | 0xFFFFFF);
    }

    /** The caption on a tab ribbon with a notched end on both sides (the right end mirrored to the left), centred on cx. */
    private static void ribbon(RenderBackend b, Font font, int cx, int y, int alpha) {
        int tw = (int) Math.ceil(font.width(CAPTION));
        RenderBackend.Texture t = Draw.texture(b, "tab");
        int[] slice = Assets.get().sprite("tab").slice();
        int end = slice != null ? slice[2] : 6, rw = tw + 2 * (end + RIBBON_PAD), x = cx - rw / 2;
        if (t == null) {
            b.fill(x, y, rw, RIBBON_H, alpha << 24 | Palette.PLUM & 0xFFFFFF);
        } else {
            float u = (t.width() - end) / (float) t.width(), body = slice != null ? slice[0] / (float) t.width() : 0.15f;
            int tint = alpha << 24 | 0xFFFFFF;
            b.blit(t, x, y, end, RIBBON_H, 1, 0, u, 1, tint);
            b.blit(t, x + end, y, rw - 2 * end, RIBBON_H, body, 0, u, 1, tint);
            b.blit(t, x + rw - end, y, end, RIBBON_H, u, 0, 1, 1, tint);
        }
        font.draw(b, CAPTION, x + (rw - tw) / 2, y + 2, alpha << 24 | Palette.CREAM & 0xFFFFFF, true);
    }

    // ---- helpers ----

    /** 0 before from, 1 after to, linear between. */
    private static float ramp(float t, float from, float to) {
        return Math.max(0, Math.min(1, (t - from) / (to - from)));
    }

    private static float smooth(float x) {
        return x * x * (3 - 2 * x);
    }

    private static float lerp(float a, float b, float f) {
        return a + (b - a) * f;
    }

    /** Rounded to a whole screen pixel. */
    private static float snap(float v, int scale) {
        return Math.round(v * scale) / (float) scale;
    }

    static int alpha(float f) {
        return Math.round(255 * Math.max(0, Math.min(1, f)));
    }
}
