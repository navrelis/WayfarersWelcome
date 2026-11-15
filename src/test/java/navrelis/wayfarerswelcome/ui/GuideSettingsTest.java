package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.audio.Sfx;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The settings panel inside the guide: gear button, closing, applying the saved state, live size change, offline renders. */
class GuideSettingsTest {
    private static final int[][] SIZES = {{854, 480}, {1280, 720}, {1920, 1080}, {2560, 1440}};
    private static final int GEAR_X = 8;

    @TempDir
    Path dir;
    private Path config;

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
        Sfx.setPlayerVolume(0f, true); // clicks play feedback sounds: keep them silent
    }

    @AfterEach
    void reset() {
        GuiScale.setPreferred(0);
        Sfx.setPlayerVolume(1f, false);
    }

    private GuideView view(GuideView.Mode mode) {
        GuideView v = new GuideView(mode, Content.load(config));
        v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.5f, "Loading resources"));
        return v;
    }

    private ImageBackend frame(GuideView v, int w, int h) {
        ImageBackend b = new ImageBackend(w, h, 6);
        b.raster = false;
        v.render(b, -1, -1, 0);
        return b;
    }

    private static void clickGear(GuideView v) {
        assertTrue(v.mouseClicked(v.gear.x() + GEAR_X, v.gear.y() + GEAR_X, 0));
    }

    @Test
    void gearButtonSitsLeftOfThePageButtonsOnTheirRow() {
        for (int[] size : SIZES) {
            GuideView v = view(GuideView.Mode.BOOT);
            frame(v, size[0], size[1]);
            assertEquals(16, v.gear.w());
            assertEquals(16, v.gear.h());
            assertEquals(v.prev.y(), v.gear.y());
            assertTrue(v.gear.right() <= v.prev.x() - 2, "gap to the < button");
            assertTrue(v.gear.x() >= v.inner.x() && v.gear.right() <= v.inner.right(), "inside the page");
            assertTrue(v.gear.x() >= v.bubble.right(), "clear of the speech bubble");
        }
    }

    @Test
    void escClosesThePanelBeforeAnythingElse() {
        GuideView game = view(GuideView.Mode.INGAME);
        frame(game, 854, 480);
        clickGear(game);
        assertTrue(game.keyPressed(256, 0), "Esc is taken by the open panel");
        assertFalse(game.wantsToClose(), "the guide stays open");
        assertTrue(game.keyPressed(256, 0) && game.wantsToClose(), "the next Esc closes the in-game guide");

        GuideView boot = view(GuideView.Mode.BOOT);
        frame(boot, 854, 480);
        assertFalse(boot.keyPressed(256, 0), "the boot guide ignores Esc");
        clickGear(boot);
        assertTrue(boot.keyPressed(256, 0));
        assertFalse(boot.keyPressed(256, 0));
    }

    @Test
    void gearTogglesAndATabClickOrAPageTurnCloses() {
        GuideView v = view(GuideView.Mode.BOOT);
        frame(v, 1280, 720);
        clickGear(v);
        clickGear(v);
        assertFalse(v.keyPressed(256, 0), "the gear again closes it");
        clickGear(v);
        int tab = v.tabs.x() + 10, row = v.tabs.y() + 8;
        assertTrue(v.mouseClicked(tab, row, 0));
        assertFalse(v.keyPressed(256, 0), "a tab click closes it, even the tab of the current page");
        clickGear(v);
        v.keyPressed(262, 0);
        assertFalse(v.keyPressed(256, 0), "turning the page closes it");
    }

    @Test
    void constructionAppliesTheSavedState() throws Exception {
        PlayerState s = new PlayerState();
        s.guideScale = 2;
        s.sfxVolume = 0.4f;
        s.save(config.resolve("player_state.json"));
        view(GuideView.Mode.BOOT);
        assertEquals(2, GuiScale.pick(1920, 1080));
        assertEquals(0.4f, PlayerState.load(config.resolve("player_state.json")).sfxVolume);
    }

    @Test
    void aSizeChangeAppliesOnTheNextFrameAndEveryLayoutFollows() throws Exception {
        GuideView v = view(GuideView.Mode.INGAME);
        frame(v, 1920, 1080);
        int oldWidth = v.frame.w();
        clickGear(v);
        frame(v, 1920, 1080);
        SettingsPanel.Layout l = SettingsPanel.layout(Assets.get().body(4), v.text.x(), v.text.y(), v.text.w(), v.text.h(), 4);
        assertTrue(v.mouseClicked(l.minus().x() + 8, l.minus().y() + 8, 0));
        v.mouseReleased(0, 0, 0);
        assertEquals(3, GuiScale.pick(1920, 1080), "applied at once");
        assertEquals(3, PlayerState.load(config.resolve("player_state.json")).guideScale, "and saved");
        ImageBackend b = frame(v, 1920, 1080);
        b.raster = true;
        v.render(b, -1, -1, 0);
        assertEquals(3, b.scale);
        assertTrue(v.frame.w() > oldWidth, "the book is laid out again in a larger GUI: " + v.frame.w() + " vs " + oldWidth);
        assertEquals(List.of(), b.problems);
        assertEquals(1920 / 3, v.frame.w() + 2 * v.frame.x(), 1, "centred in the window");
    }

    @Test
    void rendersWithThePanelOpenAtAllSizes() throws Exception {
        Path out = Path.of("build", "settings-guide");
        Files.createDirectories(out);
        for (GuideView.Mode mode : GuideView.Mode.values()) {
            for (int[] size : SIZES) {
                GuideView v = view(mode);
                ImageBackend b = frame(v, size[0], size[1]);
                clickGear(v);
                for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f);
                b = new ImageBackend(size[0], size[1], 6);
                v.render(b, v.gear.x() + 8, v.gear.y() + 8, 0);
                assertEquals(List.of(), b.problems, mode + " " + size[0] + "x" + size[1]);
                SettingsPanel.Layout l = SettingsPanel.layout(Assets.get().body(b.scale), v.text.x(), v.text.y(), v.text.w(), v.text.h(), GuiScale.maxFor(size[0], size[1]));
                assertTrue(l.voice().y() + l.voice().h() <= v.text.bottom(), "the last row fits the page area at " + size[0] + "x" + size[1]);
                assertTrue(l.value().x() + l.value().w() <= v.text.right(), "nothing past the right edge");
                ImageIO.write(b.image, "png", out.resolve(mode.name().toLowerCase() + "_" + size[0] + "x" + size[1] + ".png").toFile());
            }
        }
    }

    // ---- voice lines (the clock is faked; Sfx is muted and never plays in tests) ----

    private GuideView speaker(double[] now) {
        VoiceLines.resetRun();
        GuideView v = view(GuideView.Mode.BOOT);
        v.clock = () -> now[0];
        return v;
    }

    @Test
    void greetingStartsOnTheFirstFrameOnceAndEndsWithTheAudio() {
        double[] now = {1000};
        GuideView v = speaker(now);
        ImageBackend b = frame(v, 1280, 720);
        assertTrue(v.speaking());
        now[0] += Sfx.lineSeconds("voice_greeting") - 0.5;
        v.render(b, -1, -1, 0.1f);
        assertTrue(v.speaking());
        now[0] += 1;
        v.render(b, -1, -1, 0.1f);
        assertFalse(v.speaking(), "back to the normal tips");
        GuideView second = view(GuideView.Mode.BOOT);
        frame(second, 1280, 720);
        assertFalse(second.speaking(), "a view made again (early window handoff) does not repeat it");
    }

    @Test
    void readyLineAfterLoadingAndStoppedByContinue() {
        double[] now = {1000};
        GuideView v = speaker(now);
        ImageBackend b = frame(v, 1280, 720);
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        v.render(b, -1, -1, 0.1f);
        assertTrue(v.speaking(), "the ready line replaces the greeting");
        assertTrue(v.mouseClicked(v.cont.x() + 5, v.cont.y() + 5, 0));
        assertTrue(v.wantsToClose());
        assertFalse(v.speaking(), "Continue stops the line");
    }

    @Test
    void voiceOffAndInGameStaySilent() throws Exception {
        PlayerState s = new PlayerState();
        s.voiceLines = false;
        s.save(config.resolve("player_state.json"));
        GuideView off = speaker(new double[] {0});
        frame(off, 1280, 720);
        assertFalse(off.speaking());
        PlayerState.load(config.resolve("player_state.json")).voiceLines = true;
        new PlayerState().save(config.resolve("player_state.json"));
        VoiceLines.resetRun();
        GuideView game = view(GuideView.Mode.INGAME);
        frame(game, 1280, 720);
        assertFalse(game.speaking());
    }

    @Test
    void lineTextAlwaysFitsTheBubble() {
        for (int[] size : new int[][] {{400, 240}, {800, 600}, {854, 480}, {1280, 720}, {2560, 1440}}) {
            double[] now = {1000};
            GuideView v = speaker(now);
            ImageBackend b = frame(v, size[0], size[1]);
            for (int i = 0; i < 130 && v.speaking(); i++) {
                v.render(b, -1, -1, 0.1f);
                assertFalse(v.bubbleClipped(), "line text clipped at " + size[0] + "x" + size[1] + " frame " + i);
            }
        }
    }
}
