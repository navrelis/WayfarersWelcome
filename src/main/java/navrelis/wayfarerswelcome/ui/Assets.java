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
    /** Body font faces are baked for these GUI scales (tools/font/BakeBodyFont.java); below, body text uses the pixel font. */
    static final int BODY_MIN_SCALE = 2, BODY_MAX_SCALE = 10;
    /** Display faces (Archivo) are baked for these GUI scales (tools/font/BakeBodyFont.java); above, the largest is scaled up. */
    static final int DISPLAY_MIN_SCALE = 2, DISPLAY_MAX_SCALE = 6;
    private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();
    private static Assets instance;

    final Font font;
    private final Map<Integer, Font> bodyFaces = new ConcurrentHashMap<>();
    private final Map<String, Font> displayFaces = new ConcurrentHashMap<>();
    final Map<String, Sprite> sprites = new HashMap<>();
    final Mascot mascot;

    /** The website's display faces (Archivo): page title, section and subsection headings, navigation, small uppercase labels. */
    enum Display { TITLE, H2, H3, NAV, LABEL }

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

    /**
     * The smooth body font (Inter) baked for this GUI scale, drawn 1:1 with screen pixels; above the largest baked scale its
     * glyphs are scaled up. Scale 1, or a missing face: the pixel font.
     */
    Font body(int guiScale) {
        if (guiScale < BODY_MIN_SCALE) return font;
        int s = Math.min(guiScale, BODY_MAX_SCALE);
        return bodyFaces.computeIfAbsent(s, k -> {
            String base = FONT_ROOT + "body/body_" + k;
            JsonObject o = json(base + ".json");
            return o == null ? font : Font.load(o, base + ".png");
        });
    }

    /**
     * The Archivo face of a role baked for this GUI scale (widths in GUI pixels like body, one texel per screen pixel); above the
     * largest baked scale its glyphs are scaled up. Scale 1, or a missing face: the pixel font. LABEL draws lowercase letters as
     * tracked capitals.
     */
    Font display(Display size, int guiScale) {
        if (guiScale < DISPLAY_MIN_SCALE) return font;
        int s = Math.min(guiScale, DISPLAY_MAX_SCALE);
        return displayFaces.computeIfAbsent(size.name().toLowerCase(Locale.ROOT) + "_" + s, k -> {
            String base = FONT_ROOT + "display/" + k;
            JsonObject o = json(base + ".json");
            return o == null ? font : Font.load(o, base + ".png");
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
