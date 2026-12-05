package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.audio.Sfx;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import navrelis.wayfarerswelcome.content.Span;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The mascot modes: the Wayfarer by default, none (no figure, bubble, blips, voice, settings rows, footer room), a pack's own. */
class MascotTest {
    @TempDir
    Path dir;
    private Path config;
    private final double[] now = {0};

    @BeforeAll
    static void noBootHistory() throws Exception {
        var history = BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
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
        Branding.reload(); // no Fabric loader: the defaults again
        Sfx.setPlayerVolume(1f, false);
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0);
    }

    /** A boot (with the intro) or in-game view over the config folder with this branding, voice lines on. */
    private GuideView view(GuideView.Mode mode) {
        Branding.reload(config);
        PlayerState s = new PlayerState();
        s.voiceLines = true;
        s.mascotSounds = true;
        s.save(config.resolve("player_state.json"));
        GuideView.lastSlug = null;
        GuideView v = new GuideView(mode, Content.load(config)).withIntro();
        v.clock = () -> now[0];
        return v;
    }

    /** Renders frames of 0.1 s until t seconds; returns the layout problems. */
    private List<String> run(GuideView v, ImageBackend b, double t) {
        while (now[0] < t) {
            now[0] += 0.1;
            v.render(b, -1, -1, 0.1f);
        }
        return b.problems;
    }

    private static ImageBackend backend() {
        ImageBackend b = new ImageBackend(1280, 720, 0);
        b.raster = false;
        return b;
    }

    private static Assets.Mascot mascot(Path config) {
        Branding.reload(config);
        return Assets.mascot();
    }

    // ---- the Wayfarer ----

    @Test
    void theDefaultIsTheWayfarerFromTheJarWithBothLines() {
        Branding.reload();
        Assets.Mascot m = Assets.mascot();
        assertSame(Assets.get().mascot, m);
        assertEquals(GuideView.MASCOT, m.sheet());
        for (VoiceLines.Line l : VoiceLines.Line.values()) {
            assertEquals(l.sound, m.voices().get(l).sound());
            assertArrayEquals(l.parts, m.voices().get(l).parts());
        }
        assertSame(m, mascot(config), "the shipped welcome.json has no mascot key: the Wayfarer");
    }

    // ---- none ----

    @Test
    void noneHasNoFigureBubbleVoiceOrSettingsRows() throws Exception {
        TestMascot.mode(config, "none");
        GuideView v = view(GuideView.Mode.BOOT);
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        ImageBackend b = backend();
        assertEquals(List.of(), run(v, b, 6));
        assertNull(v.figure);
        assertNull(v.mascot, "no mascot rect");
        assertNull(v.bubble, "the bubble is never laid out");
        assertFalse(v.speaking(), "no voice line");
        assertEquals(0, v.typed);
        assertNull(v.settings.box(SiteSettings.Control.MASCOT));
        assertNull(v.settings.box(SiteSettings.Control.VOICE));
        assertNotNull(v.settings.box(SiteSettings.Control.AUTO));
        GuideView.Rect gear = v.wiki.header.gear;
        v.mouseClicked(gear.x() + gear.w() / 2.0, gear.y() + gear.h() / 2.0, 0);
        assertEquals(List.of(), run(v, b, 6.5), "the settings card without the mascot rows");
        v.mouseClicked(1200, 650, 0); // where she would stand: the site's click, no crash
    }

    @Test
    void noneLeavesNoFooterRoom() throws Exception {
        GuideView v = view(GuideView.Mode.INGAME);
        ImageBackend b = backend();
        v.wiki.open("waystones", null);
        run(v, b, 1);
        int withHer = v.wiki.page.docH;
        TestMascot.mode(config, "none");
        v = view(GuideView.Mode.INGAME);
        v.wiki.open("waystones", null);
        run(v, b, 2);
        assertEquals(withHer - 60, v.wiki.page.docH, "the 60 px at the very bottom were hers");
    }

    @Test
    void noneIntroShowsTheLogoAndCaptionThenTheSite() throws Exception {
        TestMascot.mode(config, "none");
        GuideView v = view(GuideView.Mode.BOOT);
        ImageBackend b = backend();
        b.raster = true;
        assertEquals(List.of(), run(v, b, 1.0));
        assertTrue(v.introRunning());
        assertEquals(List.of(), run(v, b, Intro.LENGTH + 0.2));
        assertFalse(v.introRunning(), "same length as with a mascot");
    }

    // ---- a pack's own ----

    @Test
    void customLoadsItsSheetFramesAndVoices() throws Exception {
        Path m = TestMascot.write(config, "\"voice_lines\": {\"greeting\": [\"Hello there.\", \"Look around.\"], \"ready\": \"Off you go.\"},");
        TestMascot.wav(m.resolve("voice_greeting.wav"), 5);
        TestMascot.wav(m.resolve("voice_ready.wav"), 0.5);
        Assets.Mascot a = mascot(config);
        assertNotNull(a);
        assertEquals("config:mascot/mascot.png", a.sheet());
        assertEquals(44, a.frameW());
        assertEquals(Assets.get().mascot.frames().keySet(), a.frames().keySet());
        assertEquals("config:mascot/voice_greeting.wav", a.voices().get(VoiceLines.Line.GREETING).sound());
        assertArrayEquals(new String[] {"Hello there.", "Look around."}, a.voices().get(VoiceLines.Line.GREETING).parts());
        assertArrayEquals(new String[] {"Off you go."}, a.voices().get(VoiceLines.Line.READY).parts());
        assertEquals(5, Sfx.lineSeconds(a.voices().get(VoiceLines.Line.GREETING).sound()), 0.01);

        GuideView v = view(GuideView.Mode.BOOT);
        v.setProgress(new LoadProgress(LoadProgress.Stage.EARLY, 0.4f, ""));
        ImageBackend b = backend();
        b.raster = true;
        assertEquals(List.of(), run(v, b, 0.2));
        assertEquals(VoiceLines.Line.GREETING, v.voiceLine());
        assertNotNull(v.settings.box(SiteSettings.Control.MASCOT));
        assertNotNull(v.settings.box(SiteSettings.Control.VOICE));
        run(v, b, Intro.LENGTH + 0.1);
        assertEquals(List.of(Span.plain("Hello there.")), v.bubbleSpans(), "the pack's own text");
        assertNotNull(v.mascot);
    }

    @Test
    void aLineWithoutTextPlaysWithoutABubble() throws Exception {
        Path m = TestMascot.write(config, "");
        TestMascot.wav(m.resolve("voice_ready.wav"), 2);
        GuideView v = view(GuideView.Mode.BOOT);
        v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
        ImageBackend b = backend();
        run(v, b, Intro.LENGTH + 0.3);
        assertEquals(VoiceLines.Line.READY, v.voiceLine(), "no greeting file: only the ready line");
        assertEquals(List.of(), v.bubbleSpans());
        run(v, b, Intro.LENGTH + 2.5);
        assertNull(v.voiceLine());
        assertFalse(v.bubbleSpans().isEmpty(), "the page's text again after the line");
    }

    @Test
    void customWithoutVoiceFilesHasNoVoiceRow() throws Exception {
        TestMascot.write(config, "");
        GuideView v = view(GuideView.Mode.INGAME);
        run(v, backend(), 0.5);
        assertNotNull(v.figure);
        assertNotNull(v.settings.box(SiteSettings.Control.MASCOT), "blips: the built-in ones");
        assertNull(v.settings.box(SiteSettings.Control.VOICE));
    }

    @Test
    void customWithoutMsListsLoadsWith100MsFrames() throws Exception {
        Path m = TestMascot.write(config, "");
        String json = Files.readString(m.resolve("mascot.json"));
        String noMs = json.replaceAll("\"ms\":\\s*\\[[^\\]]*\\],", "");
        assertFalse(noMs.contains("\"ms\""), "every ms list removed");
        Files.writeString(m.resolve("mascot.json"), noMs.replaceFirst("\"loop\"", "\"ms\": 5, \"loop\""));
        Assets.Mascot a = mascot(config);
        assertNotNull(a, "no ms lists: still a mascot");
        for (Assets.Anim anim : a.anims().values()) for (int ms : anim.ms()) assertEquals(100, ms);
        assertEquals(Assets.get().mascot.anims().keySet(), a.anims().keySet());
    }

    @Test
    void brokenPackMascotsShowNone() throws Exception {
        Path m = TestMascot.write(config, "");
        String json = Files.readString(m.resolve("mascot.json"));
        assertNotNull(mascot(config));

        Files.writeString(m.resolve("mascot.json"), "{ not json");
        assertNull(mascot(config), "unreadable json");
        Files.writeString(m.resolve("mascot.json"), "{\"frame_w\": 44}");
        assertNull(mascot(config), "no frames");
        Files.writeString(m.resolve("mascot.json"), json.replace("\"frame_w\": 44", "\"frame_w\": 400"));
        assertNull(mascot(config), "frames outside the sheet");
        Files.writeString(m.resolve("mascot.json"), json.replace("\"idle_2\"\n      ]", "\"nope\"\n      ]"));
        assertNull(mascot(config), "an animation names an unknown frame");
        Files.writeString(m.resolve("mascot.json"), json.replaceFirst("\\{", "{\"sheet\": \"other.png\","));
        assertNull(mascot(config), "missing sheet");
        Files.writeString(m.resolve("mascot.json"), json.replaceFirst("\\{", "{\"sheet\": \"../branding/x.png\","));
        assertNull(mascot(config), "a sheet outside mascot/");
        Files.writeString(m.resolve("mascot.json"), json);
        Files.writeString(m.resolve("mascot.png"), "not a png");
        assertNull(mascot(config), "not a PNG");
        Files.delete(m.resolve("mascot.json"));
        assertNull(mascot(config), "no mascot.json");

        GuideView v = view(GuideView.Mode.BOOT); // still no mascot.json: a working guide without her
        assertEquals(List.of(), run(v, backend(), 3));
        assertNull(v.mascot);
    }

    @Test
    void anUnplayableVoiceFileIsDropped() throws Exception {
        Path m = TestMascot.write(config, "");
        Files.writeString(m.resolve("voice_greeting.wav"), "not a wav");
        TestMascot.wav(m.resolve("voice_ready.wav"), 0.5);
        Assets.Mascot a = mascot(config);
        assertNotNull(a);
        assertNull(a.voices().get(VoiceLines.Line.GREETING));
        assertNotNull(a.voices().get(VoiceLines.Line.READY));
    }
}
