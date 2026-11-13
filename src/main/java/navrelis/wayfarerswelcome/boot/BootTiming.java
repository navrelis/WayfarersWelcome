package navrelis.wayfarerswelcome.boot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import navrelis.wayfarerswelcome.content.ConfigDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Measures the boot and keeps the last 3 boots in config/wayfarerswelcome/boot_timing.json. */
public final class BootTiming {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final int KEEP = 3;
    private static final float FALLBACK_EARLY_WEIGHT = 0.4f;

    private static long preLaunch = -1;
    private static long windowCreated = -1;
    private static boolean saved;
    private static List<long[]> history; // {window_ms, load_ms}

    private BootTiming() {}

    public static synchronized void markPreLaunch() {
        if (preLaunch < 0) preLaunch = System.currentTimeMillis();
    }

    public static synchronized void markWindowCreated() {
        if (windowCreated < 0) windowCreated = System.currentTimeMillis();
    }

    public static synchronized void markLoaded() {
        if (saved || preLaunch < 0 || windowCreated < 0) return;
        saved = true;
        List<long[]> boots = new ArrayList<>(history());
        boots.add(new long[] {windowCreated - preLaunch, System.currentTimeMillis() - windowCreated});
        while (boots.size() > KEEP) boots.remove(0);
        history = boots;
        save(file(), boots);
    }

    /** 0..1 for stage 1 from past boots, -1 if no history. */
    public static synchronized float estimateEarlyFraction() {
        if (preLaunch < 0) return -1;
        long avg = average(0);
        if (avg <= 0) return -1;
        return Math.min(0.99f, (System.currentTimeMillis() - preLaunch) / (float) avg);
    }

    /** Share of the combined loading bar that belongs to stage 1 (0.4 without history). */
    public static synchronized float earlyWeight() {
        long w = average(0), l = average(1);
        if (w <= 0 || l <= 0) return FALLBACK_EARLY_WEIGHT;
        return w / (float) (w + l);
    }

    private static long average(int index) {
        List<long[]> boots = history();
        if (boots.isEmpty()) return -1;
        long sum = 0;
        for (long[] b : boots) sum += b[index];
        return sum / boots.size();
    }

    private static List<long[]> history() {
        if (history == null) history = load(file());
        return history;
    }

    private static Path file() {
        return ConfigDir.get().resolve("boot_timing.json");
    }

    static List<long[]> load(Path file) {
        List<long[]> boots = new ArrayList<>();
        if (!Files.isRegularFile(file)) return boots;
        try {
            JsonObject root = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), JsonObject.class);
            for (var e : root.getAsJsonArray("boots")) {
                JsonObject o = e.getAsJsonObject();
                boots.add(new long[] {o.get("window_ms").getAsLong(), o.get("load_ms").getAsLong()});
            }
        } catch (Exception e) {
            LOG.warn("Ignoring unreadable {}: {}", file, e.toString());
            boots.clear();
        }
        return boots;
    }

    static void save(Path file, List<long[]> boots) {
        JsonArray arr = new JsonArray();
        for (long[] b : boots) {
            JsonObject o = new JsonObject();
            o.addProperty("window_ms", b[0]);
            o.addProperty("load_ms", b[1]);
            arr.add(o);
        }
        JsonObject root = new JsonObject();
        root.add("boots", arr);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOG.warn("Could not write {}: {}", file, e.toString());
        }
    }
}
