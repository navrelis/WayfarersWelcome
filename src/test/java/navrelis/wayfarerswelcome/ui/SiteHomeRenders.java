package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
 * Offline renders of the website's home page (hero, numbers, trail, trailer, footer) at several scroll positions, and the
 * bottom of an article page and of a mod page (next-page cards, footer), at 1920x1080 scale 1.0, 2560x1440 scale 1.25 and
 * 854x480. Opt-in; the variable names the output folder (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_HOME_RENDERS = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*SiteHomeRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_HOME_RENDERS", matches = ".+")
class SiteHomeRenders {
    private static final int[][] SIZES = {{1920, 1080, 100}, {2560, 1440, 125}, {854, 480, 100}};

    @TempDir
    Path dir;

    private GuideView view(int scale) {
        Defaults.copyIfMissing(dir, Defaults.ROOT);
        PlayerState state = new PlayerState();
        state.voiceLines = false;
        state.firstLaunchSeen = true;
        GuiScale.setContentScale(scale / 100f);
        state.save(dir.resolve("player_state.json"));
        return new GuideView(GuideView.Mode.INGAME, Content.load(dir));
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
        var history = navrelis.wayfarerswelcome.boot.BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_HOME_RENDERS"));
        Files.createDirectories(out);
        List<String> problems = new ArrayList<>();
        try {
            for (int[] s : SIZES) {
                String tag = s[0] + "x" + s[1] + "_s" + s[2];
                GuideView v = view(s[2]);
                ImageBackend b = new ImageBackend(s[0], s[1], 0);
                frames(v, b, 40);
                v.wiki.open(WikiPanel.HOME, null);
                frames(v, b, 40);
                int max = v.wiki.maxScroll(), step = Math.max(1, b.guiHeight() - 64);
                for (int i = 0, y = 0; y < max + step; i++, y += step) {
                    v.wiki.scroll = Math.min(y, max);
                    frames(v, b, 3);
                    shot(out, b, v, "home_" + tag + "_" + String.format("%02d", i) + ".png", problems);
                    if (y >= max) break;
                }
                for (String slug : new String[] {"multiplayer", "mods/waystones"}) {
                    v.wiki.open(slug, null);
                    frames(v, b, 40);
                    v.wiki.scroll = v.wiki.maxScroll();
                    frames(v, b, 3);
                    shot(out, b, v, slug.replace('/', '_') + "_end_" + tag + ".png", problems);
                }
            }
        } finally {
            GuiScale.setZoom(GuiScale.AUTO);
            GuiScale.setContentScale(0);
        }
        assertEquals(List.of(), problems);
    }
}
