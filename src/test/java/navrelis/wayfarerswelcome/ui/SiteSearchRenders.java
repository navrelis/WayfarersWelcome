package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
 * Offline renders of the search modal over the Waystones page (real bundle) at 1920x1080 and 854x480, content scale 1: the query
 * "way", a query with one hit, one without, and the empty query. Opt-in; the variable names the output folder (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_SEARCH_RENDERS = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*SiteSearchRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_SEARCH_RENDERS", matches = ".+")
class SiteSearchRenders {
    private static final int[][] SIZES = {{1920, 1080}, {854, 480}};
    private static final String[][] QUERIES = {{"way", "way"}, {"waystones", "waystones"}, {"nothing", "zzzqq"}, {"empty", ""}};

    @TempDir
    Path dir;

    private static void frames(GuideView v, ImageBackend b, int n) {
        boolean raster = b.raster;
        b.raster = false;
        for (int i = 0; i < n; i++) v.render(b, -1, -1, 0.1f);
        b.raster = raster;
    }

    @Test
    void render() throws Exception {
        var history = navrelis.wayfarerswelcome.boot.BootTiming.class.getDeclaredField("history"); // no boot history file
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_SEARCH_RENDERS"));
        Files.createDirectories(out);
        List<String> problems = new ArrayList<>();
        try {
            for (int[] s : SIZES) {
                Defaults.copyIfMissing(dir, Defaults.ROOT);
                PlayerState state = new PlayerState();
                state.voiceLines = false;
                state.firstLaunchSeen = true;
                GuiScale.setContentScale(1);
                state.save(dir.resolve("player_state.json"));
                GuideView v = new GuideView(GuideView.Mode.INGAME, Content.load(dir));
                ImageBackend b = new ImageBackend(s[0], s[1], 0);
                frames(v, b, 40);
                v.wiki.open("waystones", null);
                frames(v, b, 40);
                for (String[] q : QUERIES) {
                    v.wiki.field.setText("");
                    v.wiki.field.setFocused(true);
                    v.wiki.paste(q[1]);
                    for (int i = 0; i < 100 && v.wiki.searching(); i++) {
                        frames(v, b, 1);
                        Thread.sleep(50);
                    }
                    assertFalse(v.wiki.searching(), "the search index was not built in 5 s");
                    frames(v, b, 40);
                    v.render(b, -1, -1, 0);
                    ImageIO.write(b.image, "png", out.resolve("search_" + q[0] + "_" + s[0] + "x" + s[1] + ".png").toFile());
                    for (String p : b.problems) problems.add(q[0] + " " + s[0] + ": " + p);
                    b.problems.clear();
                }
            }
        } finally {
            GuiScale.setZoom(GuiScale.AUTO);
            GuiScale.setContentScale(0);
        }
        assertEquals(List.of(), problems);
    }
}
