package navrelis.wayfarerswelcome.ui;

import java.nio.file.Path;
import navrelis.wayfarerswelcome.audio.Sfx;
import navrelis.wayfarerswelcome.content.PlayerState;
import navrelis.wayfarerswelcome.render.RenderBackend;

/**
 * The guide's own settings, shown in the book's page area: the guide's sound volume (slider and mute), the guide's GUI
 * size, and the switches for the mascot's blips and the Wayfarer's voice lines. It changes only the guide, never Minecraft's volume or GUI scale. Changes apply at once; the player state is saved
 * when a slider drag ends or a button is clicked, not on every drag frame. Layout, input and drawing only: no Minecraft classes.
 */
final class SettingsPanel {
    static final int ROW_H = 16, KNOB_W = 6, KNOB_H = 14, TRACK_H = 10, TRACK_INSET = 2 + KNOB_W / 2, WHEEL_STEP = 5;
    private static final String MASCOT_LABEL = "Mascot sounds", VOICE_LABEL = "Voice lines";
    private static final int MAX_ROW_GAP = 6, MIN_ROW_GAP = 2, GAP = 5, MIN_SLIDER = 24, MAX_SLIDER = 120;
    private static final int MUTED_VEIL = 0x80E9DCC0; // parchment, over the slider while the guide is muted
    private static final int DISABLED_TEXT = 0xFF8A7A60;

    /** GUI pixels. */
    record Box(int x, int y, int w, int h) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    /** Where everything sits for one page area and font. */
    record Layout(Box heading, Box divider, Box soundLabel, Box mute, Box slider, Box value, Box sizeLabel, Box minus, Box sizeValue, Box plus,
            Box mascotLabel, Box mascot, Box mascotValue, Box voiceLabel, Box voice, Box voiceValue) {}

    private final PlayerState state;
    private final Path stateFile;
    private Layout layout;
    private int maxScale = 1;
    private boolean dragging;
    private double mouseX = -1, mouseY = -1;

    SettingsPanel(PlayerState state, Path stateFile) {
        this.state = state;
        this.stateFile = stateFile;
    }

    /** Puts the saved volume and size to work: the guide's sounds and GUI scale. */
    static void apply(PlayerState s) {
        Sfx.setPlayerVolume(s.sfxVolume, s.sfxMuted);
        GuiScale.setPreferred(s.guideScale);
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
        return trackX + TRACK_INSET + Math.round(clampPercent(percent) * (trackW - 2 * TRACK_INSET) / 100f) - KNOB_W / 2;
    }

    /** One mouse wheel notch: 5 % per notch, up (positive) is louder. */
    static int wheelPercent(int percent, double amount) {
        return clampPercent(percent + (int) Math.signum(amount) * WHEEL_STEP);
    }

    static int clampPercent(int p) {
        return Math.max(0, Math.min(100, p));
    }

    /** The scale that is actually used for a preference (0 = auto) when the largest that fits is max. */
    static int effectiveScale(int preferred, int max) {
        return preferred <= 0 ? Math.max(1, max) : Math.max(1, Math.min(preferred, max));
    }

    /** "-" button: Auto, then max-1 down to 1. Stays at 1. */
    static int smaller(int preferred, int max) {
        int cur = effectiveScale(preferred, max);
        return cur <= 1 ? preferred : cur - 1;
    }

    /** "+" button: up to max-1, and from there back to Auto (0). Auto stays Auto. */
    static int larger(int preferred, int max) {
        if (preferred <= 0) return 0;
        int cur = effectiveScale(preferred, max);
        return cur + 1 >= max ? 0 : cur + 1;
    }

    static boolean canShrink(int preferred, int max) {
        return effectiveScale(preferred, max) > 1;
    }

    static boolean canGrow(int preferred) {
        return preferred > 0;
    }

    /** "Auto (4x)" or "3x". */
    static String sizeLabel(int preferred, int max) {
        return preferred <= 0 ? "Auto (" + Math.max(1, max) + "x)" : effectiveScale(preferred, max) + "x";
    }

    /**
     * Rows of the panel inside the page area (ax, ay, aw): a heading with a divider, then one 16 px row per setting, label
     * on the left and the controls in a column to the right of the widest label. The gap between rows shrinks (6 to 2 px) when
     * the area (height ah) is too short for four roomy rows, as at the largest scale of a small window.
     */
    static Layout layout(Font font, int ax, int ay, int aw, int ah, int maxScale) {
        Box heading = new Box(ax, ay, aw, PageLayout.LINE);
        Box divider = new Box(ax, ay + PageLayout.LINE + 2, aw, 5);
        int row1 = divider.y() + divider.h() + 5;
        int gap = Math.max(MIN_ROW_GAP, Math.min(MAX_ROW_GAP, (ay + ah - row1 - 4 * ROW_H) / 3));
        int row2 = row1 + ROW_H + gap, row3 = row2 + ROW_H + gap, row4 = row3 + ROW_H + gap;
        int labelW = (int) Math.ceil(Math.max(Math.max(font.width(VOICE_LABEL), font.width(MASCOT_LABEL)),
                Math.max(font.width("Guide sounds"), font.width("Guide size"))));
        int cx = ax + labelW + 2 * GAP;
        int textY = (ROW_H - PageLayout.LINE) / 2;

        int valueW = (int) Math.ceil(font.width("100%"));
        int sliderX = cx + ROW_H + GAP;
        int sliderW = Math.max(MIN_SLIDER, Math.min(MAX_SLIDER, ax + aw - sliderX - GAP - valueW));
        Box mute = new Box(cx, row1, ROW_H, ROW_H);
        Box slider = new Box(sliderX, row1, sliderW, ROW_H);
        Box value = new Box(sliderX + sliderW + GAP, row1 + textY, valueW, PageLayout.LINE);

        int sizeW = (int) Math.ceil(font.width(sizeLabel(0, maxScale))) + 2 * GAP;
        Box minus = new Box(cx, row2, ROW_H, ROW_H);
        Box sizeValue = new Box(cx + ROW_H + GAP, row2, sizeW, ROW_H);
        Box plus = new Box(sizeValue.x() + sizeW + GAP, row2, ROW_H, ROW_H);
        Box mascot = new Box(cx, row3, ROW_H, ROW_H);
        Box voice = new Box(cx, row4, ROW_H, ROW_H);
        int onOffW = (int) Math.ceil(Math.max(font.width("On"), font.width("Off")));
        return new Layout(heading, divider,
                new Box(ax, row1 + textY, labelW, PageLayout.LINE), mute, slider, value,
                new Box(ax, row2 + textY, labelW, PageLayout.LINE), minus, sizeValue, plus,
                new Box(ax, row3 + textY, labelW, PageLayout.LINE), mascot, new Box(cx + ROW_H + GAP, row3 + textY, onOffW, PageLayout.LINE),
                new Box(ax, row4 + textY, labelW, PageLayout.LINE), voice, new Box(cx + ROW_H + GAP, row4 + textY, onOffW, PageLayout.LINE));
    }

    // ---- input ----

    boolean mouseClicked(double x, double y) {
        mouseX = x;
        mouseY = y;
        Layout l = layout;
        if (l == null) return false;
        if (l.mute.contains(x, y)) {
            state.sfxMuted = !state.sfxMuted;
            changed();
            return true;
        }
        if (l.slider.contains(x, y)) {
            dragging = true;
            setPercent(percentAt(x, l.slider.x(), l.slider.w()));
            return true;
        }
        if (l.mascot.contains(x, y)) {
            state.mascotSounds = !state.mascotSounds;
            changed();
            return true;
        }
        if (l.voice.contains(x, y)) {
            state.voiceLines = !state.voiceLines;
            changed();
            return true;
        }
        if (l.minus.contains(x, y)) {
            if (canShrink(state.guideScale, maxScale)) {
                state.guideScale = smaller(state.guideScale, maxScale);
                changed();
            }
            return true;
        }
        if (l.plus.contains(x, y)) {
            if (canGrow(state.guideScale)) {
                state.guideScale = larger(state.guideScale, maxScale);
                changed();
            }
            return true;
        }
        return false;
    }

    boolean mouseDragged(double x, double y) {
        mouseX = x;
        mouseY = y;
        if (!dragging) return false;
        setPercent(percentAt(x, layout.slider.x(), layout.slider.w()));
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
        Layout l = layout;
        if (l == null || amount == 0) return false;
        Box row = new Box(l.soundLabel.x(), l.slider.y(), l.value.x() + l.value.w() - l.soundLabel.x(), ROW_H);
        if (!row.contains(x, y)) return false;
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

    // ---- drawing ----

    /** heading: the pixel font ("Settings"); body: the body font for labels and values. */
    void draw(RenderBackend b, Font heading, Font body, int ax, int ay, int aw, int ah, int maxScale, int mx, int my) {
        this.maxScale = Math.max(1, maxScale);
        if (!dragging) {
            mouseX = mx;
            mouseY = my;
        }
        Layout l = layout = layout(body, ax, ay, aw, ah, this.maxScale);
        b.pushScissor(ax - 2, ay, aw + 4, ah);
        heading.draw(b, "Settings", l.heading.x(), l.heading.y(), Palette.HEADING, false);
        Draw.sprite(b, "divider", l.divider.x(), l.divider.y(), l.divider.w(), l.divider.h());

        body.draw(b, "Guide sounds", l.soundLabel.x(), l.soundLabel.y(), Palette.BODY, false);
        button(b, l.mute, true);
        String icon = state.sfxMuted ? "speaker_off" : "speaker_on";
        RenderBackend.Texture t = Draw.texture(b, icon);
        Draw.imageCentred(b, t, l.mute.x(), l.mute.y(), l.mute.w(), l.mute.h());
        slider(b, l.slider);
        String pct = percent() + "%";
        body.draw(b, pct, l.value.x() + l.value.w() - (int) Math.ceil(body.width(pct)), l.value.y(), state.sfxMuted ? DISABLED_TEXT : Palette.BODY, false);

        body.draw(b, "Guide size", l.sizeLabel.x(), l.sizeLabel.y(), Palette.BODY, false);
        button(b, l.minus, canShrink(state.guideScale, this.maxScale));
        sign(b, l.minus, false, canShrink(state.guideScale, this.maxScale));
        String size = sizeLabel(state.guideScale, this.maxScale);
        body.draw(b, size, l.sizeValue.x() + (l.sizeValue.w() - (int) Math.ceil(body.width(size))) / 2, l.sizeValue.y() + (ROW_H - PageLayout.LINE) / 2, Palette.BODY, false);
        button(b, l.plus, canGrow(state.guideScale));
        sign(b, l.plus, true, canGrow(state.guideScale));

        checkboxRow(b, body, MASCOT_LABEL, l.mascotLabel, l.mascot, l.mascotValue, state.mascotSounds);
        checkboxRow(b, body, VOICE_LABEL, l.voiceLabel, l.voice, l.voiceValue, state.voiceLines);
        b.popScissor();
    }

    /** A label, a checkbox button and its On/Off text. */
    private void checkboxRow(RenderBackend b, Font body, String label, Box labelBox, Box box, Box valueBox, boolean on) {
        body.draw(b, label, labelBox.x(), labelBox.y(), Palette.BODY, false);
        button(b, box, true);
        Draw.imageCentred(b, Draw.texture(b, on ? "checkbox_checked" : "checkbox"), box.x(), box.y(), box.w(), box.h());
        body.draw(b, on ? "On" : "Off", valueBox.x(), valueBox.y(), Palette.BODY, false);
    }

    private void button(RenderBackend b, Box r, boolean enabled) {
        boolean hover = enabled && r.contains(mouseX, mouseY) && !dragging;
        Draw.sprite(b, !enabled ? "button_disabled" : hover ? "button_hover" : "button", r.x(), r.y(), r.w(), r.h());
    }

    /** A 7 px minus or plus drawn from rectangles, centred on the button. */
    private static void sign(RenderBackend b, Box r, boolean plus, boolean enabled) {
        int c = enabled ? Palette.CREAM : Palette.CREAM_DISABLED;
        b.fill(Draw.centre(b, r.x(), r.w(), 7), Draw.centre(b, r.y(), r.h(), 2), 7, 2, c);
        if (plus) b.fill(Draw.centre(b, r.x(), r.w(), 2), Draw.centre(b, r.y(), r.h(), 7), 2, 7, c);
    }

    private void slider(RenderBackend b, Box r) {
        int ty = r.y() + (r.h() - TRACK_H) / 2;
        Draw.sprite(b, "progress_frame", r.x(), ty, r.w(), TRACK_H);
        int knob = knobX(percent(), r.x(), r.w());
        int fillW = Math.max(0, knob + KNOB_W / 2 - (r.x() + 2));
        if (fillW > 0) Draw.sprite(b, "progress_fill", r.x() + 2, ty + 2, Math.min(fillW, r.w() - 4), TRACK_H - 4);
        if (state.sfxMuted) b.fill(r.x(), ty, r.w(), TRACK_H, MUTED_VEIL);
        Draw.sprite(b, "scroll_thumb", knob, r.y() + (r.h() - KNOB_H) / 2, KNOB_W, KNOB_H);
    }
}
