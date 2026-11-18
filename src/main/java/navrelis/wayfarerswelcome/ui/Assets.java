package navrelis.wayfarerswelcome.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import navrelis.wayfarerswelcome.render.RenderBackend;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The guide's art descriptions, read from the jar. Every missing file falls back to plain fills (logged once). */
final class Assets {
    static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    static final String ROOT = "/assets/wayfarerswelcome/";
    /** Outside assets/: Minecraft would parse font/*.json there as a vanilla font definition. */
    static final String FONT_ROOT = "/wayfarerswelcome/font/";
    /** The site's body text (style.css: 400 1.0625rem/1.68 Inter), CSS px. */
    static final float BODY_SIZE = 17, BODY_LINE = 1.68f;
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();
    private static Assets instance;

    final Font font;
    private final Map<String, Optional<Face>> faces = new ConcurrentHashMap<>();
    /** The fonts in use (each holds its face's atlas pixels); like the face's strikes, the least recently used go. */
    private final Lru<String, Font> fonts = new Lru<>(48);
    final Map<String, Sprite> sprites = new HashMap<>();
    final Mascot mascot;

    /**
     * The website's display faces (Archivo): page title, section and subsection headings, navigation, small uppercase labels;
     * default size and line height (style.css: .page-title at a 1280 px wide window, .prose h2/h3, .hub-nav a, .toc-title).
     */
    enum Display {
        TITLE(60.8f, 1.02f), H2(31.2f, 1.15f), H3(20.48f, 1.15f), NAV(15.2f, 1.2f), LABEL(11.84f, 1.4f);

        final float size, line;

        Display(float size, float line) {
            this.size = size;
            this.line = line;
        }
    }

    record Sprite(String path, int[] slice) {}

    record Anim(List<String> frames, int[] ms, boolean loop) {}

    record Mascot(int frameW, int frameH, Map<String, int[]> frames, Map<String, Anim> anims) {}

    static synchronized Assets get() {
        if (instance == null) instance = new Assets();
        return instance;
    }

    private Assets() {
        font = Font.load(json(FONT_ROOT + "glyphs.json"));
        JsonObject gui = json("textures/gui/gui.json");
        if (gui != null && gui.get("sprites") instanceof JsonObject all) {
            for (Map.Entry<String, JsonElement> e : all.entrySet()) {
                try {
                    JsonObject o = e.getValue().getAsJsonObject();
                    int[] slice = null;
                    if (o.get("slice") instanceof JsonArray a && a.size() == 4) {
                        slice = new int[] {a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt(), a.get(3).getAsInt()};
                    }
                    sprites.put(e.getKey(), new Sprite(ROOT + o.get("file").getAsString(), slice));
                } catch (Exception ex) {
                    warnOnce("sprite " + e.getKey(), "Ignoring sprite " + e.getKey() + " in gui.json: " + ex);
                }
            }
        }
        mascot = loadMascot(json("textures/mascot/mascot.json"));
    }

    private static Mascot loadMascot(JsonObject o) {
        if (o == null) return null;
        try {
            Map<String, int[]> frames = new HashMap<>();
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("frames").entrySet()) {
                JsonArray a = e.getValue().getAsJsonArray();
                frames.put(e.getKey(), new int[] {a.get(0).getAsInt(), a.get(1).getAsInt()});
            }
            Map<String, Anim> anims = new HashMap<>();
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("animations").entrySet()) {
                JsonObject a = e.getValue().getAsJsonObject();
                List<String> names = new ArrayList<>();
                for (JsonElement f : a.getAsJsonArray("frames")) names.add(f.getAsString());
                JsonArray msArr = a.getAsJsonArray("ms");
                int[] ms = new int[names.size()];
                for (int i = 0; i < ms.length; i++) ms[i] = Math.max(1, i < msArr.size() ? msArr.get(i).getAsInt() : 100);
                anims.put(e.getKey(), new Anim(names, ms, a.has("loop") && a.get("loop").getAsBoolean()));
            }
            return new Mascot(o.get("frame_w").getAsInt(), o.get("frame_h").getAsInt(), frames, anims);
        } catch (Exception e) {
            warnOnce("mascot.json", "Ignoring broken mascot.json: " + e);
            return null;
        }
    }

    /** The body face (Inter) at the site's body size, drawn at scale device px per CSS px. Without the master: the pixel font. */
    Font body(float scale) {
        return body(BODY_SIZE, BODY_SIZE * BODY_LINE, scale);
    }

    /** The body face at size CSS px, line CSS px per line. */
    Font body(float size, float line, float scale) {
        return face("body/body", size, line, scale);
    }

    /** The Archivo face of a role at its default size. LABEL draws lowercase letters as tracked capitals. */
    Font display(Display role, float scale) {
        return display(role, role.size, scale);
    }

    /** The Archivo face of a role at size CSS px (its line height in em stays). */
    Font display(Display role, float size, float scale) {
        return face("display/" + role.name().toLowerCase(Locale.ROOT), size, size * role.line, scale);
    }

    private Font face(String master, float size, float line, float scale) {
        return fonts.get(master + "@" + size + "/" + line + "x" + scale, k -> {
            Face f = faces.computeIfAbsent(master, m -> Optional.ofNullable(Face.load(FONT_ROOT + m))).orElse(null);
            return f == null ? font : f.font(size, line, scale);
        });
    }

    /** Sprite path from gui.json, or the conventional file name when gui.json does not list it. */
    Sprite sprite(String name) {
        Sprite s = sprites.get(name);
        return s != null ? s : new Sprite(ROOT + "textures/gui/" + name + ".png", null);
    }

    /** A JSON file from the jar; path is absolute ("/...") or relative to ROOT. */
    static JsonObject json(String path) {
        if (!path.startsWith("/")) path = ROOT + path;
        try (InputStream in = Assets.class.getResourceAsStream(path)) {
            if (in == null) {
                warnOnce(path, "Missing " + path + ", using fallback drawing");
                return null;
            }
            return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            warnOnce(path, "Unreadable " + path + ", using fallback drawing: " + e);
            return null;
        }
    }

    static RenderBackend.Texture texture(RenderBackend b, String path) {
        RenderBackend.Texture t = b.texture(path);
        if (t == null) warnOnce(path, "Missing texture " + path + ", using fallback drawing");
        return t;
    }

    /** The texture drawn at pixelW x pixelH screen pixels: downscaled when that is smaller than the image, else the full one. */
    static RenderBackend.Texture texture(RenderBackend b, String path, int pixelW, int pixelH) {
        RenderBackend.Texture t = b.texture(path, pixelW, pixelH);
        if (t == null) warnOnce(path, "Missing texture " + path + ", using fallback drawing");
        return t;
    }

    static void warnOnce(String key, String message) {
        if (WARNED.add(key)) LOG.warn(message);
    }
}
