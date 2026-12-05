package navrelis.wayfarerswelcome.boot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.function.LongSupplier;
import navrelis.wayfarerswelcome.content.ConfigDir;
import navrelis.wayfarerswelcome.early.EarlyWindow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Times the boot and keeps the last boots in config/wayfarerswelcome/boot_timing.json: per boot the ms from the JVM start to
 * the early window's first frame ("open", -1 without an early window), to the hand-over to the game window, and to loaded.
 *
 * The loading bar is one bar from the early window's first frame to loaded. Its early part is time-based: the median of the
 * last boots' open-to-hand-over times, linear and then easing toward 90 % of that part, so it never reaches the hand-over
 * point before the hand-over. The game window's part starts where the bar stood at the hand-over and fills the rest with the
 * larger of Minecraft's real reload progress and the same eased time estimate (median hand-over-to-loaded). Both parts only
 * move forward; the view keeps the bar from going back on top of that.
 */
public final class BootTiming {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    static final int KEEP = 5;
    /** The eased time estimate is linear up to LINEAR of its range and then creeps toward CAP, never past it. */
    static final float LINEAR = 0.75f, CAP = 0.9f;
    /** The hand-over warning shows from WARN_LEAD ms before the expected hand-over, and always in its last 10 %. */
    static final long WARN_LEAD = 8000, WARN_NO_HISTORY = 15000;
    static final float WARN_SHARE = 0.9f;

    /** One boot in ms since the JVM start; open = -1 when no early window showed. */
    record Boot(long open, long handover, long loaded) {}

    /** Medians over the history: a = open to hand-over (-1 when no boot had an early window), b = hand-over to loaded. */
    record Estimate(long a, long b) {
        /** The early window's share of the bar. */
        float share() {
            return a > 0 ? a / (float) (a + b) : 0;
        }
    }

    private static final long START = ProcessHandle.current().info().startInstant().map(Instant::toEpochMilli).orElse(System.currentTimeMillis());
    /** ms since the JVM start; tests replace it. */
    static LongSupplier clock = () -> System.currentTimeMillis() - START;

    private static long open = -1, handover = -1, firstFrame = -1;
    private static boolean saved;
    private static List<Boot> history;

    private BootTiming() {}

    /** Kept for EarlyLaunch: the boot is timed from the JVM start, which is earlier and does not depend on the hook. */
    public static void markPreLaunch() {}

    /**
     * The early window's first frame; the first {@link #estimateEarlyFraction} call marks it too. With the AWT window
     * (opened by the language adapter, long before this runs at Minecraft's main) its recorded first frame counts.
     */
    public static synchronized void markOpen() {
        if (open < 0) open = openTime(EarlyWindow.awtShownAt(), START, clock.getAsLong());
    }

    /** ms since the JVM start: the AWT window's first frame (wall-clock ms, -1 if none) if it showed, else now. */
    static long openTime(long awtShownEpochMillis, long jvmStartEpochMillis, long now) {
        return awtShownEpochMillis >= 0 ? Math.max(0, awtShownEpochMillis - jvmStartEpochMillis) : now;
    }

    /** The game window takes over (the early window's hand-over, else the boot overlay's creation). */
    public static synchronized void markWindowCreated() {
        if (handover < 0) handover = clock.getAsLong();
    }

    /** The boot guide's first frame in the game window (only logged). */
    public static synchronized void markFirstFrame() {
        if (firstFrame < 0) firstFrame = clock.getAsLong();
    }

    public static synchronized void markLoaded() {
        if (saved || handover < 0) return;
        saved = true;
        long loaded = clock.getAsLong();
        LOG.info("Boot timing (s after the JVM start): early window {}, game window {}, boot guide in the game window {}, loaded {}",
                seconds(open), seconds(handover), seconds(firstFrame), seconds(loaded));
        List<Boot> boots = new ArrayList<>(history());
        boots.add(new Boot(open, handover, loaded));
        while (boots.size() > KEEP) boots.remove(0);
        history = boots;
        save(file(), boots);
    }

    private static String seconds(long ms) {
        return ms < 0 ? "-" : String.format(java.util.Locale.ROOT, "%.1f", ms / 1000.0);
    }

    /** The whole bar's fraction (0..1) for the early window from past boots, -1 without history. Marks the window open. */
    public static synchronized float estimateEarlyFraction() {
        markOpen();
        Estimate e = estimate(history());
        if (e == null || e.a() <= 0) return -1;
        return early(clock.getAsLong() - open, e);
    }

    /** The whole bar's fraction in the game window for Minecraft's real reload progress (0..1). */
    public static synchronized float gameFraction(float real) {
        if (handover < 0) return Math.max(0, Math.min(1, real));
        Estimate e = estimate(history());
        float atHandover = e != null && e.a() > 0 && open >= 0 ? early(handover - open, e) : 0;
        return game(atHandover, clock.getAsLong() - handover, e == null ? -1 : e.b(), real);
    }

    /** True in the early window from shortly before the expected hand-over (after 15 s without history). */
    public static synchronized boolean warnHandover() {
        return open >= 0 && handover < 0 && warn(clock.getAsLong() - open, estimate(history()));
    }

    // ---- the estimator (pure, for tests) ----

    /** Linear up to LINEAR, then easing toward CAP with the same slope at the joint; never above CAP. */
    static float ease(float x) {
        if (x <= LINEAR) return Math.max(0, x);
        float room = CAP - LINEAR;
        return LINEAR + room * (1 - (float) Math.exp(-(x - LINEAR) / room));
    }

    static float early(long sinceOpen, Estimate e) {
        return e.share() * ease(sinceOpen / (float) e.a());
    }

    static float game(float atHandover, long sinceHandover, long b, float real) {
        float time = b > 0 ? ease(sinceHandover / (float) b) : 0;
        return atHandover + (1 - atHandover) * Math.max(time, Math.max(0, Math.min(1, real)));
    }

    static boolean warn(long sinceOpen, Estimate e) {
        if (e == null || e.a() <= 0) return sinceOpen >= WARN_NO_HISTORY;
        return sinceOpen >= Math.min(e.a() - WARN_LEAD, (long) (WARN_SHARE * e.a()));
    }

    /** Medians of the boots, null without any. */
    static Estimate estimate(List<Boot> boots) {
        List<Long> a = new ArrayList<>(), b = new ArrayList<>();
        for (Boot boot : boots) {
            if (boot.open() >= 0 && boot.handover() > boot.open()) a.add(boot.handover() - boot.open());
            if (boot.loaded() > boot.handover()) b.add(boot.loaded() - boot.handover());
        }
        if (b.isEmpty()) return null;
        return new Estimate(a.isEmpty() ? -1 : median(a), median(b));
    }

    private static long median(List<Long> values) {
        List<Long> v = new ArrayList<>(values);
        v.sort(null);
        int n = v.size();
        return n % 2 == 1 ? v.get(n / 2) : (v.get(n / 2 - 1) + v.get(n / 2)) / 2;
    }

    // ---- the file ----

    private static List<Boot> history() {
        if (history == null) history = load(file());
        return history;
    }

    private static Path file() {
        return ConfigDir.get().resolve("boot_timing.json");
    }

    /** Old files ({window_ms, load_ms}, timed from preLaunch to the hand-over and on to loaded) load as open 0. */
    static List<Boot> load(Path file) {
        List<Boot> boots = new ArrayList<>();
        if (!Files.isRegularFile(file)) return boots;
        try {
            JsonObject root = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), JsonObject.class);
            for (var e : root.getAsJsonArray("boots")) {
                JsonObject o = e.getAsJsonObject();
                if (o.has("handover_ms")) {
                    boots.add(new Boot(o.has("open_ms") ? o.get("open_ms").getAsLong() : -1, o.get("handover_ms").getAsLong(), o.get("loaded_ms").getAsLong()));
                } else {
                    long window = o.get("window_ms").getAsLong();
                    boots.add(new Boot(0, window, window + o.get("load_ms").getAsLong()));
                }
            }
        } catch (Exception e) {
            LOG.warn("Ignoring unreadable {}: {}", file, e.toString());
            boots.clear();
        }
        return boots;
    }

    static void save(Path file, List<Boot> boots) {
        JsonArray arr = new JsonArray();
        for (Boot b : boots) {
            JsonObject o = new JsonObject();
            o.addProperty("open_ms", b.open());
            o.addProperty("handover_ms", b.handover());
            o.addProperty("loaded_ms", b.loaded());
            arr.add(o);
        }
        JsonObject root = new JsonObject();
        root.add("boots", arr);
        try {
            ConfigDir.writeAtomic(file, GSON.toJson(root));
        } catch (IOException e) {
            LOG.warn("Could not write {}: {}", file, e.toString());
        }
    }
}
