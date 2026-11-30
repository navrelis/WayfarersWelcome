package navrelis.wayfarerswelcome.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** McBackend's full images: bounded, never closed while drawn, read again after closing, closed exactly once. */
class ImageCacheTest {
    /** A stand-in for a texture: its path and a serial number per read. */
    private record Img(String path, int serial) {}

    private final List<Img> closed = new ArrayList<>();
    private int reads;
    private final ImageCache<Img> cache = new ImageCache<>(3, closed::add);

    private Img draw(String path) {
        return cache.get(path, p -> p.startsWith("missing") ? null : new Img(p, ++reads));
    }

    @Test
    void keepsTheCapByClosingTheLeastRecentlyDrawn() {
        for (int i = 0; i < 5; i++) { // one image per frame, so only the newest is protected at the next start
            cache.startFrame();
            draw("img" + i);
        }
        cache.startFrame();
        assertEquals(3, cache.size());
        assertEquals(List.of("img0", "img1"), closed.stream().map(Img::path).toList());
    }

    @Test
    void drawingAgainMakesAnImageRecent() {
        cache.startFrame();
        draw("a");
        draw("b");
        draw("c");
        cache.startFrame();
        cache.startFrame();
        draw("a"); // a is now the most recent
        draw("d");
        cache.startFrame();
        cache.startFrame();
        assertEquals(List.of("b"), closed.stream().map(Img::path).toList());
    }

    @Test
    void neverClosesDuringAFrameNorWhatTheFrameBeforeDrew() {
        cache.startFrame();
        for (int i = 0; i < 6; i++) draw("page" + i); // one page shows more images than the cap
        assertEquals(6, cache.size(), "nothing is closed during the frame");
        cache.startFrame();
        assertEquals(List.of(), closed, "all six were drawn in the frame before");
        for (int i = 0; i < 6; i++) draw("page" + i);
        cache.startFrame();
        assertEquals(List.of(), closed, "still on screen");
        cache.startFrame(); // a frame that drew none of them
        cache.startFrame();
        assertEquals(3, cache.size());
        assertEquals(3, closed.size());
    }

    @Test
    void aClosedImageIsReadAgainWhenNeeded() {
        cache.startFrame();
        Img first = draw("pic");
        for (int i = 0; i < 4; i++) {
            cache.startFrame();
            draw("other" + i);
        }
        assertEquals(List.of(first), closed);
        Img again = draw("pic");
        assertNotSame(first, again);
        assertEquals("pic", again.path());
        assertSame(again, draw("pic"), "cached again");
    }

    @Test
    void eachImageIsClosedExactlyOnce() {
        for (int round = 0; round < 50; round++) {
            cache.startFrame();
            draw("img" + round % 7);
        }
        for (int i = 0; i < 3; i++) cache.startFrame();
        cache.startFrame();
        assertEquals(reads, closed.size() + cache.size(), "every read image is either cached or closed");
        assertEquals(closed.size(), closed.stream().distinct().count(), "no image closed twice");
    }

    @Test
    void aMissingImageIsKeptAsNullAndNotClosed() {
        cache.startFrame();
        assertNull(draw("missing.png"));
        for (int i = 0; i < 5; i++) {
            cache.startFrame();
            draw("img" + i);
        }
        assertEquals(List.of("img0"), closed.stream().map(Img::path).toList(), "the null entry left without a close call");
    }
}
