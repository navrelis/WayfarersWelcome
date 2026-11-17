package navrelis.wayfarerswelcome.render;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DownscaleTest {
    @Test
    void twoByTwoToOneAverages() {
        int[] out = Downscale.area(new int[] {0xFF000000, 0xFFFF0000, 0xFF00FF00, 0xFFFFFFFF}, 2, 2, 1, 1);
        // channels: r (0+255+0+255)/4, g (0+0+255+255)/4, b (0+0+0+255)/4, rounded half up
        assertArrayEquals(new int[] {0xFF000000 | 128 << 16 | 128 << 8 | 64}, out);
    }

    @Test
    void transparentPixelsDoNotDarkenTheColour() {
        int[] out = Downscale.area(new int[] {0xFFFF0000, 0x00000000}, 2, 1, 1, 1);
        assertEquals(1, out.length);
        assertEquals(128, out[0] >>> 24); // half alpha
        assertEquals(0xFF0000, out[0] & 0xFFFFFF); // pure red, not (127,0,0)
    }

    @Test
    void nonIntegerRatioConservesWeight() {
        // 3 -> 2: every output pixel covers 1.5 source pixels; a flat image stays flat and a bright pixel keeps its mass
        int[] flat = Downscale.area(new int[] {0xFF646464, 0xFF646464, 0xFF646464}, 3, 1, 2, 1);
        assertArrayEquals(new int[] {0xFF646464, 0xFF646464}, flat);
        int[] out = Downscale.area(new int[] {0xFF000000, 0xFFFFFFFF, 0xFF000000}, 3, 1, 2, 1);
        int a = out[0] & 0xFF, b = out[1] & 0xFF; // each output covers 1.5 source pixels, half of the white one: 255 * 0.5 / 1.5
        assertEquals(85, a);
        assertEquals(85, b);
        assertEquals(255, Math.round((a + b) * 1.5)); // the white pixel's mass is conserved
    }

    @Test
    void sameSizeIsACopy() {
        int[] src = {0x80112233, 0xFF445566};
        int[] out = Downscale.area(src, 2, 1, 2, 1);
        assertArrayEquals(src, out);
        assertNotSame(src, out);
    }

    @Test
    void illegalSizesAreRejected() {
        int[] px = new int[4];
        assertThrows(IllegalArgumentException.class, () -> Downscale.area(px, 2, 2, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> Downscale.area(px, 2, 2, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> Downscale.area(px, 2, 2, 3, 2));
        assertThrows(IllegalArgumentException.class, () -> Downscale.area(px, 2, 2, 2, 3));
        assertThrows(IllegalArgumentException.class, () -> Downscale.resample(px, 2, 2, 0, 3));
    }

    @Test
    void growingInterpolatesBetweenPixelCentres() {
        // 2 -> 4: output centres at source x 0.25 - 0.5 (clamped to 0), 0.25, 0.75, 1.25 (clamped to 1)
        int[] out = Downscale.resample(new int[] {0xFF000000, 0xFFC8C8C8}, 2, 1, 4, 1);
        assertArrayEquals(new int[] {0, 50, 150, 200}, java.util.Arrays.stream(out).map(p -> p & 0xFF).toArray());
        for (int p : out) assertEquals(0xFF, p >>> 24);
    }

    @Test
    void eachAxisPicksItsOwnFilter() {
        // 2x2 -> 4x1: x grows (bilinear), y shrinks (area: the average of both rows)
        int[] out = Downscale.resample(new int[] {0xFF000000, 0xFF000000, 0xFFC8C8C8, 0xFFC8C8C8}, 2, 2, 4, 1);
        for (int p : out) assertEquals(100, p & 0xFF);
        // a flat image stays flat at any size
        int[] flat = Downscale.resample(new int[] {0x80336699, 0x80336699, 0x80336699, 0x80336699}, 2, 2, 7, 3);
        for (int p : flat) assertEquals(0x80336699, p);
    }

    @Test
    void growingKeepsTransparentNeighboursFromDarkening() {
        int[] out = Downscale.resample(new int[] {0xFFFF0000, 0x00000000}, 2, 1, 4, 1);
        assertEquals(0xFFFF0000, out[0]);
        assertEquals(0xFF0000, out[1] & 0xFFFFFF); // part transparent but still pure red
        assertEquals(0, out[3]);
    }
}
