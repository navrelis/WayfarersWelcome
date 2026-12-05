package navrelis.wayfarerswelcome.ui;

import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The boot guide's launch intro, about two seconds: the Wayfarer rises in large in the middle of the background, waves
 * over a "Welcome, traveller!" caption card (without a mascot the pack's logo does this, {@link #drawLogo}), then glides and shrinks to her place at the site's bottom right while the site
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
    /** CSS px: how far she rises, the caption's slide, the gap between her feet and the ribbon, the ribbon's height. */
    private static final int RISE_BY = 36, CAPTION_BY = 10, GAP = 10, RIBBON_H = 40, RIBBON_PAD = 14;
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

    /** Whole device pixels per mascot texel in the middle: about two fifths of the window's height, at least 2. */
    static int upscale(int deviceHeight, int frameH) {
        return Math.max(2, deviceHeight * 2 / 5 / frameH);
    }

    // ---- drawing ----

    /** Draws the intro's foreground at t over whatever is below; target = the mascot's place at the bottom right; font: the nav font. */
    static void draw(RenderBackend b, float t, GuideView.Rect target, Font font, Assets.Mascot m) {
        int w = b.guiWidth(), h = b.guiHeight();
        float s = b.guiScale();
        int fw = m != null ? m.frameW() : 44, fh = m != null ? m.frameH() : 48;
        // device px per texel: large in the middle, the guide's size at her place; whole numbers all the way, so the art stays crisp
        int big = upscale(Math.round(h * s), fh), small = Math.round(GuiScale.art(s, GuideView.MASCOT_ART) * s);
        float k = big / s;
        // her and the ribbon as one group, a little above the middle
        int top = Math.round((h - fh * k - GAP - RIBBON_H) / 2 - h / 24f), cx = w / 2;
        float g = glide(t);
        float n = Math.round(lerp(big, small, g)) / s;
        float x = lerp(cx - fw * k / 2f, target.x(), g), y = lerp(top + rise(t), target.y(), g);
        wayfarer(b, m, frame(m, t), snap(x, s), snap(y, s), fw * n, fh * n, alpha(opacity(t)));
        float c = caption(t);
        if (c > 0) ribbon(b, font, cx, Math.round(top + fh * k + GAP + (1 - c) * CAPTION_BY), alpha(c));
    }

    /**
     * The intro without a mascot, same timing: the pack's logo rises in large in the middle over the caption, then glides
     * and shrinks into the header's logo (target; null: it fades with the guide coming in).
     */
    static void drawLogo(RenderBackend b, float t, GuideView.Rect target, Font font) {
        int w = b.guiWidth(), h = b.guiHeight();
        float s = b.guiScale();
        int big = logoSize(h);
        int top = Math.round((h - big - GAP - RIBBON_H) / 2f - h / 24f), cx = w / 2;
        float g = target == null ? 0 : glide(t), n = lerp(big, SiteHeader.LOGO, g);
        float x = lerp(cx - big / 2f, target == null ? 0 : target.x(), g), y = lerp(top + rise(t), target == null ? 0 : target.y(), g);
        float a = opacity(t) * (target == null ? 1 - guide(t) : 1);
        RenderBackend.Texture logo = Assets.texture(b, Branding.get().logo(), Math.round(big * s), Math.round(big * s));
        if (logo != null) b.blit(logo, snap(x, s), snap(y, s), snap(n, s), snap(n, s), 0, 0, 1, 1, alpha(a) << 24 | 0xFFFFFF);
        float c = caption(t);
        if (c > 0) ribbon(b, font, cx, Math.round(top + big + GAP + (1 - c) * CAPTION_BY), alpha(c));
    }

    /** The logo's side in the middle, CSS px: a quarter of the window's height, 64 to 160. */
    static int logoSize(int guiHeight) {
        return Math.max(64, Math.min(160, guiHeight / 4));
    }

    private static void wayfarer(RenderBackend b, Assets.Mascot m, String frame, float x, float y, float w, float h, int alpha) {
        RenderBackend.Texture sheet = m == null ? null : Assets.texture(b, m.sheet());
        if (sheet == null) { // the guide's fallback figure, scaled
            float s = b.guiScale();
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

    /** The caption on a site card (surface-2, strong hairline border, rounded), centred on cx; font: the site's nav font. */
    private static void ribbon(RenderBackend b, Font font, int cx, int y, int alpha) {
        WikiTheme t = WikiTheme.site();
        int tw = (int) Math.ceil(font.width(CAPTION)), rw = tw + 2 * RIBBON_PAD + 4, x = cx - rw / 2;
        float a = alpha / 255f;
        int border = SiteDraw.over(SiteList.lineStrong(t), t.surface2());
        SiteDraw.framed(b, x, y, rw, RIBBON_H, 12, SiteDraw.alpha(t.surface2(), a), SiteDraw.alpha(border, a));
        font.drawLeft(b, CAPTION, x + (rw - tw) / 2, y, RIBBON_H, SiteDraw.alpha(t.heading(), a));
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
    private static float snap(float v, float scale) {
        return Math.round(v * scale) / (float) scale;
    }

    static int alpha(float f) {
        return Math.round(255 * Math.max(0, Math.min(1, f)));
    }
}
