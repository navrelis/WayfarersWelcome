package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

/** Offline renders of the pack choice page (opt-in, the variable names the output folder, as for {@link SiteRenders}). */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_SITE_RENDERS", matches = ".+")
class PackSiteRenders {
    private static final int[][] SIZES = {{854, 480}, {1280, 720}, {1920, 1080}, {240, 320}, {2560, 1440}};

    @TempDir
    Path dir;

    @Test
    void render() throws Exception {
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_SITE_RENDERS"));
        Files.createDirectories(out);
        List<String> problems = new ArrayList<>();
        try {
            for (int options : new int[] {2, 4}) {
                PackFixture f = new PackFixture(dir.resolve("g" + options), options, "file/B.zip");
                for (int[] s : SIZES) {
                    String tag = options + "_" + s[0] + "x" + s[1] + ".png";
                    GuideView boot = f.view(GuideView.Mode.BOOT, true);
                    boot.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, 0.45f, ""));
                    shot(boot, s, out.resolve("pack_boot_" + tag), problems);
                    GuideView game = f.view(GuideView.Mode.INGAME, true);
                    game.wiki.open(PackPage.SLUG, null);
                    shot(game, s, out.resolve("pack_game_" + tag), problems);
                    if (s[0] == 240) {
                        game.mouseScrolled(100, 200, -5);
                        shot(game, s, out.resolve("pack_game_scrolled_" + tag), problems);
                    }
                }
            }
        } finally {
            PackFixture.reset();
        }
        assertEquals(List.of(), problems);
    }

    private static void shot(GuideView v, int[] size, Path file, List<String> problems) throws Exception {
        ImageBackend b = new ImageBackend(size[0], size[1], 0);
        b.raster = false;
        for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f);
        b.raster = true;
        v.render(b, -1, -1, 0);
        ImageIO.write(b.image, "png", file.toFile());
        for (String p : b.problems) problems.add(file.getFileName() + ": " + p);
    }
}
