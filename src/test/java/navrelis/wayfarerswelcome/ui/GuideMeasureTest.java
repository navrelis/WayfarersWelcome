package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The book is as wide as 72 body characters need and centred; previews in build/measure-preview/. */
class GuideMeasureTest {
    private static final String SAMPLE = "The Wayfarer was an old traveller. She mapped this land with campfires along the road and wrote it all down in a journal.";
    /** GUI width, height, scale (framebuffer = GUI x scale). */
    private static final int[][] SIZES = {{400, 240, 2}, {427, 240, 2}, {480, 270, 4}, {640, 360, 3}, {853, 480, 3}, {960, 540, 2}, {1280, 720, 2}};

    @TempDir
    Path dir;

    @BeforeAll
    static void noBootHistory() throws Exception {
        var history = BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new java.util.ArrayList<long[]>());
    }

    @AfterEach
    void autoScale() {
        GuiScale.setPreferred(0);
    }

    private GuideView view() {
        Path config = dir.resolve("config");
        Defaults.copyIfMissing(config, Defaults.ROOT);
        GuideView v = new GuideView(GuideView.Mode.BOOT, Content.load(config));
        v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.76f, "Loading resources"));
        return v;
    }

    private static boolean apart(GuideView.Rect a, GuideView.Rect c) {
        return a.right() <= c.x() || c.right() <= a.x() || a.bottom() <= c.y() || c.bottom() <= a.y();
    }

    private static boolean inside(GuideView.Rect r, GuideView.Rect in) {
        return r.x() >= in.x() && r.y() >= in.y() && r.right() <= in.right() && r.bottom() <= in.bottom();
    }

    @Test
    void sampleSentenceIsFromTheDefaultPages() throws Exception {
        String page = Files.readString(Path.of("src", "main", "resources", "wayfarerswelcome", "defaults", "pages", "10_welcome.md"));
        assertTrue(page.contains(SAMPLE));
    }

    @Test
    void bookIsCentredAndTheTextColumnHoldsTheMeasure() {
        for (int[] size : SIZES) {
            String name = size[0] + "x" + size[1] + "@" + size[2];
            GuideView v = view();
            GuiScale.setPreferred(size[2]);
            ImageBackend b = new ImageBackend(size[0] * size[2], size[1] * size[2], 0);
            assertEquals(size[0], b.guiWidth(), name);
            assertEquals(size[2], b.guiScale(), name);
            b.raster = false;
            for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f);
            assertEquals(List.of(), b.problems.stream().filter(p -> !p.contains("margin")).toList(), name);

            int measure = (int) Math.ceil(72 * Assets.get().body(size[2]).width(SAMPLE) / SAMPLE.length());
            GuideView.Rect f = v.frame;
            int leftGap = f.x(), rightGap = size[0] - f.right();
            assertTrue(Math.abs(leftGap - rightGap) <= 1, name + " centred " + leftGap + "/" + rightGap);
            assertTrue(f.x() >= 6 && f.right() <= size[0] - 6, name + " frame inside the window margin");
            assertTrue(v.text.w() <= measure, name + " text " + v.text.w() + " <= measure " + measure);
            if (f.w() < size[0] - 12) assertEquals(measure, v.text.w(), name + " text column is the measure");

            for (GuideView.Rect r : List.of(v.mascot, v.bubble, v.label, v.bar, v.check, v.gear, v.prev, v.next, v.cont)) {
                assertTrue(inside(r, v.inner), name + " inside the page: " + r);
            }
            List<GuideView.Rect> strip = List.of(v.mascot, v.bubble, v.label, v.bar, v.check, v.gear, v.prev, v.next, v.cont);
            for (int i = 0; i < strip.size(); i++) {
                for (int j = i + 1; j < strip.size(); j++) assertTrue(apart(strip.get(i), strip.get(j)), name + " " + strip.get(i) + " overlaps " + strip.get(j));
            }
            assertTrue(v.bubble.w() >= 120, name + " bubble " + v.bubble);
            assertEquals((size[0] - v.wordmark.w()) / 2, v.wordmark.x(), name + " wordmark centred on the window");
        }
    }

    /** The smallest guide (400x240 GUI pixels) is as before: the book fills the window width. */
    @Test
    void smallestWindowIsUnchanged() {
        GuideView v = view();
        GuiScale.setPreferred(2);
        ImageBackend b = new ImageBackend(800, 480, 0);
        b.raster = false;
        v.render(b, -1, -1, 0);
        assertEquals(new GuideView.Rect(6, v.frame.y(), 388, 240 - 6 - v.frame.y()), v.frame);
        assertEquals(new GuideView.Rect(14, v.frame.y() + 8, 372, v.frame.h() - 16), v.inner);
        int top = v.inner.y() + 4, stripY = v.inner.bottom() - 4 - 56, bottom = stripY - 8 - 3;
        assertEquals(new GuideView.Rect(18, stripY - 8, 364, 5), v.divider);
        assertEquals(new GuideView.Rect(18, top, 89, bottom - top), v.tabs);
        assertEquals(new GuideView.Rect(115, top + 1, 256, bottom - top - 1), v.text);
        assertEquals(new GuideView.Rect(376, top, 6, bottom - top), v.track);
        assertEquals(new GuideView.Rect(18, stripY + 56 - v.mascot.h(), v.mascot.w(), v.mascot.h()), v.mascot);
        assertEquals(18 + v.mascot.w() + 7, v.bubble.x());
        assertEquals(new GuideView.Rect(240, stripY, 142, 12), v.label);
        assertEquals(new GuideView.Rect(240, stripY + 13, 142, 10), v.bar);
        assertEquals(new GuideView.Rect(240, stripY + 27, 10, 10), v.check);
        assertEquals(new GuideView.Rect(318, stripY + 40, 64, 16), v.cont);
        assertEquals(new GuideView.Rect(298, stripY + 40, 18, 16), v.next);
        assertEquals(new GuideView.Rect(278, stripY + 40, 18, 16), v.prev);
        assertEquals(new GuideView.Rect(260, stripY + 40, 16, 16), v.gear);
    }

    private void preview(Path out, int fw, int fh, int scale, String name) throws Exception {
        GuideView v = view();
        GuiScale.setPreferred(scale);
        ImageBackend b = new ImageBackend(fw, fh, 6);
        b.raster = false;
        v.render(b, -1, -1, 0);
        int target = Content.load(dir.resolve("config")).indexOf("first_steps");
        while (v.pageIndex() != target) v.keyPressed(v.pageIndex() < target ? 262 : 263, 0); // turn to the page
        for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f); // type out the bubble
        b.raster = true;
        v.render(b, -1, -1, 0);
        ImageIO.write(b.image, "png", out.resolve(name + ".png").toFile());
        assertEquals(List.of(), b.problems, name);
    }

    @Test
    void previews() throws Exception {
        Path out = Path.of("build", "measure-preview");
        Files.createDirectories(out);
        preview(out, 854, 480, 4, "first_days_854x480");
        preview(out, 1280, 720, 4, "first_days_1280x720");
        preview(out, 1920, 1080, 4, "first_days_1920x1080_scale4");
        preview(out, 1920, 1080, 0, "first_days_1920x1080_auto");
        preview(out, 2560, 1440, 4, "first_days_2560x1440");
        preview(out, 3440, 1440, 4, "first_days_3440x1440");
    }
}
