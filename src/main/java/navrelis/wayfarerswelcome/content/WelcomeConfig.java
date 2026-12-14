package navrelis.wayfarerswelcome.content;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** welcome.json. Unknown keys are ignored, missing keys keep their defaults. */
public record WelcomeConfig(boolean earlyWindow, String firstLaunchPage, String returningPage, Map<String, String> variables, float sfxVolume, PackChoice packChoice) {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    public static final float DEFAULT_SFX_VOLUME = 0.8f;

    public WelcomeConfig(boolean earlyWindow, String firstLaunchPage, String returningPage, Map<String, String> variables) {
        this(earlyWindow, firstLaunchPage, returningPage, variables, DEFAULT_SFX_VOLUME);
    }

    public WelcomeConfig(boolean earlyWindow, String firstLaunchPage, String returningPage, Map<String, String> variables, float sfxVolume) {
        this(earlyWindow, firstLaunchPage, returningPage, variables, sfxVolume, null);
    }

    /** Volumes live in 0..1; NaN counts as the default. */
    public static float clampVolume(float v) {
        return Float.isNaN(v) ? DEFAULT_SFX_VOLUME : Math.max(0f, Math.min(1f, v));
    }

    public static WelcomeConfig defaults() {
        Map<String, String> vars = new LinkedHashMap<>();
        vars.put("server_ip", "nytheria.modded.fun");
        vars.put("discord", "https://discord.gg/kSp9d7YS2a");
        vars.put("wiki", "https://nytheria.pages.dev");
        vars.put("bisect_url", "https://www.bisecthosting.com/OBCR");
        vars.put("bisect_code", "OBCR");
        vars.put("ram_recommended_gb", "10");
        vars.put("ram_minimum_gb", "8");
        vars.put("author", "Navrelis");
        vars.put("pack_name", "Nytheria");
        return new WelcomeConfig(true, "welcome", "random_tip", vars, DEFAULT_SFX_VOLUME);
    }

    /** config/wayfarerswelcome/welcome.json, after copying the defaults if the folder is new. */
    public static WelcomeConfig load() {
        Path dir = ConfigDir.get();
        Defaults.copyIfMissing(dir, Defaults.ROOT);
        return load(dir.resolve("welcome.json"));
    }

    public static WelcomeConfig load(Path file) {
        WelcomeConfig d = defaults();
        if (!Files.isRegularFile(file)) return d;
        try {
            JsonObject o = JsonParser.parseString(Content.read(file)).getAsJsonObject();
            Map<String, String> vars = new LinkedHashMap<>(d.variables);
            JsonElement v = o.get("variables");
            if (v instanceof JsonObject vo) {
                for (Map.Entry<String, JsonElement> e : vo.entrySet()) {
                    if (e.getValue().isJsonPrimitive()) vars.put(e.getKey(), e.getValue().getAsString());
                    else warnBadKey("variables." + e.getKey(), file);
                }
            } else if (v != null) {
                warnBadKey("variables", file);
            }
            return new WelcomeConfig(
                    o.get("early_window") instanceof JsonPrimitive p && p.isBoolean() ? p.getAsBoolean() : orDefault(o, "early_window", d.earlyWindow, file),
                    o.get("first_launch_page") instanceof JsonPrimitive p && p.isString() ? p.getAsString() : orDefault(o, "first_launch_page", d.firstLaunchPage, file),
                    o.get("returning_page") instanceof JsonPrimitive p && p.isString() ? p.getAsString() : orDefault(o, "returning_page", d.returningPage, file),
                    vars,
                    o.get("sfx_volume") instanceof JsonPrimitive p && p.isNumber() ? clampVolume(p.getAsFloat()) : orDefault(o, "sfx_volume", d.sfxVolume, file),
                    PackChoice.parse(o.get("pack_choice"), file));
        } catch (Exception e) {
            LOG.warn("Ignoring unreadable {}: {}", file, e.toString());
            return d;
        }
    }

    /** The default for a key that is missing (silently) or has the wrong type (with one warning naming the key). */
    private static <T> T orDefault(JsonObject o, String key, T fallback, Path file) {
        if (o.has(key)) warnBadKey(key, file);
        return fallback;
    }

    private static void warnBadKey(String key, Path file) {
        LOG.warn("Ignoring the value of \"{}\" in {}: wrong type, using the default", key, file);
    }
}
