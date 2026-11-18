package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.audio.Sfx;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import navrelis.wayfarerswelcome.early.SoftBackend;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The boot guide's launch intro: timeline, skipping, once per run, voice and auto-continue; frame strip in build/intro-preview/. */
class IntroTest {
    private static final double START = 1000;

    @TempDir
    Path dir;
    private Path config;
    /** The fake monotonic clock every view in a test shares. */
    private final double[] now = {START};

    @BeforeAll
    static void noBootHistory() throws Exception {
        var history = BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new java.util.ArrayList<long[]>());
    }

    @BeforeEach
    void setUp() {
        config = dir.resolve("config");
        Defaults.copyIfMissing(config, Defaults.ROOT);
        Sfx.setPlayerVolume(0f, true);
        Intro.resetRun();
        VoiceLines.resetRun();
    }

    @AfterEach
    void reset() {
        Sfx.setPlayerVolume(1f, false);
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0); // views apply the player state's guide size
    }

    private GuideView view(GuideView.Mode mode) {
        GuideView v = new GuideView(mode, Content.load(config)).withIntro();
        v.clock = () -> now[0];
        v.setProgress(new LoadProgress(LoadProgress.Stage.EARLY, 0.4f, "Starting mods..."));
        return v;
    }

    /** Moves the clock to t seconds after the start and draws a frame (no pixels). */
    private static void at(GuideView v, double[] now, double t, ImageBackend b) {
        float dt = (float) (START + t - now[0]);
        now[0] = START + t;
        v.render(b, -1, -1, Math.max(0, dt));
    }

    private static ImageBackend checks() {
        ImageBackend b = new ImageBackend(1280, 720, 6);
        b.raster = false;
        return b;
    }

    // ---- timeline ----

    @Test
    void timelineIsShortAndEndsInTheGuide() {
        assertTrue(Intro.LENGTH >= 1.5f && Intro.LENGTH <= 2.5f, "about two seconds");
        assertEquals(0, Intro.guide(0));
        assertEquals(0, Intro.guide(1.2f), "the guide waits while she waves");
        assertEquals(1, Intro.guide(Intro.LENGTH));
        assertEquals(0, Intro.glide(1.2f));
        assertEquals(1, Intro.glide(Intro.LENGTH), "she lands in the strip at the end");
        assertEquals(0, Intro.caption(0));
        assertEquals(1, Intro.caption(1), "the ribbon is shown while she waves");
        assertEquals(0, Intro.caption(Intro.LENGTH), "and gone before she lands");
        assertEquals(0, Intro.opacity(0));
        assertEquals(1, Intro.opacity(0.5f));
        assertEquals(0, Intro.rise(Intro.LENGTH), 1e-6);
        assertTrue(Intro.rise(0) > 10, "she rises from below");
        for (float t = 0; t < Intro.LENGTH; t += 0.01f) {
            assertTrue(Intro.guide(t) <= Intro.guide(t + 0.01f) && Intro.glide(t) <= Intro.glide(t + 0.01f), "no step back at " + t);
        }
    }

    @Test
    void sheWavesThenHops() {
        Assets.Mascot m = Assets.get().mascot;
        Set<String> seen = new TreeSet<>();
        String previous = null;
        int changes = 0;
        for (float t = 0; t <= Intro.LENGTH; t += 0.01f) {
            String f = Intro.frame(m, t);
            assertNotNull(m.frames().get(f), f);
            if (!f.equals(previous)) changes++;
            previous = f;
            seen.add(f);
        }
        assertTrue(seen.containsAll(List.of("wave_up", "wave_0", "wave_1", "happy_0", "happy_4")), "frames " + seen);
        assertEquals("idle_0", Intro.frame(m, 0));
        assertTrue(changes >= 10, "animated, not a still: " + changes);
        assertEquals(2, Intro.upscale(240, 48), "at least 2 device px per texel");
        assertEquals(9, Intro.upscale(1080, 48), "two fifths of 1080 px high");
        assertEquals(12, Intro.upscale(1440, 48), "two fifths of 1440 px high");
    }

    @Test
    void runWideClockStartsOnceAndSkipEndsIt() {
        assertEquals(0, Intro.time(50));
        assertEquals(1.5f, Intro.time(51.5), 1e-6);
        assertEquals(Intro.LENGTH, Intro.time(60));
        assertEquals(0, Intro.time(40), "never before its start");
        Intro.skip();
        assertEquals(Intro.LENGTH, Intro.time(50.1));
        Intro.resetRun();
        assertEquals(0, Intro.time(70));
    }

    // ---- in the guide ----

    @Test
    void playsOnEveryBootGuideButNeverInGame() {
        GuideView boot = view(GuideView.Mode.BOOT);
        at(boot, now, 0, checks());
        assertTrue(boot.introRunning());
        GuideView game = view(GuideView.Mode.INGAME);
        at(game, now, 0.1, checks());
        assertFalse(game.introRunning(), "the in-game guide has no intro");
        GuideView plain = new GuideView(GuideView.Mode.BOOT, Content.load(config));
        plain.clock = () -> now[0];
        assertFalse(plain.introRunning(), "only views made with the intro play it");
        at(boot, now, Intro.LENGTH, checks());
        assertFalse(boot.introRunning());
    }

    @Test
    void secondViewContinuesTheRunsIntro() {
        GuideView first = view(GuideView.Mode.BOOT);
        at(first, now, 0, checks());
        at(first, now, 1.0, checks());
        GuideView second = view(GuideView.Mode.BOOT); // the early window handoff made a new one
        at(second, now, 1.0, checks());
        assertTrue(second.introRunning(), "still on");
        assertEquals(1.0f, Intro.time(now[0]), 1e-6, "continues, does not restart");
        at(second, now, Intro.LENGTH + 0.01, checks());
        assertFalse(second.introRunning());
        GuideView third = view(GuideView.Mode.BOOT);
        at(third, now, 5, checks());
        assertFalse(third.introRunning(), "over for the rest of the run");
    }

    @Test
    void clickSkipsWithoutPressingAButton() {
        GuideView v = view(GuideView.Mode.BOOT);
        at(v, now, 0, checks());
        at(v, now, 1.8, checks()); // the guide is fading in (the header is laid out), the intro still runs
        GuideView.Rect gear = v.wiki.header.gear;
        assertTrue(v.mouseClicked(gear.x() + 5, gear.y() + 5, 0), "the click is used up");
        assertFalse(v.settingsOpen, "the hidden gear was not pressed");
        assertFalse(v.introRunning(), "jumped to the end");
        GuideView second = view(GuideView.Mode.BOOT);
        at(second, now, 0.6, checks());
        assertFalse(second.introRunning(), "skipped for the whole run");
        at(v, now, 0.6, checks());
        assertTrue(v.mouseClicked(gear.x() + 5, gear.y() + 5, 0));
        assertTrue(v.settingsOpen, "the next click works as usual");
    }

    @Test
    void spaceEnterOrEscSkipOtherKeysWait() {
        for (int key : new int[] {32, 257, 335, 256}) {
            Intro.resetRun();
            GuideView v = view(GuideView.Mode.BOOT);
            v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
            at(v, now, 0.3, checks());
            String page = v.wiki.slug();
            assertFalse(v.keyPressed(264, 0), "down arrow does nothing during the intro");
            assertEquals(page, v.wiki.slug());
            assertEquals(0, v.wiki.scroll);
            assertTrue(v.introRunning());
            assertTrue(v.keyPressed(key, 0), "key " + key);
            assertFalse(v.introRunning(), "key " + key + " skips");
            assertFalse(v.wantsToClose(), "Enter only skipped, it did not press Continue");
            now[0] = START;
        }
    }

    @Test
    void greetingStartsWithTheIntroAndTypesInTheTimeLeft() {
        GuideView v = view(GuideView.Mode.BOOT);
        ImageBackend b = checks();
        at(v, now, 0, b);
        assertEquals(VoiceLines.Line.GREETING, v.voiceLine(), "the welcome is spoken from the first frame");
        for (double t = 0.1; t < Intro.LENGTH - 0.05; t += 0.1) {
            at(v, now, t, b);
            assertEquals(0, v.typed, "no bubble text while the intro runs");
        }
        at(v, now, Intro.LENGTH, b);
        double seconds = Sfx.lineSeconds("voice_greeting");
        float expected = VoiceLines.charsPerSecond(VoiceLines.Line.GREETING.chars(), seconds - Intro.LENGTH);
        assertEquals(expected, v.lineSpeed, 1e-3, "the text ends together with the audio");
        at(v, now, Intro.LENGTH + 0.5, b);
        assertTrue(v.typed > 0, "the bubble types once the guide is in");
        GuideView second = view(GuideView.Mode.BOOT);
        at(second, now, Intro.LENGTH + 0.6, b);
        assertNull(second.voiceLine(), "spoken once per run");
    }

    @Test
    void skippedIntroAlsoKeepsTheBubbleInTimeWithTheAudio() {
        GuideView v = view(GuideView.Mode.BOOT);
        ImageBackend b = checks();
        at(v, now, 0, b);
        at(v, now, 0.7, b);
        v.keyPressed(32, 0);
        at(v, now, 0.75, b);
        double seconds = Sfx.lineSeconds("voice_greeting");
        assertEquals(VoiceLines.charsPerSecond(VoiceLines.Line.GREETING.chars(), seconds - 0.75), v.lineSpeed, 1e-3);
    }

    @Test
    void autoContinueAndTheReadyLineWaitForTheEnd() {
        PlayerState s = new PlayerState();
        s.autoContinue = true;
        s.save(config.resolve("player_state.json"));
        GuideView v = view(GuideView.Mode.BOOT);
        ImageBackend b = checks();
        at(v, now, 0, b);
        at(v, now, 0.5, b);
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        at(v, now, 1.0, b);
        assertFalse(v.wantsToClose(), "loading finished during the intro: it still plays out");
        assertTrue(v.introRunning());
        at(v, now, Intro.LENGTH, b);
        assertTrue(v.wantsToClose(), "auto-continue acts after it");

        VoiceLines.resetRun();
        Intro.resetRun();
        new PlayerState().save(config.resolve("player_state.json"));
        now[0] = START;
        GuideView w = view(GuideView.Mode.BOOT);
        at(w, now, 0, b);
        w.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        at(w, now, 1.0, b);
        assertEquals(VoiceLines.Line.GREETING, w.voiceLine(), "the ready line does not cut the welcome short");
        at(w, now, Intro.LENGTH, b);
        at(w, now, Intro.LENGTH + 0.05, b);
        assertEquals(VoiceLines.Line.READY, w.voiceLine(), "it follows the intro");
        assertFalse(w.wantsToClose());
    }

    // ---- drawing ----

    /** The frame strip at two window sizes, everything on whole screen pixels (the site fills the window: no margin). */
    @Test
    void frameStrip() throws Exception {
        Path out = Path.of("build", "intro-preview");
        Files.createDirectories(out);
        double[] times = {0, 0.15, 0.3, 0.6, 1.0, 1.5, 1.7, 1.85, 2.0, 2.1, Intro.LENGTH};
        for (int[] size : new int[][] {{1280, 720}, {1920, 1080}}) {
            Intro.resetRun();
            VoiceLines.resetRun();
            now[0] = START;
            GuideView v = view(GuideView.Mode.BOOT);
            for (double t : times) {
                ImageBackend b = new ImageBackend(size[0], size[1], 0);
                at(v, now, t, b);
                String name = String.format("intro_%s_%04d", size[0] + "x" + size[1], Math.round(t * 1000));
                ImageIO.write(b.image, "png", out.resolve(name + ".png").toFile());
                assertEquals(List.of(), b.problems, name);
            }
            ImageBackend b = new ImageBackend(size[0], size[1], 0);
            at(v, now, Intro.LENGTH + 1, b);
            ImageIO.write(b.image, "png", out.resolve("intro_" + size[0] + "x" + size[1] + "_end.png").toFile());
            assertFalse(v.introRunning());
        }
    }

    /** The early window's software backend draws intro frames (scaled sprites, see-through tints) like the image backend. */
    @Test
    void softBackendDrawsTheSameIntro() {
        for (int[] size : new int[][] {{1200, 720}, {1920, 1080}}) {
            for (double t : new double[] {0.1, 0.5, 1.0, 1.6, 1.9}) {
                Intro.resetRun();
                VoiceLines.resetRun();
                now[0] = START;
                GuideView v = view(GuideView.Mode.BOOT);
                ImageBackend image = new ImageBackend(size[0], size[1], 0);
                at(v, now, 0, image);
                image = new ImageBackend(size[0], size[1], 0);
                at(v, now, t, image);
                SoftBackend soft = new SoftBackend();
                soft.begin(size[0], size[1]);
                v.render(soft, -1, -1, 0);
                int[] pixels = soft.pixels();
                int differ = 0;
                for (int y = 0; y < size[1]; y++) {
                    for (int x = 0; x < size[0]; x++) {
                        if ((image.image.getRGB(x, y) | 0xFF000000) != pixels[y * size[0] + x]) differ++;
                    }
                }
                assertEquals(0, differ, "pixels differ at t=" + t + " " + size[0] + "x" + size[1]);
            }
        }
    }
}
