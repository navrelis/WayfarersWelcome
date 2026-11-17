package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.boot.BootTiming;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The guide drawn with the default pages through a software backend; previews land in build/guide-preview/. */
class GuideViewTest {
    private static final int[][] SIZES = {{854, 480}, {800, 600}, {1280, 720}, {1366, 768}, {1600, 900}, {1920, 1080}, {2560, 1369}, {2560, 1440}};

    @TempDir
    Path dir;

    /** No boot history (BootTiming would read it from Fabric's config folder). */
    @BeforeAll
    static void noBootHistory() throws Exception {
        var history = BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new java.util.ArrayList<long[]>());
    }

    private GuideView view(GuideView.Mode mode) {
        return view(mode, "config");
    }

    private GuideView view(GuideView.Mode mode, String folder) {
        Path config = dir.resolve(folder);
        Defaults.copyIfMissing(config, Defaults.ROOT);
        GuideView v = new GuideView(mode, Content.load(config));
        v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.76f, "Loading resources"));
        return v;
    }

    @Test
    void nothingClippedAndEverythingOnWholePixels() throws Exception {
        Path out = Path.of("build", "guide-preview");
        Files.createDirectories(out);
        for (GuideView.Mode mode : GuideView.Mode.values()) {
            for (int[] size : SIZES) {
                GuideView v = view(mode);
                ImageBackend b = new ImageBackend(size[0], size[1], 6);
                b.raster = false;
                for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f); // type out the bubble
                b.raster = true;
                v.render(b, -1, -1, 0);
                ImageIO.write(b.image, "png", out.resolve(mode.name().toLowerCase() + "_" + size[0] + "x" + size[1] + ".png").toFile());
                assertEquals(List.of(), b.problems, mode + " " + size[0] + "x" + size[1]);
                assertTrue(v.mascot.y() >= v.inner.y() && v.mascot.bottom() <= v.inner.bottom(), "mascot inside the page");
            }
        }
    }

    /** Every page, top and bottom, at a small and a large scale; previews in build/guide-preview/pages/. */
    @Test
    void everyPageDrawsOnWholePixels() throws Exception {
        Path out = Path.of("build", "guide-preview", "pages");
        Files.createDirectories(out);
        for (int[] size : new int[][] {{854, 480}, {1920, 1080}}) {
            GuideView v = view(GuideView.Mode.BOOT);
            int pages = Content.load(dir.resolve("config")).pages().size();
            for (int p = 0; p < pages; p++) {
                for (boolean bottom : new boolean[] {false, true}) {
                    ImageBackend b = new ImageBackend(size[0], size[1], 6);
                    b.raster = false;
                    for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f);
                    if (bottom) v.keyPressed(269, 0); // end
                    b.raster = true;
                    v.render(b, -1, -1, 0);
                    String name = v.pageIndex() + "_" + (bottom ? "bottom" : "top") + "_" + size[0] + "x" + size[1];
                    ImageIO.write(b.image, "png", out.resolve(name + ".png").toFile());
                    assertEquals(List.of(), b.problems, name);
                }
                v.keyPressed(262, 0); // next page
            }
        }
    }

    /** A new GUI scale with the same GUI size (a later guide-size setting) lays the text out again for the new font face. */
    @Test
    void relayoutWhenOnlyTheScaleChanges() {
        // own config folders: both open on the first-launch page
        GuideView v = view(GuideView.Mode.BOOT, "a"), fresh = view(GuideView.Mode.BOOT, "b");
        ImageBackend small = new ImageBackend(800, 480, 0), big = new ImageBackend(1200, 720, 0), reference = new ImageBackend(1200, 720, 0);
        assertEquals(small.guiWidth(), big.guiWidth());
        assertEquals(small.guiHeight(), big.guiHeight());
        small.raster = false;
        reference.raster = false;
        for (int i = 0; i < 40; i++) {
            v.render(small, -1, -1, 0.1f);
            fresh.render(reference, -1, -1, 0.1f);
        }
        reference.raster = true;
        v.render(big, -1, -1, 0);
        fresh.render(reference, -1, -1, 0);
        assertEquals(List.of(), big.problems);
        for (GuideView.Rect r : List.of(v.text, v.bubble, v.label)) {
            for (int y = r.y() * 3; y < r.bottom() * 3; y++) {
                for (int x = r.x() * 3; x < r.right() * 3; x++) {
                    assertEquals(reference.image.getRGB(x, y), big.image.getRGB(x, y), "pixel " + x + "," + y + " in " + r);
                }
            }
        }
    }

    @Test
    void wheelScrollsTextAndTabs() {
        GuideView v = view(GuideView.Mode.BOOT);
        ImageBackend b = new ImageBackend(854, 480, 6);
        v.render(b, -1, -1, 0);
        double tx = v.text.x() + 10, ty = v.text.y() + 10;
        assertTrue(v.mouseScrolled(tx, ty, -1));
        assertEquals(3 * PageLayout.LINE, v.scroll, "one notch down = three lines");
        assertTrue(v.mouseScrolled(tx, ty, 1));
        assertEquals(0, v.scroll);
        assertTrue(v.mouseScrolled(tx, ty, 1));
        assertEquals(0, v.scroll, "stops at the top");

        double bx = v.tabs.x() + 10, by = v.tabs.y() + 10;
        assertTrue(v.mouseScrolled(bx, by, -1));
        assertEquals(18, v.tabScroll, "one notch down = one tab");
        for (int i = 0; i < 20; i++) v.mouseScrolled(bx, by, -1);
        assertEquals((Content.load(dir.resolve("config")).pages().size() + 1) * 18 - 2 - v.tabs.h(), v.tabScroll, "stops at the last tab (the Wiki tab comes after the pages)");
        assertEquals(0, v.scroll, "tab scrolling leaves the text alone");
    }

    /** Frames the mascot shows over the given seconds, sampled every 20 ms of view time. */
    private static java.util.Set<String> frames(GuideView v, ImageBackend b, float seconds) {
        java.util.Set<String> seen = new java.util.TreeSet<>();
        for (float t = 0; t < seconds; t += 0.02f) {
            v.render(b, -1, -1, 0.02f);
            seen.add(v.frameName(Assets.get().mascot));
        }
        return seen;
    }

    private static void goTo(GuideView v, Content c, String page) {
        GuideView.Rect r = v.tabs;
        int i = c.indexOf(page);
        v.tabScroll = 0;
        v.mouseScrolled(r.x() + 2, r.y() + 2, -i); // bring the tab into view, then click it
        assertTrue(v.mouseClicked(r.x() + 10, r.y() + i * 18 - v.tabScroll + 8, 0), page);
    }

    @Test
    void barAtNinetyNinePercentSaysAlmostThereAndKeepsMoving() throws Exception {
        Path out = Path.of("build", "guide-preview");
        Files.createDirectories(out);
        GuideView v = view(GuideView.Mode.BOOT);
        v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.99f, "Loading resources"));
        ImageBackend b = new ImageBackend(1280, 720, 3);
        for (int i = 0; i < 30; i++) v.render(b, -1, -1, 0.1f); // the bar catches up with its target
        assertEquals("Almost there...", v.labelText(v.targetFraction()));
        assertEquals(List.of(), b.problems);
        java.awt.image.BufferedImage[] frames = new java.awt.image.BufferedImage[3];
        for (int i = 0; i < frames.length; i++) {
            b = new ImageBackend(1280, 720, 3);
            v.render(b, -1, -1, 0.5f);
            assertEquals(List.of(), b.problems);
            frames[i] = b.image;
            ImageIO.write(b.image, "png", out.resolve("boot_almost_there_" + i + "_1280x720.png").toFile());
        }
        assertTrue(!same(frames[0], frames[1]) || !same(frames[1], frames[2]), "the sheen moves while the bar waits");

        v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.5f, "Loading resources"));
        for (int i = 0; i < 30; i++) v.render(b, -1, -1, 0.1f);
        assertTrue(v.labelText(v.targetFraction()).startsWith("Loading resources "), "below 99 % the percent is shown");
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        assertEquals("Ready. Press Continue.", v.labelText(v.targetFraction()));
    }

    private static boolean same(java.awt.image.BufferedImage a, java.awt.image.BufferedImage c) {
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) if (a.getRGB(x, y) != c.getRGB(x, y)) return false;
        }
        return true;
    }

    @Test
    void enterPressesContinueOnlyWhenItIsUnlocked() {
        GuideView v = view(GuideView.Mode.BOOT);
        v.render(new ImageBackend(854, 480, 6), -1, -1, 0);
        int page = v.pageIndex();
        assertTrue(!v.keyPressed(257, 0) && !v.wantsToClose(), "locked while loading");
        assertEquals(page, v.pageIndex(), "Enter never turns the page");
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        assertTrue(v.keyPressed(257, 0), "Enter handled once loaded");
        assertTrue(v.wantsToClose(), "Enter presses Continue");
        assertEquals(page, v.pageIndex(), "Enter never turns the page");

        GuideView game = view(GuideView.Mode.INGAME);
        game.render(new ImageBackend(854, 480, 6), -1, -1, 0);
        assertTrue(game.keyPressed(335, 0) && game.wantsToClose(), "keypad Enter closes the in-game guide");
    }

    @Test
    void mascotAnimations() {
        GuideView v = view(GuideView.Mode.BOOT);
        Content c = Content.load(dir.resolve("config"));
        ImageBackend b = new ImageBackend(854, 480, 6);
        b.raster = false;
        v.render(b, -1, -1, 0);
        goTo(v, c, "welcome");
        java.util.Set<String> wave = frames(v, b, 1.2f);
        assertTrue(wave.containsAll(List.of("wave_up", "wave_0", "wave_1")), "wave " + wave);
        assertTrue(frames(v, b, 1).stream().anyMatch(f -> f.startsWith("talk_")), "talks while the bubble types");
        goTo(v, c, "memory");
        java.util.Set<String> point = frames(v, b, 1.5f);
        assertTrue(point.containsAll(List.of("point_0", "point_1")), "point " + point);
        goTo(v, c, "about");
        frames(v, b, 6); // let the bubble finish typing
        java.util.Set<String> read = frames(v, b, 2);
        assertTrue(read.containsAll(List.of("read_0", "read_1")), "read " + read);
        goTo(v, c, "hosting");
        frames(v, b, 6);
        java.util.Set<String> idle = frames(v, b, 8);
        assertTrue(idle.containsAll(List.of("idle_0", "idle_1", "blink_1")), "idle with blinks " + idle);
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        java.util.Set<String> happy = frames(v, b, 0.6f);
        assertTrue(happy.containsAll(List.of("happy_0", "happy_2", "happy_4")), "happy " + happy);
    }

    @Test
    void blipsComeEveryThirdCharacterAndOnlyWhileOn() {
        int[] played = {0};
        assertEquals(0, GuideView.blips(0, 2, true, () -> played[0]++));
        assertEquals(0, played[0]);
        assertEquals(9, GuideView.blips(0, 10, true, () -> played[0]++));
        assertEquals(3, played[0], "one blip per 3 characters");
        assertEquals(9, GuideView.blips(9, 11, true, () -> played[0]++), "nothing new yet");
        assertEquals(3, played[0]);
        assertEquals(18, GuideView.blips(9, 19, false, () -> played[0]++), "off: the count advances, nothing plays");
        assertEquals(3, played[0]);
        assertEquals(21, GuideView.blips(18, 21, true, () -> played[0]++), "back on mid-bubble: no burst, only the new blip");
        assertEquals(4, played[0]);
    }

    @Test
    void typedCharactersAndPasteAreNotConsumedWithoutATextField() {
        GuideView v = view(GuideView.Mode.INGAME);
        assertFalse(v.charTyped('a'));
        assertFalse(v.paste("abc"));
        assertNull(v.pendingWikiTarget);
    }
}
