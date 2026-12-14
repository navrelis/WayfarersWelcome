package navrelis.wayfarerswelcome.content;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.slf4j.LoggerFactory;

/**
 * welcome.json's "pack_choice": the resource packs a player chooses one of. Also the pure rules of the choice: which
 * options are offered, which one is active, and the selected-pack list after a pick (lowest priority first, as in
 * options.txt).
 */
public record PackChoice(String id, String title, String text, List<Option> options, List<Scene> scenes, List<String> replaces) {
    public record Option(String name, String pack, String text, String pictures, boolean isDefault) {}

    public record Scene(String file, String name) {}

    /** The block, or null when there is none or it is broken (logged: the feature is off). */
    static PackChoice parse(JsonElement e, Path file) {
        if (e == null || e.isJsonNull()) return null;
        try {
            JsonObject o = e.getAsJsonObject();
            String id = required(o, "id");
            List<Option> options = new ArrayList<>();
            for (JsonElement x : o.getAsJsonArray("options")) {
                JsonObject p = x.getAsJsonObject();
                options.add(new Option(required(p, "name"), required(p, "pack"), string(p, "text"), safe(string(p, "pictures")),
                        p.get("default") instanceof JsonPrimitive d && d.isBoolean() && d.getAsBoolean()));
            }
            if (options.size() < 2 || options.size() > 4) throw new IllegalArgumentException("\"options\" takes 2 to 4 entries");
            if (options.stream().map(Option::pack).distinct().count() < options.size()) throw new IllegalArgumentException("two options name the same pack");
            List<Scene> scenes = new ArrayList<>();
            if (o.get("scenes") instanceof JsonArray a) {
                for (JsonElement x : a) scenes.add(new Scene(safe(required(x.getAsJsonObject(), "file")), required(x.getAsJsonObject(), "name")));
            }
            List<String> replaces = new ArrayList<>();
            if (o.get("replaces") instanceof JsonArray a) for (JsonElement x : a) replaces.add(x.getAsString());
            return new PackChoice(id, string(o, "title"), string(o, "text"), List.copyOf(options), List.copyOf(scenes), List.copyOf(replaces));
        } catch (RuntimeException ex) {
            LoggerFactory.getLogger("wayfarerswelcome").warn("Ignoring \"pack_choice\" in {}: {}", file, ex.toString());
            return null;
        }
    }

    private static String string(JsonObject o, String key) {
        return o.get(key) instanceof JsonPrimitive p && p.isString() ? p.getAsString() : "";
    }

    private static String required(JsonObject o, String key) {
        String s = string(o, key);
        if (s.isBlank()) throw new IllegalArgumentException("\"" + key + "\" is missing");
        return s;
    }

    /** Picture names stay inside the pictures folder. */
    private static String safe(String s) {
        if (s.contains("..") || s.contains(":") || s.startsWith("/") || s.startsWith("\\")) throw new IllegalArgumentException("not a plain file name: " + s);
        return s;
    }

    /** The options whose pack is there (ids other than file/... cannot be checked and stay); null when fewer than two are left. */
    public PackChoice offered(Path gameDir) {
        List<Option> there = options.stream().filter(o -> !o.pack().startsWith("file/") || exists(gameDir, o.pack().substring(5))).toList();
        return there.size() < 2 ? null : new PackChoice(id, title, text, there, scenes, replaces);
    }

    private static boolean exists(Path gameDir, String name) {
        try {
            return Files.exists(gameDir.resolve("resourcepacks").resolve(name));
        } catch (RuntimeException e) { // not a file name on this system
            return false;
        }
    }

    /** The option with "default", else the first. */
    public int defaultIndex() {
        for (int i = 0; i < options.size(); i++) if (options.get(i).isDefault()) return i;
        return 0;
    }

    /** The option that is on top of the selected list, or -1. */
    public int activeIndex(List<String> selected) {
        for (int i = selected.size() - 1; i >= 0; i--) {
            for (int o = 0; o < options.size(); o++) if (options.get(o).pack().equals(selected.get(i))) return o;
        }
        return -1;
    }

    /**
     * The selected list with exactly this pick active: it takes the place of the topmost option or "replaces" pack in the
     * list (else it goes to the top), all others of those leave, every other pack stays where it is.
     */
    public List<String> apply(List<String> selected, String pick) {
        List<String> out = new ArrayList<>(selected.size() + 1);
        int at = -1;
        for (String s : selected) {
            if (named(s, pick)) at = out.size();
            else out.add(s);
        }
        out.add(at < 0 ? out.size() : at, pick);
        return out;
    }

    private boolean named(String entry, String pick) {
        if (entry.equals(pick)) return true;
        for (Option o : options) if (o.pack().equals(entry)) return true;
        for (String r : replaces) if (matches(r, entry)) return true;
        return false;
    }

    /** '*' stands for any run of characters; everything else is literal. */
    static boolean matches(String pattern, String s) {
        StringBuilder regex = new StringBuilder();
        String[] parts = pattern.split("\\*", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) regex.append(".*");
            if (!parts[i].isEmpty()) regex.append(Pattern.quote(parts[i]));
        }
        return s.matches(regex.toString());
    }

    /** The selected packs as options.txt has them (read only); empty without the file or the line. */
    public static List<String> readSelected(Path gameDir) {
        try {
            Path file = gameDir.resolve("options.txt");
            if (!Files.isRegularFile(file)) return List.of();
            for (String line : new String(Files.readAllBytes(file), StandardCharsets.UTF_8).split("\r?\n")) {
                if (!line.startsWith("resourcePacks:")) continue;
                List<String> out = new ArrayList<>();
                for (JsonElement e : JsonParser.parseString(line.substring("resourcePacks:".length())).getAsJsonArray()) out.add(e.getAsString());
                return out;
            }
        } catch (Exception e) {
            LoggerFactory.getLogger("wayfarerswelcome").warn("Could not read the selected packs from options.txt: {}", e.toString());
        }
        return List.of();
    }

    // ---- the pick that is not in the game's selected packs yet (its own file, so the game and the guide never overwrite each other) ----

    private static Path pendingFile(Path configDir) {
        return configDir.resolve("pack_choice_pending");
    }

    public static synchronized String pending(Path configDir) {
        try {
            Path f = pendingFile(configDir);
            String s = Files.isRegularFile(f) ? Files.readString(f, StandardCharsets.UTF_8).strip() : "";
            return s.isEmpty() ? null : s;
        } catch (IOException e) {
            return null;
        }
    }

    public static synchronized void setPending(Path configDir, String pack) {
        try {
            if (pack == null) Files.deleteIfExists(pendingFile(configDir));
            else ConfigDir.writeAtomic(pendingFile(configDir), pack);
        } catch (IOException e) {
            LoggerFactory.getLogger("wayfarerswelcome").warn("Could not store the picked pack: {}", e.toString());
        }
    }
}
