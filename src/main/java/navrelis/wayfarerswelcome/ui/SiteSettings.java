package navrelis.wayfarerswelcome.ui;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.audio.Sfx;
import navrelis.wayfarerswelcome.content.PlayerState;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The guide's settings as a card in the website look (the wiki header's dropdown style): the guide's sound volume (mute
 * button, slider), the guide's GUI size, switches for the mascot's blips and the Wayfarer's voice lines and, at boot, for
 * continuing automatically. It changes only the guide, never Minecraft's volume or GUI scale. Changes apply at once; the
 * player state is saved when a slider drag ends or a control is clicked, not on every drag frame. Layout, input and drawing
 * only: no Minecraft classes.
 */
final class SiteSettings {
    /** CSS px (the site's cards: radius 12, buttons 36 high with radius 8, pill switches 44 x 24). */
    static final int PAD = 16, ROW_H = 36, ROW_GAP = 8, EYEBROW_H = 24, EYEBROW_GAP = 10, RADIUS = 12, BUTTON_RADIUS = 8, LABEL_GAP = 24, GAP = 8;
    static final int KNOB = 18, TRACK_H = 6, TRACK_INSET = KNOB / 2, WHEEL_STEP = 5, MIN_SLIDER = 56, MAX_SLIDER = 180;
    static final int PILL_W = 44, PILL_H = 24, PILL_KNOB = 18;
    /** CSS px per art pixel of the speaker icon (drawn at a whole number of device px each). */
    private static final float ICON_ART = 2;
    private static final String SOUND = "Guide sounds", SIZE = "Guide size", MASCOT = "Mascot sounds", VOICE = "Voice lines",
            AUTO = "Continue automatically", AUTO_SHORT = "Auto-continue";
    /** CSS px between the labels and the controls when the card is squeezed. */
    static final int NARROW_LABEL_GAP = 12, NARROW_MIN_SLIDER = 40;

    enum Control { MUTE, SLIDER, MINUS, PLUS, MASCOT, VOICE, AUTO }

    /** One control's hit box and its row's box (label to the end of its value, the area of a switch and the wheel). */
    private record Item(Control control, GuideView.Rect box, GuideView.Rect row) {}

    private final PlayerState state;
    private final Path stateFile;
    private GuideView.Rect card = new GuideView.Rect(0, 0, 0, 0);
    private final List<Item> items = new ArrayList<>();
    private SitePage.Fonts fonts;
    private int labelX, valueX, valueW, labelGap = LABEL_GAP;
    /** The continue-automatically row's label; the short one when the card has to fit a narrow window. */
    String autoLabel = AUTO; // package-private for tests
    private boolean boot, dragging;
    /** The mascot sounds and voice lines rows are shown (not without a mascot; no voice row for a pack mascot without voice files). */
    private boolean mascotRow = true, voiceRow = true;

    SiteSettings(PlayerState state, Path stateFile) {
        this.state = state;
        this.stateFile = stateFile;
    }

    /** Which mascot rows the card has; set before {@link #layout}. */
    void mascotRows(boolean sounds, boolean voice) {
        mascotRow = sounds;
        voiceRow = voice;
    }

    /** Puts the saved volume and size to work: the guide's sounds and GUI scale. */
    static void apply(PlayerState s) {
        Sfx.setPlayerVolume(s.sfxVolume, s.sfxMuted);
        GuiScale.setZoom(s.guideScale);
    }

    // ---- pure parts (unit tests) ----

    /** Sound slider position (0..100) for a mouse x over a track at trackX of width trackW; the knob stays inside the track. */
    static int percentAt(double mouseX, int trackX, int trackW) {
        double range = trackW - 2 * TRACK_INSET;
        if (range <= 0) return 0;
        return clampPercent((int) Math.round((mouseX - trackX - TRACK_INSET) / range * 100));
    }

    /** Left edge of the knob for a percent: the inverse of {@link #percentAt} for the knob's centre. */
    static int knobX(int percent, int trackX, int trackW) {
        return trackX + TRACK_INSET + Math.round(clampPercent(percent) * (trackW - 2 * TRACK_INSET) / 100f) - KNOB / 2;
    }

    /** One mouse wheel notch: 5 % per notch, up (positive) is louder. */
    static int wheelPercent(int percent, double amount) {
        return clampPercent(percent + (int) Math.signum(amount) * WHEEL_STEP);
    }

    static int clampPercent(int p) {
        return Math.max(0, Math.min(100, p));
    }

    /** "-" button: the next smaller guide size step (percent of auto). Stays at the smallest. */
    static int smaller(int percent) {
        int cur = GuiScale.snap(percent);
        for (int i = GuiScale.ZOOMS.length - 1; i >= 0; i--) if (GuiScale.ZOOMS[i] < cur) return GuiScale.ZOOMS[i];
        return cur;
    }

    /** "+" button: the next larger step. Stays at the largest. */
    static int larger(int percent) {
        int cur = GuiScale.snap(percent);
        for (int z : GuiScale.ZOOMS) if (z > cur) return z;
        return cur;
    }

    static boolean canShrink(int percent) {
        return GuiScale.snap(percent) > GuiScale.ZOOMS[0];
    }

    static boolean canGrow(int percent) {
        return GuiScale.snap(percent) < GuiScale.ZOOMS[GuiScale.ZOOMS.length - 1];
    }

    /** "Auto" (100 %, the display scale) or "125%". */
    static String sizeLabel(int percent) {
        int z = GuiScale.snap(percent);
        return z == GuiScale.AUTO ? "Auto" : z + "%";
    }

    // ---- layout ----

    /**
     * Lays the card out with its top-right corner at (right, top) and returns it. Rows: guide sounds, guide size, mascot
     * sounds and voice lines (when {@link #mascotRows} keeps them), and, when boot, continue automatically. The card is as wide as its content (the slider shrinks
     * first), at most {@code right - SiteHeader.GUTTER} wide, so with right = window width - GUTTER it keeps a gutter on
     * both sides.
     */
    GuideView.Rect layout(int right, int top, SitePage.Fonts fonts, boolean boot) {
        this.fonts = fonts;
        this.boot = boot;
        Font body = fonts.body();
        autoLabel = AUTO;
        labelGap = LABEL_GAP;
        int labelW = labelWidth(body);
        valueW = (int) Math.ceil(body.width("100%"));
        int sizeW = 0;
        for (int z : GuiScale.ZOOMS) sizeW = Math.max(sizeW, (int) Math.ceil(body.width(sizeLabel(z))));
        int switchW = PILL_W + GAP + 2 + (int) Math.ceil(Math.max(body.width("On"), body.width("Off")));
        int sizeRowW = ROW_H + GAP + sizeW + GAP + ROW_H;
        int fixed = ROW_H + GAP + GAP + valueW; // the sound row without its slider
        int maxW = Math.max(2 * PAD + 100, right - SiteHeader.GUTTER);

        int controls = Math.max(Math.max(sizeRowW, switchW), fixed + MAX_SLIDER);
        int w = 2 * PAD + labelW + labelGap + controls, minSlider = MIN_SLIDER;
        // too narrow: the slider gives way first; when even its shortest does not fit, the longest label, the gap after the labels
        // and then the slider's shortest give way too
        if (2 * PAD + labelW + labelGap + Math.max(Math.max(sizeRowW, switchW), fixed + MIN_SLIDER) > maxW) {
            autoLabel = AUTO_SHORT;
            labelGap = NARROW_LABEL_GAP;
            labelW = labelWidth(body);
            minSlider = NARROW_MIN_SLIDER;
            w = 2 * PAD + labelW + labelGap + controls;
        }
        w = Math.min(w, maxW);
        int sliderW = Math.max(minSlider, Math.min(MAX_SLIDER, w - 2 * PAD - labelW - labelGap - fixed));
        List<Control> switches = new ArrayList<>();
        if (mascotRow) switches.add(Control.MASCOT);
        if (voiceRow) switches.add(Control.VOICE);
        if (boot) switches.add(Control.AUTO);
        int rows = 2 + switches.size();
        int h = PAD + EYEBROW_H + EYEBROW_GAP + rows * ROW_H + (rows - 1) * ROW_GAP + PAD;
        int x = right - w;
        card = new GuideView.Rect(x, top, w, h);

        labelX = x + PAD;
        int cx = labelX + labelW + labelGap;
        int y = top + PAD + EYEBROW_H + EYEBROW_GAP;
        int rowEnd = x + w - PAD;
        items.clear();
        valueX = cx + ROW_H + GAP + sliderW + GAP;
        GuideView.Rect row = new GuideView.Rect(labelX, y, rowEnd - labelX, ROW_H);
        items.add(new Item(Control.MUTE, new GuideView.Rect(cx, y, ROW_H, ROW_H), row));
        items.add(new Item(Control.SLIDER, new GuideView.Rect(cx + ROW_H + GAP, y, sliderW, ROW_H), row));
        y += ROW_H + ROW_GAP;
        row = new GuideView.Rect(labelX, y, rowEnd - labelX, ROW_H);
        items.add(new Item(Control.MINUS, new GuideView.Rect(cx, y, ROW_H, ROW_H), row));
        items.add(new Item(Control.PLUS, new GuideView.Rect(cx + ROW_H + GAP + sizeW + GAP, y, ROW_H, ROW_H), row));
        for (Control c : switches) {
            y += ROW_H + ROW_GAP;
            row = new GuideView.Rect(labelX, y, rowEnd - labelX, ROW_H);
            items.add(new Item(c, new GuideView.Rect(cx, y + (ROW_H - PILL_H) / 2, PILL_W, PILL_H), row));
        }
        return card;
    }

    private int labelWidth(Font body) {
        return (int) Math.ceil(Math.max(Math.max(body.width(SOUND), body.width(SIZE)),
                Math.max(Math.max(mascotRow ? body.width(MASCOT) : 0, voiceRow ? body.width(VOICE) : 0), boot ? body.width(autoLabel) : 0)));
    }

    /** The hit box of a control (the whole pill of a switch), or null if it is not shown. */
    GuideView.Rect box(Control c) {
        Item i = item(c);
        return i == null ? null : i.box;
    }

    private Item item(Control c) {
        for (Item i : items) if (i.control == c) return i;
        return null;
    }

    boolean contains(double x, double y) {
        return card.contains(x, y);
    }

    // ---- input ----

    /** True for any click on the card (it takes the click, even between controls); false outside it. */
    boolean mouseClicked(double x, double y) {
        if (!card.contains(x, y)) return false;
        for (Item i : items) {
            if (!i.box.contains(x, y) && !(isSwitch(i.control) && i.row.contains(x, y))) continue;
            switch (i.control) {
                case MUTE -> {
                    state.sfxMuted = !state.sfxMuted;
                    changed();
                }
                case SLIDER -> {
                    dragging = true;
                    setPercent(percentAt(x, i.box.x(), i.box.w()));
                }
                case MINUS -> {
                    if (canShrink(state.guideScale)) {
                        state.guideScale = smaller(state.guideScale);
                        changed();
                    }
                }
                case PLUS -> {
                    if (canGrow(state.guideScale)) {
                        state.guideScale = larger(state.guideScale);
                        changed();
                    }
                }
                case MASCOT -> {
                    state.mascotSounds = !state.mascotSounds;
                    changed();
                }
                case VOICE -> {
                    state.voiceLines = !state.voiceLines;
                    changed();
                }
                case AUTO -> {
                    state.autoContinue = !state.autoContinue;
                    changed();
                }
            }
            return true;
        }
        return true;
    }

    boolean mouseDragged(double x, double y) {
        if (!dragging) return false;
        GuideView.Rect s = item(Control.SLIDER).box;
        setPercent(percentAt(x, s.x(), s.w()));
        return true;
    }

    boolean mouseReleased() {
        if (!dragging) return false;
        dragging = false;
        changed();
        return true;
    }

    /** The wheel over the sound row (label, mute, slider, value) changes the volume; true if it did. */
    boolean mouseScrolled(double x, double y, double amount) {
        if (amount == 0 || items.isEmpty() || !item(Control.SLIDER).row.contains(x, y)) return false;
        setPercent(wheelPercent(percent(), amount));
        changed();
        return true;
    }

    boolean dragging() {
        return dragging;
    }

    int percent() {
        return clampPercent(Math.round(state.sfxVolume * 100));
    }

    private void setPercent(int p) {
        state.sfxVolume = clampPercent(p) / 100f;
        apply(state);
    }

    /** A control was used: put it to work, play the feedback sound and save. */
    private void changed() {
        apply(state);
        Sfx.tab();
        state.save(stateFile);
    }

    private static boolean isSwitch(Control c) {
        return c == Control.MASCOT || c == Control.VOICE || c == Control.AUTO;
    }

    // ---- drawing ----

    void draw(RenderBackend b, WikiTheme t, int mx, int my) {
        if (fonts == null) return;
        Font body = fonts.body();
        int line = SiteDraw.over(SiteList.lineStrong(t), t.surface());
        SiteDraw.framed(b, card.x(), card.y(), card.w(), card.h(), RADIUS, t.surface(), line);
        fonts.label().drawLeft(b, "SETTINGS", labelX, card.y() + PAD, EYEBROW_H, t.accent());

        boolean muted = state.sfxMuted;
        Item sound = item(Control.SLIDER);
        label(b, body, t, SOUND, sound.row);
        button(b, t, item(Control.MUTE).box, true, mx, my);
        speaker(b, t, item(Control.MUTE).box, muted);
        slider(b, t, sound.box, muted);
        String pct = percent() + "%";
        body.drawLeft(b, pct, valueX + valueW - body.width(pct), sound.row.y(), ROW_H, muted ? t.muted() : t.text());

        Item minus = item(Control.MINUS), plus = item(Control.PLUS);
        label(b, body, t, SIZE, minus.row);
        boolean shrink = canShrink(state.guideScale), grow = canGrow(state.guideScale);
        button(b, t, minus.box, shrink, mx, my);
        sign(b, t, minus.box, false, shrink, mx, my);
        button(b, t, plus.box, grow, mx, my);
        sign(b, t, plus.box, true, grow, mx, my);
        GuideView.Rect mid = new GuideView.Rect(minus.box.right(), minus.box.y(), plus.box.x() - minus.box.right(), ROW_H);
        body.drawCentred(b, sizeLabel(state.guideScale), mid.x(), mid.y(), mid.w(), mid.h(), t.text(), false);

        if (mascotRow) switchRow(b, body, t, MASCOT, item(Control.MASCOT), state.mascotSounds, mx, my);
        if (voiceRow) switchRow(b, body, t, VOICE, item(Control.VOICE), state.voiceLines, mx, my);
        if (boot) switchRow(b, body, t, autoLabel, item(Control.AUTO), state.autoContinue, mx, my);
    }

    private void label(RenderBackend b, Font body, WikiTheme t, String s, GuideView.Rect row) {
        body.drawLeft(b, s, labelX, row.y(), ROW_H, t.text2());
    }

    private boolean hot(GuideView.Rect r, int mx, int my) {
        return !dragging && r.contains(mx, my);
    }

    /** A small square button: surface-2 with a line border, lighter on hover, flat and dim when it can't be used. */
    private void button(RenderBackend b, WikiTheme t, GuideView.Rect r, boolean enabled, int mx, int my) {
        boolean hover = enabled && hot(r, mx, my);
        int fill = hover ? t.surface3() : enabled ? t.surface2() : t.surface();
        int border = hover ? SiteDraw.over(t.accent(), fill) : SiteDraw.over(SiteList.lineStrong(t), fill);
        SiteDraw.framed(b, r.x(), r.y(), r.w(), r.h(), BUTTON_RADIUS, fill, border);
    }

    /** A 14 x 2 px minus or plus from rectangles, centred on the button. */
    private void sign(RenderBackend b, WikiTheme t, GuideView.Rect r, boolean plus, boolean enabled, int mx, int my) {
        int c = !enabled ? SiteDraw.alpha(t.text2(), 0.35f) : hot(r, mx, my) ? t.heading() : t.text2();
        b.fill(Draw.centre(b, r.x(), r.w(), 14), Draw.centre(b, r.y(), r.h(), 2), 14, 2, c);
        if (plus) b.fill(Draw.centre(b, r.x(), r.w(), 2), Draw.centre(b, r.y(), r.h(), 14), 2, 14, c);
    }

    /** A speaker of 10 x 8 art px (whole device px each): the box and cone, then sound waves, or a cross while muted. */
    private void speaker(RenderBackend b, WikiTheme t, GuideView.Rect r, boolean muted) {
        int ink = muted ? t.muted() : t.heading();
        float k = GuiScale.art(b.guiScale(), ICON_ART);
        float x = Draw.centre(b, r.x(), r.w(), 10 * k), y = Draw.centre(b, r.y(), r.h(), 8 * k);
        b.fill(x, y + 2 * k, 2 * k, 4 * k, ink);
        b.fill(x + 2 * k, y + k, k, 6 * k, ink);
        b.fill(x + 3 * k, y, 2 * k, 8 * k, ink);
        if (muted) {
            for (int i = 0; i < 4; i++) {
                b.fill(x + (6 + i) * k, y + (2 + i) * k, k, k, ink);
                b.fill(x + (6 + i) * k, y + (5 - i) * k, k, k, ink);
            }
        } else {
            SiteDraw.chevron(b, x + 7 * k, y + 4 * k, 4 * k, 'r', ink);
        }
    }

    /** The track (line border, accent fill up to the knob) and a round knob; muted dims all of it. */
    private void slider(RenderBackend b, WikiTheme t, GuideView.Rect r, boolean muted) {
        int ty = r.y() + (r.h() - TRACK_H) / 2;
        SiteDraw.framed(b, r.x(), ty, r.w(), TRACK_H, TRACK_H / 2f, t.surface2(), SiteDraw.over(SiteList.lineStrong(t), t.surface2()));
        int knob = knobX(percent(), r.x(), r.w());
        float a = muted ? 0.4f : 1f;
        int fill = SiteDraw.over(SiteDraw.alpha(t.accent(), a), t.surface());
        int fillW = knob + KNOB / 2 - r.x();
        if (fillW > 4) SiteDraw.rounded(b, r.x(), ty, Math.min(fillW, r.w()), TRACK_H, TRACK_H / 2f, fill);
        int ky = r.y() + (r.h() - KNOB) / 2;
        SiteDraw.rounded(b, knob, ky, KNOB, KNOB, KNOB / 2f, muted ? SiteDraw.over(SiteDraw.alpha(t.heading(), 0.5f), t.surface()) : t.heading());
        if (!muted) SiteDraw.rounded(b, knob + 4, ky + 4, KNOB - 8, KNOB - 8, (KNOB - 8) / 2f, t.accent());
    }

    /** A row with a pill switch (accent knob when on) and its On/Off text; the whole row answers the hover. */
    private void switchRow(RenderBackend b, Font body, WikiTheme t, String label, Item i, boolean on, int mx, int my) {
        boolean hover = hot(i.row, mx, my);
        body.drawLeft(b, label, labelX, i.row.y(), ROW_H, hover ? t.heading() : t.text2());
        GuideView.Rect p = i.box;
        int fill = on ? SiteDraw.ACCENT_SOFT : hover ? t.surface3() : t.surface2();
        int border = on ? SiteDraw.over(SiteDraw.alpha(t.accent(), hover ? 1f : 0.7f), fill)
                : SiteDraw.over(hover ? t.text2() : SiteList.lineStrong(t), fill);
        SiteDraw.framed(b, p.x(), p.y(), p.w(), p.h(), p.h() / 2f, fill, border);
        int inset = (PILL_H - PILL_KNOB) / 2;
        int kx = on ? p.x() + p.w() - inset - PILL_KNOB : p.x() + inset;
        SiteDraw.rounded(b, kx, p.y() + inset, PILL_KNOB, PILL_KNOB, PILL_KNOB / 2f, on ? t.accent() : t.muted());
        String text = on ? "On" : "Off";
        body.drawLeft(b, text, p.right() + GAP + 2, p.y() - (ROW_H - PILL_H) / 2, ROW_H, on ? t.text() : t.muted());
    }
}
