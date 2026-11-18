package navrelis.wayfarerswelcome.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/** A cache of at most cap entries that drops the least recently used one; safe for several threads (make runs under the lock). */
final class Lru<K, V> {
    private final Map<K, V> map;

    Lru(int cap) {
        map = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > cap;
            }
        };
    }

    /** The value of key, made (and cached) if it is missing or was dropped. */
    synchronized V get(K key, Function<K, V> make) {
        V v = map.get(key);
        if (v == null) {
            v = make.apply(key);
            map.put(key, v);
        }
        return v;
    }

    synchronized int size() {
        return map.size();
    }
}
