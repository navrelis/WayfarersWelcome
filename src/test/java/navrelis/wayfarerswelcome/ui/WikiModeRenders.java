package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

/**
 * Offline renders of the full-window guide for a pack without a wiki ("wiki": "none": only the guide pages) and a pack with its
 * own wiki ("custom": the wiki-custom test bundle in config/wiki/), at 1280x720 and 854x480: a page, the Guide menu open, a search.
 * Opt-in; the variable names the output folder (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_WIKI_MODE_RENDERS = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*WikiModeRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_WIKI_MODE_RENDERS", matches = ".+")
class WikiModeRenders {
    private static final int[][] SIZES = {{1280, 720}, {854, 480}};

    @TempDir
    Path dir;

    @AfterEach
    void defaults() {
        Branding.reload();
        GuiScale.setZoom(GuiScale.AUTO);
        GuiScale.setContentScale(0);
    }

    @Test
    void render() throws Exception {
        var history = navrelis.wayfarerswelcome.boot.BootTiming.class.getDeclaredField("history"); // no boot history file
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_WIKI_MODE_RENDERS"));
        Files.createDirectories(out);
        List<String> problems = new ArrayList<>();

        Path none = WikiModesTest.none(dir.resolve("none"));
        for (int[] s : SIZES) {
            String tag = s[0] + "x" + s[1];
            GuideView v = view(none);
            ImageBackend b = new ImageBackend(s[0], s[1], 0);
            frames(v, b, 40);
            v.wiki.open("guide/welcome", null);
            frames(v, b, 40);
            shot(out, b, v, "none_welcome_" + tag + ".png", problems);
            v.wiki.scroll = v.wiki.maxScroll();
            frames(v, b, 40);
            shot(out, b, v, "none_welcome_end_" + tag + ".png", problems);
            v.wiki.scroll = 0;
            v.wiki.openMenu = v.wiki.header.level == 0 ? 0 : -1;
            frames(v, b, 40);
            shot(out, b, v, "none_menu_open_" + tag + ".png", problems);
            v.wiki.openMenu = Integer.MIN_VALUE;
            search(v, b, "memory");
            shot(out, b, v, "none_search_memory_" + tag + ".png", problems);
        }

        Path custom = WikiModesTest.custom(dir.resolve("custom"));
        for (int[] s : SIZES) {
            String tag = s[0] + "x" + s[1];
            GuideView v = view(custom);
            ImageBackend b = new ImageBackend(s[0], s[1], 0);
            frames(v, b, 40);
            v.wiki.open("welcome", null);
            frames(v, b, 40);
            shot(out, b, v, "custom_welcome_" + tag + ".png", problems);
            v.wiki.scroll = v.wiki.maxScroll() / 2;
            frames(v, b, 40);
            shot(out, b, v, "custom_welcome_half_" + tag + ".png", problems);
            v.wiki.scroll = v.wiki.maxScroll();
            frames(v, b, 40);
            shot(out, b, v, "custom_welcome_end_" + tag + ".png", problems);
            v.wiki.open("crafting", null);
            frames(v, b, 40);
            shot(out, b, v, "custom_crafting_" + tag + ".png", problems);
            v.wiki.openMenu = v.wiki.header.level == 0 ? v.wiki.header.sections.indexOf("Handbook") : -1;
            frames(v, b, 40);
            shot(out, b, v, "custom_menu_open_" + tag + ".png", problems);
            v.wiki.openMenu = Integer.MIN_VALUE;
            search(v, b, "bench");
            shot(out, b, v, "custom_search_bench_" + tag + ".png", problems);
        }
        assertEquals(List.of(), problems);
    }

    private static GuideView view(Path config) {
        PlayerState state = new PlayerState();
        state.voiceLines = false;
        state.firstLaunchSeen = true;
        state.save(config.resolve("player_state.json"));
        GuiScale.setContentScale(1f);
        return new GuideView(GuideView.Mode.INGAME, Content.load(config));
    }

    private static void search(GuideView v, ImageBackend b, String query) throws Exception {
        v.wiki.field.setFocused(true);
        v.wiki.paste(query);
        for (int i = 0; i < 100 && v.wiki.searching(); i++) {
            frames(v, b, 1);
            Thread.sleep(50);
        }
        assertFalse(v.wiki.searching(), "the search index was not built in 5 s");
        frames(v, b, 40);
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
}
