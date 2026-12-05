package navrelis.wayfarerswelcome.content;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.ByteArrayInputStream;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * How a modpack brands the guide, read once per run from config/wayfarerswelcome/ (welcome.json plus the files in
 * branding/, mascot/ and wiki/). Every setting defaults to Nytheria's look; a missing file or key is the default silently,
 * a broken one the default with one warning naming it. Never from a resource pack: the early window needs it first.
 *
 * @param dir the config folder (null: none, only defaults)
 * @param icons the valid branding/icon_*.png files, small first; empty: the jar's window icons
 * @param logo the header brand mark, as a {@code RenderBackend.texture} path ("config:..." or the jar default)
 * @param wordmark the image right of the logo, or null: draw {@code packName} as text there (custom logo, no wordmark)
 * @param wordmarkAspect the wordmark image's width / height (0 without an image)
 * @param mascotJson mascot/mascot.json when {@code mascot} is CUSTOM, else null; voices likewise, null when missing
 * @param wikiDir wiki/ when {@code wiki} is CUSTOM, else null
 * @param colors named colour overrides (ARGB), only the names in {@link #COLOR_NAMES}
 */
public record Branding(Path dir, String windowTitle, String packName, List<Path> icons, String logo, String wordmark, float wordmarkAspect, Mascot mascot,
        Path mascotDir, Path mascotJson, Path voiceGreeting, Path voiceReady, Wiki wiki, Path wikiDir, Map<String, Integer> colors) {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    public static final String DEFAULT_TITLE = "Nytheria";
    /** The jar's header images (the Nytheria N in its gold frame, and the "Nytheria" wordmark). */
    public static final String DEFAULT_LOGO = "/assets/wayfarerswelcome/textures/brand_mark.png",
            DEFAULT_WORDMARK = "/assets/wayfarerswelcome/textures/wordmark.png";
    /** The default wordmark's width / height (319 x 59 px). */
    public static final float DEFAULT_WORDMARK_ASPECT = 319 / 59f;
    /** A {@code RenderBackend.texture} path with this prefix is a file under the config folder. */
    public static final String CONFIG_PREFIX = "config:";
    public static final List<Integer> ICON_SIZES = List.of(16, 32, 48, 128);
    /** The colour names welcome.json's "colors" may set (what each colours: ui/WikiTheme); any other name is ignored with a warning. */
    public static final Set<String> COLOR_NAMES = Set.of("background", "background_alt", "background_deep", "surface", "surface_raised", "surface_high", "line",
            "text", "text_soft", "text_muted", "heading", "link", "accent", "ember", "quote");
    static final int MAX_IMAGE_PX = 1024;
    static final long MAX_IMAGE_BYTES = 4L * 1024 * 1024;
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'};

    private static volatile Branding current;

    public enum Mascot { WAYFARER, NONE, CUSTOM }

    public enum Wiki { BUNDLED, NONE, CUSTOM }

    public Branding {
        icons = List.copyOf(icons);
        colors = Map.copyOf(colors);
    }

    /** This run's branding, read on first use (after copying the defaults if the config folder is new). */
    public static Branding get() {
        Branding b = current;
        return b != null ? b : reload();
    }

    /** Reads the config folder again. */
    public static synchronized Branding reload() {
        Path dir;
        try {
            dir = ConfigDir.get();
            Defaults.copyIfMissing(dir, Defaults.ROOT);
        } catch (Throwable t) { // no Fabric loader (tests, tools): Nytheria's defaults
            LOG.debug("No config folder for the branding, using the defaults", t);
            return current = defaults();
        }
        return reload(dir);
    }

    /** Reads the branding from this folder and makes it this run's. */
    public static synchronized Branding reload(Path dir) {
        return current = load(dir);
    }

    public static Branding defaults() {
        return new Branding(null, DEFAULT_TITLE, DEFAULT_TITLE, List.of(), DEFAULT_LOGO, DEFAULT_WORDMARK, DEFAULT_WORDMARK_ASPECT, Mascot.WAYFARER, null, null, null, null,
                Wiki.BUNDLED, null, Map.of());
    }

    /** The branding in this config folder; never throws. */
    public static Branding load(Path dir) {
        Path file = dir.resolve("welcome.json");
        JsonObject o = new JsonObject();
        if (Files.isRegularFile(file)) {
            try {
                o = JsonParser.parseString(Content.read(file)).getAsJsonObject();
            } catch (Exception e) {
                LOG.warn("Ignoring unreadable {} for the branding: {}", file, e.toString());
            }
        }
        String packName = WelcomeConfig.load(file).variables().getOrDefault("pack_name", DEFAULT_TITLE);
        if (packName.isBlank()) packName = DEFAULT_TITLE;
        String title = string(o, "window_title", file);
        if (title == null || title.isBlank()) title = packName;

        List<Path> icons = new ArrayList<>();
        for (int size : ICON_SIZES) {
            Path icon = image(dir, "branding/icon_" + size + ".png");
            if (icon != null) icons.add(icon);
        }
        Path logoFile = image(dir, "branding/logo.png"), wordmarkFile = image(dir, "branding/wordmark.png");
        String logo = logoFile != null ? CONFIG_PREFIX + "branding/logo.png" : DEFAULT_LOGO;
        String wordmark = wordmarkFile != null ? CONFIG_PREFIX + "branding/wordmark.png" : logoFile != null ? null : DEFAULT_WORDMARK;
        float aspect = wordmarkFile != null ? aspect(wordmarkFile) : wordmark != null ? DEFAULT_WORDMARK_ASPECT : 0;

        Mascot mascot = mode(o, "mascot", Mascot.class, Mascot.WAYFARER, file);
        Path mascotDir = null, mascotJson = null, greeting = null, ready = null;
        if (mascot == Mascot.CUSTOM) {
            mascotDir = dir.resolve("mascot");
            mascotJson = mascotDir.resolve("mascot.json");
            if (!Files.isRegularFile(mascotJson)) {
                LOG.warn("\"mascot\": \"custom\" but {} is missing, showing no mascot", mascotJson);
                mascot = Mascot.NONE;
                mascotDir = mascotJson = null;
            } else {
                greeting = existing(mascotDir.resolve("voice_greeting.wav"));
                ready = existing(mascotDir.resolve("voice_ready.wav"));
            }
        }

        Wiki wiki = mode(o, "wiki", Wiki.class, Wiki.BUNDLED, file);
        Path wikiDir = null;
        if (wiki == Wiki.CUSTOM) {
            wikiDir = dir.resolve("wiki");
            if (!Files.isDirectory(wikiDir)) {
                LOG.warn("\"wiki\": \"custom\" but {} is missing, showing no wiki", wikiDir);
                wiki = Wiki.NONE;
                wikiDir = null;
            }
        }
        return new Branding(dir, title, packName, icons, logo, wordmark, aspect, mascot, mascotDir, mascotJson, greeting, ready, wiki, wikiDir, colors(o, file));
    }

    /** A colour override from "colors", or the fallback. */
    public int color(String name, int fallback) {
        return colors.getOrDefault(name, fallback);
    }

    /** The icon files' bytes, small first (unreadable ones skipped). */
    public List<byte[]> iconPngs() {
        List<byte[]> out = new ArrayList<>();
        for (Path p : icons) {
            try {
                out.add(Files.readAllBytes(p));
            } catch (Exception e) {
                LOG.warn("Could not read the window icon {}: {}", p, e.toString());
            }
        }
        return out;
    }

    /**
     * A "config:" texture path's file under this run's config folder, or null for a classpath path, no folder, or a path
     * that would leave the folder (absolute, a drive or other colon, ".." past the top): pack files name these paths.
     */
    public static Path configFile(String path) {
        if (!path.startsWith(CONFIG_PREFIX)) return null;
        Path dir = get().dir();
        String rel = path.substring(CONFIG_PREFIX.length());
        if (dir == null || rel.isEmpty() || rel.indexOf(':') >= 0 || rel.startsWith("/") || rel.startsWith("\\")) return null;
        try {
            Path root = dir.toAbsolutePath().normalize(), file = root.resolve(rel).normalize();
            return !Path.of(rel).isAbsolute() && file.startsWith(root) && !file.equals(root) ? file : null;
        } catch (java.nio.file.InvalidPathException e) {
            return null;
        }
    }

    /** A string key: null when missing; a warning and null when not a string. */
    private static String string(JsonObject o, String key, Path file) {
        JsonElement e = o.get(key);
        if (e == null) return null;
        if (e instanceof JsonPrimitive p && p.isString()) return p.getAsString();
        LOG.warn("Ignoring the value of \"{}\" in {}: not a string, using the default", key, file);
        return null;
    }

    private static <E extends Enum<E>> E mode(JsonObject o, String key, Class<E> type, E fallback, Path file) {
        String s = string(o, key, file);
        if (s == null) return fallback;
        try {
            return Enum.valueOf(type, s.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            LOG.warn("Ignoring \"{}\": \"{}\" in {}: not one of {}, using the default", key, s, file, List.of(type.getEnumConstants()));
            return fallback;
        }
    }

    private static Map<String, Integer> colors(JsonObject o, Path file) {
        Map<String, Integer> out = new LinkedHashMap<>();
        JsonElement e = o.get("colors");
        if (e == null) return out;
        if (!(e instanceof JsonObject co)) {
            LOG.warn("Ignoring \"colors\" in {}: not an object", file);
            return out;
        }
        List<String> unknown = new ArrayList<>();
        for (Map.Entry<String, JsonElement> c : co.entrySet()) {
            if (!COLOR_NAMES.contains(c.getKey())) {
                unknown.add(c.getKey());
                continue;
            }
            Integer argb = c.getValue() instanceof JsonPrimitive p && p.isString() ? parseColor(p.getAsString()) : null;
            if (argb == null) LOG.warn("Ignoring colour \"{}\" in {}: not \"#RRGGBB\" or \"#AARRGGBB\"", c.getKey(), file);
            else out.put(c.getKey(), argb);
        }
        if (!unknown.isEmpty()) LOG.warn("Ignoring unknown colour names in {}: {}", file, unknown);
        return out;
    }

    /** "#RRGGBB" (opaque) or "#AARRGGBB" as ARGB, else null. */
    static Integer parseColor(String s) {
        if (s == null || !s.startsWith("#") || (s.length() != 7 && s.length() != 9)) return null;
        for (int i = 1; i < s.length(); i++) if (Character.digit(s.charAt(i), 16) < 0) return null;
        int v = (int) Long.parseLong(s.substring(1), 16);
        return s.length() == 7 ? 0xFF000000 | v : v;
    }

    private static Path existing(Path p) {
        return Files.isRegularFile(p) ? p : null;
    }

    /** The file if it is a valid PNG (at most 4 MB and 1024 x 1024 px, decodes); null if missing (silently) or invalid (warning). */
    public static Path image(Path dir, String name) {
        Path p = dir.resolve(name);
        if (!Files.isRegularFile(p)) return null;
        String problem;
        try {
            problem = imageProblem(p);
        } catch (Exception e) {
            problem = "unreadable (" + e + ")";
        }
        if (problem == null) return p;
        LOG.warn("Ignoring {}: {}, using the default", p, problem);
        return null;
    }

    private static String imageProblem(Path p) throws Exception {
        if (Files.size(p) > MAX_IMAGE_BYTES) return "larger than 4 MB";
        byte[] png = Files.readAllBytes(p);
        if (png.length < 24) return "not a PNG";
        for (int i = 0; i < PNG_SIGNATURE.length; i++) if (png[i] != PNG_SIGNATURE[i]) return "not a PNG";
        int w = readInt(png, 16), h = readInt(png, 20); // IHDR, checked before decoding
        if (w <= 0 || h <= 0 || w > MAX_IMAGE_PX || h > MAX_IMAGE_PX) return w + " x " + h + " px, at most " + MAX_IMAGE_PX + " x " + MAX_IMAGE_PX;
        BufferedImage img = ImageIO.read(new ByteArrayInputStream(png));
        return img == null ? "not a readable PNG" : null;
    }

    /** A valid PNG's width / height from its IHDR. */
    private static float aspect(Path png) {
        try (var in = Files.newInputStream(png)) {
            byte[] head = in.readNBytes(24);
            return (float) readInt(head, 16) / readInt(head, 20);
        } catch (Exception e) {
            return DEFAULT_WORDMARK_ASPECT;
        }
    }

    private static int readInt(byte[] b, int at) {
        return (b[at] & 0xFF) << 24 | (b[at + 1] & 0xFF) << 16 | (b[at + 2] & 0xFF) << 8 | b[at + 3] & 0xFF;
    }
}
