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

/** The article column is as wide as 72 body characters need (or the window allows); the boot overlay's parts stay apart; previews in build/measure-preview/. */
class GuideMeasureTest {
    private static final String SAMPLE = "The Wayfarer was an old traveller. She mapped this land with campfires along the road and wrote it all down in a journal.";
    /** GUI width, height, scale (framebuffer = GUI x scale). */
    private static final int[][] SIZES = {{240, 320, 1}, {400, 240, 2}, {427, 240, 2}, {480, 270, 4}, {640, 360, 3}, {853, 480, 3}, {960, 540, 2}, {1280, 720, 2}};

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
    void theArticleHoldsTheMeasureAndTheOverlayStaysApart() {
        for (int[] size : SIZES) {
            String name = size[0] + "x" + size[1] + "@" + size[2];
            GuideView v = view();
            GuiScale.setPreferred(size[2]);
            ImageBackend b = new ImageBackend(size[0] * size[2], size[1] * size[2], 0);
            assertEquals(size[0], b.guiWidth(), name);
            assertEquals(size[2], b.guiScale(), name);
            b.raster = false;
            for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f);
            assertEquals(List.of(), b.problems, name);

            int measure = (int) Math.ceil(72 * Assets.get().body(size[2]).width(SAMPLE) / SAMPLE.length());
            assertEquals(measure, GuideView.measure(Assets.get().body(size[2])), name);
            SitePage page = v.wiki.page;
            assertTrue(page.colW <= measure, name + " column " + page.colW + " <= measure " + measure);
            if (size[0] - 2 * SitePage.GUTTER - SitePage.GAP - SitePage.RAIL_W >= measure) assertEquals(measure, page.colW, name + " the column is the measure");

            GuideView.Rect window = new GuideView.Rect(0, 0, size[0], size[1]);
            GuideView.Rect under = new GuideView.Rect(0, SiteHeader.H + GuideView.BAND, size[0], size[1] - SiteHeader.H - GuideView.BAND);
            assertTrue(inside(v.mascot, under), name + " the Wayfarer under the strip: " + v.mascot);
            assertTrue(inside(v.bubble, under), name + " the bubble under the strip: " + v.bubble);
            assertTrue(apart(v.mascot, v.bubble), name + " bubble beside her");
            assertTrue(inside(v.card, window), name + " settings card inside: " + v.card);
            List<GuideView.Rect> strip = v.thinBar ? List.of(v.stripLabel, v.autoSwitch) : List.of(v.stripLabel, v.bar, v.autoSwitch);
            for (GuideView.Rect r : strip) assertTrue(inside(r, window) && r.y() >= SiteHeader.H && r.bottom() <= SiteHeader.H + GuideView.BAND, name + " in the strip: " + r);
            for (int i = 0; i < strip.size(); i++) {
                for (int j = i + 1; j < strip.size(); j++) assertTrue(apart(strip.get(i), strip.get(j)), name + " " + strip.get(i) + " overlaps " + strip.get(j));
            }
            if (v.thinBar) assertEquals(new GuideView.Rect(0, SiteHeader.H + GuideView.BAND - 2, size[0], 2), v.bar, name + " a line along the strip's bottom");
        }
    }

    private void preview(Path out, int fw, int fh, int scale, String name) throws Exception {
        GuideView v = view();
        GuiScale.setPreferred(scale);
        ImageBackend b = new ImageBackend(fw, fh, 0);
        b.raster = false;
        v.render(b, -1, -1, 0);
        assertTrue(v.wiki.open("guide/first_steps", null));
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
