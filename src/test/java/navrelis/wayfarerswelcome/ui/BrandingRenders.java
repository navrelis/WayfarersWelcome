package navrelis.wayfarerswelcome.ui;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

/**
 * Offline renders of the wiki header bar: the default (Nytheria) brand. Opt-in; the variable names the output folder (PowerShell):
 * <pre>$env:WAYFARERSWELCOME_BRANDING_RENDERS = "C:\some\folder"; .\gradlew.bat cleanTest test --tests "*BrandingRenders" --console=plain</pre>
 */
@EnabledIfEnvironmentVariable(named = "WAYFARERSWELCOME_BRANDING_RENDERS", matches = ".+")
class BrandingRenders {
    private static final int[][] SIZES = {{1920, 1080, 100}, {2560, 1440, 125}, {1280, 720, 100}, {854, 480, 100}, {240, 320, 100}};

    @TempDir
    Path dir;

    @Test
    void render() throws Exception {
        var history = navrelis.wayfarerswelcome.boot.BootTiming.class.getDeclaredField("history"); // no boot history file
        history.setAccessible(true);
        history.set(null, new ArrayList<long[]>());
        Path out = Path.of(System.getenv("WAYFARERSWELCOME_BRANDING_RENDERS"));
        Files.createDirectories(out);
        Defaults.copyIfMissing(dir, Defaults.ROOT);
        shots(out, "default");
    }

    /** The header of the wiki home at every size, cropped to the bar. */
    private void shots(Path out, String name) throws Exception {
        for (int[] s : SIZES) {
            PlayerState state = new PlayerState();
            state.voiceLines = false;
            state.firstLaunchSeen = true;
            state.save(dir.resolve("player_state.json"));
            GuiScale.setContentScale(s[2] / 100f);
            GuideView v = new GuideView(GuideView.Mode.INGAME, Content.load(dir));
            ImageBackend b = new ImageBackend(s[0], s[1], 0);
            b.raster = false;
            for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f);
            v.wiki.open(WikiPanel.HOME, null);
            for (int i = 0; i < 40; i++) v.render(b, -1, -1, 0.1f);
            b.raster = true;
            v.render(b, -1, -1, 0);
            int h = Math.min(s[1], (int) Math.ceil(SiteHeader.H * b.guiScale()));
            BufferedImage bar = b.image.getSubimage(0, 0, s[0], h);
            ImageIO.write(bar, "png", out.resolve(name + "_" + s[0] + "x" + s[1] + "_s" + s[2] + ".png").toFile());
        }
    }
}
