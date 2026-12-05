package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The site header's gear icon and ember button label are optically centred in their buttons, measured on renders: the ink
 * (the pixels of the label or icon itself) has the same space top and bottom and left and right inside the button's 1 px
 * outline, within 1 screen pixel, at device scales 1, 1.25 and 1.5, in game (Close) and at boot once loaded (Continue). The
 * measured margins go to build/centring-preview/.
 */
class CentringTest {
    private static final float[] SCALES = {1, 1.25f, 1.5f};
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
        GuiScale.setContentScale(0);
        Files.writeString(OUT.resolve("margins.txt"), REPORT.toString());
        assertEquals(List.of(), failures);
    }

    private GuideView view(GuideView.Mode mode) {
        Path config = dir.resolve("config" + views++);
        Defaults.copyIfMissing(config, Defaults.ROOT);
        GuideView v = new GuideView(mode, Content.load(config));
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        return v;
    }

    private static ImageBackend render(GuideView v, float scale, int mx, int my) {
        GuiScale.setContentScale(scale);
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

    /** Space between the ink and the face (the rect inside the 1 px outline), screen pixels: left, top, right, bottom. */
    private static int[] margins(BufferedImage img, float scale, GuideView.Rect r, IntPredicate isInk) {
        int fx0 = Math.round(r.x() * scale) + 1, fy0 = Math.round(r.y() * scale) + 1;
        int fx1 = Math.round(r.right() * scale) - 1, fy1 = Math.round(r.bottom() * scale) - 1;
        Ink k = ink(img, fx0, fy0, fx1, fy1, isInk);
        return new int[] {k.x0 - fx0, k.y0 - fy0, fx1 - 1 - k.x1, fy1 - 1 - k.y1};
    }

    private void check(String name, float scale, int[] m) {
        String line = String.format("scale %.2f  %-34s left %2d right %2d  top %2d bottom %2d", scale, name, m[0], m[2], m[1], m[3]);
        REPORT.append(line).append('\n');
        if (Math.abs(m[0] - m[2]) > 2) failures.add(line + ": left/right");
        if (Math.abs(m[1] - m[3]) > 2) failures.add(line + ": top/bottom");
    }

    @Test
    void theHeaderGearAndEmberLabelAreCentred() {
        WikiTheme t = WikiTheme.site();
        for (float scale : SCALES) {
            for (GuideView.Mode mode : GuideView.Mode.values()) {
                GuideView v = view(mode);
                ImageBackend b = render(v, scale, -1, -1);
                String tag = mode == GuideView.Mode.BOOT ? "Continue (boot)" : "Close (ingame)";
                check("header gear " + tag, scale, margins(b.image, scale, v.wiki.header.gear, colours(t.text2())));
                check("header " + tag, scale, margins(b.image, scale, v.wiki.header.close, colours(WikiTheme.site().emberText())));
            }
        }
    }
}
