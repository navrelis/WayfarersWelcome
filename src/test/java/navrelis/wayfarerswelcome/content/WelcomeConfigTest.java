package navrelis.wayfarerswelcome.content;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WelcomeConfigTest {
    @TempDir
    Path dir;

    private float sfx(String json) throws Exception {
        Path f = dir.resolve("welcome.json");
        Files.writeString(f, json);
        return WelcomeConfig.load(f).sfxVolume();
    }

    @Test
    void sfxVolumeDefaultsAndClamps() throws Exception {
        assertEquals(0.8f, WelcomeConfig.defaults().sfxVolume());
        assertEquals(0.8f, WelcomeConfig.load(dir.resolve("missing.json")).sfxVolume());
        assertEquals(0.8f, sfx("{}"));
        assertEquals(0.25f, sfx("{\"sfx_volume\": 0.25}"));
        assertEquals(0f, sfx("{\"sfx_volume\": 0}"));
        assertEquals(1f, sfx("{\"sfx_volume\": 5}"));
        assertEquals(0f, sfx("{\"sfx_volume\": -1}"));
        assertEquals(0.8f, sfx("{\"sfx_volume\": \"loud\""), "broken file keeps the default");
    }

    @Test
    void aWrongTypeResetsOnlyThatKey() throws Exception {
        Path f = dir.resolve("welcome.json");
        Files.writeString(f, """
                {"early_window": "yes", "first_launch_page": "about", "returning_page": 7, "sfx_volume": "loud",
                 "variables": {"server_ip": "play.example.org", "wiki": {"a": 1}, "ram_minimum_gb": 6}}""");
        WelcomeConfig c = WelcomeConfig.load(f);
        WelcomeConfig d = WelcomeConfig.defaults();
        assertEquals(d.earlyWindow(), c.earlyWindow());
        assertEquals("about", c.firstLaunchPage());
        assertEquals(d.returningPage(), c.returningPage());
        assertEquals(d.sfxVolume(), c.sfxVolume());
        assertEquals("play.example.org", c.variables().get("server_ip"));
        assertEquals(d.variables().get("wiki"), c.variables().get("wiki"));
        assertEquals("6", c.variables().get("ram_minimum_gb"));
        Files.writeString(f, "{\"variables\": 3, \"sfx_volume\": 0.5}");
        assertEquals(d.variables(), WelcomeConfig.load(f).variables());
        assertEquals(0.5f, WelcomeConfig.load(f).sfxVolume());
    }

    @Test
    void shippedDefaultFileMatchesTheDefault() throws Exception {
        try (var in = WelcomeConfig.class.getResourceAsStream("/wayfarerswelcome/defaults/welcome.json")) {
            Path f = dir.resolve("shipped.json");
            Files.write(f, in.readAllBytes());
            assertEquals(WelcomeConfig.defaults(), WelcomeConfig.load(f));
        }
    }
}
