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
        assertEquals(0.5f, s.sfxVolume);
        assertFalse(s.sfxMuted);
        assertEquals(100, s.guideScale);
        PlayerState missing = PlayerState.load(dir.resolve("nope.json"));
        assertEquals(0.5f, missing.sfxVolume);
        assertEquals(100, missing.guideScale);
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
    void mascotSoundsDefaultOffAndRoundTrips() throws Exception {
        assertFalse(new PlayerState().mascotSounds);
        assertFalse(PlayerState.load(dir.resolve("nope.json")).mascotSounds, "no file");
        assertFalse(load("{\"voice_lines\": false}").mascotSounds, "file without the key");
        assertFalse(load("{}").mascotSounds);
        assertFalse(load("{\"mascot_sounds\": false}").mascotSounds);
        assertTrue(load("{\"mascot_sounds\": true}").mascotSounds, "an explicit true stays on");
        PlayerState s = new PlayerState();
        s.mascotSounds = true;
        s.save(dir.resolve("p.json"));
        PlayerState r = PlayerState.load(dir.resolve("p.json"));
        assertTrue(r.mascotSounds);
        assertTrue(r.voiceLines, "the two switches are independent");
    }

    @Test
    void settingsRoundTrip() throws Exception {
        Path f = dir.resolve("player_state.json");
        PlayerState s = new PlayerState();
        s.sfxVolume = 0.35f;
        s.sfxMuted = true;
        s.guideScale = 125;
        s.save(f);
        String text = Files.readString(f);
        assertTrue(text.contains("\"sfx_volume\"") && text.contains("\"sfx_muted\"") && text.contains("\"guide_scale\""), text);
        PlayerState r = PlayerState.load(f);
        assertEquals(0.35f, r.sfxVolume);
        assertTrue(r.sfxMuted);
        assertEquals(125, r.guideScale);
    }

    @Test
    void oldFileWithoutTheNewFieldsKeepsItsValuesAndGetsDefaults() throws Exception {
        PlayerState s = load("{\"first_launch_seen\": true, \"auto_continue\": true, \"last_page\": \"ram\"}");
        assertTrue(s.firstLaunchSeen && s.autoContinue);
        assertEquals("ram", s.lastPage);
        assertEquals(0.5f, s.sfxVolume);
        assertFalse(s.sfxMuted);
        assertEquals(100, s.guideScale);
    }

    @Test
    void badValuesFallBackToTheDefaults() throws Exception {
        assertEquals(0.5f, load("{\"sfx_volume\": 7}").sfxVolume);
        assertEquals(0.5f, load("{\"sfx_volume\": -0.5}").sfxVolume);
        assertEquals(100, load("{\"guide_scale\": -2}").guideScale);
        assertEquals(0f, load("{\"sfx_volume\": 0}").sfxVolume, "0 is a valid volume");
        assertEquals(1f, load("{\"sfx_volume\": 1}").sfxVolume);
        assertEquals(100, load("{\"guide_scale\": 2}").guideScale, "an old integer GUI scale is auto");
        assertEquals(150, load("{\"guide_scale\": 150}").guideScale);
        assertEquals(0.5f, load("{\"sfx_volume\": NaN}").sfxVolume, "NaN");
    }

    @Test
    void emptyObjectAndMissingFieldsGetTheNewDefaults() throws Exception {
        PlayerState empty = load("{}");
        assertEquals(0.5f, empty.sfxVolume);
        assertEquals(100, empty.guideScale);
        PlayerState onlyVolume = load("{\"sfx_volume\": 0.2}");
        assertEquals(0.2f, onlyVolume.sfxVolume);
        assertEquals(100, onlyVolume.guideScale, "no guide_scale in the file");
        PlayerState onlyScale = load("{\"guide_scale\": 110}");
        assertEquals(110, onlyScale.guideScale);
        assertEquals(0.5f, onlyScale.sfxVolume, "no sfx_volume in the file");
    }

    @Test
    void anOldAutoOrIntegerScaleBecomesAuto() throws Exception {
        assertEquals(100, load("{\"guide_scale\": 0}").guideScale, "the old Auto (0)");
        PlayerState s = new PlayerState();
        s.guideScale = 90;
        s.save(dir.resolve("p.json"));
        assertEquals(90, PlayerState.load(dir.resolve("p.json")).guideScale, "a saved step survives");
    }
}
