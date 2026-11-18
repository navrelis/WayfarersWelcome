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

/** The settings card under the header's gear: placement, closing, applying the saved state, live size change, offline renders; the voice lines. */
class GuideSettingsTest {
    private static final int[][] SIZES = {{854, 480}, {1280, 720}, {1920, 1080}, {2560, 1440}};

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
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0);
        Sfx.setPlayerVolume(1f, false);
    }

    private GuideView view(GuideView.Mode mode) {
        GuideView v = new GuideView(mode, Content.load(config));
        v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.5f, "Loading resources"));
        return v;
    }

    private ImageBackend frame(GuideView v, int w, int h) {
        ImageBackend b = new ImageBackend(w, h, 0);
        b.raster = false;
        v.render(b, -1, -1, 0);
        return b;
    }

    private static void click(GuideView v, GuideView.Rect r) {
        assertTrue(v.mouseClicked(r.x() + r.w() / 2.0, r.y() + r.h() / 2.0, 0));
    }

    @Test
    void theCardHangsUnderTheGearAtTheRightEdge() {
        for (GuideView.Mode mode : GuideView.Mode.values()) {
            for (int[] size : SIZES) {
                GuideView v = view(mode);
                ImageBackend b = frame(v, size[0], size[1]);
                String name = mode + " " + size[0] + "x" + size[1];
                assertEquals(b.guiWidth() - SiteHeader.GUTTER, v.card.right(), name + " right edge");
                assertEquals(SiteHeader.H + 6, v.card.y(), name);
                assertTrue(v.card.x() >= SiteHeader.GUTTER && v.card.bottom() <= b.guiHeight(), name + " inside: " + v.card);
                assertEquals(mode == GuideView.Mode.BOOT, v.settings.box(SiteSettings.Control.AUTO) != null, name + " the auto row only at boot");
            }
        }
    }

    @Test
    void escClosesTheCardBeforeAnythingElse() {
        GuideView game = view(GuideView.Mode.INGAME);
        frame(game, 854, 480);
        click(game, game.wiki.header.gear);
        assertTrue(game.keyPressed(256, 0), "Esc is taken by the open card");
        assertFalse(game.wantsToClose(), "the guide stays open");
        assertTrue(game.keyPressed(256, 0) && game.wantsToClose(), "the next Esc closes the in-game guide");

        GuideView boot = view(GuideView.Mode.BOOT);
        frame(boot, 854, 480);
        assertFalse(boot.keyPressed(256, 0), "the boot guide ignores Esc");
        click(boot, boot.wiki.header.gear);
        assertTrue(boot.keyPressed(256, 0));
        assertFalse(boot.keyPressed(256, 0));
    }

    @Test
    void theCardsAutoRowAndTheStripSwitchAreOneSetting() {
        GuideView v = view(GuideView.Mode.BOOT);
        frame(v, 1280, 720);
        click(v, v.wiki.header.gear);
        click(v, v.settings.box(SiteSettings.Control.AUTO));
        assertTrue(v.settingsOpen, "a click on the card keeps it open");
        assertTrue(PlayerState.load(config.resolve("player_state.json")).autoContinue);
        v.keyPressed(256, 0);
        click(v, v.autoSwitch);
        assertFalse(PlayerState.load(config.resolve("player_state.json")).autoContinue, "the strip switches the same setting back");
    }

    @Test
    void constructionAppliesTheSavedState() throws Exception {
        PlayerState s = new PlayerState();
        s.guideScale = 125;
        s.sfxVolume = 0.4f;
        s.save(config.resolve("player_state.json"));
        view(GuideView.Mode.BOOT);
        assertEquals(1.25f, GuiScale.pick(1920, 1080), 1e-6f);
        assertEquals(0.4f, PlayerState.load(config.resolve("player_state.json")).sfxVolume);
    }

    @Test
    void aSizeChangeAppliesOnTheNextFrameAndEveryLayoutFollows() throws Exception {
        GuideView v = view(GuideView.Mode.INGAME);
        frame(v, 1920, 1080);
        click(v, v.wiki.header.gear);
        frame(v, 1920, 1080);
        click(v, v.settings.box(SiteSettings.Control.MINUS));
        v.mouseReleased(0, 0, 0);
        assertEquals(0.9f, GuiScale.pick(1920, 1080), 1e-6f, "applied at once");
        assertEquals(90, PlayerState.load(config.resolve("player_state.json")).guideScale, "and saved");
        ImageBackend b = frame(v, 1920, 1080);
        b.raster = true;
        v.render(b, -1, -1, 0);
        assertEquals(0.9f, b.scale, 1e-6f);
        assertEquals(List.of(), b.problems);
        assertEquals(b.guiWidth() - SiteHeader.GUTTER, v.card.right(), "the card is laid out again in the larger viewport");
        assertEquals(b.guiWidth(), v.wiki.page.width, "and the page");
    }

    @Test
    void rendersWithTheCardOpenAtAllSizes() throws Exception {
        Path out = Path.of("build", "settings-guide");
        Files.createDirectories(out);
        for (GuideView.Mode mode : GuideView.Mode.values()) {
            for (int[] size : SIZES) {
                GuideView v = view(mode);
                ImageBackend b = frame(v, size[0], size[1]);
                click(v, v.wiki.header.gear);
                for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f);
                b = new ImageBackend(size[0], size[1], 0);
                GuideView.Rect gear = v.wiki.header.gear;
                v.render(b, gear.x() + 8, gear.y() + 8, 0);
                assertEquals(List.of(), b.problems, mode + " " + size[0] + "x" + size[1]);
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
        assertFalse(v.speaking(), "back to the page's text");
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
        click(v, v.wiki.header.close);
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
