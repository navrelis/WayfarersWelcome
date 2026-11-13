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
    void shippedDefaultFileMatchesTheDefault() throws Exception {
        try (var in = WelcomeConfig.class.getResourceAsStream("/wayfarerswelcome/defaults/welcome.json")) {
            Path f = dir.resolve("shipped.json");
            Files.write(f, in.readAllBytes());
            assertEquals(WelcomeConfig.defaults(), WelcomeConfig.load(f));
        }
    }
}
