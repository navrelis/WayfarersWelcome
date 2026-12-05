package navrelis.wayfarerswelcome.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import navrelis.wayfarerswelcome.audio.Sfx;
import navrelis.wayfarerswelcome.content.Branding;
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

    /**
     * A mascot: frame size, frame positions in its sprite sheet, animations, the sheet's texture path and its spoken lines
     * (a line without an entry is not spoken; a line with no parts plays its sound with no bubble text).
     */
    record Mascot(int frameW, int frameH, Map<String, int[]> frames, Map<String, Anim> anims, String sheet, Map<VoiceLines.Line, Voice> voices) {}

    /** A voice line's sound (a name under sounds/ in the jar, or a "config:" file) and the bubble text parts shown in turn. */
    record Voice(String sound, String[] parts) {}

    /** The pack's mascot folder under config/wayfarerswelcome/, and the sprite sheet in it when mascot.json names none. */
    static final String CUSTOM_DIR = "mascot/", CUSTOM_SHEET = "mascot.png";
    private static Branding castFor;
    private static Mascot cast;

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
        Map<VoiceLines.Line, Voice> voices = new EnumMap<>(VoiceLines.Line.class);
        for (VoiceLines.Line l : VoiceLines.Line.values()) voices.put(l, new Voice(l.sound, l.parts));
        mascot = loadMascot(json("textures/mascot/mascot.json"), GuideView.MASCOT, voices, "mascot.json");
    }

    /**
     * This run's mascot from the branding: the Wayfarer from the jar, the pack's own from config/wayfarerswelcome/mascot/,
     * or null for none (mascot "none", or a pack mascot with broken files: one warning).
     */
    static synchronized Mascot mascot() {
        Branding br = Branding.get();
        if (br != castFor) {
            castFor = br;
            cast = switch (br.mascot()) {
                case WAYFARER -> get().mascot;
                case NONE -> null;
                case CUSTOM -> custom(br);
            };
        }
        return cast;
    }

    /**
     * The pack's mascot: mascot.json in the jar's format plus "sheet" (file in mascot/, default mascot.png) and "voice_lines"
     * (texts), with the voice files Branding found. Null with one warning when anything is broken.
     */
    static Mascot custom(Branding br) {
        Path file = br.mascotJson();
        JsonObject o;
        try {
            o = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        } catch (Exception e) {
            warnOnce(file.toString(), "Showing no mascot: unreadable " + file + ": " + e);
            return null;
        }
        String sheet = o.get("sheet") instanceof JsonPrimitive p && p.isString() ? p.getAsString() : CUSTOM_SHEET;
        String path = Branding.CONFIG_PREFIX + CUSTOM_DIR + sheet;
        Path sheetFile = Branding.configFile(path);
        if (sheetFile == null || !sheetFile.startsWith(br.mascotDir().toAbsolutePath().normalize()) || Branding.image(br.dir(), CUSTOM_DIR + sheet) == null) {
            warnOnce(file.toString(), "Showing no mascot: its sprite sheet " + CUSTOM_DIR + sheet + " is missing or not a valid PNG");
            return null;
        }
        Map<VoiceLines.Line, Voice> voices = new EnumMap<>(VoiceLines.Line.class);
        JsonObject texts = o.get("voice_lines") instanceof JsonObject t ? t : new JsonObject();
        voice(voices, VoiceLines.Line.GREETING, br.voiceGreeting(), texts.get("greeting"));
        voice(voices, VoiceLines.Line.READY, br.voiceReady(), texts.get("ready"));
        Mascot m = loadMascot(o, path, voices, file.toString());
        if (m == null) return null;
        int[] size = imageSize(sheetFile);
        for (Map.Entry<String, int[]> f : m.frames().entrySet()) {
            int[] at = f.getValue();
            if (at[0] < 0 || at[1] < 0 || at[0] + m.frameW() > size[0] || at[1] + m.frameH() > size[1]) {
                warnOnce(file.toString(), "Showing no mascot: frame " + f.getKey() + " in " + file + " lies outside its " + size[0] + " x " + size[1] + " sheet");
                return null;
            }
        }
        for (Map.Entry<String, Anim> a : m.anims().entrySet()) {
            for (String f : a.getValue().frames()) {
                if (!m.frames().containsKey(f)) {
                    warnOnce(file.toString(), "Showing no mascot: animation " + a.getKey() + " in " + file + " names the unknown frame " + f);
                    return null;
                }
            }
        }
        return m;
    }

    /** A pack voice line: its WAV (16-bit PCM mono 44100 Hz) if present and playable; the text a string or a list of parts. */
    private static void voice(Map<VoiceLines.Line, Voice> voices, VoiceLines.Line line, Path wav, JsonElement text) {
        if (wav == null) return;
        String sound = Branding.CONFIG_PREFIX + CUSTOM_DIR + wav.getFileName();
        if (Sfx.lineSeconds(sound) <= 0) {
            warnOnce(wav.toString(), "Ignoring " + wav + ": not a 16-bit PCM mono 44100 Hz WAV");
            return;
        }
        List<String> parts = new ArrayList<>();
        try {
            if (text instanceof JsonArray a) for (JsonElement e : a) parts.add(e.getAsString());
            else if (text != null) parts.add(text.getAsString());
        } catch (Exception e) {
            warnOnce(wav + " text", "Ignoring the text of " + line.sound + " in mascot.json: not a string or a list of strings");
            parts.clear();
        }
        parts.removeIf(String::isBlank);
        voices.put(line, new Voice(sound, parts.toArray(String[]::new)));
    }

    /** A valid PNG's width and height from its IHDR. */
    private static int[] imageSize(Path png) {
        try (InputStream in = Files.newInputStream(png)) {
            ByteBuffer head = ByteBuffer.wrap(in.readNBytes(24));
            return new int[] {head.getInt(16), head.getInt(20)};
        } catch (Exception e) {
            return new int[] {0, 0};
        }
    }

    private static Mascot loadMascot(JsonObject o, String sheet, Map<VoiceLines.Line, Voice> voices, String name) {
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
                JsonArray msArr = a.get("ms") instanceof JsonArray arr ? arr : new JsonArray(); // missing or not a list: 100 ms each
                int[] ms = new int[names.size()];
                for (int i = 0; i < ms.length; i++) ms[i] = Math.max(1, i < msArr.size() ? msArr.get(i).getAsInt() : 100);
                anims.put(e.getKey(), new Anim(names, ms, a.has("loop") && a.get("loop").getAsBoolean()));
            }
            int fw = o.get("frame_w").getAsInt(), fh = o.get("frame_h").getAsInt();
            if (fw <= 0 || fh <= 0 || frames.isEmpty()) throw new IllegalArgumentException("needs frame_w, frame_h and frames");
            return new Mascot(fw, fh, frames, anims, sheet, voices);
        } catch (Exception e) {
            warnOnce(name, "Ignoring broken " + name + ": " + e);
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
