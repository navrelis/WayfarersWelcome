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
 * Offline renders of the in-game guide's wiki screen (real bundle): the home page, a page with screenshots, a mod page and
 * a search, at 1280x720 GUI scale 2 and 3 and 854x480 scale 2. Opt-in; the variable names the output folder (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_WIKI_SCREEN = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*WikiScreenRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_WIKI_SCREEN", matches = ".+")
class WikiScreenRenders {
    private static final int[][] SIZES = {{1280, 720, 2}, {1280, 720, 3}, {854, 480, 2}};

    @TempDir
    Path dir;

    private GuideView view(int scale) {
        Defaults.copyIfMissing(dir, Defaults.ROOT);
        PlayerState state = new PlayerState();
        state.lastPage = "links";
        state.voiceLines = false;
        state.guideScale = scale; // the view applies the player's scale when it is made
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
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_WIKI_SCREEN"));
        Files.createDirectories(out);
        List<String> problems = new ArrayList<>();
        try {
            for (int[] s : SIZES) {
                String tag = s[0] + "_s" + s[2];
                GuideView v = view(s[2]);
                ImageBackend b = new ImageBackend(s[0], s[1], 0);
                assertEquals(s[2], b.guiScale());
                frames(v, b, 40);
                v.openWiki(null);
                frames(v, b, 40);
                shot(out, b, v, "wiki_home_" + tag + ".png", problems);

                v.openWiki(new WikiLinks.Target("waystones", ""));
                frames(v, b, 40);
                shot(out, b, v, "wiki_waystones_" + tag + ".png", problems);

                v.openWiki(new WikiLinks.Target("dimension-overworld", ""));
                frames(v, b, 40);
                shot(out, b, v, "wiki_page_images_" + tag + ".png", problems);

                v.openWiki(new WikiLinks.Target("mods/waystones", ""));
                frames(v, b, 40);
                shot(out, b, v, "wiki_mod_" + tag + ".png", problems);

                v.mouseClicked(v.tabs.x() + v.tabs.w() / 2.0, v.tabs.y() + WikiPanel.BUTTON_H + WikiPanel.GAP + WikiPanel.BUTTON_H / 2.0, 0);
                for (char c : "way".toCharArray()) v.charTyped(c);
                for (int i = 0; i < 100 && v.wiki.searching(); i++) {
                    frames(v, b, 1);
                    Thread.sleep(50);
                }
                assertFalse(v.wiki.searching(), "the search index was not built in 5 s");
                frames(v, b, 40);
                shot(out, b, v, "wiki_search_" + tag + ".png", problems);
            }
        } finally {
            GuiScale.setPreferred(0);
        }
        assertEquals(List.of(), problems);
    }
}
