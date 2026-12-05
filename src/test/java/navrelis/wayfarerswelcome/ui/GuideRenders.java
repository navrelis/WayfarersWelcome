package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

/**
 * Offline renders of the whole guide (site look, default pages): the boot strip at 40 % and loaded (Continue, the
 * auto-continue switch off and on), Welcome, Tips with the bubble, a page with a wiki link (also with the "Link copied" notice), the settings card, and the
 * in-game view, at five window sizes (the last one is narrow). Opt-in; the variable names the output folder (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_GUIDE_RENDERS = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*GuideRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_GUIDE_RENDERS", matches = ".+")
class GuideRenders {
    private static final int[][] SIZES = {{1920, 1080, 100}, {2560, 1440, 125}, {1600, 900, 100}, {1280, 720, 100}, {240, 320, 100}};

    @TempDir
    Path dir;
    private int views;

    /** A view over its own config folder; returning: a later boot (the Tips page opens first). */
    private GuideView view(GuideView.Mode mode, int scale, boolean returning, boolean auto) {
        Path config = dir.resolve("config" + views++);
        Defaults.copyIfMissing(config, Defaults.ROOT);
        PlayerState state = new PlayerState();
        state.voiceLines = false; // the bubble shows the page's own text
        state.firstLaunchSeen = returning;
        state.autoContinue = auto;
        GuiScale.setContentScale(scale / 100f); // the Windows display scale in percent (the host reports it)
        state.save(config.resolve("player_state.json"));
        GuideView.lastSlug = null;
        return new GuideView(mode, Content.load(config));
    }

    /** Frames with the mouse outside every control: the intro is over, the bubble typed, the bar caught up. */
    private static void settle(GuideView v, ImageBackend b) {
        b.raster = false;
        for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f);
        b.raster = true;
    }

    private static void shot(Path out, GuideView v, ImageBackend b, String name, List<String> problems) throws Exception {
        settle(v, b);
        v.render(b, -1, -1, 0);
        ImageIO.write(b.image, "png", out.resolve(name + ".png").toFile());
        for (String p : b.problems) problems.add(name + ": " + p);
        b.problems.clear();
    }

    @Test
    void render() throws Exception {
        var history = BootTiming.class.getDeclaredField("history"); // no boot history file
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_GUIDE_RENDERS"));
        Files.createDirectories(out);
        List<String> problems = new ArrayList<>();
        try {
            for (int[] s : SIZES) {
                String tag = s[0] + "x" + s[1] + "_s" + s[2];

                GuideView v = view(GuideView.Mode.BOOT, s[2], false, false);
                ImageBackend b = new ImageBackend(s[0], s[1], 0);
                assertTrue(b.guiScale() <= s[2] / 100f + 1e-6f, "a window narrower than 360 CSS px shrinks the scale");
                v.setProgress(new LoadProgress(LoadProgress.Stage.EARLY, Math.min(1, 0.4f / BootTiming.earlyWeight()), "Starting mods..."));
                shot(out, v, b, "boot_40_welcome_" + tag, problems);
                v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
                shot(out, v, b, "boot_loaded_" + tag, problems);

                v = view(GuideView.Mode.BOOT, s[2], false, true);
                v.setProgress(new LoadProgress(LoadProgress.Stage.DONE, 1, ""));
                shot(out, v, b, "boot_loaded_auto_" + tag, problems);

                v = view(GuideView.Mode.BOOT, s[2], true, false);
                v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.5f, "Loading resources"));
                shot(out, v, b, "boot_tips_" + tag, problems);

                v.wiki.open(GuidePages.PREFIX + "links", null);
                shot(out, v, b, "boot_links_" + tag, problems);
                v.clock = () -> 1000; // the intro is over; the notice is 0.5 s old in the shot
                v.copyLink("https://nytheria.pages.dev");
                v.clock = () -> 1000.5;
                shot(out, v, b, "boot_link_copied_" + tag, problems);

                v = view(GuideView.Mode.INGAME, s[2], true, false);
                v.wiki.open(GuidePages.PREFIX + "welcome", null);
                shot(out, v, b, "ingame_welcome_" + tag, problems);
                v.wiki.open("waystones", null);
                shot(out, v, b, "ingame_wiki_" + tag, problems);
                v.wiki.open("mods/waystones", null);
                shot(out, v, b, "ingame_mod_" + tag, problems);
                v.wiki.open("waystones", null);
                GuideView.Rect search = v.wiki.header.search;
                v.mouseClicked(search.x() + search.w() / 2.0, search.y() + search.h() / 2.0, 0);
                shot(out, v, b, "ingame_search_focus_" + tag, problems);
                GuideView.Rect gear = v.wiki.header.gear;
                v.mouseClicked(gear.x() + gear.w() / 2.0, gear.y() + gear.h() / 2.0, 0);
                shot(out, v, b, "ingame_settings_" + tag, problems);

                v = view(GuideView.Mode.BOOT, s[2], true, false);
                v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.5f, "Loading resources"));
                settle(v, b);
                gear = v.wiki.header.gear;
                v.mouseClicked(gear.x() + gear.w() / 2.0, gear.y() + gear.h() / 2.0, 0);
                shot(out, v, b, "boot_settings_" + tag, problems);
            }
        } finally {
            GuiScale.setZoom(GuiScale.AUTO);
            GuiScale.setContentScale(0);
        }
        assertEquals(List.of(), problems);
    }
}
