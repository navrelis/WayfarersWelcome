package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntPredicate;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Icons and labels are optically centred in their buttons and tabs, measured on renders: the ink (the pixels of the label or
 * icon itself, not its drop shadow) has the same space top and bottom and left and right inside the sprite's 1 px outline,
 * within 1 screen pixel, at GUI scales 2, 3 and 4. Tab labels: centred vertically, one fixed left inset in every state.
 * Renders and the measured margins go to build/centring-preview/.
 */
class CentringTest {
    private static final int[] SCALES = {2, 3, 4};
    private static final int FB_W = 1920, FB_H = 1080;
    private static final Path OUT = Path.of("build", "centring-preview");
    private static final StringBuilder REPORT = new StringBuilder();
    /** Every measurement is recorded before any is judged, so a failing run still shows all margins. */
    private final List<String> failures = new ArrayList<>();

    @TempDir
    Path dir;
    private int views;

    @BeforeAll
    static void noBootHistory() throws Exception {
        var history = BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
        Files.createDirectories(OUT);
    }

    @AfterEach
    void autoScale() throws Exception {
        GuiScale.setPreferred(0);
        Files.writeString(OUT.resolve("margins.txt"), REPORT.toString());
        assertEquals(List.of(), failures);
    }

    private GuideView view(GuideView.Mode mode) {
        Path config = dir.resolve("config" + views++); // a view remembers its page in the config folder
        Defaults.copyIfMissing(config, Defaults.ROOT);
        GuideView v = new GuideView(mode, Content.load(config));
        v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.76f, "Loading resources"));
        return v;
    }

    private static ImageBackend render(GuideView v, int scale, int mx, int my) {
        GuiScale.setPreferred(scale);
        ImageBackend b = new ImageBackend(FB_W, FB_H, 0);
        assertEquals(scale, b.guiScale());
        b.raster = false;
        for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f); // intro over, bubble typed
        b.raster = true;
        v.render(b, mx, my, 0);
        assertEquals(List.of(), b.problems);
        return b;
    }

    // ---- measuring ----

    /** Bounding box (screen pixels, inclusive) of the pixels in the region that satisfy isInk. */
    private record Ink(int x0, int y0, int x1, int y1) {}

    private static Ink ink(BufferedImage img, int rx0, int ry0, int rx1, int ry1, IntPredicate isInk) {
        int x0 = Integer.MAX_VALUE, y0 = Integer.MAX_VALUE, x1 = -1, y1 = -1;
        for (int y = ry0; y < ry1; y++) {
            for (int x = rx0; x < rx1; x++) {
                if (!isInk.test(img.getRGB(x, y))) continue;
                x0 = Math.min(x0, x);
                y0 = Math.min(y0, y);
                x1 = Math.max(x1, x);
                y1 = Math.max(y1, y);
            }
        }
        assertTrue(x1 >= 0, "no ink in " + rx0 + "," + ry0 + " to " + rx1 + "," + ry1);
        return new Ink(x0, y0, x1, y1);
    }

    private static IntPredicate colours(int... argb) {
        return p -> {
            for (int c : argb) if (p == c) return true;
            return false;
        };
    }

    /** The opaque colours of a GUI sprite's texture. */
    private static IntPredicate textureColours(String sprite) throws Exception {
        try (var in = CentringTest.class.getResourceAsStream(Assets.get().sprite(sprite).path())) {
            BufferedImage t = ImageIO.read(in);
            Set<Integer> set = new HashSet<>();
            for (int y = 0; y < t.getHeight(); y++) {
                for (int x = 0; x < t.getWidth(); x++) if (t.getRGB(x, y) >>> 24 == 255) set.add(t.getRGB(x, y));
            }
            return set::contains;
        }
    }

    /** Space between the ink and the face (the rect inside the 1 px outline), screen pixels: left, top, right, bottom. */
    private static int[] margins(BufferedImage img, int scale, int x, int y, int w, int h, IntPredicate isInk) {
        int fx0 = (x + 1) * scale, fy0 = (y + 1) * scale, fx1 = (x + w - 1) * scale, fy1 = (y + h - 1) * scale;
        Ink k = ink(img, fx0, fy0, fx1, fy1, isInk);
        return new int[] {k.x0 - fx0, k.y0 - fy0, fx1 - 1 - k.x1, fy1 - 1 - k.y1};
    }

    private void check(String name, int scale, int[] m) {
        String line = String.format("scale %d  %-34s left %2d right %2d  top %2d bottom %2d", scale, name, m[0], m[2], m[1], m[3]);
        REPORT.append(line).append('\n');
        if (Math.abs(m[0] - m[2]) > 1) failures.add(line + ": left/right");
        if (Math.abs(m[1] - m[3]) > 1) failures.add(line + ": top/bottom");
    }

    private static void crop(BufferedImage img, int x, int y, int w, int h, String name) throws Exception {
        int k = 2;
        BufferedImage c = new BufferedImage(w * k, h * k, BufferedImage.TYPE_INT_ARGB);
        for (int j = 0; j < h * k; j++) for (int i = 0; i < w * k; i++) c.setRGB(i, j, img.getRGB(x + i / k, y + j / k));
        ImageIO.write(c, "png", OUT.resolve(name + ".png").toFile());
    }

    // ---- the guide's bottom controls ----

    @Test
    void controlsAreCentredInTheirButtons() throws Exception {
        IntPredicate label = colours(Palette.CREAM, Palette.CREAM_DISABLED);
        IntPredicate gear = textureColours("gear");
        for (int scale : SCALES) {
            for (GuideView.Mode mode : GuideView.Mode.values()) {
                GuideView v = view(mode);
                ImageBackend b = render(v, scale, -1, -1);
                String tag = mode == GuideView.Mode.BOOT ? "boot" : "ingame";
                String cont = mode == GuideView.Mode.BOOT ? "Continue" : "Close";
                check("gear (" + tag + ")", scale, margins(b.image, scale, v.gear.x(), v.gear.y(), v.gear.w(), v.gear.h(), gear));
                check("< (" + tag + ")", scale, margins(b.image, scale, v.prev.x(), v.prev.y(), v.prev.w(), v.prev.h(), label));
                check("> (" + tag + ")", scale, margins(b.image, scale, v.next.x(), v.next.y(), v.next.w(), v.next.h(), label));
                check(cont + " (" + tag + ")", scale, margins(b.image, scale, v.cont.x(), v.cont.y(), v.cont.w(), v.cont.h(), label));
                if (mode == GuideView.Mode.BOOT) {
                    crop(b.image, (v.gear.x() - 3) * scale, (v.gear.y() - 3) * scale, (v.cont.right() - v.gear.x() + 6) * scale, (v.gear.h() + 6) * scale, "controls_scale" + scale);
                }
            }
        }
    }

    // ---- the wiki header's buttons ----

    @Test
    void theHeaderGearAndEmberLabelAreCentred() {
        WikiTheme t = WikiTheme.SITE;
        for (int scale : SCALES) {
            GuideView v = view(GuideView.Mode.INGAME);
            assertTrue(v.openWiki(null));
            ImageBackend b = render(v, scale, -1, -1);
            GuideView.Rect gear = v.wiki.header.gear, close = v.wiki.header.close;
            check("header gear", scale, margins(b.image, scale, gear.x(), gear.y(), gear.w(), gear.h(), colours(t.text2())));
            check("header Close", scale, margins(b.image, scale, close.x(), close.y(), close.w(), close.h(), colours(SiteDraw.EMBER_TEXT)));
        }
    }

    // ---- the tab ribbons ----

    @Test
    void tabLabelsAreCentredVerticallyWithOneLeftInset() throws Exception {
        IntPredicate normal = colours(Palette.CREAM), hover = colours(Palette.WHITE), selected = colours(Palette.INK);
        for (int scale : SCALES) {
            // "Welcome" has no descender: its ink is the cap height. Selected on a fresh view, normal and hovered once page 2 is open.
            GuideView fresh = view(GuideView.Mode.BOOT), other = view(GuideView.Mode.BOOT);
            render(other, scale, -1, -1);
            other.keyPressed(262, 0);
            ImageBackend sel = render(fresh, scale, -1, -1);
            GuideView.Rect t0 = new GuideView.Rect(fresh.tabs.x(), fresh.tabs.y(), fresh.tabs.w(), 16);
            ImageBackend nor = render(other, scale, -1, -1);
            ImageBackend hov = render(other, scale, t0.x() + 20, t0.y() + 8);
            int[] ms = tabMargins(sel.image, scale, t0, selected, 3);
            int[] mn = tabMargins(nor.image, scale, t0, normal, 1);
            int[] mh = tabMargins(hov.image, scale, t0, hover, 1);
            check("tab Welcome selected", scale, new int[] {ms[0], ms[1], ms[0], ms[3]}); // horizontal is checked below
            check("tab Welcome normal", scale, new int[] {mn[0], mn[1], mn[0], mn[3]});
            check("tab Welcome hover", scale, new int[] {mh[0], mh[1], mh[0], mh[3]});
            REPORT.append(String.format("scale %d  tab left inset (ink from the tab's left edge, GUI px): selected %.2f normal %.2f hover %.2f%n", scale,
                    inset(sel.image, scale, t0, selected), inset(nor.image, scale, t0, normal), inset(hov.image, scale, t0, hover)));
            double in = inset(sel.image, scale, t0, selected);
            if (Math.abs(in - inset(nor.image, scale, t0, normal)) > 0.01) failures.add("inset differs selected/normal at scale " + scale);
            if (Math.abs(in - inset(hov.image, scale, t0, hover)) > 0.01) failures.add("inset differs selected/hover at scale " + scale);
            // clear of the gold bar (it ends 3 px from the edge) with a gap, and not far off
            if (in < 3 + 3 || in > 9) failures.add("inset " + in + " at scale " + scale);
            crop(sel.image, t0.x() * scale, t0.y() * scale, t0.w() * scale, 3 * 18 * scale, "tabs_selected_scale" + scale);
            crop(hov.image, t0.x() * scale, t0.y() * scale, t0.w() * scale, 3 * 18 * scale, "tabs_hover_scale" + scale);
        }
    }

    /** Margins in the tab's face: below the top outline, above the bottom outline (left is the bar's side: from barEnd). */
    private static int[] tabMargins(BufferedImage img, int scale, GuideView.Rect t, IntPredicate isInk, int faceLeft) {
        int fx0 = (t.x() + faceLeft) * scale, fy0 = (t.y() + 1) * scale, fx1 = (t.x() + t.w() - 12) * scale, fy1 = (t.y() + t.h() - 1) * scale;
        Ink k = ink(img, fx0, fy0, fx1, fy1, isInk);
        return new int[] {k.x0 - fx0, k.y0 - fy0, 0, fy1 - 1 - k.y1};
    }

    private static double inset(BufferedImage img, int scale, GuideView.Rect t, IntPredicate isInk) {
        Ink k = ink(img, (t.x() + 3) * scale, t.y() * scale, (t.x() + t.w() - 12) * scale, (t.y() + t.h()) * scale, isInk);
        return (k.x0 - t.x() * scale) / (double) scale;
    }

    // ---- the settings panel's buttons ----

    @Test
    void settingsButtonsAreCentred() throws Exception {
        IntPredicate sign = colours(Palette.CREAM, Palette.CREAM_DISABLED);
        for (int scale : SCALES) {
            for (boolean muted : new boolean[] {false, true}) {
                for (boolean voice : new boolean[] {false, true}) {
                    PlayerState state = new PlayerState();
                    state.sfxVolume = 0f;
                    state.sfxMuted = muted;
                    state.voiceLines = voice;
                    state.guideScale = 4;
                    SettingsPanel panel = new SettingsPanel(state, dir.resolve("player_state.json"));
                    GuiScale.setPreferred(scale);
                    ImageBackend b = new ImageBackend(FB_W, FB_H, 0);
                    Font body = Assets.get().body(scale);
                    panel.draw(b, Assets.get().font, body, 130, 40, 250, 120, 4, -1, -1);
                    assertEquals(List.of(), b.problems);
                    SettingsPanel.Layout l = SettingsPanel.layout(body, 130, 40, 250, 120, 4);
                    String tag = (muted ? "speaker off" : "speaker on") + ", voice " + (voice ? "on" : "off");
                    check("settings " + tag + " icon", scale, margins(b.image, scale, l.mute().x(), l.mute().y(), l.mute().w(), l.mute().h(), textureColours(muted ? "speaker_off" : "speaker_on")));
                    check("settings " + tag + " checkbox", scale, margins(b.image, scale, l.voice().x(), l.voice().y(), l.voice().w(), l.voice().h(), textureColours(voice ? "checkbox_checked" : "checkbox")));
                    check("settings - sign", scale, margins(b.image, scale, l.minus().x(), l.minus().y(), l.minus().w(), l.minus().h(), sign));
                    check("settings + sign", scale, margins(b.image, scale, l.plus().x(), l.plus().y(), l.plus().w(), l.plus().h(), sign));
                    if (!muted && voice) crop(b.image, 125 * scale, 40 * scale, 200 * scale, 85 * scale, "settings_scale" + scale);
                }
            }
        }
    }
}
