package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.util.List;
import navrelis.wayfarerswelcome.render.RenderBackend;
import org.junit.jupiter.api.Test;

/** Wiki images drawn smaller than their pixels are area-averaged, not sampled. */
class WikiImageScaleTest {
    private static final String STRIPE = "/stripe-test.png";

    /** 16x4 white image with a one pixel black stripe at x = 4: nearest sampling at half size reads only odd columns and drops it. */
    private static BufferedImage stripe() {
        BufferedImage img = new BufferedImage(16, 4, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 16; x++) img.setRGB(x, y, x == 4 ? 0xFF000000 : 0xFFFFFFFF);
        }
        return img;
    }

    private static ImageBackend backend() {
        ImageBackend b = new ImageBackend(200, 100, 0);
        b.register(STRIPE, stripe());
        b.fill(0, 0, b.width, b.height, 0xFFFFFFFF);
        return b;
    }

    /** Draws the image through WikiLayout at the given width in screen pixels (height 4/16 of it). */
    private static ImageBackend drawn(int screenW, int screenH) {
        ImageBackend b = backend();
        WikiLayout l = new WikiLayout(WikiLayoutTest.INDEX.document("guide-basics"), WikiLayoutTest.INDEX, WikiTheme.site());
        l.ops.add(new WikiLayout.ImageOp(STRIPE, 0, 0, screenW / (float) b.scale, screenH / (float) b.scale));
        l.draw(b, 0, 0, 0, b.height, null);
        return b;
    }

    @Test
    void halfSizeKeepsTheStripe() {
        ImageBackend b = drawn(8, 2);
        for (int y = 0; y < 2; y++) {
            int dark = 0;
            for (int x = 0; x < 8; x++) {
                if ((b.image.getRGB(x, y) & 0xFF) < 250) dark++;
            }
            assertEquals(1, dark, "row " + y + " keeps one blended column");
        }
        assertEquals(0xFF, b.image.getRGB(0, 0) & 0xFF, "the rest stays white");
        int stripe = b.image.getRGB(2, 0) & 0xFF; // source columns 4 (black) and 5 (white) average into output column 2
        assertTrue(Math.abs(stripe - 128) <= 1, "blended half way, was " + stripe);
    }

    @Test
    void oddRatioBlendsInsteadOfDropping() {
        ImageBackend b = drawn(7, 2); // 16 -> 7: every output pixel covers 2.29 source pixels
        int min = 255;
        for (int x = 0; x < 7; x++) min = Math.min(min, b.image.getRGB(x, 0) & 0xFF);
        assertTrue(min < 200, "stripe is visible, min " + min);
        assertTrue(min > 0, "and blended, min " + min);
    }

    @Test
    void sameSizeGivesTheFullTextureAnyOtherSizeIsResampled() {
        ImageBackend b = backend();
        RenderBackend.Texture full = b.texture(STRIPE);
        assertSame(full, b.texture(STRIPE, 16, 4));
        RenderBackend.Texture big = b.texture(STRIPE, 40, 40);
        assertEquals(40, big.width());
        assertEquals(40, big.height());
        RenderBackend.Texture half = b.texture(STRIPE, 8, 2);
        assertEquals(8, half.width());
        assertEquals(2, half.height());
        assertSame(half, b.texture(STRIPE, 8, 2));
    }

    @Test
    void lruBoundKeepsTheRecentOnes() {
        ImageBackend b = backend();
        RenderBackend.Texture first = b.texture(STRIPE, 2, 2);
        for (int w = 3; w <= 16; w++) {
            for (int h = 1; h <= 4; h++) if (w < 16 || h < 4) b.texture(STRIPE, w, h);
        }
        // far more than 48 sizes were made; the first one was evicted, a fresh request builds a new one of the same size
        RenderBackend.Texture again = b.texture(STRIPE, 2, 2);
        assertEquals(2, again.width());
        assertEquals(List.of(), b.problems);
        assertTrue(first != again);
    }
}
