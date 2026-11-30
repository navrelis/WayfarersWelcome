package navrelis.wayfarerswelcome.render;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Full-size images of a backend by path, least recently drawn first. Past cap, the eldest are closed when a frame starts,
 * never during one (a quad of this frame may still be batched), and never one drawn in the frame before (it is on screen
 * and would be read again at once). A closed image is read again the next time it is asked for. A path that could not be
 * read is kept as null. One thread only (the render thread).
 */
public final class ImageCache<V> {
    private static final class Entry<V> {
        final V value;
        long drawn;

        Entry(V value, long drawn) {
            this.value = value;
            this.drawn = drawn;
        }
    }

    private final int cap;
    private final Consumer<V> close;
    private final Map<String, Entry<V>> map = new LinkedHashMap<>(16, 0.75f, true);
    private long frame;

    public ImageCache(int cap, Consumer<V> close) {
        this.cap = cap;
        this.close = close;
    }

    /** The image at path, read (and cached) if it is missing or was closed; null if it cannot be read. */
    public V get(String path, Function<String, V> read) {
        Entry<V> e = map.get(path);
        if (e == null) {
            e = new Entry<>(read.apply(path), frame);
            map.put(path, e);
        }
        e.drawn = frame;
        return e.value;
    }

    /** A frame starts: closes the least recently drawn images past cap that were not drawn in the frame before. */
    public void startFrame() {
        frame++;
        Iterator<Entry<V>> it = map.values().iterator();
        while (map.size() > cap && it.hasNext()) {
            Entry<V> e = it.next();
            if (e.drawn >= frame - 1) return; // drawn order: every later entry was drawn in the frame before too
            it.remove();
            if (e.value != null) close.accept(e.value);
        }
    }

    public int size() {
        return map.size();
    }
}
