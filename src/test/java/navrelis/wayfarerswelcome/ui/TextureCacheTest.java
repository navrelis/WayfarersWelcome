package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.Map;
import navrelis.wayfarerswelcome.early.SoftBackend;
import org.junit.jupiter.api.Test;

/**
 * Fluid CSS sizes give a new text atlas with every window width: resizing the window from 800 to 2560 px in 1 px steps must not
 * grow the keyed textures of the backend, the face's strikes and atlases nor the fonts without limit, and text drawn after its size
 * was dropped must look as before.
 */
class TextureCacheTest {
    private static final String TEXT = "Wayfarer's Welcome guides you through the first nights.";

    private static Object field(Object o, String name) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(o);
    }

    private static int size(Object o, String name) throws Exception {
        Object v = field(o, name);
        return v instanceof Lru<?, ?> lru ? lru.size() : ((Map<?, ?>) v).size();
    }

    /** The frame after drawing TEXT with f. */
    private static int[] frame(SoftBackend b, Font f) {
        b.begin(1200, 200);
        f.draw(b, TEXT, 10, 20, 0xFFFFFFFF, true);
        return b.pixels().clone();
    }

    @Test
    void resizingKeepsTheCachesBounded() throws Exception {
        Face face = Face.load(Assets.FONT_ROOT + "body/body");
        assertNotNull(face);
        SoftBackend backend = new SoftBackend();
        Font first = face.font(24, 36, 1);
        int[] before = frame(backend, first);
        int maxKeyed = 0, maxStrikes = 0, maxAtlases = 0;
        for (int width = 800; width <= 2560; width++) {
            float size = width / 40f; // 20 .. 64 CSS px: 176 different quarter px atlases
            frame(backend, face.font(size, size * 1.5f, 1));
            maxKeyed = Math.max(maxKeyed, size(backend, "keyed"));
            maxStrikes = Math.max(maxStrikes, size(face, "strikes"));
            maxAtlases = Math.max(maxAtlases, size(face, "atlases"));
        }
        assertTrue(maxKeyed <= 64, "keyed textures " + maxKeyed);
        assertTrue(maxStrikes <= 32, "strikes " + maxStrikes);
        assertTrue(maxAtlases <= 32, "atlases " + maxAtlases);
        assertTrue(maxKeyed == 64 && maxAtlases == 32, "the sweep fills the caches");

        Font again = face.font(24, 36, 1);
        assertNotSame(first, again, "the size was dropped and made again");
        assertArrayEquals(before, frame(backend, again), "text after eviction looks as before");
        assertArrayEquals(before, frame(new SoftBackend(), again), "and as on a fresh backend");
    }

    @Test
    void fontsOfTheSiteStayBounded() throws Exception {
        Assets a = Assets.get();
        for (int width = 800; width <= 2560; width += 7) {
            float size = width / 40f;
            a.body(size, size * 1.5f, 1);
            assertTrue(size(a, "fonts") <= 48, "fonts " + size(a, "fonts"));
        }
    }
}
