package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.Page;
import navrelis.wayfarerswelcome.boot.BootTiming;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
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

    @BeforeEach
    void newRun() {
        GuideView.lastSlug = null;
    }

    @org.junit.jupiter.api.AfterEach
    void resetScale() {
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0); // views apply the player state's guide size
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

    /** The page the constructor opens (the Tips page on a later boot included) is silent; every later page plays its sound. */
    @Test
    void theStartPageIsSilent() {
        java.util.List<String> heard = new java.util.ArrayList<>();
        java.util.function.Consumer<String> real = GuideView.sound;
        GuideView.sound = heard::add;
        try {
            view(GuideView.Mode.BOOT, "later"); // first launch
            GuideView v = view(GuideView.Mode.BOOT, "later"); // later boot: the Tips page
            assertEquals("guide/ingame_tips", v.wiki.slug());
            assertEquals(List.of(), heard, "no sound for the start page");
            goTo(v, "welcome");
            assertEquals(List.of("tab"), heard);
            goTo(v, "ingame_tips");
            assertEquals(List.of("tab", "tip"), heard, "the Tips page sounds when opened later");
        } finally {
            GuideView.sound = real;
        }
    }

    @Test
    void nothingClippedAndEverythingOnWholePixels() throws Exception {
        Path out = Path.of("build", "guide-preview");
        Files.createDirectories(out);
        for (GuideView.Mode mode : GuideView.Mode.values()) {
            for (int[] size : SIZES) {
                GuideView v = view(mode);
                ImageBackend b = new ImageBackend(size[0], size[1], 0);
                b.raster = false;
                for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f); // type out the bubble
                b.raster = true;
                v.render(b, -1, -1, 0);
                ImageIO.write(b.image, "png", out.resolve(mode.name().toLowerCase() + "_" + size[0] + "x" + size[1] + ".png").toFile());
                assertEquals(List.of(), b.problems, mode + " " + size[0] + "x" + size[1]);
                int top = SiteHeader.H + (mode == GuideView.Mode.BOOT ? GuideView.BAND : 0);
                assertTrue(v.mascot.y() >= top && v.mascot.bottom() <= b.guiHeight(), "the Wayfarer under the header and strip");
            }
        }
    }

    /** Every guide page, top and bottom, at a small and a large size; previews in build/guide-preview/pages/. */
    @Test
    void everyPageDrawsOnWholePixels() throws Exception {
        Path out = Path.of("build", "guide-preview", "pages");
        Files.createDirectories(out);
        Defaults.copyIfMissing(dir.resolve("config"), Defaults.ROOT); // else Content.load reads an empty folder: the "error_pages" page
        List<Page> pages = Content.load(dir.resolve("config")).pages();
        for (int[] size : new int[][] {{854, 480}, {1920, 1080}}) {
            GuideView v = view(GuideView.Mode.BOOT);
            for (Page p : pages) {
                assertTrue(v.wiki.open(GuidePages.slug(p), null), p.id());
                for (boolean bottom : new boolean[] {false, true}) {
                    ImageBackend b = new ImageBackend(size[0], size[1], 0);
                    b.raster = false;
                    for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f);
                    v.keyPressed(bottom ? 269 : 268, 0); // end, home
                    b.raster = true;
                    v.render(b, -1, -1, 0);
                    String name = p.id() + "_" + (bottom ? "bottom" : "top") + "_" + size[0] + "x" + size[1];
                    ImageIO.write(b.image, "png", out.resolve(name + ".png").toFile());
                    assertEquals(List.of(), b.problems, name);
                }
            }
        }
    }

    /** A new device scale with the same viewport size (a later guide-size setting) lays the bubble and the strip out again for the new font face. */
    @Test
    void relayoutWhenOnlyTheScaleChanges() {
        // own config folders: both open on the first-launch page
        GuideView v = view(GuideView.Mode.BOOT, "a"), fresh = view(GuideView.Mode.BOOT, "b");
        GuiScale.setContentScale(1);
        ImageBackend small = new ImageBackend(800, 480, 0);
        GuiScale.setContentScale(1.5f);
        ImageBackend big = new ImageBackend(1200, 720, 0), reference = new ImageBackend(1200, 720, 0);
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
        for (GuideView.Rect r : List.of(v.bubble, v.stripLabel)) {
            for (int y = Math.round(r.y() * 1.5f); y < Math.round(r.bottom() * 1.5f); y++) {
                for (int x = Math.round(r.x() * 1.5f); x < Math.round(r.right() * 1.5f); x++) {
                    assertEquals(reference.image.getRGB(x, y), big.image.getRGB(x, y), "pixel " + x + "," + y + " in " + r);
                }
            }
        }
    }

    @Test
    void wheelScrollsThePageButNotUnderTheSettingsCard() {
        GuideView v = view(GuideView.Mode.INGAME);
        ImageBackend b = new ImageBackend(854, 480, 0);
        v.render(b, -1, -1, 0);
        assertTrue(v.wiki.maxScroll() > 3 * WikiLayout.LINE, "the Welcome page is taller than the window");
        assertTrue(v.mouseScrolled(100, 200, -1));
        assertEquals(3 * WikiLayout.LINE, v.wiki.scroll, "one notch down = three lines");
        assertTrue(v.mouseScrolled(100, 200, 1));
        assertEquals(0, v.wiki.scroll);
        v.settingsOpen = true;
        assertTrue(v.mouseScrolled(v.card.x() + 4, v.card.bottom() - 4, -1));
        assertEquals(0, v.wiki.scroll, "the wheel over the card leaves the page");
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

    private static void goTo(GuideView v, String page) {
        assertTrue(v.wiki.open(GuidePages.PREFIX + page, null), page);
    }

    /** Before the hand-over the strip's line says the game window may stay dark; the track becomes a line; in the game window it is gone. */
    @Test
    void theHandOverLineTakesTheTrackRoomUntilTheGameWindow() {
        GuideView v = view(GuideView.Mode.BOOT);
        v.handoverSoon = () -> true;
        v.setProgress(new LoadProgress(LoadProgress.Stage.EARLY, 0.38f, "Starting mods..."));
        ImageBackend b = new ImageBackend(854, 480, 0);
        v.render(b, -1, -1, 0.1f);
        assertTrue(v.warning() && v.thinBar);
        v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.1f, "Loading resources"));
        v.render(b, -1, -1, 0.1f);
        assertTrue(!v.warning() && !v.thinBar);
        assertEquals(List.of(), b.problems);
    }

    @Test
    void barAtNinetyNinePercentSaysAlmostThereAndKeepsMoving() throws Exception {
        Path out = Path.of("build", "guide-preview");
        Files.createDirectories(out);
        GuideView v = view(GuideView.Mode.BOOT);
        v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.99f, "Loading resources"));
        ImageBackend b = new ImageBackend(1280, 720, 0);
        for (int i = 0; i < 30; i++) v.render(b, -1, -1, 0.1f); // the bar catches up with its target
        assertEquals("Almost there...", v.labelText(v.targetFraction()));
        assertEquals(List.of(), b.problems);
        java.awt.image.BufferedImage[] frames = new java.awt.image.BufferedImage[3];
        for (int i = 0; i < frames.length; i++) {
            b = new ImageBackend(1280, 720, 0);
            v.render(b, -1, -1, 0.5f);
            assertEquals(List.of(), b.problems);
            frames[i] = b.image;
            ImageIO.write(b.image, "png", out.resolve("boot_almost_there_" + i + "_1280x720.png").toFile());
        }
        assertTrue(!same(frames[0], frames[1], v.bar, b.scale) || !same(frames[1], frames[2], v.bar, b.scale), "the sheen moves while the bar waits");

        v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.5f, "Loading resources"));
        for (int i = 0; i < 30; i++) v.render(b, -1, -1, 0.1f);
        assertTrue(v.labelText(v.targetFraction()).startsWith("Loading resources "), "below 99 % the percent is shown");
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        assertEquals("Ready. Press Continue.", v.labelText(v.targetFraction()));
    }

    /** The two images agree inside r (GUI px at the given GUI scale). */
    private static boolean same(java.awt.image.BufferedImage a, java.awt.image.BufferedImage c, GuideView.Rect r, float s) {
        for (int y = Math.round(r.y() * s); y < Math.round(r.bottom() * s); y++) {
            for (int x = Math.round(r.x() * s); x < Math.round(r.right() * s); x++) if (a.getRGB(x, y) != c.getRGB(x, y)) return false;
        }
        return true;
    }

    @Test
    void enterPressesContinueOnlyWhenItIsUnlocked() {
        GuideView v = view(GuideView.Mode.BOOT);
        v.render(new ImageBackend(854, 480, 0), -1, -1, 0);
        String page = v.wiki.slug();
        assertTrue(!v.keyPressed(257, 0) && !v.wantsToClose(), "locked while loading");
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        assertTrue(v.keyPressed(257, 0), "Enter handled once loaded");
        assertTrue(v.wantsToClose(), "Enter presses Continue");
        assertEquals(page, v.wiki.slug(), "Enter never changes the page");

        GuideView game = view(GuideView.Mode.INGAME);
        game.render(new ImageBackend(854, 480, 0), -1, -1, 0);
        assertTrue(game.keyPressed(335, 0) && game.wantsToClose(), "keypad Enter closes the in-game guide");
    }

    @Test
    void mascotAnimations() {
        GuideView v = view(GuideView.Mode.BOOT);
        ImageBackend b = new ImageBackend(854, 480, 0);
        b.raster = false;
        v.render(b, -1, -1, 0);
        goTo(v, "welcome");
        java.util.Set<String> wave = frames(v, b, 1.2f);
        assertTrue(wave.containsAll(List.of("wave_up", "wave_0", "wave_1")), "wave " + wave);
        assertTrue(frames(v, b, 1).stream().anyMatch(f -> f.startsWith("talk_")), "talks while the bubble types");
        goTo(v, "memory");
        java.util.Set<String> point = frames(v, b, 1.5f);
        assertTrue(point.containsAll(List.of("point_0", "point_1")), "point " + point);
        goTo(v, "about");
        frames(v, b, 6); // let the bubble finish typing
        java.util.Set<String> read = frames(v, b, 2);
        assertTrue(read.containsAll(List.of("read_0", "read_1")), "read " + read);
        goTo(v, "hosting");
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
    void typedCharactersAndPasteAreNotConsumedWithoutAFocusedSearch() {
        GuideView v = view(GuideView.Mode.INGAME);
        assertFalse(v.charTyped('a'));
        assertFalse(v.paste("abc"));
    }
}
