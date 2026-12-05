package navrelis.wayfarerswelcome.ui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Random;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

/**
 * Deterministic renders of the default guide (the Wayfarer) for byte comparisons across code changes: one tip, a seeded
 * random (blinks), a stepped clock (intro), the boot strip, Tips with the bubble, settings and the in-game view. Uses only
 * long-standing view API, so the same file runs on older commits. Opt-in; the variable names the output folder:
 * <pre>$env:WAYFARERSWELCOME_IDENTITY_RENDERS = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*WayfarerIdentityRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_IDENTITY_RENDERS", matches = ".+")
class WayfarerIdentityRenders {
    private static final int[][] SIZES = {{1920, 1080, 100}, {2560, 1440, 125}, {1280, 720, 100}, {854, 480, 100}, {240, 320, 100}};

    @TempDir
    Path dir;
    private int views;
    private final double[] now = {0};

    private GuideView view(GuideView.Mode mode, int scale, boolean returning) throws Exception {
        Path config = dir.resolve("config" + views++);
        Defaults.copyIfMissing(config, Defaults.ROOT);
        Files.writeString(config.resolve("tips.md"), "- Press `L` to open the journal. Your first quest is *Find Me*.\n");
        PlayerState state = new PlayerState();
        state.voiceLines = false;
        state.firstLaunchSeen = returning;
        GuiScale.setContentScale(scale / 100f);
        state.save(config.resolve("player_state.json"));
        GuideView.lastSlug = null;
        GuideView v = new GuideView(mode, Content.load(config));
        var random = GuideView.class.getDeclaredField("random");
        random.setAccessible(true);
        random.set(v, new Random(7));
        v.clock = () -> now[0];
        return v;
    }

    private void shot(Path out, GuideView v, ImageBackend b, String name) throws Exception {
        b.raster = false;
        for (int i = 0; i < 40; i++) {
            now[0] += 0.1;
            v.render(b, -1, -1, 0.1f);
        }
        b.raster = true;
        v.render(b, -1, -1, 0);
        ImageIO.write(b.image, "png", out.resolve(name + ".png").toFile());
    }

    @Test
    void render() throws Exception {
        var history = BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_IDENTITY_RENDERS"));
        Files.createDirectories(out);
        Intro.resetRun();
        VoiceLines.resetRun();
        try {
            for (int[] s : SIZES) {
                String tag = s[0] + "x" + s[1] + "_s" + s[2];
                ImageBackend b = new ImageBackend(s[0], s[1], 0);
                GuideView v = view(GuideView.Mode.BOOT, s[2], false).withIntro();
                v.setProgress(new LoadProgress(LoadProgress.Stage.EARLY, 0.4f, "Starting mods..."));
                shot(out, v, b, "boot_40_welcome_" + tag);
                v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
                shot(out, v, b, "boot_loaded_" + tag);

                v = view(GuideView.Mode.BOOT, s[2], true);
                v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.5f, "Loading resources"));
                shot(out, v, b, "boot_tips_" + tag);
                GuideView.Rect gear = v.wiki.header.gear;
                v.mouseClicked(gear.x() + gear.w() / 2.0, gear.y() + gear.h() / 2.0, 0);
                shot(out, v, b, "boot_settings_" + tag);

                v = view(GuideView.Mode.INGAME, s[2], true);
                v.wiki.open(GuidePages.PREFIX + "welcome", null);
                shot(out, v, b, "ingame_welcome_" + tag);
                v.wiki.open("waystones", null);
                shot(out, v, b, "ingame_wiki_" + tag);
                v.wiki.open(WikiPanel.HOME, null);
                shot(out, v, b, "ingame_home_" + tag);
                gear = v.wiki.header.gear;
                v.mouseClicked(gear.x() + gear.w() / 2.0, gear.y() + gear.h() / 2.0, 0);
                shot(out, v, b, "ingame_settings_" + tag);
            }
        } finally {
            GuiScale.setZoom(GuiScale.AUTO);
            GuiScale.setContentScale(0);
        }
    }
}
