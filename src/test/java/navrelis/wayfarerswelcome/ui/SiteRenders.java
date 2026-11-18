package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

/**
 * Offline renders of the full-window wiki (website look, real bundle): home, Waystones at the top and halfway, the
 * Waystones and Sodium mod pages (top, and Sodium's end), a section menu open, a search open, and the boot guide's wiki while loading, at five window sizes (the last one is narrow: the search is an icon that opens a field).
 * Opt-in; the variable names the output folder (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_SITE_RENDERS = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*SiteRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_SITE_RENDERS", matches = ".+")
class SiteRenders {
    private static final int[][] SIZES = {{1920, 1080, 100}, {2560, 1440, 125}, {1280, 720, 100}, {854, 480, 100}, {240, 320, 100}};

    @TempDir
    Path dir;

    private GuideView view(GuideView.Mode mode, int scale) {
        Defaults.copyIfMissing(dir, Defaults.ROOT);
        PlayerState state = new PlayerState();
        state.voiceLines = false;
        state.firstLaunchSeen = true;
        GuiScale.setContentScale(scale / 100f); // the Windows display scale in percent (the host reports it)
        state.save(dir.resolve("player_state.json"));
        return new GuideView(mode, Content.load(dir));
    }

    private static void frames(GuideView v, ImageBackend b, int n) {
        boolean raster = b.raster;
        b.raster = false;
        for (int i = 0; i < n; i++) v.render(b, -1, -1, 0.1f);
        b.raster = raster;
    }

    private static void shot(Path out, ImageBackend b, GuideView v, String name, List<String> problems) throws Exception {
        v.render(b, -1, -1, 0);
        ImageIO.write(b.image, "png", out.resolve(name).toFile());
        for (String p : b.problems) problems.add(name + ": " + p);
        b.problems.clear();
    }

    @Test
    void render() throws Exception {
        var history = navrelis.wayfarerswelcome.boot.BootTiming.class.getDeclaredField("history"); // no boot history file
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_SITE_RENDERS"));
        Files.createDirectories(out);
        List<String> problems = new ArrayList<>();
        try {
            for (int[] s : SIZES) {
                String tag = s[0] + "x" + s[1] + "_s" + s[2];
                GuideView v = view(GuideView.Mode.INGAME, s[2]);
                ImageBackend b = new ImageBackend(s[0], s[1], 0);
                assertTrue(b.guiScale() <= s[2] / 100f + 1e-6f, "a window narrower than 360 CSS px shrinks the scale");
                frames(v, b, 40);
                v.wiki.open(WikiPanel.HOME, null);
                frames(v, b, 40);
                shot(out, b, v, "home_" + tag + ".png", problems);

                v.wiki.open("waystones", null);
                frames(v, b, 40);
                shot(out, b, v, "waystones_top_" + tag + ".png", problems);
                v.wiki.scroll = v.wiki.maxScroll() / 2;
                frames(v, b, 40);
                shot(out, b, v, "waystones_half_" + tag + ".png", problems);

                v.wiki.open("mods/waystones", null);
                frames(v, b, 40);
                shot(out, b, v, "mod_waystones_" + tag + ".png", problems);

                v.wiki.open("mods/sodium", null);
                frames(v, b, 40);
                shot(out, b, v, "mod_sodium_" + tag + ".png", problems);
                v.wiki.scroll = v.wiki.maxScroll();
                frames(v, b, 40);
                shot(out, b, v, "mod_sodium_end_" + tag + ".png", problems);

                v.wiki.open("waystones", null);
                frames(v, b, 40);
                v.wiki.openMenu = v.wiki.header.level == 0 ? v.wiki.header.sections.indexOf("Guides") : -1;
                frames(v, b, 40);
                shot(out, b, v, "menu_open_" + tag + ".png", problems);
                v.wiki.openMenu = v.wiki.header.level == 0 ? v.wiki.header.sections.indexOf("Mods") : -1;
                frames(v, b, 40);
                shot(out, b, v, "menu_open_mods_" + tag + ".png", problems);
                v.wiki.openMenu = Integer.MIN_VALUE;

                v.wiki.field.setFocused(true);
                v.wiki.paste("way");
                for (int i = 0; i < 100 && v.wiki.searching(); i++) {
                    frames(v, b, 1);
                    Thread.sleep(50);
                }
                assertFalse(v.wiki.searching(), "the search index was not built in 5 s");
                frames(v, b, 40);
                shot(out, b, v, "search_way_" + tag + ".png", problems);

                GuideView boot = view(GuideView.Mode.BOOT, s[2]);
                ImageBackend bb = new ImageBackend(s[0], s[1], 0);
                boot.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.45f, ""));
                frames(boot, bb, 2);
                boot.wiki.open("waystones", null);
                frames(boot, bb, 40);
                shot(out, bb, boot, "boot_loading_" + tag + ".png", problems);
            }
        } finally {
            GuiScale.setZoom(GuiScale.AUTO);
            GuiScale.setContentScale(0);
        }
        assertEquals(List.of(), problems);
    }
}
