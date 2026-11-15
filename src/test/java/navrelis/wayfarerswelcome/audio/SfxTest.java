package navrelis.wayfarerswelcome.audio;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pure parts only: nothing here opens an audio line. */
class SfxTest {
    @TempDir
    Path dir;

    private float master(String options) throws IOException {
        Path f = dir.resolve("options.txt");
        Files.writeString(f, options);
        return Sfx.masterVolume(f);
    }

    @Test
    void masterVolumeFromOptions() throws IOException {
        assertEquals(0.35f, master("version:3955\nsoundCategory_master:0.35\nsoundCategory_music:1.0\n"));
        assertEquals(0f, master("soundCategory_master:0.0\n"));
        assertEquals(1f, master("soundCategory_master:1.0"));
        assertEquals(1f, master("soundCategory_master:7"), "clamped");
        assertEquals(0f, master("soundCategory_master:-2"), "clamped");
    }

    @Test
    void masterVolumeMissingOrMalformedMeansFull() throws IOException {
        assertEquals(1f, Sfx.masterVolume(dir.resolve("nope.txt")), "no file");
        assertEquals(1f, master(""), "empty file");
        assertEquals(1f, master("soundCategory_music:0.0\n"), "no master key");
        assertEquals(1f, master("soundCategory_master:loud\n"), "not a number");
        assertEquals(1f, master("soundCategory_master:\n"), "empty value");
        assertEquals(1f, master("soundCategory_master:NaN\n"), "NaN");
        assertEquals(1f, master("\u0000\u0001garbage"), "binary junk");
    }

    @Test
    void voiceBlipsKeepAMinimumGap() {
        long gap = Sfx.VOICE_GAP_NANOS;
        assertTrue(Sfx.voiceDue(gap, 0), "exactly the gap");
        assertFalse(Sfx.voiceDue(gap - 1, 0), "just under the gap");
        assertFalse(Sfx.voiceDue(5, 5), "same instant");
        assertTrue(Sfx.voiceDue(Long.MIN_VALUE + gap, Long.MIN_VALUE), "nanoTime may be negative");
        assertTrue(Sfx.voiceDue(Long.MIN_VALUE + 5, Long.MAX_VALUE - gap + 5), "nanoTime wrapped around");
        int played = 0;
        long last = -gap;
        for (long now = 0; now < 1_000_000_000L; now += 20_000_000L) { // a bubble asking every 20 ms for a second
            if (Sfx.voiceDue(now, last)) {
                last = now;
                played++;
            }
        }
        assertTrue(played <= 9, "at most nine blips a second, got " + played);
    }

    @Test
    void effectiveVolumeMultipliesAllThree() {
        assertEquals(1f, Sfx.effectiveVolume(1f, 1f, 1f, false));
        assertEquals(0.5f * 0.5f * 0.5f, Sfx.effectiveVolume(0.5f, 0.5f, 0.5f, false), 1e-6f);
        assertEquals(0.4f, Sfx.effectiveVolume(1f, 0.8f, 0.5f, false), 1e-6f);
        assertEquals(0f, Sfx.effectiveVolume(0f, 1f, 1f, false), "MC master 0");
        assertEquals(0f, Sfx.effectiveVolume(1f, 0f, 1f, false), "sfx_volume 0");
        assertEquals(0f, Sfx.effectiveVolume(1f, 1f, 0f, false), "player volume 0");
    }

    @Test
    void lineVolumeBoostsThePlayersVolumeAndCapsItAtOne() {
        assertEquals(0.8f, Sfx.lineVolume(1f, 1f, 0.5f, false), 1e-6f, "half volume: 0.5 x 1.6");
        assertEquals(1f, Sfx.lineVolume(1f, 1f, 1f, false), "capped, not 1.6");
        assertEquals(1f, Sfx.lineVolume(1f, 1f, 0.7f, false), "0.7 x 1.6 is over 1: capped");
        assertEquals(0.16f, Sfx.lineVolume(1f, 1f, 0.1f, false), 1e-6f);
        assertEquals(0f, Sfx.lineVolume(1f, 1f, 0f, false), "player volume 0");
        assertTrue(Sfx.lineVolume(1f, 1f, 0.5f, false) > Sfx.effectiveVolume(1f, 1f, 0.5f, false), "louder than a blip");
    }

    @Test
    void lineVolumeMultipliesMasterAndSfxAndHonoursMute() {
        assertEquals(0.5f * 0.8f * 0.8f, Sfx.lineVolume(0.5f, 0.8f, 0.5f, false), 1e-6f);
        assertEquals(0f, Sfx.lineVolume(0f, 1f, 1f, false), "MC master 0");
        assertEquals(0f, Sfx.lineVolume(1f, 0f, 1f, false), "sfx_volume 0");
        assertEquals(0f, Sfx.lineVolume(1f, 1f, 1f, true), "muted");
        assertNull(Sfx.newPlaying(new short[10], 1f, Sfx.lineVolume(1f, 1f, 1f, true)));
        assertEquals(1f, Sfx.lineVolume(3f, 2f, 9f, false), "out-of-range inputs clamp");
    }

    @Test
    void mutedIsZeroWhateverTheVolumes() {
        assertEquals(0f, Sfx.effectiveVolume(1f, 1f, 1f, true));
        assertNull(Sfx.newPlaying(new short[10], 1f, Sfx.effectiveVolume(1f, 1f, 1f, true)), "nothing plays, so no line opens");
        assertNull(Sfx.newPlaying(new short[10], 1f, Sfx.effectiveVolume(1f, 1f, 0f, false)));
        assertNotNull(Sfx.newPlaying(new short[10], 1f, Sfx.effectiveVolume(1f, 1f, 0.05f, false)));
    }

    @Test
    void effectiveVolumeClampsOutOfRangeInputs() {
        assertEquals(1f, Sfx.effectiveVolume(3f, 2f, 9f, false));
        assertEquals(0f, Sfx.effectiveVolume(-1f, 1f, 1f, false));
    }

    @Test
    void aStoppedLineFadesOutOverAboutThreeTenthsOfASecond() {
        short[] pcm = new short[Sfx.RATE * 2];
        java.util.Arrays.fill(pcm, (short) 10000);
        Sfx.Playing line = new Sfx.Playing(pcm, 1, 1f);
        line.line = true;
        Sfx.Playing blip = new Sfx.Playing(pcm, 1, 1f);
        List<Sfx.Playing> active = new ArrayList<>(List.of(line, blip));
        Sfx.fadeOutLine(active);
        short[] out = new short[Sfx.LINE_FADE_FRAMES / 2];
        Sfx.mix(active, out, out.length);
        assertTrue(out[out.length - 1] < out[0] + 10000 && out[out.length - 1] > 10000, "line half faded, blip untouched: " + out[out.length - 1]);
        Sfx.mix(active, new short[Sfx.LINE_FADE_FRAMES], Sfx.LINE_FADE_FRAMES);
        assertEquals(List.of(blip), active, "the faded line is gone, the effect plays on");
    }

    @Test
    void aNewSoundNeverEvictsTheVoiceLine() {
        Sfx.Playing line = new Sfx.Playing(new short[10], 1, 1f);
        line.line = true;
        Sfx.Playing a = new Sfx.Playing(new short[10], 1, 1f);
        List<Sfx.Playing> active = new ArrayList<>(List.of(line, a));
        Sfx.dropOldestEffect(active);
        assertEquals(List.of(line), active);
    }

    @Test
    void shippedLinesHaveALength() {
        assertTrue(Sfx.lineSeconds("voice_greeting") > 9 && Sfx.lineSeconds("voice_greeting") < 13);
        assertTrue(Sfx.lineSeconds("voice_ready") > 3 && Sfx.lineSeconds("voice_ready") < 7);
        assertEquals(0f, Sfx.lineSeconds("nope"));
    }

    @Test
    void parsesTheShippedSounds() throws IOException {
        for (String name : new String[] {"voice_0", "voice_1", "voice_2", "voice_3", "voice_4", "page", "tab", "tip"}) {
            try (var in = Sfx.class.getResourceAsStream("/wayfarerswelcome/sounds/" + name + ".wav")) {
                assertNotNull(in, name);
                short[] pcm = Sfx.parseWav(in.readAllBytes());
                assertTrue(pcm.length > Sfx.RATE / 30 && pcm.length < Sfx.RATE / 2, name + " has " + pcm.length + " samples");
            }
        }
    }

    @Test
    void rejectsOtherWavs() {
        assertThrows(IOException.class, () -> Sfx.parseWav(new byte[] {1, 2, 3}));
        assertThrows(IOException.class, () -> Sfx.parseWav("RIFF....WAVEjunk".getBytes()));
    }

    private static Sfx.Playing play(short[] pcm, double step, float gain) {
        return new Sfx.Playing(pcm, step, gain);
    }

    @Test
    void volumeZeroSkipsTheSound() {
        short[] pcm = {1, 2, 3};
        assertNull(Sfx.newPlaying(pcm, 1f, 0f));
        assertNotNull(Sfx.newPlaying(pcm, 1f, 0.01f));
    }

    @Test
    void resampleStepChangesLengthAndInterpolates() {
        short[] pcm = {0, 1000, 2000, 3000};
        short[] out = new short[8];
        // double speed: every other sample, finished after 2 frames
        List<Sfx.Playing> a = new ArrayList<>(List.of(play(pcm, 2.0, 1f)));
        Sfx.mix(a, out, 8);
        assertArrayEquals(new short[] {0, 2000, 0, 0, 0, 0, 0, 0}, out);
        assertTrue(a.isEmpty());
        // half speed: interpolated midpoints
        a = new ArrayList<>(List.of(play(pcm, 0.5, 1f)));
        Sfx.mix(a, out, 8);
        assertArrayEquals(new short[] {0, 500, 1000, 1500, 2000, 2500, 3000, 1500}, out);
        assertTrue(a.isEmpty(), "past the end it is dropped");
    }

    @Test
    void mixSumsScalesAndClamps() {
        short[] loud = {30000, 30000, 30000}, quiet = {100, 200, 300};
        short[] out = new short[3];
        List<Sfx.Playing> a = new ArrayList<>(List.of(play(loud, 1, 1f), play(loud, 1, 1f)));
        Sfx.mix(a, out, 3);
        assertArrayEquals(new short[] {32767, 32767, 32767}, out);
        a = new ArrayList<>(List.of(play(new short[] {-30000, -30000, -30000}, 1, 1f), play(new short[] {-30000, 0, 0}, 1, 1f)));
        Sfx.mix(a, out, 3);
        assertArrayEquals(new short[] {-32768, -30000, -30000}, out);
        a = new ArrayList<>(List.of(play(quiet, 1, 0.5f), play(quiet, 1, 0.5f)));
        Sfx.mix(a, out, 3);
        assertArrayEquals(quiet, out);
    }

    @Test
    void mixKeepsUnfinishedSoundsAcrossBlocks() {
        short[] pcm = new short[10];
        java.util.Arrays.fill(pcm, (short) 100);
        List<Sfx.Playing> a = new ArrayList<>(List.of(play(pcm, 1, 1f)));
        short[] out = new short[4];
        Sfx.mix(a, out, 4);
        assertEquals(1, a.size());
        Sfx.mix(a, out, 4);
        assertEquals(1, a.size());
        Sfx.mix(a, out, 4);
        assertTrue(a.isEmpty());
        assertArrayEquals(new short[] {100, 100, 0, 0}, out);
    }
}
