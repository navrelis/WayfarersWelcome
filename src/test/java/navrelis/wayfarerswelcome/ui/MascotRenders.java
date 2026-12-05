package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.audio.Sfx;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

/**
 * Offline renders of the guide without a mascot ("none") and with a pack's own (a recoloured test Wayfarer with a voice
 * line): the launch intro mid-way, the boot strip at 40 % and loaded, settings, in game (Welcome, a wiki page scrolled to
 * its footer, settings) at 1280x720 and 854x480. Opt-in; the variable names the output folder (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_MASCOT_RENDERS = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*MascotRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_MASCOT_RENDERS", matches = ".+")
class MascotRenders {
    private static final int[][] SIZES = {{1280, 720}, {854, 480}};

    @TempDir
    Path dir;
    private int views;
    private final double[] now = {0};
    private final List<String> problems = new ArrayList<>();

    /** A view over its own config folder, set up by mode: "none" or "custom". */
    private GuideView view(String mascot, GuideView.Mode mode, boolean returning) throws Exception {
        Path config = dir.resolve("config" + views++);
        Defaults.copyIfMissing(config, Defaults.ROOT);
        if (mascot.equals("none")) {
            TestMascot.mode(config, "none");
        } else {
            Path m = TestMascot.write(config, "\"voice_lines\": {\"greeting\": \"Welcome, friend. Have a look around while the world loads.\"},");
            TestMascot.wav(m.resolve("voice_greeting.wav"), 6);
        }
        PlayerState state = new PlayerState();
        state.voiceLines = true;
        state.firstLaunchSeen = returning;
        state.save(config.resolve("player_state.json"));
        Branding.reload(config);
        GuideView.lastSlug = null;
        GuideView v = new GuideView(mode, Content.load(config)).withIntro();
        v.clock = () -> now[0];
        return v;
    }

    private void frames(GuideView v, ImageBackend b, double seconds) {
        b.raster = false;
        for (double end = now[0] + seconds; now[0] < end - 1e-9; ) {
            now[0] += 0.05;
            v.render(b, -1, -1, 0.05f);
        }
        b.raster = true;
    }

    private void shot(Path out, GuideView v, ImageBackend b, String name) throws Exception {
        v.render(b, -1, -1, 0);
        ImageIO.write(b.image, "png", out.resolve(name + ".png").toFile());
        for (String p : b.problems) problems.add(name + ": " + p);
        b.problems.clear();
    }

    private void click(GuideView v, GuideView.Rect r) {
        v.mouseClicked(r.x() + r.w() / 2.0, r.y() + r.h() / 2.0, 0);
    }

    @Test
    void render() throws Exception {
        var history = BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_MASCOT_RENDERS"));
        Files.createDirectories(out);
        Sfx.setPlayerVolume(0f, true);
        try {
            for (String mascot : List.of("none", "custom")) {
                for (int[] s : SIZES) {
                    String tag = mascot + "_" + s[0] + "x" + s[1];
                    ImageBackend b = new ImageBackend(s[0], s[1], 0);
                    GuiScale.setContentScale(1);
                    Intro.resetRun();
                    VoiceLines.resetRun();
                    GuideView v = view(mascot, GuideView.Mode.BOOT, false);
                    v.setProgress(new LoadProgress(LoadProgress.Stage.EARLY, Math.min(1, 0.4f / BootTiming.earlyWeight()), "Starting mods..."));
                    frames(v, b, 0.8);
                    shot(out, v, b, tag + "_intro_0.8");
                    frames(v, b, 1.0);
                    shot(out, v, b, tag + "_intro_1.8");
                    frames(v, b, 1.0);
                    shot(out, v, b, tag + "_boot_40");
                    v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
                    frames(v, b, 6);
                    shot(out, v, b, tag + "_boot_loaded");
                    click(v, v.wiki.header.gear);
                    frames(v, b, 0.5);
                    shot(out, v, b, tag + "_boot_settings");

                    v = view(mascot, GuideView.Mode.INGAME, true);
                    v.wiki.open(GuidePages.PREFIX + "welcome", null);
                    frames(v, b, 3);
                    shot(out, v, b, tag + "_ingame_welcome");
                    v.wiki.open("waystones", null);
                    frames(v, b, 0.5);
                    for (int i = 0; i < 400; i++) v.mouseScrolled(s[0] / 2.0, s[1] / 2.0, -1);
                    frames(v, b, 2);
                    shot(out, v, b, tag + "_ingame_footer");
                    click(v, v.wiki.header.gear);
                    frames(v, b, 0.5);
                    shot(out, v, b, tag + "_ingame_settings");
                }
            }
        } finally {
            Branding.reload();
            Sfx.setPlayerVolume(1f, false);
            GuiScale.setZoom(GuiScale.AUTO);
            GuiScale.setContentScale(0);
        }
        assertEquals(List.of(), problems);
    }
}
