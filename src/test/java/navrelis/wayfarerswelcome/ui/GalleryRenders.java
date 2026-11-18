package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

/**
 * The CurseForge gallery images: 1920x1080, content scale 1, the real default pages and assets, drawn offline with the image
 * backend into docs/curseforge/gallery/ (01_boot, 02_guide, 03_settings). Opt-in, so a normal build never writes into docs/.
 * Gradle's test JVM does not receive -D properties from the command line, so the switch is an environment variable. To
 * regenerate (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_GALLERY = "true"; .\gradlew.bat cleanTest test --tests "*GalleryRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_GALLERY", matches = "true")
class GalleryRenders {
    private static final int FB_W = 1920, FB_H = 1080;
    private static final float SCALE = 1;
    private static final Path OUT = Path.of("docs", "curseforge", "gallery");
    /** The in-game shots open on the Links page: a heading, a list and links. */
    private static final String INGAME_PAGE = "guide/performance";

    @TempDir
    Path dir;
    private int views;

    @BeforeAll
    static void noBootHistory() throws Exception {
        var history = BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
        Files.createDirectories(OUT);
    }

    private GuideView view(GuideView.Mode mode) {
        Path config = dir.resolve("config" + views++);
        Defaults.copyIfMissing(config, Defaults.ROOT);
        PlayerState state = new PlayerState();
        GuideView.lastSlug = mode == GuideView.Mode.INGAME ? INGAME_PAGE : null; // the in-game guide opens on the last page of the run
        if (mode == GuideView.Mode.BOOT) state.voiceLines = false; // the boot bubble shows the page's own text, not the spoken greeting
        state.save(config.resolve("player_state.json"));
        return new GuideView(mode, Content.load(config));
    }

    /** Frames with the mouse outside every control: the intro is over, the bubble typed, the bar caught up. */
    private static void settle(GuideView v, ImageBackend b) {
        b.raster = false;
        for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f);
        b.raster = true;
    }

    private static void save(ImageBackend b, String name) throws Exception {
        assertEquals(List.of(), b.problems);
        BufferedImage rgb = new BufferedImage(FB_W, FB_H, BufferedImage.TYPE_INT_RGB);
        rgb.getGraphics().drawImage(b.image, 0, 0, null);
        ImageIO.write(rgb, "png", OUT.resolve(name).toFile());
    }

    private static ImageBackend backend() {
        GuiScale.setContentScale(SCALE);
        ImageBackend b = new ImageBackend(FB_W, FB_H, 0);
        assertEquals(SCALE, b.guiScale());
        return b;
    }

    @Test
    void boot() throws Exception {
        GuideView v = view(GuideView.Mode.BOOT);
        float early = BootTiming.earlyWeight(); // the bar is stage 1 plus stage 2: 62 % overall (a hair above, so truncating gives 62)
        v.setProgress(new LoadProgress(LoadProgress.Stage.RESOURCES, (0.622f - early) / (1 - early), "Loading resources"));
        ImageBackend b = backend();
        settle(v, b);
        v.render(b, -1, -1, 0);
        save(b, "01_boot.png");
    }

    @Test
    void guide() throws Exception {
        GuideView v = view(GuideView.Mode.INGAME);
        ImageBackend b = backend();
        settle(v, b);
        v.render(b, -1, -1, 0);
        save(b, "02_guide.png");
    }

    @Test
    void settings() throws Exception {
        GuideView v = view(GuideView.Mode.INGAME);
        ImageBackend b = backend();
        settle(v, b);
        GuideView.Rect gear = v.wiki.header.gear;
        v.mouseClicked(gear.x() + gear.w() / 2.0, gear.y() + gear.h() / 2.0, 0);
        settle(v, b);
        v.render(b, -1, -1, 0);
        save(b, "03_settings.png");
    }
}
