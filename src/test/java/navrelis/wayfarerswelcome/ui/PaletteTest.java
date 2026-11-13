package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

class PaletteTest {
    @Test
    void rgbIgnoresAlphaAndScalesToUnitRange() {
        assertArrayEquals(new float[] {0x1B / 255f, 0x23 / 255f, 0x40 / 255f}, Palette.rgb(Palette.NAVY), 0f);
        assertArrayEquals(new float[] {1f, 1f, 1f}, Palette.rgb(0xFFFFFFFF), 0f);
        assertArrayEquals(new float[] {0f, 0f, 0f}, Palette.rgb(0x00000000), 0f);
    }
}
