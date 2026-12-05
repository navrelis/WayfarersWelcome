package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.nio.file.Path;
import navrelis.wayfarerswelcome.boot.BootTiming;
import navrelis.wayfarerswelcome.content.Content;
import navrelis.wayfarerswelcome.content.Defaults;
import navrelis.wayfarerswelcome.early.SoftBackend;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The early window's software backend draws the boot guide pixel for pixel like the tests' image backend. */
class SoftBackendParityTest {
    /** Sizes whose GUI size is whole (the image backend rounds the GUI size down, the early window rounds it up). */
    private static final int[][] SIZES = {{854, 480}, {800, 600}, {1200, 720}, {1920, 1080}};

    @TempDir
    Path dir;

    @BeforeAll
    static void noBootHistory() throws Exception {
        var history = BootTiming.class.getDeclaredField("history");
        history.setAccessible(true);
        history.set(null, new java.util.ArrayList<long[]>());
    }

    private GuideView view() {
        Path config = dir.resolve("config");
        Defaults.copyIfMissing(config, Defaults.ROOT);
        GuideView v = new GuideView(GuideView.Mode.BOOT, Content.load(config));
        v.setProgress(new LoadProgress(LoadProgress.Stage.EARLY, 0.4f, "Starting mods..."));
        return v;
    }

    @Test
    void samePixelsAsImageBackend() {
        for (int[] size : SIZES) {
            ImageBackend image = new ImageBackend(size[0], size[1], 0);
            SoftBackend soft = new SoftBackend();
            soft.begin(size[0], size[1]);
            assertEquals(image.guiWidth(), soft.guiWidth(), "GUI width at " + size[0] + "x" + size[1]);
            assertEquals(image.guiHeight(), soft.guiHeight(), "GUI height at " + size[0] + "x" + size[1]);
            GuideView v = view();
            image.raster = false;
            for (int i = 0; i < 40; i++) v.render(image, -1, -1, 0.1f); // type out the bubble
            image.raster = true;
            v.render(image, -1, -1, 0); // dt 0: both backends get the same view state
            v.render(soft, -1, -1, 0);
            int[] pixels = soft.pixels();
            int differ = 0;
            String first = null;
            for (int y = 0; y < size[1]; y++) {
                for (int x = 0; x < size[0]; x++) {
                    int expected = image.image.getRGB(x, y) | 0xFF000000, actual = pixels[y * size[0] + x];
                    if (expected != actual && differ++ == 0) {
                        first = x + "," + y + " expected " + Integer.toHexString(expected) + " got " + Integer.toHexString(actual);
                    }
                }
            }
            long drawn = java.util.Arrays.stream(pixels).filter(p -> p != 0xFF000000).count();
            assertTrue(drawn > pixels.length / 2, "the guide covers the frame");
            if (differ > 0) fail(differ + " pixels differ at " + size[0] + "x" + size[1] + ", first " + first);
        }
    }
}
