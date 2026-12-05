package navrelis.wayfarerswelcome.boot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import navrelis.wayfarerswelcome.boot.BootTiming.Boot;
import navrelis.wayfarerswelcome.boot.BootTiming.Estimate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BootTimingTest {
    @Test
    void openTimeIsTheAwtWindowsFirstFrame() {
        long start = 1_000_000L;
        assertEquals(5_000, BootTiming.openTime(start + 5_000, start, 15_200), "AWT window: its first frame, not Minecraft's main");
        assertEquals(15_200, BootTiming.openTime(-1, start, 15_200), "OpenGL window: now");
        assertEquals(0, BootTiming.openTime(start - 50, start, 15_200), "never before the JVM start");
    }

    @Test
    void saveOverwritesWithoutLeavingATempFile(@TempDir Path tmp) throws Exception {
        Path f = tmp.resolve("sub").resolve("boot_timing.json");
        BootTiming.save(f, List.of(new Boot(1, 2, 3)));
        BootTiming.save(f, List.of(new Boot(5000, 70000, 150000), new Boot(-1, 60000, 120000)));
        assertEquals(List.of(new Boot(5000, 70000, 150000), new Boot(-1, 60000, 120000)), BootTiming.load(f));
        try (var files = Files.list(f.getParent())) {
            assertEquals(List.of("boot_timing.json"), files.map(p -> p.getFileName().toString()).toList());
        }
    }

    /** 1.1.x files: window_ms = preLaunch to hand-over, load_ms = hand-over to loaded; they load as boots opened at 0. */
    @Test
    void oldFilesStillLoad(@TempDir Path tmp) throws Exception {
        Path f = tmp.resolve("boot_timing.json");
        Files.writeString(f, """
                {"boots": [{"window_ms": 54902, "load_ms": 53164}, {"window_ms": 70591, "load_ms": 96465}, {"window_ms": 73889, "load_ms": 80054}]}""");
        List<Boot> boots = BootTiming.load(f);
        assertEquals(new Boot(0, 54902, 54902 + 53164), boots.get(0));
        assertEquals(new Estimate(70591, 80054), BootTiming.estimate(boots));
    }

    @Test
    void anUnreadableFileIsAnEmptyHistory(@TempDir Path tmp) throws Exception {
        Path f = tmp.resolve("boot_timing.json");
        Files.writeString(f, "{\"boots\": [{\"nothing\": 1}]}");
        assertEquals(List.of(), BootTiming.load(f));
        assertNull(BootTiming.estimate(List.of()));
    }

    /** One cold boot (cold file cache, twice as long) does not move the median. */
    @Test
    void theEstimateIsTheMedianOfTheLastBoots() {
        List<Boot> boots = List.of(new Boot(4000, 64000, 144000), new Boot(3000, 66000, 140000), new Boot(9000, 139000, 299000),
                new Boot(4000, 59000, 135000));
        assertEquals(new Estimate(61500, 78000), BootTiming.estimate(boots)); // a: 60/63/130/55 s, b: 80/74/160/76 s
        assertEquals(-1, BootTiming.estimate(List.of(new Boot(-1, 40000, 120000))).a(), "no early window: no early estimate");
        assertEquals(0, BootTiming.estimate(List.of(new Boot(-1, 40000, 120000))).share());
    }

    @Test
    void theEaseIsLinearThenCreepsTowardNinetyPercent() {
        assertEquals(0.5f, BootTiming.ease(0.5f), 1e-6f);
        assertEquals(BootTiming.ease(BootTiming.LINEAR - 1e-4f), BootTiming.ease(BootTiming.LINEAR + 1e-4f), 3e-4f, "no kink");
        float last = 0;
        for (float x = 0; x < 20; x += 0.01f) {
            float y = BootTiming.ease(x);
            assertTrue(y >= last && y <= BootTiming.CAP, x + " -> " + y);
            last = y;
        }
        assertTrue(BootTiming.ease(1) > 0.85f, "at the expected time the part is nearly full");
    }

    /**
     * Synthetic boots slower and faster than the history: the bar only grows, never jumps at the hand-over, stays below
     * the hand-over point in the early window and ends at 1. Minecraft's real progress jumps early and then waits, as in the
     * pack (most listeners finish fast, the model bakery and shaders take the rest).
     */
    @Test
    void theBarIsMonotonicAndContinuousForFastAndSlowBoots() {
        Estimate e = BootTiming.estimate(List.of(new Boot(5000, 70000, 150000), new Boot(5000, 75000, 160000), new Boot(5000, 65000, 145000)));
        for (float speed : new float[] {0.6f, 1f, 1.5f, 2.5f}) {
            long a = (long) (e.a() * speed), b = (long) (e.b() * speed);
            float last = 0;
            for (long t = 0; t <= a; t += 100) {
                float bar = BootTiming.early(t, e);
                assertTrue(bar >= last, "speed " + speed + " early t " + t);
                assertTrue(bar < e.share(), "the early bar never reaches the hand-over point");
                last = bar;
            }
            float atHandover = BootTiming.early(a, e);
            assertEquals(last, BootTiming.game(atHandover, 0, e.b(), 0), 1e-6f, "no jump at the hand-over");
            for (long t = 0; t <= b; t += 100) {
                float real = t < 0.15f * b ? 0 : Math.min(1, 0.8f + t / (float) b * 0.2f);
                float bar = BootTiming.game(atHandover, t, e.b(), real);
                assertTrue(bar >= last - 1e-6f && bar <= 1, "speed " + speed + " game t " + t);
                last = bar;
            }
            assertEquals(1, BootTiming.game(atHandover, b, e.b(), 1), 1e-6f);
        }
    }

    @Test
    void theHandOverWarningShowsShortlyBefore() {
        Estimate e = new Estimate(60000, 80000);
        assertFalse(BootTiming.warn(51000, e));
        assertTrue(BootTiming.warn(52000, e), "8 s before the expected hand-over");
        Estimate quick = new Estimate(20000, 30000);
        assertFalse(BootTiming.warn(11000, quick));
        assertTrue(BootTiming.warn(12000, quick));
        Estimate slow = new Estimate(200000, 80000);
        assertTrue(BootTiming.warn(180000, slow), "always in the last 10 %");
        assertFalse(BootTiming.warn(14000, null));
        assertTrue(BootTiming.warn(15000, null), "without history after 15 s");
    }
}
