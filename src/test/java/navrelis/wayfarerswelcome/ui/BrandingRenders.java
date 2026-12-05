package navrelis.wayfarerswelcome.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.content.PlayerState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;

/**
 * Offline renders of the wiki header bar: the default (Nytheria) brand, and a pack with its own logo but no wordmark (its
 * name drawn as text in the wordmark spot). Opt-in; the variable names the output folder (PowerShell):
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
        Path config = dir.resolve("config"); // a new folder, so the shipped defaults are copied in
        Defaults.copyIfMissing(config, Defaults.ROOT);
        shots(config, out, "default");

        // another pack: its own logo, no wordmark image, a longer name
        Path wj = config.resolve("welcome.json");
        Files.writeString(wj, Files.readString(wj).replace("\"pack_name\": \"Nytheria\"", "\"pack_name\": \"Aurora Peaks\""));
        Files.createDirectories(config.resolve("branding"));
        ImageIO.write(logo(), "png", config.resolve("branding/logo.png").toFile());
        try {
            Branding.reload(config);
            shots(config, out, "custom_text_wordmark");
        } finally {
            Branding.reload();
        }
    }

    /** A 128 px test logo: a teal rounded square with a white peak. */
    private static BufferedImage logo() {
        BufferedImage img = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0x1F8A8A));
        g.fillRoundRect(4, 4, 120, 120, 32, 32);
        g.setColor(Color.WHITE);
        g.fillPolygon(new int[] {24, 64, 104}, new int[] {100, 28, 100}, 3);
        g.dispose();
        return img;
    }

    /** The header of the wiki home at every size, cropped to the bar. */
    private static void shots(Path config, Path out, String name) throws Exception {
        for (int[] s : SIZES) {
            PlayerState state = new PlayerState();
            state.voiceLines = false;
            state.firstLaunchSeen = true;
            state.save(config.resolve("player_state.json"));
            GuiScale.setContentScale(s[2] / 100f);
            GuideView v = new GuideView(GuideView.Mode.INGAME, Content.load(config));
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
