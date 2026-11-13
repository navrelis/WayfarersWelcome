package navrelis.wayfarerswelcome.early;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import navrelis.wayfarerswelcome.ui.GuiScale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class EarlyConfigTest {
    @TempDir
    Path dir;

    @Test
    void enableSwitch() throws Exception {
        Path json = dir.resolve("welcome.json");
        assertTrue(EarlyConfig.enabled("Windows 11", null, json));
        assertTrue(EarlyConfig.enabled("Linux", "true", json));
        assertFalse(EarlyConfig.enabled("Mac OS X", null, json));
        assertFalse(EarlyConfig.enabled("Windows 11", "false", json));
        assertFalse(EarlyConfig.enabled("Windows 11", "FALSE", json));
        Files.writeString(json, "{\"early_window\": false}");
        assertFalse(EarlyConfig.enabled("Windows 11", null, json));
        Files.writeString(json, "{\"early_window\": true}");
        assertTrue(EarlyConfig.enabled("Windows 11", null, json));
        Files.writeString(json, "{ not json");
        assertTrue(EarlyConfig.enabled("Windows 11", null, json));
    }

    @Test
    void softwareSwitchAndPlatform() throws Exception {
        Path json = dir.resolve("welcome.json");
        assertTrue(EarlyConfig.softwareEnabled(null, json));
        assertFalse(EarlyConfig.softwareEnabled("false", json));
        Files.writeString(json, "{\"early_window_software\": false}");
        assertFalse(EarlyConfig.softwareEnabled(null, json));
        assertTrue(EarlyConfig.enabled("Windows 11", null, json), "only the software mode is off");
        Files.writeString(json, "{\"early_window\": false, \"early_window_software\": true}");
        assertTrue(EarlyConfig.softwareEnabled(null, json));
        assertFalse(EarlyConfig.enabled("Windows 11", null, json));

        assertTrue(EarlyStart.supported("Windows 11", "amd64"));
        assertTrue(EarlyStart.supported("Windows 10", "aarch64"));
        assertFalse(EarlyStart.supported("Windows 10", "x86"));
        assertFalse(EarlyStart.supported("Linux", "amd64"));
        assertFalse(EarlyStart.supported(null, null));
    }

    @Test
    void switchesHoldInAFileNotInUtf8(@TempDir Path dir) throws Exception {
        // a variable saved as Windows-1252 (0xE9 alone is not valid UTF-8) must not undo "false"
        Path f = dir.resolve("welcome.json");
        byte[] head = "{\"early_window\": false, \"early_window_software\": false, \"variables\": {\"x\": \"Caf".getBytes(StandardCharsets.UTF_8);
        byte[] tail = "\"}}".getBytes(StandardCharsets.UTF_8);
        byte[] all = new byte[head.length + 1 + tail.length];
        System.arraycopy(head, 0, all, 0, head.length);
        all[head.length] = (byte) 0xE9;
        System.arraycopy(tail, 0, all, head.length + 1, tail.length);
        Files.write(f, all);
        assertFalse(EarlyConfig.enabled("Windows 11", null, f));
        assertFalse(EarlyConfig.softwareEnabled(null, f));
    }

    @Test
    void windowSizeFromLaunchArguments() {
        assertArrayEquals(new int[] {854, 480}, EarlyConfig.windowSize(new String[0]));
        assertArrayEquals(new int[] {1280, 720}, EarlyConfig.windowSize(new String[] {"--username", "x", "--width", "1280", "--height", "720"}));
        assertArrayEquals(new int[] {1600, 900}, EarlyConfig.windowSize(new String[] {"--width=1600", "--height=900"}));
        assertArrayEquals(new int[] {854, 480}, EarlyConfig.windowSize(new String[] {"--width", "abc", "--height"}));
        assertArrayEquals(new int[] {854, 480}, EarlyConfig.windowSize(null));
    }

    @Test
    void guiScale() {
        assertEquals(2, EarlyConfig.guiScale(854, 480));
        assertEquals(4, EarlyConfig.guiScale(1920, 1080));
        assertEquals(6, EarlyConfig.guiScale(2560, 1440));
        assertEquals(1, EarlyConfig.guiScale(400, 240));
        assertEquals(1, EarlyConfig.guiScale(300, 100));
        assertEquals(1, EarlyConfig.guiScale(0, 0));
        assertEquals(427, EarlyConfig.guiSize(854, 2));
        assertEquals(480, EarlyConfig.guiSize(1920, 4));
    }

    @Test
    void guiScaleHonoursThePlayersPreference() {
        try {
            GuiScale.setPreferred(3);
            assertEquals(3, EarlyConfig.guiScale(1920, 1080));
            assertEquals(2, EarlyConfig.guiScale(854, 480), "never larger than what fits");
        } finally {
            GuiScale.setPreferred(0);
        }
        assertEquals(4, EarlyConfig.guiScale(1920, 1080));
    }

    @Test
    void links() {
        assertTrue(EarlyConfig.isOpenableLink("https://nytheria.pages.dev"));
        assertTrue(EarlyConfig.isOpenableLink("http://example.com/a?b=c"));
        assertFalse(EarlyConfig.isOpenableLink("file:///C:/Windows/System32/calc.exe"));
        assertFalse(EarlyConfig.isOpenableLink("https://x.com/a b"));
        assertFalse(EarlyConfig.isOpenableLink("https://x.com/\"&calc"));
        assertFalse(EarlyConfig.isOpenableLink("javascript:alert(1)"));
        assertFalse(EarlyConfig.isOpenableLink("https:///nohost"));
        assertFalse(EarlyConfig.isOpenableLink(null));
    }

    /** Early code runs before Minecraft's classes may load; only the mixins may name them. */
    @Test
    void earlyCodeNamesNoGameClasses() throws Exception {
        Path root = Path.of(EarlyConfig.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        List<String> bad = new ArrayList<>();
        try (Stream<Path> files = Files.list(root.resolve("navrelis/wayfarerswelcome/early"))) {
            for (Path f : files.filter(p -> p.toString().endsWith(".class")).toList()) {
                String text = new String(Files.readAllBytes(f), StandardCharsets.ISO_8859_1);
                for (String forbidden : new String[] {"net/minecraft/", "com/mojang/", "net/fabricmc/fabric/"}) {
                    if (text.contains(forbidden)) bad.add(f.getFileName() + " -> " + forbidden);
                }
            }
        }
        assertEquals(List.of(), bad);
    }
}
