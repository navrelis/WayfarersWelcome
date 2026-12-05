package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.render.RenderBackend;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** "config:" texture paths read files under the config folder; other paths stay on the classpath. */
class ConfigImageTest {
    @TempDir
    Path dir;

    @AfterEach
    void reset() {
        Branding.reload();
    }

    @Test
    void configPathsLoadFromTheConfigFolder() throws Exception {
        Files.createDirectories(dir.resolve("branding"));
        BufferedImage img = new BufferedImage(40, 20, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(3, 4, 0xFF336699);
        ImageIO.write(img, "png", dir.resolve("branding/logo.png").toFile());
        Branding.reload(dir);
        ImageBackend b = new ImageBackend(320, 240, 0);
        RenderBackend.Texture t = b.texture("config:branding/logo.png");
        assertNotNull(t);
        assertEquals(40, t.width());
        assertEquals(20, t.height());
        assertSame(t, b.texture("config:branding/logo.png"), "cached");
        RenderBackend.Texture half = b.texture("config:branding/logo.png", 20, 10);
        assertEquals(20, half.width(), "resampled like a jar texture");
        assertNull(b.texture("config:branding/missing.png"));
        assertNotNull(b.texture(Branding.DEFAULT_LOGO), "classpath paths still work");
        assertNull(b.texture("/config:branding/logo.png"), "only the prefix at the start");
    }

    @Test
    void withoutAConfigFolderConfigPathsAreMissing() {
        Branding.reload();
        assertNull(new ImageBackend(320, 240, 0).texture("config:branding/logo.png"));
    }
}
