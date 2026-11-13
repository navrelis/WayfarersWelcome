package navrelis.wayfarerswelcome.content;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** welcome.json. Unknown keys are ignored, missing keys keep their defaults. */
public record WelcomeConfig(boolean earlyWindow, String firstLaunchPage, String returningPage, Map<String, String> variables, float sfxVolume) {
    private static final Logger LOG = LoggerFactory.getLogger("wayfarerswelcome");
    public static final float DEFAULT_SFX_VOLUME = 0.8f;

    public WelcomeConfig(boolean earlyWindow, String firstLaunchPage, String returningPage, Map<String, String> variables) {
        this(earlyWindow, firstLaunchPage, returningPage, variables, DEFAULT_SFX_VOLUME);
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
            JsonObject o = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            Map<String, String> vars = new LinkedHashMap<>(d.variables);
            if (o.get("variables") instanceof JsonObject v) {
                for (Map.Entry<String, JsonElement> e : v.entrySet()) {
                    if (e.getValue().isJsonPrimitive()) vars.put(e.getKey(), e.getValue().getAsString());
                }
            }
            return new WelcomeConfig(
                    o.has("early_window") ? o.get("early_window").getAsBoolean() : d.earlyWindow,
                    o.has("first_launch_page") ? o.get("first_launch_page").getAsString() : d.firstLaunchPage,
                    o.has("returning_page") ? o.get("returning_page").getAsString() : d.returningPage,
                    vars,
                    o.has("sfx_volume") ? clampVolume(o.get("sfx_volume").getAsFloat()) : d.sfxVolume);
        } catch (Exception e) {
            LOG.warn("Ignoring unreadable {}: {}", file, e.toString());
            return d;
        }
    }
}
