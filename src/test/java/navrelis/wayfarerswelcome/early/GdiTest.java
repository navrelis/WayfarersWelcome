package navrelis.wayfarerswelcome.early;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.Test;

/** The GDI presenter on memory DCs only: no window is created or shown. */
class GdiTest {
    private static int[] frame(int w, int h) {
        int[] argb = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) argb[y * w + x] = 0xFF000000 | (x * 255 / w) << 16 | (y * 255 / h) << 8 | ((x ^ y) & 0xFF);
        }
        return argb;
    }

    private static void assertFrame(int[] expected, int w, int h, Gdi gdi) {
        for (int[] p : new int[][] {{0, 0}, {w - 1, 0}, {0, h - 1}, {w - 1, h - 1}, {w / 2, h / 3}, {17, 5}}) {
            assertEquals(Integer.toHexString(expected[p[1] * w + p[0]]), Integer.toHexString(gdi.pixel(p[0], p[1])), "pixel " + p[0] + "," + p[1]);
        }
    }

    @Test
    void memoryDcRoundTrip() {
        assumeTrue(System.getProperty("os.name", "").startsWith("Windows") && System.getProperty("os.arch", "").endsWith("64"), "64-bit Windows only");
        try (Gdi source = new Gdi(0L); Gdi target = new Gdi(0L)) {
            int w = 320, h = 200;
            int[] a = frame(w, h);
            assertTrue(source.present(a, w, h));
            assertFrame(a, w, h, source);

            // BitBlt, with the same call present() makes for a window, into a second memory DC
            target.present(new int[w * h], w, h);
            assertTrue(Gdi.bitBlt(target.memoryDc, source.memoryDc, w, h));
            assertFrame(a, w, h, target);

            // a new size makes a new DIB section
            int[] b = frame(97, 433);
            assertTrue(source.present(b, 97, 433));
            assertFrame(b, 97, 433, source);
        }
    }
}
