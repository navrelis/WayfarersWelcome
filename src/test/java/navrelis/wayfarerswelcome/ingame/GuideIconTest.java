package navrelis.wayfarerswelcome.ingame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import navrelis.wayfarerswelcome.content.Branding;
import navrelis.wayfarerswelcome.content.Defaults;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The in-game icon button's picture: the Wayfarer's head with her, else the pack's guide_icon.png, else its logo. */
class GuideIconTest {
    @TempDir
    Path dir;

    private static void mascot(Path config, String mode) throws Exception {
        Path wj = config.resolve("welcome.json");
        Files.writeString(wj, Files.readString(wj).replace("\"mascot\": \"wayfarer\"", "\"mascot\": \"" + mode + "\""));
    }

    @Test
    void wayfarerKeepsHerHeadOthersUseTheirIconOrLogo() throws Exception {
        Path config = dir.resolve("config");
        Defaults.copyIfMissing(config, Defaults.ROOT);
        assertNull(EntryPoints.iconPath(Branding.load(config)), "the Wayfarer: the jar's guide_icon");
        assertNull(EntryPoints.iconPath(Branding.defaults()));

        mascot(config, "none");
        assertEquals(Branding.DEFAULT_LOGO, EntryPoints.iconPath(Branding.load(config)), "no icon, no logo: the default logo");
        Files.createDirectories(config.resolve("branding"));
        ImageIO.write(new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB), "png", config.resolve("branding/logo.png").toFile());
        assertEquals("config:branding/logo.png", EntryPoints.iconPath(Branding.load(config)), "the pack's logo");
        Files.writeString(config.resolve(EntryPoints.PACK_ICON), "not a png");
        assertEquals("config:branding/logo.png", EntryPoints.iconPath(Branding.load(config)), "a broken icon: the logo");
        ImageIO.write(new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB), "png", config.resolve(EntryPoints.PACK_ICON).toFile());
        assertEquals("config:" + EntryPoints.PACK_ICON, EntryPoints.iconPath(Branding.load(config)));
    }
}
