package navrelis.wayfarerswelcome.content;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BrandingTest {
    @TempDir
    Path dir;

    @AfterEach
    void reset() {
        Branding.reload(); // no Fabric loader in tests: the defaults
    }

    private void json(String text) throws Exception {
        Files.writeString(dir.resolve("welcome.json"), text);
    }

    private Path png(String name, int w, int h) throws Exception {
        Path p = dir.resolve(name);
        Files.createDirectories(p.getParent());
        ImageIO.write(new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB), "png", p.toFile());
        return p;
    }

    private static void assertNytheria(Branding b) {
        assertEquals("Nytheria", b.windowTitle());
        assertEquals("Nytheria", b.packName());
        assertEquals(List.of(), b.icons());
        assertEquals(Branding.DEFAULT_LOGO, b.logo());
        assertEquals(Branding.DEFAULT_WORDMARK, b.wordmark());
        assertEquals(Branding.DEFAULT_WORDMARK_ASPECT, b.wordmarkAspect());
        assertEquals(Branding.Mascot.WAYFARER, b.mascot());
        assertEquals(Branding.Wiki.BUNDLED, b.wiki());
        assertNull(b.mascotJson());
        assertNull(b.wikiDir());
        assertEquals(0, b.colors().size());
    }

    @Test
    void theShippedDefaultsAreNytheria() throws Exception {
        Path config = dir.resolve("config"); // a new folder, so the shipped defaults are copied in
        Defaults.copyIfMissing(config, Defaults.ROOT);
        assertTrue(Files.readString(config.resolve("welcome.json")).contains("\"pack_name\": \"Nytheria\""), "no window_title: the title follows pack_name");
        assertNytheria(Branding.load(config));
        assertNytheria(Branding.defaults());
        assertNytheria(Branding.get());
    }

    @Test
    void missingEmptyOrBrokenJsonIsNytheria() throws Exception {
        assertNytheria(Branding.load(dir));
        json("");
        assertNytheria(Branding.load(dir));
        json("{ not json");
        assertNytheria(Branding.load(dir));
        json("[1, 2]");
        assertNytheria(Branding.load(dir));
        json("{}");
        assertNytheria(Branding.load(dir));
    }

    @Test
    void anExistingNytheriaConfigWithoutTheNewKeysIsUnchanged() throws Exception {
        json("{\"early_window\": true, \"variables\": {\"pack_name\": \"Nytheria\", \"wiki\": \"https://nytheria.pages.dev\"}}");
        assertNytheria(Branding.load(dir));
    }

    @Test
    void theTitleFallsBackToThePackName() throws Exception {
        json("{\"window_title\": \"Aurora Peaks 2.1\", \"variables\": {\"pack_name\": \"Aurora\"}}");
        assertEquals("Aurora Peaks 2.1", Branding.load(dir).windowTitle());
        assertEquals("Aurora", Branding.load(dir).packName());
        json("{\"variables\": {\"pack_name\": \"Aurora\"}}");
        assertEquals("Aurora", Branding.load(dir).windowTitle());
        json("{\"window_title\": \"  \", \"variables\": {\"pack_name\": \"Aurora\"}}");
        assertEquals("Aurora", Branding.load(dir).windowTitle());
        json("{\"window_title\": 5, \"variables\": {\"pack_name\": \"Aurora\"}}");
        assertEquals("Aurora", Branding.load(dir).windowTitle(), "wrong type: the pack name");
        json("{\"variables\": {\"pack_name\": \"\"}}");
        assertEquals("Nytheria", Branding.load(dir).windowTitle());
    }

    @Test
    void anySubsetOfIconsSmallFirst() throws Exception {
        Path big = png("branding/icon_128.png", 128, 128), small = png("branding/icon_16.png", 16, 16);
        Branding b = Branding.load(dir);
        assertEquals(List.of(small, big), b.icons());
        List<byte[]> bytes = b.iconPngs();
        assertEquals(2, bytes.size());
        assertArrayEquals(Files.readAllBytes(small), bytes.get(0));
    }

    @Test
    void aCustomLogoWithoutWordmarkDrawsThePackName() throws Exception {
        png("branding/logo.png", 64, 64);
        Branding b = Branding.load(dir);
        assertEquals("config:branding/logo.png", b.logo());
        assertNull(b.wordmark(), "text wordmark");
        assertEquals(0, b.wordmarkAspect());
        png("branding/wordmark.png", 200, 40);
        b = Branding.load(dir);
        assertEquals("config:branding/wordmark.png", b.wordmark());
        assertEquals(5f, b.wordmarkAspect());
    }

    @Test
    void aWordmarkAloneKeepsTheDefaultLogo() throws Exception {
        png("branding/wordmark.png", 100, 25);
        Branding b = Branding.load(dir);
        assertEquals(Branding.DEFAULT_LOGO, b.logo());
        assertEquals("config:branding/wordmark.png", b.wordmark());
    }

    @Test
    void invalidImagesAreIgnored() throws Exception {
        png("branding/logo.png", 1025, 10); // too wide
        png("branding/icon_16.png", 16, 1025); // too tall
        Path jpg = dir.resolve("branding/icon_32.png");
        ImageIO.write(new BufferedImage(32, 32, BufferedImage.TYPE_INT_RGB), "jpg", jpg.toFile()); // not a PNG
        Files.writeString(dir.resolve("branding/icon_48.png"), "hello");
        byte[] head = Files.readAllBytes(png("branding/icon_128.png", 128, 128));
        Files.write(dir.resolve("branding/icon_128.png"), Arrays.copyOf(head, 40)); // signature and IHDR, then cut off
        byte[] huge = Arrays.copyOf(Files.readAllBytes(png("branding/wordmark.png", 10, 10)), (int) Branding.MAX_IMAGE_BYTES + 1);
        Files.write(dir.resolve("branding/wordmark.png"), huge); // over 4 MB
        Branding b = Branding.load(dir);
        assertEquals(List.of(), b.icons());
        assertEquals(Branding.DEFAULT_LOGO, b.logo());
        assertEquals(Branding.DEFAULT_WORDMARK, b.wordmark());
        png("branding/ok.png", 1024, 1024);
        assertNotNull(Branding.image(dir, "branding/ok.png"), "1024 px is allowed");
    }

    @Test
    void mascotModes() throws Exception {
        json("{\"mascot\": \"none\"}");
        assertEquals(Branding.Mascot.NONE, Branding.load(dir).mascot());
        json("{\"mascot\": \"Wayfarer\"}");
        assertEquals(Branding.Mascot.WAYFARER, Branding.load(dir).mascot());
        json("{\"mascot\": \"robot\"}");
        assertEquals(Branding.Mascot.WAYFARER, Branding.load(dir).mascot(), "unknown: the default");
        json("{\"mascot\": \"custom\"}");
        assertEquals(Branding.Mascot.NONE, Branding.load(dir).mascot(), "custom without mascot.json: none");

        Files.createDirectories(dir.resolve("mascot"));
        Files.writeString(dir.resolve("mascot/mascot.json"), "{}");
        Files.write(dir.resolve("mascot/voice_ready.wav"), new byte[] {1});
        Branding b = Branding.load(dir);
        assertEquals(Branding.Mascot.CUSTOM, b.mascot());
        assertEquals(dir.resolve("mascot"), b.mascotDir());
        assertEquals(dir.resolve("mascot/mascot.json"), b.mascotJson());
        assertNull(b.voiceGreeting(), "missing voice line");
        assertEquals(dir.resolve("mascot/voice_ready.wav"), b.voiceReady());
    }

    @Test
    void wikiModes() throws Exception {
        json("{\"wiki\": \"none\"}");
        assertEquals(Branding.Wiki.NONE, Branding.load(dir).wiki());
        json("{\"wiki\": \"custom\"}");
        assertEquals(Branding.Wiki.NONE, Branding.load(dir).wiki(), "custom without wiki/: none");
        Files.createDirectories(dir.resolve("wiki"));
        Branding b = Branding.load(dir);
        assertEquals(Branding.Wiki.CUSTOM, b.wiki());
        assertEquals(dir.resolve("wiki"), b.wikiDir());
        json("{\"wiki\": {\"mode\": \"none\"}}");
        assertEquals(Branding.Wiki.BUNDLED, Branding.load(dir).wiki(), "wrong type: the default");
    }

    @Test
    void colours() throws Exception {
        assertEquals(0xFF112233, Branding.parseColor("#112233"));
        assertEquals(0x80AABBCC, Branding.parseColor("#80aabbcc"));
        for (String bad : new String[] {"112233", "#1122", "#11223", "#GG2233", "#1122334455", "", "#"}) assertNull(Branding.parseColor(bad), bad);
        json("{\"colors\": {\"no_such_colour\": \"#112233\"}}");
        Branding b = Branding.load(dir);
        assertEquals(0, b.colors().size(), "unknown names are ignored");
        assertEquals(7, b.color("no_such_colour", 7));
        json("{\"colors\": \"#112233\"}");
        assertEquals(0, Branding.load(dir).colors().size());
    }

    @Test
    void theColourNamesAreParsed() throws Exception {
        assertEquals(15, Branding.COLOR_NAMES.size());
        StringBuilder all = new StringBuilder("{\"colors\": {\"no_such_colour\": \"#112233\", \"accent\": \"red\"");
        int i = 0;
        for (String name : Branding.COLOR_NAMES) if (!name.equals("accent")) all.append(", \"").append(name).append("\": \"#80").append(String.format("%06x", ++i)).append('"');
        json(all.append("}}").toString());
        Branding b = Branding.load(dir);
        assertEquals(14, b.colors().size(), "every listed name but the broken accent; the unknown name ignored");
        assertFalse(b.colors().containsKey("accent"));
        assertFalse(b.colors().containsKey("no_such_colour"));
        for (int v : b.colors().values()) assertEquals(0x80, v >>> 24);
        json("{\"colors\": {\"background\": \"#0F2A2A\", \"line\": \"#33A0E0D0\"}}");
        b = Branding.load(dir);
        assertEquals(0xFF0F2A2A, b.color("background", 0));
        assertEquals(0x33A0E0D0, b.color("line", 0));
        assertEquals(5, b.color("text", 5));
    }

    @Test
    void configPathsResolveInTheCurrentFolder() {
        Branding.reload(dir);
        assertEquals(dir.resolve("branding/logo.png"), Branding.configFile("config:branding/logo.png"));
        assertNull(Branding.configFile("/assets/wayfarerswelcome/textures/brand_mark.png"));
        assertEquals(dir.resolve("mascot/sheet.png"), Branding.configFile("config:mascot/sheet.png"), "nested");
        assertEquals(dir.resolve("mascot/sheet.png"), Branding.configFile("config:wiki/../mascot/./sheet.png"), "inside after normalising");
        for (String bad : new String[] {"config:../x.png", "config:../../x.png", "config:mascot/../../x.png", "config:..", "config:", "config:.",
                "config:/etc/x.png", "config:\\\\server\\x.png", "config:\\x.png", "config:C:/x.png", "config:C:x.png", "config:" + dir.resolve("x.png")}) {
            assertNull(Branding.configFile(bad), bad);
        }
        Branding.reload();
        assertNull(Branding.configFile("config:branding/logo.png"), "no config folder: nothing");
    }
}
