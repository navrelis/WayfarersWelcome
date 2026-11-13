package navrelis.wayfarerswelcome.content;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PlayerStateTest {
    @TempDir
    Path dir;

    private PlayerState load(String json) throws Exception {
        Path f = dir.resolve("player_state.json");
        Files.writeString(f, json);
        return PlayerState.load(f);
    }

    @Test
    void settingsDefaults() {
        PlayerState s = new PlayerState();
        assertEquals(1f, s.sfxVolume);
        assertFalse(s.sfxMuted);
        assertEquals(0, s.guideScale);
        PlayerState missing = PlayerState.load(dir.resolve("nope.json"));
        assertEquals(1f, missing.sfxVolume);
        assertEquals(0, missing.guideScale);
    }

    @Test
    void voiceLinesDefaultOnAndRoundTrips() throws Exception {
        assertTrue(new PlayerState().voiceLines);
        assertTrue(load("{\"last_page\": \"x\"}").voiceLines, "old file");
        PlayerState s = new PlayerState();
        s.voiceLines = false;
        s.save(dir.resolve("p.json"));
        assertFalse(PlayerState.load(dir.resolve("p.json")).voiceLines);
    }

    @Test
    void settingsRoundTrip() throws Exception {
        Path f = dir.resolve("player_state.json");
        PlayerState s = new PlayerState();
        s.sfxVolume = 0.35f;
        s.sfxMuted = true;
        s.guideScale = 3;
        s.save(f);
        String text = Files.readString(f);
        assertTrue(text.contains("\"sfx_volume\"") && text.contains("\"sfx_muted\"") && text.contains("\"guide_scale\""), text);
        PlayerState r = PlayerState.load(f);
        assertEquals(0.35f, r.sfxVolume);
        assertTrue(r.sfxMuted);
        assertEquals(3, r.guideScale);
    }

    @Test
    void oldFileWithoutTheNewFieldsKeepsItsValuesAndGetsDefaults() throws Exception {
        PlayerState s = load("{\"first_launch_seen\": true, \"auto_continue\": true, \"last_page\": \"ram\"}");
        assertTrue(s.firstLaunchSeen && s.autoContinue);
        assertEquals("ram", s.lastPage);
        assertEquals(1f, s.sfxVolume);
        assertFalse(s.sfxMuted);
        assertEquals(0, s.guideScale);
    }

    @Test
    void badValuesFallBackToTheDefaults() throws Exception {
        assertEquals(1f, load("{\"sfx_volume\": 7}").sfxVolume);
        assertEquals(1f, load("{\"sfx_volume\": -0.5}").sfxVolume);
        assertEquals(0, load("{\"guide_scale\": -2}").guideScale);
        assertEquals(0f, load("{\"sfx_volume\": 0}").sfxVolume, "0 is a valid volume");
        assertEquals(1f, load("{\"sfx_volume\": 1}").sfxVolume);
        assertEquals(2, load("{\"guide_scale\": 2}").guideScale);
    }
}
